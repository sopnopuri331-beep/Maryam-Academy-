package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import java.util.Locale

object AcademicYearCatalog {
  const val MIN_ACADEMIC_YEAR = 2026
  const val MAX_ACADEMIC_YEAR = 2050

  val supportedYears: List<Int> = (MIN_ACADEMIC_YEAR..MAX_ACADEMIC_YEAR).toList()

  fun isSupportedYear(year: Int): Boolean = year in MIN_ACADEMIC_YEAR..MAX_ACADEMIC_YEAR

  fun toBengaliDigits(number: Int): String {
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return number.toString().map { ch ->
      if (ch in '0'..'9') bengaliDigits[ch - '0'] else ch
    }.joinToString("")
  }

  fun buildDefaultYearRecords(activeYear: Int = MIN_ACADEMIC_YEAR): List<AcademicYearRecord> =
    supportedYears.map { year ->
      val isArchived = year < activeYear
      AcademicYearRecord(
        id = year.toString(),
        year = year,
        labelEn = "Academic Year $year",
        labelBn = "শিক্ষাবর্ষ ${toBengaliDigits(year)}",
        isActive = year == activeYear,
        isArchived = isArchived,
      )
    }
}

object GenderPolicy {
  const val FEMALE_KEY = "female"

  fun normalize(raw: String?): String = raw?.trim()?.lowercase(Locale.US).orEmpty()

  fun isFemale(raw: String?): Boolean {
    return when (normalize(raw)) {
      "female", "girl", "woman", "sister", "মহিলা", "ছাত্রী", "বালিকা" -> true
      else -> false
    }
  }
}

@Keep
@IgnoreExtraProperties
data class AcademicYearRecord(
  @DocumentId val id: String = "",
  val year: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val labelEn: String = "",
  val labelBn: String = "",
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = false,
  @get:PropertyName("isArchived")
  @set:PropertyName("isArchived")
  var isArchived: Boolean = false,
  val createdAt: Timestamp? = null,
)

enum class CourseTrackType(
  val firestoreKey: String,
  val titleEn: String,
  val titleBn: String,
) {
  NOORANI_QAIDA(
    firestoreKey = "noorani_qaida",
    titleEn = "Noorani Qaida",
    titleBn = "নূরানী কায়দা",
  ),
  QURAN_READING(
    firestoreKey = "quran_reading",
    titleEn = "Quran Reading",
    titleBn = "নাযেরা কুরআন শিক্ষা",
  ),
  QURAN_WITH_TAJWEED(
    firestoreKey = "quran_with_tajweed",
    titleEn = "Quran with Tajweed",
    titleBn = "তাজবীদসহ কুরআন শিক্ষা",
  ),
  MAKHARIJ(
    firestoreKey = "makharij",
    titleEn = "Makharij",
    titleBn = "মাখরাজ ও হরফ উচ্চারণ",
  ),
  ADVANCED_RECITATION(
    firestoreKey = "advanced_recitation",
    titleEn = "Advanced Recitation",
    titleBn = "উচ্চতর তিলাওয়াত ও তারতীল",
  );

  companion object {
    fun fromKey(raw: String?): CourseTrackType? {
      val normalized = raw?.trim()?.lowercase(Locale.US) ?: return null
      return entries.firstOrNull { it.firestoreKey == normalized || it.name.lowercase(Locale.US) == normalized }
    }
  }
}

@Keep
@IgnoreExtraProperties
data class QuranCourseProgram(
  @DocumentId val id: String = "",
  val trackKey: String = CourseTrackType.NOORANI_QAIDA.firestoreKey,
  val titleEn: String = "",
  val titleBn: String = "",
  val descriptionEn: String = "",
  val descriptionBn: String = "",
  val levelLabelEn: String = "",
  val levelLabelBn: String = "",
  val durationMonths: Int = 6,
  val monthlyFeeBdt: Int = 800,
  val defaultScheduleText: String = "",
  val assignedTeacherUid: String = "",
  val assignedTeacherName: String = "",
  val syllabusTopics: List<String> = emptyList(),
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = true,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  fun resolvedTrack(): CourseTrackType? = CourseTrackType.fromKey(trackKey)
}

/**
 * Female student profile stored in Cloud Firestore (no passwords or unnecessary sensitive PII).
 */
