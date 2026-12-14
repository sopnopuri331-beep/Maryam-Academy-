package com.example.data.repository

import androidx.annotation.Keep
import com.example.data.firebase.FirebaseClientProvider
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class FirestoreCourseRecord(
  @DocumentId val id: String = "",
  val title: String = "",
  val titleBn: String = "",
  val category: String = "",
  val teacherUid: String = "",
  val teacherName: String = "",
  val schedule: String = "",
  val monthlyFee: String = "",
  val active: Boolean = true,
)

@Keep
@IgnoreExtraProperties
data class AdmissionApplicationPayload(
  val studentName: String,
  val studentAge: Int,
  val guardianName: String,
  val phone: String,
  val courseTitle: String,
  val batchTiming: String,
  val genderCategory: String,
)

@Keep
@IgnoreExtraProperties
data class FirestoreNoticeRecord(
  @DocumentId val id: String = "",
  val title: String = "",
  val message: String = "",
  val category: String = "",
  val createdAt: Timestamp? = null,
)

interface AcademyFirestoreRepository {
  fun observeCourses(): Flow<Result<List<FirestoreCourseRecord>>>

  fun observeNotices(): Flow<Result<List<FirestoreNoticeRecord>>>

  suspend fun submitAdmissionApplication(payload: AdmissionApplicationPayload): Result<String>
}

/**
 * Cloud Firestore repository aligned 1:1 with firestore.rules and named database ID.
 */
class FirebaseAcademyFirestoreRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : AcademyFirestoreRepository {

  companion object {
    const val COLLECTION_COURSES = "courses"
    const val COLLECTION_NOTICES = "notices"
    const val COLLECTION_ADMISSIONS = "admissions"
  }

  override fun observeCourses(): Flow<Result<List<FirestoreCourseRecord>>> = callbackFlow {
    val firestore = firebaseProvider.firestoreOrNull()
    if (firestore == null) {
      trySend(
        Result.failure(
          IllegalStateException("Firebase is not configured yet (missing google-services.json).")
        )
      )
      awaitClose { }
      return@callbackFlow
    }

    val registration =
      firestore
        .collection(COLLECTION_COURSES)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            handleFirestoreError(
              error,
              OperationType.LIST,
              COLLECTION_COURSES,
              firebaseProvider.authOrNull(),
            )
            trySend(Result.failure(IllegalStateException(formatFirestoreError(error), error)))
            return@addSnapshotListener
          }
          val list =
            snapshot?.documents?.mapNotNull { doc ->
              doc.toObject(
                  FirestoreCourseRecord::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                ?.copy(id = doc.id)
            } ?: emptyList()
          trySend(Result.success(list))
        }

    awaitClose { registration.remove() }
  }

  override fun observeNotices(): Flow<Result<List<FirestoreNoticeRecord>>> = callbackFlow {
    val firestore = firebaseProvider.firestoreOrNull()
    if (firestore == null) {
      trySend(
        Result.failure(
          IllegalStateException("Firebase is not configured yet (missing google-services.json).")
        )
      )
      awaitClose { }
      return@callbackFlow
    }

    val registration =
      firestore
        .collection(COLLECTION_NOTICES)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            handleFirestoreError(
              error,
              OperationType.LIST,
              COLLECTION_NOTICES,
              firebaseProvider.authOrNull(),
            )
            trySend(Result.failure(IllegalStateException(formatFirestoreError(error), error)))
            return@addSnapshotListener
          }
          val list =
            snapshot?.documents?.mapNotNull { doc ->
              doc.toObject(
                  FirestoreNoticeRecord::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                ?.copy(id = doc.id)
            } ?: emptyList()
          trySend(Result.success(list))
        }

    awaitClose { registration.remove() }
  }

  override suspend fun submitAdmissionApplication(
    payload: AdmissionApplicationPayload,
  ): Result<String> {
    val cleanName = payload.studentName.trim()
    val cleanPhone = payload.phone.trim()
    if (cleanName.isEmpty() || cleanName.length > 120) {
      return Result.failure(
        IllegalArgumentException("Please enter a valid student full name.")
      )
    }
    if (cleanPhone.length !in 5..30) {
      return Result.failure(
        IllegalArgumentException("Please enter a valid phone number (5–30 characters).")
      )
    }

    val firestore =
      firebaseProvider.firestoreOrNull()
        ?: return Result.failure(
          IllegalStateException("Firebase configuration is unavailable.")
        )

    val auth = firebaseProvider.authOrNull()
    val uid =
      auth?.currentUser?.uid
        ?: return Result.failure(
          IllegalStateException("Please sign in first to submit your admission application.")
        )

    val data =
      mapOf(
        "studentName" to payload.studentName.trim(),
        "studentAge" to payload.studentAge.coerceIn(3, 99),
        "guardianName" to payload.guardianName.trim(),
        "phone" to payload.phone.trim(),
        "courseTitle" to payload.courseTitle,
        "batchTiming" to payload.batchTiming,
        "genderCategory" to payload.genderCategory,
        "status" to "pending",
        "submittedByUid" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
      )

    return try {
      val docRef = firestore.collection(COLLECTION_ADMISSIONS).add(data).await()
      Result.success(docRef.id)
    } catch (c: CancellationException) {
      throw c
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, COLLECTION_ADMISSIONS, auth)
      Result.failure(IllegalStateException(formatFirestoreError(e), e))
    }
  }

  private fun formatFirestoreError(error: Throwable): String {
    return if (error is FirebaseFirestoreException) {
      when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
          "Access denied by Firestore security rules."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
          "Firestore temporarily unavailable. Check connectivity."
        else -> error.localizedMessage ?: "Firestore operation failed."
      }
    } else {
      error.localizedMessage ?: "Unexpected Firestore error."
    }
  }
}
