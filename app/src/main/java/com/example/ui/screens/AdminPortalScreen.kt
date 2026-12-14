package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConversationThread
import com.example.model.CourseTrackType
import com.example.model.FeeVerificationStatus
import com.example.model.FemaleTeacherProfile
import com.example.model.NewsFeedPost
import com.example.model.StudentProfile
import com.example.model.UserRole
import com.example.ui.components.AcademicYearSelectorRow
import com.example.ui.components.AcademyTopHeader
import com.example.ui.components.BarChartEntry
import com.example.ui.components.CircularPercentageRingChart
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
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import com.example.ui.viewmodel.AdminPortalUiState
import com.example.ui.viewmodel.AdmissionSummaryStats
import kotlin.math.roundToInt

@Composable
fun AdminPortalScreen(
  uiState: AdminPortalUiState,
  admissionStats: AdmissionSummaryStats,
  onSelectAcademicYear: (Int) -> Unit,
  onUpdateStudentSearch: (String) -> Unit,
  onUpdateStudentActiveFilter: (Boolean?) -> Unit,
  onSetStudentPage: (Int) -> Unit,
  onSelectStudent: (StudentProfile) -> Unit,
  onUpdateStudentAssignment: (StudentProfile, String, String, String, String, String, FemaleTeacherProfile?, Boolean) -> Unit,
  onSaveFemaleTeacher: (String, String, String, String, String, String, String, CourseTrackType, String, Boolean) -> Unit,
  onSaveCourseProgram: (CourseTrackType, String, String, Int, Int, FemaleTeacherProfile?, String, Boolean) -> Unit,
  onSaveCourseBatch: (String, String, String, CourseTrackType, FemaleTeacherProfile?, String, String, Int, Boolean) -> Unit,
  onSaveClassSchedule: (String, String, String, String, FemaleTeacherProfile?, String, String, String, String) -> Unit,
  onCreateMonthlyInvoice: (StudentProfile?, Int, Int) -> Unit,
  onVerifyManualPayment: (com.example.model.MobileBankingSubmission, FeeVerificationStatus, String) -> Unit,
  onDismissVerifiedReceipt: () -> Unit,
  onSaveExaminationSchedule: (String, String, String, String, Int, Int, Boolean) -> Unit,
  onPublishExamResult: (String, String, StudentProfile?, Int, Int, String) -> Unit,
  onIssueCertificate: (StudentProfile?, String, String, String, String) -> Unit,
  onPublishNotice: (String, String, String, String, String) -> Unit,
  onPublishNewsPost: (String, String, String, String) -> Unit,
  onSelectPostForModeration: (NewsFeedPost) -> Unit,
  onDeleteFeedComment: (String, String) -> Unit,
  onSelectThread: (ConversationThread) -> Unit,
  onSendThreadReply: (String) -> Unit,
  onSendNotification: (String, String, String, String) -> Unit,
  onOpenAdminAdmissions: () -> Unit,
  onOpenSuperAdminPortal: () -> Unit,
  onOpenLogin: () -> Unit,
  onDismissBanner: () -> Unit,
  onBackClick: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val isSuperAdmin = uiState.authProfile?.resolvedRole() == UserRole.SUPER_ADMIN
  val tabs =
    listOf(
      "Overview" to "সংক্ষিপ্ত",
      "Students" to "ছাত্রী",
      "Teachers" to "শিক্ষিকা",
      "Courses & Batch" to "কোর্স ও ব্যাচ",
      "Academics" to "হাজিরা ও পাঠ",
      "Finance" to "ফি ও পেমেন্ট",
      "Exams & Certs" to "পরীক্ষা ও সনদ",
      "Comms" to "নোটিশ ও বার্তা",
    )

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Admin Portal",
        subtitle = "অ্যাডমিন পোর্টাল • Academy Management",
        onBackClick = onBackClick,
        gradientColors = listOf(SkyRoyalBlue, ElectricViolet, BlossomPink),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (!uiState.isAuthorizedAdmin) {
          FloralBorderCard(
            modifier = Modifier.fillMaxWidth().testTag("admin_portal_access_denied"),
            borderColors = listOf(VibrantRed, SunsetOrange),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Lock, contentDescription = null, tint = VibrantRed)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Admin Authorization Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = VibrantRed,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text =
                uiState.authDeniedReason
                  ?: "Sign in with a verified Admin or Super Admin account to access Academy controls.",
              style = MaterialTheme.typography.bodyMedium,
              color = InkPrimary,
            )
            Text(
              text = "শুধুমাত্র অনুমোদিত অ্যাডমিন বা সুপার অ্যাডমিন অ্যাকাউন্ট থেকে এই পোর্টাল ব্যবহারযোগ্য।",
              fontFamily = BengaliFontFamily,
              fontSize = 12.sp,
              color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ColorfulGradientButton(
              text = "Open Staff Login",
              onClick = onOpenLogin,
              testTag = "admin_portal_login_button",
              gradientColors = listOf(SkyRoyalBlue, ElectricViolet),
              modifier = Modifier.fillMaxWidth(),
            )
          }
          return@Column
        }

        PortalFeedbackBannerCard(
          banner = uiState.actionBanner,
          onDismiss = onDismissBanner,
        )

        // Role & quick links bar
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ColorfulGradientButton(
            text = "Admissions Queue (${admissionStats.pendingAndUnderReview})",
            onClick = onOpenAdminAdmissions,
            testTag = "admin_open_admissions_button",
            gradientColors = listOf(BrightGreen, AquaCyan),
            leadingIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PureWhite) },
          )
          if (isSuperAdmin) {
            ColorfulGradientButton(
              text = "Super Admin Console",
              onClick = onOpenSuperAdminPortal,
              testTag = "admin_open_super_admin_button",
              gradientColors = listOf(VibrantRed, ElectricViolet),
              leadingIcon = { Icon(Icons.Rounded.Security, contentDescription = null, tint = PureWhite) },
            )
          }
        }

        AcademicYearSelectorRow(
          selectedYear = uiState.selectedAcademicYear,
          onYearSelected = onSelectAcademicYear,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val palette =
            listOf(
              BrightGreen,
              SkyRoyalBlue,
              BlossomPink,
              ElectricViolet,
              AquaCyan,
              SunsetOrange,
              RoyalPurple,
              VibrantRed,
            )
          tabs.forEachIndexed { idx, (labelEn, labelBn) ->
            val accent = palette[idx % palette.size]
            val selected = selectedTab == idx
            Surface(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(18.dp))
                  .clickable { selectedTab = idx }
                  .testTag("admin_portal_tab_$idx"),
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
          0 -> AdminOverviewSection(uiState = uiState, admissionStats = admissionStats, onOpenAdmissions = onOpenAdminAdmissions)
          1 ->
            AdminStudentsManagementSection(
              uiState = uiState,
              onUpdateSearch = onUpdateStudentSearch,
              onUpdateActiveFilter = onUpdateStudentActiveFilter,
              onSetPage = onSetStudentPage,
              onSelectStudent = onSelectStudent,
              onSaveStudent = onUpdateStudentAssignment,
            )
          2 ->
            AdminTeachersManagementSection(
              uiState = uiState,
              onSaveTeacher = onSaveFemaleTeacher,
            )
          3 ->
            AdminCoursesAndBatchesSection(
              uiState = uiState,
              onSaveCourse = onSaveCourseProgram,
              onSaveBatch = onSaveCourseBatch,
              onSaveSchedule = onSaveClassSchedule,
            )
          4 -> AdminAcademicsReviewSection(uiState = uiState)
          5 ->
            AdminFinanceSection(
              uiState = uiState,
              onSelectStudent = onSelectStudent,
              onCreateInvoice = onCreateMonthlyInvoice,
              onVerifyPayment = onVerifyManualPayment,
              onDismissReceipt = onDismissVerifiedReceipt,
            )
          6 ->
            AdminExamsAndCertificatesSection(
              uiState = uiState,
              onSelectStudent = onSelectStudent,
              onSaveExam = onSaveExaminationSchedule,
              onPublishResult = onPublishExamResult,
              onIssueCertificate = onIssueCertificate,
            )
          7 ->
            AdminCommunicationSection(
              uiState = uiState,
              onPublishNotice = onPublishNotice,
              onPublishNewsPost = onPublishNewsPost,
              onSelectPost = onSelectPostForModeration,
              onDeleteComment = onDeleteFeedComment,
              onSelectThread = onSelectThread,
              onSendThreadReply = onSendThreadReply,
              onSendNotification = onSendNotification,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}

@Composable
private fun AdminOverviewSection(
  uiState: AdminPortalUiState,
  admissionStats: AdmissionSummaryStats,
  onOpenAdmissions: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FloralBorderCard(
      modifier = Modifier.fillMaxWidth().testTag("admin_overview_header_card"),
      borderColors = listOf(SkyRoyalBlue, ElectricViolet, BlossomPink),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = SkyRoyalBlue)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Academy Operations Summary (${uiState.selectedAcademicYear})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text = "প্রশাসনিক সারসংক্ষেপ • Live Firestore Streams",
            fontFamily = BengaliFontFamily,
            fontSize = 11.5.sp,
            color = InkSecondary,
          )
        }
      }
      if (!uiState.isFirebaseConfigured) {
        Spacer(modifier = Modifier.height(8.dp))
        PortalSectionStateBox(
          isLoading = false,
          errorMessage = "Firebase configuration file is missing or incomplete.",
          isEmpty = false,
          emptyTitleEn = "",
          emptyTitleBn = "",
        )
      }
    }

    // 4 pairs of colorful KPI tiles (10 required overview points covered cleanly)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AdminKpiCard(
        title = "Female Students",
        value = uiState.students.size.toString(),
        subtitle = "Active female roll",
        colors = listOf(BrightGreen, AquaCyan),
        modifier = Modifier.weight(1f),
      )
      AdminKpiCard(
        title = "Female Teachers",
        value = uiState.femaleTeachers.size.toString(),
        subtitle = "Ustadha faculty",
        colors = listOf(BlossomPink, ElectricViolet),
        modifier = Modifier.weight(1f),
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AdminKpiCard(
        title = "Pending Admissions",
        value = admissionStats.pendingAndUnderReview.toString(),
        subtitle = "Approved: ${admissionStats.approved}",
        colors = listOf(SunsetOrange, VibrantRed),
        modifier = Modifier.weight(1f),
      )
      AdminKpiCard(
        title = "Courses & Batches",
        value = "${uiState.courses.size} / ${uiState.batches.size}",
        subtitle = "${uiState.schedules.size} live schedules",
        colors = listOf(SkyRoyalBlue, RoyalPurple),
        modifier = Modifier.weight(1f),
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      AdminKpiCard(
        title = "Fee Collected",
        value = "${uiState.totalCollectedFeeBdt} BDT",
        subtitle = "${uiState.pendingPaymentVerificationsCount} pending verify",
        colors = listOf(BrightGreen, SkyRoyalBlue),
        modifier = Modifier.weight(1f),
      )
      AdminKpiCard(
        title = "Exams & Results",
        value = "${uiState.examinations.size} / ${uiState.examResults.size}",
        subtitle = "${uiState.certificates.size} certificates",
        colors = listOf(ElectricViolet, BlossomPink),
        modifier = Modifier.weight(1f),
      )
    }

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(BrightGreen, SunnyYellow, SunsetOrange),
    ) {
      Text(
        text = "Attendance & Academic Ratios",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        CircularPercentageRingChart(
          percentage = uiState.attendancePresentPercentage,
          primaryColor = BrightGreen,
          secondaryColor = AquaCyan,
          centerLabel = "${uiState.attendancePresentPercentage.roundToInt()}%",
          caption = "Attendance",
        )
        CircularPercentageRingChart(
          percentage = uiState.examAveragePercentage,
          primaryColor = ElectricViolet,
          secondaryColor = BlossomPink,
          centerLabel = "${uiState.examAveragePercentage.roundToInt()}%",
          caption = "Exam Avg",
        )
      }
    }

    MultiMetricBarChart(
      title = "Academy Metrics Overview",
      subtitle = "শিক্ষার্থী, শিক্ষিকা, ব্যাচ ও পেমেন্ট অনুপাত",
      entries =
        listOf(
          BarChartEntry(
            label = "Students",
            valuePercent = (uiState.students.size * 5f).coerceIn(8f, 100f),
            valueLabel = uiState.students.size.toString(),
            color = BrightGreen,
          ),
          BarChartEntry(
            label = "Teachers",
            valuePercent = (uiState.femaleTeachers.size * 12f).coerceIn(8f, 100f),
            valueLabel = uiState.femaleTeachers.size.toString(),
            color = BlossomPink,
          ),
          BarChartEntry(
            label = "Attend",
            valuePercent = uiState.attendancePresentPercentage.coerceIn(6f, 100f),
            valueLabel = "${uiState.attendancePresentPercentage.roundToInt()}%",
            color = SkyRoyalBlue,
          ),
          BarChartEntry(
            label = "Pending",
            valuePercent = (uiState.pendingPaymentVerificationsCount * 15f).coerceIn(6f, 100f),
            valueLabel = uiState.pendingPaymentVerificationsCount.toString(),
            color = SunsetOrange,
          ),
          BarChartEntry(
            label = "Exams",
            valuePercent = uiState.examAveragePercentage.coerceIn(6f, 100f),
            valueLabel = "${uiState.examAveragePercentage.roundToInt()}%",
            color = ElectricViolet,
          ),
        ),
    )

    ColorfulGradientButton(
      text = "Review Pending Admissions (${admissionStats.pendingAndUnderReview})",
      onClick = onOpenAdmissions,
      testTag = "admin_overview_admissions_shortcut",
      gradientColors = listOf(SunsetOrange, VibrantRed),
      modifier = Modifier.fillMaxWidth(),
    )

    FloralBorderCard(
      modifier = Modifier.fillMaxWidth(),
      borderColors = listOf(AquaCyan, SkyRoyalBlue),
    ) {
      Text(
        text = "Recent Activities & Audit Stream",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = "সাম্প্রতিক কার্যক্রম",
        fontFamily = BengaliFontFamily,
        fontSize = 11.5.sp,
        color = InkSecondary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      PortalSectionStateBox(
        isLoading = uiState.isLoading && uiState.recentAuditLogs.isEmpty(),
        errorMessage = uiState.sectionErrors["audit"] ?: uiState.sectionErrors["students"],
        isEmpty = uiState.recentAuditLogs.isEmpty(),
        emptyTitleEn = "No recent activity events recorded yet.",
        emptyTitleBn = "এখনও কোনো সাম্প্রতিক কার্যক্রম নথিভুক্ত হয়নি।",
        accentColor = AquaCyan,
      )
      uiState.recentAuditLogs.take(6).forEach { log ->
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = SkyRoyalBlue.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, SkyRoyalBlue.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = log.actionType,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = SkyRoyalBlue,
              )
              Text(
                text = log.actorRole,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
              )
            }
            Text(text = log.summaryEn, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
            if (log.summaryBn.isNotBlank()) {
              Text(
                text = log.summaryBn,
                fontFamily = BengaliFontFamily,
                fontSize = 11.sp,
                color = InkSecondary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminKpiCard(
  title: String,
  value: String,
  subtitle: String,
  colors: List<Color>,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(20.dp)
  Box(
    modifier =
      modifier
        .shadow(6.dp, shape, ambientColor = colors.first().copy(alpha = 0.25f))
        .clip(shape)
        .background(Brush.linearGradient(colors))
        .padding(14.dp)
  ) {
    Column {
      Text(
        text = title,
        color = PureWhite.copy(alpha = 0.92f),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        color = PureWhite,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
      )
      Text(
        text = subtitle,
        color = PureWhite.copy(alpha = 0.88f),
        style = MaterialTheme.typography.bodySmall,
      )
    }
  }
}
