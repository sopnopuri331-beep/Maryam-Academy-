package com.example.data.repository

import com.example.data.firebase.FirebaseClientProvider
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.model.AuthUiState
import com.example.model.UserProfile
import com.example.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

interface AuthRepository {
  fun observeAuthState(): Flow<AuthUiState>

  suspend fun signInWithEmail(
    email: String,
    password: String,
    expectedRole: UserRole? = null,
  ): Result<UserProfile>

  suspend fun registerStudentAccount(
    fullName: String,
    email: String,
    phone: String,
    password: String,
  ): Result<UserProfile>

  suspend fun sendPasswordReset(email: String): Result<Unit>

  suspend fun signOut(): Result<Unit>
}

/**
 * Email/Password Firebase Authentication + Firestore role resolution repository.
 *
 * Security invariants:
 * - Google Sign-In and anonymous authentication are completely excluded.
 * - Never fakes authentication when google-services.json is absent.
 * - Fails closed if a user profile document has no valid role or is deactivated.
 * - Self-registration is strictly restricted to the Student role.
 */
class FirebaseAuthRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : AuthRepository {

  companion object {
    const val COLLECTION_USERS = "users"
  }

  override fun observeAuthState(): Flow<AuthUiState> = callbackFlow {
    val auth = firebaseProvider.authOrNull()
    val firestore = firebaseProvider.firestoreOrNull()
    if (auth == null || firestore == null) {
      trySend(AuthUiState.NotConfigured())
      awaitClose { }
      return@callbackFlow
    }

    val listener =
      FirebaseAuth.AuthStateListener { firebaseAuth ->
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
          trySend(AuthUiState.Unauthenticated)
        } else {
          trySend(AuthUiState.Loading)
          firestore
            .collection(COLLECTION_USERS)
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { snapshot ->
              val profile =
                snapshot
                  .toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                  )
                  ?.copy(uid = currentUser.uid)
              val resolvedRole = profile?.resolvedRole()
              if (profile != null && profile.isActive && resolvedRole != null) {
                trySend(AuthUiState.Authenticated(profile))
              } else {
                trySend(
                  AuthUiState.Error(
                    "Account role could not be verified or account is inactive. Contact Academy Admin."
                  )
                )
              }
            }
            .addOnFailureListener { error ->
              handleFirestoreError(
                error,
                OperationType.GET,
                "$COLLECTION_USERS/${currentUser.uid}",
                firebaseAuth,
              )
              trySend(AuthUiState.Error(mapFirebaseException(error)))
            }
        }
      }

    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
  }

  override suspend fun signInWithEmail(
    email: String,
    password: String,
    expectedRole: UserRole?,
  ): Result<UserProfile> {
    val trimmedEmail = email.trim()
    if (trimmedEmail.isEmpty() || password.isEmpty()) {
      return Result.failure(IllegalArgumentException("Email and password are required."))
    }

    val auth = firebaseProvider.authOrNull()
    val firestore = firebaseProvider.firestoreOrNull()
    if (auth == null || firestore == null) {
      return Result.failure(
        IllegalStateException(
          "Firebase configuration file (app/google-services.json) has not been provided yet."
        )
      )
    }

    return try {
      val authResult = auth.signInWithEmailAndPassword(trimmedEmail, password).await()
      val uid =
        authResult.user?.uid
          ?: return Result.failure(IllegalStateException("Authenticated user UID is unavailable."))

      val profile = fetchAndVerifyUserProfile(firestore, uid, expectedRole)
      Result.success(profile)
    } catch (c: CancellationException) {
      throw c
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) {
        handleFirestoreError(e, OperationType.GET, "$COLLECTION_USERS/${auth.currentUser?.uid}", auth)
      }
      Result.failure(IllegalStateException(mapFirebaseException(e), e))
    }
  }

  override suspend fun registerStudentAccount(
    fullName: String,
    email: String,
    phone: String,
    password: String,
  ): Result<UserProfile> {
    val cleanName = fullName.trim()
    val cleanEmail = email.trim()
    val cleanPhone = phone.trim()

    if (cleanName.isEmpty() || cleanEmail.isEmpty() || password.length < 6) {
      return Result.failure(
        IllegalArgumentException("Enter full name, valid email, and a password of 6+ characters.")
      )
    }

    val auth = firebaseProvider.authOrNull()
    val firestore = firebaseProvider.firestoreOrNull()
    if (auth == null || firestore == null) {
      return Result.failure(
        IllegalStateException(
          "Firebase configuration file (app/google-services.json) has not been provided yet."
        )
      )
    }

    return try {
      val authResult = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
      val uid =
        authResult.user?.uid
          ?: return Result.failure(IllegalStateException("Failed to obtain user UID."))

      // Least-privilege enforcement: client registration always creates a Student record.
      // Elevated roles (Female Teacher, Admin, Super Admin) must be assigned server-side or by Super Admin.
      val payload =
        mapOf(
          "fullName" to cleanName,
          "email" to cleanEmail,
          "phone" to cleanPhone,
          "role" to UserRole.STUDENT.firestoreKey,
          "isActive" to true,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      firestore.collection(COLLECTION_USERS).document(uid).set(payload).await()

      Result.success(
        UserProfile(
          uid = uid,
          fullName = cleanName,
          email = cleanEmail,
          phone = cleanPhone,
          role = UserRole.STUDENT.firestoreKey,
          isActive = true,
        )
      )
    } catch (c: CancellationException) {
      throw c
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException) {
        handleFirestoreError(e, OperationType.CREATE, "$COLLECTION_USERS/${auth.currentUser?.uid}", auth)
      }
      Result.failure(IllegalStateException(mapFirebaseException(e), e))
    }
  }

  override suspend fun sendPasswordReset(email: String): Result<Unit> {
    val cleanEmail = email.trim()
    if (cleanEmail.isEmpty()) {
      return Result.failure(IllegalArgumentException("Please enter your email address first."))
    }
    val auth =
      firebaseProvider.authOrNull()
        ?: return Result.failure(
          IllegalStateException(
            "Firebase configuration file (app/google-services.json) has not been provided yet."
          )
        )

    return try {
      auth.sendPasswordResetEmail(cleanEmail).await()
      Result.success(Unit)
    } catch (c: CancellationException) {
      throw c
    } catch (e: Exception) {
      Result.failure(IllegalStateException(mapFirebaseException(e), e))
    }
  }

  override suspend fun signOut(): Result<Unit> =
    withContext(NonCancellable) {
      runCatching {
        firebaseProvider.authOrNull()?.signOut()
        Unit
      }
    }

  private suspend fun fetchAndVerifyUserProfile(
    firestore: FirebaseFirestore,
    uid: String,
    expectedRole: UserRole?,
  ): UserProfile {
    val snapshot = firestore.collection(COLLECTION_USERS).document(uid).get().await()
    if (!snapshot.exists()) {
      throw IllegalStateException(
        "User profile record not found in Firestore. Please contact Academy Administration."
      )
    }
    val profile =
      snapshot
        .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        ?.copy(uid = uid)
        ?: throw IllegalStateException("Unable to parse user role profile.")

    if (!profile.isActive) {
      throw IllegalStateException("This academy account is currently deactivated.")
    }

    val actualRole =
      profile.resolvedRole()
        ?: throw IllegalStateException("Unrecognized or missing role in user profile.")

    if (expectedRole != null && actualRole != expectedRole) {
      throw IllegalStateException(
        "Role mismatch: your account is registered as ${actualRole.displayName}, not ${expectedRole.displayName}."
      )
    }

    return profile
  }

  private fun mapFirebaseException(error: Throwable): String {
    return when (error) {
      is FirebaseAuthException ->
        when (error.errorCode) {
          "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
          "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" ->
            "Incorrect email or password."
          "ERROR_USER_NOT_FOUND" -> "No account found with this email."
          "ERROR_EMAIL_ALREADY_IN_USE" -> "An account already exists with this email."
          "ERROR_WEAK_PASSWORD" -> "Password must be at least 6 characters."
          "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please wait and try again."
          else -> error.localizedMessage ?: "Authentication failed."
        }
      is FirebaseFirestoreException ->
        when (error.code) {
          FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Permission denied by existing Firestore security rules."
          FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Network unavailable. Check your internet connection."
          else -> error.localizedMessage ?: "Database access error."
        }
      else -> error.localizedMessage ?: "Unable to complete request."
    }
  }
}
