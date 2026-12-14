package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.FeeVerificationStatus
import com.example.model.HomeworkSubmissionStatus
import com.example.model.PaymentMethod
import com.example.ui.components.AcademicCalendarSection
import com.example.ui.components.AcademicYearSelectorRow
import com.example.ui.components.BarChartEntry
import com.example.ui.components.CircularPercentageRingChart
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.MultiMetricBarChart
import com.example.ui.components.PortalSectionStateBox
import com.example.ui.theme.AquaCyan
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BrightGreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import com.example.ui.viewmodel.StudentPortalUiState
import kotlin.math.roundToInt

@Composable
fun StudentPortalTabsContent(
  uiState: StudentPortalUiState,
  studentApplications: List<AdmissionApplication>,
  selectedTab: Int,
  onSelectTab: (Int) -> Unit,
  onSelectAcademicYear: (Int) -> Unit,
  onSubmitHomeworkRecitation: (String, String, String, String?) -> Unit,
  onSubmitFeePayment: (String, PaymentMethod, String, String, Int, Int) -> Unit,
  onOpenResults: () -> Unit,
  onOpenChat: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val tabs =
    listOf(
      "Overview" to "সারসংক্ষেপ",
      "Classes & Calendar" to "ক্লাস ও পঞ্জি",
      "Quran & Homework" to "কুরআন ও কাজ",
      "Fees & Certs" to "ফি ও সনদ",
    )

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    AcademicYearSelectorRow(
      selectedYear = uiState.selectedAcademicYear,
      onYearSelected = onSelectAcademicYear,
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val palette = listOf(BrightGreen, SkyRoyalBlue, BlossomPink, ElectricViolet)
      tabs.forEachIndexed { idx, (labelEn, labelBn) ->
        val accent = palette[idx % palette.size]
        val isSelected = selectedTab == idx
        Surface(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(18.dp))
              .clickable { onSelectTab(idx) }
              .testTag("student_portal_tab_$idx"),
          shape = RoundedCornerShape(18.dp),
          color = if (isSelected) accent else PureWhite,
          border = BorderStroke(1.2.dp, if (isSelected) accent else BorderSoft),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = labelEn,
              color = if (isSelected) PureWhite else InkPrimary,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = labelBn,
              fontFamily = BengaliFontFamily,
              fontSize = 10.5.sp,
              color = if (isSelected) PureWhite.copy(alpha = 0.9f) else InkSecondary,
            )
          }
        }
      }
    }

    when (selectedTab) {
      0 ->
        StudentOverviewTabSection(
          uiState = uiState,
          studentApplications = studentApplications,
          onOpenResults = onOpenResults,
          onOpenChat = onOpenChat,
          onOpenNotifications = onOpenNotifications,
        )
      1 -> StudentClassesAndCalendarTab(uiState = uiState)
      2 ->
        StudentQuranAndHomeworkTab(
          uiState = uiState,
          onSubmitHomeworkRecitation = onSubmitHomeworkRecitation,
        )
      3 ->
        StudentFeesAndCertificatesTab(
          uiState = uiState,
          onSubmitFeePayment = onSubmitFeePayment,
          onOpenResults = onOpenResults,
        )
    }
  }
}

