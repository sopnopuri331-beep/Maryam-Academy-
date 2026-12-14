package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceStatus
import com.example.model.ConversationThread
import com.example.model.HomeworkAssignment
import com.example.model.HomeworkSubmission
import com.example.model.HomeworkSubmissionStatus
import com.example.model.StudentProfile
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.PortalSectionStateBox
import com.example.ui.theme.AquaCyan
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrightGreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import com.example.ui.viewmodel.TeacherPortalUiState

@Composable
fun TeacherClassesAndAttendanceSection(
  uiState: TeacherPortalUiState,
  onSelectStudent: (StudentProfile) -> Unit,
  onSaveClassSchedule: (String, String, String, String, List<String>, String, String, String, String) -> Unit,
  onRecordAttendance: (String, String, String, String, String, String, AttendanceStatus, String) -> Unit,
) {
  val uriHandler = LocalUriHandler.current
  var courseId by remember { mutableStateOf("noorani_qaida") }
  var courseTitle by remember { mutableStateOf("Noorani Qaida & Makhraj") }
  var batchId by remember {
    mutableStateOf(uiState.authProfile?.assignedBatch?.ifBlank { "batch_morning" } ?: "batch_morning")
  }
  var daysCsv by remember { mutableStateOf("Sat, Mon, Wed") }
  var startTime by remember { mutableStateOf("4:00 PM") }
  var endTime by remember { mutableStateOf("4:45 PM") }
  var meetingUrl by remember { mutableStateOf("") }

  var attendanceDate by remember { mutableStateOf("${uiState.selectedAcademicYear}-05-10") }
  var attendanceStatus by remember { mutableStateOf(AttendanceStatus.PRESENT) }
  var attendanceNote by remember { mutableStateOf("") }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(SkyRoyalBlue, AquaCyan, BrightGreen),
  ) {
    Text(
      text = "Class Schedules & Meeting Links • ক্লাস রুটিন ও মিটিং লিংক",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["schedules"],
      isEmpty = uiState.schedules.isEmpty(),
      emptyTitleEn = "No schedules created for ${uiState.selectedAcademicYear} yet.",
      emptyTitleBn = "এখনও কোনো ক্লাস রুটিন তৈরি করা হয়নি।",
      accentColor = SkyRoyalBlue,
    )
    uiState.schedules.forEach { sched ->
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = SkyRoyalBlue.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, SkyRoyalBlue.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text(
            text = "${sched.courseTitle} • ${sched.batchName}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text = "${sched.daysOfWeek.joinToString(", ")} • ${sched.startTimeLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = SkyRoyalBlue,
          )
          if (sched.meetingUrl.startsWith("https://")) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
              modifier = Modifier.clickable { runCatching { uriHandler.openUri(sched.meetingUrl) } },
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Link, contentDescription = null, tint = BrightGreen)
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = sched.meetingUrl,
                style = MaterialTheme.typography.labelSmall,
                color = BrightGreen,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    OutlinedTextField(
      value = courseTitle,
      onValueChange = { courseTitle = it },
      label = { Text("Course Title") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SkyRoyalBlue),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = batchId,
        onValueChange = { batchId = it },
        label = { Text("Batch ID") },
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(AquaCyan),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = daysCsv,
        onValueChange = { daysCsv = it },
        label = { Text("Days (e.g. Sat, Mon)") },
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(BrightGreen),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = startTime,
        onValueChange = { startTime = it },
        label = { Text("Start Time") },
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(SkyRoyalBlue),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = endTime,
        onValueChange = { endTime = it },
        label = { Text("End Time") },
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(SkyRoyalBlue),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = meetingUrl,
      onValueChange = { meetingUrl = it },
      label = { Text("HTTPS Class Meeting Link (Zoom / Meet)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BrightGreen),
      modifier = Modifier.fillMaxWidth().testTag("teacher_meeting_link_input"),
    )
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Save Schedule & Meeting Link",
      onClick = {
        onSaveClassSchedule(
          courseId,
          courseTitle,
          batchId,
          batchId,
          daysCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
          startTime,
          endTime,
          "Zoom",
          meetingUrl,
        )
      },
      testTag = "teacher_save_schedule_button",
      gradientColors = listOf(SkyRoyalBlue, AquaCyan),
      modifier = Modifier.fillMaxWidth(),
    )
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("teacher_attendance_card"),
    borderColors = listOf(BrightGreen, SunsetOrange),
  ) {
    Text(
      text = "Student Attendance Management • উপস্থিতি সংরক্ষণ",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    AssignedStudentPickerRow(
      students = uiState.assignedStudents,
      selectedStudent = uiState.selectedStudent,
      onSelectStudent = onSelectStudent,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = attendanceDate,
      onValueChange = { attendanceDate = it },
      label = { Text("Date (YYYY-MM-DD)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BrightGreen),
      modifier = Modifier.fillMaxWidth().testTag("teacher_attendance_date_input"),
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      AttendanceStatus.entries.forEach { st ->
        val selected = attendanceStatus == st
        val color =
          when (st) {
            AttendanceStatus.PRESENT -> BrightGreen
            AttendanceStatus.ABSENT -> VibrantRed
            AttendanceStatus.LATE -> SunsetOrange
            AttendanceStatus.EXCUSED -> SkyRoyalBlue
          }
        Surface(
          shape = RoundedCornerShape(50),
          color = if (selected) color else PureWhite,
          border = BorderStroke(1.2.dp, color),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50))
              .clickable { attendanceStatus = st },
        ) {
          Text(
            text = "${st.labelEn} (${st.labelBn})",
            color = if (selected) PureWhite else color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = attendanceNote,
      onValueChange = { attendanceNote = it },
      label = { Text("Optional Note") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BrightGreen),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Record Attendance",
      onClick = {
        val target = uiState.selectedStudent
        onRecordAttendance(
          target?.uid.orEmpty(),
          target?.fullName.orEmpty(),
          uiState.schedules.firstOrNull()?.id.orEmpty(),
          target?.enrolledCourseId.orEmpty(),
          target?.batchId.orEmpty(),
          attendanceDate,
          attendanceStatus,
          attendanceNote,
        )
      },
      testTag = "teacher_record_attendance_button",
      gradientColors = listOf(BrightGreen, AquaCyan),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = false,
      errorMessage = uiState.sectionErrors["attendance"],
      isEmpty = uiState.attendanceLog.isEmpty(),
      emptyTitleEn = "No attendance logs recorded yet.",
      emptyTitleBn = "এখনও উপস্থিতি রেকর্ড নেই।",
      accentColor = BrightGreen,
    )
  }
}

@Composable
fun TeacherHomeworkAndAudioSection(
  uiState: TeacherPortalUiState,
  onCreateHomework: (String, String, String, String, String, String, Boolean, Int) -> Unit,
  onSelectAssignmentForReview: (HomeworkAssignment) -> Unit,
  onReviewAudioSubmission: (HomeworkSubmission, Int?, Int, String, String, HomeworkSubmissionStatus) -> Unit,
) {
  var hwTitleEn by remember { mutableStateOf("") }
  var hwTitleBn by remember { mutableStateOf("") }
  var hwInstructions by remember { mutableStateOf("") }
  var requiresAudio by remember { mutableStateOf(true) }
  var maxScoreText by remember { mutableStateOf("100") }

  var reviewScoreText by remember { mutableStateOf("90") }
  var reviewFeedbackEn by remember { mutableStateOf("") }
  var reviewFeedbackBn by remember { mutableStateOf("") }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(BlossomPink, ElectricViolet),
  ) {
    Text(
      text = "Create Homework Assignment • নতুন বাড়ির কাজ",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = hwTitleEn,
      onValueChange = { hwTitleEn = it },
      label = { Text("Title (English)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BlossomPink),
      modifier = Modifier.fillMaxWidth().testTag("teacher_hw_title_input"),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = hwTitleBn,
      onValueChange = { hwTitleBn = it },
      label = { Text("Title (Bengali)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(ElectricViolet),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = hwInstructions,
      onValueChange = { hwInstructions = it },
      label = { Text("Instructions & Surah Reference") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SkyRoyalBlue),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Requires Audio Recitation", style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
      Switch(
        checked = requiresAudio,
        onCheckedChange = { requiresAudio = it },
        colors = SwitchDefaults.colors(checkedTrackColor = BlossomPink),
      )
    }
    OutlinedTextField(
      value = maxScoreText,
      onValueChange = { maxScoreText = it.filter { c -> c.isDigit() } },
      label = { Text("Max Score") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BlossomPink),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Publish Homework",
      onClick = {
        onCreateHomework(
          "noorani_qaida",
          uiState.authProfile?.assignedBatch.orEmpty(),
          hwTitleEn,
          hwTitleBn,
          hwInstructions,
          hwInstructions,
          requiresAudio,
          maxScoreText.toIntOrNull() ?: 100,
        )
      },
      testTag = "teacher_publish_hw_button",
      gradientColors = listOf(BlossomPink, ElectricViolet),
      modifier = Modifier.fillMaxWidth(),
    )
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("teacher_audio_review_card"),
    borderColors = listOf(SunsetOrange, BlossomPink, AquaCyan),
  ) {
    Text(
      text = "Audio Recitation Review • অডিও তিলাওয়াত মূল্যায়ন",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["assignments"] ?: uiState.sectionErrors["submissions"],
      isEmpty = uiState.assignments.isEmpty(),
      emptyTitleEn = "No assignments published yet.",
      emptyTitleBn = "এখনও কোনো অ্যাসাইনমেন্ট প্রকাশ করা হয়নি।",
      accentColor = SunsetOrange,
    )
    uiState.assignments.forEach { hw ->
      val selected = uiState.selectedAssignment?.id == hw.id
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SunsetOrange.copy(alpha = 0.12f) else PureWhite,
        border = BorderStroke(1.2.dp, if (selected) SunsetOrange else BorderSoft),
        modifier = Modifier.fillMaxWidth().clickable { onSelectAssignmentForReview(hw) },
      ) {
        Text(
          text = "${hw.titleEn} (Max ${hw.maxScore})",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
          modifier = Modifier.padding(10.dp),
        )
      }
    }

    uiState.assignmentSubmissions.forEach { sub ->
      val maxScore = uiState.selectedAssignment?.maxScore ?: 100
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = SkyRoyalBlue.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, SkyRoyalBlue.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = "${sub.studentName} • ${sub.status}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          if (sub.writtenNote.isNotBlank()) {
            Text(text = sub.writtenNote, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
          }
          if (sub.audioDownloadUrl.isNotBlank()) {
            Text(
              text = "Audio URL: ${sub.audioDownloadUrl}",
              style = MaterialTheme.typography.labelSmall,
              color = SkyRoyalBlue,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = reviewScoreText,
              onValueChange = { reviewScoreText = it.filter { c -> c.isDigit() } },
              label = { Text("Score / $maxScore") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              shape = RoundedCornerShape(14.dp),
              colors = teacherFieldColors(BrightGreen),
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = reviewFeedbackEn,
              onValueChange = { reviewFeedbackEn = it },
              label = { Text("Feedback (EN)") },
              shape = RoundedCornerShape(14.dp),
              colors = teacherFieldColors(ElectricViolet),
              modifier = Modifier.weight(1.5f),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = reviewFeedbackBn,
            onValueChange = { reviewFeedbackBn = it },
            label = { Text("Feedback (Bengali)") },
            shape = RoundedCornerShape(14.dp),
            colors = teacherFieldColors(BlossomPink),
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ColorfulGradientButton(
              text = "Approve Score",
              onClick = {
                onReviewAudioSubmission(
                  sub,
                  reviewScoreText.toIntOrNull(),
                  maxScore,
                  reviewFeedbackEn,
                  reviewFeedbackBn,
                  HomeworkSubmissionStatus.REVIEWED,
                )
              },
              gradientColors = listOf(BrightGreen, AquaCyan),
              modifier = Modifier.weight(1f),
            )
            ColorfulGradientButton(
              text = "Resubmit",
              onClick = {
                onReviewAudioSubmission(
                  sub,
                  reviewScoreText.toIntOrNull(),
                  maxScore,
                  reviewFeedbackEn,
                  reviewFeedbackBn,
                  HomeworkSubmissionStatus.RESUBMIT_REQUESTED,
                )
              },
              gradientColors = listOf(SunsetOrange, VibrantRed),
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
fun TeacherQuranAndExamsSection(
  uiState: TeacherPortalUiState,
  onSelectStudent: (StudentProfile) -> Unit,
  onLogQuranProgress: (String, String, Int, Int, String, String, Int, Int, String, Int, String, String) -> Unit,
  onPublishExamResult: (String, String, String, String, String, String, Int, Int, String, String) -> Unit,
) {
  var juzText by remember { mutableStateOf("29") }
  var surahNoText by remember { mutableStateOf("67") }
  var surahNameEn by remember { mutableStateOf("Al-Mulk") }
  var surahNameBn by remember { mutableStateOf("সূরা আল-মুলক") }
  var ayahFromText by remember { mutableStateOf("1") }
  var ayahToText by remember { mutableStateOf("12") }
  var category by remember { mutableStateOf("Sabaq") }
  var rating by remember { mutableIntStateOf(5) }
  var tajweedEn by remember { mutableStateOf("") }
  var tajweedBn by remember { mutableStateOf("") }

  var examTitleEn by remember { mutableStateOf("Monthly Tajweed Oral Exam") }
  var examTitleBn by remember { mutableStateOf("মাসিক তাজবীদ মৌখিক পরীক্ষা") }
  var marksText by remember { mutableStateOf("88") }
  var totalMarksText by remember { mutableStateOf("100") }
  var examRemarksEn by remember { mutableStateOf("") }
  var examRemarksBn by remember { mutableStateOf("") }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("teacher_quran_progress_card"),
    borderColors = listOf(BrightGreen, ElectricViolet),
  ) {
    Text(
      text = "Update Quran Progress & Feedback • কুরআন অগ্রগতি",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    AssignedStudentPickerRow(uiState.assignedStudents, uiState.selectedStudent, onSelectStudent)
    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = juzText,
        onValueChange = { juzText = it.filter { c -> c.isDigit() } },
        label = { Text("Juz (1–30)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(BrightGreen),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = surahNoText,
        onValueChange = { surahNoText = it.filter { c -> c.isDigit() } },
        label = { Text("Surah (1–114)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(SkyRoyalBlue),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = surahNameEn,
        onValueChange = { surahNameEn = it },
        label = { Text("Surah (EN)") },
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(BrightGreen),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = surahNameBn,
        onValueChange = { surahNameBn = it },
        label = { Text("Surah (BN)") },
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(ElectricViolet),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = ayahFromText,
        onValueChange = { ayahFromText = it.filter { c -> c.isDigit() } },
        label = { Text("Ayah From") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(AquaCyan),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = ayahToText,
        onValueChange = { ayahToText = it.filter { c -> c.isDigit() } },
        label = { Text("Ayah To") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(AquaCyan),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("Sabaq", "Sabqi", "Manzil").forEach { cat ->
        val selected = category == cat
        Surface(
          shape = RoundedCornerShape(50),
          color = if (selected) ElectricViolet else PureWhite,
          border = BorderStroke(1.dp, ElectricViolet),
          modifier = Modifier.clickable { category = cat },
        ) {
          Text(
            text = cat,
            color = if (selected) PureWhite else ElectricViolet,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(6.dp))
      (1..5).forEach { r ->
        val selected = rating == r
        Surface(
          shape = RoundedCornerShape(50),
          color = if (selected) BrightGreen else PureWhite,
          border = BorderStroke(1.dp, BrightGreen),
          modifier = Modifier.clickable { rating = r },
        ) {
          Text(
            text = "$r★",
            color = if (selected) PureWhite else BrightGreen,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = tajweedEn,
      onValueChange = { tajweedEn = it },
      label = { Text("Student Feedback (English)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BrightGreen),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = tajweedBn,
      onValueChange = { tajweedBn = it },
      label = { Text("Student Feedback (Bengali)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BlossomPink),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Save Quran Progress & Feedback",
      onClick = {
        val target = uiState.selectedStudent
        onLogQuranProgress(
          target?.uid.orEmpty(),
          target?.enrolledCourseId.orEmpty(),
          juzText.toIntOrNull() ?: 1,
          surahNoText.toIntOrNull() ?: 1,
          surahNameEn,
          surahNameBn,
          ayahFromText.toIntOrNull() ?: 1,
          ayahToText.toIntOrNull() ?: 1,
          category,
          rating,
          tajweedEn,
          tajweedBn,
        )
      },
      testTag = "teacher_save_quran_progress_button",
      gradientColors = listOf(BrightGreen, ElectricViolet),
      modifier = Modifier.fillMaxWidth(),
    )
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("teacher_exam_marks_card"),
    borderColors = listOf(SunsetOrange, VibrantRed),
  ) {
    Text(
      text = "Examination Marks Submission • পরীক্ষার নম্বর প্রদান",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = examTitleEn,
      onValueChange = { examTitleEn = it },
      label = { Text("Exam Title (English)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SunsetOrange),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = examTitleBn,
      onValueChange = { examTitleBn = it },
      label = { Text("Exam Title (Bengali)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SunsetOrange),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = marksText,
        onValueChange = { marksText = it.filter { c -> c.isDigit() } },
        label = { Text("Marks Obtained") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(BrightGreen),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = totalMarksText,
        onValueChange = { totalMarksText = it.filter { c -> c.isDigit() } },
        label = { Text("Total Marks") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(SkyRoyalBlue),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = examRemarksEn,
      onValueChange = { examRemarksEn = it },
      label = { Text("Exam Remarks (EN)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SunsetOrange),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = examRemarksBn,
      onValueChange = { examRemarksBn = it },
      label = { Text("Exam Remarks (BN)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SunsetOrange),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Submit Examination Marks",
      onClick = {
        val target = uiState.selectedStudent
        onPublishExamResult(
          "exam_${uiState.selectedAcademicYear}_monthly",
          examTitleEn,
          examTitleBn,
          target?.uid.orEmpty(),
          target?.fullName.orEmpty(),
          target?.enrolledCourseId.orEmpty(),
          marksText.toIntOrNull() ?: 0,
          totalMarksText.toIntOrNull() ?: 100,
          examRemarksEn,
          examRemarksBn,
        )
      },
      testTag = "teacher_submit_marks_button",
      gradientColors = listOf(SunsetOrange, VibrantRed),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
fun TeacherCommunicationAndSettingsSection(
  uiState: TeacherPortalUiState,
  onPublishClassPost: (String, String, String, String, String) -> Unit,
  onSelectThread: (ConversationThread) -> Unit,
  onSendDirectMessage: (String) -> Unit,
  onMarkNotificationRead: (String) -> Unit,
  onUpdateTeacherSettings: (String, String) -> Unit,
) {
  var postTitleEn by remember { mutableStateOf("") }
  var postTitleBn by remember { mutableStateOf("") }
  var postBodyEn by remember { mutableStateOf("") }
  var postBodyBn by remember { mutableStateOf("") }
  var chatMessage by remember { mutableStateOf("") }
  var editFullName by remember(uiState.authProfile?.fullName) {
    mutableStateOf(uiState.authProfile?.fullName.orEmpty())
  }
  var editPhone by remember(uiState.authProfile?.phone) {
    mutableStateOf(uiState.authProfile?.phone.orEmpty())
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(BlossomPink, SkyRoyalBlue),
  ) {
    Text(
      text = "Class Notices & Feed Updates • ক্লাস ঘোষণা ও নোটিশ",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    PortalSectionStateBox(
      isLoading = false,
      errorMessage = uiState.sectionErrors["notices"] ?: uiState.sectionErrors["news_feed"],
      isEmpty = uiState.notices.isEmpty() && uiState.newsFeedPosts.isEmpty(),
      emptyTitleEn = "No notices or class posts yet.",
      emptyTitleBn = "এখনও কোনো নোটিশ বা ক্লাস ঘোষণা নেই।",
      accentColor = BlossomPink,
    )
    uiState.notices.take(3).forEach { notice ->
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "• ${notice.titleEn}: ${notice.messageEn}",
        style = MaterialTheme.typography.bodySmall,
        color = InkPrimary,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = postTitleEn,
      onValueChange = { postTitleEn = it },
      label = { Text("Announcement Title (EN)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BlossomPink),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = postTitleBn,
      onValueChange = { postTitleBn = it },
      label = { Text("Announcement Title (BN)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BlossomPink),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = postBodyEn,
      onValueChange = { postBodyEn = it },
      label = { Text("Message to Students (EN)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SkyRoyalBlue),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = postBodyBn,
      onValueChange = { postBodyBn = it },
      label = { Text("Message to Students (BN)") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(SkyRoyalBlue),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))
    ColorfulGradientButton(
      text = "Publish Class Announcement",
      onClick = {
        onPublishClassPost(postTitleEn, postTitleBn, postBodyEn, postBodyBn, "Class Update")
      },
      gradientColors = listOf(BlossomPink, ElectricViolet),
      modifier = Modifier.fillMaxWidth(),
    )
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(ElectricViolet, AquaCyan),
  ) {
    Text(
      text = "Student Messaging & Notifications • বার্তা ও অ্যালার্ট",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    PortalSectionStateBox(
      isLoading = false,
      errorMessage = uiState.sectionErrors["chat"] ?: uiState.sectionErrors["notifications"],
      isEmpty = uiState.threads.isEmpty() && uiState.notifications.isEmpty(),
      emptyTitleEn = "No student chat threads or notifications yet.",
      emptyTitleBn = "এখনও কোনো চ্যাট বা নোটিফিকেশন নেই।",
      accentColor = ElectricViolet,
    )
    uiState.threads.forEach { thread ->
      val selected = uiState.selectedThread?.id == thread.id
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ElectricViolet.copy(alpha = 0.1f) else PureWhite,
        border = BorderStroke(1.dp, if (selected) ElectricViolet else BorderSoft),
        modifier = Modifier.fillMaxWidth().clickable { onSelectThread(thread) },
      ) {
        Text(
          text = "${thread.studentName} • ${thread.lastMessagePreview}",
          style = MaterialTheme.typography.bodySmall,
          color = InkPrimary,
          modifier = Modifier.padding(10.dp),
        )
      }
    }
    if (uiState.selectedThread != null) {
      Spacer(modifier = Modifier.height(8.dp))
      uiState.selectedThreadMessages.takeLast(5).forEach { msg ->
        Text(
          text = "${msg.senderName}: ${msg.body}",
          style = MaterialTheme.typography.bodySmall,
          color = InkSecondary,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      OutlinedTextField(
        value = chatMessage,
        onValueChange = { chatMessage = it },
        label = { Text("Reply to student...") },
        shape = RoundedCornerShape(14.dp),
        colors = teacherFieldColors(ElectricViolet),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(6.dp))
      ColorfulGradientButton(
        text = "Send Reply",
        onClick = {
          onSendDirectMessage(chatMessage)
          chatMessage = ""
        },
        gradientColors = listOf(ElectricViolet, SkyRoyalBlue),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    uiState.notifications.take(4).forEach { notif ->
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = AquaCyan.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, AquaCyan.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().clickable { onMarkNotificationRead(notif.id) },
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text(
            text = "${notif.titleEn} ${if (!notif.isRead) "(Unread)" else ""}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(text = notif.bodyEn, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
      }
    }
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("teacher_settings_card"),
    borderColors = listOf(BrightGreen, AquaCyan),
  ) {
    Text(
      text = "Teacher Profile Settings • শিক্ষিকা প্রোফাইল সেটিংস",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Text(
      text = "Role (${uiState.authProfile?.resolvedRole()?.displayName ?: "Female Teacher"}) and activation status are locked by academy security policy.",
      style = MaterialTheme.typography.bodySmall,
      color = InkSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = editFullName,
      onValueChange = { editFullName = it },
      label = { Text("Display Full Name") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(BrightGreen),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
      value = editPhone,
      onValueChange = { editPhone = it },
      label = { Text("Contact Phone") },
      shape = RoundedCornerShape(14.dp),
      colors = teacherFieldColors(AquaCyan),
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Update Contact Settings",
      onClick = { onUpdateTeacherSettings(editFullName, editPhone) },
      testTag = "teacher_save_settings_button",
      gradientColors = listOf(BrightGreen, AquaCyan),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun AssignedStudentPickerRow(
  students: List<StudentProfile>,
  selectedStudent: StudentProfile?,
  onSelectStudent: (StudentProfile) -> Unit,
) {
  if (students.isEmpty()) {
    Text(
      text = "No assigned students available to select.",
      fontFamily = BengaliFontFamily,
      fontSize = 12.sp,
      color = VibrantRed,
    )
    return
  }
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    students.forEach { st ->
      val isSelected = selectedStudent?.uid == st.uid
      Surface(
        shape = RoundedCornerShape(50),
        color = if (isSelected) SkyRoyalBlue else PureWhite,
        border = BorderStroke(1.2.dp, if (isSelected) SkyRoyalBlue else BorderSoft),
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable { onSelectStudent(st) },
      ) {
        Text(
          text = st.fullName,
          color = if (isSelected) PureWhite else InkPrimary,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun teacherFieldColors(focusedColor: Color) =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = focusedColor,
    unfocusedBorderColor = BorderSoft,
    focusedContainerColor = PureWhite,
    unfocusedContainerColor = PureWhite,
  )