@Keep
@IgnoreExtraProperties
data class StudentProfile(
  @DocumentId val uid: String = "",
  val studentCode: String = "",
  val fullName: String = "",
  val fullNameBn: String = "",
  val email: String = "",
  val phone: String = "",
  val guardianName: String = "",
  val gender: String = GenderPolicy.FEMALE_KEY,
  val age: Int = 0,
  val enrolledCourseId: String = "",
  val enrolledCourseTitle: String = "",
  val batchId: String = "",
  val batchName: String = "",
  val enrollmentAcademicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val role: String = UserRole.STUDENT.firestoreKey,
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = true,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

data class StudentRegistrationInput(
  val fullName: String,
  val fullNameBn: String = "",
  val email: String,
  val phone: String,
  val guardianName: String,
  val gender: String = GenderPolicy.FEMALE_KEY,
  val age: Int,
  val desiredCourseId: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
)

/**
 * Female teacher (Ustadha) profile stored in Cloud Firestore.
 */
@Keep
@IgnoreExtraProperties
data class FemaleTeacherProfile(
  @DocumentId val uid: String = "",
  val teacherCode: String = "",
  val fullName: String = "",
  val fullNameBn: String = "",
  val email: String = "",
  val phone: String = "",
  val gender: String = GenderPolicy.FEMALE_KEY,
  val qualificationEn: String = "",
  val qualificationBn: String = "",
  val specializationTracks: List<String> = emptyList(),
  val assignedBatchIds: List<String> = emptyList(),
  val role: String = UserRole.FEMALE_TEACHER.firestoreKey,
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = true,
  val joinedAcademicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

/**
 * Admin and Super Admin role record. Only elevated administrators can provision these roles.
 */
@Keep
@IgnoreExtraProperties
data class AdminRoleProfile(
  @DocumentId val uid: String = "",
  val fullName: String = "",
  val fullNameBn: String = "",
  val email: String = "",
  val role: String = UserRole.ADMIN.firestoreKey,
  val permissionsScope: List<String> = emptyList(),
  val accountStatus: String = AdminAccountStatus.ACTIVE.firestoreKey,
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = true,
  val assignedByUid: String = "",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  fun resolvedAdminRole(): UserRole? {
    val parsed = UserRole.fromFirestoreValue(role)
    return if (parsed == UserRole.ADMIN || parsed == UserRole.SUPER_ADMIN) parsed else null
  }

  fun resolvedAccountStatus(): AdminAccountStatus =
    AdminAccountStatus.fromKey(accountStatus)
      ?: if (isActive) AdminAccountStatus.ACTIVE else AdminAccountStatus.DEACTIVATED
}

enum class AdmissionStatus(
  val firestoreKey: String,
  val labelEn: String,
  val labelBn: String,
) {
  DRAFT("draft", "Draft", "খসড়া"),
  SUBMITTED("submitted", "Submitted", "জমাকৃত"),
  UNDER_REVIEW("under_review", "Under Review", "পর্যালোচনাধীন"),
  APPROVED("approved", "Approved", "অনুমোদিত"),
  REJECTED("rejected", "Rejected", "বাতিলকৃত");

  fun allowedNextStatuses(): Set<AdmissionStatus> =
    when (this) {
      DRAFT -> setOf(SUBMITTED)
      SUBMITTED -> setOf(UNDER_REVIEW, APPROVED, REJECTED)
      UNDER_REVIEW -> setOf(APPROVED, REJECTED)
      APPROVED, REJECTED -> emptySet()
    }

  fun canTransitionTo(next: AdmissionStatus): Boolean = next in allowedNextStatuses()

  companion object {
    val PENDING: AdmissionStatus
      get() = SUBMITTED

    fun fromKey(raw: String?): AdmissionStatus? =
      when (raw?.trim()?.lowercase(Locale.US)) {
        "draft" -> DRAFT
        "pending", "submitted" -> SUBMITTED
        "under_review", "underreview" -> UNDER_REVIEW
        "approved" -> APPROVED
        "rejected" -> REJECTED
        else -> null
      }
  }
}

@Keep
@IgnoreExtraProperties
data class AdmissionHistoryEntry(
  val status: String = AdmissionStatus.SUBMITTED.firestoreKey,
  val note: String = "",
  val actorUid: String = "",
  val actorRole: String = "",
  val timestampLabel: String = "",
)

@Keep
@IgnoreExtraProperties
data class AdmissionApplication(
  @DocumentId val id: String = "",
  val applicationNumber: String = "",
  val submittedByUid: String = "",
  val studentName: String = "",
  val studentNameBn: String = "",
  val fatherName: String = "",
  val dateOfBirth: String = "",
  val studentAge: Int = 0,
  val gender: String = GenderPolicy.FEMALE_KEY,
  val permanentAddress: String = "",
  val presentAddress: String = "",
  val guardianName: String = "",
  val guardianPhone: String = "",
  val phone: String = "",
  val email: String = "",
  val courseId: String = "",
  val courseTitle: String = "",
  val preferredBatchTiming: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val consentAccepted: Boolean = false,
  val status: String = AdmissionStatus.SUBMITTED.firestoreKey,
  val reviewRemarks: String = "",
  val reviewedByUid: String = "",
  val reviewedAt: Timestamp? = null,
  val generatedRegistrationNumber: String = "",
  val generatedStudentId: String = "",
  val assignedTeacherName: String = "",
  val assignedClassSchedule: String = "",
  val historyEntries: List<AdmissionHistoryEntry> = emptyList(),
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
) {
  fun resolvedStatus(): AdmissionStatus = AdmissionStatus.fromKey(status) ?: AdmissionStatus.SUBMITTED
}

data class StudentEnrollmentActivationResult(
  val applicationId: String,
  val applicationNumber: String,
  val registrationNumber: String,
  val studentId: String,
  val approvedCourseTitle: String,
  val assignedTeacherName: String,
  val assignedClassSchedule: String,
  val accountSetupSummaryEn: String,
  val accountSetupSummaryBn: String,
)

