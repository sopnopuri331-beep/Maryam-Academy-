package com.example.validation

import com.example.model.AcademicYearCatalog
import com.example.model.AcademyCertificate
import com.example.model.AcademySettingsRecord
import com.example.model.AdminAccountStatus
import com.example.model.AdminPermission
import com.example.model.AdminRoleProfile
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.AttendanceRecord
import com.example.model.AuditLogRecord
import com.example.model.ClassScheduleRecord
import com.example.model.CourseBatchRecord
import com.example.model.CourseTrackType
import com.example.model.DirectMessage
import com.example.model.ExaminationRecord
import com.example.model.FeeVerificationStatus
import com.example.model.FeedComment
import com.example.model.FemaleTeacherProfile
import com.example.model.GenderPolicy
import com.example.model.HomeworkAssignment
import com.example.model.HomeworkSubmission
import com.example.model.MobileBankingSubmission
import com.example.model.MonthlyFeeInvoice
import com.example.model.NewsFeedPost
import com.example.model.NoticeAnnouncement
import com.example.model.PaymentMethod
import com.example.model.QuranCourseProgram
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.StudentProfile
import com.example.model.StudentRegistrationInput
import com.example.model.UserRole

sealed interface ValidationResult {
  data object Valid : ValidationResult

  data class Invalid(
    val messageEn: String,
    val messageBn: String = messageEn,
  ) : ValidationResult

  val isValid: Boolean
    get() = this is Valid
}

object AcademyValidators {
  private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
  private val PHONE_REGEX = Regex("^[+]?[0-9\\s-]{7,20}$")
  private val TRX_ID_REGEX = Regex("^[A-Za-z0-9]{6,24}$")
  private val LAST_FOUR_DIGITS_REGEX = Regex("^[0-9]{4}$")
  private val DATE_KEY_REGEX = Regex("^20[2-5][0-9]-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$")
  private val DOB_REGEX = Regex("^(19[4-9][0-9]|20[0-2][0-9])-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$")

  fun validateAcademicYear(year: Int): ValidationResult {
    return if (AcademicYearCatalog.isSupportedYear(year)) {
      ValidationResult.Valid
    } else {
      ValidationResult.Invalid(
        messageEn =
          "Academic year must be between ${AcademicYearCatalog.MIN_ACADEMIC_YEAR} and ${AcademicYearCatalog.MAX_ACADEMIC_YEAR}.",
        messageBn =
          "শিক্ষাবর্ষ অবশ্যই ২০২৬ থেকে ২০৫০ সালের মধ্যে হতে হবে।",
      )
    }
  }

  fun validateFemaleOnlyEligibility(gender: String, roleLabel: String): ValidationResult {
    return if (GenderPolicy.isFemale(gender)) {
      ValidationResult.Valid
    } else {
      ValidationResult.Invalid(
        messageEn = "Only female $roleLabel are permitted at Maryam Adorso Academy.",
        messageBn = "মরিয়ম আদর্শ একাডেমিতে শুধুমাত্র মহিলা ও ছাত্রীরা অনুমোদিত।",
      )
    }
  }

  fun validateRoleAssignment(
    requesterRole: UserRole?,
    targetRole: UserRole,
    isSelfAssignment: Boolean,
  ): ValidationResult {
    if (isSelfAssignment && targetRole != UserRole.STUDENT) {
      return ValidationResult.Invalid(
        messageEn = "Security violation: users cannot assign or escalate their own role.",
        messageBn = "নিরাপত্তা নীতি: ব্যবহারকারীরা নিজেরা নিজেদের পদবী বা রোল পরিবর্তন করতে পারবেন না।",
      )
    }
    return when (targetRole) {
      UserRole.STUDENT -> ValidationResult.Valid
      UserRole.FEMALE_TEACHER -> {
        if (requesterRole == UserRole.ADMIN || requesterRole == UserRole.SUPER_ADMIN) {
          ValidationResult.Valid
        } else {
          ValidationResult.Invalid(
            messageEn = "Only authorized administrators may assign Female Teacher roles.",
            messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন মহিলা শিক্ষিকা রোল নির্ধারণ করতে পারবেন।",
          )
        }
      }
      UserRole.ADMIN -> {
        if (requesterRole == UserRole.SUPER_ADMIN) {
          ValidationResult.Valid
        } else {
          ValidationResult.Invalid(
            messageEn = "Only Super Admin may create or manage Admin accounts.",
            messageBn = "শুধুমাত্র সুপার অ্যাডমিন অ্যাডমিন অ্যাকাউন্ট তৈরি বা পরিচালনা করতে পারবেন।",
          )
        }
      }
      UserRole.SUPER_ADMIN -> {
        if (requesterRole == UserRole.SUPER_ADMIN) {
          ValidationResult.Valid
        } else {
          ValidationResult.Invalid(
            messageEn = "Only Super Admin may assign Super Admin privileges.",
            messageBn = "শুধুমাত্র সুপার অ্যাডমিন এই পদবী প্রদান করতে পারবেন।",
          )
        }
      }
    }
  }

