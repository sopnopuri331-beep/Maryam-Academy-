package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirebaseClientProvider
import com.example.data.repository.FirestoreClassScheduleAndAttendanceRepository
import com.example.data.repository.FirestoreCommunityAndMessagingRepository
import com.example.data.repository.FirestoreExaminationAndCertificateRepository
import com.example.data.repository.FirestoreHomeworkAndQuranProgressRepository
import com.example.data.repository.FirestoreStudentAndTeacherDirectoryRepository
import com.example.model.AcademicYearCatalog
import com.example.model.AppNotification
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.AuthUiState
import com.example.model.ClassScheduleRecord
import com.example.model.ConversationThread
import com.example.model.DirectMessage
import com.example.model.ExamGrade
import com.example.model.FemaleTeacherProfile
import com.example.model.HomeworkAssignment
import com.example.model.HomeworkSubmission
import com.example.model.HomeworkSubmissionStatus
import com.example.model.NewsFeedPost
import com.example.model.NoticeAnnouncement
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.StudentProfile
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.PortalFeedbackBanner
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeacherPortalUiState(
  val isFirebaseConfigured: Boolean = false,
  val isAuthorizedTeacher: Boolean = false,
  val authDeniedReason: String? = null,
  val authProfile: UserProfile? = null,
  val teacherProfile: FemaleTeacherProfile? = null,
  val selectedAcademicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val isLoading: Boolean = false,
  val isSubmitting: Boolean = false,
  val assignedStudents: List<StudentProfile> = emptyList(),
  val selectedStudent: StudentProfile? = null,
  val schedules: List<ClassScheduleRecord> = emptyList(),
  val attendanceLog: List<AttendanceRecord> = emptyList(),
  val assignments: List<HomeworkAssignment> = emptyList(),
  val selectedAssignment: HomeworkAssignment? = null,
  val assignmentSubmissions: List<HomeworkSubmission> = emptyList(),
  val quranProgressLog: List<QuranProgressRecord> = emptyList(),
  val examResults: List<StudentExamResult> = emptyList(),
  val notices: List<NoticeAnnouncement> = emptyList(),
  val newsFeedPosts: List<NewsFeedPost> = emptyList(),
  val notifications: List<AppNotification> = emptyList(),
  val threads: List<ConversationThread> = emptyList(),
  val selectedThread: ConversationThread? = null,
  val selectedThreadMessages: List<DirectMessage> = emptyList(),
  val sectionErrors: Map<String, String> = emptyMap(),
  val actionBanner: PortalFeedbackBanner? = null,
) {
  val assignedStudentUids: Set<String>
    get() = assignedStudents.map { it.uid }.toSet()
}

class TeacherPortalViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val firebaseProvider = FirebaseClientProvider(application.applicationContext)
  private val directoryRepo = FirestoreStudentAndTeacherDirectoryRepository(firebaseProvider)
  private val scheduleRepo = FirestoreClassScheduleAndAttendanceRepository(firebaseProvider)
  private val homeworkRepo = FirestoreHomeworkAndQuranProgressRepository(firebaseProvider)
  private val examRepo = FirestoreExaminationAndCertificateRepository(firebaseProvider)
  private val communityRepo = FirestoreCommunityAndMessagingRepository(firebaseProvider)

  private val _uiState =
    MutableStateFlow(TeacherPortalUiState(isFirebaseConfigured = firebaseProvider.isConfigured()))
  val uiState: StateFlow<TeacherPortalUiState> = _uiState.asStateFlow()

  private var syncJob: Job? = null
  private var submissionsJob: Job? = null
  private var messagesJob: Job? = null
  private var lastSyncKey: String? = null

  fun syncWithAuthState(authState: AuthUiState) {
    val profile = (authState as? AuthUiState.Authenticated)?.profile
    val role = profile?.resolvedRole()
    val year = _uiState.value.selectedAcademicYear

    if (profile == null) {
      lastSyncKey = null
      syncJob?.cancel()
      submissionsJob?.cancel()
      messagesJob?.cancel()
      _uiState.value =
        TeacherPortalUiState(
          isFirebaseConfigured = firebaseProvider.isConfigured(),
          isAuthorizedTeacher = false,
          authDeniedReason = "Sign in with a verified Female Teacher (Ustadha) account to open this portal.",
          selectedAcademicYear = year,
        )
      return
    }

    val allowed =
      role == UserRole.FEMALE_TEACHER || role == UserRole.ADMIN || role == UserRole.SUPER_ADMIN
    if (!allowed) {
      lastSyncKey = null
      syncJob?.cancel()
      _uiState.value =
        TeacherPortalUiState(
          isFirebaseConfigured = firebaseProvider.isConfigured(),
          isAuthorizedTeacher = false,
          authProfile = profile,
          authDeniedReason =
            "Access restricted: only Female Teacher accounts can manage assigned classes and student marks.",
          selectedAcademicYear = year,
        )
      return
    }

    val syncKey = "${profile.uid}|${profile.role}|${profile.assignedBatch}|$year"
    if (lastSyncKey == syncKey) return
    lastSyncKey = syncKey

    _uiState.update {
      it.copy(
        isFirebaseConfigured = firebaseProvider.isConfigured(),
        isAuthorizedTeacher = true,
        authDeniedReason = null,
        authProfile = profile,
        isLoading = true,
        sectionErrors = emptyMap(),
      )
    }

    startTeacherStreams(profile, role, year)
  }

  fun selectAcademicYear(year: Int) {
    if (!AcademicYearCatalog.isSupportedYear(year)) {
      _uiState.update {
        it.copy(
          actionBanner =
            PortalFeedbackBanner(
              isError = true,
              messageEn = "Academic year must be between 2026 and 2050.",
              messageBn = "শিক্ষাবর্ষ ২০২৬ থেকে ২০৫০ সালের মধ্যে হতে হবে।",
            )
        )
      }
      return
    }
    _uiState.update { it.copy(selectedAcademicYear = year) }
    val profile = _uiState.value.authProfile ?: return
    val role = profile.resolvedRole() ?: return
    lastSyncKey = null
    startTeacherStreams(profile, role, year)
  }

  private fun startTeacherStreams(
    profile: UserProfile,
    role: UserRole,
    year: Int,
  ) {
    syncJob?.cancel()
    val teacherUid = profile.uid
    val fallbackBatches =
      profile.assignedBatch.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    syncJob =
      viewModelScope.launch {
        launch {
          directoryRepo.observeFemaleTeacherProfile(teacherUid).collect { res ->
            res
              .onSuccess { teacher ->
                _uiState.update {
                  it.copy(
                    teacherProfile = teacher,
                    isLoading = false,
                    sectionErrors = it.sectionErrors - "teacher_profile",
                  )
                }
                val batches =
                  teacher?.assignedBatchIds?.ifEmpty { fallbackBatches } ?: fallbackBatches
                launch { observeAssignedStudentsStream(teacherUid, batches, year) }
              }
              .onFailure { err ->
                recordSectionError("teacher_profile", err)
                launch { observeAssignedStudentsStream(teacherUid, fallbackBatches, year) }
              }
          }
        }

        launch {
          scheduleRepo.observeTeacherSchedules(teacherUid, year).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(schedules = list, isLoading = false, sectionErrors = it.sectionErrors - "schedules")
                }
              }
              .onFailure { recordSectionError("schedules", it) }
          }
        }

        launch {
          scheduleRepo.observeAttendanceByTeacher(teacherUid, year).collect { res ->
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
          homeworkRepo.observeAssignmentsByTeacher(teacherUid, year).collect { res ->
            res
              .onSuccess { list ->
                val current = _uiState.value.selectedAssignment
                val next = list.firstOrNull { it.id == current?.id } ?: list.firstOrNull()
                _uiState.update {
                  it.copy(
                    assignments = list,
                    selectedAssignment = next,
                    sectionErrors = it.sectionErrors - "assignments",
                  )
                }
                if (next != null && next.id != current?.id) {
                  observeSubmissionsForAssignment(next.id, role)
                }
              }
              .onFailure { recordSectionError("assignments", it) }
          }
        }

        launch {
          homeworkRepo.observeQuranProgressByTeacher(teacherUid, year).collect { res ->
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
          examRepo.observeExamResultsByTeacher(teacherUid, year).collect { res ->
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
                _uiState.update {
                  it.copy(newsFeedPosts = list, sectionErrors = it.sectionErrors - "news_feed")
                }
              }
              .onFailure { recordSectionError("news_feed", it) }
          }
        }

        launch {
          communityRepo.observeUserNotifications(teacherUid).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(notifications = list, sectionErrors = it.sectionErrors - "notifications")
                }
              }
              .onFailure { recordSectionError("notifications", it) }
          }
        }

        launch {
          communityRepo.observeUserThreads(teacherUid).collect { res ->
            res
              .onSuccess { list ->
                val current = _uiState.value.selectedThread
                val next = list.firstOrNull { it.id == current?.id } ?: list.firstOrNull()
                _uiState.update {
                  it.copy(
                    threads = list,
                    selectedThread = next,
                    sectionErrors = it.sectionErrors - "chat",
                  )
                }
                if (next != null && next.id != current?.id) {
                  observeThreadMessages(next.id)
                }
              }
              .onFailure { recordSectionError("chat", it) }
          }
        }
      }
  }

  private fun observeAssignedStudentsStream(
    teacherUid: String,
    batches: List<String>,
    year: Int,
  ) {
    viewModelScope.launch {
      directoryRepo.observeTeacherAssignedStudents(teacherUid, batches, year).collect { res ->
        res
          .onSuccess { list ->
            val current = _uiState.value.selectedStudent
            val next = list.firstOrNull { it.uid == current?.uid } ?: list.firstOrNull()
            _uiState.update {
              it.copy(
                assignedStudents = list,
                selectedStudent = next,
                isLoading = false,
                sectionErrors = it.sectionErrors - "students",
              )
            }
          }
          .onFailure { recordSectionError("students", it) }
      }
    }
  }

  private fun recordSectionError(section: String, error: Throwable) {
    val msg = error.message ?: "Failed to load $section."
    _uiState.update {
      it.copy(isLoading = false, sectionErrors = it.sectionErrors + (section to msg))
    }
  }

  fun selectStudent(student: StudentProfile) {
    _uiState.update { it.copy(selectedStudent = student) }
  }

  fun selectAssignmentForReview(assignment: HomeworkAssignment) {
    _uiState.update { it.copy(selectedAssignment = assignment) }
    val role = _uiState.value.authProfile?.resolvedRole()
    observeSubmissionsForAssignment(assignment.id, role)
  }

  private fun observeSubmissionsForAssignment(assignmentId: String, role: UserRole?) {
    submissionsJob?.cancel()
    if (assignmentId.isBlank()) return
    submissionsJob =
      viewModelScope.launch {
        homeworkRepo.observeSubmissionsForAssignment(assignmentId, role).collect { res ->
          res
            .onSuccess { list ->
              val assigned = _uiState.value.assignedStudentUids
              val scoped =
                if (role == UserRole.FEMALE_TEACHER && assigned.isNotEmpty()) {
                  list.filter { it.studentUid in assigned }
                } else {
                  list
                }
              _uiState.update { it.copy(assignmentSubmissions = scoped) }
            }
            .onFailure { recordSectionError("submissions", it) }
        }
      }
  }

  fun saveClassSchedule(
    courseId: String,
    courseTitle: String,
    batchId: String,
    batchName: String,
    daysOfWeek: List<String>,
    startTimeLabel: String,
    endTimeLabel: String,
    meetingPlatform: String,
    meetingUrl: String,
  ) {
    val profile = _uiState.value.authProfile ?: return
    val schedule =
      ClassScheduleRecord(
        courseId = courseId.trim(),
        courseTitle = courseTitle.trim(),
        batchId = batchId.trim(),
        batchName = batchName.trim(),
        teacherUid = profile.uid,
        teacherName = profile.fullName,
        daysOfWeek = daysOfWeek,
        startTimeLabel = startTimeLabel.trim(),
        endTimeLabel = endTimeLabel.trim(),
        meetingPlatform = meetingPlatform.ifBlank { "Zoom" },
        meetingUrl = meetingUrl.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateClassSchedule(schedule)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      scheduleRepo
        .saveClassSchedule(profile.resolvedRole(), schedule)
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Class schedule & HTTPS meeting link saved.",
                  "ক্লাস রুটিন ও মিটিং লিংক সংরক্ষিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Unable to save class schedule.",
                  "ক্লাস রুটিন সংরক্ষণ করা যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun recordStudentAttendance(
    studentUid: String,
    studentName: String,
    scheduleId: String,
    courseId: String,
    batchId: String,
    dateKey: String,
    status: AttendanceStatus,
    note: String,
  ) {
    val profile = _uiState.value.authProfile ?: return
    val record =
      AttendanceRecord(
        scheduleId = scheduleId.ifBlank { "sched_default" },
        courseId = courseId.ifBlank { "noorani_qaida" },
        batchId = batchId.ifBlank { profile.assignedBatch },
        studentUid = studentUid.trim(),
        studentName = studentName.trim(),
        teacherUid = profile.uid,
        dateKey = dateKey.trim(),
        status = status.firestoreKey,
        note = note.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateAttendanceRecord(record)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      scheduleRepo
        .recordAttendance(
          actorRole = profile.resolvedRole(),
          record = record,
          actorUid = profile.uid,
          assignedStudentUids = _uiState.value.assignedStudentUids,
        )
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Attendance recorded for $studentName (${status.labelEn}).",
                  "$studentName-এর উপস্থিতি (${status.labelBn}) সংরক্ষিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Unable to record attendance.",
                  "উপস্থিতি সংরক্ষণ করা যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun createHomeworkAssignment(
    courseId: String,
    batchId: String,
    titleEn: String,
    titleBn: String,
    instructionsEn: String,
    instructionsBn: String,
    requiresAudio: Boolean,
    maxScore: Int,
  ) {
    val profile = _uiState.value.authProfile ?: return
    val assignment =
      HomeworkAssignment(
        courseId = courseId.ifBlank { "noorani_qaida" },
        batchId = batchId.ifBlank { profile.assignedBatch },
        teacherUid = profile.uid,
        teacherName = profile.fullName,
        titleEn = titleEn.trim(),
        titleBn = titleBn.trim(),
        instructionsEn = instructionsEn.trim(),
        instructionsBn = instructionsBn.trim(),
        requiresAudioRecitation = requiresAudio,
        maxScore = maxScore,
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateHomeworkAssignment(assignment)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      homeworkRepo
        .publishHomeworkAssignment(profile.resolvedRole(), assignment)
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Homework assignment published for batch.",
                  "বাড়ির কাজ ও তিলাওয়াত অ্যাসাইনমেন্ট প্রকাশিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Failed to publish homework.",
                  "বাড়ির কাজ প্রকাশ করা যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun reviewAudioSubmission(
    submission: HomeworkSubmission,
    score: Int?,
    maxScore: Int,
    feedbackEn: String,
    feedbackBn: String,
    status: HomeworkSubmissionStatus,
  ) {
    val profile = _uiState.value.authProfile ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      homeworkRepo
        .reviewHomeworkSubmission(
          actorRole = profile.resolvedRole(),
          teacherUid = profile.uid,
          submissionId = submission.id,
          submissionStudentUid = submission.studentUid,
          score = score,
          maxScore = maxScore,
          feedbackEn = feedbackEn,
          feedbackBn = feedbackBn,
          status = status,
          assignedStudentUids = _uiState.value.assignedStudentUids,
        )
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Audio recitation feedback saved for ${submission.studentName}.",
                  "তিলাওয়াত মূল্যায়ন ও মতামত সংরক্ষিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Failed to review submission.",
                  "মূল্যায়ন সংরক্ষণ করা যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun logStudentQuranProgress(
    studentUid: String,
    courseId: String,
    juzNumber: Int,
    surahNumber: Int,
    surahNameEn: String,
    surahNameBn: String,
    ayahFrom: Int,
    ayahTo: Int,
    lessonCategory: String,
    fluencyRating: Int,
    tajweedNotesEn: String,
    tajweedNotesBn: String,
  ) {
    val profile = _uiState.value.authProfile ?: return
    val progress =
      QuranProgressRecord(
        studentUid = studentUid.trim(),
        teacherUid = profile.uid,
        courseId = courseId.ifBlank { "noorani_qaida" },
        juzNumber = juzNumber,
        surahNumber = surahNumber,
        surahNameEn = surahNameEn.trim(),
        surahNameBn = surahNameBn.trim(),
        ayahFrom = ayahFrom,
        ayahTo = ayahTo,
        lessonCategory = lessonCategory.ifBlank { "Sabaq" },
        fluencyRating = fluencyRating,
        tajweedNotesEn = tajweedNotesEn.trim(),
        tajweedNotesBn = tajweedNotesBn.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateQuranProgress(progress)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      homeworkRepo
        .logQuranProgress(
          actorRole = profile.resolvedRole(),
          progress = progress,
          actorUid = profile.uid,
          assignedStudentUids = _uiState.value.assignedStudentUids,
        )
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Quran progress logged (Juz $juzNumber • Surah $surahNumber).",
                  "কুরআন তিলাওয়াত অগ্রগতি সংরক্ষিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Failed to save Quran progress.",
                  "কুরআন অগ্রগতি সংরক্ষণ করা যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun publishStudentExamResult(
    examId: String,
    examTitleEn: String,
    examTitleBn: String,
    studentUid: String,
    studentName: String,
    courseId: String,
    marksObtained: Int,
    totalMarks: Int,
    remarksEn: String,
    remarksBn: String,
  ) {
    val profile = _uiState.value.authProfile ?: return
    val pct = if (totalMarks > 0) (marksObtained.toDouble() / totalMarks.toDouble()) * 100.0 else 0.0
    val grade = ExamGrade.fromPercentage(pct)
    val result =
      StudentExamResult(
        examId = examId.ifBlank { "exam_${_uiState.value.selectedAcademicYear}" },
        examTitleEn = examTitleEn.trim(),
        examTitleBn = examTitleBn.trim(),
        studentUid = studentUid.trim(),
        studentName = studentName.trim(),
        courseId = courseId.ifBlank { "noorani_qaida" },
        teacherUid = profile.uid,
        marksObtained = marksObtained,
        totalMarks = totalMarks,
        gradeLabelEn = grade.titleEn,
        gradeLabelBn = grade.titleBn,
        remarksEn = remarksEn.trim(),
        remarksBn = remarksBn.trim(),
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateExamResult(result)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      examRepo
        .publishStudentExamResult(
          actorRole = profile.resolvedRole(),
          result = result,
          actorUid = profile.uid,
          assignedStudentUids = _uiState.value.assignedStudentUids,
        )
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Marks submitted for $studentName (${grade.titleEn}).",
                  "$studentName-এর পরীক্ষার নম্বর সংরক্ষিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Failed to submit marks.",
                  "নম্বর জমা দেওয়া যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun publishTeacherClassPost(
    titleEn: String,
    titleBn: String,
    bodyEn: String,
    bodyBn: String,
    category: String,
  ) {
    val profile = _uiState.value.authProfile ?: return
    val post =
      NewsFeedPost(
        authorUid = profile.uid,
        authorName = profile.fullName,
        authorRole = profile.resolvedRole()?.firestoreKey ?: UserRole.FEMALE_TEACHER.firestoreKey,
        titleEn = titleEn.trim(),
        titleBn = titleBn.trim(),
        bodyEn = bodyEn.trim(),
        bodyBn = bodyBn.trim(),
        category = category.ifBlank { "Class Update" },
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateNewsFeedPost(post)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      communityRepo
        .publishNewsFeedPost(profile.resolvedRole(), post)
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Class announcement posted to students.",
                  "ক্লাস ঘোষণা প্রকাশিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Unable to publish announcement.",
                  "ঘোষণা প্রকাশ করা যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun selectThread(thread: ConversationThread) {
    _uiState.update { it.copy(selectedThread = thread) }
    observeThreadMessages(thread.id)
  }

  private fun observeThreadMessages(threadId: String) {
    messagesJob?.cancel()
    if (threadId.isBlank()) return
    messagesJob =
      viewModelScope.launch {
        communityRepo.observeThreadMessages(threadId).collect { res ->
          res
            .onSuccess { msgs -> _uiState.update { it.copy(selectedThreadMessages = msgs) } }
            .onFailure { recordSectionError("chat_messages", it) }
        }
      }
  }

  fun sendDirectMessage(body: String) {
    val profile = _uiState.value.authProfile
    val thread = _uiState.value.selectedThread
    if (profile == null || thread == null) {
      _uiState.update {
        it.copy(
          actionBanner =
            PortalFeedbackBanner(
              true,
              "Select an assigned student thread before sending a message.",
              "বার্তা পাঠাতে একটি ছাত্রী চ্যাট থ্রেড নির্বাচন করুন।",
            )
        )
      }
      return
    }
    val message =
      DirectMessage(
        threadId = thread.id,
        senderUid = profile.uid,
        senderName = profile.fullName,
        senderRole = profile.resolvedRole()?.firestoreKey ?: UserRole.FEMALE_TEACHER.firestoreKey,
        body = body.trim(),
      )
    val check = AcademyValidators.validateDirectMessage(message)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      communityRepo
        .sendDirectMessage(message)
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Message delivered to ${thread.studentName.ifBlank { "Student" }}.",
                  "শিক্ষার্থীর কাছে বার্তা পাঠানো হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Failed to send message.",
                  "বার্তা পাঠানো যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun markNotificationRead(notificationId: String) {
    viewModelScope.launch {
      communityRepo.markNotificationRead(notificationId).onFailure { err ->
        _uiState.update {
          it.copy(
            actionBanner =
              PortalFeedbackBanner(
                true,
                err.message ?: "Failed to update notification.",
                "নোটিফিকেশন হালনাগাদ করা যায়নি।",
              )
          )
        }
      }
    }
  }

  fun updateTeacherSettings(fullName: String, phone: String) {
    val profile = _uiState.value.authProfile ?: return
    val currentRole = profile.resolvedRole() ?: UserRole.FEMALE_TEACHER
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      directoryRepo
        .updateSelfUserProfile(
          actorProfile = profile,
          requestedRole = currentRole,
          requestedIsActive = profile.isActive,
          newFullName = fullName,
          newPhone = phone,
        )
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Teacher contact settings saved (role & permissions immutable).",
                  "শিক্ষিকা প্রোফাইল সেটিংস সংরক্ষিত হয়েছে।",
                ),
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  true,
                  err.message ?: "Failed to update teacher settings.",
                  "প্রোফাইল সেটিংস সংরক্ষণ করা যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun clearActionBanner() {
    _uiState.update { it.copy(actionBanner = null) }
  }
}
