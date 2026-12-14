package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AppRegistration
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AcademyNotice
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.AppNotification
import com.example.model.AuthUiState
import com.example.model.PaymentMethod
import com.example.model.UserRole
import com.example.ui.components.AcademyTopHeader
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.IslamicFloralBackdrop
import com.example.ui.components.PortalFeedbackBannerCard
import com.example.ui.components.PortalSectionStateBox
import com.example.ui.theme.AquaCyan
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
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import com.example.ui.viewmodel.StudentPortalUiState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.mutableIntStateOf
import kotlin.math.roundToInt

@Composable
fun StudentDashboardScreen(
  unreadNotifications: Int,
  authState: AuthUiState = AuthUiState.Unauthenticated,
  studentApplications: List<AdmissionApplication> = emptyList(),
  portalState: StudentPortalUiState = StudentPortalUiState(),
  onSelectAcademicYear: (Int) -> Unit = {},
  onSubmitHomeworkRecitation: (String, String, String, String?) -> Unit = { _, _, _, _ -> },
  onSubmitFeePayment: (String, PaymentMethod, String, String, Int, Int) -> Unit = { _, _, _, _, _, _ -> },
  onDismissBanner: () -> Unit = {},
  onBackClick: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenCourses: () -> Unit,
  onOpenResults: () -> Unit,
  onOpenChat: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenAdmission: () -> Unit,
  onOpenAdminAdmissions: (() -> Unit)? = null,
  onOpenTeacherPortal: (() -> Unit)? = null,
  onOpenAdminPortal: (() -> Unit)? = null,
  onOpenSuperAdminPortal: (() -> Unit)? = null,
) {
  var selectedPortalTab by remember { mutableIntStateOf(0) }
  val signedInProfile = (authState as? AuthUiState.Authenticated)?.profile
  val userRole = signedInProfile?.resolvedRole()
  val isAdmin = userRole == UserRole.ADMIN || userRole == UserRole.SUPER_ADMIN
  val isSuperAdmin = userRole == UserRole.SUPER_ADMIN
  val isTeacherOrAdmin = userRole == UserRole.FEMALE_TEACHER || isAdmin
  val approvedApp =
    studentApplications.firstOrNull { it.resolvedStatus() == AdmissionStatus.APPROVED }
  val latestApp = approvedApp ?: studentApplications.firstOrNull()
  val displayName =
    portalState.studentProfile?.fullName?.takeIf { it.isNotBlank() }
      ?: signedInProfile?.fullName?.takeIf { it.isNotBlank() }
      ?: "Student Portal Preview"
  val roleBadge =
    signedInProfile?.resolvedRole()?.displayName ?: "UI Preview • Sign In Required"
  val subtitleBadge =
    if (signedInProfile != null) {
      val idPart =
        portalState.studentProfile?.studentCode?.takeIf { it.isNotBlank() }
          ?: approvedApp?.generatedStudentId?.takeIf { it.isNotBlank() }
          ?: signedInProfile.assignedBatch.ifBlank { "Online Academy Portal" }
      "${signedInProfile.email} • $idPart"
    } else {
      "Sign in to sync live attendance, Quran progress & fees"
    }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Student Dashboard",
        subtitle =
          if (signedInProfile != null) "শিক্ষার্থী ড্যাশবোর্ড • ${signedInProfile.fullName}"
          else "শিক্ষার্থী ড্যাশবোর্ড • UI Preview",
        onBackClick = onBackClick,
        onNotificationsClick = onOpenNotifications,
        unreadNotificationCount = unreadNotifications,
        gradientColors = listOf(ElectricViolet, BlossomPink, SunsetOrange),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Student Banner Card
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue, BlossomPink),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(id = R.drawable.student_avatar_emblem_1797246259169),
              contentDescription = stringResource(id = R.string.cd_student_avatar),
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(64.dp)
                  .clip(CircleShape)
                  .border(
                    2.5.dp,
                    Brush.sweepGradient(listOf(BrightGreen, AquaCyan, BlossomPink, SunsetOrange, BrightGreen)),
                    CircleShape,
                  ),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Surface(shape = RoundedCornerShape(50), color = BrightGreen.copy(alpha = 0.14f)) {
                Text(
                  text = roleBadge,
                  color = BrightGreen,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = displayName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Text(
                text = subtitleBadge,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          val juzFraction =
            if (signedInProfile != null) (portalState.latestJuzNumber / 30f).coerceIn(0f, 1f) else 0f
          val juzPercent = (juzFraction * 100f).roundToInt()
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                if (portalState.latestJuzNumber > 0) "Juz ${portalState.latestJuzNumber} Quran Progress"
                else "Quran Progress Overview",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Text(
              text = "$juzPercent%",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = BrightGreen,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { juzFraction },
            color = BrightGreen,
            trackColor = BrightGreen.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
          )
        }

        PortalFeedbackBannerCard(
          banner = portalState.actionBanner,
          onDismiss = onDismissBanner,
        )

        if (signedInProfile != null || latestApp != null) {
          val latestStatus = latestApp?.resolvedStatus()
          FloralBorderCard(
            modifier = Modifier.fillMaxWidth().testTag("dashboard_registration_card"),
            borderColors = listOf(SkyRoyalBlue, BrightGreen, ElectricViolet),
          ) {
            Text(
              text = "Registration & Admission Status",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ProfileDetailLine(
              "Student ID",
              portalState.studentProfile?.studentCode?.ifBlank { null }
                ?: approvedApp?.generatedStudentId?.ifBlank { "Pending Approval" }
                ?: "Pending Approval",
            )
            ProfileDetailLine(
              "Registration No",
              approvedApp?.generatedRegistrationNumber?.ifBlank { "Pending Approval" }
                ?: "Pending Approval",
            )
            ProfileDetailLine(
              "Approved Course",
              portalState.studentProfile?.enrolledCourseTitle?.ifBlank { null }
                ?: approvedApp?.courseTitle?.ifBlank { "Pending" }
                ?: latestApp?.courseTitle?.ifBlank { "Not Applied Yet" }
                ?: "Not Applied Yet",
            )
            ProfileDetailLine(
              "Admission Status",
              latestStatus?.let { "${it.labelEn} (${it.labelBn})" } ?: "No Application Submitted",
            )
            val teacherDisplay =
              portalState.assignedTeacher?.fullName?.ifBlank { null }
                ?: latestApp?.assignedTeacherName?.takeIf { it.isNotBlank() }
            if (teacherDisplay != null) {
              ProfileDetailLine("Assigned Teacher", teacherDisplay)
            }
            val scheduleDisplay =
              portalState.schedules.firstOrNull()?.let {
                "${it.daysOfWeek.joinToString(", ")} • ${it.startTimeLabel}"
              }
                ?: latestApp?.assignedClassSchedule?.takeIf { it.isNotBlank() }
                ?: latestApp?.preferredBatchTiming?.takeIf { it.isNotBlank() }
            if (scheduleDisplay != null) {
              ProfileDetailLine("Class Schedule", scheduleDisplay)
            }
          }
        }

        if (signedInProfile != null) {
          StudentPortalTabsContent(
            uiState = portalState,
            studentApplications = studentApplications,
            selectedTab = selectedPortalTab,
            onSelectTab = { selectedPortalTab = it },
            onSelectAcademicYear = onSelectAcademicYear,
            onSubmitHomeworkRecitation = onSubmitHomeworkRecitation,
            onSubmitFeePayment = onSubmitFeePayment,
            onOpenResults = onOpenResults,
            onOpenChat = onOpenChat,
            onOpenNotifications = onOpenNotifications,
          )
        } else {
          // Honest unauthenticated notice instead of fake live records
          PortalSectionStateBox(
            isLoading = false,
            errorMessage = null,
            isEmpty = true,
            emptyTitleEn =
              "Sign in with an enrolled Student account to view attendance, Surah/Juz progress, audio homework, fees, and certificates.",
            emptyTitleBn =
              "উপস্থিতি, কুরআন অগ্রগতি, অডিও হোমওয়ার্ক, মাসিক ফি ও সনদ দেখতে শিক্ষার্থীর অ্যাকাউন্টে লগইন করুন।",
            accentColor = ElectricViolet,
          )
        }

        // Quick Navigation Pills
        Text(
          text = "Portal Shortcuts",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ColorfulGradientButton(
            text = "Results",
            onClick = onOpenResults,
            testTag = "dashboard_results_button",
            gradientColors = listOf(SunsetOrange, VibrantRed),
            leadingIcon = { Icon(Icons.Rounded.EmojiEvents, null, tint = PureWhite) },
          )
          ColorfulGradientButton(
            text = "Ustad Chat",
            onClick = onOpenChat,
            testTag = "dashboard_chat_button",
            gradientColors = listOf(BlossomPink, ElectricViolet),
            leadingIcon = { Icon(Icons.Rounded.Forum, null, tint = PureWhite) },
          )
          ColorfulGradientButton(
            text = "Courses",
            onClick = onOpenCourses,
            testTag = "dashboard_courses_button",
            gradientColors = listOf(SkyRoyalBlue, RoyalPurple),
            leadingIcon = { Icon(Icons.Rounded.MenuBook, null, tint = PureWhite) },
          )
          ColorfulGradientButton(
            text = "Profile",
            onClick = onOpenProfile,
            testTag = "dashboard_profile_button",
            gradientColors = listOf(BrightGreen, AquaCyan),
            leadingIcon = { Icon(Icons.Rounded.Person, null, tint = PureWhite) },
          )
          ColorfulGradientButton(
            text = "New Admission",
            onClick = onOpenAdmission,
            testTag = "dashboard_admission_button",
            gradientColors = listOf(AquaCyan, SkyRoyalBlue),
            leadingIcon = { Icon(Icons.Rounded.School, null, tint = PureWhite) },
          )
          if (isTeacherOrAdmin && onOpenTeacherPortal != null) {
            ColorfulGradientButton(
              text = "Teacher Portal",
              onClick = onOpenTeacherPortal,
              testTag = "dashboard_teacher_portal_button",
              gradientColors = listOf(BlossomPink, SkyRoyalBlue),
              leadingIcon = { Icon(Icons.Rounded.School, null, tint = PureWhite) },
            )
          }
          if (isAdmin && onOpenAdminAdmissions != null) {
            ColorfulGradientButton(
              text = "Admin Admissions",
              onClick = onOpenAdminAdmissions,
              testTag = "dashboard_admin_admissions_button",
              gradientColors = listOf(ElectricViolet, SunsetOrange),
              leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, null, tint = PureWhite) },
            )
          }
          if (isAdmin && onOpenAdminPortal != null) {
            ColorfulGradientButton(
              text = "Admin Portal",
              onClick = onOpenAdminPortal,
              testTag = "dashboard_admin_portal_button",
              gradientColors = listOf(SkyRoyalBlue, ElectricViolet),
              leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, null, tint = PureWhite) },
            )
          }
          if (isSuperAdmin && onOpenSuperAdminPortal != null) {
            ColorfulGradientButton(
              text = "Super Admin",
              onClick = onOpenSuperAdminPortal,
              testTag = "dashboard_super_admin_portal_button",
              gradientColors = listOf(VibrantRed, ElectricViolet),
              leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, null, tint = PureWhite) },
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
fun StudentProfileScreen(
  unreadNotifications: Int,
  authState: AuthUiState = AuthUiState.Unauthenticated,
  studentApplications: List<AdmissionApplication> = emptyList(),
  portalState: StudentPortalUiState = StudentPortalUiState(),
  onUpdateOwnProfile: (String, String) -> Unit = { _, _ -> },
  onDismissBanner: () -> Unit = {},
  onSignOut: () -> Unit = {},
  onOpenDashboard: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenLogin: () -> Unit,
  onOpenRegister: () -> Unit,
  onOpenAdmission: () -> Unit,
  onOpenAdminAdmissions: (() -> Unit)? = null,
  onOpenTeacherPortal: (() -> Unit)? = null,
  onOpenAdminPortal: (() -> Unit)? = null,
  onOpenSuperAdminPortal: (() -> Unit)? = null,
  onOpenDiagnostics: () -> Unit,
) {
  var classRemindersEnabled by remember { mutableStateOf(true) }
  var guardianReportsEnabled by remember { mutableStateOf(true) }
  val signedInProfile = (authState as? AuthUiState.Authenticated)?.profile
  val userRole = signedInProfile?.resolvedRole()
  val isAdmin = userRole == UserRole.ADMIN || userRole == UserRole.SUPER_ADMIN
  val isSuperAdmin = userRole == UserRole.SUPER_ADMIN
  val isTeacherOrAdmin = userRole == UserRole.FEMALE_TEACHER || isAdmin
  val approvedApp =
    studentApplications.firstOrNull { it.resolvedStatus() == AdmissionStatus.APPROVED }
  val latestApp = approvedApp ?: studentApplications.firstOrNull()
  val profileName =
    signedInProfile?.fullName?.takeIf { it.isNotBlank() } ?: "Student Profile Preview"
  val profileSubline =
    if (signedInProfile != null) signedInProfile.email else "Sign in to load profile"
  val roleChip = userRole?.displayName ?: "Guest Preview"
  val batchChip =
    approvedApp?.generatedStudentId?.takeIf { it.isNotBlank() }
      ?: signedInProfile?.assignedBatch?.takeIf { it.isNotBlank() }
      ?: "2026"
  var editName by remember(signedInProfile?.fullName) {
    mutableStateOf(signedInProfile?.fullName.orEmpty())
  }
  var editPhone by remember(signedInProfile?.phone) {
    mutableStateOf(signedInProfile?.phone.orEmpty())
  }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Student Profile",
        subtitle = "শিক্ষার্থী প্রোফাইল ও সেটিংস",
        onNotificationsClick = onOpenNotifications,
        unreadNotificationCount = unreadNotifications,
        gradientColors = listOf(ElectricViolet, SkyRoyalBlue, AquaCyan),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Profile Hero Card
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(BrightGreen, AquaCyan, BlossomPink, ElectricViolet),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Image(
              painter = painterResource(id = R.drawable.student_avatar_emblem_1797246259169),
              contentDescription = stringResource(id = R.string.cd_student_avatar),
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(96.dp)
                  .clip(CircleShape)
                  .border(
                    3.dp,
                    Brush.sweepGradient(
                      listOf(BrightGreen, AquaCyan, SkyRoyalBlue, BlossomPink, SunsetOrange, BrightGreen)
                    ),
                    CircleShape,
                  ),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = profileName,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Text(
              text = profileSubline,
              style = MaterialTheme.typography.bodyMedium,
              color = SkyRoyalBlue,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ProfileTagChip(roleChip, BrightGreen)
              ProfileTagChip(batchChip, BlossomPink)
              ProfileTagChip(
                if (signedInProfile?.isActive != false) "Active" else "Inactive",
                AquaCyan,
              )
            }
          }
        }

        // Academic Details Card
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(SkyRoyalBlue, RoyalPurple),
        ) {
          Text(
            text = "Academic Information",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(10.dp))
          if (signedInProfile != null) {
            ProfileDetailLine("Account Role", userRole?.displayName ?: signedInProfile.role)
            ProfileDetailLine(
              "Student ID",
              approvedApp?.generatedStudentId?.ifBlank { "Pending Approval" } ?: "Pending Approval",
            )
            ProfileDetailLine(
              "Registration No",
              approvedApp?.generatedRegistrationNumber?.ifBlank { "Pending Approval" }
                ?: "Pending Approval",
            )
            ProfileDetailLine(
              "Approved Course",
              approvedApp?.courseTitle?.ifBlank { "Pending" }
                ?: latestApp?.courseTitle?.ifBlank { "Not Applied" }
                ?: "Not Applied",
            )
            ProfileDetailLine(
              "Admission Status",
              latestApp?.resolvedStatus()?.let { "${it.labelEn} (${it.labelBn})" } ?: "Not Submitted",
            )
            ProfileDetailLine(
              "Assigned Teacher",
              latestApp?.assignedTeacherName?.ifBlank { "Pending Assignment" } ?: "Pending Assignment",
            )
            ProfileDetailLine(
              "Class Schedule",
              latestApp?.assignedClassSchedule?.ifBlank { latestApp.preferredBatchTiming }
                ?: signedInProfile.assignedBatch.ifBlank { "Pending Assignment" },
            )
            ProfileDetailLine("Phone", signedInProfile.phone.ifBlank { "Not added" })
            Spacer(modifier = Modifier.height(10.dp))
            PortalFeedbackBannerCard(banner = portalState.actionBanner, onDismiss = onDismissBanner)
            OutlinedTextField(
              value = editName,
              onValueChange = { editName = it },
              label = { Text("Update Display Name") },
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = SkyRoyalBlue,
                  unfocusedBorderColor = BorderSoft,
                ),
              modifier = Modifier.fillMaxWidth().testTag("profile_edit_name_input"),
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
              value = editPhone,
              onValueChange = { editPhone = it },
              label = { Text("Update Phone") },
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = BrightGreen,
                  unfocusedBorderColor = BorderSoft,
                ),
              modifier = Modifier.fillMaxWidth().testTag("profile_edit_phone_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            ColorfulGradientButton(
              text = "Save Contact Settings (Role Locked)",
              onClick = { onUpdateOwnProfile(editName, editPhone) },
              testTag = "profile_save_contact_button",
              gradientColors = listOf(SkyRoyalBlue, BrightGreen),
              modifier = Modifier.fillMaxWidth(),
            )
          } else {
            Text(
              text = "Sign in to load and update your enrolled student or teacher profile.",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
          }
        }

        // Portal Navigation Shortcuts
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(SunsetOrange, BlossomPink, BrightGreen),
        ) {
          Text(
            text = "Account & Portal Screens",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(8.dp))
          ProfileMenuRow(
            title = "Student Dashboard",
            subtitle = "Progress, daily routine & live class",
            icon = Icons.Rounded.Dashboard,
            accent = ElectricViolet,
            testTag = "profile_open_dashboard",
            onClick = onOpenDashboard,
          )
          if (isTeacherOrAdmin && onOpenTeacherPortal != null) {
            ProfileMenuRow(
              title = "Female Teacher Portal",
              subtitle = "Manage assigned students, attendance, Quran progress & marks",
              icon = Icons.Rounded.School,
              accent = BlossomPink,
              testTag = "profile_open_teacher_portal",
              onClick = onOpenTeacherPortal,
            )
          }
          if (isAdmin && onOpenAdminAdmissions != null) {
            ProfileMenuRow(
              title = "Admin Admission Portal",
              subtitle = "Review, approve & issue Student IDs",
              icon = Icons.Rounded.AdminPanelSettings,
              accent = RoyalPurple,
              testTag = "profile_open_admin_admissions",
              onClick = onOpenAdminAdmissions,
            )
          }
          if (isAdmin && onOpenAdminPortal != null) {
            ProfileMenuRow(
              title = "Admin Management Portal",
              subtitle = "Students, Female Teachers, Fees, Exams & Certificates",
              icon = Icons.Rounded.AdminPanelSettings,
              accent = SkyRoyalBlue,
              testTag = "profile_open_admin_portal",
              onClick = onOpenAdminPortal,
            )
          }
          if (isSuperAdmin && onOpenSuperAdminPortal != null) {
            ProfileMenuRow(
              title = "Super Admin Console",
              subtitle = "Admins, Permissions, Global Settings, Audit & Backup",
              icon = Icons.Rounded.AdminPanelSettings,
              accent = VibrantRed,
              testTag = "profile_open_super_admin_portal",
              onClick = onOpenSuperAdminPortal,
            )
          }
          ProfileMenuRow(
            title = "Notifications & Notices",
            subtitle = "$unreadNotifications unread academy alerts",
            icon = Icons.Rounded.Notifications,
            accent = VibrantRed,
            testTag = "profile_open_notifications",
            onClick = onOpenNotifications,
          )
          ProfileMenuRow(
            title = "Admission Application",
            subtitle = "Enroll in a new Quran course",
            icon = Icons.Rounded.School,
            accent = BrightGreen,
            testTag = "profile_open_admission",
            onClick = onOpenAdmission,
          )
          ProfileMenuRow(
            title = "Student Login",
            subtitle = "Switch or sign into an account",
            icon = Icons.Rounded.Login,
            accent = SkyRoyalBlue,
            testTag = "profile_open_login",
            onClick = onOpenLogin,
          )
          ProfileMenuRow(
            title = "Create Account",
            subtitle = "Register a student or guardian profile",
            icon = Icons.Rounded.AppRegistration,
            accent = SunsetOrange,
            testTag = "profile_open_register",
            onClick = onOpenRegister,
          )
          ProfileMenuRow(
            title = "Firebase Config Check",
            subtitle = "Verify Firebase project & Firestore database status",
            icon = Icons.Rounded.CloudDone,
            accent = AquaCyan,
            testTag = "profile_open_diagnostics",
            onClick = onOpenDiagnostics,
          )
          if (signedInProfile != null) {
            Spacer(modifier = Modifier.height(10.dp))
            ColorfulGradientButton(
              text = "Sign Out",
              onClick = onSignOut,
              testTag = "profile_sign_out_button",
              gradientColors = listOf(VibrantRed, SunsetOrange),
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        // Preferences Card
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(AquaCyan, BrightGreen),
        ) {
          Text(
            text = "Preferences (UI Preview)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Class Time Reminders", fontWeight = FontWeight.SemiBold, color = InkPrimary)
              Text(
                "Alert 15 minutes before Quran class",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
            Switch(
              checked = classRemindersEnabled,
              onCheckedChange = { classRemindersEnabled = it },
              colors = SwitchDefaults.colors(checkedTrackColor = BrightGreen),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Weekly Guardian Summary", fontWeight = FontWeight.SemiBold, color = InkPrimary)
              Text(
                "Receive Sabaq & Tajweed report digest",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
            Switch(
              checked = guardianReportsEnabled,
              onCheckedChange = { guardianReportsEnabled = it },
              colors = SwitchDefaults.colors(checkedTrackColor = SkyRoyalBlue),
            )
          }
        }

        Spacer(modifier = Modifier.height(92.dp))
      }
    }
  }
}

