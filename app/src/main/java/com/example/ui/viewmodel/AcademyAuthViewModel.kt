package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirebaseClientProvider
import com.example.data.repository.AcademyFirestoreRepository
import com.example.data.repository.AdmissionApplicationPayload
import com.example.data.repository.AuthRepository
import com.example.data.repository.FirebaseAcademyFirestoreRepository
import com.example.data.repository.FirebaseAuthRepository
import com.example.data.repository.FirestoreCourseRecord
import com.example.data.repository.FirestoreNoticeRecord
import com.example.model.AuthUiState
import com.example.model.FirebaseConnectionState
import com.example.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AcademyAuthViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {

  private val firebaseProvider = FirebaseClientProvider(application.applicationContext)
  private val authRepository: AuthRepository = FirebaseAuthRepository(firebaseProvider)
  private val firestoreRepository: AcademyFirestoreRepository =
    FirebaseAcademyFirestoreRepository(firebaseProvider)

  private val _connectionState = MutableStateFlow(firebaseProvider.connectionState())
  val connectionState: StateFlow<FirebaseConnectionState> = _connectionState.asStateFlow()

  private val _authState =
    MutableStateFlow<AuthUiState>(
      if (firebaseProvider.isConfigured()) AuthUiState.Loading else AuthUiState.NotConfigured()
    )
  val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

  private val _actionMessage = MutableStateFlow<String?>(null)
  val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _admissionSubmitting = MutableStateFlow(false)
  val admissionSubmitting: StateFlow<Boolean> = _admissionSubmitting.asStateFlow()

  private val _admissionResultMessage = MutableStateFlow<String?>(null)
  val admissionResultMessage: StateFlow<String?> = _admissionResultMessage.asStateFlow()

  private val _liveCourses = MutableStateFlow<List<FirestoreCourseRecord>>(emptyList())
  val liveCourses: StateFlow<List<FirestoreCourseRecord>> = _liveCourses.asStateFlow()

  private val _liveNotices = MutableStateFlow<List<FirestoreNoticeRecord>>(emptyList())
  val liveNotices: StateFlow<List<FirestoreNoticeRecord>> = _liveNotices.asStateFlow()

  init {
    refreshConnectionStatus()
    viewModelScope.launch {
      authRepository.observeAuthState().collect { state ->
        _authState.value = state
      }
    }
    if (firebaseProvider.isConfigured()) {
      viewModelScope.launch {
        firestoreRepository.observeCourses().collect { result ->
          result.onSuccess { list -> _liveCourses.value = list }
        }
      }
      viewModelScope.launch {
        firestoreRepository.observeNotices().collect { result ->
          result.onSuccess { list -> _liveNotices.value = list }
        }
      }
    }
  }

  fun refreshConnectionStatus() {
    _connectionState.value = firebaseProvider.connectionState()
  }

  fun signInWithEmail(
    email: String,
    password: String,
    selectedRole: UserRole,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      _actionMessage.value = null
      val result = authRepository.signInWithEmail(email, password, selectedRole)
      result
        .onSuccess { profile ->
          _authState.value = AuthUiState.Authenticated(profile)
          _actionMessage.value =
            "Signed in as ${profile.fullName} (${profile.resolvedRole()?.displayName ?: profile.role})."
        }
        .onFailure { error ->
          _actionMessage.value = error.message ?: "Unable to sign in."
        }
      _isBusy.value = false
    }
  }

  fun registerStudent(
    fullName: String,
    email: String,
    phone: String,
    password: String,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      _actionMessage.value = null
      val result = authRepository.registerStudentAccount(fullName, email, phone, password)
      result
        .onSuccess { profile ->
          _authState.value = AuthUiState.Authenticated(profile)
          _actionMessage.value = "Account created for ${profile.fullName}."
        }
        .onFailure { error ->
          _actionMessage.value = error.message ?: "Registration failed."
        }
      _isBusy.value = false
    }
  }

  fun sendPasswordReset(email: String) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = authRepository.sendPasswordReset(email)
      _actionMessage.value =
        result.fold(
          onSuccess = { "Password reset email sent to ${email.trim()}." },
          onFailure = { it.message ?: "Unable to send password reset email." },
        )
      _isBusy.value = false
    }
  }

  fun submitAdmission(payload: AdmissionApplicationPayload) {
    viewModelScope.launch {
      _admissionSubmitting.value = true
      _admissionResultMessage.value = null
      val result = firestoreRepository.submitAdmissionApplication(payload)
      _admissionResultMessage.value =
        result.fold(
          onSuccess = { docId ->
            "Admission application submitted successfully! Reference ID: $docId"
          },
          onFailure = { err -> err.message ?: "Failed to submit admission application." },
        )
      _admissionSubmitting.value = false
    }
  }

  fun clearAdmissionResultMessage() {
    _admissionResultMessage.value = null
  }

  fun signOut() {
    viewModelScope.launch {
      authRepository.signOut()
      _actionMessage.value = null
    }
  }

  fun clearMessage() {
    _actionMessage.value = null
  }
}
