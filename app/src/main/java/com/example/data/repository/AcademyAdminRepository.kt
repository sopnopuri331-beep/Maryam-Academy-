package com.example.data.repository

import com.example.data.firebase.FirebaseClientProvider
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.model.AcademicYearCatalog
import com.example.model.AcademyCertificate
import com.example.model.AcademyIdGenerator
import com.example.model.AcademySettingsRecord
import com.example.model.AdminAccountStatus
import com.example.model.AdminRoleProfile
import com.example.model.AppNotification
import com.example.model.AttendanceRecord
import com.example.model.AuditLogRecord
import com.example.model.AuditSeverity
import com.example.model.ClassScheduleRecord
import com.example.model.ConversationThread
import com.example.model.CourseBatchRecord
import com.example.model.ExaminationRecord
import com.example.model.FemaleTeacherProfile
import com.example.model.GenderPolicy
import com.example.model.HomeworkSubmission
import com.example.model.MobileBankingSubmission
import com.example.model.MonthlyFeeInvoice
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.StudentProfile
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

interface AcademyAdminRepository {
  fun observeAllStudents(actorProfile: UserProfile?, academicYear: Int? = null): Flow<Result<List<StudentProfile>>>

  fun observeAllBatches(actorProfile: UserProfile?, academicYear: Int? = null): Flow<Result<List<CourseBatchRecord>>>

  fun observeAllSchedules(actorProfile: UserProfile?, academicYear: Int): Flow<Result<List<ClassScheduleRecord>>>

  fun observeAllAttendance(actorProfile: UserProfile?, academicYear: Int): Flow<Result<List<AttendanceRecord>>>

  fun observeAllQuranProgress(actorProfile: UserProfile?, academicYear: Int): Flow<Result<List<QuranProgressRecord>>>

  fun observeAllHomeworkSubmissions(actorProfile: UserProfile?, academicYear: Int): Flow<Result<List<HomeworkSubmission>>>

  fun observeAllExamResults(actorProfile: UserProfile?, academicYear: Int): Flow<Result<List<StudentExamResult>>>

  fun observeAllInvoices(actorProfile: UserProfile?, academicYear: Int? = null): Flow<Result<List<MonthlyFeeInvoice>>>

  fun observeAllPaymentSubmissions(actorProfile: UserProfile?, academicYear: Int? = null): Flow<Result<List<MobileBankingSubmission>>>

  fun observeAllCertificates(actorProfile: UserProfile?): Flow<Result<List<AcademyCertificate>>>

  fun observeAllConversationThreads(actorProfile: UserProfile?): Flow<Result<List<ConversationThread>>>

  suspend fun updateStudentByAdmin(actorProfile: UserProfile, student: StudentProfile): Result<Unit>

  suspend fun upsertFemaleTeacherByAdmin(actorProfile: UserProfile, teacher: FemaleTeacherProfile): Result<Unit>

  suspend fun saveCourseBatch(
    actorProfile: UserProfile,
    batch: CourseBatchRecord,
    teacherGender: String = GenderPolicy.FEMALE_KEY,
  ): Result<String>

  suspend fun createMonthlyInvoice(actorProfile: UserProfile, invoice: MonthlyFeeInvoice): Result<String>

  suspend fun saveExaminationSchedule(actorProfile: UserProfile, exam: ExaminationRecord): Result<String>

  suspend fun issueOfficialCertificate(
    actorProfile: UserProfile,
    certificate: AcademyCertificate,
    studentGender: String = GenderPolicy.FEMALE_KEY,
  ): Result<String>

  suspend fun moderateFeedComment(actorProfile: UserProfile, postId: String, commentId: String): Result<Unit>

  suspend fun sendAdminNotification(actorProfile: UserProfile, notification: AppNotification): Result<String>

  fun observeAcademySettings(actorProfile: UserProfile?): Flow<Result<AcademySettingsRecord?>>

  suspend fun saveAcademySettings(actorProfile: UserProfile, settings: AcademySettingsRecord): Result<Unit>

  fun observeAdminAccounts(actorProfile: UserProfile?): Flow<Result<List<AdminRoleProfile>>>

