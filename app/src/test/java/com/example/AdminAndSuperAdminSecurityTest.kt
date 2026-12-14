package com.example

import com.example.data.repository.FirestoreCollectionPaths
import com.example.data.repository.FirestorePayloadMapper
import com.example.model.AcademyCertificate
import com.example.model.AcademyIdGenerator
import com.example.model.AcademySettingsRecord
import com.example.model.AdminAccountStatus
import com.example.model.AdminPermission
import com.example.model.AdminRoleProfile
import com.example.model.AuditLogRecord
import com.example.model.AuditSeverity
import com.example.model.CourseBatchRecord
import com.example.model.CourseTrackType
import com.example.model.ExaminationRecord
import com.example.model.FeeVerificationStatus
import com.example.model.GenderPolicy
import com.example.model.MonthlyFeeInvoice
import com.example.model.StudentProfile
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminAndSuperAdminSecurityTest {

  @Test
  fun adminOnlyAccess_allowsActiveAdminsAndBlocksStudentsAndTeachers() {
    assertTrue(
      AcademyValidators.validateAdminAccess("admin_1", UserRole.ADMIN, isActive = true).isValid
    )
    assertTrue(
      AcademyValidators.validateAdminAccess("super_1", UserRole.SUPER_ADMIN, isActive = true).isValid
    )

    assertFalse(
      AcademyValidators.validateAdminAccess("stu_1", UserRole.STUDENT, isActive = true).isValid
    )
    assertFalse(
      AcademyValidators.validateAdminAccess("teach_1", UserRole.FEMALE_TEACHER, isActive = true).isValid
    )
    assertFalse(
      AcademyValidators.validateAdminAccess("admin_1", UserRole.ADMIN, isActive = false).isValid
    )
    assertFalse(
      AcademyValidators.validateAdminAccess("", UserRole.ADMIN, isActive = true).isValid
    )
  }

  @Test
  fun superAdminOnlyAccess_allowsOnlyActiveSuperAdmin() {
    assertTrue(
      AcademyValidators.validateSuperAdminAccess("super_1", UserRole.SUPER_ADMIN, isActive = true).isValid
    )

    assertFalse(
      AcademyValidators.validateSuperAdminAccess("admin_1", UserRole.ADMIN, isActive = true).isValid
    )
    assertFalse(
      AcademyValidators.validateSuperAdminAccess("teach_1", UserRole.FEMALE_TEACHER, isActive = true).isValid
    )
    assertFalse(
      AcademyValidators.validateSuperAdminAccess("stu_1", UserRole.STUDENT, isActive = true).isValid
    )
    assertFalse(
      AcademyValidators.validateSuperAdminAccess("super_1", UserRole.SUPER_ADMIN, isActive = false).isValid
    )
  }

  @Test
  fun unauthorizedAdminCreationAndSelfDowngrade_areStrictlyBlocked() {
    val newAdminTarget =
      AdminRoleProfile(
        uid = "new_admin_uid",
        fullName = "Sister Fatema Admin",
        email = "fatema.admin@maryamacademy.org",
        role = UserRole.ADMIN.firestoreKey,
        permissionsScope = AdminPermission.defaultAdminPermissions,
        accountStatus = AdminAccountStatus.ACTIVE.firestoreKey,
        isActive = true,
      )

    // Admin, Teacher, Student cannot create or mutate Admin accounts
    assertFalse(
      AcademyValidators.validateAdminAccountMutation(
          actorUid = "regular_admin",
          actorRole = UserRole.ADMIN,
          actorIsActive = true,
          targetAdmin = newAdminTarget,
          newStatus = AdminAccountStatus.ACTIVE,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateRoleAssignment(
          requesterRole = UserRole.ADMIN,
          targetRole = UserRole.ADMIN,
          isSelfAssignment = false,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateRoleAssignment(
          requesterRole = UserRole.STUDENT,
          targetRole = UserRole.SUPER_ADMIN,
          isSelfAssignment = true,
        )
        .isValid
    )

    // Super Admin can provision Admin account & produce sanitized payload
    assertTrue(
      AcademyValidators.validateAdminAccountMutation(
          actorUid = "root_super_admin",
          actorRole = UserRole.SUPER_ADMIN,
          actorIsActive = true,
          targetAdmin = newAdminTarget,
          newStatus = AdminAccountStatus.ACTIVE,
        )
        .isValid
    )

    // Super Admin cannot downgrade or suspend/deactivate own account
    val selfTargetDowngrade = newAdminTarget.copy(uid = "root_super_admin", role = UserRole.ADMIN.firestoreKey)
    assertFalse(
      AcademyValidators.validateAdminAccountMutation(
          actorUid = "root_super_admin",
          actorRole = UserRole.SUPER_ADMIN,
          actorIsActive = true,
          targetAdmin = selfTargetDowngrade,
          newStatus = AdminAccountStatus.ACTIVE,
        )
        .isValid
    )
    val selfTargetSuspend = newAdminTarget.copy(uid = "root_super_admin", role = UserRole.SUPER_ADMIN.firestoreKey)
    assertFalse(
      AcademyValidators.validateAdminAccountMutation(
          actorUid = "root_super_admin",
          actorRole = UserRole.SUPER_ADMIN,
          actorIsActive = true,
          targetAdmin = selfTargetSuspend,
          newStatus = AdminAccountStatus.SUSPENDED,
        )
        .isValid
    )

    val payload =
      FirestorePayloadMapper.adminRoleMutationPayload(
        actorUid = "root_super_admin",
        actorRole = UserRole.SUPER_ADMIN,
        actorIsActive = true,
        targetAdmin = newAdminTarget,
        newStatus = AdminAccountStatus.ACTIVE,
        timestampValue = "server-ts",
      )
    assertEquals("admin", payload["role"])
    assertEquals("active", payload["accountStatus"])
    assertTrue(AcademyValidators.ensureNoPasswordField(payload).isValid)
  }

  @Test
  fun femaleOnlyPolicyAndTeacherAssignment_enforceFemaleGenderAndAdminRole() {
    assertTrue(
      AcademyValidators.validateTeacherAssignment(
          actorRole = UserRole.ADMIN,
          teacherGender = GenderPolicy.FEMALE_KEY,
          studentGender = GenderPolicy.FEMALE_KEY,
          teacherUid = "teach_1",
          batchId = "batch_morning_a",
        )
        .isValid
    )

    // Male student or male teacher rejected
    assertFalse(
      AcademyValidators.validateTeacherAssignment(
          actorRole = UserRole.ADMIN,
          teacherGender = "male",
          studentGender = GenderPolicy.FEMALE_KEY,
          teacherUid = "teach_1",
          batchId = "batch_morning_a",
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateTeacherAssignment(
          actorRole = UserRole.ADMIN,
          teacherGender = GenderPolicy.FEMALE_KEY,
          studentGender = "male",
          teacherUid = "teach_1",
          batchId = "batch_morning_a",
        )
        .isValid
    )

    // Non-admin blocked from assigning teachers/batches
    assertFalse(
      AcademyValidators.validateTeacherAssignment(
          actorRole = UserRole.FEMALE_TEACHER,
          teacherGender = GenderPolicy.FEMALE_KEY,
          studentGender = GenderPolicy.FEMALE_KEY,
          teacherUid = "teach_1",
          batchId = "batch_morning_a",
        )
        .isValid
    )

    // Batch validation checks HTTPS meeting URL & female teacher
    val validBatch =
      CourseBatchRecord(
        batchCode = AcademyIdGenerator.generateBatchCode(2026),
        batchName = "Noorani Morning Sisters",
        courseId = CourseTrackType.NOORANI_QAIDA.firestoreKey,
        teacherUid = "teach_1",
        teacherName = "Ustadha Amina",
        meetingUrl = "https://meet.google.com/sisters-class",
        academicYear = 2026,
        maxCapacity = 25,
      )
    val batchPayload =
      FirestorePayloadMapper.courseBatchPayload(
        actorRole = UserRole.ADMIN,
        batch = validBatch,
        teacherGender = GenderPolicy.FEMALE_KEY,
        timestampValue = "server-ts",
      )
    assertEquals(2026, batchPayload["academicYear"])
    assertTrue(AcademyValidators.ensureNoPasswordField(batchPayload).isValid)

    val student =
      StudentProfile(
        uid = "stu_1",
        studentCode = "MAA-STU-2026-0001",
        fullName = "Zainab Begum",
        gender = GenderPolicy.FEMALE_KEY,
        enrolledCourseId = CourseTrackType.NOORANI_QAIDA.firestoreKey,
        enrolledCourseTitle = CourseTrackType.NOORANI_QAIDA.titleEn,
        batchId = "batch_morning_a",
        enrollmentAcademicYear = 2026,
      )
    val stuPayload =
      FirestorePayloadMapper.studentAdminUpdatePayload(UserRole.ADMIN, student, timestampValue = "server-ts")
    assertEquals("female", stuPayload["gender"])
    assertTrue(AcademyValidators.ensureNoPasswordField(stuPayload).isValid)
  }

  @Test
  fun manualPaymentVerificationAndInvoiceCreation_requireAdminAuthorization() {
    val invoice =
      MonthlyFeeInvoice(
        studentUid = "stu_1",
        studentName = "Maryam",
        courseId = CourseTrackType.NOORANI_QAIDA.firestoreKey,
        billingMonth = 4,
        academicYear = 2026,
        amountBdt = 800,
      )
    assertTrue(AcademyValidators.validateMonthlyInvoiceCreation(UserRole.ADMIN, invoice).isValid)
    assertFalse(AcademyValidators.validateMonthlyInvoiceCreation(UserRole.STUDENT, invoice).isValid)
    assertFalse(
      AcademyValidators.validateMonthlyInvoiceCreation(UserRole.ADMIN, invoice.copy(academicYear = 2051)).isValid
    )

    val invPayload =
      FirestorePayloadMapper.monthlyFeeInvoicePayload(UserRole.ADMIN, invoice, timestampValue = "server-ts")
    assertEquals("unpaid", invPayload["status"])
    assertTrue(AcademyValidators.ensureNoPasswordField(invPayload).isValid)

    // Manual bKash/Nagad verification: only Admin / Super Admin and explicit Verified or Rejected
    assertTrue(
      AcademyValidators.validatePaymentVerification(UserRole.ADMIN, FeeVerificationStatus.VERIFIED).isValid
    )
    assertTrue(
      AcademyValidators.validatePaymentVerification(UserRole.SUPER_ADMIN, FeeVerificationStatus.REJECTED).isValid
    )
    assertFalse(
      AcademyValidators.validatePaymentVerification(UserRole.STUDENT, FeeVerificationStatus.VERIFIED).isValid
    )
    assertFalse(
      AcademyValidators.validatePaymentVerification(UserRole.ADMIN, FeeVerificationStatus.SUBMITTED).isValid
    )
  }

  @Test
  fun officialCertificateIssuanceAndExamSchedule_requireAdminAndFemaleStudent() {
    val cert =
      AcademyCertificate(
        certificateNumber = AcademyIdGenerator.generateCertificateNumber(2026),
        verificationCode = AcademyIdGenerator.generateVerificationCode(),
        studentUid = "stu_1",
        studentNameEn = "Aisha Rahman",
        studentNameBn = "আয়েশা রহমান",
        courseId = CourseTrackType.QURAN_WITH_TAJWEED.firestoreKey,
        courseTitleEn = CourseTrackType.QURAN_WITH_TAJWEED.titleEn,
        finalGradeEn = "Mumtaz",
        academicYear = 2026,
        issuedByAdminUid = "admin_1",
      )
    assertTrue(
      AcademyValidators.validateCertificateIssuance(UserRole.ADMIN, cert, GenderPolicy.FEMALE_KEY).isValid
    )
    assertFalse(
      AcademyValidators.validateCertificateIssuance(UserRole.FEMALE_TEACHER, cert, GenderPolicy.FEMALE_KEY).isValid
    )
    assertFalse(
      AcademyValidators.validateCertificateIssuance(UserRole.ADMIN, cert, "male").isValid
    )

    val exam =
      ExaminationRecord(
        titleEn = "Annual Tajweed Exam",
        courseId = CourseTrackType.QURAN_WITH_TAJWEED.firestoreKey,
        batchId = "batch_morning_a",
        academicYear = 2026,
        totalMarks = 100,
        passMarks = 40,
        createdByUid = "admin_1",
      )
    val examPayload =
      FirestorePayloadMapper.examinationSchedulePayload(UserRole.ADMIN, exam, timestampValue = "server-ts")
    assertEquals(100, examPayload["totalMarks"])
    assertTrue(AcademyValidators.ensureNoPasswordField(examPayload).isValid)
  }

  @Test
  fun academicSettingsAndAuditLogs_enforce2026To2050AndSuperAdminControls() {
    val validSettings =
      AcademySettingsRecord(
        academyNameEn = "MARYAM ADORSO ACADEMY",
        academyNameBn = "মরিয়ম আদর্শ একাডেমি",
        activeAcademicYear = 2026,
        enabledAcademicYears = (2026..2050).toList(),
        bkashMerchantNumber = "01711223344",
        nagadMerchantNumber = "01811223344",
      )
    assertTrue(
      AcademyValidators.validateAcademySettings("super_1", UserRole.SUPER_ADMIN, validSettings).isValid
    )
    // Regular Admin blocked from saving academy-wide settings
    assertFalse(
      AcademyValidators.validateAcademySettings("admin_1", UserRole.ADMIN, validSettings).isValid
    )
    // Out-of-range academic years (below 2026 or above 2050) blocked
    assertFalse(
      AcademyValidators.validateAcademySettings(
          "super_1",
          UserRole.SUPER_ADMIN,
          validSettings.copy(enabledAcademicYears = listOf(2025, 2026)),
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateAcademySettings(
          "super_1",
          UserRole.SUPER_ADMIN,
          validSettings.copy(activeAcademicYear = 2055),
        )
        .isValid
    )

    val settingsPayload =
      FirestorePayloadMapper.academySettingsPayload("super_1", UserRole.SUPER_ADMIN, validSettings, timestampValue = "server-ts")
    assertEquals("01711223344", settingsPayload["bkashMerchantNumber"])
    assertTrue(AcademyValidators.ensureNoPasswordField(settingsPayload).isValid)

    val audit =
      AuditLogRecord(
        actorUid = "super_1",
        actorName = "Root Super Admin",
        actorRole = UserRole.SUPER_ADMIN.firestoreKey,
        actionType = "ADMIN_ROLE_UPDATED",
        targetCollection = FirestoreCollectionPaths.ADMIN_ROLES,
        targetDocumentId = "admin_2",
        summaryEn = "Assigned Manage Finance permission to admin_2.",
        summaryBn = "অ্যাডমিনকে ফি পরিচালনার অনুমতি প্রদান করা হয়েছে।",
        severity = AuditSeverity.SECURITY.key,
        isSecurityEvent = true,
        academicYear = 2026,
      )
    val auditPayload = FirestorePayloadMapper.auditLogPayload(audit, timestampValue = "server-ts")
    assertEquals(true, auditPayload["isSecurityEvent"])
    assertTrue(AcademyValidators.ensureNoPasswordField(auditPayload).isValid)
  }
}
