package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AdmissionApplication
import com.example.model.AdmissionStatus
import com.example.model.AuthUiState
import com.example.model.StudentEnrollmentActivationResult
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.AcademyTopHeader
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.IslamicFloralBackdrop
import com.example.ui.theme.AquaCyan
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
import com.example.ui.viewmodel.AdmissionFeedbackBanner
import com.example.ui.viewmodel.AdmissionSummaryStats

@Composable
fun AdminAdmissionScreen(
  authState: AuthUiState,
  stats: AdmissionSummaryStats,
  applications: List<AdmissionApplication>,
  searchQuery: String,
  selectedStatusFilter: AdmissionStatus?,
  isBusy: Boolean,
  feedback: AdmissionFeedbackBanner?,
  lastActivation: StudentEnrollmentActivationResult?,
  onSearchQueryChange: (String) -> Unit,
  onStatusFilterChange: (AdmissionStatus?) -> Unit,
  onMarkUnderReview: (UserProfile?, AdmissionApplication, String) -> Unit,
  onApprove: (UserProfile?, AdmissionApplication, String) -> Unit,
  onReject: (UserProfile?, AdmissionApplication, String) -> Unit,
  onClearFeedback: () -> Unit,
  onDismissActivationDialog: () -> Unit,
  onBackClick: () -> Unit,
) {
  val signedInProfile = (authState as? AuthUiState.Authenticated)?.profile
  val role = signedInProfile?.resolvedRole()
  val isAuthorizedAdmin = role == UserRole.ADMIN || role == UserRole.SUPER_ADMIN
  var inspectingApplication by remember { mutableStateOf<AdmissionApplication?>(null) }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Admission Management",
        subtitle = "ভর্তি ব্যবস্থাপনা পোর্টাল • Admin Portal",
        onBackClick = onBackClick,
        gradientColors = listOf(ElectricViolet, SkyRoyalBlue, BrightGreen),
      )

      if (!isAuthorizedAdmin) {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(20.dp),
          verticalArrangement = Arrangement.Center,
        ) {
          FloralBorderCard(
            modifier = Modifier.fillMaxWidth(),
            borderColors = listOf(VibrantRed, SunsetOrange),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                tint = VibrantRed,
                modifier = Modifier.size(28.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "Administrator Access Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = VibrantRed,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text =
                "Only verified Admin or Super Admin accounts may view, review, approve, or reject student admissions.",
              style = MaterialTheme.typography.bodyMedium,
              color = InkSecondary,
            )
          }
        }
      } else {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp),
        ) {
          Spacer(modifier = Modifier.height(12.dp))

          // 2x2 Summary KPI Cards
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AdminMetricTile("Total", stats.total.toString(), listOf(SkyRoyalBlue, RoyalPurple), Modifier.weight(1f))
            AdminMetricTile("Pending", stats.pendingAndUnderReview.toString(), listOf(SunsetOrange, BlossomPink), Modifier.weight(1f))
            AdminMetricTile("Approved", stats.approved.toString(), listOf(BrightGreen, AquaCyan), Modifier.weight(1f))
            AdminMetricTile("Rejected", stats.rejected.toString(), listOf(VibrantRed, BlossomPink), Modifier.weight(1f))
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search name, email, mobile, or App No...") },
            leadingIcon = {
              Icon(imageVector = Icons.Rounded.Search, contentDescription = null, tint = SkyRoyalBlue)
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                focusedBorderColor = SkyRoyalBlue,
                unfocusedBorderColor = BorderSoft,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_admission_search"),
          )

          Spacer(modifier = Modifier.height(8.dp))

          val filterOptions: List<Pair<AdmissionStatus?, String>> =
            listOf(
              null to "All",
              AdmissionStatus.SUBMITTED to "Submitted",
              AdmissionStatus.UNDER_REVIEW to "Under Review",
              AdmissionStatus.APPROVED to "Approved",
              AdmissionStatus.REJECTED to "Rejected",
            )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            filterOptions.forEach { (status, label) ->
              val selected = selectedStatusFilter == status
              val color = statusAccentColor(status)
              Surface(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { onStatusFilterChange(status) }
                    .testTag("admin_filter_${status?.firestoreKey ?: "all"}"),
                shape = RoundedCornerShape(50),
                color = if (selected) color else PureWhite,
                border = BorderStroke(1.2.dp, color),
              ) {
                Text(
                  text = label,
                  color = if (selected) PureWhite else color,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
          }

          if (feedback != null) {
            Spacer(modifier = Modifier.height(8.dp))
            val color = if (feedback.isError) VibrantRed else BrightGreen
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = color.copy(alpha = 0.1f),
              border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth().clickable(onClick = onClearFeedback),
            ) {
              Text(
                text = "${feedback.messageEn}\n${feedback.messageBn}",
                color = color,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(10.dp),
              )
            }
          }

          if (isBusy) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), color = BrightGreen)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Processing decision...", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          if (applications.isEmpty()) {
            FloralBorderCard(
              modifier = Modifier.fillMaxWidth(),
              borderColors = listOf(SkyRoyalBlue, AquaCyan),
            ) {
              Text(
                text = "No matching applications",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Text(
                text = "Submitted student applications from Cloud Firestore will appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              contentPadding = PaddingValues(bottom = 28.dp),
            ) {
              items(applications, key = { it.id.ifBlank { it.applicationNumber } }) { app ->
                val status = app.resolvedStatus()
                val accent = statusAccentColor(status)
                FloralBorderCard(
                  modifier = Modifier.fillMaxWidth().testTag("admin_app_card_${app.id}"),
                  borderColors = listOf(accent, AquaCyan),
                  onClick = { inspectingApplication = app },
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = app.studentName.ifBlank { "Unnamed Student" },
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = InkPrimary,
                    )
                    Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.14f)) {
                      Text(
                        text = status.labelEn,
                        color = accent,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "${app.courseTitle} • ${app.preferredBatchTiming}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SkyRoyalBlue,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "Phone: ${app.phone} • App No: ${app.applicationNumber.ifBlank { app.id.take(10) }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                  )
                  if (app.generatedStudentId.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Student ID: ${app.generatedStudentId} • Reg: ${app.generatedRegistrationNumber}",
                      style = MaterialTheme.typography.labelSmall,
                      color = BrightGreen,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    inspectingApplication?.let { app ->
      ApplicationDetailReviewDialog(
        application = app,
        onDismiss = { inspectingApplication = null },
        onMarkUnderReview = { note ->
          onMarkUnderReview(signedInProfile, app, note)
          inspectingApplication = null
        },
        onApprove = { note ->
          onApprove(signedInProfile, app, note)
          inspectingApplication = null
        },
        onReject = { note ->
          onReject(signedInProfile, app, note)
          inspectingApplication = null
        },
      )
    }

    if (lastActivation != null) {
      AlertDialog(
        onDismissRequest = onDismissActivationDialog,
        confirmButton = {
          TextButton(onClick = onDismissActivationDialog) {
            Text("Done", color = BrightGreen, fontWeight = FontWeight.Bold)
          }
        },
        title = { Text("Student Approved & Registered") },
        text = {
          Text(
            "Application No: ${lastActivation.applicationNumber}\n" +
              "Registration No: ${lastActivation.registrationNumber}\n" +
              "Student ID: ${lastActivation.studentId}\n" +
              "Course: ${lastActivation.approvedCourseTitle}\n" +
              "Assigned Teacher: ${lastActivation.assignedTeacherName}\n" +
              "Schedule: ${lastActivation.assignedClassSchedule}\n\n" +
              lastActivation.accountSetupSummaryEn
          )
        },
      )
    }
  }
}

@Composable
private fun ApplicationDetailReviewDialog(
  application: AdmissionApplication,
  onDismiss: () -> Unit,
  onMarkUnderReview: (String) -> Unit,
  onApprove: (String) -> Unit,
  onReject: (String) -> Unit,
) {
  var adminNote by remember(application.id) { mutableStateOf(application.reviewRemarks) }
  val status = application.resolvedStatus()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(application.studentName.ifBlank { "Application Details" }) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text("Status: ${status.labelEn} (${status.labelBn})", fontWeight = FontWeight.Bold)
        Text("Father's Name: ${application.fatherName.ifBlank { "Recorded in guardian field" }}")
        Text("Guardian: ${application.guardianName}")
        Text("Phone: ${application.phone}")
        if (application.email.isNotBlank()) Text("Email: ${application.email}")
        if (application.presentAddress.isNotBlank()) Text("Present: ${application.presentAddress}")
        if (application.permanentAddress.isNotBlank()) Text("Permanent: ${application.permanentAddress}")
        Text("Course: ${application.courseTitle} (${application.preferredBatchTiming})")
        if (application.generatedStudentId.isNotBlank()) {
          Text("Student ID: ${application.generatedStudentId}", color = BrightGreen, fontWeight = FontWeight.Bold)
          Text("Reg No: ${application.generatedRegistrationNumber}", color = BrightGreen)
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
          value = adminNote,
          onValueChange = { adminNote = it },
          label = { Text("Administrative Note") },
          modifier = Modifier.fillMaxWidth().testTag("admin_review_note_input"),
        )

        if (application.historyEntries.isNotEmpty()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text("Application History", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
          application.historyEntries.forEach { entry ->
            Text(
              text = "• [${entry.status}] ${entry.note} (${entry.timestampLabel})",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
          }
        }

        if (status == AdmissionStatus.SUBMITTED || status == AdmissionStatus.UNDER_REVIEW) {
          Spacer(modifier = Modifier.height(8.dp))
          if (status == AdmissionStatus.SUBMITTED) {
            ColorfulGradientButton(
              text = "Mark Under Review",
              onClick = { onMarkUnderReview(adminNote) },
              testTag = "admin_mark_under_review_button",
              gradientColors = listOf(SkyRoyalBlue, RoyalPurple),
              leadingIcon = { Icon(Icons.Rounded.HourglassTop, null, tint = PureWhite) },
              modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(6.dp))
          }
          ColorfulGradientButton(
            text = "Approve & Generate Student ID",
            onClick = { onApprove(adminNote) },
            testTag = "admin_approve_button",
            gradientColors = listOf(BrightGreen, AquaCyan),
            leadingIcon = { Icon(Icons.Rounded.CheckCircle, null, tint = PureWhite) },
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(6.dp))
          ColorfulGradientButton(
            text = "Reject Application",
            onClick = { onReject(adminNote) },
            testTag = "admin_reject_button",
            gradientColors = listOf(VibrantRed, SunsetOrange),
            leadingIcon = { Icon(Icons.Rounded.Close, null, tint = PureWhite) },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

@Composable
private fun AdminMetricTile(
  label: String,
  count: String,
  colors: List<Color>,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(18.dp)
  Box(
    modifier =
      modifier
        .shadow(4.dp, shape)
        .clip(shape)
        .background(Brush.linearGradient(colors))
        .padding(vertical = 10.dp, horizontal = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = count,
        color = PureWhite,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
      )
      Text(
        text = label,
        color = PureWhite.copy(alpha = 0.92f),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

private fun statusAccentColor(status: AdmissionStatus?): Color =
  when (status) {
    null -> SkyRoyalBlue
    AdmissionStatus.DRAFT -> RoyalPurple
    AdmissionStatus.SUBMITTED -> SunsetOrange
    AdmissionStatus.UNDER_REVIEW -> ElectricViolet
    AdmissionStatus.APPROVED -> BrightGreen
    AdmissionStatus.REJECTED -> VibrantRed
  }
