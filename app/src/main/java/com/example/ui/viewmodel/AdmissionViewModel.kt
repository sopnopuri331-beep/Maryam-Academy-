package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirebaseClientProvider
import com.example.data.repository.FirestoreAdmissionWorkflowRepository
import com.example.model.AcademicYearCatalog
import com.example.model.AcademyIdGenerator
import com.example.model.AcademyUiCatalog
import com.example.model.AdmissionApplication
import com.example.model.AdmissionHistoryEntry
import com.example.model.AdmissionStatus
import com.example.model.AuthUiState
import com.example.model.GenderPolicy
import com.example.model.StudentEnrollmentActivationResult
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdmissionSummaryStats(
  val total: Int = 0,
  val pendingAndUnderReview: Int = 0,
  val approved: Int = 0,
  val rejected: Int = 0,
)

data class AdmissionFeedbackBanner(
  val isError: Boolean,
  val messageEn: String,
  val messageBn: String,
)

class AdmissionViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val firebaseProvider = FirebaseClientProvider(application.applicationContext)
  private val admissionRepository = FirestoreAdmissionWorkflowRepository(firebaseProvider)

  private val _draftApplication = MutableStateFlow<AdmissionApplication?>(null)
  val draftApplication: StateFlow<AdmissionApplication?> = _draftApplication.asStateFlow()

  private val _remoteApplicantAdmissions = MutableStateFlow<List<AdmissionApplication>>(emptyList())
  private val _remoteAdminAdmissions = MutableStateFlow<List<AdmissionApplication>>(emptyList())
  private val _localReviewOverrides = MutableStateFlow<Map<String, AdmissionApplication>>(emptyMap())

  private val _adminSearchQuery = MutableStateFlow("")
  val adminSearchQuery: StateFlow<String> = _adminSearchQuery.asStateFlow()

  private val _adminStatusFilter = MutableStateFlow<AdmissionStatus?>(null)
  val adminStatusFilter: StateFlow<AdmissionStatus?> = _adminStatusFilter.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _feedback = MutableStateFlow<AdmissionFeedbackBanner?>(null)
  val feedback: StateFlow<AdmissionFeedbackBanner?> = _feedback.asStateFlow()

  private val _lastActivation = MutableStateFlow<StudentEnrollmentActivationResult?>(null)
  val lastActivation: StateFlow<StudentEnrollmentActivationResult?> = _lastActivation.asStateFlow()

  val studentApplications: StateFlow<List<AdmissionApplication>> =
    combine(_draftApplication, _remoteApplicantAdmissions, _localReviewOverrides) {
        draft,
        remote,
        overrides ->
        val mergedRemote = remote.map { overrides[it.id] ?: it }
        if (draft != null) listOf(draft) + mergedRemote else mergedRemote
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allAdminApplications: StateFlow<List<AdmissionApplication>> =
    combine(_remoteAdminAdmissions, _localReviewOverrides) { remote, overrides ->
        remote.map { overrides[it.id] ?: it }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val filteredAdminApplications: StateFlow<List<AdmissionApplication>> =
    combine(allAdminApplications, _adminSearchQuery, _adminStatusFilter) { list, query, filter ->
        val q = query.trim().lowercase(Locale.US)
        list.filter { app ->
          val matchesFilter = filter == null || app.resolvedStatus() == filter
          val matchesQuery =
            q.isEmpty() ||
              app.studentName.lowercase(Locale.US).contains(q) ||
              app.email.lowercase(Locale.US).contains(q) ||
              app.phone.lowercase(Locale.US).contains(q) ||
              app.courseTitle.lowercase(Locale.US).contains(q) ||
              app.applicationNumber.lowercase(Locale.US).contains(q)
          matchesFilter && matchesQuery
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminSummaryStats: StateFlow<AdmissionSummaryStats> =
    combine(allAdminApplications, _adminStatusFilter) { list, _ ->
        AdmissionSummaryStats(
          total = list.size,
          pendingAndUnderReview =
            list.count {
              val s = it.resolvedStatus()
              s == AdmissionStatus.SUBMITTED || s == AdmissionStatus.UNDER_REVIEW
            },
          approved = list.count { it.resolvedStatus() == AdmissionStatus.APPROVED },
          rejected = list.count { it.resolvedStatus() == AdmissionStatus.REJECTED },
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdmissionSummaryStats())

  private var applicantJob: Job? = null
  private var adminJob: Job? = null
  private var observedUid: String? = null
  private var observedRole: UserRole? = null

  fun syncWithAuthState(authState: AuthUiState) {
    val profile = (authState as? AuthUiState.Authenticated)?.profile
    val role = profile?.resolvedRole()
    if (profile == null) {
      observedUid = null
      observedRole = null
      applicantJob?.cancel()
      adminJob?.cancel()
      _remoteApplicantAdmissions.value = emptyList()
      _remoteAdminAdmissions.value = emptyList()
      return
    }
    if (observedUid == profile.uid && observedRole == role) return

    observedUid = profile.uid
    observedRole = role

    applicantJob?.cancel()
    applicantJob =
      viewModelScope.launch {
        admissionRepository.observeApplicantAdmissions(profile.uid).collect { result ->
          result.onSuccess { list -> _remoteApplicantAdmissions.value = list }
        }
      }

    adminJob?.cancel()
    if (role == UserRole.ADMIN || role == UserRole.SUPER_ADMIN) {
      adminJob =
        viewModelScope.launch {
          admissionRepository.observeAdmissionsForReview(role).collect { result ->
            result.onSuccess { list -> _remoteAdminAdmissions.value = list }
          }
        }
    } else {
      _remoteAdminAdmissions.value = emptyList()
    }
  }

  fun saveDraft(
    studentName: String,
    fatherName: String,
    dateOfBirth: String,
    permanentAddress: String,
    presentAddress: String,
    mobileNumber: String,
    email: String,
    selectedCourse: String,
    selectedBatch: String,
    guardianName: String,
    guardianPhone: String,
    consentAccepted: Boolean,
    academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  ) {
    val ageEstimate = calculateAgeFromDob(dateOfBirth)
    val draftNo =
      _draftApplication.value?.applicationNumber?.ifBlank { null }
        ?: AcademyIdGenerator.generateApplicationNumber(academicYear)
    val nowLabel = currentTimeLabel()
    _draftApplication.value =
      AdmissionApplication(
        id = "local_draft",
        applicationNumber = draftNo,
        submittedByUid = observedUid.orEmpty(),
        studentName = studentName.trim(),
        fatherName = fatherName.trim(),
        dateOfBirth = dateOfBirth.trim(),
        studentAge = ageEstimate,
        gender = GenderPolicy.FEMALE_KEY,
        permanentAddress = permanentAddress.trim(),
        presentAddress = presentAddress.trim(),
        guardianName = guardianName.trim().ifBlank { fatherName.trim() },
        guardianPhone = guardianPhone.trim(),
        phone = mobileNumber.trim(),
        email = email.trim(),
        courseId = resolveCourseId(selectedCourse),
        courseTitle = selectedCourse.trim(),
        preferredBatchTiming = selectedBatch,
        academicYear = academicYear,
        consentAccepted = consentAccepted,
        status = AdmissionStatus.DRAFT.firestoreKey,
        historyEntries =
          listOf(
            AdmissionHistoryEntry(
              status = AdmissionStatus.DRAFT.firestoreKey,
              note = "Draft saved locally on device.",
              actorUid = observedUid.orEmpty(),
              actorRole = UserRole.STUDENT.firestoreKey,
              timestampLabel = nowLabel,
            )
          ),
      )
    _feedback.value =
      AdmissionFeedbackBanner(
        isError = false,
        messageEn = "Admission draft saved ($draftNo). Complete and submit when ready.",
        messageBn = "ভর্তির খসড়া সংরক্ষিত হয়েছে ($draftNo)। প্রস্তুত হলে আবেদন জমা দিন।",
      )
  }

  fun submitAdmission(
    authProfile: UserProfile?,
    studentName: String,
    fatherName: String,
    dateOfBirth: String,
    permanentAddress: String,
    presentAddress: String,
    mobileNumber: String,
    email: String,
    selectedCourse: String,
    selectedBatch: String,
    guardianName: String,
    guardianPhone: String,
    genderSelection: String,
    consentAccepted: Boolean,
    academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  ) {
    if (authProfile == null || !firebaseProvider.isConfigured()) {
      _feedback.value =
        AdmissionFeedbackBanner(
          isError = true,
          messageEn = "Please sign in with an active Firebase account before submitting admission.",
          messageBn = "ভর্তি আবেদন জমা দেওয়ার আগে আপনার অ্যাকাউন্টে লগইন করুন।",
        )
      return
    }

    val ageFromDob = calculateAgeFromDob(dateOfBirth)
    val appNo =
      _draftApplication.value?.applicationNumber?.ifBlank { null }
        ?: AcademyIdGenerator.generateApplicationNumber(academicYear)

    val application =
      AdmissionApplication(
        applicationNumber = appNo,
        submittedByUid = authProfile.uid,
        studentName = studentName.trim(),
        fatherName = fatherName.trim(),
        dateOfBirth = dateOfBirth.trim(),
        studentAge = ageFromDob,
        gender = genderSelection,
        permanentAddress = permanentAddress.trim(),
        presentAddress = presentAddress.trim(),
        guardianName = guardianName.trim().ifBlank { fatherName.trim() },
        guardianPhone = guardianPhone.trim(),
        phone = mobileNumber.trim(),
        email = email.trim(),
        courseId = resolveCourseId(selectedCourse),
        courseTitle = selectedCourse.trim(),
        preferredBatchTiming = selectedBatch,
        academicYear = academicYear,
        consentAccepted = consentAccepted,
        status = AdmissionStatus.SUBMITTED.firestoreKey,
      )

    val formCheck = AcademyValidators.validateFullAdmissionForm(application)
    if (formCheck is ValidationResult.Invalid) {
      _feedback.value =
        AdmissionFeedbackBanner(
          isError = true,
          messageEn = formCheck.messageEn,
          messageBn = formCheck.messageBn,
        )
      return
    }

    val duplicateCheck =
      AcademyValidators.validateNoDuplicateAdmission(application, _remoteApplicantAdmissions.value)
    if (duplicateCheck is ValidationResult.Invalid) {
      _feedback.value =
        AdmissionFeedbackBanner(
          isError = true,
          messageEn = duplicateCheck.messageEn,
          messageBn = duplicateCheck.messageBn,
        )
      return
    }

    viewModelScope.launch {
      _isBusy.value = true
      val result = admissionRepository.submitAdmission(application)
      result
        .onSuccess { docId ->
          val nowLabel = currentTimeLabel()
          val submittedRecord =
            application.copy(
              id = docId,
              historyEntries =
                listOf(
                  AdmissionHistoryEntry(
                    status = AdmissionStatus.SUBMITTED.firestoreKey,
                    note = "Application submitted to Cloud Firestore ($appNo).",
                    actorUid = authProfile.uid,
                    actorRole = UserRole.STUDENT.firestoreKey,
                    timestampLabel = nowLabel,
                  )
                ),
            )
          _localReviewOverrides.value = _localReviewOverrides.value + (docId to submittedRecord)
          _draftApplication.value = null
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = false,
              messageEn = "Application submitted! Application No: $appNo (Ref: $docId)",
              messageBn = "আবেদন সফলভাবে জমা হয়েছে! আবেদন নম্বর: $appNo",
            )
        }
        .onFailure { error ->
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = true,
              messageEn = error.message ?: "Unable to submit admission application.",
              messageBn = "ভর্তি আবেদন জমা দেওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
            )
        }
      _isBusy.value = false
    }
  }

  fun markApplicationUnderReview(
    reviewerProfile: UserProfile?,
    application: AdmissionApplication,
    adminNote: String,
  ) {
    val role = reviewerProfile?.resolvedRole()
    val transitionCheck =
      AcademyValidators.validateAdmissionStatusTransition(
        current = application.resolvedStatus(),
        next = AdmissionStatus.UNDER_REVIEW,
        actorRole = role,
      )
    if (transitionCheck is ValidationResult.Invalid) {
      _feedback.value =
        AdmissionFeedbackBanner(
          isError = true,
          messageEn = transitionCheck.messageEn,
          messageBn = transitionCheck.messageBn,
        )
      return
    }

    viewModelScope.launch {
      _isBusy.value = true
      val result =
        admissionRepository.reviewAdmission(
          reviewerUid = reviewerProfile?.uid.orEmpty(),
          reviewerRole = role,
          admissionId = application.id,
          decision = AdmissionStatus.UNDER_REVIEW,
          remarks = adminNote.ifBlank { "Application moved to Under Review." },
        )
      result
        .onSuccess {
          val updated =
            application.copy(
              status = AdmissionStatus.UNDER_REVIEW.firestoreKey,
              reviewRemarks = adminNote.ifBlank { "Under administrative review." },
              reviewedByUid = reviewerProfile?.uid.orEmpty(),
              historyEntries =
                application.historyEntries +
                  AdmissionHistoryEntry(
                    status = AdmissionStatus.UNDER_REVIEW.firestoreKey,
                    note = adminNote.ifBlank { "Marked as Under Review" },
                    actorUid = reviewerProfile?.uid.orEmpty(),
                    actorRole = role?.firestoreKey.orEmpty(),
                    timestampLabel = currentTimeLabel(),
                  ),
            )
          _localReviewOverrides.value =
            _localReviewOverrides.value + (application.id to updated)
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = false,
              messageEn = "Application marked Under Review.",
              messageBn = "আবেদনটি পর্যালোচনাধীন হিসেবে চিহ্নিত করা হয়েছে।",
            )
        }
        .onFailure { error ->
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = true,
              messageEn = error.message ?: "Failed to update status.",
              messageBn = "অবস্থা হালনাগাদ করা যায়নি।",
            )
        }
      _isBusy.value = false
    }
  }

  fun approveApplication(
    reviewerProfile: UserProfile?,
    application: AdmissionApplication,
    adminNote: String,
  ) {
    val role = reviewerProfile?.resolvedRole()
    val matchedCourse =
      AcademyUiCatalog.courses.firstOrNull {
        it.title.equals(application.courseTitle, ignoreCase = true)
      }
    val teacherName = matchedCourse?.teacherName ?: "Ustadha Maryam Siddiqua"
    val classSchedule = matchedCourse?.schedule ?: application.preferredBatchTiming

    viewModelScope.launch {
      _isBusy.value = true
      val result =
        admissionRepository.approveAndActivateStudent(
          reviewerUid = reviewerProfile?.uid.orEmpty(),
          reviewerRole = role,
          application = application,
          adminNote = adminNote.ifBlank { "Approved for admission." },
          assignedTeacherName = teacherName,
          assignedClassSchedule = classSchedule,
        )
      result
        .onSuccess { activation ->
          _lastActivation.value = activation
          val updated =
            application.copy(
              applicationNumber = activation.applicationNumber,
              generatedRegistrationNumber = activation.registrationNumber,
              generatedStudentId = activation.studentId,
              assignedTeacherName = activation.assignedTeacherName,
              assignedClassSchedule = activation.assignedClassSchedule,
              status = AdmissionStatus.APPROVED.firestoreKey,
              reviewRemarks = adminNote.ifBlank { "Approved for enrollment." },
              reviewedByUid = reviewerProfile?.uid.orEmpty(),
              historyEntries =
                application.historyEntries +
                  AdmissionHistoryEntry(
                    status = AdmissionStatus.APPROVED.firestoreKey,
                    note =
                      "Approved • Student ID: ${activation.studentId}, Reg: ${activation.registrationNumber}",
                    actorUid = reviewerProfile?.uid.orEmpty(),
                    actorRole = role?.firestoreKey.orEmpty(),
                    timestampLabel = currentTimeLabel(),
                  ),
            )
          _localReviewOverrides.value =
            _localReviewOverrides.value + (application.id to updated)
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = false,
              messageEn =
                "Approved! Student ID: ${activation.studentId} • Reg: ${activation.registrationNumber}",
              messageBn =
                "অনুমোদিত! শিক্ষার্থী আইডি: ${activation.studentId} • রেজি: ${activation.registrationNumber}",
            )
        }
        .onFailure { error ->
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = true,
              messageEn = error.message ?: "Approval denied.",
              messageBn = "আবেদন অনুমোদন ব্যর্থ হয়েছে।",
            )
        }
      _isBusy.value = false
    }
  }

  fun rejectApplication(
    reviewerProfile: UserProfile?,
    application: AdmissionApplication,
    adminNote: String,
  ) {
    val role = reviewerProfile?.resolvedRole()
    val transitionCheck =
      AcademyValidators.validateAdmissionStatusTransition(
        current = application.resolvedStatus(),
        next = AdmissionStatus.REJECTED,
        actorRole = role,
      )
    if (transitionCheck is ValidationResult.Invalid) {
      _feedback.value =
        AdmissionFeedbackBanner(
          isError = true,
          messageEn = transitionCheck.messageEn,
          messageBn = transitionCheck.messageBn,
        )
      return
    }
    if (adminNote.isBlank()) {
      _feedback.value =
        AdmissionFeedbackBanner(
          isError = true,
          messageEn = "Please include an administrative note explaining the rejection.",
          messageBn = "বাতিল করার কারণসহ অ্যাডমিন নোট লিখুন।",
        )
      return
    }

    viewModelScope.launch {
      _isBusy.value = true
      val result =
        admissionRepository.reviewAdmission(
          reviewerUid = reviewerProfile?.uid.orEmpty(),
          reviewerRole = role,
          admissionId = application.id,
          decision = AdmissionStatus.REJECTED,
          remarks = adminNote.trim(),
        )
      result
        .onSuccess {
          val updated =
            application.copy(
              status = AdmissionStatus.REJECTED.firestoreKey,
              reviewRemarks = adminNote.trim(),
              reviewedByUid = reviewerProfile?.uid.orEmpty(),
              historyEntries =
                application.historyEntries +
                  AdmissionHistoryEntry(
                    status = AdmissionStatus.REJECTED.firestoreKey,
                    note = adminNote.trim(),
                    actorUid = reviewerProfile?.uid.orEmpty(),
                    actorRole = role?.firestoreKey.orEmpty(),
                    timestampLabel = currentTimeLabel(),
                  ),
            )
          _localReviewOverrides.value =
            _localReviewOverrides.value + (application.id to updated)
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = false,
              messageEn = "Application rejected with administrative note.",
              messageBn = "অ্যাডমিন নোটসহ আবেদনটি বাতিল করা হয়েছে।",
            )
        }
        .onFailure { error ->
          _feedback.value =
            AdmissionFeedbackBanner(
              isError = true,
              messageEn = error.message ?: "Rejection failed.",
              messageBn = "আবেদন বাতিল করা যায়নি।",
            )
        }
      _isBusy.value = false
    }
  }

  fun updateAdminSearchQuery(query: String) {
    _adminSearchQuery.value = query
  }

  fun updateAdminStatusFilter(status: AdmissionStatus?) {
    _adminStatusFilter.value = status
  }

  fun clearFeedback() {
    _feedback.value = null
  }

  fun clearActivationDialog() {
    _lastActivation.value = null
  }

  private fun calculateAgeFromDob(dob: String): Int {
    val year = dob.trim().take(4).toIntOrNull() ?: return 8
    return (2026 - year).coerceIn(4, 85)
  }

  private fun resolveCourseId(courseTitle: String): String =
    AcademyUiCatalog.courses.firstOrNull { it.title.equals(courseTitle.trim(), ignoreCase = true) }
      ?.id ?: "noorani_qaida"

  private fun currentTimeLabel(): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date())
}