@Composable
fun NotificationsScreen(
  notices: List<AcademyNotice>,
  liveNotifications: List<AppNotification> = emptyList(),
  isSignedIn: Boolean = false,
  notificationError: String? = null,
  onMarkLiveNotificationRead: (String) -> Unit = {},
  onMarkAllRead: () -> Unit,
  onToggleNoticeRead: (String) -> Unit,
  onBackClick: () -> Unit,
) {
  var selectedCategory by remember { mutableStateOf("All") }
  val categories = listOf("All", "Classes", "Exams", "Admissions", "Notices")
  val displayItems =
    remember(notices, liveNotifications, isSignedIn, selectedCategory) {
      if (isSignedIn) {
        liveNotifications
          .filter { selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true) }
          .map {
            AcademyNotice(
              id = it.id,
              title = it.titleEn,
              message = listOf(it.bodyEn, it.bodyBn).filter { s -> s.isNotBlank() }.joinToString("\n"),
              timeAgo = it.category,
              category = it.category,
              accentColor = BrightGreen,
              isUnread = !it.isRead,
            )
          }
      } else {
        notices.filter { selectedCategory == "All" || it.category == selectedCategory }
      }
    }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Notifications",
        subtitle = "নোটিশ ও ক্লাস আপডেট",
        onBackClick = onBackClick,
        gradientColors = listOf(VibrantRed, SunsetOrange, BlossomPink),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
      ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            categories.forEachIndexed { idx, cat ->
              val color = listOf(BrightGreen, SkyRoyalBlue, SunsetOrange, BlossomPink, RoyalPurple)[idx]
              val selected = selectedCategory == cat
              Surface(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { selectedCategory = cat },
                shape = RoundedCornerShape(50),
                color = if (selected) color else PureWhite,
                border = BorderStroke(1.2.dp, color),
              ) {
                Text(
                  text = cat,
                  color = if (selected) PureWhite else color,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onMarkAllRead)
                .testTag("notifications_mark_all_read"),
            shape = RoundedCornerShape(50),
            color = BrightGreen.copy(alpha = 0.14f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.DoneAll,
                contentDescription = null,
                tint = BrightGreen,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Read all",
                color = BrightGreen,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isSignedIn) {
          PortalSectionStateBox(
            isLoading = false,
            errorMessage = notificationError,
            isEmpty = displayItems.isEmpty(),
            emptyTitleEn = "No personal notifications yet.",
            emptyTitleBn = "এখনও কোনো ব্যক্তিগত নোটিফিকেশন নেই।",
            accentColor = VibrantRed,
          )
          Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(bottom = 24.dp),
        ) {
          items(displayItems, key = { it.id }) { notice ->
            FloralBorderCard(
              modifier = Modifier.fillMaxWidth().testTag("notice_card_${notice.id}"),
              borderColors = listOf(notice.accentColor, AquaCyan),
              onClick = {
                if (isSignedIn) onMarkLiveNotificationRead(notice.id)
                else onToggleNoticeRead(notice.id)
              },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = notice.accentColor.copy(alpha = 0.14f),
                ) {
                  Text(
                    text = notice.category,
                    color = notice.accentColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = notice.timeAgo,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                  )
                  if (notice.isUnread) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(VibrantRed))
                  }
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = notice.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = notice.message,
                style = MaterialTheme.typography.bodyMedium,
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
private fun DashboardStatCard(
  title: String,
  value: String,
  subtitle: String,
  colors: List<Color>,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(22.dp)
  Box(
    modifier =
      modifier
        .shadow(6.dp, shape, ambientColor = colors.first().copy(alpha = 0.25f))
        .clip(shape)
        .background(Brush.linearGradient(colors))
        .padding(14.dp)
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          color = PureWhite.copy(alpha = 0.92f),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = PureWhite,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        color = PureWhite,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold,
      )
      Text(
        text = subtitle,
        color = PureWhite.copy(alpha = 0.9f),
        style = MaterialTheme.typography.bodySmall,
      )
    }
  }
}

@Composable
private fun RoutineStepRow(
  tag: String,
  lesson: String,
  time: String,
  accent: Color,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = accent.copy(alpha = 0.1f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(shape = RoundedCornerShape(10.dp), color = accent) {
        Text(
          text = tag,
          color = PureWhite,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = lesson,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.CalendarToday,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = time,
          style = MaterialTheme.typography.labelSmall,
          color = accent,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
private fun ProfileTagChip(text: String, color: Color) {
  Surface(
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
  ) {
    Text(
      text = text,
      color = color,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun ProfileDetailLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
  }
}

@Composable
private fun ProfileMenuRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag)
        .padding(vertical = 8.dp, horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(40.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkPrimary)
      Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = accent,
    )
  }
}
