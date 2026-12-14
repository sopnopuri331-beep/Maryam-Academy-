package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceStatus
import com.example.model.HomeworkSubmissionStatus
import com.example.model.UserRole
import com.example.ui.components.AcademyTopHeader
import com.example.ui.components.AcademicYearSelectorRow
import com.example.ui.components.BarChartEntry
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.IslamicFloralBackdrop
import com.example.ui.components.MultiMetricBarChart
import com.example.ui.components.PortalFeedbackBannerCard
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
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import com.example.ui.viewmodel.TeacherPortalUiState
import kotlin.math.roundToInt

@Composable
fun TeacherPortalScreen(
  uiState: TeacherPortalUiState,
  onSelectAcademicYear: (Int) -> Unit,
  onSelectStudent: (com.example.model.StudentProfile) -> Unit,
  onSaveClassSchedule: (String, String, String, String, List<String>, String, String, String, String) -> Unit,
  onRecordAttendance: (String, String, String, String, String, String, AttendanceStatus, String) -> Unit,
  onCreateHomework: (String, String, String, String, String, String, Boolean, Int) -> Unit,
  onSelectAssignmentForReview: (com.example.model.HomeworkAssignment) -> Unit,
  onReviewAudioSubmission: (com.example.model.HomeworkSubmission, Int?, Int, String, String, HomeworkSubmissionStatus) -> Unit,
  onLogQuranProgress: (String, String, Int, Int, String, String, Int, Int, String, Int, String, String) -> Unit,
  onPublishExamResult: (String, String, String, String, String, String, Int, Int, String, String) -> Unit,
  onPublishClassPost: (String, String, String, String, String) -> Unit,
  onSelectThread: (com.example.model.ConversationThread) -> Unit,
  onSendDirectMessage: (String) -> Unit,
  onMarkNotificationRead: (String) -> Unit,
  onUpdateTeacherSettings: (String, String) -> Unit,
  onDismissBanner: () -> Unit,
  onOpenLogin: () -> Unit,
  onBackClick: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs =
    listOf(
      "Overview" to "সংক্ষিপ্ত",
      "Classes & Attend" to "ক্লাস ও হাজিরা",
      "Homework & Audio" to "কাজ ও অডিও",
      "Quran & Exams" to "কুরআন ও পরীক্ষা",
      "Comm & Settings" to "বার্তা ও সেটিংস",
    )

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Female Teacher Portal",
        subtitle = "মহিলা শিক্ষিকা ড্যাশবোর্ড • Ustadha Console",
        onBackClick = onBackClick,
        unreadNotificationCount = uiState.notifications.count { !it.isRead },
        gradientColors = listOf(ElectricViolet, BlossomPink, SkyRoyalBlue),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (!uiState.isAuthorizedTeacher) {
          FloralBorderCard(
            modifier = Modifier.fillMaxWidth().testTag("teacher_portal_access_denied"),
            borderColors = listOf(VibrantRed, SunsetOrange),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Lock, contentDescription = null, tint = VibrantRed)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Female Teacher Authorization Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = VibrantRed,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text =
                uiState.authDeniedReason
                  ?: "Sign in with an approved Female Teacher account to manage assigned students.",
              style = MaterialTheme.typography.bodyMedium,
              color = InkPrimary,
            )
            Text(
              text = "শুধুমাত্র অনুমোদিত মহিলা শিক্ষিকা অ্যাকাউন্ট থেকে এই পোর্টাল ব্যবহার করা যাবে।",
              fontFamily = BengaliFontFamily,
              fontSize = 12.sp,
              color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ColorfulGradientButton(
              text = "Open Staff / Teacher Login",
              onClick = onOpenLogin,
              testTag = "teacher_portal_login_button",
              gradientColors = listOf(ElectricViolet, BlossomPink),
              modifier = Modifier.fillMaxWidth(),
            )
          }
          return@Column
        }

        PortalFeedbackBannerCard(
          banner = uiState.actionBanner,
          onDismiss = onDismissBanner,
        )

        AcademicYearSelectorRow(
          selectedYear = uiState.selectedAcademicYear,
          onYearSelected = onSelectAcademicYear,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val palette = listOf(BrightGreen, SkyRoyalBlue, BlossomPink, SunsetOrange, ElectricViolet)
          tabs.forEachIndexed { idx, (labelEn, labelBn) ->
            val accent = palette[idx % palette.size]
            val selected = selectedTab == idx
            Surface(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(18.dp))
                  .clickable { selectedTab = idx }
                  .testTag("teacher_portal_tab_$idx"),
              shape = RoundedCornerShape(18.dp),
              color = if (selected) accent else PureWhite,
              border = BorderStroke(1.2.dp, if (selected) accent else BorderSoft),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = labelEn,
                  color = if (selected) PureWhite else InkPrimary,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = labelBn,
                  fontFamily = BengaliFontFamily,
                  fontSize = 10.5.sp,
                  color = if (selected) PureWhite.copy(alpha = 0.9f) else InkSecondary,
                )
              }
            }
          }
        }

        when (selectedTab) {
          0 -> TeacherOverviewSection(uiState = uiState, onSelectStudent = onSelectStudent)
          1 ->
            TeacherClassesAndAttendanceSection(
              uiState = uiState,
              onSelectStudent = onSelectStudent,
              onSaveClassSchedule = onSaveClassSchedule,
              onRecordAttendance = onRecordAttendance,
            )
          2 ->
            TeacherHomeworkAndAudioSection(
              uiState = uiState,
              onCreateHomework = onCreateHomework,
              onSelectAssignmentForReview = onSelectAssignmentForReview,
              onReviewAudioSubmission = onReviewAudioSubmission,
            )
          3 ->
            TeacherQuranAndExamsSection(
              uiState = uiState,
              onSelectStudent = onSelectStudent,
              onLogQuranProgress = onLogQuranProgress,
              onPublishExamResult = onPublishExamResult,
            )
          4 ->
            TeacherCommunicationAndSettingsSection(
              uiState = uiState,
              onPublishClassPost = onPublishClassPost,
              onSelectThread = onSelectThread,
              onSendDirectMessage = onSendDirectMessage,
              onMarkNotificationRead = onMarkNotificationRead,
              onUpdateTeacherSettings = onUpdateTeacherSettings,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}

@Composable
private fun TeacherOverviewSection(
  uiState: TeacherPortalUiState,
  onSelectStudent: (com.example.model.StudentProfile) -> Unit,
) {
  val teacherName =
    uiState.teacherProfile?.fullName?.ifBlank { null } ?: uiState.authProfile?.fullName.orEmpty()
  val teacherRoleLabel =
    uiState.authProfile?.resolvedRole()?.displayName ?: UserRole.FEMALE_TEACHER.displayName

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("teacher_profile_overview_card"),
    borderColors = listOf(ElectricViolet, BlossomPink, AquaCyan),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricViolet)
      Spacer(modifier = Modifier.width(8.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = teacherName.ifBlank { "Female Teacher" },
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )
        Text(
          text = "$teacherRoleLabel • ${uiState.authProfile?.email.orEmpty()}",
          style = MaterialTheme.typography.bodySmall,
          color = InkSecondary,
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text =
        "Assigned Batches: ${uiState.teacherProfile?.assignedBatchIds?.joinToString(", ")?.ifBlank { null } ?: uiState.authProfile?.assignedBatch?.ifBlank { "None assigned yet" } ?: "None assigned yet"}",
      style = MaterialTheme.typography.bodySmall,
      color = SkyRoyalBlue,
      fontWeight = FontWeight.SemiBold,
    )
    if (!uiState.teacherProfile?.qualificationEn.isNullOrBlank()) {
      Text(
        text = "Qualification: ${uiState.teacherProfile?.qualificationEn}",
        style = MaterialTheme.typography.bodySmall,
        color = InkSecondary,
      )
    }
    Text(
      text =
        "Scope Note: Female teachers manage assigned students, schedules, attendance, Quran progress & marks. Admissions & payments remain Admin-only.",
      style = MaterialTheme.typography.bodySmall,
      color = InkSecondary,
    )
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("teacher_assigned_students_card"),
    borderColors = listOf(BrightGreen, SkyRoyalBlue),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.School, contentDescription = null, tint = BrightGreen)
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Assigned Female Students (${uiState.assignedStudents.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["students"] ?: uiState.sectionErrors["teacher_profile"],
      isEmpty = uiState.assignedStudents.isEmpty(),
      emptyTitleEn = "No students assigned to your batches for ${uiState.selectedAcademicYear}.",
      emptyTitleBn = "${uiState.selectedAcademicYear} শিক্ষাবর্ষে আপনার ব্যাচে কোনো ছাত্রী নির্ধারিত নেই।",
      accentColor = BrightGreen,
    )
    uiState.assignedStudents.forEach { student ->
      val selected = uiState.selectedStudent?.uid == student.uid
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) BrightGreen.copy(alpha = 0.12f) else PureWhite,
        border = BorderStroke(1.2.dp, if (selected) BrightGreen else BorderSoft),
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onSelectStudent(student) }
            .testTag("teacher_student_row_${student.uid}"),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text(
            text = "${student.fullName} (${student.studentCode.ifBlank { student.uid.take(8) }})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text = "Course: ${student.enrolledCourseTitle.ifBlank { student.enrolledCourseId }} • Batch: ${student.batchId}",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
      }
    }
  }

  val reportEntries =
    uiState.assignedStudents.take(6).mapIndexed { index, student ->
      val studentExams = uiState.examResults.filter { it.studentUid == student.uid }
      val avg =
        if (studentExams.isNotEmpty()) studentExams.map { it.percentage() }.average().toFloat()
        else {
          val studentAtt = uiState.attendanceLog.filter { it.studentUid == student.uid }
          if (studentAtt.isEmpty()) 0f
          else {
            val present =
              studentAtt.count {
                val st = it.resolvedStatus()
                st == AttendanceStatus.PRESENT || st == AttendanceStatus.LATE
              }
            (present.toFloat() / studentAtt.size.toFloat()) * 100f
          }
        }
      val palette = listOf(BrightGreen, SkyRoyalBlue, BlossomPink, SunsetOrange, ElectricViolet, AquaCyan)
      BarChartEntry(
        label = student.fullName.substringBefore(" "),
        valuePercent = avg,
        valueLabel = "${avg.roundToInt()}%",
        color = palette[index % palette.size],
      )
    }

  MultiMetricBarChart(
    entries = reportEntries,
    title = "Student Performance Reports",
    subtitle = "নির্ধারিত ছাত্রীদের পরীক্ষা ও উপস্থিতি বিশ্লেষণ",
  )
}
