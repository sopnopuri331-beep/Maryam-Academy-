package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirebaseClientProvider
import com.example.data.repository.FirestoreAcademicYearAndCatalogRepository
import com.example.data.repository.FirestoreAcademyAdminRepository
import com.example.data.repository.FirestoreClassScheduleAndAttendanceRepository
import com.example.data.repository.FirestoreCollectionPaths
import com.example.data.repository.FirestoreCommunityAndMessagingRepository
import com.example.data.repository.FirestoreExaminationAndCertificateRepository
import com.example.data.repository.FirestoreFinanceAndPaymentRepository
import com.example.data.repository.FirestoreStudentAndTeacherDirectoryRepository
import com.example.model.AcademicYearCatalog
import com.example.model.AcademyCertificate
import com.example.model.AcademyIdGenerator
import com.example.model.AppNotification
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.AuditLogRecord
import com.example.model.AuditSeverity
import com.example.model.AuthUiState
import com.example.model.ClassScheduleRecord
import com.example.model.ConversationThread
import com.example.model.CourseBatchRecord
import com.example.model.CourseTrackType
import com.example.model.DirectMessage
import com.example.model.ExamGrade
import com.example.model.ExaminationRecord
import com.example.model.FeeVerificationStatus
import com.example.model.FeedComment
import com.example.model.FemaleTeacherProfile
import com.example.model.GenderPolicy
import com.example.model.HomeworkSubmission
import com.example.model.MobileBankingSubmission
import com.example.model.MonthlyFeeInvoice
import com.example.model.NewsFeedPost
import com.example.model.NoticeAnnouncement
import com.example.model.QuranCourseProgram
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.StudentProfile
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.PortalFeedbackBanner
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VerifiedPaymentReceipt(
  val receiptNumber: String,
  val studentName: String,
  val paymentMethod: String,
  val transactionId: String,
  val amountBdt: Int,
  val billingMonth: Int,
  val academicYear: Int,
  val verifiedByAdminUid: String,
  val remarks: String,
)

data class AdminPortalUiState(
  val isFirebaseConfigured: Boolean = false,
  val isAuthorizedAdmin: Boolean = false,
  val authDeniedReason: String? = null,
  val authProfile: UserProfile? = null,
  val selectedAcademicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val isLoading: Boolean = false,
  val isSubmitting: Boolean = false,
  val students: List<StudentProfile> = emptyList(),
  val selectedStudent: StudentProfile? = null,
  val studentSearchQuery: String = "",
  val studentActiveFilter: Boolean? = null,
  val studentPage: Int = 0,
  val studentPageSize: Int = 6,
  val femaleTeachers: List<FemaleTeacherProfile> = emptyList(),
  val courses: List<QuranCourseProgram> = emptyList(),
  val batches: List<CourseBatchRecord> = emptyList(),
  val schedules: List<ClassScheduleRecord> = emptyList(),
  val attendanceLog: List<AttendanceRecord> = emptyList(),
  val quranProgressLog: List<QuranProgressRecord> = emptyList(),
  val homeworkSubmissions: List<HomeworkSubmission> = emptyList(),
  val examinations: List<ExaminationRecord> = emptyList(),
  val examResults: List<StudentExamResult> = emptyList(),
  val invoices: List<MonthlyFeeInvoice> = emptyList(),
  val paymentSubmissions: List<MobileBankingSubmission> = emptyList(),
  val certificates: List<AcademyCertificate> = emptyList(),
  val notices: List<NoticeAnnouncement> = emptyList(),
  val newsFeedPosts: List<NewsFeedPost> = emptyList(),
  val selectedPostForModeration: NewsFeedPost? = null,
  val postComments: List<FeedComment> = emptyList(),
  val conversationThreads: List<ConversationThread> = emptyList(),
  val selectedThread: ConversationThread? = null,
  val threadMessages: List<DirectMessage> = emptyList(),
  val recentAuditLogs: List<AuditLogRecord> = emptyList(),
  val latestVerifiedReceipt: VerifiedPaymentReceipt? = null,
  val sectionErrors: Map<String, String> = emptyMap(),
  val actionBanner: PortalFeedbackBanner? = null,
) {
  val filteredStudents: List<StudentProfile>
    get() {
      val q = studentSearchQuery.trim().lowercase(Locale.US)
      return students.filter { stu ->
        val matchesActive = studentActiveFilter == null || stu.isActive == studentActiveFilter
        val matchesQuery =
          q.isEmpty() ||
            stu.fullName.lowercase(Locale.US).contains(q) ||
            stu.studentCode.lowercase(Locale.US).contains(q) ||
            stu.email.lowercase(Locale.US).contains(q) ||
            stu.phone.lowercase(Locale.US).contains(q) ||
            stu.enrolledCourseTitle.lowercase(Locale.US).contains(q) ||
            stu.batchId.lowercase(Locale.US).contains(q)
        matchesActive && matchesQuery
      }
    }

  val totalStudentPages: Int
    get() =
      if (filteredStudents.isEmpty()) 1
      else ((filteredStudents.size + studentPageSize - 1) / studentPageSize).coerceAtLeast(1)

  val pagedStudents: List<StudentProfile>
    get() {
      val safePage = studentPage.coerceIn(0, (totalStudentPages - 1).coerceAtLeast(0))
      val from = safePage * studentPageSize
      val to = (from + studentPageSize).coerceAtMost(filteredStudents.size)
      return if (from >= to) emptyList() else filteredStudents.subList(from, to)
    }

  val attendancePresentPercentage: Float
    get() {
      if (attendanceLog.isEmpty()) return 0f
      val present =
        attendanceLog.count {
          val s = it.resolvedStatus()
          s == AttendanceStatus.PRESENT || s == AttendanceStatus.LATE
        }
      return (present.toFloat() / attendanceLog.size.toFloat()) * 100f
    }

  val totalCollectedFeeBdt: Int
    get() =
      invoices
        .filter { it.resolvedStatus() == FeeVerificationStatus.VERIFIED }
        .sumOf { it.amountBdt }

  val pendingPaymentVerificationsCount: Int
    get() =
      paymentSubmissions.count { it.resolvedStatus() == FeeVerificationStatus.SUBMITTED }

  val examAveragePercentage: Float
    get() =
      if (examResults.isEmpty()) 0f
      else examResults.map { it.percentage() }.average().toFloat()

  fun isStudentEligibleForCertificate(studentUid: String): Boolean {
    val studentExams = examResults.filter { it.studentUid == studentUid }
    val avgPct = if (studentExams.isEmpty()) 0.0 else studentExams.map { it.percentage() }.average()
    val hasProgress = quranProgressLog.any { it.studentUid == studentUid }
    return (studentExams.isNotEmpty() && avgPct >= 55.0) || hasProgress
  }
}

class AdminPortalViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val firebaseProvider = FirebaseClientProvider(application.applicationContext)
  private val adminRepo = FirestoreAcademyAdminRepository(firebaseProvider)
  private val catalogRepo = FirestoreAcademicYearAndCatalogRepository(firebaseProvider)
  private val directoryRepo = FirestoreStudentAndTeacherDirectoryRepository(firebaseProvider)
  private val scheduleRepo = FirestoreClassScheduleAndAttendanceRepository(firebaseProvider)
  private val examRepo = FirestoreExaminationAndCertificateRepository(firebaseProvider)
  private val financeRepo = FirestoreFinanceAndPaymentRepository(firebaseProvider)
  private val communityRepo = FirestoreCommunityAndMessagingRepository(firebaseProvider)

  private val _uiState =
    MutableStateFlow(AdminPortalUiState(isFirebaseConfigured = firebaseProvider.isConfigured()))
  val uiState: StateFlow<AdminPortalUiState> = _uiState.asStateFlow()

  private var syncJob: Job? = null
  private var commentsJob: Job? = null
  private var threadMessagesJob: Job? = null
  private var lastSyncKey: String? = null

  fun syncWithAuthState(authState: AuthUiState) {
    val profile = (authState as? AuthUiState.Authenticated)?.profile
    val role = profile?.resolvedRole()
    val year = _uiState.value.selectedAcademicYear

    if (profile == null) {
      lastSyncKey = null
      syncJob?.cancel()
      commentsJob?.cancel()
      threadMessagesJob?.cancel()
      _uiState.value =
        AdminPortalUiState(
          isFirebaseConfigured = firebaseProvider.isConfigured(),
          isAuthorizedAdmin = false,
          authDeniedReason = "Sign in with an authorized Admin or Super Admin account.",
          selectedAcademicYear = year,
        )
      return
    }

    val accessCheck =
      AcademyValidators.validateAdminAccess(
        actorUid = profile.uid,
        actorRole = role,
        isActive = profile.isActive,
      )
    if (accessCheck is ValidationResult.Invalid) {
      lastSyncKey = null
      syncJob?.cancel()
      _uiState.value =
        AdminPortalUiState(
          isFirebaseConfigured = firebaseProvider.isConfigured(),
          isAuthorizedAdmin = false,
          authProfile = profile,
          authDeniedReason = "${accessCheck.messageEn}\n${accessCheck.messageBn}",
          selectedAcademicYear = year,
        )
      return
    }

    val syncKey = "${profile.uid}|${profile.role}|$year"
    if (lastSyncKey == syncKey) return
    lastSyncKey = syncKey

    _uiState.update {
      it.copy(
        isFirebaseConfigured = firebaseProvider.isConfigured(),
        isAuthorizedAdmin = true,
        authDeniedReason = null,
        authProfile = profile,
        isLoading = true,
        sectionErrors = emptyMap(),
      )
    }
    startAdminStreams(profile, year)
  }

  fun selectAcademicYear(year: Int) {
    if (!AcademicYearCatalog.isSupportedYear(year)) {
      postBanner(true, "Academic year must be between 2026 and 2050.", "শিক্ষাবর্ষ ২০২৬ থেকে ২০৫০-এর মধ্যে হতে হবে।")
      return
    }
    _uiState.update { it.copy(selectedAcademicYear = year) }
    val profile = _uiState.value.authProfile ?: return
    lastSyncKey = null
    startAdminStreams(profile, year)
  }

  private fun startAdminStreams(profile: UserProfile, year: Int) {
    syncJob?.cancel()
    syncJob =
      viewModelScope.launch {
        launch {
          adminRepo.observeAllStudents(profile, year).collect { res ->
            res
              .onSuccess { list ->
                val selected =
                  list.firstOrNull { it.uid == _uiState.value.selectedStudent?.uid }
                    ?: list.firstOrNull()
                _uiState.update {
                  it.copy(
                    students = list,
                    selectedStudent = selected,
                    isLoading = false,
                    sectionErrors = it.sectionErrors - "students",
                  )
                }
              }
              .onFailure { recordSectionError("students", it) }
          }
        }
        launch {
          directoryRepo.observeFemaleTeachers().collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(femaleTeachers = list, sectionErrors = it.sectionErrors - "teachers")
                }
              }
              .onFailure { recordSectionError("teachers", it) }
          }
        }
        launch {
          catalogRepo.observeCoursePrograms(year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(courses = list, sectionErrors = it.sectionErrors - "courses")
                }
              }
              .onFailure { recordSectionError("courses", it) }
          }
        }
        launch {
          adminRepo.observeAllBatches(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(batches = list, sectionErrors = it.sectionErrors - "batches")
                }
              }
              .onFailure { recordSectionError("batches", it) }
          }
        }
        launch {
          adminRepo.observeAllSchedules(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(schedules = list, sectionErrors = it.sectionErrors - "schedules")
                }
              }
              .onFailure { recordSectionError("schedules", it) }
          }
        }
        launch {
          adminRepo.observeAllAttendance(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(attendanceLog = list, sectionErrors = it.sectionErrors - "attendance")
                }
              }
              .onFailure { recordSectionError("attendance", it) }
          }
        }
        launch {
          adminRepo.observeAllQuranProgress(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(quranProgressLog = list, sectionErrors = it.sectionErrors - "quran_progress")
                }
              }
              .onFailure { recordSectionError("quran_progress", it) }
          }
        }
        launch {
          adminRepo.observeAllHomeworkSubmissions(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(homeworkSubmissions = list, sectionErrors = it.sectionErrors - "homework")
                }
              }
              .onFailure { recordSectionError("homework", it) }
          }
        }
        launch {
          examRepo.observeExaminations(year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(examinations = list, sectionErrors = it.sectionErrors - "exams")
                }
              }
              .onFailure { recordSectionError("exams", it) }
          }
        }
        launch {
          adminRepo.observeAllExamResults(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(examResults = list, sectionErrors = it.sectionErrors - "exam_results")
                }
              }
              .onFailure { recordSectionError("exam_results", it) }
          }
        }
        launch {
          adminRepo.observeAllInvoices(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(invoices = list, sectionErrors = it.sectionErrors - "finance")
                }
              }
              .onFailure { recordSectionError("finance", it) }
          }
        }
        launch {
          adminRepo.observeAllPaymentSubmissions(profile, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(paymentSubmissions = list, sectionErrors = it.sectionErrors - "payments")
                }
              }
              .onFailure { recordSectionError("payments", it) }
          }
        }
        launch {
          adminRepo.observeAllCertificates(profile).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(certificates = list, sectionErrors = it.sectionErrors - "certificates")
                }
              }
              .onFailure { recordSectionError("certificates", it) }
          }
        }
        launch {
          communityRepo.observeNotices(year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(notices = list, sectionErrors = it.sectionErrors - "notices")
                }
              }
              .onFailure { recordSectionError("notices", it) }
          }
        }
        launch {
          communityRepo.observeNewsFeed(year).collect { res ->
            res
              .onSuccess { list ->
                val currentPost = _uiState.value.selectedPostForModeration
                val nextPost = list.firstOrNull { it.id == currentPost?.id } ?: list.firstOrNull()
                _uiState.update {
                  it.copy(
                    newsFeedPosts = list,
                    selectedPostForModeration = nextPost,
                    sectionErrors = it.sectionErrors - "news_feed",
                  )
                }
                if (nextPost != null && nextPost.id != currentPost?.id) {
                  observeCommentsForPost(nextPost.id)
                }
              }
              .onFailure { recordSectionError("news_feed", it) }
          }
        }
        launch {
          adminRepo.observeAllConversationThreads(profile).collect { res ->
            res
              .onSuccess { list ->
                val current = _uiState.value.selectedThread
                val next = list.firstOrNull { it.id == current?.id } ?: list.firstOrNull()
                _uiState.update {
                  it.copy(
                    conversationThreads = list,
                    selectedThread = next,
                    sectionErrors = it.sectionErrors - "chat",
                  )
                }
                if (next != null && next.id != current?.id) {
                  observeMessagesForThread(next.id)
                }
              }
              .onFailure { recordSectionError("chat", it) }
          }
        }
        launch {
          adminRepo.observeAuditLogs(profile, securityOnly = false).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(recentAuditLogs = list.take(25), sectionErrors = it.sectionErrors - "audit")
                }
              }
              .onFailure { recordSectionError("audit", it) }
          }
        }
      }
  }

  private fun recordSectionError(section: String, error: Throwable) {
    val msg = error.message ?: "Unable to load $section."
    _uiState.update {
      it.copy(isLoading = false, sectionErrors = it.sectionErrors + (section to msg))
    }
  }

  fun updateStudentSearchQuery(query: String) {
    _uiState.update { it.copy(studentSearchQuery = query, studentPage = 0) }
  }

  fun updateStudentActiveFilter(activeOnly: Boolean?) {
    _uiState.update { it.copy(studentActiveFilter = activeOnly, studentPage = 0) }
  }

  fun setStudentPage(page: Int) {
    val maxPage = (_uiState.value.totalStudentPages - 1).coerceAtLeast(0)
    _uiState.update { it.copy(studentPage = page.coerceIn(0, maxPage)) }
  }

  fun selectStudent(student: StudentProfile) {
    _uiState.update { it.copy(selectedStudent = student) }
  }

  fun updateStudentAssignmentAndStatus(
    student: StudentProfile,
    genderInput: String,
    courseId: String,
    courseTitle: String,
    batchId: String,
    batchName: String,
    assignedTeacher: FemaleTeacherProfile?,
    isActive: Boolean,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val femaleCheck = AcademyValidators.validateFemaleOnlyEligibility(genderInput, "students")
    if (femaleCheck is ValidationResult.Invalid) {
      postBanner(true, femaleCheck.messageEn, femaleCheck.messageBn)
      return
    }
    if (assignedTeacher != null) {
      val assignCheck =
        AcademyValidators.validateTeacherAssignment(
          actorRole = actor.resolvedRole(),
          teacherGender = assignedTeacher.gender,
          studentGender = genderInput,
          teacherUid = assignedTeacher.uid,
          batchId = batchId,
        )
      if (assignCheck is ValidationResult.Invalid) {
        postBanner(true, assignCheck.messageEn, assignCheck.messageBn)
        return
      }
    }

    val updated =
      student.copy(
        gender = GenderPolicy.FEMALE_KEY,
        enrolledCourseId = courseId.trim(),
        enrolledCourseTitle = courseTitle.trim(),
        batchId = batchId.trim(),
        batchName = batchName.trim(),
        isActive = isActive,
        enrollmentAcademicYear = _uiState.value.selectedAcademicYear,
      )
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .updateStudentByAdmin(actor, updated)
        .onSuccess {
          postBanner(
            false,
            "Updated student ${updated.fullName} (Course: ${updated.enrolledCourseTitle}, Batch: ${updated.batchId}).",
            "শিক্ষার্থী ${updated.fullName}-এর কোর্স ও ব্যাচ হালনাগাদ হয়েছে।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to update student.", "শিক্ষার্থীর তথ্য হালনাগাদ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun saveFemaleTeacher(
    uid: String,
    fullName: String,
    fullNameBn: String,
    email: String,
    phone: String,
    genderInput: String,
    qualificationEn: String,
    track: CourseTrackType,
    assignedBatchesCsv: String,
    isActive: Boolean,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val teacher =
      FemaleTeacherProfile(
        uid = uid.trim(),
        teacherCode =
          uid.trim().ifBlank {
            AcademyIdGenerator.generateTeacherCode(_uiState.value.selectedAcademicYear)
          },
        fullName = fullName.trim(),
        fullNameBn = fullNameBn.trim(),
        email = email.trim(),
        phone = phone.trim(),
        gender = genderInput.trim(),
        qualificationEn = qualificationEn.trim(),
        specializationTracks = listOf(track.firestoreKey),
        assignedBatchIds =
          assignedBatchesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        isActive = isActive,
        joinedAcademicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateFemaleTeacherProfile(teacher)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .upsertFemaleTeacherByAdmin(actor, teacher)
        .onSuccess {
          postBanner(
            false,
            "Female teacher ${teacher.fullName} saved.",
            "মহিলা শিক্ষিকা ${teacher.fullName} সংরক্ষিত হয়েছে।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Unable to save female teacher.", "শিক্ষিকা সংরক্ষণ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun saveCourseProgram(
    track: CourseTrackType,
    titleEn: String,
    titleBn: String,
    durationMonths: Int,
    monthlyFeeBdt: Int,
    teacher: FemaleTeacherProfile?,
    scheduleText: String,
    isActive: Boolean,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val program =
      QuranCourseProgram(
        id = track.firestoreKey,
        trackKey = track.firestoreKey,
        titleEn = titleEn.trim().ifBlank { track.titleEn },
        titleBn = titleBn.trim().ifBlank { track.titleBn },
        durationMonths = durationMonths,
        monthlyFeeBdt = monthlyFeeBdt,
        defaultScheduleText = scheduleText.trim(),
        assignedTeacherUid = teacher?.uid.orEmpty(),
        assignedTeacherName = teacher?.fullName.orEmpty(),
        academicYear = _uiState.value.selectedAcademicYear,
        isActive = isActive,
      )
    val check = AcademyValidators.validateCourseProgram(program)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      catalogRepo
        .saveCourseProgram(actor.resolvedRole(), program)
        .onSuccess { id ->
          adminRepo.recordAuditEvent(
            actorProfile = actor,
            actionType = "COURSE_SAVED",
            targetCollection = FirestoreCollectionPaths.COURSES,
            targetDocumentId = id,
            summaryEn = "Saved course ${program.titleEn} (Fee: $monthlyFeeBdt BDT).",
            summaryBn = "কোর্স ${program.titleBn} সংরক্ষিত হয়েছে।",
            academicYear = program.academicYear,
          )
          postBanner(false, "Course ${program.titleEn} saved.", "কোর্স ${program.titleBn} সংরক্ষিত হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to save course.", "কোর্স সংরক্ষণ ব্যর্থ হয়েছে।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun saveCourseBatch(
    batchId: String,
    batchName: String,
    batchNameBn: String,
    track: CourseTrackType,
    teacher: FemaleTeacherProfile?,
    scheduleSummary: String,
    meetingUrl: String,
    maxCapacity: Int,
    isActive: Boolean,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val teacherGender = teacher?.gender ?: GenderPolicy.FEMALE_KEY
    val batch =
      CourseBatchRecord(
        id = batchId.trim(),
        batchName = batchName.trim(),
        batchNameBn = batchNameBn.trim(),
        courseId = track.firestoreKey,
        courseTitle = track.titleEn,
        teacherUid = teacher?.uid.orEmpty(),
        teacherName = teacher?.fullName.orEmpty(),
        scheduleSummary = scheduleSummary.trim(),
        meetingUrl = meetingUrl.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
        maxCapacity = maxCapacity,
        isActive = isActive,
      )
    val check = AcademyValidators.validateCourseBatch(actor.resolvedRole(), batch, teacherGender)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .saveCourseBatch(actor, batch, teacherGender)
        .onSuccess {
          postBanner(false, "Batch ${batch.batchName} saved.", "ব্যাচ ${batch.batchName} সংরক্ষিত হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to save batch.", "ব্যাচ সংরক্ষণ ব্যর্থ হয়েছে।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun saveClassSchedule(
    courseId: String,
    courseTitle: String,
    batchId: String,
    batchName: String,
    teacher: FemaleTeacherProfile?,
    daysCsv: String,
    startTime: String,
    endTime: String,
    meetingUrl: String,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    if (teacher != null) {
      val femaleCheck = AcademyValidators.validateFemaleOnlyEligibility(teacher.gender, "teachers")
      if (femaleCheck is ValidationResult.Invalid) {
        postBanner(true, femaleCheck.messageEn, femaleCheck.messageBn)
        return
      }
    }
    val schedule =
      ClassScheduleRecord(
        courseId = courseId.trim(),
        courseTitle = courseTitle.trim(),
        batchId = batchId.trim(),
        batchName = batchName.trim(),
        teacherUid = teacher?.uid.orEmpty(),
        teacherName = teacher?.fullName.orEmpty(),
        daysOfWeek = daysCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        startTimeLabel = startTime.trim(),
        endTimeLabel = endTime.trim(),
        meetingPlatform = "Zoom",
        meetingUrl = meetingUrl.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateClassSchedule(schedule)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      scheduleRepo
        .saveClassSchedule(actor.resolvedRole(), schedule)
        .onSuccess { id ->
          adminRepo.recordAuditEvent(
            actorProfile = actor,
            actionType = "SCHEDULE_SAVED",
            targetCollection = FirestoreCollectionPaths.CLASS_SCHEDULES,
            targetDocumentId = id,
            summaryEn = "Saved class schedule for ${schedule.batchName}.",
            summaryBn = "${schedule.batchName} ব্যাচের ক্লাস রুটিন সংরক্ষিত হয়েছে।",
            academicYear = schedule.academicYear,
          )
          postBanner(false, "Class schedule & HTTPS link saved.", "ক্লাস রুটিন ও মিটিং লিংক সংরক্ষিত হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to save schedule.", "ক্লাস রুটিন সংরক্ষণ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun createMonthlyInvoice(
    student: StudentProfile?,
    billingMonth: Int,
    amountBdt: Int,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val invoice =
      MonthlyFeeInvoice(
        studentUid = student?.uid.orEmpty(),
        studentName = student?.fullName.orEmpty(),
        courseId = student?.enrolledCourseId?.ifBlank { "noorani_qaida" } ?: "noorani_qaida",
        courseTitle = student?.enrolledCourseTitle.orEmpty(),
        billingMonth = billingMonth,
        academicYear = _uiState.value.selectedAcademicYear,
        amountBdt = amountBdt,
      )
    val check = AcademyValidators.validateMonthlyInvoiceCreation(actor.resolvedRole(), invoice)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .createMonthlyInvoice(actor, invoice)
        .onSuccess {
          postBanner(
            false,
            "Monthly fee invoice ($amountBdt BDT) generated for ${invoice.studentName}.",
            "${invoice.studentName}-এর জন্য $amountBdt টাকার ইনভয়েস তৈরি হয়েছে।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to create invoice.", "ইনভয়েস তৈরি করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun verifyManualPayment(
    submission: MobileBankingSubmission,
    decision: FeeVerificationStatus,
    remarks: String,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val check = AcademyValidators.validatePaymentVerification(actor.resolvedRole(), decision)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    if (remarks.isBlank()) {
      postBanner(
        true,
        "Please enter verification notes before approving or rejecting a bKash/Nagad payment.",
        "বিকাশ/নগদ পেমেন্ট যাচাই বা বাতিল করার পূর্বে মন্তব্য লিখুন।",
      )
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      financeRepo
        .verifyPaymentSubmission(
          verifierUid = actor.uid,
          verifierRole = actor.resolvedRole(),
          submissionId = submission.id,
          invoiceId = submission.invoiceId,
          decision = decision,
          remarks = remarks.trim(),
        )
        .onSuccess {
          adminRepo.recordAuditEvent(
            actorProfile = actor,
            actionType = "PAYMENT_${decision.firestoreKey.uppercase()}",
            targetCollection = FirestoreCollectionPaths.PAYMENT_SUBMISSIONS,
            targetDocumentId = submission.id,
            summaryEn =
              "Manual payment ${decision.labelEn} (TxID: ${submission.transactionId}, ${submission.amountBdt} BDT).",
            summaryBn =
              "ম্যানুয়াল পেমেন্ট ${decision.labelBn} (TxID: ${submission.transactionId})।",
            severity = AuditSeverity.INFO,
            academicYear = submission.academicYear,
          )
          val receipt =
            if (decision == FeeVerificationStatus.VERIFIED) {
              VerifiedPaymentReceipt(
                receiptNumber = "MAA-RCPT-${submission.academicYear}-${submission.id.takeLast(6).uppercase()}",
                studentName = submission.studentName,
                paymentMethod = submission.paymentMethod.uppercase(),
                transactionId = submission.transactionId,
                amountBdt = submission.amountBdt,
                billingMonth = submission.billingMonth,
                academicYear = submission.academicYear,
                verifiedByAdminUid = actor.uid,
                remarks = remarks.trim(),
              )
            } else null
          _uiState.update { it.copy(latestVerifiedReceipt = receipt) }
          postBanner(
            false,
            if (decision == FeeVerificationStatus.VERIFIED)
              "Manual payment verified & receipt issued (${submission.transactionId})."
            else "Payment submission rejected (${submission.transactionId}).",
            if (decision == FeeVerificationStatus.VERIFIED)
              "পেমেন্ট ম্যানুয়ালি যাচাই ও রসিদ প্রস্তুত হয়েছে।"
            else "পেমেন্ট আবেদন বাতিল করা হয়েছে।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Payment verification failed.", "পেমেন্ট যাচাই ব্যর্থ হয়েছে।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun dismissVerifiedReceipt() {
    _uiState.update { it.copy(latestVerifiedReceipt = null) }
  }

  fun saveExaminationSchedule(
    titleEn: String,
    titleBn: String,
    courseId: String,
    batchId: String,
    totalMarks: Int,
    passMarks: Int,
    isPublished: Boolean,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val exam =
      ExaminationRecord(
        titleEn = titleEn.trim(),
        titleBn = titleBn.trim(),
        courseId = courseId.trim(),
        batchId = batchId.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
        totalMarks = totalMarks,
        passMarks = passMarks,
        isPublished = isPublished,
        createdByUid = actor.uid,
      )
    val check = AcademyValidators.validateExaminationSchedule(actor.resolvedRole(), exam)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .saveExaminationSchedule(actor, exam)
        .onSuccess {
          postBanner(false, "Examination '${exam.titleEn}' saved.", "পরীক্ষা '${exam.titleEn}' সংরক্ষিত হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to save exam.", "পরীক্ষা সংরক্ষণ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun publishStudentExamResult(
    examTitleEn: String,
    examTitleBn: String,
    student: StudentProfile?,
    marksObtained: Int,
    totalMarks: Int,
    remarksEn: String,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    val pct = if (totalMarks > 0) (marksObtained.toDouble() / totalMarks.toDouble()) * 100.0 else 0.0
    val grade = ExamGrade.fromPercentage(pct)
    val result =
      StudentExamResult(
        examId = "exam_${_uiState.value.selectedAcademicYear}",
        examTitleEn = examTitleEn.trim(),
        examTitleBn = examTitleBn.trim(),
        studentUid = student?.uid.orEmpty(),
        studentName = student?.fullName.orEmpty(),
        courseId = student?.enrolledCourseId?.ifBlank { "noorani_qaida" } ?: "noorani_qaida",
        teacherUid = actor.uid,
        marksObtained = marksObtained,
        totalMarks = totalMarks,
        gradeLabelEn = grade.titleEn,
        gradeLabelBn = grade.titleBn,
        remarksEn = remarksEn.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateExamResult(result)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      examRepo
        .publishStudentExamResult(actor.resolvedRole(), result, actor.uid, emptySet())
        .onSuccess { id ->
          adminRepo.recordAuditEvent(
            actorProfile = actor,
            actionType = "EXAM_RESULT_PUBLISHED",
            targetCollection = FirestoreCollectionPaths.EXAM_RESULTS,
            targetDocumentId = id,
            summaryEn = "Published exam result for ${result.studentName} (${grade.titleEn}).",
            summaryBn = "${result.studentName}-এর পরীক্ষার ফলাফল প্রকাশিত হয়েছে।",
            academicYear = result.academicYear,
          )
          postBanner(false, "Result published (${grade.titleEn}).", "ফলাফল প্রকাশিত হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to publish result.", "ফলাফল প্রকাশ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun issueOfficialCertificate(
    student: StudentProfile?,
    courseTitleEn: String,
    courseTitleBn: String,
    finalGradeEn: String,
    finalGradeBn: String,
  ) {
    val actor = requireAdminActorOrBanner() ?: return
    if (student == null) {
      postBanner(true, "Select an eligible female student first.", "প্রথমে একজন যোগ্য ছাত্রী নির্বাচন করুন।")
      return
    }
    if (!_uiState.value.isStudentEligibleForCertificate(student.uid)) {
      postBanner(
        true,
        "Student is not eligible yet (requires >= 55% exam score or logged Quran progress).",
        "শিক্ষার্থী এখনও সনদের জন্য যোগ্য নয় (পরীক্ষায় ন্যূনতম ৫৫% বা কুরআন অগ্রগতি প্রয়োজন)।",
      )
      return
    }
    val cert =
      AcademyCertificate(
        certificateNumber = AcademyIdGenerator.generateCertificateNumber(_uiState.value.selectedAcademicYear),
        verificationCode = AcademyIdGenerator.generateVerificationCode(),
        studentUid = student.uid,
        studentNameEn = student.fullName,
        studentNameBn = student.fullNameBn.ifBlank { student.fullName },
        courseId = student.enrolledCourseId.ifBlank { "noorani_qaida" },
        courseTitleEn = courseTitleEn.ifBlank { student.enrolledCourseTitle },
        courseTitleBn = courseTitleBn.ifBlank { student.enrolledCourseTitle },
        finalGradeEn = finalGradeEn.ifBlank { ExamGrade.JAYYID_JIDDAN.titleEn },
        finalGradeBn = finalGradeBn.ifBlank { ExamGrade.JAYYID_JIDDAN.titleBn },
        academicYear = _uiState.value.selectedAcademicYear,
        issuedByAdminUid = actor.uid,
      )
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .issueOfficialCertificate(actor, cert, student.gender)
        .onSuccess {
          postBanner(
            false,
            "Official certificate ${cert.certificateNumber} issued to ${student.fullName}.",
            "${student.fullName}-এর নামে অফিশিয়াল সনদ ${cert.certificateNumber} ইস্যু হয়েছে।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Certificate issuance denied.", "সনদ ইস্যু করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun publishNotice(titleEn: String, titleBn: String, messageEn: String, messageBn: String, audience: String) {
    val actor = requireAdminActorOrBanner() ?: return
    val notice =
      NoticeAnnouncement(
        titleEn = titleEn.trim(),
        titleBn = titleBn.trim(),
        messageEn = messageEn.trim(),
        messageBn = messageBn.trim(),
        category = "Notices",
        targetAudienceRole = audience.ifBlank { "all" },
        academicYear = _uiState.value.selectedAcademicYear,
        publishedByUid = actor.uid,
      )
    val check = AcademyValidators.validateNoticeAnnouncement(notice)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      communityRepo
        .publishNotice(actor.resolvedRole(), notice)
        .onSuccess { id ->
          adminRepo.recordAuditEvent(
            actorProfile = actor,
            actionType = "NOTICE_PUBLISHED",
            targetCollection = FirestoreCollectionPaths.NOTICES,
            targetDocumentId = id,
            summaryEn = "Published academy notice '${notice.titleEn}'.",
            summaryBn = "একাডেমি নোটিশ '${notice.titleEn}' প্রকাশিত হয়েছে।",
            academicYear = notice.academicYear,
          )
          postBanner(false, "Notice published.", "নোটিশ প্রকাশিত হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to publish notice.", "নোটিশ প্রকাশ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun publishNewsFeedPost(titleEn: String, titleBn: String, bodyEn: String, bodyBn: String) {
    val actor = requireAdminActorOrBanner() ?: return
    val post =
      NewsFeedPost(
        authorUid = actor.uid,
        authorName = actor.fullName,
        authorRole = actor.resolvedRole()?.firestoreKey ?: UserRole.ADMIN.firestoreKey,
        titleEn = titleEn.trim(),
        titleBn = titleBn.trim(),
        bodyEn = bodyEn.trim(),
        bodyBn = bodyBn.trim(),
        category = "Academy News",
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateNewsFeedPost(post)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      communityRepo
        .publishNewsFeedPost(actor.resolvedRole(), post)
        .onSuccess {
          postBanner(false, "News feed post published.", "নিউজ ফিড পোস্ট প্রকাশিত হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to publish post.", "পোস্ট প্রকাশ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun selectPostForModeration(post: NewsFeedPost) {
    _uiState.update { it.copy(selectedPostForModeration = post) }
    observeCommentsForPost(post.id)
  }

  private fun observeCommentsForPost(postId: String) {
    commentsJob?.cancel()
    if (postId.isBlank()) return
    commentsJob =
      viewModelScope.launch {
        communityRepo.observePostComments(postId).collect { res ->
          res
            .onSuccess { list -> _uiState.update { it.copy(postComments = list) } }
            .onFailure { recordSectionError("comments", it) }
        }
      }
  }

  fun moderateDeleteComment(postId: String, commentId: String) {
    val actor = requireAdminActorOrBanner() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .moderateFeedComment(actor, postId, commentId)
        .onSuccess {
          postBanner(false, "Comment moderated and removed.", "মন্তব্য অপসারণ করা হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to remove comment.", "মন্তব্য অপসারণ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun selectThread(thread: ConversationThread) {
    _uiState.update { it.copy(selectedThread = thread) }
    observeMessagesForThread(thread.id)
  }

  private fun observeMessagesForThread(threadId: String) {
    threadMessagesJob?.cancel()
    if (threadId.isBlank()) return
    threadMessagesJob =
      viewModelScope.launch {
        communityRepo.observeThreadMessages(threadId).collect { res ->
          res
            .onSuccess { list -> _uiState.update { it.copy(threadMessages = list) } }
            .onFailure { recordSectionError("chat_messages", it) }
        }
      }
  }

  fun sendMessageToSelectedThread(body: String) {
    val actor = requireAdminActorOrBanner() ?: return
    val thread = _uiState.value.selectedThread ?: run {
      postBanner(true, "Select an authorized thread first.", "প্রথমে একটি চ্যাট থ্রেড নির্বাচন করুন।")
      return
    }
    val message =
      DirectMessage(
        threadId = thread.id,
        senderUid = actor.uid,
        senderName = actor.fullName,
        senderRole = actor.resolvedRole()?.firestoreKey ?: UserRole.ADMIN.firestoreKey,
        body = body.trim(),
      )
    val check = AcademyValidators.validateDirectMessage(message)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      communityRepo
        .sendDirectMessage(message)
        .onSuccess {
          postBanner(false, "Reply sent to thread.", "থ্রেডে বার্তা পাঠানো হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to send message.", "বার্তা পাঠানো যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun sendTargetedNotification(recipientUid: String, titleEn: String, bodyEn: String, bodyBn: String) {
    val actor = requireAdminActorOrBanner() ?: return
    val notif =
      AppNotification(
        recipientUid = recipientUid.trim(),
        category = "Notices",
        titleEn = titleEn.trim(),
        titleBn = titleEn.trim(),
        bodyEn = bodyEn.trim(),
        bodyBn = bodyBn.trim(),
      )
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .sendAdminNotification(actor, notif)
        .onSuccess {
          postBanner(false, "Notification delivered.", "নোটিফিকেশন পাঠানো হয়েছে।")
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to send notification.", "নোটিফিকেশন পাঠানো যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  private fun requireAdminActorOrBanner(): UserProfile? {
    val profile = _uiState.value.authProfile
    val check =
      AcademyValidators.validateAdminAccess(
        actorUid = profile?.uid.orEmpty(),
        actorRole = profile?.resolvedRole(),
        isActive = profile?.isActive == true,
      )
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return null
    }
    return profile
  }

  private fun postBanner(isError: Boolean, en: String, bn: String) {
    _uiState.update { it.copy(actionBanner = PortalFeedbackBanner(isError, en, bn)) }
  }

  fun clearActionBanner() {
    _uiState.update { it.copy(actionBanner = null) }
  }
}
