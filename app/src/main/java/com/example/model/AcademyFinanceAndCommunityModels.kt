package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import java.util.Locale

enum class PaymentMethod(
  val firestoreKey: String,
  val displayNameEn: String,
  val displayNameBn: String,
) {
  BKASH("bkash", "bKash", "বিকাশ"),
  NAGAD("nagad", "Nagad", "নগদ");

  companion object {
    fun fromKey(raw: String?): PaymentMethod? =
      entries.firstOrNull { it.firestoreKey == raw?.trim()?.lowercase(Locale.US) }
  }
}

enum class FeeVerificationStatus(
  val firestoreKey: String,
  val labelEn: String,
  val labelBn: String,
) {
  UNPAID("unpaid", "Unpaid", "বকেয়া"),
  SUBMITTED("submitted", "Submitted (Pending Verification)", "যাচাইয়ের অপেক্ষায়"),
  VERIFIED("verified", "Verified", "যাচাইকৃত ও পরিশোধিত"),
  REJECTED("rejected", "Rejected", "বাতিলকৃত");

  companion object {
    fun fromKey(raw: String?): FeeVerificationStatus? =
      entries.firstOrNull { it.firestoreKey == raw?.trim()?.lowercase(Locale.US) }
  }
}

@Keep
@IgnoreExtraProperties
data class MonthlyFeeInvoice(
  @DocumentId val id: String = "",
  val studentUid: String = "",
  val studentName: String = "",
  val courseId: String = "",
  val courseTitle: String = "",
  val billingMonth: Int = 1,
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val amountBdt: Int = 0,
  val status: String = FeeVerificationStatus.UNPAID.firestoreKey,
  val latestSubmissionId: String = "",
  val verifiedByAdminUid: String = "",
  val verifiedAt: Timestamp? = null,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  fun resolvedStatus(): FeeVerificationStatus =
    FeeVerificationStatus.fromKey(status) ?: FeeVerificationStatus.UNPAID
}

/**
 * Manual bKash / Nagad payment transaction submission.
 * Stores masked sender reference only (no sensitive PINs or full personal credentials).
 */
@Keep
@IgnoreExtraProperties
data class MobileBankingSubmission(
  @DocumentId val id: String = "",
  val invoiceId: String = "",
  val studentUid: String = "",
  val studentName: String = "",
  val paymentMethod: String = PaymentMethod.BKASH.firestoreKey,
  val transactionId: String = "",
  val senderLastFourDigits: String = "",
  val amountBdt: Int = 0,
  val billingMonth: Int = 1,
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val status: String = FeeVerificationStatus.SUBMITTED.firestoreKey,
  val reviewRemarks: String = "",
  val verifiedByAdminUid: String = "",
  val submittedAt: Timestamp? = null,
  val verifiedAt: Timestamp? = null,
) {
  fun resolvedMethod(): PaymentMethod? = PaymentMethod.fromKey(paymentMethod)

  fun resolvedStatus(): FeeVerificationStatus =
    FeeVerificationStatus.fromKey(status) ?: FeeVerificationStatus.SUBMITTED
}

@Keep
@IgnoreExtraProperties
data class NoticeAnnouncement(
  @DocumentId val id: String = "",
  val titleEn: String = "",
  val titleBn: String = "",
  val messageEn: String = "",
  val messageBn: String = "",
  val category: String = "Notices",
  val targetAudienceRole: String = "all",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val publishedByUid: String = "",
  @get:PropertyName("isPinned")
  @set:PropertyName("isPinned")
  var isPinned: Boolean = false,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NewsFeedPost(
  @DocumentId val id: String = "",
  val authorUid: String = "",
  val authorName: String = "",
  val authorRole: String = UserRole.FEMALE_TEACHER.firestoreKey,
  val titleEn: String = "",
  val titleBn: String = "",
  val bodyEn: String = "",
  val bodyBn: String = "",
  val category: String = "Academy Feed",
  val likesCount: Int = 0,
  val commentsCount: Int = 0,
  val likedByUids: List<String> = emptyList(),
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  @get:PropertyName("isPublished")
  @set:PropertyName("isPublished")
  var isPublished: Boolean = true,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FeedComment(
  @DocumentId val id: String = "",
  val postId: String = "",
  val authorUid: String = "",
  val authorName: String = "",
  val authorRole: String = UserRole.STUDENT.firestoreKey,
  val text: String = "",
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ConversationThread(
  @DocumentId val id: String = "",
  val participantUids: List<String> = emptyList(),
  val studentUid: String = "",
  val studentName: String = "",
  val teacherUid: String = "",
  val teacherName: String = "",
  val lastMessagePreview: String = "",
  val unreadCountForStudent: Int = 0,
  val unreadCountForTeacher: Int = 0,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
  @DocumentId val id: String = "",
  val threadId: String = "",
  val senderUid: String = "",
  val senderName: String = "",
  val senderRole: String = UserRole.STUDENT.firestoreKey,
  val body: String = "",
  @get:PropertyName("isRead")
  @set:PropertyName("isRead")
  var isRead: Boolean = false,
  val sentAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
  @DocumentId val id: String = "",
  val recipientUid: String = "",
  val category: String = "General",
  val titleEn: String = "",
  val titleBn: String = "",
  val bodyEn: String = "",
  val bodyBn: String = "",
  val deepLinkRoute: String = "",
  @get:PropertyName("isRead")
  @set:PropertyName("isRead")
  var isRead: Boolean = false,
  val createdAt: Timestamp? = null,
)