  fun validateStudentRegistration(input: StudentRegistrationInput): ValidationResult {
    if (input.fullName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Student full name must be between 2 and 120 characters.",
        messageBn = "শিক্ষার্থীর পূর্ণ নাম ২ থেকে ১২০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    if (!EMAIL_REGEX.matches(input.email.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Please enter a valid email address.",
        messageBn = "সঠিক ইমেইল ঠিকানা লিখুন।",
      )
    }
    if (!PHONE_REGEX.matches(input.phone.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Please enter a valid contact phone number.",
        messageBn = "সঠিক মোবাইল বা হোয়াটসঅ্যাপ নম্বর লিখুন।",
      )
    }
    if (input.guardianName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Guardian name is required (2–120 characters).",
        messageBn = "অভিভাবকের নাম আবশ্যক (২–১২০ অক্ষর)।",
      )
    }
    if (input.age !in 4..85) {
      return ValidationResult.Invalid(
        messageEn = "Student age must be between 4 and 85.",
        messageBn = "শিক্ষার্থীর বয়স ৪ থেকে ৮৫ বছরের মধ্যে হতে হবে।",
      )
    }
    validateFemaleOnlyEligibility(input.gender, "students").let {
      if (!it.isValid) return it
    }
    return validateAcademicYear(input.academicYear)
  }

  fun validateFemaleTeacherProfile(profile: FemaleTeacherProfile): ValidationResult {
    if (profile.fullName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Teacher name must be between 2 and 120 characters.",
        messageBn = "শিক্ষিকার নাম ২ থেকে ১২০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    if (!EMAIL_REGEX.matches(profile.email.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Please provide a valid teacher email address.",
        messageBn = "শিক্ষিকার সঠিক ইমেইল দিন।",
      )
    }
    validateFemaleOnlyEligibility(profile.gender, "teachers").let {
      if (!it.isValid) return it
    }
    if (profile.specializationTracks.isEmpty() ||
      profile.specializationTracks.any { CourseTrackType.fromKey(it) == null }
    ) {
      return ValidationResult.Invalid(
        messageEn = "Teacher profile must include valid Quran specialization tracks.",
        messageBn = "সঠিক কুরআন শিক্ষাদান বিভাগ নির্বাচন করুন।",
      )
    }
    return validateAcademicYear(profile.joinedAcademicYear)
  }

  fun validateAdmissionApplication(application: AdmissionApplication): ValidationResult {
    if (application.submittedByUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Authenticated applicant UID is required.",
        messageBn = "আবেদনকারীর অ্যাকাউন্ট যাচাই আবশ্যক।",
      )
    }
    if (application.studentName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Student name must be 2–120 characters.",
        messageBn = "শিক্ষার্থীর নাম ২–১২০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    if (application.studentAge !in 4..85) {
      return ValidationResult.Invalid(
        messageEn = "Student age must be between 4 and 85.",
        messageBn = "শিক্ষার্থীর বয়স ৪ থেকে ৮৫ বছরের মধ্যে হতে হবে।",
      )
    }
    validateFemaleOnlyEligibility(application.gender, "students").let {
      if (!it.isValid) return it
    }
    if (application.guardianName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Guardian name is required.",
        messageBn = "অভিভাবকের নাম আবশ্যক।",
      )
    }
    if (!PHONE_REGEX.matches(application.phone.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Valid phone number is required.",
        messageBn = "সঠিক ফোন নম্বর দিন।",
      )
    }
    if (application.courseTitle.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Please select a valid Quran course.",
        messageBn = "একটি সঠিক কুরআন কোর্স নির্বাচন করুন।",
      )
    }
    return validateAcademicYear(application.academicYear)
  }

  fun validateFullAdmissionForm(application: AdmissionApplication): ValidationResult {
    validateAdmissionApplication(application).let { if (!it.isValid) return it }

    if (application.fatherName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Father's name is required (2–120 characters).",
        messageBn = "পিতার নাম আবশ্যক (২–১২০ অক্ষর)।",
      )
    }
    if (!DOB_REGEX.matches(application.dateOfBirth.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Enter a valid Date of Birth in YYYY-MM-DD format.",
        messageBn = "জন্ম তারিখ YYYY-MM-DD ফরম্যাটে সঠিকভাবে লিখুন।",
      )
    }
    if (application.permanentAddress.trim().length !in 5..250) {
      return ValidationResult.Invalid(
        messageEn = "Permanent address is required (5–250 characters).",
        messageBn = "স্থায়ী ঠিকানা আবশ্যক (৫–২৫০ অক্ষর)।",
      )
    }
    if (application.presentAddress.trim().length !in 5..250) {
      return ValidationResult.Invalid(
        messageEn = "Present address is required (5–250 characters).",
        messageBn = "বর্তমান ঠিকানা আবশ্যক (৫–২৫০ অক্ষর)।",
      )
    }
    if (!EMAIL_REGEX.matches(application.email.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Please enter a valid email address.",
        messageBn = "সঠিক ইমেইল ঠিকানা লিখুন।",
      )
    }
    if (application.guardianPhone.isNotBlank() &&
      !PHONE_REGEX.matches(application.guardianPhone.trim())
    ) {
      return ValidationResult.Invalid(
        messageEn = "Guardian contact number format is invalid.",
        messageBn = "অভিভাবকের যোগাযোগ নম্বরটি সঠিক নয়।",
      )
    }
    if (!application.consentAccepted) {
      return ValidationResult.Invalid(
        messageEn = "Please accept the female student admission consent & academy declaration.",
        messageBn = "ভর্তির ঘোষণাপত্র এবং সম্মতি চিহ্নিত করা আবশ্যক।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateNoDuplicateAdmission(
    candidate: AdmissionApplication,
    existingApplications: List<AdmissionApplication>,
  ): ValidationResult {
    val candidateEmail = candidate.email.trim().lowercase()
    val candidatePhone = candidate.phone.trim().filter { it.isDigit() }
    val candidateCourse = candidate.courseTitle.trim().lowercase()

    val hasActiveDuplicate =
      existingApplications.any { existing ->
        if (existing.id.isNotBlank() && existing.id == candidate.id) return@any false
        val status = existing.resolvedStatus()
        if (status == AdmissionStatus.REJECTED || status == AdmissionStatus.DRAFT) return@any false
        val sameCourse = existing.courseTitle.trim().lowercase() == candidateCourse
        val sameEmail =
          candidateEmail.isNotEmpty() && existing.email.trim().lowercase() == candidateEmail
        val existingPhoneDigits = existing.phone.trim().filter { it.isDigit() }
        val samePhone =
          candidatePhone.length >= 6 && existingPhoneDigits == candidatePhone
        sameCourse && (sameEmail || samePhone)
      }

    return if (hasActiveDuplicate) {
      ValidationResult.Invalid(
        messageEn =
          "An active admission application already exists for this student and course.",
        messageBn =
          "এই শিক্ষার্থী ও কোর্সের জন্য ইতিমধ্যে একটি সক্রিয় ভর্তি আবেদন জমা রয়েছে।",
      )
    } else {
      ValidationResult.Valid
    }
  }

  fun validateAdmissionStatusTransition(
    current: AdmissionStatus,
    next: AdmissionStatus,
    actorRole: UserRole?,
  ): ValidationResult {
    if (next in setOf(AdmissionStatus.UNDER_REVIEW, AdmissionStatus.APPROVED, AdmissionStatus.REJECTED)) {
      validateAdmissionReview(actorRole, next).let { if (!it.isValid) return it }
    }
    if (!current.canTransitionTo(next)) {
      return ValidationResult.Invalid(
        messageEn = "Invalid admission status transition from ${current.labelEn} to ${next.labelEn}.",
        messageBn = "${current.labelBn} অবস্থা থেকে ${next.labelBn} অবস্থায় পরিবর্তন অনুমোদিত নয়।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateAdmissionReview(
    reviewerRole: UserRole?,
    newStatus: AdmissionStatus,
  ): ValidationResult {
    if (reviewerRole != UserRole.ADMIN && reviewerRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators may review, approve, or reject admissions.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন ভর্তি আবেদন পর্যালোচনা, অনুমোদন বা বাতিল করতে পারবেন।",
      )
    }
    if (newStatus != AdmissionStatus.UNDER_REVIEW &&
      newStatus != AdmissionStatus.APPROVED &&
      newStatus != AdmissionStatus.REJECTED
    ) {
      return ValidationResult.Invalid(
        messageEn = "Review decision must be Under Review, Approved, or Rejected.",
        messageBn = "পর্যালোচনার সিদ্ধান্ত অবশ্যই পর্যালোচনাধীন, অনুমোদিত বা বাতিল হতে হবে।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateCourseProgram(course: QuranCourseProgram): ValidationResult {
    if (course.resolvedTrack() == null) {
      return ValidationResult.Invalid(
        messageEn = "Unsupported Quran course track.",
        messageBn = "অননুমোদিত কুরআন কোর্স বিভাগ।",
      )
    }
    if (course.titleEn.trim().length !in 2..120 || course.titleBn.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Course requires both English and Bengali titles (2–120 chars).",
        messageBn = "কোর্সের ইংরেজি ও বাংলা উভয় শিরোনাম আবশ্যক।",
      )
    }
    if (course.durationMonths !in 1..60 || course.monthlyFeeBdt < 0) {
      return ValidationResult.Invalid(
        messageEn = "Course duration (1–60 months) and non-negative monthly fee are required.",
        messageBn = "সঠিক কোর্স মেয়াদ ও মাসিক ফি নির্ধারণ করুন।",
      )
    }
    return validateAcademicYear(course.academicYear)
  }

  fun validateClassSchedule(schedule: ClassScheduleRecord): ValidationResult {
    if (schedule.courseId.isBlank() || schedule.teacherUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Course ID and female teacher UID are required for class schedules.",
        messageBn = "ক্লাস রুটিনের জন্য কোর্স ও শিক্ষিকার তথ্য আবশ্যক।",
      )
    }
    if (schedule.daysOfWeek.isEmpty() || schedule.startTimeLabel.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Select at least one class day and start time.",
        messageBn = "কমপক্ষে একটি দিন এবং ক্লাস শুরুর সময় নির্বাচন করুন।",
      )
    }
    val url = schedule.meetingUrl.trim()
    if (url.isNotEmpty() && !url.startsWith("https://")) {
      return ValidationResult.Invalid(
        messageEn = "Class meeting link must use a secure HTTPS URL.",
        messageBn = "ক্লাসের মিটিং লিংক অবশ্যই নিরাপদ HTTPS হতে হবে।",
      )
    }
    return validateAcademicYear(schedule.academicYear)
  }

  fun validateAttendanceRecord(record: AttendanceRecord): ValidationResult {
    if (record.studentUid.isBlank() || record.teacherUid.isBlank() || record.courseId.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Student, teacher, and course IDs are required for attendance.",
        messageBn = "উপস্থিতির জন্য শিক্ষার্থী, শিক্ষিকা ও কোর্সের তথ্য আবশ্যক।",
      )
    }
    if (!DATE_KEY_REGEX.matches(record.dateKey.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Attendance date must follow YYYY-MM-DD format (2026–2050).",
        messageBn = "উপস্থিতির তারিখ YYYY-MM-DD ফরম্যাটে হতে হবে।",
      )
    }
    return validateAcademicYear(record.academicYear)
  }

  fun validateHomeworkAssignment(assignment: HomeworkAssignment): ValidationResult {
    if (assignment.courseId.isBlank() || assignment.teacherUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Course and teacher IDs are required.",
        messageBn = "কোর্স ও শিক্ষিকার তথ্য আবশ্যক।",
      )
    }
    if (assignment.titleEn.trim().length !in 2..140) {
      return ValidationResult.Invalid(
        messageEn = "Assignment title must be 2–140 characters.",
        messageBn = "বাড়ির কাজের শিরোনাম ২–১৪০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    if (assignment.maxScore !in 1..1000) {
      return ValidationResult.Invalid(
        messageEn = "Assignment max score must be between 1 and 1000.",
        messageBn = "সর্বোচ্চ নম্বর ১ থেকে ১০০০-এর মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(assignment.academicYear)
  }

  fun validateHomeworkSubmission(submission: HomeworkSubmission): ValidationResult {
    if (submission.assignmentId.isBlank() || submission.studentUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Assignment ID and student UID are required.",
        messageBn = "অ্যাসাইনমেন্ট এবং শিক্ষার্থীর তথ্য আবশ্যক।",
      )
    }
    val hasNote = submission.writtenNote.trim().isNotEmpty()
    val hasAudio = submission.audioDownloadUrl.trim().isNotEmpty()
    if (!hasNote && !hasAudio) {
      return ValidationResult.Invalid(
        messageEn = "Provide either an audio recitation or written note.",
        messageBn = "তিলাওয়াত অডিও অথবা লিখিত নোট জমা দিন।",
      )
    }
    if (hasAudio && !submission.audioDownloadUrl.trim().startsWith("https://")) {
      return ValidationResult.Invalid(
        messageEn = "Audio assignment URL must be a secure HTTPS link.",
        messageBn = "অডিও অ্যাসাইনমেন্ট লিংক অবশ্যই HTTPS হতে হবে।",
      )
    }
    if (submission.audioDurationSeconds !in 0..3600) {
      return ValidationResult.Invalid(
        messageEn = "Audio duration must not exceed 60 minutes.",
        messageBn = "অডিও রেকর্ডিং সর্বোচ্চ ৬০ মিনিটের মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(submission.academicYear)
  }

  fun validateQuranProgress(progress: QuranProgressRecord): ValidationResult {
    if (progress.studentUid.isBlank() || progress.teacherUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Student and teacher UIDs are required.",
        messageBn = "শিক্ষার্থী ও শিক্ষিকার তথ্য আবশ্যক।",
      )
    }
    if (progress.juzNumber !in 1..30) {
      return ValidationResult.Invalid(
        messageEn = "Juz (Para) number must be between 1 and 30.",
        messageBn = "পারা নম্বর ১ থেকে ৩০-এর মধ্যে হতে হবে।",
      )
    }
    if (progress.surahNumber !in 1..114) {
      return ValidationResult.Invalid(
        messageEn = "Surah number must be between 1 and 114.",
        messageBn = "সূরা নম্বর ১ থেকে ১১৪-এর মধ্যে হতে হবে।",
      )
    }
    if (progress.ayahFrom < 1 || progress.ayahTo < progress.ayahFrom) {
      return ValidationResult.Invalid(
        messageEn = "Ayah range is invalid (start Ayah >= 1 and end Ayah >= start Ayah).",
        messageBn = "আয়াত সংখ্যা সঠিক নয়।",
      )
    }
    if (progress.fluencyRating !in 1..5) {
      return ValidationResult.Invalid(
        messageEn = "Fluency rating must be between 1 and 5.",
        messageBn = "তিলাওয়াত রেটিং ১ থেকে ৫-এর মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(progress.academicYear)
  }

  fun validateExamResult(result: StudentExamResult): ValidationResult {
    if (result.examId.isBlank() || result.studentUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Exam ID and student UID are required.",
        messageBn = "পরীক্ষা ও শিক্ষার্থীর তথ্য আবশ্যক।",
      )
    }
    if (result.totalMarks !in 1..1000) {
      return ValidationResult.Invalid(
        messageEn = "Total marks must be between 1 and 1000.",
        messageBn = "মোট নম্বর ১ থেকে ১০০০-এর মধ্যে হতে হবে।",
      )
    }
    if (result.marksObtained !in 0..result.totalMarks) {
      return ValidationResult.Invalid(
        messageEn = "Marks obtained must be between 0 and ${result.totalMarks}.",
        messageBn = "প্রাপ্ত নম্বর ০ থেকে ${result.totalMarks}-এর মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(result.academicYear)
  }

  fun validateMobilePaymentSubmission(submission: MobileBankingSubmission): ValidationResult {
    if (submission.studentUid.isBlank() || submission.invoiceId.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Student UID and monthly fee invoice ID are required.",
        messageBn = "শিক্ষার্থী ও মাসিক ফি ইনভয়েস আইডি আবশ্যক।",
      )
    }
    if (PaymentMethod.fromKey(submission.paymentMethod) == null) {
      return ValidationResult.Invalid(
        messageEn = "Payment method must be bKash or Nagad.",
        messageBn = "পেমেন্ট মাধ্যম অবশ্যই বিকাশ বা নগদ হতে হবে।",
      )
    }
    if (!TRX_ID_REGEX.matches(submission.transactionId.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Enter a valid alphanumeric bKash/Nagad Transaction ID (6–24 characters).",
        messageBn = "সঠিক বিকাশ/নগদ ট্রানজেকশন আইডি (৬–২৪ অক্ষর) লিখুন।",
      )
    }
    if (submission.senderLastFourDigits.isNotBlank() &&
      !LAST_FOUR_DIGITS_REGEX.matches(submission.senderLastFourDigits.trim())
    ) {
      return ValidationResult.Invalid(
        messageEn = "Provide only the last 4 digits of the sender wallet number.",
        messageBn = "প্রেরকের নম্বরের শুধুমাত্র শেষ ৪টি সংখ্যা লিখুন।",
      )
    }
    if (submission.amountBdt !in 1..100_000) {
      return ValidationResult.Invalid(
        messageEn = "Payment amount must be a positive BDT value.",
        messageBn = "টাকার পরিমাণ সঠিক হতে হবে।",
      )
    }
    if (submission.billingMonth !in 1..12) {
      return ValidationResult.Invalid(
        messageEn = "Billing month must be between 1 and 12.",
        messageBn = "বিলিং মাস ১ থেকে ১২-এর মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(submission.academicYear)
  }

  fun validatePaymentVerification(
    verifierRole: UserRole?,
    decision: FeeVerificationStatus,
  ): ValidationResult {
    if (verifierRole != UserRole.ADMIN && verifierRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators may verify bKash or Nagad payments.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন পেমেন্ট যাচাই করতে পারবেন।",
      )
    }
    if (decision != FeeVerificationStatus.VERIFIED && decision != FeeVerificationStatus.REJECTED) {
      return ValidationResult.Invalid(
        messageEn = "Verification decision must be Verified or Rejected.",
        messageBn = "যাচাইয়ের সিদ্ধান্ত যাচাইকৃত বা বাতিলকৃত হতে হবে।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateNoticeAnnouncement(notice: NoticeAnnouncement): ValidationResult {
    if (notice.titleEn.trim().length !in 2..160 || notice.messageEn.trim().length !in 2..2000) {
      return ValidationResult.Invalid(
        messageEn = "Notice title and message must be within valid length limits.",
        messageBn = "নোটিশের শিরোনাম ও বিবরণ সঠিক দৈর্ঘ্যের মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(notice.academicYear)
  }

  fun validateNewsFeedPost(post: NewsFeedPost): ValidationResult {
    if (post.authorUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Post author UID is required.",
        messageBn = "পোস্ট লেখকের তথ্য আবশ্যক।",
      )
    }
    if (post.titleEn.trim().length !in 2..160 || post.bodyEn.trim().length !in 2..4000) {
      return ValidationResult.Invalid(
        messageEn = "Post title and body are required.",
        messageBn = "পোস্টের শিরোনাম ও মূল লেখা আবশ্যক।",
      )
    }
    return validateAcademicYear(post.academicYear)
  }

  fun validateFeedComment(comment: FeedComment): ValidationResult {
    if (comment.postId.isBlank() || comment.authorUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Post ID and author UID are required.",
        messageBn = "পোস্ট ও লেখকের তথ্য আবশ্যক।",
      )
    }
    if (comment.text.trim().length !in 1..1000) {
      return ValidationResult.Invalid(
        messageEn = "Comment must be 1–1000 characters.",
        messageBn = "মন্তব্য ১ থেকে ১০০০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateDirectMessage(message: DirectMessage): ValidationResult {
    if (message.threadId.isBlank() || message.senderUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Thread ID and sender UID are required.",
        messageBn = "চ্যাট থ্রেড ও প্রেরকের তথ্য আবশ্যক।",
      )
    }
    if (message.body.trim().length !in 1..2000) {
      return ValidationResult.Invalid(
        messageEn = "Message text must be 1–2000 characters.",
        messageBn = "বার্তা ১ থেকে ২০০০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateCertificate(certificate: AcademyCertificate): ValidationResult {
    if (certificate.certificateNumber.trim().isEmpty() ||
      certificate.studentUid.isBlank() ||
      certificate.issuedByAdminUid.isBlank()
    ) {
      return ValidationResult.Invalid(
        messageEn = "Certificate number, student UID, and issuing admin UID are required.",
        messageBn = "সার্টিফিকেট নম্বর, শিক্ষার্থী এবং অনুমোদনকারী অ্যাডমিনের তথ্য আবশ্যক।",
      )
    }
    return validateAcademicYear(certificate.academicYear)
  }

  fun ensureNoPasswordField(payload: Map<String, Any?>): ValidationResult {
    val forbiddenKeys = setOf("password", "pass", "pwd", "passwordhash", "pin")
    val hasForbidden =
      payload.keys.any { key -> forbiddenKeys.contains(key.trim().lowercase()) }
    return if (hasForbidden) {
      ValidationResult.Invalid(
        messageEn = "Security violation: passwords or PINs must never be stored in Firestore.",
        messageBn = "নিরাপত্তা নীতি: পাসওয়ার্ড বা পিন কখনোই Firestore-এ সংরক্ষণ করা যাবে না।",
      )
    } else {
      ValidationResult.Valid
    }
  }

  fun validateStudentRecordAccess(
    actorUid: String,
    actorRole: UserRole?,
    targetStudentUid: String,
    teacherAssignedStudentUids: Set<String> = emptySet(),
  ): ValidationResult {
    if (actorUid.isBlank() || actorRole == null || targetStudentUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Authenticated session and target student UID are required.",
        messageBn = "যাচাইকৃত লগইন ও শিক্ষার্থীর আইডি আবশ্যক।",
      )
    }
    return when (actorRole) {
      UserRole.STUDENT ->
        if (actorUid == targetStudentUid) {
          ValidationResult.Valid
        } else {
          ValidationResult.Invalid(
            messageEn = "Access denied: students may access only their own private records.",
            messageBn = "অনুমতি নেই: শিক্ষার্থীরা শুধুমাত্র নিজেদের ব্যক্তিগত তথ্য দেখতে পারবেন।",
          )
        }
      UserRole.FEMALE_TEACHER ->
        if (targetStudentUid in teacherAssignedStudentUids) {
          ValidationResult.Valid
        } else {
          ValidationResult.Invalid(
            messageEn =
              "Access denied: female teachers can access only their assigned students.",
            messageBn =
              "অনুমতি নেই: শিক্ষিকারা শুধুমাত্র তাঁদের নির্ধারিত ছাত্রীদের তথ্য দেখতে পারবেন।",
          )
        }
      UserRole.ADMIN, UserRole.SUPER_ADMIN -> ValidationResult.Valid
    }
  }

  fun validateTeacherOperationalScope(
    actorRole: UserRole?,
    actorUid: String,
    targetStudentUid: String,
    assignedStudentUids: Set<String>,
  ): ValidationResult {
    if (actorUid.isBlank() || actorRole == null) {
      return ValidationResult.Invalid(
        messageEn = "Authenticated staff account is required.",
        messageBn = "অনুমোদিত অ্যাকাউন্টে লগইন আবশ্যক।",
      )
    }
    return when (actorRole) {
      UserRole.ADMIN, UserRole.SUPER_ADMIN -> ValidationResult.Valid
      UserRole.FEMALE_TEACHER ->
        if (targetStudentUid.isNotBlank() && targetStudentUid in assignedStudentUids) {
          ValidationResult.Valid
        } else {
          ValidationResult.Invalid(
            messageEn =
              "Access denied: this student is not assigned to your class or batch.",
            messageBn =
              "অনুমতি নেই: এই শিক্ষার্থী আপনার নির্ধারিত ব্যাচে অন্তর্ভুক্ত নয়।",
          )
        }
      UserRole.STUDENT ->
        ValidationResult.Invalid(
          messageEn = "Students cannot perform teacher or administrative updates.",
          messageBn = "শিক্ষার্থীরা শিক্ষিকা বা প্রশাসনিক পরিবর্তন করতে পারবেন না।",
        )
    }
  }

  fun validateSelfProfileUpdate(
    actorUid: String,
    targetUid: String,
    existingRole: UserRole,
    requestedRole: UserRole,
    existingIsActive: Boolean,
    requestedIsActive: Boolean,
    phone: String,
  ): ValidationResult {
    if (actorUid.isBlank() || actorUid != targetUid) {
      return ValidationResult.Invalid(
        messageEn = "Access denied: users can update only their own profile settings.",
        messageBn = "অনুমতি নেই: ব্যবহারকারীরা কেবল নিজের প্রোফাইল হালনাগাদ করতে পারবেন।",
      )
    }
    if (requestedRole != existingRole) {
      return ValidationResult.Invalid(
        messageEn = "Security violation: users cannot change their own role.",
        messageBn = "নিরাপত্তা নীতি: ব্যবহারকারীরা নিজের পদবী বা রোল পরিবর্তন করতে পারবেন না।",
      )
    }
    if (requestedIsActive != existingIsActive) {
      return ValidationResult.Invalid(
        messageEn = "Security violation: users cannot modify account activation status.",
        messageBn = "নিরাপত্তা নীতি: অ্যাকাউন্টের সক্রিয় অবস্থা পরিবর্তন করা যাবে না।",
      )
    }
    if (phone.isNotBlank() && !PHONE_REGEX.matches(phone.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Please enter a valid contact phone number.",
        messageBn = "সঠিক মোবাইল নম্বর লিখুন।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateTeacherHomeworkReview(
    actorRole: UserRole?,
    teacherUid: String,
    assignedStudentUids: Set<String>,
    submissionStudentUid: String,
    score: Int?,
    maxScore: Int,
  ): ValidationResult {
    validateTeacherOperationalScope(
        actorRole = actorRole,
        actorUid = teacherUid,
        targetStudentUid = submissionStudentUid,
        assignedStudentUids = assignedStudentUids,
      )
      .let { if (!it.isValid) return it }

    if (score != null && (maxScore <= 0 || score !in 0..maxScore)) {
      return ValidationResult.Invalid(
        messageEn = "Score must be between 0 and $maxScore.",
        messageBn = "নম্বর অবশ্যই ০ থেকে $maxScore-এর মধ্যে হতে হবে।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateAdminAccess(
    actorUid: String,
    actorRole: UserRole?,
    isActive: Boolean = true,
  ): ValidationResult {
    if (actorUid.isBlank() || !isActive) {
      return ValidationResult.Invalid(
        messageEn = "Active authenticated administrator session is required.",
        messageBn = "সক্রিয় অনুমোদিত অ্যাডমিন অ্যাকাউন্টে লগইন আবশ্যক।",
      )
    }
    return if (actorRole == UserRole.ADMIN || actorRole == UserRole.SUPER_ADMIN) {
      ValidationResult.Valid
    } else {
      ValidationResult.Invalid(
        messageEn = "Access denied: Admin Portal is restricted to authorized Admins only.",
        messageBn = "অনুমতি নেই: অ্যাডমিন পোর্টাল শুধুমাত্র অনুমোদিত অ্যাডমিনদের জন্য সংরক্ষিত।",
      )
    }
  }

  fun validateSuperAdminAccess(
    actorUid: String,
    actorRole: UserRole?,
    isActive: Boolean = true,
  ): ValidationResult {
    if (actorUid.isBlank() || !isActive) {
      return ValidationResult.Invalid(
        messageEn = "Active authenticated Super Admin session is required.",
        messageBn = "সক্রিয় অনুমোদিত সুপার অ্যাডমিন অ্যাকাউন্টে লগইন আবশ্যক।",
      )
    }
    return if (actorRole == UserRole.SUPER_ADMIN) {
      ValidationResult.Valid
    } else {
      ValidationResult.Invalid(
        messageEn = "Access denied: Super Admin Portal is strictly reserved for Super Admin.",
        messageBn = "অনুমতি নেই: সুপার অ্যাডমিন পোর্টাল শুধুমাত্র সুপার অ্যাডমিনের জন্য সংরক্ষিত।",
      )
    }
  }

  fun validateAdminAccountMutation(
    actorUid: String,
    actorRole: UserRole?,
    actorIsActive: Boolean,
    targetAdmin: AdminRoleProfile,
    newStatus: AdminAccountStatus,
  ): ValidationResult {
    validateSuperAdminAccess(actorUid, actorRole, actorIsActive).let { if (!it.isValid) return it }

    if (targetAdmin.uid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Target admin UID is required.",
        messageBn = "অ্যাডমিন অ্যাকাউন্টের UID আবশ্যক।",
      )
    }
    if (targetAdmin.fullName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Admin full name must be 2–120 characters.",
        messageBn = "অ্যাডমিনের পূর্ণ নাম ২–১২০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    if (!EMAIL_REGEX.matches(targetAdmin.email.trim())) {
      return ValidationResult.Invalid(
        messageEn = "Please enter a valid admin email address.",
        messageBn = "সঠিক অ্যাডমিন ইমেইল ঠিকানা দিন।",
      )
    }
    val targetRole = targetAdmin.resolvedAdminRole()
      ?: return ValidationResult.Invalid(
        messageEn = "Admin management applies only to Admin or Super Admin roles.",
        messageBn = "শুধুমাত্র অ্যাডমিন বা সুপার অ্যাডমিন রোল নির্ধারণ করা যাবে।",
      )

    if (actorUid.trim() == targetAdmin.uid.trim()) {
      if (targetRole != UserRole.SUPER_ADMIN || newStatus != AdminAccountStatus.ACTIVE) {
        return ValidationResult.Invalid(
          messageEn =
            "Security policy: you cannot downgrade, suspend, or deactivate your own Super Admin account.",
          messageBn =
            "নিরাপত্তা নীতি: আপনি নিজের সুপার অ্যাডমিন পদবী পরিবর্তন বা স্থগিত করতে পারবেন না।",
        )
      }
    }

    val invalidPerm =
      targetAdmin.permissionsScope.any { key -> AdminPermission.fromKey(key) == null }
    if (invalidPerm) {
      return ValidationResult.Invalid(
        messageEn = "One or more selected granular permissions are invalid.",
        messageBn = "নির্বাচিত অনুমতির তালিকা সঠিক নয়।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateTeacherAssignment(
    actorRole: UserRole?,
    teacherGender: String,
    studentGender: String,
    teacherUid: String,
    batchId: String,
  ): ValidationResult {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators may assign female teachers and batches.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন শিক্ষিকা ও ব্যাচ নির্ধারণ করতে পারবেন।",
      )
    }
    validateFemaleOnlyEligibility(teacherGender, "teachers").let { if (!it.isValid) return it }
    validateFemaleOnlyEligibility(studentGender, "students").let { if (!it.isValid) return it }
    if (teacherUid.isBlank() || batchId.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Female teacher UID and batch ID are required for assignment.",
        messageBn = "নির্ধারণের জন্য মহিলা শিক্ষিকা ও ব্যাচের তথ্য আবশ্যক।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateStudentManagementUpdate(
    actorRole: UserRole?,
    student: StudentProfile,
  ): ValidationResult {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators can update student enrollment and status.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন শিক্ষার্থীর তথ্য ও অবস্থা হালনাগাদ করতে পারবেন।",
      )
    }
    if (student.uid.isBlank() || student.fullName.trim().length !in 2..120) {
      return ValidationResult.Invalid(
        messageEn = "Valid student UID and full name are required.",
        messageBn = "শিক্ষার্থীর সঠিক আইডি ও পূর্ণ নাম আবশ্যক।",
      )
    }
    validateFemaleOnlyEligibility(student.gender, "students").let { if (!it.isValid) return it }
    return validateAcademicYear(student.enrollmentAcademicYear)
  }

  fun validateCourseBatch(
    actorRole: UserRole?,
    batch: CourseBatchRecord,
    teacherGender: String = GenderPolicy.FEMALE_KEY,
  ): ValidationResult {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators can manage course batches.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন কোর্স ও ব্যাচ পরিচালনা করতে পারবেন।",
      )
    }
    if (batch.batchName.trim().length !in 2..100 || batch.courseId.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Course ID and batch name (2–100 chars) are required.",
        messageBn = "কোর্স ও ব্যাচের সঠিক নাম আবশ্যক।",
      )
    }
    if (batch.teacherUid.isNotBlank()) {
      validateFemaleOnlyEligibility(teacherGender, "teachers").let { if (!it.isValid) return it }
    }
    if (batch.maxCapacity !in 1..500) {
      return ValidationResult.Invalid(
        messageEn = "Batch capacity must be between 1 and 500.",
        messageBn = "ব্যাচের আসন সংখ্যা ১ থেকে ৫০০-এর মধ্যে হতে হবে।",
      )
    }
    val url = batch.meetingUrl.trim()
    if (url.isNotEmpty() && !url.startsWith("https://")) {
      return ValidationResult.Invalid(
        messageEn = "Batch meeting URL must use secure HTTPS.",
        messageBn = "ব্যাচের মিটিং লিংক অবশ্যই নিরাপদ HTTPS হতে হবে।",
      )
    }
    return validateAcademicYear(batch.academicYear)
  }

  fun validateMonthlyInvoiceCreation(
    actorRole: UserRole?,
    invoice: MonthlyFeeInvoice,
  ): ValidationResult {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators may generate monthly fee invoices.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন মাসিক ফি ইনভয়েস তৈরি করতে পারবেন।",
      )
    }
    if (invoice.studentUid.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Select a student to create a monthly fee invoice.",
        messageBn = "ইনভয়েস তৈরির জন্য একজন শিক্ষার্থী নির্বাচন করুন।",
      )
    }
    if (invoice.billingMonth !in 1..12) {
      return ValidationResult.Invalid(
        messageEn = "Billing month must be between 1 and 12.",
        messageBn = "বিলিং মাস ১ থেকে ১২-এর মধ্যে হতে হবে।",
      )
    }
    if (invoice.amountBdt !in 1..100_000) {
      return ValidationResult.Invalid(
        messageEn = "Invoice amount must be between 1 and 100,000 BDT.",
        messageBn = "ফি পরিমাণ ১ থেকে ১,০০,০০০ টাকার মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(invoice.academicYear)
  }

  fun validateExaminationSchedule(
    actorRole: UserRole?,
    exam: ExaminationRecord,
  ): ValidationResult {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators may manage examination schedules.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন পরীক্ষার সময়সূচি পরিচালনা করতে পারবেন।",
      )
    }
    if (exam.titleEn.trim().length !in 2..140 || exam.courseId.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Exam title and course ID are required.",
        messageBn = "পরীক্ষার শিরোনাম ও কোর্স আবশ্যক।",
      )
    }
    if (exam.totalMarks !in 1..1000 || exam.passMarks !in 1..exam.totalMarks) {
      return ValidationResult.Invalid(
        messageEn = "Pass marks must be between 1 and total marks.",
        messageBn = "পাস নম্বর অবশ্যই মোট নম্বরের মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(exam.academicYear)
  }

  fun validateCertificateIssuance(
    actorRole: UserRole?,
    certificate: AcademyCertificate,
    studentGender: String = GenderPolicy.FEMALE_KEY,
  ): ValidationResult {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return ValidationResult.Invalid(
        messageEn = "Only authorized administrators may issue official certificates.",
        messageBn = "শুধুমাত্র অনুমোদিত অ্যাডমিন অফিশিয়াল সনদ প্রদান করতে পারবেন।",
      )
    }
    validateFemaleOnlyEligibility(studentGender, "students").let { if (!it.isValid) return it }
    return validateCertificate(certificate)
  }

  fun validateAcademySettings(
    actorUid: String,
    actorRole: UserRole?,
    settings: AcademySettingsRecord,
  ): ValidationResult {
    validateSuperAdminAccess(actorUid, actorRole).let { if (!it.isValid) return it }
    if (settings.academyNameEn.trim().length !in 3..120 || settings.academyNameBn.trim().length !in 3..120) {
      return ValidationResult.Invalid(
        messageEn = "Academy names in English and Bengali are required.",
        messageBn = "একাডেমির ইংরেজি ও বাংলা নাম আবশ্যক।",
      )
    }
    validateAcademicYear(settings.activeAcademicYear).let { if (!it.isValid) return it }
    if (settings.enabledAcademicYears.isEmpty() ||
      settings.enabledAcademicYears.any { !AcademicYearCatalog.isSupportedYear(it) }
    ) {
      return ValidationResult.Invalid(
        messageEn = "Configured academic years must stay within 2026–2050.",
        messageBn = "নির্ধারিত শিক্ষাবর্ষ ২০২৬–২০৫০-এর মধ্যে হতে হবে।",
      )
    }
    if (settings.bkashMerchantNumber.isNotBlank() &&
      !PHONE_REGEX.matches(settings.bkashMerchantNumber.trim())
    ) {
      return ValidationResult.Invalid(
        messageEn = "Enter a valid official bKash payment number.",
        messageBn = "সঠিক অফিশিয়াল বিকাশ নম্বর লিখুন।",
      )
    }
    if (settings.nagadMerchantNumber.isNotBlank() &&
      !PHONE_REGEX.matches(settings.nagadMerchantNumber.trim())
    ) {
      return ValidationResult.Invalid(
        messageEn = "Enter a valid official Nagad payment number.",
        messageBn = "সঠিক অফিশিয়াল নগদ নম্বর লিখুন।",
      )
    }
    return ValidationResult.Valid
  }

  fun validateAuditLogEntry(entry: AuditLogRecord): ValidationResult {
    if (entry.actorUid.isBlank() || entry.actionType.isBlank() || entry.targetCollection.isBlank()) {
      return ValidationResult.Invalid(
        messageEn = "Audit log requires actor UID, action type, and target collection.",
        messageBn = "অডিট লগের জন্য ব্যবহারকারী, কাজের ধরন ও লক্ষ্য কালেকশন আবশ্যক।",
      )
    }
    if (entry.summaryEn.trim().length !in 3..400) {
      return ValidationResult.Invalid(
        messageEn = "Audit summary must be 3–400 characters.",
        messageBn = "অডিট বিবরণ ৩–৪০০ অক্ষরের মধ্যে হতে হবে।",
      )
    }
    return validateAcademicYear(entry.academicYear)
  }
}
