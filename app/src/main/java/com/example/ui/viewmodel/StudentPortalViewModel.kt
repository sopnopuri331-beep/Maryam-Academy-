package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirebaseClientProvider
import com.example.data.repository.FirestoreClassScheduleAndAttendanceRepository
import com.example.data.repository.FirestoreCommunityAndMessagingRepository
import com.example.data.repository.FirestoreExaminationAndCertificateRepository
import com.example.data.repository.FirestoreFinanceAndPaymentRepository
import com.example.data.repository.FirestoreHomeworkAndQuranProgressRepository
import com.example.data.repository.FirestoreStudentAndTeacherDirectoryRepository
import com.example.model.AcademicYearCatalog
import com.example.model.AcademyCertificate
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.AppNotification
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.AuthUiState
import com.example.model.ClassScheduleRecord
import com.example.model.ConversationThread
import com.example.model.DirectMessage
import com.example.model.FeeVerificationStatus
import com.example.model.FemaleTeacherProfile
import com.example.model.HomeworkAssignment
import com.example.model.HomeworkSubmission
import com.example.model.MobileBankingSubmission
import com.example.model.MonthlyFeeInvoice
import com.example.model.NoticeAnnouncement
import com.example.model.PaymentMethod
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

data class StudentPortalUiState(
  val isFirebaseConfigured: Boolean = false,
  val isSignedIn: Boolean = false,
  val authProfile: UserProfile? = null,
  val approvedAdmission: AdmissionApplication? = null,
  val selectedAcademicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val isLoading: Boolean = false,
  val isSubmitting: Boolean = false,
  val studentProfile: StudentProfile? = null,
  val assignedTeacher: FemaleTeacherProfile? = null,
  val schedules: List<ClassScheduleRecord> = emptyList(),
  val attendance: List<AttendanceRecord> = emptyList(),
  val quranProgress: List<QuranProgressRecord> = emptyList(),
  val assignments: List<HomeworkAssignment> = emptyList(),
  val submissions: List<HomeworkSubmission> = emptyList(),
  val examResults: List<StudentExamResult> = emptyList(),
  val invoices: List<MonthlyFeeInvoice> = emptyList(),
  val paymentSubmissions: List<MobileBankingSubmission> = emptyList(),
  val notices: List<NoticeAnnouncement> = emptyList(),
  val notifications: List<AppNotification> = emptyList(),
  val threads: List<ConversationThread> = emptyList(),
  val selectedThread: ConversationThread? = null,
  val selectedThreadMessages: List<DirectMessage> = emptyList(),
  val certificates: List<AcademyCertificate> = emptyList(),
  val sectionErrors: Map<String, String> = emptyMap(),
  val actionBanner: PortalFeedbackBanner? = null,
) {
  val attendancePercentage: Float
    get() {
      if (attendance.isEmpty()) return 0f
      val attended =
        attendance.count {
          val st = it.resolvedStatus()
          st == AttendanceStatus.PRESENT || st == AttendanceStatus.LATE
        }
      return (attended.toFloat() / attendance.size.toFloat()) * 100f
    }

  val averageExamPercentage: Float
    get() {
      if (examResults.isEmpty()) return 0f
      return examResults.map { it.percentage() }.average().toFloat()
    }

  val latestJuzNumber: Int
    get() = quranProgress.maxOfOrNull { it.juzNumber } ?: 0

  val verifiedReceipts: List<MobileBankingSubmission>
    get() = paymentSubmissions.filter { it.resolvedStatus() == FeeVerificationStatus.VERIFIED }

  val isCertificateEligible: Boolean
    get() =
      certificates.any { !it.isRevoked } ||
        (examResults.isNotEmpty() && averageExamPercentage >= 70f && attendancePercentage >= 75f)
}

class StudentPortalViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val firebaseProvider = FirebaseClientProvider(application.applicationContext)
  private val directoryRepo = FirestoreStudentAndTeacherDirectoryRepository(firebaseProvider)
  private val scheduleRepo = FirestoreClassScheduleAndAttendanceRepository(firebaseProvider)
  private val homeworkRepo = FirestoreHomeworkAndQuranProgressRepository(firebaseProvider)
  private val examRepo = FirestoreExaminationAndCertificateRepository(firebaseProvider)
  private val financeRepo = FirestoreFinanceAndPaymentRepository(firebaseProvider)
  private val communityRepo = FirestoreCommunityAndMessagingRepository(firebaseProvider)

  private val _uiState =
    MutableStateFlow(StudentPortalUiState(isFirebaseConfigured = firebaseProvider.isConfigured()))
  val uiState: StateFlow<StudentPortalUiState> = _uiState.asStateFlow()

  private var syncJob: Job? = null
  private var threadMessagesJob: Job? = null
  private var lastSyncKey: String? = null

  fun syncWithAuthAndAdmissions(
    authState: AuthUiState,
    admissions: List<AdmissionApplication>,
  ) {
    val profile = (authState as? AuthUiState.Authenticated)?.profile
    val approvedApp =
      admissions.firstOrNull { it.resolvedStatus() == AdmissionStatus.APPROVED }
        ?: admissions.firstOrNull()
    val year = _uiState.value.selectedAcademicYear

    if (profile == null) {
      lastSyncKey = null
      syncJob?.cancel()
      threadMessagesJob?.cancel()
      _uiState.value =
        StudentPortalUiState(
          isFirebaseConfigured = firebaseProvider.isConfigured(),
          isSignedIn = false,
          selectedAcademicYear = year,
        )
      return
    }

    val syncKey =
      "${profile.uid}|${profile.role}|${profile.assignedBatch}|${approvedApp?.id}|${approvedApp?.courseId}|$year"
    if (lastSyncKey == syncKey) return
    lastSyncKey = syncKey

    _uiState.update {
      it.copy(
        isFirebaseConfigured = firebaseProvider.isConfigured(),
        isSignedIn = true,
        authProfile = profile,
        approvedAdmission = approvedApp,
        isLoading = true,
        sectionErrors = emptyMap(),
      )
    }

    startStudentStreams(profile, approvedApp, year)
  }

  fun selectAcademicYear(year: Int) {
    if (!AcademicYearCatalog.isSupportedYear(year)) {
      _uiState.update {
        it.copy(
          actionBanner =
            PortalFeedbackBanner(
              isError = true,
              messageEn = "Select an academic year between 2026 and 2050.",
              messageBn = "শিক্ষাবর্ষ ২০২৬ থেকে ২০৫০ সালের মধ্যে নির্বাচন করুন।",
            )
        )
      }
      return
    }
    _uiState.update { it.copy(selectedAcademicYear = year) }
    val profile = _uiState.value.authProfile ?: return
    lastSyncKey = null
    startStudentStreams(profile, _uiState.value.approvedAdmission, year)
  }

  private fun startStudentStreams(
    profile: UserProfile,
    approvedApp: AdmissionApplication?,
    year: Int,
  ) {
    syncJob?.cancel()
    val role = profile.resolvedRole() ?: UserRole.STUDENT
    val uid = profile.uid
    val fallbackCourseId = approvedApp?.courseId?.ifBlank { "noorani_qaida" } ?: "noorani_qaida"
    val fallbackBatchId = profile.assignedBatch.ifBlank { "batch_default" }

    syncJob =
      viewModelScope.launch {
        launch {
          directoryRepo.observeStudentProfile(uid, requesterUid = uid, requesterRole = role).collect {
            res ->
            res
              .onSuccess { sp ->
                _uiState.update {
                  it.copy(studentProfile = sp, isLoading = false, sectionErrors = it.sectionErrors - "profile")
                }
                val batchToLoad = sp?.batchId?.ifBlank { fallbackBatchId } ?: fallbackBatchId
                val courseToLoad = sp?.enrolledCourseId?.ifBlank { fallbackCourseId } ?: fallbackCourseId
                launch { observeBatchAndCourse(batchToLoad, courseToLoad, year, uid, role) }
              }
              .onFailure { err ->
                recordSectionError("profile", err)
                launch { observeBatchAndCourse(fallbackBatchId, fallbackCourseId, year, uid, role) }
              }
          }
        }

        launch {
          scheduleRepo.observeStudentAttendance(uid, year, requesterUid = uid, requesterRole = role)
            .collect { res ->
              res
                .onSuccess { list ->
                  _uiState.update {
                    it.copy(attendance = list, sectionErrors = it.sectionErrors - "attendance")
                  }
                }
                .onFailure { recordSectionError("attendance", it) }
            }
        }

        launch {
          homeworkRepo.observeQuranProgress(uid, year, requesterUid = uid, requesterRole = role)
            .collect { res ->
              res
                .onSuccess { list ->
                  _uiState.update {
                    it.copy(quranProgress = list, sectionErrors = it.sectionErrors - "progress")
                  }
                }
                .onFailure { recordSectionError("progress", it) }
            }
        }

        launch {
          homeworkRepo
            .observeStudentSubmissions(
              assignmentId = "",
              studentUid = uid,
              requesterUid = uid,
              requesterRole = role,
            )
            .collect { res ->
              res
                .onSuccess { list ->
                  _uiState.update {
                    it.copy(submissions = list, sectionErrors = it.sectionErrors - "submissions")
                  }
                }
                .onFailure { recordSectionError("submissions", it) }
            }
        }

        launch {
          examRepo.observeStudentResults(uid, year, requesterUid = uid, requesterRole = role)
            .collect { res ->
              res
                .onSuccess { list ->
                  _uiState.update {
                    it.copy(examResults = list, sectionErrors = it.sectionErrors - "results")
                  }
                }
                .onFailure { recordSectionError("results", it) }
            }
        }

        launch {
          examRepo.observeStudentCertificates(uid, requesterUid = uid, requesterRole = role).collect {
            res ->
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
          financeRepo.observeStudentInvoices(uid, year, requesterUid = uid, requesterRole = role)
            .collect { res ->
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
          financeRepo
            .observePaymentSubmissionsForStudent(uid, year, requesterUid = uid, requesterRole = role)
            .collect { res ->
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
          communityRepo.observeUserNotifications(uid).collect { res ->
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
          communityRepo.observeUserThreads(uid).collect { res ->
            res
              .onSuccess { list ->
                val currentSelected = _uiState.value.selectedThread
                val nextSelected =
                  list.firstOrNull { it.id == currentSelected?.id } ?: list.firstOrNull()
                _uiState.update {
                  it.copy(
                    threads = list,
                    selectedThread = nextSelected,
                    sectionErrors = it.sectionErrors - "chat",
                  )
                }
                if (nextSelected != null && nextSelected.id != currentSelected?.id) {
                  observeThreadMessages(nextSelected.id)
                }
              }
              .onFailure { recordSectionError("chat", it) }
          }
        }
      }
  }

  private fun observeBatchAndCourse(
    batchId: String,
    courseId: String,
    year: Int,
    studentUid: String,
    role: UserRole,
  ) {
    viewModelScope.launch {
      launch {
        scheduleRepo.observeSchedulesForBatch(batchId, year).collect { res ->
          res
            .onSuccess { list ->
              _uiState.update {
                it.copy(schedules = list, isLoading = false, sectionErrors = it.sectionErrors - "schedules")
              }
              val teacherUid = list.firstOrNull()?.teacherUid.orEmpty()
              if (teacherUid.isNotBlank()) {
                launch {
                  directoryRepo.observeFemaleTeacherProfile(teacherUid).collect { tRes ->
                    tRes.onSuccess { teacher -> _uiState.update { it.copy(assignedTeacher = teacher) } }
                  }
                }
              }
            }
            .onFailure { recordSectionError("schedules", it) }
        }
      }

      launch {
        homeworkRepo.observeHomeworkAssignments(courseId, year).collect { res ->
          res
            .onSuccess { list ->
              _uiState.update {
                it.copy(assignments = list, sectionErrors = it.sectionErrors - "assignments")
              }
            }
            .onFailure { recordSectionError("assignments", it) }
        }
      }
    }
  }

  private fun recordSectionError(section: String, error: Throwable) {
    val msg = error.message ?: "Unable to load $section records."
    _uiState.update {
      it.copy(isLoading = false, sectionErrors = it.sectionErrors + (section to msg))
    }
  }

  fun selectThread(thread: ConversationThread) {
    _uiState.update { it.copy(selectedThread = thread) }
    observeThreadMessages(thread.id)
  }

  private fun observeThreadMessages(threadId: String) {
    threadMessagesJob?.cancel()
    if (threadId.isBlank()) return
    threadMessagesJob =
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
              isError = true,
              messageEn = "Sign in and select an active Ustadha conversation thread first.",
              messageBn = "বার্তা পাঠাতে অনুগ্রহ করে লগইন করুন এবং চ্যাট থ্রেড নির্বাচন করুন।",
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
        senderRole = profile.resolvedRole()?.firestoreKey ?: UserRole.STUDENT.firestoreKey,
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
                  "Message sent to ${thread.teacherName.ifBlank { "Teacher" }}.",
                  "শিক্ষিকার কাছে বার্তা পাঠানো হয়েছে।",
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

  fun submitHomeworkRecitation(
    assignmentId: String,
    writtenNote: String,
    audioHttpsUrl: String,
    pickedAudioFileName: String?,
  ) {
    val profile = _uiState.value.authProfile
    if (profile == null) {
      _uiState.update {
        it.copy(
          actionBanner =
            PortalFeedbackBanner(
              true,
              "Sign in as a student to submit homework audio.",
              "হোমওয়ার্ক জমা দিতে শিক্ষার্থীর অ্যাকাউন্টে লগইন করুন।",
            )
        )
      }
      return
    }

    val combinedNote =
      buildString {
        if (writtenNote.isNotBlank()) append(writtenNote.trim())
        if (!pickedAudioFileName.isNullOrBlank()) {
          if (isNotEmpty()) append(" • ")
          append("Selected device audio: $pickedAudioFileName")
        }
      }

    val submission =
      HomeworkSubmission(
        assignmentId = assignmentId.ifBlank { "manual_recitation" },
        studentUid = profile.uid,
        studentName = profile.fullName,
        writtenNote = combinedNote,
        audioDownloadUrl = audioHttpsUrl.trim(),
        audioDurationSeconds = if (audioHttpsUrl.isNotBlank() || !pickedAudioFileName.isNullOrBlank()) 90 else 0,
        academicYear = _uiState.value.selectedAcademicYear,
      )

    val check = AcademyValidators.validateHomeworkSubmission(submission)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      homeworkRepo
        .submitHomework(
          submission = submission,
          requesterUid = profile.uid,
          requesterRole = profile.resolvedRole(),
        )
        .onSuccess { docId ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Recitation submission saved (Ref: $docId).",
                  "তিলাওয়াত অ্যাসাইনমেন্ট জমা হয়েছে।",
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
                  err.message ?: "Unable to submit homework.",
                  "হোমওয়ার্ক জমা দেওয়া যায়নি।",
                ),
            )
          }
        }
    }
  }

  fun submitFeePayment(
    invoiceId: String,
    paymentMethod: PaymentMethod,
    transactionId: String,
    senderLastFourDigits: String,
    amountBdt: Int,
    billingMonth: Int,
  ) {
    val profile = _uiState.value.authProfile
    if (profile == null) {
      _uiState.update {
        it.copy(
          actionBanner =
            PortalFeedbackBanner(
              true,
              "Sign in as an enrolled student to submit payment TxID.",
              "পেমেন্ট তথ্য জমা দিতে লগইন করুন।",
            )
        )
      }
      return
    }
    val submission =
      MobileBankingSubmission(
        invoiceId = invoiceId.ifBlank { "fee_${_uiState.value.selectedAcademicYear}_$billingMonth" },
        studentUid = profile.uid,
        studentName = profile.fullName,
        paymentMethod = paymentMethod.firestoreKey,
        transactionId = transactionId.trim().uppercase(),
        senderLastFourDigits = senderLastFourDigits.trim(),
        amountBdt = amountBdt,
        billingMonth = billingMonth,
        academicYear = _uiState.value.selectedAcademicYear,
      )
    val check = AcademyValidators.validateMobilePaymentSubmission(submission)
    if (check is ValidationResult.Invalid) {
      _uiState.update {
        it.copy(actionBanner = PortalFeedbackBanner(true, check.messageEn, check.messageBn))
      }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      financeRepo
        .submitMobileBankingPayment(
          submission = submission,
          requesterUid = profile.uid,
          requesterRole = profile.resolvedRole(),
        )
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              actionBanner =
                PortalFeedbackBanner(
                  false,
                  "Payment submitted for admin verification (TxID: ${submission.transactionId}).",
                  "বিকাশ/নগদ পেমেন্ট যাচাইয়ের জন্য জমা হয়েছে।",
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
                  err.message ?: "Payment submission failed.",
                  "পেমেন্ট জমা দেওয়া যায়নি।",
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

  fun updateOwnContactPhone(fullName: String, phone: String) {
    val profile = _uiState.value.authProfile ?: return
    val currentRole = profile.resolvedRole() ?: UserRole.STUDENT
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
                  "Contact details updated securely (role & status locked).",
                  "প্রোফাইলের তথ্য নিরাপদে হালনাগাদ হয়েছে।",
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
                  err.message ?: "Profile update failed.",
                  "প্রোফাইল হালনাগাদ করা যায়নি।",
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
