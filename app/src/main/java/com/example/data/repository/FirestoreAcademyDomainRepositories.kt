package com.example.data.repository

import com.example.data.firebase.FirebaseClientProvider
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.model.AcademicYearCatalog
import com.example.model.AcademicYearRecord
import com.example.model.AcademyCertificate
import com.example.model.AdminRoleProfile
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.AppNotification
import com.example.model.AttendanceRecord
import com.example.model.ClassScheduleRecord
import com.example.model.ConversationThread
import com.example.model.DirectMessage
import com.example.model.ExaminationRecord
import com.example.model.FeeVerificationStatus
import com.example.model.FeedComment
import com.example.model.FemaleTeacherProfile
import com.example.model.HomeworkAssignment
import com.example.model.HomeworkSubmission
import com.example.model.MobileBankingSubmission
import com.example.model.MonthlyFeeInvoice
import com.example.model.NewsFeedPost
import com.example.model.NoticeAnnouncement
import com.example.model.QuranCourseProgram
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.StudentProfile
import com.example.model.StudentRegistrationInput
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

internal fun <T> FirebaseClientProvider.observeQuery(
  collectionPath: String,
  queryBuilder: (FirebaseFirestore) -> Query,
  mapper: (DocumentSnapshot) -> T?,
): Flow<Result<List<T>>> = callbackFlow {
  val firestore = firestoreOrNull()
  if (firestore == null) {
    trySend(Result.failure(IllegalStateException("Firebase is not configured.")))
    awaitClose { }
    return@callbackFlow
  }

  val listener =
    queryBuilder(firestore).addSnapshotListener { snapshot, error ->
      if (error != null) {
        handleFirestoreError(error, OperationType.LIST, collectionPath, authOrNull())
        trySend(Result.failure(error))
        return@addSnapshotListener
      }
      val items = snapshot?.documents?.mapNotNull(mapper) ?: emptyList()
      trySend(Result.success(items))
    }

  awaitClose { listener.remove() }
}

internal suspend fun <T> FirebaseClientProvider.runValidatedWrite(
  operationType: OperationType,
  path: String,
  block: suspend (FirebaseFirestore) -> T,
): Result<T> {
  val firestore =
    firestoreOrNull()
      ?: return Result.failure(IllegalStateException("Firebase is not configured."))
  return try {
    Result.success(block(firestore))
  } catch (c: CancellationException) {
    throw c
  } catch (e: Exception) {
    handleFirestoreError(e, operationType, path, authOrNull())
    Result.failure(e)
  }
}

class FirestoreAcademicYearAndCatalogRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : AcademicYearAndCatalogRepository {

  override fun observeAcademicYears(): Flow<Result<List<AcademicYearRecord>>> =
    flowOf(Result.success(AcademicYearCatalog.buildDefaultYearRecords()))

  override fun observeCoursePrograms(academicYear: Int?): Flow<Result<List<QuranCourseProgram>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.COURSES,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.COURSES)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(
            QuranCourseProgram::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )

  override suspend fun saveCourseProgram(
    actorRole: UserRole?,
    program: QuranCourseProgram,
  ): Result<String> {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return Result.failure(SecurityException("Only authorized administrators can manage courses."))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = FirestoreCollectionPaths.COURSES,
    ) { db ->
      val payload = FirestorePayloadMapper.courseProgramPayload(program)
      if (program.id.isNotBlank()) {
        db.collection(FirestoreCollectionPaths.COURSES).document(program.id).set(payload).await()
        program.id
      } else {
        db.collection(FirestoreCollectionPaths.COURSES).add(payload).await().id
      }
    }
  }
}

class FirestoreStudentAndTeacherDirectoryRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : StudentAndTeacherDirectoryRepository {

