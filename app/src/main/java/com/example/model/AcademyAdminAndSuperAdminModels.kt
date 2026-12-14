package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import java.util.Locale

enum class AdminPermission(
  val key: String,
  val labelEn: String,
  val labelBn: String,
) {
  MANAGE_STUDENTS("manage_students", "Students", "শিক্ষার্থী"),
  MANAGE_TEACHERS("manage_teachers", "Female Teachers", "মহিলা শিক্ষিকা"),
  MANAGE_ADMISSIONS("manage_admissions", "Admissions", "ভর্তি ব্যবস্থাপনা"),
  MANAGE_COURSES_BATCHES("manage_courses_batches", "Courses & Batches", "কোর্স ও ব্যাচ"),
  MANAGE_ACADEMICS("manage_academics", "Attendance & Academics", "হাজিরা ও পাঠদান"),
  MANAGE_FINANCE("manage_finance", "Fees & Payments", "ফি ও পেমেন্ট"),
  MANAGE_EXAMS_CERTIFICATES("manage_exams_certificates", "Exams & Certificates", "পরীক্ষা ও সনদ"),
  MANAGE_COMMUNICATION("manage_communication", "Notices & Moderation", "নোটিশ ও বার্তা"),
  VIEW_AUDIT_LOGS("view_audit_logs", "Audit Logs", "অডিট লগ");

  companion object {
    val defaultAdminPermissions: List<String> =
      listOf(
        MANAGE_STUDENTS.key,
        MANAGE_TEACHERS.key,
        MANAGE_ADMISSIONS.key,
        MANAGE_COURSES_BATCHES.key,
        MANAGE_ACADEMICS.key,
        MANAGE_FINANCE.key,
        MANAGE_EXAMS_CERTIFICATES.key,
        MANAGE_COMMUNICATION.key,
      )

    fun fromKey(raw: String?): AdminPermission? =
      entries.firstOrNull { it.key == raw?.trim()?.lowercase(Locale.US) }
  }
}

enum class AdminAccountStatus(
  val firestoreKey: String,
  val labelEn: String,
  val labelBn: String,
) {
  ACTIVE("active", "Active", "সক্রিয়"),
  SUSPENDED("suspended", "Suspended", "সাময়িক স্থগিত"),
  DEACTIVATED("deactivated", "Deactivated", "নিষ্ক্রিয়");

  companion object {
    fun fromKey(raw: String?): AdminAccountStatus? =
      entries.firstOrNull { it.firestoreKey == raw?.trim()?.lowercase(Locale.US) }
  }
}

@Keep
@IgnoreExtraProperties
data class CourseBatchRecord(
  @DocumentId val id: String = "",
  val batchCode: String = "",
  val batchName: String = "",
  val batchNameBn: String = "",
  val courseId: String = "",
  val courseTitle: String = "",
  val teacherUid: String = "",
  val teacherName: String = "",
  val scheduleSummary: String = "",
  val meetingUrl: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val maxCapacity: Int = 30,
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = true,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AcademySettingsRecord(
  @DocumentId val id: String = "global_settings",
  val academyNameEn: String = "MARYAM ADORSO ACADEMY",
  val academyNameBn: String = "মরিয়ম আদর্শ একাডেমি",
  val activeAcademicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val enabledAcademicYears: List<Int> = AcademicYearCatalog.supportedYears,
  val bkashMerchantNumber: String = "",
  val nagadMerchantNumber: String = "",
  val paymentInstructionsEn: String =
    "Send monthly fee via bKash or Nagad and submit Transaction ID for manual admin verification.",
  val paymentInstructionsBn: String =
    "বিকাশ বা নগদ নম্বরে মাসিক ফি পাঠিয়ে যাচাইয়ের জন্য ট্রানজেকশন আইডি জমা দিন।",
  @get:PropertyName("femaleOnlyPolicyEnforced")
  @set:PropertyName("femaleOnlyPolicyEnforced")
  var femaleOnlyPolicyEnforced: Boolean = true,
  @get:PropertyName("admissionsOpen")
  @set:PropertyName("admissionsOpen")
  var admissionsOpen: Boolean = true,
  @get:PropertyName("superAdminLockEnabled")
  @set:PropertyName("superAdminLockEnabled")
  var superAdminLockEnabled: Boolean = true,
  val updatedByUid: String = "",
  val updatedAt: Timestamp? = null,
)

enum class AuditSeverity(
  val key: String,
  val labelEn: String,
  val labelBn: String,
) {
  INFO("info", "Info", "তথ্য"),
  WARNING("warning", "Warning", "সতর্কতা"),
  SECURITY("security", "Security Event", "নিরাপত্তা ইভেন্ট");

  companion object {
    fun fromKey(raw: String?): AuditSeverity =
      entries.firstOrNull { it.key == raw?.trim()?.lowercase(Locale.US) } ?: INFO
  }
}

@Keep
@IgnoreExtraProperties
data class AuditLogRecord(
  @DocumentId val id: String = "",
  val actorUid: String = "",
  val actorName: String = "",
  val actorRole: String = "",
  val actionType: String = "",
  val targetCollection: String = "",
  val targetDocumentId: String = "",
  val summaryEn: String = "",
  val summaryBn: String = "",
  val severity: String = AuditSeverity.INFO.key,
  @get:PropertyName("isSecurityEvent")
  @set:PropertyName("isSecurityEvent")
  var isSecurityEvent: Boolean = false,
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val createdAt: Timestamp? = null,
) {
  fun resolvedSeverity(): AuditSeverity = AuditSeverity.fromKey(severity)
}
