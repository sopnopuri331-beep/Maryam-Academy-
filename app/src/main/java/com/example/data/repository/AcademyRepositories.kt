package com.example.data.repository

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
import com.example.model.HomeworkSubmissionStatus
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
import kotlinx.coroutines.flow.Flow

interface AcademicYearAndCatalogRepository {
  fun observeAcademicYears(): Flow<Result<List<AcademicYearRecord>>>

  fun observeCoursePrograms(academicYear: Int? = null): Flow<Result<List<QuranCourseProgram>>>

  suspend fun saveCourseProgram(
    actorRole: UserRole?,
    program: QuranCourseProgram,
  ): Result<String>
}

interface StudentAndTeacherDirectoryRepository {
  fun observeStudentProfile(
    studentUid: String,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
    assignedStudentUids: Set<String> = emptySet(),
  ): Flow<Result<StudentProfile?>>

  fun observeStudentsByBatch(
    batchId: String,
    academicYear: Int,
  ): Flow<Result<List<StudentProfile>>>

  fun observeTeacherAssignedStudents(
    teacherUid: String,
    assignedBatchIds: List<String>,
    academicYear: Int,
  ): Flow<Result<List<StudentProfile>>>

  suspend fun createStudentProfile(input: StudentRegistrationInput, uid: String): Result<Unit>

  fun observeFemaleTeachers(): Flow<Result<List<FemaleTeacherProfile>>>

  fun observeFemaleTeacherProfile(teacherUid: String): Flow<Result<FemaleTeacherProfile?>>

  suspend fun upsertFemaleTeacher(
    actorRole: UserRole?,
    teacherProfile: FemaleTeacherProfile,
  ): Result<Unit>

  suspend fun updateSelfUserProfile(
    actorProfile: UserProfile,
    requestedRole: UserRole,
    requestedIsActive: Boolean,
    newFullName: String,
    newPhone: String,
  ): Result<Unit>

  fun observeAdminRoles(): Flow<Result<List<AdminRoleProfile>>>

  suspend fun assignAdminRole(
    actorRole: UserRole?,
    adminProfile: AdminRoleProfile,
  ): Result<Unit>
}

interface AdmissionManagementRepository {
  fun observeApplicantAdmissions(applicantUid: String): Flow<Result<List<AdmissionApplication>>>

  fun observeAdmissionsForReview(
    actorRole: UserRole?,
    academicYear: Int? = null,
  ): Flow<Result<List<AdmissionApplication>>>

  suspend fun submitAdmission(application: AdmissionApplication): Result<String>

  suspend fun reviewAdmission(
    reviewerUid: String,
    reviewerRole: UserRole?,
    admissionId: String,
    decision: AdmissionStatus,
    remarks: String = "",
  ): Result<Unit>
}

interface ClassScheduleAndAttendanceRepository {
  fun observeSchedulesForBatch(
    batchId: String,
    academicYear: Int,
  ): Flow<Result<List<ClassScheduleRecord>>>

  fun observeTeacherSchedules(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<ClassScheduleRecord>>>

  suspend fun saveClassSchedule(
    actorRole: UserRole?,
    schedule: ClassScheduleRecord,
  ): Result<String>

  fun observeStudentAttendance(
    studentUid: String,
    academicYear: Int,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
    assignedStudentUids: Set<String> = emptySet(),
  ): Flow<Result<List<AttendanceRecord>>>

  fun observeAttendanceByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<AttendanceRecord>>>

  suspend fun recordAttendance(
    actorRole: UserRole?,
    record: AttendanceRecord,
    actorUid: String = record.teacherUid,
    assignedStudentUids: Set<String> = emptySet(),
  ): Result<String>
}

interface HomeworkAndQuranProgressRepository {
  fun observeHomeworkAssignments(
    courseId: String,
    academicYear: Int,
  ): Flow<Result<List<HomeworkAssignment>>>

  fun observeAssignmentsByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<HomeworkAssignment>>>

  suspend fun publishHomeworkAssignment(
    actorRole: UserRole?,
    assignment: HomeworkAssignment,
  ): Result<String>

