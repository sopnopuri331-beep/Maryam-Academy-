package com.example

import com.example.data.repository.FirestorePayloadMapper
import com.example.model.AcademicYearCatalog
import com.example.model.AcademyCertificate
import com.example.model.AcademyIdGenerator
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.ClassScheduleRecord
import com.example.model.CourseTrackType
import com.example.model.DirectMessage
import com.example.model.ExamGrade
import com.example.model.FeeVerificationStatus
import com.example.model.FeedComment
import com.example.model.FemaleTeacherProfile
import com.example.model.GenderPolicy
import com.example.model.HomeworkSubmission
import com.example.model.MobileBankingSubmission
import com.example.model.NewsFeedPost
import com.example.model.NoticeAnnouncement
import com.example.model.PaymentMethod
import com.example.model.QuranCourseProgram
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.StudentRegistrationInput
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademyModelsAndValidationTest {

  @Test
  fun academicYears_cover2026Through2050() {
    val years = AcademicYearCatalog.supportedYears
    assertEquals(25, years.size)
    assertEquals(2026, years.first())
    assertEquals(2050, years.last())
    assertTrue(AcademyValidators.validateAcademicYear(2026).isValid)
    assertTrue(AcademyValidators.validateAcademicYear(2050).isValid)
    assertFalse(AcademyValidators.validateAcademicYear(2025).isValid)
    assertFalse(AcademyValidators.validateAcademicYear(2051).isValid)

    val records = AcademicYearCatalog.buildDefaultYearRecords(activeYear = 2026)
    assertEquals("শিক্ষাবর্ষ ২০২৬", records.first().labelBn)
    assertEquals("Academic Year 2050", records.last().labelEn)
  }

  @Test
  fun courseTracks_includeAllFiveRequiredQuranTracks() {
    val keys = CourseTrackType.entries.map { it.firestoreKey }.toSet()
    assertTrue(keys.contains("noorani_qaida"))
    assertTrue(keys.contains("quran_reading"))
    assertTrue(keys.contains("quran_with_tajweed"))
    assertTrue(keys.contains("makharij"))
    assertTrue(keys.contains("advanced_recitation"))

    val course =
      QuranCourseProgram(
        trackKey = CourseTrackType.QURAN_WITH_TAJWEED.firestoreKey,
        titleEn = "Quran with Tajweed",
        titleBn = "তাজবীদসহ কুরআন শিক্ষা",
        durationMonths = 12,
        monthlyFeeBdt = 1000,
        academicYear = 2027,
      )
    assertTrue(AcademyValidators.validateCourseProgram(course).isValid)
  }

  @Test
  fun femaleOnlyPolicy_rejectsNonFemaleStudentsAndTeachers() {
    val validStudent =
      StudentRegistrationInput(
        fullName = "Maryam Tasnim",
        fullNameBn = "মরিয়ম তাসনিম",
        email = "maryam@example.com",
        phone = "+8801711223344",
        guardianName = "Md. Abdur Rahman",
        gender = GenderPolicy.FEMALE_KEY,
        age = 11,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateStudentRegistration(validStudent).isValid)

    val nonFemaleStudent = validStudent.copy(gender = "male")
    assertFalse(AcademyValidators.validateStudentRegistration(nonFemaleStudent).isValid)

    val validTeacher =
      FemaleTeacherProfile(
        uid = "teacher_1",
        fullName = "Ustadha Fatema Tuz Zohra",
        email = "ustadha@academy.com",
        gender = "female",
        specializationTracks = listOf(CourseTrackType.MAKHARIJ.firestoreKey),
        joinedAcademicYear = 2026,
      )
    assertTrue(AcademyValidators.validateFemaleTeacherProfile(validTeacher).isValid)
    assertFalse(
      AcademyValidators.validateFemaleTeacherProfile(validTeacher.copy(gender = "male")).isValid
    )
  }

  @Test
  fun roleAndPrivilegeChecks_preventSelfEscalationAndUnauthorizedApprovals() {
    assertFalse(
      AcademyValidators.validateRoleAssignment(
          requesterRole = UserRole.STUDENT,
          targetRole = UserRole.ADMIN,
          isSelfAssignment = true,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateRoleAssignment(
          requesterRole = UserRole.ADMIN,
          targetRole = UserRole.SUPER_ADMIN,
          isSelfAssignment = false,
        )
        .isValid
    )
    assertTrue(
      AcademyValidators.validateRoleAssignment(
          requesterRole = UserRole.SUPER_ADMIN,
          targetRole = UserRole.ADMIN,
          isSelfAssignment = false,
        )
        .isValid
    )

    assertFalse(
      AcademyValidators.validateAdmissionReview(UserRole.STUDENT, AdmissionStatus.APPROVED).isValid
    )
    assertFalse(
      AcademyValidators.validateAdmissionReview(UserRole.FEMALE_TEACHER, AdmissionStatus.APPROVED)
        .isValid
    )
    assertTrue(
      AcademyValidators.validateAdmissionReview(UserRole.ADMIN, AdmissionStatus.APPROVED).isValid
    )
    assertFalse(
      AcademyValidators.validatePaymentVerification(
          UserRole.STUDENT,
          FeeVerificationStatus.VERIFIED,
        )
        .isValid
    )
    assertTrue(
      AcademyValidators.validatePaymentVerification(
          UserRole.SUPER_ADMIN,
          FeeVerificationStatus.VERIFIED,
        )
        .isValid
    )
  }

  @Test
  fun bkashAndNagadPayments_validateTransactionIdAmountAndMonth() {
    val validBkash =
      MobileBankingSubmission(
        invoiceId = "inv_2026_05",
        studentUid = "stu_1",
        studentName = "Maryam Tasnim",
        paymentMethod = PaymentMethod.BKASH.firestoreKey,
        transactionId = "BKA9X72LM4",
        senderLastFourDigits = "4321",
        amountBdt = 1000,
        billingMonth = 5,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateMobilePaymentSubmission(validBkash).isValid)

    val validNagad = validBkash.copy(paymentMethod = PaymentMethod.NAGAD.firestoreKey)
    assertTrue(AcademyValidators.validateMobilePaymentSubmission(validNagad).isValid)

    assertFalse(
      AcademyValidators.validateMobilePaymentSubmission(validBkash.copy(transactionId = "12"))
        .isValid
    )
    assertFalse(
      AcademyValidators.validateMobilePaymentSubmission(validBkash.copy(amountBdt = 0)).isValid
    )
    assertFalse(
      AcademyValidators.validateMobilePaymentSubmission(validBkash.copy(billingMonth = 13)).isValid
    )
    assertFalse(
      AcademyValidators.validateMobilePaymentSubmission(
          validBkash.copy(senderLastFourDigits = "01711223344")
        )
        .isValid
    )
  }

  @Test
  fun schedulesHomeworkQuranProgressExamsAndCertificates_validateProperly() {
    val schedule =
      ClassScheduleRecord(
        courseId = "noorani_qaida",
        teacherUid = "teacher_1",
        daysOfWeek = listOf("Sat", "Mon", "Wed"),
        startTimeLabel = "4:00 PM",
        meetingUrl = "https://zoom.us/j/123456789",
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateClassSchedule(schedule).isValid)
    assertFalse(
      AcademyValidators.validateClassSchedule(schedule.copy(meetingUrl = "http://insecure.example"))
        .isValid
    )

    val submission =
      HomeworkSubmission(
        assignmentId = "hw_1",
        studentUid = "stu_1",
        audioDownloadUrl = "https://firebasestorage.googleapis.com/recitation.m4a",
        audioDurationSeconds = 95,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateHomeworkSubmission(submission).isValid)
    assertFalse(
      AcademyValidators.validateHomeworkSubmission(
          submission.copy(audioDownloadUrl = "", writtenNote = "")
        )
        .isValid
    )

    val progress =
      QuranProgressRecord(
        studentUid = "stu_1",
        teacherUid = "teacher_1",
        juzNumber = 29,
        surahNumber = 67,
        ayahFrom = 1,
        ayahTo = 12,
        fluencyRating = 5,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateQuranProgress(progress).isValid)
    assertFalse(
      AcademyValidators.validateQuranProgress(progress.copy(surahNumber = 115)).isValid
    )

    val examResult =
      StudentExamResult(
        examId = "exam_mid_2026",
        studentUid = "stu_1",
        marksObtained = 92,
        totalMarks = 100,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateExamResult(examResult).isValid)
    assertEquals(ExamGrade.MUMTAZ, ExamGrade.fromPercentage(examResult.percentage()))
    assertFalse(
      AcademyValidators.validateExamResult(examResult.copy(marksObtained = 105)).isValid
    )

    val attendance =
      AttendanceRecord(
        courseId = "noorani_qaida",
        studentUid = "stu_1",
        teacherUid = "teacher_1",
        dateKey = "2026-04-12",
        status = AttendanceStatus.PRESENT.firestoreKey,
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateAttendanceRecord(attendance).isValid)

    val cert =
      AcademyCertificate(
        certificateNumber = "MAA-2026-0001",
        studentUid = "stu_1",
        issuedByAdminUid = "admin_1",
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateCertificate(cert).isValid)
  }

  @Test
  fun noticesFeedCommentsAndMessages_validateAndNeverStorePasswords() {
    val notice =
      NoticeAnnouncement(
        titleEn = "Class Timing Update",
        messageEn = "Evening Tajweed class begins at 8:00 PM.",
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateNoticeAnnouncement(notice).isValid)

    val post =
      NewsFeedPost(
        authorUid = "teacher_1",
        titleEn = "Ramadan Recitation Tip",
        bodyEn = "Practice Madd rules daily with focus.",
        academicYear = 2026,
      )
    assertTrue(AcademyValidators.validateNewsFeedPost(post).isValid)

    val comment = FeedComment(postId = "post_1", authorUid = "stu_1", text = "Jazakillahu Khairan!")
    assertTrue(AcademyValidators.validateFeedComment(comment).isValid)

    val dm = DirectMessage(threadId = "th_1", senderUid = "stu_1", body = "Assalamu Alaikum Ustadha")
    assertTrue(AcademyValidators.validateDirectMessage(dm).isValid)

    val unsafePayload = mapOf("fullName" to "Maryam", "password" to "secret123")
    assertFalse(AcademyValidators.ensureNoPasswordField(unsafePayload).isValid)

    val admissionPayload =
      FirestorePayloadMapper.admissionPayload(
        application =
          AdmissionApplication(
            submittedByUid = "stu_1",
            studentName = "Maryam Tasnim",
            studentAge = 10,
            gender = "female",
            guardianName = "Md. Abdur Rahman",
            phone = "01711223344",
            courseTitle = "Noorani Qaida",
            academicYear = 2026,
          ),
        timestampValue = "mock-ts",
      )
    assertEquals("pending", admissionPayload["status"])
    assertEquals("female", admissionPayload["gender"])
    assertNotNull(admissionPayload["createdAt"])
    assertTrue(AcademyValidators.ensureNoPasswordField(admissionPayload).isValid)
  }

  @Test
  fun fullAdmissionForm_validatesAllTenFieldsAndReturnsBilingualErrors() {
    val validApplication =
      AdmissionApplication(
        id = "app_1",
        applicationNumber = "MAA-APP-2026-100ABCD",
        submittedByUid = "stu_uid_1",
        studentName = "Maryam Tasnim",
        fatherName = "Md. Abdur Rahman",
        dateOfBirth = "2015-05-14",
        studentAge = 11,
        gender = GenderPolicy.FEMALE_KEY,
        permanentAddress = "House 14, Sector 7, Uttara, Dhaka",
        presentAddress = "Road 9, Mirpur DOHS, Dhaka",
        guardianName = "Md. Abdur Rahman",
        guardianPhone = "+8801711223344",
        phone = "+8801711223344",
        email = "maryam.tasnim@example.com",
        courseId = "noorani_qaida",
        courseTitle = "Noorani Qaida",
        preferredBatchTiming = "Morning (8:00 AM)",
        academicYear = 2026,
        consentAccepted = true,
      )
    assertTrue(AcademyValidators.validateFullAdmissionForm(validApplication).isValid)

    val missingFather =
      AcademyValidators.validateFullAdmissionForm(validApplication.copy(fatherName = ""))
        as ValidationResult.Invalid
    assertTrue(missingFather.messageEn.contains("Father"))
    assertTrue(missingFather.messageBn.contains("পিতার নাম"))

    val invalidDob =
      AcademyValidators.validateFullAdmissionForm(validApplication.copy(dateOfBirth = "14/05/2015"))
        as ValidationResult.Invalid
    assertTrue(invalidDob.messageEn.contains("Date of Birth"))
    assertTrue(invalidDob.messageBn.contains("জন্ম তারিখ"))

    val shortAddress =
      AcademyValidators.validateFullAdmissionForm(validApplication.copy(permanentAddress = "Dh"))
    assertFalse(shortAddress.isValid)

    val invalidEmail =
      AcademyValidators.validateFullAdmissionForm(validApplication.copy(email = "invalid-email"))
    assertFalse(invalidEmail.isValid)

    val missingConsent =
      AcademyValidators.validateFullAdmissionForm(validApplication.copy(consentAccepted = false))
    assertFalse(missingConsent.isValid)

    val nonFemaleCandidate =
      AcademyValidators.validateFullAdmissionForm(validApplication.copy(gender = "male"))
    assertFalse(nonFemaleCandidate.isValid)
  }

  @Test
  fun duplicateAdmissionPrevention_blocksActiveDuplicateAndAllowsRejectedReapply() {
    val newCandidate =
      AdmissionApplication(
        id = "candidate_new",
        submittedByUid = "stu_1",
        studentName = "Amina Rahman",
        phone = "+880 1811-223344",
        email = "Amina@Example.com",
        courseTitle = "Quran with Tajweed",
      )

    val existingSubmitted =
      listOf(
        AdmissionApplication(
          id = "existing_1",
          phone = "8801811223344",
          email = "amina@example.com",
          courseTitle = "Quran with Tajweed",
          status = AdmissionStatus.SUBMITTED.firestoreKey,
        )
      )
    assertFalse(
      AcademyValidators.validateNoDuplicateAdmission(newCandidate, existingSubmitted).isValid
    )

    val existingDifferentCourse =
      listOf(existingSubmitted.first().copy(courseTitle = "Noorani Qaida"))
    assertTrue(
      AcademyValidators.validateNoDuplicateAdmission(newCandidate, existingDifferentCourse).isValid
    )

    val existingRejected =
      listOf(existingSubmitted.first().copy(status = AdmissionStatus.REJECTED.firestoreKey))
    assertTrue(
      AcademyValidators.validateNoDuplicateAdmission(newCandidate, existingRejected).isValid
    )
  }

  @Test
  fun uniqueIdGenerator_createsDistinctFormattedAcademyIds() {
    val appIds = (1..25).map { AcademyIdGenerator.generateApplicationNumber(2026) }.toSet()
    val regIds = (1..25).map { AcademyIdGenerator.generateRegistrationNumber(2027) }.toSet()
    val stuIds = (1..25).map { AcademyIdGenerator.generateStudentId(2028) }.toSet()

    assertEquals(25, appIds.size)
    assertEquals(25, regIds.size)
    assertEquals(25, stuIds.size)
    assertTrue(appIds.all { it.startsWith("MAA-APP-2026-") })
    assertTrue(regIds.all { it.startsWith("MAA-REG-2027-") })
    assertTrue(stuIds.all { it.startsWith("MAA-STU-2028-") })
    assertNotEquals(appIds.first(), stuIds.first())
  }

  @Test
  fun admissionStatusTransitionsAndAuthorization_enforceRoleAndLifecycleRules() {
    assertTrue(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.DRAFT,
          next = AdmissionStatus.SUBMITTED,
          actorRole = UserRole.STUDENT,
        )
        .isValid
    )
    assertTrue(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.SUBMITTED,
          next = AdmissionStatus.UNDER_REVIEW,
          actorRole = UserRole.ADMIN,
        )
        .isValid
    )
    assertTrue(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.UNDER_REVIEW,
          next = AdmissionStatus.APPROVED,
          actorRole = UserRole.SUPER_ADMIN,
        )
        .isValid
    )

    // Unauthorized role cannot mark under review, approve, or reject
    assertFalse(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.SUBMITTED,
          next = AdmissionStatus.UNDER_REVIEW,
          actorRole = UserRole.STUDENT,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.UNDER_REVIEW,
          next = AdmissionStatus.APPROVED,
          actorRole = UserRole.FEMALE_TEACHER,
        )
        .isValid
    )

    // Invalid lifecycle jumps and terminal reversals are blocked
    assertFalse(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.DRAFT,
          next = AdmissionStatus.APPROVED,
          actorRole = UserRole.ADMIN,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.APPROVED,
          next = AdmissionStatus.REJECTED,
          actorRole = UserRole.SUPER_ADMIN,
        )
        .isValid
    )
    assertFalse(
      AcademyValidators.validateAdmissionStatusTransition(
          current = AdmissionStatus.REJECTED,
          next = AdmissionStatus.APPROVED,
          actorRole = UserRole.ADMIN,
        )
        .isValid
    )
  }

  @Test
  fun ruleCompliantAdmissionCreatePayload_matchesDeployedFirestoreRulesAllowList() {
    val application =
      AdmissionApplication(
        submittedByUid = "stu_uid_2",
        studentName = "Sumaiya Akter",
        fatherName = "Md. Karim",
        studentAge = 12,
        guardianName = "Mrs. Salma",
        phone = "01799887766",
        courseTitle = "Makharij",
        preferredBatchTiming = "Evening (8:00 PM)",
        gender = GenderPolicy.FEMALE_KEY,
        academicYear = 2026,
      )
    val payload =
      FirestorePayloadMapper.ruleCompliantAdmissionCreatePayload(
        application = application,
        timestampValue = "server-ts",
      )
    val expectedKeys =
      setOf(
        "studentName",
        "studentAge",
        "guardianName",
        "phone",
        "courseTitle",
        "batchTiming",
        "genderCategory",
        "status",
        "submittedByUid",
        "createdAt",
      )
    assertEquals(expectedKeys, payload.keys)
    assertEquals("pending", payload["status"])
    assertEquals("female", payload["genderCategory"])
    assertTrue(AcademyValidators.ensureNoPasswordField(payload).isValid)
  }
}
