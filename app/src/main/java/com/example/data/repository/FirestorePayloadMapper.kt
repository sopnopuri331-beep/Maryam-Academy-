package com.example.data.repository

import com.example.model.AcademyCertificate
import com.example.model.AcademySettingsRecord
import com.example.model.AdminAccountStatus
import com.example.model.AdminRoleProfile
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.AppNotification
import com.example.model.AttendanceRecord
import com.example.model.AuditLogRecord
import com.example.model.ClassScheduleRecord
import com.example.model.CourseBatchRecord
import com.example.model.DirectMessage
import com.example.model.ExamGrade
import com.example.model.ExaminationRecord
import com.example.model.FeeVerificationStatus
import com.example.model.FeedComment
import com.example.model.FemaleTeacherProfile
import com.example.model.GenderPolicy
import com.example.model.HomeworkAssignment
import com.example.model.HomeworkSubmission
import com.example.model.HomeworkSubmissionStatus
import com.example.model.MobileBankingSubmission
import com.example.model.MonthlyFeeInvoice
import com.example.model.NewsFeedPost
import com.example.model.NoticeAnnouncement
import com.example.model.QuranCourseProgram
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.StudentProfile
import com.example.model.StudentRegistrationInput
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import com.google.firebase.firestore.FieldValue

/**
 * Pure Firestore payload builders that enforce domain validation and security rules
 * (female-only policy, no passwords in Firestore, least-privilege roles, 2026–2050 years).
 */
object FirestorePayloadMapper {

  private fun requireValid(result: ValidationResult) {
    if (result is ValidationResult.Invalid) {
      throw IllegalArgumentException(result.messageEn)
    }
  }

  private fun verifiedPayload(map: Map<String, Any?>): Map<String, Any?> {
    requireValid(AcademyValidators.ensureNoPasswordField(map))
    return map
  }

  fun studentProfilePayload(
    input: StudentRegistrationInput,
    uid: String,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateStudentRegistration(input))
    require(uid.isNotBlank()) { "Authenticated student UID is required." }