  suspend fun manageAdminAccount(
    actorProfile: UserProfile,
    targetAdmin: AdminRoleProfile,
    newStatus: AdminAccountStatus,
  ): Result<Unit>

  fun observeAuditLogs(actorProfile: UserProfile?, securityOnly: Boolean = false): Flow<Result<List<AuditLogRecord>>>

  suspend fun recordAuditEvent(
    actorProfile: UserProfile,
    actionType: String,
    targetCollection: String,
    targetDocumentId: String,
    summaryEn: String,
    summaryBn: String,
    severity: AuditSeverity = AuditSeverity.INFO,
    academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  ): Result<String>
}

class FirestoreAcademyAdminRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : AcademyAdminRepository {

  private fun requireAdminFlowError(actorProfile: UserProfile?): SecurityException? {
    val access =
      AcademyValidators.validateAdminAccess(
        actorUid = actorProfile?.uid.orEmpty(),
        actorRole = actorProfile?.resolvedRole(),
        isActive = actorProfile?.isActive == true,
      )
    return if (access is ValidationResult.Invalid) SecurityException(access.messageEn) else null
  }

  private fun requireSuperAdminFlowError(actorProfile: UserProfile?): SecurityException? {
    val access =
      AcademyValidators.validateSuperAdminAccess(
        actorUid = actorProfile?.uid.orEmpty(),
        actorRole = actorProfile?.resolvedRole(),
        isActive = actorProfile?.isActive == true,
      )
    return if (access is ValidationResult.Invalid) SecurityException(access.messageEn) else null
  }

