package com.example.data.repository

import com.example.data.firebase.FirebaseClientProvider
import com.example.data.firebase.OperationType
import com.example.model.AcademyCertificate
import com.example.model.AppNotification
import com.example.model.AttendanceRecord
import com.example.model.ClassScheduleRecord
import com.example.model.ConversationThread
import com.example.model.DirectMessage
import com.example.model.ExaminationRecord
import com.example.model.FeedComment
import com.example.model.HomeworkAssignment
import com.example.model.HomeworkSubmission
import com.example.model.HomeworkSubmissionStatus
import com.example.model.NewsFeedPost
import com.example.model.NoticeAnnouncement
import com.example.model.QuranProgressRecord
import com.example.model.StudentExamResult
import com.example.model.UserRole
import com.example.validation.AcademyValidators
import com.example.validation.ValidationResult
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

private fun isTeacherOrAdmin(role: UserRole?): Boolean =
  role == UserRole.FEMALE_TEACHER || role == UserRole.ADMIN || role == UserRole.SUPER_ADMIN

private fun isAdminRole(role: UserRole?): Boolean =
  role == UserRole.ADMIN || role == UserRole.SUPER_ADMIN

class FirestoreClassScheduleAndAttendanceRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : ClassScheduleAndAttendanceRepository {

  override fun observeSchedulesForBatch(
    batchId: String,
    academicYear: Int,
  ): Flow<Result<List<ClassScheduleRecord>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.CLASS_SCHEDULES,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.CLASS_SCHEDULES)
          .whereEqualTo("batchId", batchId)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            ClassScheduleRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )

  override fun observeTeacherSchedules(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<ClassScheduleRecord>>> {
    if (teacherUid.isBlank()) {
      return flowOf(Result.failure(SecurityException("Teacher UID is required.")))
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.CLASS_SCHEDULES,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.CLASS_SCHEDULES)
          .whereEqualTo("teacherUid", teacherUid)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            ClassScheduleRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun saveClassSchedule(
    actorRole: UserRole?,
    schedule: ClassScheduleRecord,
  ): Result<String> {
    if (!isTeacherOrAdmin(actorRole)) {
      return Result.failure(
        SecurityException("Only authorized teachers or admins can save class schedules.")
      )
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.WRITE,
      path = FirestoreCollectionPaths.CLASS_SCHEDULES,
    ) { db ->
      val payload = FirestorePayloadMapper.classSchedulePayload(schedule)
      if (schedule.id.isNotBlank()) {
        db.collection(FirestoreCollectionPaths.CLASS_SCHEDULES)
          .document(schedule.id)
          .set(payload)
          .await()
        schedule.id
      } else {
        db.collection(FirestoreCollectionPaths.CLASS_SCHEDULES).add(payload).await().id
      }
    }
  }

  override fun observeStudentAttendance(
    studentUid: String,
    academicYear: Int,
    requesterUid: String,
    requesterRole: UserRole?,
    assignedStudentUids: Set<String>,
  ): Flow<Result<List<AttendanceRecord>>> {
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
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.ATTENDANCE,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.ATTENDANCE)
          .whereEqualTo("studentUid", studentUid)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            AttendanceRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeAttendanceByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<AttendanceRecord>>> {
    if (teacherUid.isBlank()) {
      return flowOf(Result.failure(SecurityException("Teacher UID is required.")))
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.ATTENDANCE,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.ATTENDANCE)
          .whereEqualTo("teacherUid", teacherUid)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            AttendanceRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun recordAttendance(
    actorRole: UserRole?,
    record: AttendanceRecord,
    actorUid: String,
    assignedStudentUids: Set<String>,
  ): Result<String> {
    val scope =
      AcademyValidators.validateTeacherOperationalScope(
        actorRole = actorRole,
        actorUid = actorUid,
        targetStudentUid = record.studentUid,
        assignedStudentUids = assignedStudentUids,
      )
    if (scope is ValidationResult.Invalid) {
      return Result.failure(SecurityException(scope.messageEn))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.ATTENDANCE,
    ) { db ->
      val payload = FirestorePayloadMapper.attendancePayload(record)
      db.collection(FirestoreCollectionPaths.ATTENDANCE).add(payload).await().id
    }
  }
}

class FirestoreHomeworkAndQuranProgressRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : HomeworkAndQuranProgressRepository {

  override fun observeHomeworkAssignments(
    courseId: String,
    academicYear: Int,
  ): Flow<Result<List<HomeworkAssignment>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.HOMEWORK_ASSIGNMENTS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.HOMEWORK_ASSIGNMENTS)
          .whereEqualTo("courseId", courseId)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            HomeworkAssignment::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )

  override fun observeAssignmentsByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<HomeworkAssignment>>> {
    if (teacherUid.isBlank()) {
      return flowOf(Result.failure(SecurityException("Teacher UID is required.")))
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.HOMEWORK_ASSIGNMENTS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.HOMEWORK_ASSIGNMENTS)
          .whereEqualTo("teacherUid", teacherUid)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            HomeworkAssignment::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun publishHomeworkAssignment(
    actorRole: UserRole?,
    assignment: HomeworkAssignment,
  ): Result<String> {
    if (!isTeacherOrAdmin(actorRole)) {
      return Result.failure(
        SecurityException("Only female teachers or admins can publish assignments.")
      )
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.HOMEWORK_ASSIGNMENTS,
    ) { db ->
      val payload = FirestorePayloadMapper.homeworkAssignmentPayload(assignment)
      db.collection(FirestoreCollectionPaths.HOMEWORK_ASSIGNMENTS).add(payload).await().id
    }
  }

  override fun observeStudentSubmissions(
    assignmentId: String,
    studentUid: String,
    requesterUid: String,
    requesterRole: UserRole?,
    assignedStudentUids: Set<String>,
  ): Flow<Result<List<HomeworkSubmission>>> {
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
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS,
      queryBuilder = { db ->
        val base =
          db.collection(FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS)
            .whereEqualTo("studentUid", studentUid)
        if (assignmentId.isNotBlank()) base.whereEqualTo("assignmentId", assignmentId) else base
      },
      mapper = { doc ->
        doc.toObject(
            HomeworkSubmission::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeSubmissionsForAssignment(
    assignmentId: String,
    actorRole: UserRole?,
  ): Flow<Result<List<HomeworkSubmission>>> {
    if (!isTeacherOrAdmin(actorRole)) {
      return flowOf(
        Result.failure(
          SecurityException("Only authorized female teachers or admins can review submissions.")
        )
      )
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS)
          .whereEqualTo("assignmentId", assignmentId)
      },
      mapper = { doc ->
        doc.toObject(
            HomeworkSubmission::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun submitHomework(
    submission: HomeworkSubmission,
    requesterUid: String,
    requesterRole: UserRole?,
  ): Result<String> {
    if (requesterRole == UserRole.STUDENT && requesterUid != submission.studentUid) {
      return Result.failure(
        SecurityException("Students can submit homework only under their own student UID.")
      )
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS,
    ) { db ->
      val payload = FirestorePayloadMapper.homeworkSubmissionPayload(submission)
      db.collection(FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS).add(payload).await().id
    }
  }

  override suspend fun reviewHomeworkSubmission(
    actorRole: UserRole?,
    teacherUid: String,
    submissionId: String,
    submissionStudentUid: String,
    score: Int?,
    maxScore: Int,
    feedbackEn: String,
    feedbackBn: String,
    status: HomeworkSubmissionStatus,
    assignedStudentUids: Set<String>,
  ): Result<Unit> {
    val validation =
      AcademyValidators.validateTeacherHomeworkReview(
        actorRole = actorRole,
        teacherUid = teacherUid,
        assignedStudentUids = assignedStudentUids,
        submissionStudentUid = submissionStudentUid,
        score = score,
        maxScore = maxScore,
      )
    if (validation is ValidationResult.Invalid) {
      return Result.failure(SecurityException(validation.messageEn))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.UPDATE,
      path = "${FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS}/$submissionId",
    ) { db ->
      val payload =
        FirestorePayloadMapper.homeworkReviewPayload(
          actorRole = actorRole,
          teacherUid = teacherUid,
          assignedStudentUids = assignedStudentUids,
          submissionStudentUid = submissionStudentUid,
          score = score,
          maxScore = maxScore,
          feedbackEn = feedbackEn,
          feedbackBn = feedbackBn,
          status = status,
        )
      db.collection(FirestoreCollectionPaths.HOMEWORK_SUBMISSIONS)
        .document(submissionId)
        .update(payload)
        .await()
      Unit
    }
  }

  override fun observeQuranProgress(
    studentUid: String,
    academicYear: Int,
    requesterUid: String,
    requesterRole: UserRole?,
    assignedStudentUids: Set<String>,
  ): Flow<Result<List<QuranProgressRecord>>> {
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
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.QURAN_PROGRESS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.QURAN_PROGRESS)
          .whereEqualTo("studentUid", studentUid)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            QuranProgressRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeQuranProgressByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<QuranProgressRecord>>> {
    if (teacherUid.isBlank()) {
      return flowOf(Result.failure(SecurityException("Teacher UID is required.")))
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.QURAN_PROGRESS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.QURAN_PROGRESS)
          .whereEqualTo("teacherUid", teacherUid)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            QuranProgressRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun logQuranProgress(
    actorRole: UserRole?,
    progress: QuranProgressRecord,
    actorUid: String,
    assignedStudentUids: Set<String>,
  ): Result<String> {
    val scope =
      AcademyValidators.validateTeacherOperationalScope(
        actorRole = actorRole,
        actorUid = actorUid,
        targetStudentUid = progress.studentUid,
        assignedStudentUids = assignedStudentUids,
      )
    if (scope is ValidationResult.Invalid) {
      return Result.failure(SecurityException(scope.messageEn))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.QURAN_PROGRESS,
    ) { db ->
      val payload = FirestorePayloadMapper.quranProgressPayload(progress)
      db.collection(FirestoreCollectionPaths.QURAN_PROGRESS).add(payload).await().id
    }
  }
}

class FirestoreExaminationAndCertificateRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : ExaminationAndCertificateRepository {

  override fun observeExaminations(academicYear: Int): Flow<Result<List<ExaminationRecord>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.EXAMINATIONS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.EXAMINATIONS)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            ExaminationRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )

  override fun observeStudentResults(
    studentUid: String,
    academicYear: Int?,
    requesterUid: String,
    requesterRole: UserRole?,
    assignedStudentUids: Set<String>,
  ): Flow<Result<List<StudentExamResult>>> {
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
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.EXAM_RESULTS,
      queryBuilder = { db ->
        val base =
          db.collection(FirestoreCollectionPaths.EXAM_RESULTS)
            .whereEqualTo("studentUid", studentUid)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(
            StudentExamResult::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override fun observeExamResultsByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<StudentExamResult>>> {
    if (teacherUid.isBlank()) {
      return flowOf(Result.failure(SecurityException("Teacher UID is required.")))
    }
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.EXAM_RESULTS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.EXAM_RESULTS)
          .whereEqualTo("teacherUid", teacherUid)
          .whereEqualTo("academicYear", academicYear)
      },
      mapper = { doc ->
        doc.toObject(
            StudentExamResult::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun publishStudentExamResult(
    actorRole: UserRole?,
    result: StudentExamResult,
    actorUid: String,
    assignedStudentUids: Set<String>,
  ): Result<String> {
    val scope =
      AcademyValidators.validateTeacherOperationalScope(
        actorRole = actorRole,
        actorUid = actorUid,
        targetStudentUid = result.studentUid,
        assignedStudentUids = assignedStudentUids,
      )
    if (scope is ValidationResult.Invalid) {
      return Result.failure(SecurityException(scope.messageEn))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.EXAM_RESULTS,
    ) { db ->
      val payload = FirestorePayloadMapper.examResultPayload(result)
      db.collection(FirestoreCollectionPaths.EXAM_RESULTS).add(payload).await().id
    }
  }

  override fun observeStudentCertificates(
    studentUid: String,
    requesterUid: String,
    requesterRole: UserRole?,
    assignedStudentUids: Set<String>,
  ): Flow<Result<List<AcademyCertificate>>> {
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
    return firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.CERTIFICATES,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.CERTIFICATES)
          .whereEqualTo("studentUid", studentUid)
      },
      mapper = { doc ->
        doc.toObject(
            AcademyCertificate::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )
  }

  override suspend fun issueCertificate(
    actorRole: UserRole?,
    certificate: AcademyCertificate,
  ): Result<String> {
    if (!isAdminRole(actorRole)) {
      return Result.failure(
        SecurityException("Only authorized administrators can issue certificates.")
      )
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.CERTIFICATES,
    ) { db ->
      val payload = FirestorePayloadMapper.certificatePayload(certificate)
      db.collection(FirestoreCollectionPaths.CERTIFICATES).add(payload).await().id
    }
  }
}

class FirestoreCommunityAndMessagingRepository(
  private val firebaseProvider: FirebaseClientProvider,
) : CommunityAndMessagingRepository {

  override fun observeNotices(academicYear: Int?): Flow<Result<List<NoticeAnnouncement>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.NOTICES,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.NOTICES)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(
            NoticeAnnouncement::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )

  override suspend fun publishNotice(
    actorRole: UserRole?,
    notice: NoticeAnnouncement,
  ): Result<String> {
    if (!isAdminRole(actorRole)) {
      return Result.failure(SecurityException("Only authorized admins can publish notices."))
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.NOTICES,
    ) { db ->
      val payload = FirestorePayloadMapper.noticePayload(notice)
      db.collection(FirestoreCollectionPaths.NOTICES).add(payload).await().id
    }
  }

  override fun observeNewsFeed(academicYear: Int?): Flow<Result<List<NewsFeedPost>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.NEWS_FEED_POSTS,
      queryBuilder = { db ->
        val base = db.collection(FirestoreCollectionPaths.NEWS_FEED_POSTS)
        if (academicYear != null) base.whereEqualTo("academicYear", academicYear) else base
      },
      mapper = { doc ->
        doc.toObject(
            NewsFeedPost::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )

  override suspend fun publishNewsFeedPost(
    actorRole: UserRole?,
    post: NewsFeedPost,
  ): Result<String> {
    if (!isTeacherOrAdmin(actorRole)) {
      return Result.failure(
        SecurityException("Only teachers or administrators can publish news feed posts.")
      )
    }
    return firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path = FirestoreCollectionPaths.NEWS_FEED_POSTS,
    ) { db ->
      val payload = FirestorePayloadMapper.newsFeedPostPayload(post)
      db.collection(FirestoreCollectionPaths.NEWS_FEED_POSTS).add(payload).await().id
    }
  }

  override suspend fun toggleFeedLike(postId: String, userUid: String): Result<Unit> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.UPDATE,
      path = "${FirestoreCollectionPaths.NEWS_FEED_POSTS}/$postId",
    ) { db ->
      val postRef = db.collection(FirestoreCollectionPaths.NEWS_FEED_POSTS).document(postId)
      db.runTransaction { tx ->
          val snap = tx.get(postRef)
          val likedBy =
            (snap.get("likedByUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
          val currentlyLiked = likedBy.contains(userUid)
          if (currentlyLiked) {
            tx.update(
              postRef,
              mapOf(
                "likedByUids" to FieldValue.arrayRemove(userUid),
                "likesCount" to (likedBy.size - 1).coerceAtLeast(0),
              ),
            )
          } else {
            tx.update(
              postRef,
              mapOf(
                "likedByUids" to FieldValue.arrayUnion(userUid),
                "likesCount" to (likedBy.size + 1),
              ),
            )
          }
        }
        .await()
      Unit
    }

  override fun observePostComments(postId: String): Flow<Result<List<FeedComment>>> =
    firebaseProvider.observeQuery(
      collectionPath =
        "${FirestoreCollectionPaths.NEWS_FEED_POSTS}/$postId/${FirestoreCollectionPaths.FEED_COMMENTS_SUBCOLLECTION}",
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.NEWS_FEED_POSTS)
          .document(postId)
          .collection(FirestoreCollectionPaths.FEED_COMMENTS_SUBCOLLECTION)
      },
      mapper = { doc ->
        doc.toObject(FeedComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )

  override suspend fun addFeedComment(comment: FeedComment): Result<String> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path =
        "${FirestoreCollectionPaths.NEWS_FEED_POSTS}/${comment.postId}/${FirestoreCollectionPaths.FEED_COMMENTS_SUBCOLLECTION}",
    ) { db ->
      val payload = FirestorePayloadMapper.feedCommentPayload(comment)
      db.collection(FirestoreCollectionPaths.NEWS_FEED_POSTS)
        .document(comment.postId)
        .collection(FirestoreCollectionPaths.FEED_COMMENTS_SUBCOLLECTION)
        .add(payload)
        .await()
        .id
    }

  override fun observeUserThreads(userUid: String): Flow<Result<List<ConversationThread>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.CONVERSATION_THREADS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.CONVERSATION_THREADS)
          .whereArrayContains("participantUids", userUid)
      },
      mapper = { doc ->
        doc.toObject(
            ConversationThread::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.copy(id = doc.id)
      },
    )

  override fun observeThreadMessages(threadId: String): Flow<Result<List<DirectMessage>>> =
    firebaseProvider.observeQuery(
      collectionPath =
        "${FirestoreCollectionPaths.CONVERSATION_THREADS}/$threadId/${FirestoreCollectionPaths.MESSAGES_SUBCOLLECTION}",
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.CONVERSATION_THREADS)
          .document(threadId)
          .collection(FirestoreCollectionPaths.MESSAGES_SUBCOLLECTION)
      },
      mapper = { doc ->
        doc.toObject(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )

  override suspend fun sendDirectMessage(message: DirectMessage): Result<String> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.CREATE,
      path =
        "${FirestoreCollectionPaths.CONVERSATION_THREADS}/${message.threadId}/${FirestoreCollectionPaths.MESSAGES_SUBCOLLECTION}",
    ) { db ->
      val payload = FirestorePayloadMapper.directMessagePayload(message)
      db.collection(FirestoreCollectionPaths.CONVERSATION_THREADS)
        .document(message.threadId)
        .collection(FirestoreCollectionPaths.MESSAGES_SUBCOLLECTION)
        .add(payload)
        .await()
        .id
    }

  override fun observeUserNotifications(recipientUid: String): Flow<Result<List<AppNotification>>> =
    firebaseProvider.observeQuery(
      collectionPath = FirestoreCollectionPaths.NOTIFICATIONS,
      queryBuilder = { db ->
        db.collection(FirestoreCollectionPaths.NOTIFICATIONS)
          .whereEqualTo("recipientUid", recipientUid)
      },
      mapper = { doc ->
        doc.toObject(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.copy(id = doc.id)
      },
    )

  override suspend fun markNotificationRead(notificationId: String): Result<Unit> =
    firebaseProvider.runValidatedWrite(
      operationType = OperationType.UPDATE,
      path = "${FirestoreCollectionPaths.NOTIFICATIONS}/$notificationId",
    ) { db ->
      db.collection(FirestoreCollectionPaths.NOTIFICATIONS)
        .document(notificationId)
        .update("isRead", true)
        .await()
      Unit
    }
}
