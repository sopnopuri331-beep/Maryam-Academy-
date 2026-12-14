package com.example

import com.example.data.repository.FirestorePayloadMapper
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.FeeVerificationStatus
import com.example.model.HomeworkSubmission
import com.example.model.HomeworkSubmissionStatus
import com.example.model.QuranProgressRecord
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PortalSecurityAndValidationTest {

  @Test
  fun studentRecordAccess_restrictsStudentsToOwnRecordsOnly() {
    val ownAccess =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = "student_a",
        actorRole = UserRole.STUDENT,
        targetStudentUid = "student_a",
      )
    assertTrue(ownAccess.isValid)

    val crossStudentAccess =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = "student_a",
        actorRole = UserRole.STUDENT,
        targetStudentUid = "student_b",
      ) as ValidationResult.Invalid
    assertFalse(crossStudentAccess.isValid)
    assertTrue(crossStudentAccess.messageEn.contains("own private records"))

    val unauthenticatedAccess =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = "",
        actorRole = null,
        targetStudentUid = "student_a",
      )
    assertFalse(unauthenticatedAccess.isValid)

    val adminOverride =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = "admin_1",
        actorRole = UserRole.ADMIN,
        targetStudentUid = "student_b",
      )
    assertTrue(adminOverride.isValid)
  }

  @Test
  fun teacherAssignedStudentAccess_allowsAssignedAndBlocksUnassignedStudents() {
    val assignedStudents = setOf("stu_01", "stu_02")

    assertTrue(
      AcademyValidators.validateStudentRecordAccess(
          actorUid = "teacher_1",
          actorRole = UserRole.FEMALE_TEACHER,
          targetStudentUid = "stu_01",
          teacherAssignedStudentUids = assignedStudents,
        )
        .isValid
    )

    val unassignedRead =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = "teacher_1",
        actorRole = UserRole.FEMALE_TEACHER,
        targetStudentUid = "stu_99",
        teacherAssignedStudentUids = assignedStudents,
      )
    assertFalse(unassignedRead.isValid)

    assertTrue(
      AcademyValidators.validateTeacherOperationalScope(
          actorRole = UserRole.FEMALE_TEACHER,
          actorUid = "teacher_1",
          targetStudentUid = "stu_02",
          assignedStudentUids = assignedStudents,
        )
        .isValid
    )

    val unassignedWrite =
      AcademyValidators.validateTeacherOperationalScope(
        actorRole = UserRole.FEMALE_TEACHER,
        actorUid = "teacher_1",
        targetStudentUid = "stu_99",
        assignedStudentUids = assignedStudents,
      )
    assertFalse(unassignedWrite.isValid)

    // Student cannot invoke teacher operational updates even for their own UID
    val studentAttempt =
      AcademyValidators.validateTeacherOperationalScope(
        actorRole = UserRole.STUDENT,
        actorUid = "stu_01",
        targetStudentUid = "stu_01",
        assignedStudentUids = assignedStudents,
      )
    assertFalse(studentAttempt.isValid)
  }

  @Test
  fun unauthorizedRoleChangesAndStaffBoundaries_areStrictlyBlocked() {
    val validSelfUpdate =
      AcademyValidators.validateSelfProfileUpdate(
        actorUid = "teacher_1",
        targetUid = "teacher_1",
        existingRole = UserRole.FEMALE_TEACHER,
        requestedRole = UserRole.FEMALE_TEACHER,
        existingIsActive = true,
        requestedIsActive = true,
        phone = "+8801711223344",
      )
    assertTrue(validSelfUpdate.isValid)

    val roleEscalation =
      AcademyValidators.validateSelfProfileUpdate(
        actorUid = "student_1",
        targetUid = "student_1",
        existingRole = UserRole.STUDENT,
        requestedRole = UserRole.ADMIN,
        existingIsActive = true,
        requestedIsActive = true,
        phone = "+8801711223344",
      ) as ValidationResult.Invalid
    assertFalse(roleEscalation.isValid)
    assertTrue(roleEscalation.messageEn.contains("cannot change their own role"))

    val activationTamper =
      AcademyValidators.validateSelfProfileUpdate(
        actorUid = "teacher_1",
        targetUid = "teacher_1",
        existingRole = UserRole.FEMALE_TEACHER,
        requestedRole = UserRole.FEMALE_TEACHER,
        existingIsActive = false,
        requestedIsActive = true,
        phone = "+8801711223344",
      )
    assertFalse(activationTamper.isValid)

    val otherUserEdit =
      AcademyValidators.validateSelfProfileUpdate(
        actorUid = "teacher_1",
        targetUid = "teacher_2",
        existingRole = UserRole.FEMALE_TEACHER,
        requestedRole = UserRole.FEMALE_TEACHER,
        existingIsActive = true,
        requestedIsActive = true,
        phone = "+8801711223344",
      )
    assertFalse(otherUserEdit.isValid)

    val safePayload =
      FirestorePayloadMapper.selfProfileUpdatePayload(
        actorUid = "teacher_1",
        targetUid = "teacher_1",
        existingRole = UserRole.FEMALE_TEACHER,
        requestedRole = UserRole.FEMALE_TEACHER,
        existingIsActive = true,
        requestedIsActive = true,
        fullName = "Ustadha Salma Khatun",
        phone = "+8801811002233",
        timestampValue = "server-ts",
      )
    assertFalse(safePayload.containsKey("role"))
    assertFalse(safePayload.containsKey("isActive"))
    assertEquals("Ustadha Salma Khatun", safePayload["fullName"])

    // Teachers cannot create Admin/Super Admin roles or verify payments
    assertFalse(
      AcademyValidators.validateRoleAssignment(
          requesterRole = UserRole.FEMALE_TEACHER,
          targetRole = UserRole.ADMIN,
          isSelfAssignment = false,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateRoleAssignment(
          requesterRole = UserRole.FEMALE_TEACHER,
          targetRole = UserRole.SUPER_ADMIN,
          isSelfAssignment = false,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validatePaymentVerification(
          verifierRole = UserRole.FEMALE_TEACHER,
          decision = FeeVerificationStatus.VERIFIED,
        )
        .isValid
    )
  }

  @Test
  fun attendanceValidation_checksDateFormatIdsAndAcademicYear() {
    val validAttendance =
      AttendanceRecord(
        scheduleId = "sched_1",
        courseId = "noorani_qaida",
        batchId = "batch_morning",
        studentUid = "stu_1",
        studentName = "Maryam",
        teacherUid = "teacher_1",
        dateKey = "2026-06-15",
        status = AttendanceStatus.PRESENT.firestoreKey,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateAttendanceRecord(validAttendance).isValid)

    val badDateFormat = validAttendance.copy(dateKey = "15-06-2026")
    assertFalse(AcademyValidators.validateAttendanceRecord(badDateFormat).isValid)

    val outOfRangeYearDate = validAttendance.copy(dateKey = "2025-06-15", academicYear = 2025)
    assertFalse(AcademyValidators.validateAttendanceRecord(outOfRangeYearDate).isValid)

    val missingStudent = validAttendance.copy(studentUid = "")
    assertFalse(AcademyValidators.validateAttendanceRecord(missingStudent).isValid)

    val payload =
      FirestorePayloadMapper.attendancePayload(validAttendance, timestampValue = "server-ts")
    assertEquals("present", payload["status"])
    assertEquals("2026-06-15", payload["dateKey"])
    assertTrue(AcademyValidators.ensureNoPasswordField(payload).isValid)
  }

  @Test
  fun quranProgressValidation_enforcesJuzSurahAyahAndFluencyBounds() {
    val validProgress =
      QuranProgressRecord(
        studentUid = "stu_1",
        teacherUid = "teacher_1",
        courseId = "quran_with_tajweed",
        juzNumber = 29,
        surahNumber = 67,
        surahNameEn = "Al-Mulk",
        surahNameBn = "সূরা আল-মুলক",
        ayahFrom = 1,
        ayahTo = 15,
        lessonCategory = "Sabaq",
        fluencyRating = 5,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateQuranProgress(validProgress).isValid)

    assertFalse(AcademyValidators.validateQuranProgress(validProgress.copy(juzNumber = 0)).isValid)
    assertFalse(AcademyValidators.validateQuranProgress(validProgress.copy(juzNumber = 31)).isValid)
    assertFalse(AcademyValidators.validateQuranProgress(validProgress.copy(surahNumber = 0)).isValid)
    assertFalse(
      AcademyValidators.validateQuranProgress(validProgress.copy(surahNumber = 115)).isValid
    )
    assertFalse(
      AcademyValidators.validateQuranProgress(validProgress.copy(ayahFrom = 10, ayahTo = 5))
        .isValid
    )
    assertFalse(
      AcademyValidators.validateQuranProgress(validProgress.copy(fluencyRating = 6)).isValid
    )

    val payload =
      FirestorePayloadMapper.quranProgressPayload(validProgress, timestampValue = "server-ts")
    assertEquals(29, payload["juzNumber"])
    assertEquals(67, payload["surahNumber"])
    assertTrue(AcademyValidators.ensureNoPasswordField(payload).isValid)
  }

  @Test
  fun homeworkSubmissionAndTeacherReview_validateAudioUrlContentAndScope() {
    val validSubmission =
      HomeworkSubmission(
        assignmentId = "hw_1",
        studentUid = "stu_1",
        studentName = "Maryam",
        writtenNote = "Selected device audio: surah_mulk.m4a",
        audioDownloadUrl = "https://cdn.academy.example/recitation_1.m4a",
        audioDurationSeconds = 120,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateHomeworkSubmission(validSubmission).isValid)

    // Insecure http link is rejected
    assertFalse(
      AcademyValidators.validateHomeworkSubmission(
          validSubmission.copy(audioDownloadUrl = "http://cdn.academy.example/recitation_1.m4a")
        )
        .isValid
    )

    // Empty note + empty audio is rejected
    assertFalse(
      AcademyValidators.validateHomeworkSubmission(
          validSubmission.copy(writtenNote = "", audioDownloadUrl = "")
        )
        .isValid
    )

    // Over 60 minutes audio duration is rejected
    assertFalse(
      AcademyValidators.validateHomeworkSubmission(
          validSubmission.copy(audioDurationSeconds = 3601)
        )
        .isValid
    )

    // Teacher review validation: allowed for assigned student within 0..maxScore
    val assigned = setOf("stu_1")
    val validReview =
      AcademyValidators.validateTeacherHomeworkReview(
        actorRole = UserRole.FEMALE_TEACHER,
        teacherUid = "teacher_1",
        assignedStudentUids = assigned,
        submissionStudentUid = "stu_1",
        score = 92,
        maxScore = 100,
      )
    assertTrue(validReview.isValid)

    // Unassigned student review blocked
    assertFalse(
      AcademyValidators.validateTeacherHomeworkReview(
          actorRole = UserRole.FEMALE_TEACHER,
          teacherUid = "teacher_1",
          assignedStudentUids = assigned,
          submissionStudentUid = "stu_other",
          score = 92,
          maxScore = 100,
        )
        .isValid
    )

    // Out-of-bounds score blocked
    assertFalse(
      AcademyValidators.validateTeacherHomeworkReview(
          actorRole = UserRole.FEMALE_TEACHER,
          teacherUid = "teacher_1",
          assignedStudentUids = assigned,
          submissionStudentUid = "stu_1",
          score = 105,
          maxScore = 100,
        )
        .isValid
    )

    val reviewPayload =
      FirestorePayloadMapper.homeworkReviewPayload(
        actorRole = UserRole.FEMALE_TEACHER,
        teacherUid = "teacher_1",
        assignedStudentUids = assigned,
        submissionStudentUid = "stu_1",
        score = 92,
        maxScore = 100,
        feedbackEn = "Excellent Madd control",
        feedbackBn = "মাদ্দ ও উচ্চারণ চমৎকার হয়েছে",
        status = HomeworkSubmissionStatus.REVIEWED,
        timestampValue = "server-ts",
      )
    assertEquals(92, reviewPayload["score"])
    assertEquals("reviewed", reviewPayload["status"])
    assertTrue(AcademyValidators.ensureNoPasswordField(reviewPayload).isValid)
  }
}
