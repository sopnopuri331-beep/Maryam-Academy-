package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class ClassScheduleRecord(
  @DocumentId val id: String = "",
  val courseId: String = "",
  val courseTitle: String = "",
  val batchId: String = "",
  val batchName: String = "",
  val teacherUid: String = "",
  val teacherName: String = "",
  val daysOfWeek: List<String> = emptyList(),
  val startTimeLabel: String = "",
  val endTimeLabel: String = "",
  val timezone: String = "Asia/Dhaka",
  val meetingPlatform: String = "Zoom",
  val meetingUrl: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  @get:PropertyName("isActive")
  @set:PropertyName("isActive")
  var isActive: Boolean = true,
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

enum class AttendanceStatus(
  val firestoreKey: String,
  val labelEn: String,
  val labelBn: String,
) {
  PRESENT("present", "Present", "উপস্থিত"),
  ABSENT("absent", "Absent", "অনুপস্থিত"),
  LATE("late", "Late", "বিলম্বিত"),
  EXCUSED("excused", "Excused", "ছুটিপ্রাপ্ত");

  companion object {
    fun fromKey(raw: String?): AttendanceStatus? =
      entries.firstOrNull { it.firestoreKey == raw?.trim()?.lowercase(Locale.US) }
  }
}

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
  @DocumentId val id: String = "",
  val scheduleId: String = "",
  val courseId: String = "",
  val batchId: String = "",
  val studentUid: String = "",
  val studentName: String = "",
  val teacherUid: String = "",
  val dateKey: String = "",
  val status: String = AttendanceStatus.PRESENT.firestoreKey,
  val note: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val recordedAt: Timestamp? = null,
) {
  fun resolvedStatus(): AttendanceStatus = AttendanceStatus.fromKey(status) ?: AttendanceStatus.PRESENT
}

@Keep
@IgnoreExtraProperties
data class HomeworkAssignment(
  @DocumentId val id: String = "",
  val courseId: String = "",
  val batchId: String = "",
  val teacherUid: String = "",
  val teacherName: String = "",
  val titleEn: String = "",
  val titleBn: String = "",
  val instructionsEn: String = "",
  val instructionsBn: String = "",
  val requiresAudioRecitation: Boolean = true,
  val maxScore: Int = 100,
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val dueAt: Timestamp? = null,
  val createdAt: Timestamp? = null,
)

enum class HomeworkSubmissionStatus(
  val firestoreKey: String,
  val labelEn: String,
  val labelBn: String,
) {
  SUBMITTED("submitted", "Submitted", "জমা দেওয়া হয়েছে"),
  REVIEWED("reviewed", "Reviewed", "মূল্যায়িত"),
  RESUBMIT_REQUESTED("resubmit_requested", "Resubmit Requested", "পুনরায় জমার অনুরোধ");

  companion object {
    fun fromKey(raw: String?): HomeworkSubmissionStatus? =
      entries.firstOrNull { it.firestoreKey == raw?.trim()?.lowercase(Locale.US) }
  }
}

@Keep
@IgnoreExtraProperties
data class HomeworkSubmission(
  @DocumentId val id: String = "",
  val assignmentId: String = "",
  val studentUid: String = "",
  val studentName: String = "",
  val writtenNote: String = "",
  val audioDownloadUrl: String = "",
  val audioDurationSeconds: Int = 0,
  val status: String = HomeworkSubmissionStatus.SUBMITTED.firestoreKey,
  val score: Int? = null,
  val teacherFeedbackEn: String = "",
  val teacherFeedbackBn: String = "",
  val reviewedByTeacherUid: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val submittedAt: Timestamp? = null,
  val reviewedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuranProgressRecord(
  @DocumentId val id: String = "",
  val studentUid: String = "",
  val teacherUid: String = "",
  val courseId: String = "",
  val juzNumber: Int = 1,
  val surahNumber: Int = 1,
  val surahNameEn: String = "",
  val surahNameBn: String = "",
  val ayahFrom: Int = 1,
  val ayahTo: Int = 1,
  val lessonCategory: String = "Sabaq",
  val fluencyRating: Int = 5,
  val tajweedNotesEn: String = "",
  val tajweedNotesBn: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val recordedAt: Timestamp? = null,
)

enum class ExamGrade(
  val gradeCode: String,
  val titleEn: String,
  val titleBn: String,
) {
  MUMTAZ("A+", "Mumtaz", "মুমতায (অসাধারণ)"),
  JAYYID_JIDDAN("A", "Jayyid Jiddan", "জাইয়্যিদ জিদ্দান (অতি উত্তম)"),
  JAYYID("B+", "Jayyid", "জাইয়্যিদ (উত্তম)"),
  MAQBOOL("B", "Maqbool", "মাকবুল (সন্তোষজনক)"),
  NEEDS_PRACTICE("C", "Needs Practice", "আরও অনুশীলন প্রয়োজন");

  companion object {
    fun fromPercentage(percent: Double): ExamGrade =
      when {
        percent >= 90.0 -> MUMTAZ
        percent >= 80.0 -> JAYYID_JIDDAN
        percent >= 70.0 -> JAYYID
        percent >= 55.0 -> MAQBOOL
        else -> NEEDS_PRACTICE
      }
  }
}

@Keep
@IgnoreExtraProperties
data class ExaminationRecord(
  @DocumentId val id: String = "",
  val titleEn: String = "",
  val titleBn: String = "",
  val courseId: String = "",
  val batchId: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val totalMarks: Int = 100,
  val passMarks: Int = 50,
  val examType: String = "Oral & Tajweed",
  val scheduledAt: Timestamp? = null,
  val isPublished: Boolean = false,
  val createdByUid: String = "",
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudentExamResult(
  @DocumentId val id: String = "",
  val examId: String = "",
  val examTitleEn: String = "",
  val examTitleBn: String = "",
  val studentUid: String = "",
  val studentName: String = "",
  val courseId: String = "",
  val teacherUid: String = "",
  val marksObtained: Int = 0,
  val totalMarks: Int = 100,
  val gradeLabelEn: String = ExamGrade.MAQBOOL.titleEn,
  val gradeLabelBn: String = ExamGrade.MAQBOOL.titleBn,
  val remarksEn: String = "",
  val remarksBn: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val publishedAt: Timestamp? = null,
) {
  fun percentage(): Double =
    if (totalMarks <= 0) 0.0 else (marksObtained.toDouble() / totalMarks.toDouble()) * 100.0
}

@Keep
@IgnoreExtraProperties
data class AcademyCertificate(
  @DocumentId val id: String = "",
  val certificateNumber: String = "",
  val verificationCode: String = "",
  val studentUid: String = "",
  val studentNameEn: String = "",
  val studentNameBn: String = "",
  val courseId: String = "",
  val courseTitleEn: String = "",
  val courseTitleBn: String = "",
  val finalGradeEn: String = "",
  val finalGradeBn: String = "",
  val academicYear: Int = AcademicYearCatalog.MIN_ACADEMIC_YEAR,
  val issuedByAdminUid: String = "",
  val issuedAt: Timestamp? = null,
  val isRevoked: Boolean = false,
)