@Composable
private fun StudentOverviewTabSection(
  uiState: StudentPortalUiState,
  studentApplications: List<AdmissionApplication>,
  onOpenResults: () -> Unit,
  onOpenChat: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val approvedApp =
    studentApplications.firstOrNull { it.resolvedStatus() == AdmissionStatus.APPROVED }
      ?: uiState.approvedAdmission
  val studentIdText =
    uiState.studentProfile?.studentCode?.ifBlank { null }
      ?: approvedApp?.generatedStudentId?.ifBlank { null }
      ?: "Pending Approval"
  val regNoText = approvedApp?.generatedRegistrationNumber?.ifBlank { null } ?: "Pending Approval"
  val approvedCourseText =
    uiState.studentProfile?.enrolledCourseTitle?.ifBlank { null }
      ?: approvedApp?.courseTitle?.ifBlank { null }
      ?: "Not Assigned Yet"
  val teacherNameText =
    uiState.assignedTeacher?.fullName?.ifBlank { null }
      ?: uiState.schedules.firstOrNull()?.teacherName?.ifBlank { null }
      ?: approvedApp?.assignedTeacherName?.ifBlank { null }
      ?: "Pending Assignment"

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("student_overview_metrics_card"),
    borderColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
  ) {
    Text(
      text = "Academic Snapshot • শিক্ষার অগ্রগতি",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(12.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      CircularPercentageRingChart(
        percentage = uiState.attendancePercentage,
        primaryColor = BrightGreen,
        secondaryColor = AquaCyan,
        centerLabel = "${uiState.attendancePercentage.roundToInt()}%",
        caption = "Attendance\n(${uiState.attendance.size} logs)",
      )
      CircularPercentageRingChart(
        percentage = (uiState.latestJuzNumber / 30f) * 100f,
        primaryColor = ElectricViolet,
        secondaryColor = BlossomPink,
        centerLabel = "Juz ${uiState.latestJuzNumber}",
        caption = "Quran Progress\n(${uiState.quranProgress.size} entries)",
      )
      CircularPercentageRingChart(
        percentage = uiState.averageExamPercentage,
        primaryColor = SunsetOrange,
        secondaryColor = VibrantRed,
        centerLabel = "${uiState.averageExamPercentage.roundToInt()}%",
        caption = "Exam Avg\n(${uiState.examResults.size} exams)",
      )
    }

    Spacer(modifier = Modifier.height(12.dp))
    KeyValueLine("Student ID", studentIdText)
    KeyValueLine("Registration No", regNoText)
    KeyValueLine("Approved Course", approvedCourseText)
    KeyValueLine("Assigned Female Teacher", teacherNameText)
  }

  MultiMetricBarChart(
    title = "Learning Metrics Overview",
    subtitle = "উপস্থিতি, তিলাওয়াত ও পরীক্ষার চিত্র",
    entries =
      listOf(
        BarChartEntry(
          label = "Attend",
          valuePercent = uiState.attendancePercentage,
          valueLabel = "${uiState.attendancePercentage.roundToInt()}%",
          color = BrightGreen,
        ),
        BarChartEntry(
          label = "Juz",
          valuePercent = (uiState.latestJuzNumber / 30f) * 100f,
          valueLabel = "${uiState.latestJuzNumber}/30",
          color = SkyRoyalBlue,
        ),
        BarChartEntry(
          label = "Exams",
          valuePercent = uiState.averageExamPercentage,
          valueLabel = "${uiState.averageExamPercentage.roundToInt()}%",
          color = SunsetOrange,
        ),
        BarChartEntry(
          label = "Certs",
          valuePercent = if (uiState.isCertificateEligible) 100f else 25f,
          valueLabel = if (uiState.certificates.isNotEmpty()) "${uiState.certificates.size}" else "Track",
          color = ElectricViolet,
        ),
      ),
  )

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth(),
    borderColors = listOf(BlossomPink, RoyalPurple),
  ) {
    Text(
      text = "Notices & Quick Portals • নোটিশ ও দ্রুত লিংক",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["notices"],
      isEmpty = uiState.notices.isEmpty(),
      emptyTitleEn = "No academy notices posted for ${uiState.selectedAcademicYear} yet.",
      emptyTitleBn = "${uiState.selectedAcademicYear} শিক্ষাবর্ষের জন্য কোনো নোটিশ প্রকাশিত হয়নি।",
      accentColor = BlossomPink,
    )
    uiState.notices.take(3).forEach { notice ->
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = BlossomPink.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, BlossomPink.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text(
            text = notice.titleEn,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          if (notice.titleBn.isNotBlank()) {
            Text(
              text = notice.titleBn,
              fontFamily = BengaliFontFamily,
              fontSize = 11.5.sp,
              color = BlossomPink,
            )
          }
          Text(
            text = notice.messageEn,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ColorfulGradientButton(
        text = "Results",
        onClick = onOpenResults,
        gradientColors = listOf(SunsetOrange, VibrantRed),
        modifier = Modifier.weight(1f),
      )
      ColorfulGradientButton(
        text = "Teacher Chat",
        onClick = onOpenChat,
        gradientColors = listOf(BlossomPink, ElectricViolet),
        modifier = Modifier.weight(1f),
      )
      ColorfulGradientButton(
        text = "Alerts (${uiState.notifications.count { !it.isRead }})",
        onClick = onOpenNotifications,
        gradientColors = listOf(SkyRoyalBlue, AquaCyan),
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun StudentClassesAndCalendarTab(uiState: StudentPortalUiState) {
  val uriHandler = LocalUriHandler.current

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("student_schedules_card"),
    borderColors = listOf(SkyRoyalBlue, AquaCyan, BrightGreen),
  ) {
    Text(
      text = "Live Class Schedule & Meeting Links",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Text(
      text = "ক্লাস রুটিন ও নিরাপদ অনলাইন মিটিং লিংক",
      fontFamily = BengaliFontFamily,
      fontSize = 12.sp,
      color = InkSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["schedules"],
      isEmpty = uiState.schedules.isEmpty(),
      emptyTitleEn = "No class schedules assigned for ${uiState.selectedAcademicYear} yet.",
      emptyTitleBn = "এখনও কোনো ক্লাস রুটিন নির্ধারিত হয়নি।",
      accentColor = SkyRoyalBlue,
    )
    uiState.schedules.forEach { schedule ->
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = SkyRoyalBlue.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, SkyRoyalBlue.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = "${schedule.courseTitle} • ${schedule.batchName}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text =
              "${schedule.daysOfWeek.joinToString(", ")} • ${schedule.startTimeLabel} – ${schedule.endTimeLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = SkyRoyalBlue,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "Ustadha: ${schedule.teacherName} • ${schedule.meetingPlatform}",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
          if (schedule.meetingUrl.startsWith("https://")) {
            Spacer(modifier = Modifier.height(6.dp))
            ColorfulGradientButton(
              text = "Join ${schedule.meetingPlatform} Class",
              onClick = { runCatching { uriHandler.openUri(schedule.meetingUrl) } },
              gradientColors = listOf(BrightGreen, AquaCyan),
              leadingIcon = { Icon(Icons.Rounded.Link, null, tint = PureWhite) },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("student_attendance_card"),
    borderColors = listOf(BrightGreen, AquaCyan),
  ) {
    Text(
      text = "Attendance History (${uiState.attendancePercentage.roundToInt()}%)",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["attendance"],
      isEmpty = uiState.attendance.isEmpty(),
      emptyTitleEn = "No attendance records recorded yet.",
      emptyTitleBn = "এখনও উপস্থিতির কোনো তথ্য নথিভুক্ত হয়নি।",
      accentColor = BrightGreen,
    )
    uiState.attendance.take(15).forEach { record ->
      val status = record.resolvedStatus()
      val badgeColor =
        when (status.firestoreKey) {
          "present" -> BrightGreen
          "late" -> SunsetOrange
          "excused" -> SkyRoyalBlue
          else -> VibrantRed
        }
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = record.dateKey,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = InkPrimary,
          )
          if (record.note.isNotBlank()) {
            Text(text = record.note, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
          }
        }
        Surface(shape = RoundedCornerShape(50), color = badgeColor.copy(alpha = 0.14f)) {
          Text(
            text = "${status.labelEn} (${status.labelBn})",
            color = badgeColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
  }

  AcademicCalendarSection(
    selectedYear = uiState.selectedAcademicYear,
    schedules = uiState.schedules,
    examResults = uiState.examResults,
    notices = uiState.notices,
  )
}

@Composable
private fun StudentQuranAndHomeworkTab(
  uiState: StudentPortalUiState,
  onSubmitHomeworkRecitation: (String, String, String, String?) -> Unit,
) {
  val context = LocalContext.current
  var selectedAssignmentId by remember { mutableStateOf("") }
  var writtenNote by remember { mutableStateOf("") }
  var audioUrl by remember { mutableStateOf("") }
  var pickedFileName by remember { mutableStateOf<String?>(null) }

  val audioPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        val displayName =
          context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
          }
        pickedFileName = displayName ?: uri.lastPathSegment ?: "audio_recitation.m4a"
      }
    }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("student_quran_progress_card"),
    borderColors = listOf(BrightGreen, ElectricViolet, AquaCyan),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = BrightGreen)
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = "Surah & Juz Reading Progress",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )
        Text(
          text = "পারা ও সূরাভিত্তিক কুরআন শিক্ষা অগ্রগতি",
          fontFamily = BengaliFontFamily,
          fontSize = 12.sp,
          color = InkSecondary,
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["progress"],
      isEmpty = uiState.quranProgress.isEmpty(),
      emptyTitleEn = "Your female teacher has not logged Juz/Surah entries yet.",
      emptyTitleBn = "আপনার শিক্ষিকা এখনও সূরা বা পারার অগ্রগতি যুক্ত করেননি।",
      accentColor = BrightGreen,
    )
    uiState.quranProgress.forEach { entry ->
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = BrightGreen.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, BrightGreen.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                "Juz ${entry.juzNumber} • Surah ${entry.surahNumber} ${entry.surahNameEn}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Surface(shape = RoundedCornerShape(50), color = ElectricViolet.copy(alpha = 0.14f)) {
              Text(
                text = "${entry.lessonCategory} • ${entry.fluencyRating}/5",
                color = ElectricViolet,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Text(
            text = "Ayah ${entry.ayahFrom}–${entry.ayahTo} • ${entry.surahNameBn}",
            style = MaterialTheme.typography.bodySmall,
            color = BrightGreen,
            fontWeight = FontWeight.SemiBold,
          )
          if (entry.tajweedNotesEn.isNotBlank() || entry.tajweedNotesBn.isNotBlank()) {
            Text(
              text = listOf(entry.tajweedNotesEn, entry.tajweedNotesBn).filter { it.isNotBlank() }.joinToString(" / "),
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
          }
        }
      }
    }
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("student_homework_card"),
    borderColors = listOf(BlossomPink, SunsetOrange, ElectricViolet),
  ) {
    Text(
      text = "Homework & Audio Recitation Submission",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Text(
      text = "বাড়ির কাজ ও অডিও তিলাওয়াত জমা",
      fontFamily = BengaliFontFamily,
      fontSize = 12.sp,
      color = InkSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["assignments"],
      isEmpty = uiState.assignments.isEmpty(),
      emptyTitleEn = "No homework assignments posted yet.",
      emptyTitleBn = "এখনও কোনো বাড়ির কাজ দেওয়া হয়নি।",
      accentColor = BlossomPink,
    )
    uiState.assignments.forEach { hw ->
      val chosen = selectedAssignmentId == hw.id
      Spacer(modifier = Modifier.height(8.dp))
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (chosen) BlossomPink.copy(alpha = 0.12f) else PureWhite,
        border = BorderStroke(1.2.dp, if (chosen) BlossomPink else BorderSoft),
        modifier = Modifier.fillMaxWidth().clickable { selectedAssignmentId = hw.id },
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = hw.titleEn,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          if (hw.titleBn.isNotBlank()) {
            Text(text = hw.titleBn, fontFamily = BengaliFontFamily, fontSize = 11.5.sp, color = BlossomPink)
          }
          Text(
            text = "${hw.instructionsEn} (Max: ${hw.maxScore})",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(
      value = writtenNote,
      onValueChange = { writtenNote = it },
      label = { Text("Recitation Note / নোট (e.g., Surah Al-Mulk Ayah 1–12)") },
      shape = RoundedCornerShape(16.dp),
      colors = portalFieldColors(BlossomPink),
      modifier = Modifier.fillMaxWidth().testTag("student_hw_note_input"),
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = audioUrl,
      onValueChange = { audioUrl = it },
      label = { Text("HTTPS Audio Recitation URL (optional)") },
      shape = RoundedCornerShape(16.dp),
      colors = portalFieldColors(SkyRoyalBlue),
      modifier = Modifier.fillMaxWidth().testTag("student_hw_audio_url_input"),
    )
    Spacer(modifier = Modifier.height(8.dp))
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = AquaCyan.copy(alpha = 0.1f),
      border = BorderStroke(1.dp, AquaCyan.copy(alpha = 0.4f)),
      modifier =
        Modifier.fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable { audioPickerLauncher.launch(arrayOf("audio/*")) }
          .testTag("student_pick_audio_button"),
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = AquaCyan)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            pickedFileName?.let { "Selected audio file: $it" }
              ?: "Attach Audio File from Device (No storage permission needed)",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
          color = InkPrimary,
        )
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = if (uiState.isSubmitting) "Submitting..." else "Submit Recitation Homework",
      onClick = {
        onSubmitHomeworkRecitation(
          selectedAssignmentId.ifBlank { uiState.assignments.firstOrNull()?.id.orEmpty() },
          writtenNote,
          audioUrl,
          pickedFileName,
        )
      },
      testTag = "student_submit_homework_button",
      gradientColors = listOf(BlossomPink, ElectricViolet),
      modifier = Modifier.fillMaxWidth(),
    )

    if (uiState.submissions.isNotEmpty() || uiState.sectionErrors["submissions"] != null) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "Submissions & Teacher Feedback • শিক্ষিকার মন্তব্য",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      PortalSectionStateBox(
        isLoading = false,
        errorMessage = uiState.sectionErrors["submissions"],
        isEmpty = uiState.submissions.isEmpty(),
        emptyTitleEn = "No submissions yet.",
        emptyTitleBn = "এখনও কোনো হোমওয়ার্ক জমা হয়নি।",
      )
      uiState.submissions.forEach { sub ->
        val st = HomeworkSubmissionStatus.fromKey(sub.status) ?: HomeworkSubmissionStatus.SUBMITTED
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ElectricViolet.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.3f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "${st.labelEn} (${st.labelBn}) ${sub.score?.let { "• Score: $it" } ?: ""}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = ElectricViolet,
            )
            if (sub.writtenNote.isNotBlank()) {
              Text(text = sub.writtenNote, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
            }
            if (sub.teacherFeedbackEn.isNotBlank() || sub.teacherFeedbackBn.isNotBlank()) {
              Text(
                text =
                  "Teacher Feedback: ${listOf(sub.teacherFeedbackEn, sub.teacherFeedbackBn).filter { it.isNotBlank() }.joinToString(" / ")}",
                style = MaterialTheme.typography.bodySmall,
                color = BrightGreen,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StudentFeesAndCertificatesTab(
  uiState: StudentPortalUiState,
  onSubmitFeePayment: (String, PaymentMethod, String, String, Int, Int) -> Unit,
  onOpenResults: () -> Unit,
) {
  var paymentMethod by remember { mutableStateOf(PaymentMethod.BKASH) }
  var trxId by remember { mutableStateOf("") }
  var lastFour by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("1000") }
  var monthNumber by remember { mutableIntStateOf(1) }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("student_fees_card"),
    borderColors = listOf(SunsetOrange, BrightGreen, AquaCyan),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.Payments, contentDescription = null, tint = SunsetOrange)
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = "Monthly Fee & bKash / Nagad Payment",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )
        Text(
          text = "মাসিক ফি ও বিকাশ/নগদ ট্রানজেকশন জমা",
          fontFamily = BengaliFontFamily,
          fontSize = 12.sp,
          color = InkSecondary,
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["finance"] ?: uiState.sectionErrors["payments"],
      isEmpty = uiState.invoices.isEmpty() && uiState.paymentSubmissions.isEmpty(),
      emptyTitleEn = "No monthly invoices issued yet for ${uiState.selectedAcademicYear}.",
      emptyTitleBn = "এখনও কোনো মাসিক ফি ইনভয়েস তৈরি হয়নি।",
      accentColor = SunsetOrange,
    )

    uiState.invoices.forEach { invoice ->
      val status = invoice.resolvedStatus()
      val color =
        when (status) {
          FeeVerificationStatus.VERIFIED -> BrightGreen
          FeeVerificationStatus.SUBMITTED -> SkyRoyalBlue
          FeeVerificationStatus.REJECTED -> VibrantRed
          FeeVerificationStatus.UNPAID -> SunsetOrange
        }
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Month ${invoice.billingMonth}/${invoice.academicYear} • ৳${invoice.amountBdt}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Text(text = invoice.courseTitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
          }
          Surface(shape = RoundedCornerShape(50), color = color.copy(alpha = 0.16f)) {
            Text(
              text = status.labelEn,
              color = color,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      PaymentMethod.entries.forEach { method ->
        val selected = paymentMethod == method
        val color = if (method == PaymentMethod.BKASH) BlossomPink else SunsetOrange
        Surface(
          shape = RoundedCornerShape(50),
          color = if (selected) color else PureWhite,
          border = BorderStroke(1.2.dp, color),
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50))
              .clickable { paymentMethod = method },
        ) {
          Text(
            text = "${method.displayNameEn} (${method.displayNameBn})",
            color = if (selected) PureWhite else color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = trxId,
      onValueChange = { trxId = it },
      label = { Text("Transaction ID (6–24 chars)") },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      colors = portalFieldColors(BlossomPink),
      modifier = Modifier.fillMaxWidth().testTag("student_payment_txid_input"),
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = lastFour,
        onValueChange = { lastFour = it.filter { ch -> ch.isDigit() }.take(4) },
        label = { Text("Sender Last 4 Digits") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(16.dp),
        colors = portalFieldColors(SunsetOrange),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = amountText,
        onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
        label = { Text("Amount (BDT)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(16.dp),
        colors = portalFieldColors(BrightGreen),
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      (1..12).forEach { m ->
        val selected = monthNumber == m
        Surface(
          shape = RoundedCornerShape(50),
          color = if (selected) SkyRoyalBlue else PureWhite,
          border = BorderStroke(1.dp, if (selected) SkyRoyalBlue else BorderSoft),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50))
              .clickable { monthNumber = m },
        ) {
          Text(
            text = "M$m",
            color = if (selected) PureWhite else InkPrimary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    ColorfulGradientButton(
      text = "Submit Manual Payment TxID",
      onClick = {
        onSubmitFeePayment(
          uiState.invoices.firstOrNull { it.billingMonth == monthNumber }?.id.orEmpty(),
          paymentMethod,
          trxId,
          lastFour,
          amountText.toIntOrNull() ?: 0,
          monthNumber,
        )
      },
      testTag = "student_submit_payment_button",
      gradientColors = listOf(SunsetOrange, VibrantRed),
      modifier = Modifier.fillMaxWidth(),
    )

    if (uiState.verifiedReceipts.isNotEmpty()) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "Verified Payment Receipts • যাচাইকৃত রসিদ",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = BrightGreen,
      )
      uiState.verifiedReceipts.forEach { receipt ->
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = BrightGreen.copy(alpha = 0.09f),
          border = BorderStroke(1.dp, BrightGreen.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrightGreen)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text =
                  "Receipt • TxID: ${receipt.transactionId} (${receipt.resolvedMethod()?.displayNameEn ?: receipt.paymentMethod})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Text(
                text = "৳${receipt.amountBdt} • Month ${receipt.billingMonth}/${receipt.academicYear} • Verified",
                style = MaterialTheme.typography.bodySmall,
                color = BrightGreen,
              )
            }
          }
        }
      }
    }
  }

  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("student_exams_certs_card"),
    borderColors = listOf(ElectricViolet, SkyRoyalBlue, BrightGreen),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.Verified, contentDescription = null, tint = ElectricViolet)
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Exam Results & Certificates • ফলাফল ও সনদ",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    PortalSectionStateBox(
      isLoading = uiState.isLoading,
      errorMessage = uiState.sectionErrors["results"] ?: uiState.sectionErrors["certificates"],
      isEmpty = uiState.examResults.isEmpty() && uiState.certificates.isEmpty(),
      emptyTitleEn = "No published exam marks or certificates yet.",
      emptyTitleBn = "এখনও কোনো পরীক্ষার ফলাফল বা সনদ প্রকাশিত হয়নি।",
      accentColor = ElectricViolet,
    )
    uiState.examResults.forEach { res ->
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = SkyRoyalBlue.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, SkyRoyalBlue.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text(
            text = "${res.examTitleEn} • ${res.marksObtained}/${res.totalMarks} (${res.gradeLabelEn})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          if (res.remarksEn.isNotBlank() || res.remarksBn.isNotBlank()) {
            Text(
              text = listOf(res.remarksEn, res.remarksBn).filter { it.isNotBlank() }.joinToString(" / "),
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
          }
        }
      }
    }
    uiState.certificates.filter { !it.isRevoked }.forEach { cert ->
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = BrightGreen.copy(alpha = 0.12f),
        border = BorderStroke(1.2.dp, BrightGreen.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text(
            text = "Certificate #${cert.certificateNumber} • ${cert.courseTitleEn}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BrightGreen,
          )
          Text(
            text =
              "Grade: ${cert.finalGradeEn} (${cert.finalGradeBn}) • Verification: ${cert.verificationCode}",
            style = MaterialTheme.typography.bodySmall,
            color = InkPrimary,
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text =
        if (uiState.isCertificateEligible) {
          "Certificate Eligibility: Eligible (পাসের শর্ত পূর্ণ হয়েছে)"
        } else {
          "Certificate Eligibility: Requires >=75% attendance & >=70% average exam score."
        },
      style = MaterialTheme.typography.bodySmall,
      color = if (uiState.isCertificateEligible) BrightGreen else InkMuted,
      fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ColorfulGradientButton(
      text = "Open Full Results View",
      onClick = onOpenResults,
      gradientColors = listOf(ElectricViolet, SkyRoyalBlue),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun KeyValueLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
  }
}

@Composable
private fun portalFieldColors(focusedColor: Color) =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = focusedColor,
    unfocusedBorderColor = BorderSoft,
    focusedContainerColor = PureWhite,
    unfocusedContainerColor = PureWhite,
  )