  override fun observeStudentProfile(
    studentUid: String,
    requesterUid: String,
    requesterRole: UserRole?,
    assignedStudentUids: Set<String>,
  ): Flow<Result<StudentProfile?>> {
    val access =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = requesterUid,
        actorRole = requesterRole,
        targetStudentUid = studentUid,
        teacherAssignedStudentUids = assignedStudentUids,
      )
    if (access is ValidationResult.Invalid) {
      return flowOf(Result.failure(SecurityException(access.messageEn)))
    }
    return callbackFlow {
      val firestore = firebaseProvider.firestoreOrNull()
      if (firestore == null) {
        trySend(Result.failure(IllegalStateException("Firebase is not configured.")))
        awaitClose { }
        return@callbackFlow
      }
      val reg =
        firestore
          .collection(FirestoreCollectionPaths.STUDENTS)
          .document(studentUid)
          .addSnapshotListener { snap, error ->
            if (error != null) {
              handleFirestoreError(
                error,
                OperationType.GET,
                "${FirestoreCollectionPaths.STUDENTS}/$studentUid",
                firebaseProvider.authOrNull(),
              )
              trySend(Result.failure(error))
              return@addSnapshotListener
            }
            val item =
              snap?.toObject(
                  StudentProfile::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                ?.copy(uid = snap.id)
            trySend(Result.success(item))
          }
      awaitClose { reg.remove() }
    }
  }

  override fun observeStudentsByBatch(
    batchId: String,
    academicYear: Int,
  ): Flow<Result<List<StudentProfile>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.STUDENTS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.STUDENTS)
          .whereEqualTo("batchId", batchId)
          .whereEqualTo("enrollmentAcademicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(uid = doc.id)
      },
    )

  override fun observeTeacherAssignedStudents(
    teacherUid: String,
    assignedBatchIds: List<String>,
    academicYear: Int,
  ): Flow<Result<List<StudentProfile>>> {
    if (teacherUid.isBlank()) {
      return flowOf(Result.failure(SecurityException("Teacher UID is required.")))
    }
    if (assignedBatchIds.isEmpty()) {
      return flowOf(Result.success(emptyList()))
    }
    val safeBatches = assignedBatchIds.distinct().take(10)
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.STUDENTS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.STUDENTS)
          .whereIn("batchId", safeBatches)
          .whereEqualTo("enrollmentAcademicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(uid = doc.id)
      },
    )
  }

  override suspend fun createStudentProfile(
    input: StudentRegistrationInput,
    uid: String,
  ): Result<Unit> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = "${FirestoreCollectionPaths.STUDENTS}/$uid",
    ) { db ->
      val payload = FirestorePayloadMapper.studentProfilePayload(input, uid)
      db.collection(FirestoreCollectionPaths.STUDENTS).document(uid).set(payload).await()
      Unit
    }

  override fun observeFemaleTeachers(): Flow<Result<List<FemaleTeacherProfile>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.FEMALE_TEACHERS,
      queryBuilder = { db -> db.collection(FirestoreCollectionPaths.FEMALE_TEACHERS) },
      mapper = { doc ->
        doc.toObject(
            FemaleTeacherProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(uid = doc.id)
      },
    )

  override fun observeFemaleTeacherProfile(teacherUid: String): Flow<Result<FemaleTeacherProfile?>> =
    callbackFlow {
      if (teacherUid.isBlank()) {
        trySend(Result.failure(SecurityException("Teacher UID is required.")))
        awaitClose { }
        return@callbackFlow
      }
      val firestore = firebaseProvider.firestoreOrNull()
      if (firestore == null) {
        trySend(Result.failure(IllegalStateException("Firebase is not configured.")))
        awaitClose { }
        return@callbackFlow
      }
      val reg =
        firestore
          .collection(FirestoreCollectionPaths.FEMALE_TEACHERS)
          .document(teacherUid)
          .addSnapshotListener { snap, error ->
            if (error != null) {
              handleFirestoreError(
                error,
                OperationType.GET,
                "${FirestoreCollectionPaths.FEMALE_TEACHERS}/$teacherUid",
                firebaseProvider.authOrNull(),
              )
              trySend(Result.failure(error))
              return@addSnapshotListener
            }
            val item =
              snap?.toObject(
                  FemaleTeacherProfile::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                ?.copy(uid = snap.id)
            trySend(Result.success(item))
          }
      awaitClose { reg.remove() }
    }

  override suspend fun upsertFemaleTeacher(
    actorRole: UserRole?,
    teacherProfile: FemaleTeacherProfile,
  ): Result<Unit> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = "${FirestoreCollectionPaths.FEMALE_TEACHERS}/${teacherProfile.uid}",
    ) { db ->
      val payload = FirestorePayloadMapper.femaleTeacherPayload(actorRole, teacherProfile)
      db.collection(FirestoreCollectionPaths.FEMALE_TEACHERS)
        .document(teacherProfile.uid)
        .set(payload)
        .await()
      Unit
    }

  override suspend fun updateSelfUserProfile(
    actorProfile: UserProfile,
    requestedRole: UserRole,
    requestedIsActive: Boolean,
    newFullName: String,
    newPhone: String,
  ): Result<Unit> {
    val existingRole =
      actorProfile.resolvedRole()
        ?: return Result.failure(SecurityException("Unrecognized existing user role."))
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.UPDATE,
      path = "${FirestoreCollectionPaths.USERS}/${actorProfile.uid}",
    ) { db ->
      val payload =
        FirestorePayloadMapper.selfProfileUpdatePayload(
          actorUid = actorProfile.uid,
          targetUid = actorProfile.uid,
          existingRole = existingRole,
          requestedRole = requestedRole,
          existingIsActive = actorProfile.isActive,
          requestedIsActive = requestedIsActive,
          fullName = newFullName,
          phone = newPhone,
        )
      db.collection(FirestoreCollectionPaths.USERS)
        .document(actorProfile.uid)
        .update(payload)
        .await()
      Unit
    }
  }

  override fun observeAdminRoles(): Flow<Result<List<AdminRoleProfile>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.ADMIN_ROLES,
      queryBuilder = { db -> db.collection(FirestoreCollectionPaths.ADMIN_ROLES) },
      mapper = { doc ->
        doc.toObject(AdminRoleProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(uid = doc.id)
      },
    )

  override suspend fun assignAdminRole(
    actorRole: UserRole?,
    adminProfile: AdminRoleProfile,
  ): Result<Unit> {
    val targetRole =
      adminProfile.resolvedAdminRole()
        ?: return Result.failure(IllegalArgumentException("Target role must be Admin or Super Admin."))
    val check =
      AcademyValidators.validateRoleAssignment(
        requesterRole = actorRole,
        targetRole = targetRole,
        isSelfAssignment = false,
      )
    if (check is ValidationResult.Invalid) {
      return Result.failure(SecurityException(check.messageEn))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = "${FirestoreCollectionPaths.ADMIN_ROLES}/${adminProfile.uid}",
    ) { db ->
      val payload =
        mapOf(
          "uid" to adminProfile.uid,
          "fullName" to adminProfile.fullName.trim(),
          "fullNameBn" to adminProfile.fullNameBn.trim(),
          "email" to adminProfile.email.trim(),
          "role" to targetRole.firestoreKey,
          "permissionsScope" to adminProfile.permissionsScope,
          "isActive" to adminProfile.isActive,
          "assignedByUid" to adminProfile.assignedByUid,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      db.collection(FirestoreCollectionPaths.ADMIN_ROLES)
        .document(adminProfile.uid)
        .set(payload)
        .await()
      Unit
    }
  }
}

class FirestoreAdmissionWorkflowRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : AdmissionManagementRepository {

  private fun mapAdmissionSnapshot(doc: DocumentSnapshot): AdmissionApplication? {
    val parsed =
      doc.toObject(
          AdmissionApplication::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
        ?.copy(id = doc.id) ?: return null
    val fallbackBatch = doc.getString("batchTiming").orEmpty()
    val resolvedBatch = parsed.preferredBatchTiming.ifBlank { fallbackBatch }
    return parsed.copy(preferredBatchTiming = resolvedBatch)
  }

  override fun observeApplicantAdmissions(
    applicantUid: String,
  ): Flow<Result<List<AdmissionApplication>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.ADMISSIONS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.ADMISSIONS)
          .whereEqualTo("submittedByUid", applicantUid)
      },
      mapper = ::mapAdmissionSnapshot,
    )

  override fun observeAdmissionsForReview(
    actorRole: UserRole?,
    academicYear: Int?,
  ): Flow<Result<List<AdmissionApplication>>> {
    if (actorRole != UserRole.ADMIN && actorRole != UserRole.SUPER_ADMIN) {
      return flowOf(
        Result.failure(SecurityException("Only authorized administrators can review admissions."))
      )
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.ADMISSIONS,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.ADMISSIONS)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = ::mapAdmissionSnapshot,
    )
  }

  override suspend fun submitAdmission(application: AdmissionApplication): Result<String> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.ADMISSIONS,
    ) { db ->
      val payload = FirestorePayloadMapper.ruleCompliantAdmissionCreatePayload(application)
      db.collection(FirestoreCollectionPaths.ADMISSIONS).add(payload).await().id
    }

  override suspend fun reviewAdmission(
    reviewerUid: String,
    reviewerRole: UserRole?,
    admissionId: String,
    decision: AdmissionStatus,
    remarks: String,
  ): Result<Unit> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.UPDATE,
      path = "${FirestoreCollectionPaths.ADMISSIONS}/$admissionId",
    ) { db ->
      val payload =
        FirestorePayloadMapper.admissionReviewPayload(reviewerUid, reviewerRole, decision, remarks)
      db.collection(FirestoreCollectionPaths.ADMISSIONS)
        .document(admissionId)
        .update(payload)
        .await()
      Unit
    }

  suspend fun approveAndActivateStudent(
    reviewerUid: String,
    reviewerRole: UserRole?,
    application: AdmissionApplication,
    adminNote: String,
    assignedTeacherName: String,
    assignedClassSchedule: String,
  ): Result<com.example.model.StudentEnrollmentActivationResult> {
    val transitionCheck =
      AcademyValidators.validateAdmissionStatusTransition(
        current = application.resolvedStatus(),
        next = AdmissionStatus.APPROVED,
        actorRole = reviewerRole,
      )
    if (transitionCheck is ValidationResult.Invalid) {
      return Result.failure(SecurityException(transitionCheck.messageEn))
    }

    val appNo =
      application.applicationNumber.ifBlank {
        com.example.model.AcademyIdGenerator.generateApplicationNumber(application.academicYear)
      }
    val regNo =
      application.generatedRegistrationNumber.ifBlank {
        com.example.model.AcademyIdGenerator.generateRegistrationNumber(application.academicYear)
      }
    val stuId =
      application.generatedStudentId.ifBlank {
        com.example.model.AcademyIdGenerator.generateStudentId(application.academicYear)
      }

    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.UPDATE,
      path = "${FirestoreCollectionPaths.ADMISSIONS}/${application.id}",
    ) { db ->
      val basePayload =
        FirestorePayloadMapper.admissionReviewPayload(
          reviewerUid = reviewerUid,
          reviewerRole = reviewerRole,
          decision = AdmissionStatus.APPROVED,
          remarks = adminNote,
        )
      val approvalPayload =
        basePayload +
          mapOf(
            "applicationNumber" to appNo,
            "generatedRegistrationNumber" to regNo,
            "generatedStudentId" to stuId,
            "assignedTeacherName" to assignedTeacherName.trim(),
            "assignedClassSchedule" to assignedClassSchedule.trim(),
          )
      db.collection(FirestoreCollectionPaths.ADMISSIONS)
        .document(application.id)
        .update(approvalPayload)
        .await()

      // Send secure passwordless setup link if Firebase Auth exists and applicant email is valid,
      // never creating or storing a default password.
      val applicantEmail = application.email.trim()
      val setupSummaryEn: String
      val setupSummaryBn: String
      if (applicantEmail.contains("@")) {
        val resetSent =
          runCatching {
              firebaseProvider.authOrNull()?.sendPasswordResetEmail(applicantEmail)?.await()
              true
            }
            .getOrDefault(false)
        if (resetSent) {
          setupSummaryEn =
            "Secure account setup email sent to $applicantEmail (no default password generated)."
          setupSummaryBn =
            "$applicantEmail ঠিকানায় নিরাপদ অ্যাকাউন্ট সেটআপ লিংক পাঠানো হয়েছে।"
        } else {
          setupSummaryEn =
            "Student approved for Email/Password self-activation (no default password stored)."
          setupSummaryBn =
            "শিক্ষার্থীর অনুমোদন সম্পন্ন হয়েছে; ইমেইল/পাসওয়ার্ড দিয়ে অ্যাকাউন্ট সক্রিয় করা যাবে।"
        }
      } else {
        setupSummaryEn =
          "Student role & enrollment linked. Complete Email/Password setup from the Student Registration screen."
        setupSummaryBn =
          "শিক্ষার্থী রোল ও কোর্স যুক্ত হয়েছে। রেজিস্ট্রেশন স্ক্রিন থেকে ইমেইল/পাসওয়ার্ড সেটআপ সম্পন্ন করুন।"
      }

      com.example.model.StudentEnrollmentActivationResult(
        applicationId = application.id,
        applicationNumber = appNo,
        registrationNumber = regNo,
        studentId = stuId,
        approvedCourseTitle = application.courseTitle,
        assignedTeacherName = assignedTeacherName,
        assignedClassSchedule = assignedClassSchedule,
        accountSetupSummaryEn = setupSummaryEn,
        accountSetupSummaryBn = setupSummaryBn,
      )
    }
  }
}

class FirestoreFinanceAndPaymentRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : FinanceAndPaymentRepository {

  override fun observeStudentInvoices(
    studentUid: String,
    academicYear: Int?,
    requesterUid: String,
    requesterRole: UserRole?,
  ): Flow<Result<List<MonthlyFeeInvoice>>> {
    val access =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = requesterUid,
        actorRole = requesterRole,
        targetStudentUid = studentUid,
      )
    if (access is ValidationResult.Invalid) {
      return flowOf(Result.failure(SecurityException(access.messageEn)))
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.MONTHLY_FEES,
      queryBuilder = { db ->
        val base =
          db.collection(FirestoreCollectionPaths.MONTHLY_FEES).whereEqualTo("studentUid", studentUid)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(
            MonthlyFeeInvoice::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observePaymentSubmissionsForStudent(
    studentUid: String,
    academicYear: Int?,
    requesterUid: String,
    requesterRole: UserRole?,
  ): Flow<Result<List<MobileBankingSubmission>>> {
    val access =
      AcademyValidators.validateStudentRecordAccess(
        actorUid = requesterUid,
        actorRole = requesterRole,
        targetStudentUid = studentUid,
      )
    if (access is ValidationResult.Invalid) {
      return flowOf(Result.failure(SecurityException(access.messageEn)))
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.PAYMENT_SUBMISSIONS,
      queryBuilder = { db ->
        val base =
          db.collection(FirestoreCollectionPaths.PAYMENT_SUBMISSIONS)
            .whereEqualTo("studentUid", studentUid)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(
            MobileBankingSubmission::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun submitMobileBankingPayment(
    submission: MobileBankingSubmission,
    requesterUid: String,
    requesterRole: UserRole?,
  ): Result<String> {
    if (requesterRole == UserRole.STUDENT && requesterUid != submission.studentUid) {
      return Result.failure(
        SecurityException("Students can submit payments only for their own invoices.")
      )
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.PAYMENT_SUBMISSIONS,
    ) { db ->
      val payload = FirestorePayloadMapper.mobilePaymentPayload(submission)
      db.collection(FirestoreCollectionPaths.PAYMENT_SUBMISSIONS).add(payload).await().id
    }
  }

  override suspend fun verifyPaymentSubmission(
    verifierUid: String,
    verifierRole: UserRole?,
    submissionId: String,
    invoiceId: String,
    decision: FeeVerificationStatus,
    remarks: String,
  ): Result<Unit> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.UPDATE,
      path = "${FirestoreCollectionPaths.PAYMENT_SUBMISSIONS}/$submissionId",
    ) { db ->
      val payload =
        FirestorePayloadMapper.paymentVerificationPayload(
          verifierUid = verifierUid,
          verifierRole = verifierRole,
          decision = decision,
          remarks = remarks,
        )
      db.runBatch { batch ->
          batch.update(
            db.collection(FirestoreCollectionPaths.PAYMENT_SUBMISSIONS).document(submissionId),
            payload,
          )
          batch.update(
            db.collection(FirestoreCollectionPaths.MONTHLY_FEES).document(invoiceId),
            mapOf(
              "status" to decision.firestoreKey,
              "verifiedByAdminUid" to verifierUid,
              "verifiedAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        .await()
      Unit
    }
}