  fun observeStudentSubmissions(
    assignmentId: String,
    studentUid: String,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
    assignedStudentUids: Set<String> = emptySet(),
  ): Flow<Result<List<HomeworkSubmission>>>

  fun observeSubmissionsForAssignment(
    assignmentId: String,
    actorRole: UserRole?,
  ): Flow<Result<List<HomeworkSubmission>>>

  suspend fun submitHomework(
    submission: HomeworkSubmission,
    requesterUid: String = submission.studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
  ): Result<String>

  suspend fun reviewHomeworkSubmission(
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
  ): Result<Unit>

  fun observeQuranProgress(
    studentUid: String,
    academicYear: Int,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
    assignedStudentUids: Set<String> = emptySet(),
  ): Flow<Result<List<QuranProgressRecord>>>

  fun observeQuranProgressByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<QuranProgressRecord>>>

  suspend fun logQuranProgress(
    actorRole: UserRole?,
    progress: QuranProgressRecord,
    actorUid: String = progress.teacherUid,
    assignedStudentUids: Set<String> = emptySet(),
  ): Result<String>
}

interface ExaminationAndCertificateRepository {
  fun observeExaminations(academicYear: Int): Flow<Result<List<ExaminationRecord>>>

  fun observeStudentResults(
    studentUid: String,
    academicYear: Int? = null,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
    assignedStudentUids: Set<String> = emptySet(),
  ): Flow<Result<List<StudentExamResult>>>

  fun observeExamResultsByTeacher(
    teacherUid: String,
    academicYear: Int,
  ): Flow<Result<List<StudentExamResult>>>

  suspend fun publishStudentExamResult(
    actorRole: UserRole?,
    result: StudentExamResult,
    actorUid: String = result.teacherUid,
    assignedStudentUids: Set<String> = emptySet(),
  ): Result<String>

  fun observeStudentCertificates(
    studentUid: String,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
    assignedStudentUids: Set<String> = emptySet(),
  ): Flow<Result<List<AcademyCertificate>>>

  suspend fun issueCertificate(
    actorRole: UserRole?,
    certificate: AcademyCertificate,
  ): Result<String>
}

interface FinanceAndPaymentRepository {
  fun observeStudentInvoices(
    studentUid: String,
    academicYear: Int? = null,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
  ): Flow<Result<List<MonthlyFeeInvoice>>>

  fun observePaymentSubmissionsForStudent(
    studentUid: String,
    academicYear: Int? = null,
    requesterUid: String = studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
  ): Flow<Result<List<MobileBankingSubmission>>>

  suspend fun submitMobileBankingPayment(
    submission: MobileBankingSubmission,
    requesterUid: String = submission.studentUid,
    requesterRole: UserRole? = UserRole.STUDENT,
  ): Result<String>

  suspend fun verifyPaymentSubmission(
    verifierUid: String,
    verifierRole: UserRole?,
    submissionId: String,
    invoiceId: String,
    decision: FeeVerificationStatus,
    remarks: String = "",
  ): Result<Unit>
}

interface CommunityAndMessagingRepository {
  fun observeNotices(academicYear: Int? = null): Flow<Result<List<NoticeAnnouncement>>>

  suspend fun publishNotice(
    actorRole: UserRole?,
    notice: NoticeAnnouncement,
  ): Result<String>

  fun observeNewsFeed(academicYear: Int? = null): Flow<Result<List<NewsFeedPost>>>

  suspend fun publishNewsFeedPost(
    actorRole: UserRole?,
    post: NewsFeedPost,
  ): Result<String>

  suspend fun toggleFeedLike(postId: String, userUid: String): Result<Unit>

  fun observePostComments(postId: String): Flow<Result<List<FeedComment>>>

  suspend fun addFeedComment(comment: FeedComment): Result<String>

  fun observeUserThreads(userUid: String): Flow<Result<List<ConversationThread>>>

  fun observeThreadMessages(threadId: String): Flow<Result<List<DirectMessage>>>

  suspend fun sendDirectMessage(message: DirectMessage): Result<String>

  fun observeUserNotifications(recipientUid: String): Flow<Result<List<AppNotification>>>

  suspend fun markNotificationRead(notificationId: String): Result<Unit>
}