    return verifiedPayload(
      mapOf(
        "uid" to uid,
        "fullName" to input.fullName.trim(),
        "fullNameBn" to input.fullNameBn.trim(),
        "email" to input.email.trim(),
        "phone" to input.phone.trim(),
        "guardianName" to input.guardianName.trim(),
        "gender" to GenderPolicy.FEMALE_KEY,
        "age" to input.age,
        "enrolledCourseId" to input.desiredCourseId.trim(),
        "enrollmentAcademicYear" to input.academicYear,
        "role" to UserRole.STUDENT.firestoreKey,
        "isActive" to true,
        "createdAt" to timestampValue,
      )
    )
  }

  fun femaleTeacherPayload(
    actorRole: UserRole?,
    profile: FemaleTeacherProfile,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(
      AcademyValidators.validateRoleAssignment(
        requesterRole = actorRole,
        targetRole = UserRole.FEMALE_TEACHER,
        isSelfAssignment = false,
      )
    )
    requireValid(AcademyValidators.validateFemaleTeacherProfile(profile))

    return verifiedPayload(
      mapOf(
        "uid" to profile.uid.trim(),
        "teacherCode" to profile.teacherCode.trim(),
        "fullName" to profile.fullName.trim(),
        "fullNameBn" to profile.fullNameBn.trim(),
        "email" to profile.email.trim(),
        "phone" to profile.phone.trim(),
        "gender" to GenderPolicy.FEMALE_KEY,
        "qualificationEn" to profile.qualificationEn.trim(),
        "qualificationBn" to profile.qualificationBn.trim(),
        "specializationTracks" to profile.specializationTracks,
        "assignedBatchIds" to profile.assignedBatchIds,
        "role" to UserRole.FEMALE_TEACHER.firestoreKey,
        "isActive" to profile.isActive,
        "joinedAcademicYear" to profile.joinedAcademicYear,
        "updatedAt" to timestampValue,
      )
    )
  }

  fun admissionPayload(
    application: AdmissionApplication,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateAdmissionApplication(application))

    return verifiedPayload(
      mapOf(
        "applicationNumber" to application.applicationNumber.trim(),
        "submittedByUid" to application.submittedByUid.trim(),
        "studentName" to application.studentName.trim(),
        "studentNameBn" to application.studentNameBn.trim(),
        "fatherName" to application.fatherName.trim(),
        "dateOfBirth" to application.dateOfBirth.trim(),
        "studentAge" to application.studentAge,
        "gender" to GenderPolicy.FEMALE_KEY,
        "permanentAddress" to application.permanentAddress.trim(),
        "presentAddress" to application.presentAddress.trim(),
        "guardianName" to application.guardianName.trim(),
        "guardianPhone" to application.guardianPhone.trim(),
        "phone" to application.phone.trim(),
        "email" to application.email.trim(),
        "courseId" to application.courseId.trim(),
        "courseTitle" to application.courseTitle.trim(),
        "preferredBatchTiming" to application.preferredBatchTiming.trim(),
        "academicYear" to application.academicYear,
        "consentAccepted" to application.consentAccepted,
        "status" to "pending",
        "createdAt" to timestampValue,
      )
    )
  }

  /**
   * Matches the currently deployed firestore.rules `admissions` create allow-list 1:1
   * without altering security rules.
   */
  fun ruleCompliantAdmissionCreatePayload(
    application: AdmissionApplication,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateAdmissionApplication(application))
    val guardianSummary =
      if (application.fatherName.isNotBlank()) {
        "${application.guardianName.trim()} (Father: ${application.fatherName.trim()})".take(120)
      } else {
        application.guardianName.trim().take(120)
      }
    return verifiedPayload(
      mapOf(
        "studentName" to application.studentName.trim().take(120),
        "studentAge" to application.studentAge.coerceIn(3, 99),
        "guardianName" to guardianSummary,
        "phone" to application.phone.trim().take(30),
        "courseTitle" to application.courseTitle.trim().take(120),
        "batchTiming" to application.preferredBatchTiming.ifBlank { "Morning (8:00 AM)" }.take(80),
        "genderCategory" to GenderPolicy.FEMALE_KEY,
        "status" to "pending",
        "submittedByUid" to application.submittedByUid.trim(),
        "createdAt" to timestampValue,
      )
    )
  }

  fun admissionReviewPayload(
    reviewerUid: String,
    reviewerRole: UserRole?,
    decision: AdmissionStatus,
    remarks: String,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    require(reviewerUid.isNotBlank()) { "Reviewer UID is required." }
    requireValid(AcademyValidators.validateAdmissionReview(reviewerRole, decision))

    val firestoreStatus =
      when (decision) {
        AdmissionStatus.APPROVED -> "approved"
        AdmissionStatus.REJECTED -> "rejected"
        else -> "pending"
      }

    return verifiedPayload(
      mapOf(
        "status" to firestoreStatus,
        "reviewRemarks" to remarks.trim(),
        "reviewedByUid" to reviewerUid.trim(),
        "reviewedAt" to timestampValue,
        "updatedAt" to timestampValue,
      )
    )
  }

  fun courseProgramPayload(
    program: QuranCourseProgram,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateCourseProgram(program))
    return verifiedPayload(
      mapOf(
        "trackKey" to program.trackKey.trim(),
        "titleEn" to program.titleEn.trim(),
        "titleBn" to program.titleBn.trim(),
        "descriptionEn" to program.descriptionEn.trim(),
        "descriptionBn" to program.descriptionBn.trim(),
        "levelLabelEn" to program.levelLabelEn.trim(),
        "levelLabelBn" to program.levelLabelBn.trim(),
        "durationMonths" to program.durationMonths,
        "monthlyFeeBdt" to program.monthlyFeeBdt,
        "defaultScheduleText" to program.defaultScheduleText.trim(),
        "assignedTeacherUid" to program.assignedTeacherUid.trim(),
        "assignedTeacherName" to program.assignedTeacherName.trim(),
        "syllabusTopics" to program.syllabusTopics,
        "academicYear" to program.academicYear,
        "isActive" to program.isActive,
        "updatedAt" to timestampValue,
      )
    )
  }

  fun classSchedulePayload(
    schedule: ClassScheduleRecord,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateClassSchedule(schedule))
    return verifiedPayload(
      mapOf(
        "courseId" to schedule.courseId.trim(),
        "courseTitle" to schedule.courseTitle.trim(),
        "batchId" to schedule.batchId.trim(),
        "batchName" to schedule.batchName.trim(),
        "teacherUid" to schedule.teacherUid.trim(),
        "teacherName" to schedule.teacherName.trim(),
        "daysOfWeek" to schedule.daysOfWeek,
        "startTimeLabel" to schedule.startTimeLabel.trim(),
        "endTimeLabel" to schedule.endTimeLabel.trim(),
        "timezone" to schedule.timezone.trim(),
        "meetingPlatform" to schedule.meetingPlatform.trim(),
        "meetingUrl" to schedule.meetingUrl.trim(),
        "academicYear" to schedule.academicYear,
        "isActive" to schedule.isActive,
        "updatedAt" to timestampValue,
      )
    )
  }

  fun attendancePayload(
    record: AttendanceRecord,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateAttendanceRecord(record))
    return verifiedPayload(
      mapOf(
        "scheduleId" to record.scheduleId.trim(),
        "courseId" to record.courseId.trim(),
        "batchId" to record.batchId.trim(),
        "studentUid" to record.studentUid.trim(),
        "studentName" to record.studentName.trim(),
        "teacherUid" to record.teacherUid.trim(),
        "dateKey" to record.dateKey.trim(),
        "status" to record.resolvedStatus().firestoreKey,
        "note" to record.note.trim(),
        "academicYear" to record.academicYear,
        "recordedAt" to timestampValue,
      )
    )
  }

  fun homeworkAssignmentPayload(
    assignment: HomeworkAssignment,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateHomeworkAssignment(assignment))
    return verifiedPayload(
      mapOf(
        "courseId" to assignment.courseId.trim(),
        "batchId" to assignment.batchId.trim(),
        "teacherUid" to assignment.teacherUid.trim(),
        "teacherName" to assignment.teacherName.trim(),
        "titleEn" to assignment.titleEn.trim(),
        "titleBn" to assignment.titleBn.trim(),
        "instructionsEn" to assignment.instructionsEn.trim(),
        "instructionsBn" to assignment.instructionsBn.trim(),
        "requiresAudioRecitation" to assignment.requiresAudioRecitation,
        "maxScore" to assignment.maxScore,
        "academicYear" to assignment.academicYear,
        "dueAt" to assignment.dueAt,
        "createdAt" to timestampValue,
      )
    )
  }

  fun homeworkSubmissionPayload(
    submission: HomeworkSubmission,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateHomeworkSubmission(submission))
    return verifiedPayload(
      mapOf(
        "assignmentId" to submission.assignmentId.trim(),
        "studentUid" to submission.studentUid.trim(),
        "studentName" to submission.studentName.trim(),
        "writtenNote" to submission.writtenNote.trim(),
        "audioDownloadUrl" to submission.audioDownloadUrl.trim(),
        "audioDurationSeconds" to submission.audioDurationSeconds,
        "status" to HomeworkSubmissionStatus.SUBMITTED.firestoreKey,
        "academicYear" to submission.academicYear,
        "submittedAt" to timestampValue,
      )
    )
  }

  fun quranProgressPayload(
    progress: QuranProgressRecord,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateQuranProgress(progress))
    return verifiedPayload(
      mapOf(
        "studentUid" to progress.studentUid.trim(),
        "teacherUid" to progress.teacherUid.trim(),
        "courseId" to progress.courseId.trim(),
        "juzNumber" to progress.juzNumber,
        "surahNumber" to progress.surahNumber,
        "surahNameEn" to progress.surahNameEn.trim(),
        "surahNameBn" to progress.surahNameBn.trim(),
        "ayahFrom" to progress.ayahFrom,
        "ayahTo" to progress.ayahTo,
        "lessonCategory" to progress.lessonCategory.trim(),
        "fluencyRating" to progress.fluencyRating,
        "tajweedNotesEn" to progress.tajweedNotesEn.trim(),
        "tajweedNotesBn" to progress.tajweedNotesBn.trim(),
        "academicYear" to progress.academicYear,
        "recordedAt" to timestampValue,
      )
    )
  }

  fun examResultPayload(
    result: StudentExamResult,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateExamResult(result))
    val grade = ExamGrade.fromPercentage(result.percentage())
    return verifiedPayload(
      mapOf(
        "examId" to result.examId.trim(),
        "examTitleEn" to result.examTitleEn.trim(),
        "examTitleBn" to result.examTitleBn.trim(),
        "studentUid" to result.studentUid.trim(),
        "studentName" to result.studentName.trim(),
        "courseId" to result.courseId.trim(),
        "teacherUid" to result.teacherUid.trim(),
        "marksObtained" to result.marksObtained,
        "totalMarks" to result.totalMarks,
        "gradeLabelEn" to grade.titleEn,
        "gradeLabelBn" to grade.titleBn,
        "remarksEn" to result.remarksEn.trim(),
        "remarksBn" to result.remarksBn.trim(),
        "academicYear" to result.academicYear,
        "publishedAt" to timestampValue,
      )
    )
  }

  fun mobilePaymentPayload(
    submission: MobileBankingSubmission,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateMobilePaymentSubmission(submission))
    return verifiedPayload(
      mapOf(
        "invoiceId" to submission.invoiceId.trim(),
        "studentUid" to submission.studentUid.trim(),
        "studentName" to submission.studentName.trim(),
        "paymentMethod" to submission.paymentMethod.trim().lowercase(),
        "transactionId" to submission.transactionId.trim().uppercase(),
        "senderLastFourDigits" to submission.senderLastFourDigits.trim(),
        "amountBdt" to submission.amountBdt,
        "billingMonth" to submission.billingMonth,
        "academicYear" to submission.academicYear,
        "status" to FeeVerificationStatus.SUBMITTED.firestoreKey,
        "submittedAt" to timestampValue,
      )
    )
  }

  fun paymentVerificationPayload(
    verifierUid: String,
    verifierRole: UserRole?,
    decision: FeeVerificationStatus,
    remarks: String,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    require(verifierUid.isNotBlank()) { "Verifier UID is required." }
    requireValid(AcademyValidators.validatePaymentVerification(verifierRole, decision))
    return verifiedPayload(
      mapOf(
        "status" to decision.firestoreKey,
        "reviewRemarks" to remarks.trim(),
        "verifiedByAdminUid" to verifierUid.trim(),
        "verifiedAt" to timestampValue,
      )
    )
  }

  fun noticePayload(
    notice: NoticeAnnouncement,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateNoticeAnnouncement(notice))
    return verifiedPayload(
      mapOf(
        "titleEn" to notice.titleEn.trim(),
        "titleBn" to notice.titleBn.trim(),
        "messageEn" to notice.messageEn.trim(),
        "messageBn" to notice.messageBn.trim(),
        "category" to notice.category.trim(),
        "targetAudienceRole" to notice.targetAudienceRole.trim(),
        "academicYear" to notice.academicYear,
        "publishedByUid" to notice.publishedByUid.trim(),
        "isPinned" to notice.isPinned,
        "createdAt" to timestampValue,
      )
    )
  }

  fun newsFeedPostPayload(
    post: NewsFeedPost,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateNewsFeedPost(post))
    return verifiedPayload(
      mapOf(
        "authorUid" to post.authorUid.trim(),
        "authorName" to post.authorName.trim(),
        "authorRole" to post.authorRole.trim(),
        "titleEn" to post.titleEn.trim(),
        "titleBn" to post.titleBn.trim(),
        "bodyEn" to post.bodyEn.trim(),
        "bodyBn" to post.bodyBn.trim(),
        "category" to post.category.trim(),
        "likesCount" to 0,
        "commentsCount" to 0,
        "likedByUids" to emptyList<String>(),
        "academicYear" to post.academicYear,
        "isPublished" to post.isPublished,
        "createdAt" to timestampValue,
      )
    )
  }

  fun feedCommentPayload(
    comment: FeedComment,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateFeedComment(comment))
    return verifiedPayload(
      mapOf(
        "postId" to comment.postId.trim(),
        "authorUid" to comment.authorUid.trim(),
        "authorName" to comment.authorName.trim(),
        "authorRole" to comment.authorRole.trim(),
        "text" to comment.text.trim(),
        "createdAt" to timestampValue,
      )
    )
  }

  fun directMessagePayload(
    message: DirectMessage,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateDirectMessage(message))
    return verifiedPayload(
      mapOf(
        "threadId" to message.threadId.trim(),
        "senderUid" to message.senderUid.trim(),
        "senderName" to message.senderName.trim(),
        "senderRole" to message.senderRole.trim(),
        "body" to message.body.trim(),
        "isRead" to false,
        "sentAt" to timestampValue,
      )
    )
  }

  fun certificatePayload(
    certificate: AcademyCertificate,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateCertificate(certificate))
    return verifiedPayload(
      mapOf(
        "certificateNumber" to certificate.certificateNumber.trim(),
        "verificationCode" to certificate.verificationCode.trim(),
        "studentUid" to certificate.studentUid.trim(),
        "studentNameEn" to certificate.studentNameEn.trim(),
        "studentNameBn" to certificate.studentNameBn.trim(),
        "courseId" to certificate.courseId.trim(),
        "courseTitleEn" to certificate.courseTitleEn.trim(),
        "courseTitleBn" to certificate.courseTitleBn.trim(),
        "finalGradeEn" to certificate.finalGradeEn.trim(),
        "finalGradeBn" to certificate.finalGradeBn.trim(),
        "academicYear" to certificate.academicYear,
        "issuedByAdminUid" to certificate.issuedByAdminUid.trim(),
        "issuedAt" to timestampValue,
        "isRevoked" to false,
      )
    )
  }

  fun notificationPayload(
    notification: AppNotification,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    require(notification.recipientUid.isNotBlank()) { "Notification recipient UID is required." }
    return verifiedPayload(
      mapOf(
        "recipientUid" to notification.recipientUid.trim(),
        "category" to notification.category.trim(),
        "titleEn" to notification.titleEn.trim(),
        "titleBn" to notification.titleBn.trim(),
        "bodyEn" to notification.bodyEn.trim(),
        "bodyBn" to notification.bodyBn.trim(),
        "deepLinkRoute" to notification.deepLinkRoute.trim(),
        "isRead" to false,
        "createdAt" to timestampValue,
      )
    )
  }

  fun homeworkReviewPayload(
    actorRole: UserRole?,
    teacherUid: String,
    assignedStudentUids: Set<String>,
    submissionStudentUid: String,
    score: Int?,
    maxScore: Int,
    feedbackEn: String,
    feedbackBn: String,
    status: HomeworkSubmissionStatus,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(
      AcademyValidators.validateTeacherHomeworkReview(
        actorRole = actorRole,
        teacherUid = teacherUid,
        assignedStudentUids = assignedStudentUids,
        submissionStudentUid = submissionStudentUid,
        score = score,
        maxScore = maxScore,
      )
    )
    return verifiedPayload(
      mapOf(
          "status" to status.firestoreKey,
          "score" to score,
          "teacherFeedbackEn" to feedbackEn.trim(),
          "teacherFeedbackBn" to feedbackBn.trim(),
          "reviewedByTeacherUid" to teacherUid.trim(),
          "reviewedAt" to timestampValue,
        )
        .filterValues { it != null }
    )
  }

  fun selfProfileUpdatePayload(
    actorUid: String,
    targetUid: String,
    existingRole: UserRole,
    requestedRole: UserRole,
    existingIsActive: Boolean,
    requestedIsActive: Boolean,
    fullName: String,
    phone: String,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(
      AcademyValidators.validateSelfProfileUpdate(
        actorUid = actorUid,
        targetUid = targetUid,
        existingRole = existingRole,
        requestedRole = requestedRole,
        existingIsActive = existingIsActive,
        requestedIsActive = requestedIsActive,
        phone = phone,
      )
    )
    require(fullName.trim().isNotEmpty()) { "Full name is required." }
    return verifiedPayload(
      mapOf(
        "fullName" to fullName.trim().take(120),
        "phone" to phone.trim().take(30),
        "updatedAt" to timestampValue,
      )
    )
  }

  fun courseBatchPayload(
    actorRole: UserRole?,
    batch: CourseBatchRecord,
    teacherGender: String = GenderPolicy.FEMALE_KEY,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateCourseBatch(actorRole, batch, teacherGender))
    return verifiedPayload(
      mapOf(
        "batchCode" to batch.batchCode.trim(),
        "batchName" to batch.batchName.trim(),
        "batchNameBn" to batch.batchNameBn.trim(),
        "courseId" to batch.courseId.trim(),
        "courseTitle" to batch.courseTitle.trim(),
        "teacherUid" to batch.teacherUid.trim(),
        "teacherName" to batch.teacherName.trim(),
        "scheduleSummary" to batch.scheduleSummary.trim(),
        "meetingUrl" to batch.meetingUrl.trim(),
        "academicYear" to batch.academicYear,
        "maxCapacity" to batch.maxCapacity,
        "isActive" to batch.isActive,
        "updatedAt" to timestampValue,
      )
    )
  }

  fun studentAdminUpdatePayload(
    actorRole: UserRole?,
    student: StudentProfile,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateStudentManagementUpdate(actorRole, student))
    return verifiedPayload(
      mapOf(
        "studentCode" to student.studentCode.trim(),
        "fullName" to student.fullName.trim(),
        "fullNameBn" to student.fullNameBn.trim(),
        "email" to student.email.trim(),
        "phone" to student.phone.trim(),
        "guardianName" to student.guardianName.trim(),
        "gender" to GenderPolicy.FEMALE_KEY,
        "enrolledCourseId" to student.enrolledCourseId.trim(),
        "enrolledCourseTitle" to student.enrolledCourseTitle.trim(),
        "batchId" to student.batchId.trim(),
        "batchName" to student.batchName.trim(),
        "enrollmentAcademicYear" to student.enrollmentAcademicYear,
        "role" to UserRole.STUDENT.firestoreKey,
        "isActive" to student.isActive,
        "updatedAt" to timestampValue,
      )
    )
  }

  fun monthlyFeeInvoicePayload(
    actorRole: UserRole?,
    invoice: MonthlyFeeInvoice,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateMonthlyInvoiceCreation(actorRole, invoice))
    return verifiedPayload(
      mapOf(
        "studentUid" to invoice.studentUid.trim(),
        "studentName" to invoice.studentName.trim(),
        "courseId" to invoice.courseId.trim(),
        "courseTitle" to invoice.courseTitle.trim(),
        "billingMonth" to invoice.billingMonth,
        "academicYear" to invoice.academicYear,
        "amountBdt" to invoice.amountBdt,
        "status" to FeeVerificationStatus.UNPAID.firestoreKey,
        "createdAt" to timestampValue,
        "updatedAt" to timestampValue,
      )
    )
  }

  fun examinationSchedulePayload(
    actorRole: UserRole?,
    exam: ExaminationRecord,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateExaminationSchedule(actorRole, exam))
    return verifiedPayload(
      mapOf(
        "titleEn" to exam.titleEn.trim(),
        "titleBn" to exam.titleBn.trim(),
        "courseId" to exam.courseId.trim(),
        "batchId" to exam.batchId.trim(),
        "academicYear" to exam.academicYear,
        "totalMarks" to exam.totalMarks,
        "passMarks" to exam.passMarks,
        "examType" to exam.examType.trim(),
        "isPublished" to exam.isPublished,
        "createdByUid" to exam.createdByUid.trim(),
        "createdAt" to timestampValue,
      )
    )
  }

  fun academySettingsPayload(
    actorUid: String,
    actorRole: UserRole?,
    settings: AcademySettingsRecord,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateAcademySettings(actorUid, actorRole, settings))
    return verifiedPayload(
      mapOf(
        "academyNameEn" to settings.academyNameEn.trim(),
        "academyNameBn" to settings.academyNameBn.trim(),
        "activeAcademicYear" to settings.activeAcademicYear,
        "enabledAcademicYears" to settings.enabledAcademicYears.distinct().sorted(),
        "bkashMerchantNumber" to settings.bkashMerchantNumber.trim(),
        "nagadMerchantNumber" to settings.nagadMerchantNumber.trim(),
        "paymentInstructionsEn" to settings.paymentInstructionsEn.trim(),
        "paymentInstructionsBn" to settings.paymentInstructionsBn.trim(),
        "femaleOnlyPolicyEnforced" to settings.femaleOnlyPolicyEnforced,
        "admissionsOpen" to settings.admissionsOpen,
        "superAdminLockEnabled" to settings.superAdminLockEnabled,
        "updatedByUid" to actorUid.trim(),
        "updatedAt" to timestampValue,
      )
    )
  }

  fun adminRoleMutationPayload(
    actorUid: String,
    actorRole: UserRole?,
    actorIsActive: Boolean,
    targetAdmin: AdminRoleProfile,
    newStatus: AdminAccountStatus,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(
      AcademyValidators.validateAdminAccountMutation(
        actorUid = actorUid,
        actorRole = actorRole,
        actorIsActive = actorIsActive,
        targetAdmin = targetAdmin,
        newStatus = newStatus,
      )
    )
    val resolvedRole = targetAdmin.resolvedAdminRole() ?: UserRole.ADMIN
    val isActive = newStatus == AdminAccountStatus.ACTIVE
    return verifiedPayload(
      mapOf(
        "uid" to targetAdmin.uid.trim(),
        "fullName" to targetAdmin.fullName.trim(),
        "fullNameBn" to targetAdmin.fullNameBn.trim(),
        "email" to targetAdmin.email.trim(),
        "role" to resolvedRole.firestoreKey,
        "permissionsScope" to targetAdmin.permissionsScope.distinct(),
        "accountStatus" to newStatus.firestoreKey,
        "isActive" to isActive,
        "assignedByUid" to actorUid.trim(),
        "updatedAt" to timestampValue,
      )
    )
  }

  fun auditLogPayload(
    entry: AuditLogRecord,
    timestampValue: Any = FieldValue.serverTimestamp(),
  ): Map<String, Any?> {
    requireValid(AcademyValidators.validateAuditLogEntry(entry))
    return verifiedPayload(
      mapOf(
        "actorUid" to entry.actorUid.trim(),
        "actorName" to entry.actorName.trim(),
        "actorRole" to entry.actorRole.trim(),
        "actionType" to entry.actionType.trim(),
        "targetCollection" to entry.targetCollection.trim(),
        "targetDocumentId" to entry.targetDocumentId.trim(),
        "summaryEn" to entry.summaryEn.trim(),
        "summaryBn" to entry.summaryBn.trim(),
        "severity" to entry.resolvedSeverity().key,
        "isSecurityEvent" to entry.isSecurityEvent,
        "academicYear" to entry.academicYear,
        "createdAt" to timestampValue,
      )
    )
  }
}