  override fun observeAllStudents(
    actorProfile: UserProfile?,
    academicYear: Int?,
  ): Flow<Result<List<StudentProfile>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.STUDENTS,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.STUDENTS)
        if (academicYear != null) base.whereEqualTo("enrollmentAcademicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(uid = doc.id)
      },
    )
  }

  override fun observeAllBatches(
    actorProfile: UserProfile?,
    academicYear: Int?,
  ): Flow<Result<List<CourseBatchRecord>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.BATCHES,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.BATCHES)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(CourseBatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllSchedules(
    actorProfile: UserProfile?,
    academicYear: Int,
  ): Flow<Result<List<ClassScheduleRecord>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.CLASS_SCHEDULES,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.CLASS_SCHEDULES)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(ClassScheduleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllAttendance(
    actorProfile: UserProfile?,
    academicYear: Int,
  ): Flow<Result<List<AttendanceRecord>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.ATTENDANCE,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.ATTENDANCE)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllQuranProgress(
    actorProfile: UserProfile?,
    academicYear: Int,
  ): Flow<Result<List<QuranProgressRecord>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.QURAN_PROGRESS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.QURAN_PROGRESS)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(QuranProgressRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllHomeworkSubmissions(
    actorProfile: UserProfile?,
    academicYear: Int,
  ): Flow<Result<List<HomeworkSubmission>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(HomeworkSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllExamResults(
    actorProfile: UserProfile?,
    academicYear: Int,
  ): Flow<Result<List<StudentExamResult>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.EXAM_RESULTS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.EXAM_RESULTS)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(StudentExamResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllInvoices(
    actorProfile: UserProfile?,
    academicYear: Int?,
  ): Flow<Result<List<MonthlyFeeInvoice>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.MONTHLY_FEES,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.MONTHLY_FEES)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(MonthlyFeeInvoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllPaymentSubmissions(
    actorProfile: UserProfile?,
    academicYear: Int?,
  ): Flow<Result<List<MobileBankingSubmission>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.PAYMENT_SUBMISSIONS,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.PAYMENT_SUBMISSIONS)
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

  override fun observeAllCertificates(actorProfile: UserProfile?): Flow<Result<List<AcademyCertificate>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.CERTIFICATES,
      queryBuilder = { db -> db.collection(FirestoreCollectionPaths.CERTIFICATES) },
      mapper = { doc ->
        doc.toObject(AcademyCertificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAllConversationThreads(
    actorProfile: UserProfile?,
  ): Flow<Result<List<ConversationThread>>> {
    requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.CONVERSATION_THREADS,
      queryBuilder = { db -> db.collection(FirestoreCollectionPaths.CONVERSATION_THREADS) },
      mapper = { doc ->
        doc.toObject(ConversationThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun updateStudentByAdmin(
    actorProfile: UserProfile,
    student: StudentProfile,
  ): Result<Unit> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    val actorRole = actorProfile.resolvedRole()
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = "${FirestoreCollectionPaths.STUDENTS}/${student.uid}",
    ) { db ->
      val payload = FirestorePayloadMapper.studentAdminUpdatePayload(actorRole, student)
      db.collection(FirestoreCollectionPaths.STUDENTS).document(student.uid).set(payload).await()
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "STUDENT_UPDATED",
        targetCollection = FirestoreCollectionPaths.STUDENTS,
        targetDocumentId = student.uid,
        summaryEn =
          "Updated female student ${student.fullName} (Course: ${student.enrolledCourseTitle}, Batch: ${student.batchId}, Active: ${student.isActive}).",
        summaryBn = "শিক্ষার্থী ${student.fullName}-এর কোর্স ও ব্যাচ তথ্য হালনাগাদ করা হয়েছে।",
        academicYear = student.enrollmentAcademicYear,
      )
      Unit
    }
  }

  override suspend fun upsertFemaleTeacherByAdmin(
    actorProfile: UserProfile,
    teacher: FemaleTeacherProfile,
  ): Result<Unit> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    val actorRole = actorProfile.resolvedRole()
    val teacherUid = teacher.uid.ifBlank { AcademyIdGenerator.generateTeacherCode(teacher.joinedAcademicYear) }
    val enriched =
      teacher.copy(
        uid = teacherUid,
        teacherCode = teacher.teacherCode.ifBlank { AcademyIdGenerator.generateTeacherCode(teacher.joinedAcademicYear) },
      )
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = "${FirestoreCollectionPaths.FEMALE_TEACHERS}/$teacherUid",
    ) { db ->
      val payload = FirestorePayloadMapper.femaleTeacherPayload(actorRole, enriched)
      db.collection(FirestoreCollectionPaths.FEMALE_TEACHERS).document(teacherUid).set(payload).await()
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "TEACHER_UPSERTED",
        targetCollection = FirestoreCollectionPaths.FEMALE_TEACHERS,
        targetDocumentId = teacherUid,
        summaryEn =
          "Saved female teacher ${enriched.fullName} (Batches: ${enriched.assignedBatchIds.joinToString(", ")}, Active: ${enriched.isActive}).",
        summaryBn = "মহিলা শিক্ষিকা ${enriched.fullName}-এর প্রোফাইল সংরক্ষিত হয়েছে।",
        academicYear = enriched.joinedAcademicYear,
      )
      Unit
    }
  }

  override suspend fun saveCourseBatch(
    actorProfile: UserProfile,
    batch: CourseBatchRecord,
    teacherGender: String,
  ): Result<String> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    val actorRole = actorProfile.resolvedRole()
    val prepared =
      batch.copy(
        batchCode = batch.batchCode.ifBlank { AcademyIdGenerator.generateBatchCode(batch.academicYear) }
      )
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = FirestoreCollectionPaths.BATCHES,
    ) { db ->
      val payload = FirestorePayloadMapper.courseBatchPayload(actorRole, prepared, teacherGender)
      val id =
        if (prepared.id.isNotBlank()) {
          db.collection(FirestoreCollectionPaths.BATCHES).document(prepared.id).set(payload).await()
          prepared.id
        } else {
          db.collection(FirestoreCollectionPaths.BATCHES).add(payload).await().id
        }
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "BATCH_SAVED",
        targetCollection = FirestoreCollectionPaths.BATCHES,
        targetDocumentId = id,
        summaryEn = "Saved batch ${prepared.batchName} for ${prepared.courseTitle}.",
        summaryBn = "কোর্স ব্যাচ ${prepared.batchName} সংরক্ষিত হয়েছে।",
        academicYear = prepared.academicYear,
      )
      id
    }
  }

  override suspend fun createMonthlyInvoice(
    actorProfile: UserProfile,
    invoice: MonthlyFeeInvoice,
  ): Result<String> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.MONTHLY_FEES,
    ) { db ->
      val payload =
        FirestorePayloadMapper.monthlyFeeInvoicePayload(actorProfile.resolvedRole(), invoice)
      val id = db.collection(FirestoreCollectionPaths.MONTHLY_FEES).add(payload).await().id
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "INVOICE_CREATED",
        targetCollection = FirestoreCollectionPaths.MONTHLY_FEES,
        targetDocumentId = id,
        summaryEn =
          "Generated monthly fee invoice (${invoice.amountBdt} BDT, Month ${invoice.billingMonth}/${invoice.academicYear}) for ${invoice.studentName}.",
        summaryBn = "${invoice.studentName}-এর জন্য মাসিক ফি ইনভয়েস তৈরি হয়েছে।",
        academicYear = invoice.academicYear,
      )
      id
    }
  }

  override suspend fun saveExaminationSchedule(
    actorProfile: UserProfile,
    exam: ExaminationRecord,
  ): Result<String> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = FirestoreCollectionPaths.EXAMINATIONS,
    ) { db ->
      val payload =
        FirestorePayloadMapper.examinationSchedulePayload(
          actorProfile.resolvedRole(),
          exam.copy(createdByUid = actorProfile.uid),
        )
      val id =
        if (exam.id.isNotBlank()) {
          db.collection(FirestoreCollectionPaths.EXAMINATIONS).document(exam.id).set(payload).await()
          exam.id
        } else {
          db.collection(FirestoreCollectionPaths.EXAMINATIONS).add(payload).await().id
        }
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "EXAM_SCHEDULE_SAVED",
        targetCollection = FirestoreCollectionPaths.EXAMINATIONS,
        targetDocumentId = id,
        summaryEn = "Saved examination ${exam.titleEn} (Published: ${exam.isPublished}).",
        summaryBn = "পরীক্ষা ${exam.titleEn} সংরক্ষিত হয়েছে।",
        academicYear = exam.academicYear,
      )
      id
    }
  }

  override suspend fun issueOfficialCertificate(
    actorProfile: UserProfile,
    certificate: AcademyCertificate,
    studentGender: String,
  ): Result<String> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    val prepared =
      certificate.copy(
        certificateNumber =
          certificate.certificateNumber.ifBlank {
            AcademyIdGenerator.generateCertificateNumber(certificate.academicYear)
          },
        verificationCode =
          certificate.verificationCode.ifBlank { AcademyIdGenerator.generateVerificationCode() },
        issuedByAdminUid = actorProfile.uid,
      )
    val check =
      AcademyValidators.validateCertificateIssuance(
        actorRole = actorProfile.resolvedRole(),
        certificate = prepared,
        studentGender = studentGender,
      )
    if (check is ValidationResult.Invalid) {
      return Result.failure(SecurityException(check.messageEn))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.CERTIFICATES,
    ) { db ->
      val payload = FirestorePayloadMapper.certificatePayload(prepared)
      val id = db.collection(FirestoreCollectionPaths.CERTIFICATES).add(payload).await().id
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "CERTIFICATE_ISSUED",
        targetCollection = FirestoreCollectionPaths.CERTIFICATES,
        targetDocumentId = id,
        summaryEn =
          "Issued certificate ${prepared.certificateNumber} to ${prepared.studentNameEn} for ${prepared.courseTitleEn}.",
        summaryBn = "${prepared.studentNameEn}-এর জন্য অফিশিয়াল সনদ ${prepared.certificateNumber} ইস্যু হয়েছে।",
        academicYear = prepared.academicYear,
      )
      id
    }
  }

  override suspend fun moderateFeedComment(
    actorProfile: UserProfile,
    postId: String,
    commentId: String,
  ): Result<Unit> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    if (postId.isBlank() || commentId.isBlank()) {
      return Result.failure(IllegalArgumentException("Post ID and comment ID are required."))
    }
    val path =
      "${FirestoreCollectionPaths.NEWS_FEED_POSTS}/$postId/${FirestoreCollectionPaths.FEED_COMMENTS_SUBCOLLECTION}/$commentId"
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.DELETE,
      path = path,
    ) { db ->
      db.collection(FirestoreCollectionPaths.NEWS_FEED_POSTS)
        .document(postId)
        .collection(FirestoreCollectionPaths.FEED_COMMENTS_SUBCOLLECTION)
        .document(commentId)
        .delete()
        .await()
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "COMMENT_MODERATED",
        targetCollection = path,
        targetDocumentId = commentId,
        summaryEn = "Moderated and removed comment $commentId on post $postId.",
        summaryBn = "পোস্ট $postId থেকে মন্তব্য $commentId মডারেশন করে অপসারণ করা হয়েছে।",
        severity = AuditSeverity.WARNING,
      )
      Unit
    }
  }

  override suspend fun sendAdminNotification(
    actorProfile: UserProfile,
    notification: AppNotification,
  ): Result<String> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.NOTIFICATIONS,
    ) { db ->
      val payload = FirestorePayloadMapper.notificationPayload(notification)
      val id = db.collection(FirestoreCollectionPaths.NOTIFICATIONS).add(payload).await().id
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "NOTIFICATION_SENT",
        targetCollection = FirestoreCollectionPaths.NOTIFICATIONS,
        targetDocumentId = id,
        summaryEn = "Sent notification '${notification.titleEn}' to ${notification.recipientUid}.",
        summaryBn = "নোটিফিকেশন '${notification.titleEn}' পাঠানো হয়েছে।",
      )
      id
    }
  }

  override fun observeAcademySettings(
    actorProfile: UserProfile?,
  ): Flow<Result<AcademySettingsRecord?>> {
    requireSuperAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return callbackFlow {
      val firestore = firebaseProvider.firestoreOrNull()
      if (firestore == null) {
        trySend(Result.failure(IllegalStateException("Firebase is not configured.")))
        awaitClose { }
        return@callbackFlow
      }
      val reg =
        firestore
          .collection(FirestoreCollectionPaths.ACADEMY_SETTINGS)
          .document("global_settings")
          .addSnapshotListener { snap, error ->
            if (error != null) {
              handleFirestoreError(
                error,
                OperationType.GET,
                "${FirestoreCollectionPaths.ACADEMY_SETTINGS}/global_settings",
                firebaseProvider.authOrNull(),
              )
              trySend(Result.failure(error))
              return@addSnapshotListener
            }
            val parsed =
              snap?.toObject(
                  AcademySettingsRecord::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                ?.copy(id = snap.id)
            trySend(Result.success(parsed))
          }
      awaitClose { reg.remove() }
    }
  }

  override suspend fun saveAcademySettings(
    actorProfile: UserProfile,
    settings: AcademySettingsRecord,
  ): Result<Unit> {
    requireSuperAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = "${FirestoreCollectionPaths.ACADEMY_SETTINGS}/global_settings",
    ) { db ->
      val payload =
        FirestorePayloadMapper.academySettingsPayload(
          actorUid = actorProfile.uid,
          actorRole = actorProfile.resolvedRole(),
          settings = settings,
        )
      db.collection(FirestoreCollectionPaths.ACADEMY_SETTINGS)
        .document("global_settings")
        .set(payload)
        .await()
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "SETTINGS_UPDATED",
        targetCollection = FirestoreCollectionPaths.ACADEMY_SETTINGS,
        targetDocumentId = "global_settings",
        summaryEn =
          "Updated academy-wide settings (Active Year: ${settings.activeAcademicYear}, Admissions Open: ${settings.admissionsOpen}).",
        summaryBn = "একাডেমি-ব্যাপী সেটিংস ও শিক্ষাবর্ষ হালনাগাদ করা হয়েছে।",
        severity = AuditSeverity.SECURITY,
        academicYear = settings.activeAcademicYear,
      )
      Unit
    }
  }

  override fun observeAdminAccounts(actorProfile: UserProfile?): Flow<Result<List<AdminRoleProfile>>> {
    requireSuperAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.ADMIN_ROLES,
      queryBuilder = { db -> db.collection(FirestoreCollectionPaths.ADMIN_ROLES) },
      mapper = { doc ->
        doc.toObject(AdminRoleProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(uid = doc.id)
      },
    )
  }

  override suspend fun manageAdminAccount(
    actorProfile: UserProfile,
    targetAdmin: AdminRoleProfile,
    newStatus: AdminAccountStatus,
  ): Result<Unit> {
    requireSuperAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = "${FirestoreCollectionPaths.ADMIN_ROLES}/${targetAdmin.uid}",
    ) { db ->
      val payload =
        FirestorePayloadMapper.adminRoleMutationPayload(
          actorUid = actorProfile.uid,
          actorRole = actorProfile.resolvedRole(),
          actorIsActive = actorProfile.isActive,
          targetAdmin = targetAdmin,
          newStatus = newStatus,
        )
      val targetUid = targetAdmin.uid.trim()
      db.collection(FirestoreCollectionPaths.ADMIN_ROLES).document(targetUid).set(payload).await()
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = "ADMIN_ACCOUNT_${newStatus.firestoreKey.uppercase()}",
        targetCollection = FirestoreCollectionPaths.ADMIN_ROLES,
        targetDocumentId = targetUid,
        summaryEn =
          "Super Admin updated account ${targetAdmin.email} (Role: ${targetAdmin.role}, Status: ${newStatus.labelEn}).",
        summaryBn = "সুপার অ্যাডমিন ${targetAdmin.fullName}-এর অ্যাকাউন্ট (${newStatus.labelBn}) হালনাগাদ করেছেন।",
        severity = AuditSeverity.SECURITY,
      )
      Unit
    }
  }

  override fun observeAuditLogs(
    actorProfile: UserProfile?,
    securityOnly: Boolean,
  ): Flow<Result<List<AuditLogRecord>>> {
    if (securityOnly) {
      requireSuperAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    } else {
      requireAdminFlowError(actorProfile)?.let { return flowOf(Result.failure(it)) }
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.AUDIT_LOGS,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.AUDIT_LOGS)
        if (securityOnly) base.whereEqualTo("isSecurityEvent", true) else base
      },
      mapper = { doc ->
        doc.toObject(AuditLogRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun recordAuditEvent(
    actorProfile: UserProfile,
    actionType: String,
    targetCollection: String,
    targetDocumentId: String,
    summaryEn: String,
    summaryBn: String,
    severity: AuditSeverity,
    academicYear: Int,
  ): Result<String> {
    requireAdminFlowError(actorProfile)?.let { return Result.failure(it) }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.AUDIT_LOGS,
    ) { db ->
      writeAuditDocument(
        db = db,
        actorProfile = actorProfile,
        actionType = actionType,
        targetCollection = targetCollection,
        targetDocumentId = targetDocumentId,
        summaryEn = summaryEn,
        summaryBn = summaryBn,
        severity = severity,
        academicYear = academicYear,
      )
    }
  }

  private suspend fun writeAuditDocument(
    db: com.google.firebase.firestore.FirebaseFirestore,
    actorProfile: UserProfile,
    actionType: String,
    targetCollection: String,
    targetDocumentId: String,
    summaryEn: String,
    summaryBn: String,
    severity: AuditSeverity = AuditSeverity.INFO,
    academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  ): String {
    val entry =
      AuditLogRecord(
        actorUid = actorProfile.uid,
        actorName = actorProfile.fullName,
        actorRole = actorProfile.resolvedRole()?.firestoreKey ?: actorProfile.role,
        actionType = actionType,
        targetCollection = targetCollection,
        targetDocumentId = targetDocumentId,
        summaryEn = summaryEn,
        summaryBn = summaryBn,
        severity = severity.key,
        isSecurityEvent = severity == AuditSeverity.SECURITY,
        academicYear = academicYear,
      )
    val payload = FirestorePayloadMapper.auditLogPayload(entry, FieldValue.serverTimestamp())
    return db.collection(FirestoreCollectionPaths.AUDIT_LOGS).add(payload).await().id
  }
}
