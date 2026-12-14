package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirebaseClientProvider
import com.example.data.repository.FirestoreAcademicYearAndCatalogRepository
import com.example.data.repository.FirestoreAcademyAdminRepository
import com.example.data.repository.FirestoreCollectionPaths
import com.example.data.repository.FirestoreStudentAndTeacherDirectoryRepository
import com.example.model.AcademicYearCatalog
import com.example.model.AcademyCertificate
import com.example.model.AcademySettingsRecord
import com.example.model.AdminAccountStatus
import com.example.model.AdminRoleProfile
import com.example.model.AuditLogRecord
import com.example.model.AuditSeverity
import com.example.model.AuthUiState
import com.example.model.CourseBatchRecord
import com.example.model.FemaleTeacherProfile
import com.example.model.MobileBankingSubmission
import com.example.model.MonthlyFeeInvoice
import com.example.model.QuranCourseProgram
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
import org.json.JSONArray
import org.json.JSONObject

data class SuperAdminUiState(
  val isFirebaseConfigured: Boolean = false,
  val isAuthorizedSuperAdmin: Boolean = false,
  val authDeniedReason: String? = null,
  val authProfile: UserProfile? = null,
  val selectedAcademicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val isLoading: Boolean = false,
  val isSubmitting: Boolean = false,
  val adminAccounts: List<AdminRoleProfile> = emptyList(),
  val academySettings: AcademySettingsRecord = AcademySettingsRecord(),
  val auditLogs: List<AuditLogRecord> = emptyList(),
  val showSecurityEventsOnly: Boolean = false,
  val students: List<StudentProfile> = emptyList(),
  val teachers: List<FemaleTeacherProfile> = emptyList(),
  val courses: List<QuranCourseProgram> = emptyList(),
  val batches: List<CourseBatchRecord> = emptyList(),
  val invoices: List<MonthlyFeeInvoice> = emptyList(),
  val payments: List<MobileBankingSubmission> = emptyList(),
  val certificates: List<AcademyCertificate> = emptyList(),
  val lastBackupSummary: String? = null,
  val sectionErrors: Map<String, String> = emptyMap(),
  val actionBanner: PortalFeedbackBanner? = null,
) {
  val visibleAuditLogs: List<AuditLogRecord>
    get() =
      if (showSecurityEventsOnly) auditLogs.filter { it.isSecurityEvent }
      else auditLogs

  val activeAdminCount: Int
    get() = adminAccounts.count { it.resolvedAccountStatus() == AdminAccountStatus.ACTIVE }

  val suspendedAdminCount: Int
    get() = adminAccounts.count { it.resolvedAccountStatus() == AdminAccountStatus.SUSPENDED }
}

class SuperAdminPortalViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val firebaseProvider = FirebaseClientProvider(application.applicationContext)
  private val adminRepo = FirestoreAcademyAdminRepository(firebaseProvider)
  private val directoryRepo = FirestoreStudentAndTeacherDirectoryRepository(firebaseProvider)
  private val catalogRepo = FirestoreAcademicYearAndCatalogRepository(firebaseProvider)

  private val _uiState =
    MutableStateFlow(SuperAdminUiState(isFirebaseConfigured = firebaseProvider.isConfigured()))
  val uiState: StateFlow<SuperAdminUiState> = _uiState.asStateFlow()

  private var syncJob: Job? = null
  private var lastSyncKey: String? = null

  fun syncWithAuthState(authState: AuthUiState) {
    val profile = (authState as? AuthUiState.Authenticated)?.profile
    val role = profile?.resolvedRole()
    val year = _uiState.value.selectedAcademicYear

    if (profile == null) {
      lastSyncKey = null
      syncJob?.cancel()
      _uiState.value =
        SuperAdminUiState(
          isFirebaseConfigured = firebaseProvider.isConfigured(),
          isAuthorizedSuperAdmin = false,
          authDeniedReason = "Sign in with the verified Super Admin account.",
          selectedAcademicYear = year,
        )
      return
    }

    val accessCheck =
      AcademyValidators.validateSuperAdminAccess(
        actorUid = profile.uid,
        actorRole = role,
        isActive = profile.isActive,
      )
    if (accessCheck is ValidationResult.Invalid) {
      lastSyncKey = null
      syncJob?.cancel()
      _uiState.value =
        SuperAdminUiState(
          isFirebaseConfigured = firebaseProvider.isConfigured(),
          isAuthorizedSuperAdmin = false,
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
        isAuthorizedSuperAdmin = true,
        authDeniedReason = null,
        authProfile = profile,
        isLoading = true,
        sectionErrors = emptyMap(),
      )
    }
    startSuperAdminStreams(profile, year)
  }

  fun selectAcademicYear(year: Int) {
    if (!AcademicYearCatalog.isSupportedYear(year)) {
      postBanner(true, "Academic year must be between 2026 and 2050.", "শিক্ষাবর্ষ ২০২৬ থেকে ২০৫০-এর মধ্যে হতে হবে।")
      return
    }
    _uiState.update { it.copy(selectedAcademicYear = year) }
    val profile = _uiState.value.authProfile ?: return
    lastSyncKey = null
    startSuperAdminStreams(profile, year)
  }

  private fun startSuperAdminStreams(profile: UserProfile, year: Int) {
    syncJob?.cancel()
    syncJob =
      viewModelScope.launch {
        launch {
          adminRepo.observeAdminAccounts(profile).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(adminAccounts = list, isLoading = false, sectionErrors = it.sectionErrors - "admins")
                }
              }
              .onFailure { recordSectionError("admins", it) }
          }
        }
        launch {
          adminRepo.observeAcademySettings(profile).collect { res ->
            res
              .onSuccess { settings ->
                _uiState.update {
                  it.copy(
                    academySettings = settings ?: AcademySettingsRecord(),
                    isLoading = false,
                    sectionErrors = it.sectionErrors - "settings",
                  )
                }
              }
              .onFailure { recordSectionError("settings", it) }
          }
        }
        launch {
          adminRepo.observeAuditLogs(profile, securityOnly = false).collect { res ->
            res
              .onSuccess { list ->
                _uiState.update {
                  it.copy(auditLogs = list, sectionErrors = it.sectionErrors - "audit")
                }
              }
              .onFailure { recordSectionError("audit", it) }
          }
        }
        launch {
          adminRepo.observeAllStudents(profile, year).collect { res ->
            res.onSuccess { list -> _uiState.update { it.copy(students = list) } }
          }
        }
        launch {
          directoryRepo.observeFemaleTeachers().collect { res ->
            res.onSuccess { list -> _uiState.update { it.copy(teachers = list) } }
          }
        }
        launch {
          catalogRepo.observeCoursePrograms(year).collect { res ->
            res.onSuccess { list -> _uiState.update { it.copy(courses = list) } }
          }
        }
        launch {
          adminRepo.observeAllBatches(profile, year).collect { res ->
            res.onSuccess { list -> _uiState.update { it.copy(batches = list) } }
          }
        }
        launch {
          adminRepo.observeAllInvoices(profile, year).collect { res ->
            res.onSuccess { list -> _uiState.update { it.copy(invoices = list) } }
          }
        }
        launch {
          adminRepo.observeAllPaymentSubmissions(profile, year).collect { res ->
            res.onSuccess { list -> _uiState.update { it.copy(payments = list) } }
          }
        }
        launch {
          adminRepo.observeAllCertificates(profile).collect { res ->
            res.onSuccess { list -> _uiState.update { it.copy(certificates = list) } }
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

  fun setAuditSecurityFilter(securityOnly: Boolean) {
    _uiState.update { it.copy(showSecurityEventsOnly = securityOnly) }
  }

  fun saveAdminAccount(
    targetUid: String,
    fullName: String,
    fullNameBn: String,
    email: String,
    targetRole: UserRole,
    permissions: List<String>,
    status: AdminAccountStatus,
  ) {
    val actor = requireSuperAdminOrBanner() ?: return
    val targetProfile =
      AdminRoleProfile(
        uid = targetUid.trim(),
        fullName = fullName.trim(),
        fullNameBn = fullNameBn.trim(),
        email = email.trim(),
        role = targetRole.firestoreKey,
        permissionsScope = permissions.distinct(),
        accountStatus = status.firestoreKey,
        isActive = status == AdminAccountStatus.ACTIVE,
        assignedByUid = actor.uid,
      )
    val check =
      AcademyValidators.validateAdminAccountMutation(
        actorUid = actor.uid,
        actorRole = actor.resolvedRole(),
        actorIsActive = actor.isActive,
        targetAdmin = targetProfile,
        newStatus = status,
      )
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .manageAdminAccount(actor, targetProfile, status)
        .onSuccess {
          postBanner(
            false,
            "Admin account ${targetProfile.email} saved (${targetRole.displayName}, ${status.labelEn}).",
            "অ্যাডমিন অ্যাকাউন্ট ${targetProfile.fullName} সংরক্ষিত হয়েছে (${status.labelBn})।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to update admin account.", "অ্যাডমিন অ্যাকাউন্ট সংরক্ষণ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun updateAdminAccountStatus(targetAdmin: AdminRoleProfile, newStatus: AdminAccountStatus) {
    val actor = requireSuperAdminOrBanner() ?: return
    val check =
      AcademyValidators.validateAdminAccountMutation(
        actorUid = actor.uid,
        actorRole = actor.resolvedRole(),
        actorIsActive = actor.isActive,
        targetAdmin = targetAdmin,
        newStatus = newStatus,
      )
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .manageAdminAccount(actor, targetAdmin, newStatus)
        .onSuccess {
          postBanner(
            false,
            "${targetAdmin.fullName} status updated to ${newStatus.labelEn}.",
            "${targetAdmin.fullName}-এর অবস্থা ${newStatus.labelBn} করা হয়েছে।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Status update failed.", "অবস্থা পরিবর্তন করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun saveAcademySettings(
    academyNameEn: String,
    academyNameBn: String,
    activeYear: Int,
    startYear: Int,
    endYear: Int,
    bkashNumber: String,
    nagadNumber: String,
    paymentInstructionsEn: String,
    paymentInstructionsBn: String,
    femaleOnlyEnforced: Boolean,
    admissionsOpen: Boolean,
    superAdminLockEnabled: Boolean,
  ) {
    val actor = requireSuperAdminOrBanner() ?: return
    val yearSpan =
      if (startYear <= endYear &&
        AcademicYearCatalog.isSupportedYear(startYear) &&
        AcademicYearCatalog.isSupportedYear(endYear)
      ) {
        (startYear..endYear).toList()
      } else {
        emptyList()
      }
    val settings =
      AcademySettingsRecord(
        academyNameEn = academyNameEn.trim(),
        academyNameBn = academyNameBn.trim(),
        activeAcademicYear = activeYear,
        enabledAcademicYears = yearSpan,
        bkashMerchantNumber = bkashNumber.trim(),
        nagadMerchantNumber = nagadNumber.trim(),
        paymentInstructionsEn = paymentInstructionsEn.trim(),
        paymentInstructionsBn = paymentInstructionsBn.trim(),
        femaleOnlyPolicyEnforced = femaleOnlyEnforced,
        admissionsOpen = admissionsOpen,
        superAdminLockEnabled = superAdminLockEnabled,
        updatedByUid = actor.uid,
      )
    val check =
      AcademyValidators.validateAcademySettings(actor.uid, actor.resolvedRole(), settings)
    if (check is ValidationResult.Invalid) {
      postBanner(true, check.messageEn, check.messageBn)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true) }
      adminRepo
        .saveAcademySettings(actor, settings)
        .onSuccess {
          postBanner(
            false,
            "Academy settings, bKash/Nagad payment numbers, and 2026–2050 academic years saved.",
            "একাডেমি সেটিংস, বিকাশ/নগদ নম্বর এবং ২০২৬–২০৫০ শিক্ষাবর্ষ সংরক্ষিত হয়েছে।",
          )
        }
        .onFailure { err ->
          postBanner(true, err.message ?: "Failed to save settings.", "সেটিংস সংরক্ষণ করা যায়নি।")
        }
      _uiState.update { it.copy(isSubmitting = false) }
    }
  }

  fun buildSanitizedBackupExportJson(): String? {
    val actor = requireSuperAdminOrBanner() ?: return null
    val state = _uiState.value
    val root = JSONObject()
    root.put("academy", state.academySettings.academyNameEn)
    root.put("exportedAcademicYear", state.selectedAcademicYear)
    root.put("exportedByUid", actor.uid)
    root.put("note", "Sanitized client-side backup snapshot (no passwords, PINs, or private keys).")

    root.put(
      "students",
      JSONArray().apply {
        state.students.forEach { s ->
          put(
            JSONObject().apply {
              put("uid", s.uid)
              put("studentCode", s.studentCode)
              put("fullName", s.fullName)
              put("course", s.enrolledCourseTitle)
              put("batchId", s.batchId)
              put("year", s.enrollmentAcademicYear)
              put("isActive", s.isActive)
            }
          )
        }
      },
    )
    root.put(
      "femaleTeachers",
      JSONArray().apply {
        state.teachers.forEach { t ->
          put(
            JSONObject().apply {
              put("uid", t.uid)
              put("teacherCode", t.teacherCode)
              put("fullName", t.fullName)
              put("batches", JSONArray(t.assignedBatchIds))
              put("isActive", t.isActive)
            }
          )
        }
      },
    )
    root.put(
      "adminAccounts",
      JSONArray().apply {
        state.adminAccounts.forEach { a ->
          put(
            JSONObject().apply {
              put("uid", a.uid)
              put("fullName", a.fullName)
              put("role", a.role)
              put("status", a.resolvedAccountStatus().firestoreKey)
              put("permissions", JSONArray(a.permissionsScope))
            }
          )
        }
      },
    )
    root.put(
      "certificatesCount",
      state.certificates.size,
    )
    root.put(
      "invoicesCount",
      state.invoices.size,
    )

    val json = root.toString(2)
    _uiState.update {
      it.copy(
        lastBackupSummary =
          "Exported ${state.students.size} students, ${state.teachers.size} teachers, ${state.adminAccounts.size} admins (no secrets included)."
      )
    }
    viewModelScope.launch {
      adminRepo.recordAuditEvent(
        actorProfile = actor,
        actionType = "BACKUP_EXPORTED",
        targetCollection = FirestoreCollectionPaths.ACADEMY_SETTINGS,
        targetDocumentId = "backup_${state.selectedAcademicYear}",
        summaryEn = "Super Admin exported sanitized JSON backup for ${state.selectedAcademicYear}.",
        summaryBn = "সুপার অ্যাডমিন ${state.selectedAcademicYear} শিক্ষাবর্ষের ব্যাকআপ JSON এক্সপোর্ট করেছেন।",
        severity = AuditSeverity.SECURITY,
        academicYear = state.selectedAcademicYear,
      )
    }
    return json
  }

  fun notifyBackupExportSaved(success: Boolean) {
    if (success) {
      postBanner(
        false,
        "Sanitized academy backup JSON saved to selected device location.",
        "নিরাপদ একাডেমি ব্যাকআপ ফাইল সংরক্ষিত হয়েছে।",
      )
    } else {
      postBanner(
        true,
        "Backup export was cancelled or could not be written.",
        "ব্যাকআপ ফাইল সংরক্ষণ বাতিল বা ব্যর্থ হয়েছে।",
      )
    }
  }

  private fun requireSuperAdminOrBanner(): UserProfile? {
    val profile = _uiState.value.authProfile
    val check =
      AcademyValidators.validateSuperAdminAccess(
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
