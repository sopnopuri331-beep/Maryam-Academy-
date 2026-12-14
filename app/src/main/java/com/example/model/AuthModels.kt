package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

enum class UserRole(
  val firestoreKey: String,
  val displayName: String,
  val displayNameBn: String,
) {
  SUPER_ADMIN(
    firestoreKey = "super_admin",
    displayName = "Super Admin",
    displayNameBn = "সুপার অ্যাডমিন",
  ),
  ADMIN(
    firestoreKey = "admin",
    displayName = "Admin",
    displayNameBn = "অ্যাডমিন",
  ),
  FEMALE_TEACHER(
    firestoreKey = "female_teacher",
    displayName = "Female Teacher",
    displayNameBn = "মহিলা শিক্ষিকা",
  ),
  STUDENT(
    firestoreKey = "student",
    displayName = "Student",
    displayNameBn = "শিক্ষার্থী",
  );

  companion object {
    fun fromFirestoreValue(raw: String?): UserRole? {
      val normalized =
        raw?.trim()?.lowercase()?.replace("-", "_")?.replace(" ", "_") ?: return null
      return when (normalized) {
        "super_admin", "superadmin" -> SUPER_ADMIN
        "admin" -> ADMIN
        "female_teacher", "femaleteacher", "teacher", "ustadha" -> FEMALE_TEACHER
        "student" -> STUDENT
        else -> null
      }
    }
  }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val uid: String = "",
  val fullName: String = "",
  val email: String = "",
  val phone: String = "",
  val role: String = UserRole.STUDENT.firestoreKey,
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = true,
  val assignedBatch: String = "",
  val createdAt: Timestamp? = null,
) {
  fun resolvedRole(): UserRole? = UserRole.fromFirestoreValue(role)
}

sealed interface FirebaseConnectionState {
  data object MissingConfigFile : FirebaseConnectionState

  data class Configured(
    val projectId: String,
    val databaseId: String,
  ) : FirebaseConnectionState
}

sealed interface AuthUiState {
  data class NotConfigured(
    val message: String = "Add your existing app/google-services.json file to connect Firebase.",
  ) : AuthUiState

  data object Unauthenticated : AuthUiState

  data object Loading : AuthUiState

  data class Authenticated(val profile: UserProfile) : AuthUiState

  data class Error(val message: String) : AuthUiState
}
