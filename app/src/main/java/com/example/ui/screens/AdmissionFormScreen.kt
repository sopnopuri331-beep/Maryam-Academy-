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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AcademicYearCatalog
import com.example.model.AcademyUiCatalog
import com.example.model.AdmissionApplication
import com.example.model.AuthUiState
import com.example.model.FirebaseConnectionState
import com.example.model.GenderPolicy
import com.example.model.UserProfile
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

@Composable
fun AdmissionScreen(
  preselectedCourseTitle: String? = null,
  connectionState: FirebaseConnectionState = FirebaseConnectionState.MissingConfigFile,
  authState: AuthUiState = AuthUiState.Unauthenticated,
  existingDraft: AdmissionApplication? = null,
  studentApplications: List<AdmissionApplication> = emptyList(),
  isSubmitting: Boolean = false,
  feedback: AdmissionFeedbackBanner? = null,
  onSaveDraft: (
    studentName: String,
    fatherName: String,
    dateOfBirth: String,
    permanentAddress: String,
    presentAddress: String,
    mobileNumber: String,
    email: String,
    selectedCourse: String,
    selectedBatch: String,
    guardianName: String,
    guardianPhone: String,
    consentAccepted: Boolean,
    academicYear: Int,
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
  onSubmitAdmission: (
    authProfile: UserProfile?,
    studentName: String,
    fatherName: String,
    dateOfBirth: String,
    permanentAddress: String,
    presentAddress: String,
    mobileNumber: String,
    email: String,
    selectedCourse: String,
    selectedBatch: String,
    guardianName: String,
    guardianPhone: String,
    genderSelection: String,
    consentAccepted: Boolean,
    academicYear: Int,
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
  onClearFeedback: () -> Unit = {},
  onOpenLogin: () -> Unit = {},
  onBackClick: () -> Unit,
  onOpenCourses: () -> Unit,
) {
  val signedInProfile = (authState as? AuthUiState.Authenticated)?.profile
  val isFirebaseReady = connectionState is FirebaseConnectionState.Configured

  var studentName by remember(existingDraft?.studentName, signedInProfile?.fullName) {
    mutableStateOf(existingDraft?.studentName?.ifBlank { signedInProfile?.fullName.orEmpty() } ?: signedInProfile?.fullName.orEmpty())
  }
  var fatherName by remember(existingDraft?.fatherName) { mutableStateOf(existingDraft?.fatherName.orEmpty()) }
  var dateOfBirth by remember(existingDraft?.dateOfBirth) { mutableStateOf(existingDraft?.dateOfBirth.orEmpty()) }
  var permanentAddress by remember(existingDraft?.permanentAddress) { mutableStateOf(existingDraft?.permanentAddress.orEmpty()) }
  var presentAddress by remember(existingDraft?.presentAddress) { mutableStateOf(existingDraft?.presentAddress.orEmpty()) }
  var mobileNumber by remember(existingDraft?.phone, signedInProfile?.phone) {
    mutableStateOf(existingDraft?.phone?.ifBlank { signedInProfile?.phone.orEmpty() } ?: signedInProfile?.phone.orEmpty())
  }
  var email by remember(existingDraft?.email, signedInProfile?.email) {
    mutableStateOf(existingDraft?.email?.ifBlank { signedInProfile?.email.orEmpty() } ?: signedInProfile?.email.orEmpty())
  }
  var guardianName by remember(existingDraft?.guardianName) { mutableStateOf(existingDraft?.guardianName.orEmpty()) }
  var guardianPhone by remember(existingDraft?.guardianPhone) { mutableStateOf(existingDraft?.guardianPhone.orEmpty()) }
  var selectedCourse by remember(preselectedCourseTitle, existingDraft?.courseTitle) {
    mutableStateOf(
      preselectedCourseTitle?.takeIf { it.isNotBlank() }
        ?: existingDraft?.courseTitle?.takeIf { it.isNotBlank() }
        ?: AcademyUiCatalog.courses.first().title
    )
  }
  var selectedBatch by remember(existingDraft?.preferredBatchTiming) {
    mutableStateOf(existingDraft?.preferredBatchTiming?.ifBlank { "Morning (8:00 AM)" } ?: "Morning (8:00 AM)")
  }
  var academicYear by remember(existingDraft?.academicYear) {
    mutableStateOf(existingDraft?.academicYear ?: AcademicYearCatalog.MIN_ACADEMIC_YEAR)
  }
  var consentAccepted by remember(existingDraft?.consentAccepted) {
    mutableStateOf(existingDraft?.consentAccepted ?: false)
  }
  var showLoginPromptDialog by remember { mutableStateOf(false) }

  LaunchedEffect(preselectedCourseTitle) {
    if (!preselectedCourseTitle.isNullOrBlank()) {
      selectedCourse = preselectedCourseTitle
    }
  }

  val batchOptions = listOf("Morning (8:00 AM)", "Afternoon (4:00 PM)", "Evening (8:00 PM)")
  val yearOptions = listOf(2026, 2027, 2028, 2029, 2030)

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Admission Application",
        subtitle = "ভর্তি আবেদন ফরম • Female Students Only",
        onBackClick = onBackClick,
        gradientColors = listOf(SunsetOrange, VibrantRed, BlossomPink),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Female-only admission notice & existing status indicator
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(BlossomPink, ElectricViolet, BrightGreen),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.VerifiedUser,
              contentDescription = null,
              tint = BlossomPink,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Female Students Only • শুধুমাত্র ছাত্রী ভর্তি",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = BlossomPink,
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              "Maryam Adorso Academy admits female students with verified female teachers. " +
                "All fields below are validated before submission.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
          if (studentApplications.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            val latest = studentApplications.first()
            val status = latest.resolvedStatus()
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = SkyRoyalBlue.copy(alpha = 0.1f),
              border = BorderStroke(1.dp, SkyRoyalBlue.copy(alpha = 0.35f)),
            ) {
              Text(
                text =
                  "Latest Application: ${latest.courseTitle} • ${status.labelEn} (${status.labelBn})",
                color = SkyRoyalBlue,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }

        // Section 1: Student & Father Details
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
        ) {
          Text(
            text = "1. Student & Family Details (শিক্ষার্থীর তথ্য)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(10.dp))

          AdmissionInputField(
            value = studentName,
            onValueChange = { studentName = it; onClearFeedback() },
            label = "Student Full Name / শিক্ষার্থীর পূর্ণ নাম *",
            icon = Icons.Rounded.Person,
            accentColor = BrightGreen,
            testTag = "admission_student_name",
          )
          Spacer(modifier = Modifier.height(10.dp))

          AdmissionInputField(
            value = fatherName,
            onValueChange = { fatherName = it; onClearFeedback() },
            label = "Father's Name / পিতার নাম *",
            icon = Icons.Rounded.Person,
            accentColor = SkyRoyalBlue,
            testTag = "admission_father_name",
          )
          Spacer(modifier = Modifier.height(10.dp))

          AdmissionInputField(
            value = dateOfBirth,
            onValueChange = { dateOfBirth = it.take(10); onClearFeedback() },
            label = "Date of Birth (YYYY-MM-DD) / জন্ম তারিখ *",
            icon = Icons.Rounded.CalendarMonth,
            accentColor = RoyalPurple,
            placeholder = "e.g. 2015-05-14",
            testTag = "admission_dob",
          )
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            AdmissionInputField(
              value = mobileNumber,
              onValueChange = { mobileNumber = it; onClearFeedback() },
              label = "Mobile / মোবাইল *",
              icon = Icons.Rounded.Phone,
              accentColor = BlossomPink,
              keyboardType = KeyboardType.Phone,
              testTag = "admission_phone",
              modifier = Modifier.weight(1f),
            )
            AdmissionInputField(
              value = email,
              onValueChange = { email = it; onClearFeedback() },
              label = "Email / ইমেইল *",
              icon = Icons.Rounded.Email,
              accentColor = SunsetOrange,
              keyboardType = KeyboardType.Email,
              testTag = "admission_email",
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Section 2: Addresses & Guardian Contact
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(SunsetOrange, BlossomPink, ElectricViolet),
        ) {
          Text(
            text = "2. Address & Guardian Contact (ঠিকানা ও অভিভাবক)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(10.dp))

          AdmissionInputField(
            value = presentAddress,
            onValueChange = { presentAddress = it; onClearFeedback() },
            label = "Present Address / বর্তমান ঠিকানা *",
            icon = Icons.Rounded.LocationOn,
            accentColor = AquaCyan,
            testTag = "admission_present_address",
          )
          Spacer(modifier = Modifier.height(10.dp))

          AdmissionInputField(
            value = permanentAddress,
            onValueChange = { permanentAddress = it; onClearFeedback() },
            label = "Permanent Address / স্থায়ী ঠিকানা *",
            icon = Icons.Rounded.Home,
            accentColor = RoyalPurple,
            testTag = "admission_permanent_address",
          )
          Spacer(modifier = Modifier.height(10.dp))

          AdmissionInputField(
            value = guardianName,
            onValueChange = { guardianName = it; onClearFeedback() },
            label = "Guardian Full Name / অভিভাবকের নাম *",
            icon = Icons.Rounded.Person,
            accentColor = BrightGreen,
            testTag = "admission_guardian_name",
          )
          Spacer(modifier = Modifier.height(10.dp))

          AdmissionInputField(
            value = guardianPhone,
            onValueChange = { guardianPhone = it; onClearFeedback() },
            label = "Guardian Contact Phone / অভিভাবকের মোবাইল",
            icon = Icons.Rounded.Phone,
            accentColor = SkyRoyalBlue,
            keyboardType = KeyboardType.Phone,
            testTag = "admission_guardian_phone",
          )
        }

        // Section 3: Quran Course, Batch, Academic Year & Consent
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(SkyRoyalBlue, AquaCyan, BrightGreen),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "3. Course & Consent (কোর্স ও ঘোষণা)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Text(
              text = "Browse Courses",
              color = SkyRoyalBlue,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.clickable(onClick = onOpenCourses).padding(4.dp),
            )
          }
          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AcademyUiCatalog.courses.forEach { course ->
              AdmissionChoicePill(
                label = "${course.title} (${course.titleBn})",
                selected = selectedCourse == course.title,
                color = course.gradientStart,
                onClick = { selectedCourse = course.title },
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Preferred Batch Timing & Academic Year",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            batchOptions.forEachIndexed { idx, batch ->
              val color = listOf(BrightGreen, SunsetOrange, ElectricViolet)[idx]
              AdmissionChoicePill(
                label = batch,
                selected = selectedBatch == batch,
                color = color,
                onClick = { selectedBatch = batch },
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            yearOptions.forEach { year ->
              AdmissionChoicePill(
                label = "$year (${AcademicYearCatalog.toBengaliDigits(year)})",
                selected = academicYear == year,
                color = RoyalPurple,
                onClick = { academicYear = year },
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = BrightGreen.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, BrightGreen.copy(alpha = 0.35f)),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { consentAccepted = !consentAccepted }
                .testTag("admission_consent_row"),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(
                checked = consentAccepted,
                onCheckedChange = { consentAccepted = it },
                colors = CheckboxDefaults.colors(checkedColor = BrightGreen),
                modifier = Modifier.testTag("admission_consent_checkbox"),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  "I confirm the applicant is female and agree to Maryam Adorso Academy's rules. " +
                    "(আমি নিশ্চিত করছি আবেদনকারী একজন মহিলা শিক্ষার্থী এবং একাডেমির নিয়মাবলী মেনে চলবে।)",
                style = MaterialTheme.typography.bodySmall,
                color = InkPrimary,
              )
            }
          }

          if (feedback != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val bannerColor = if (feedback.isError) VibrantRed else BrightGreen
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = bannerColor.copy(alpha = 0.1f),
              border = BorderStroke(1.2.dp, bannerColor.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = feedback.messageEn,
                  color = bannerColor,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = feedback.messageBn,
                  color = bannerColor,
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          if (isSubmitting) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrightGreen)
              Spacer(modifier = Modifier.width(10.dp))
              Text("Submitting application...", color = InkSecondary)
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ColorfulGradientButton(
                text = "Save Draft",
                onClick = {
                  onSaveDraft(
                    studentName,
                    fatherName,
                    dateOfBirth,
                    permanentAddress,
                    presentAddress,
                    mobileNumber,
                    email,
                    selectedCourse,
                    selectedBatch,
                    guardianName,
                    guardianPhone,
                    consentAccepted,
                    academicYear,
                  )
                },
                testTag = "admission_save_draft_button",
                gradientColors = listOf(RoyalPurple, ElectricViolet),
                leadingIcon = {
                  Icon(imageVector = Icons.Rounded.Save, contentDescription = null, tint = PureWhite)
                },
                modifier = Modifier.weight(0.44f),
              )

              ColorfulGradientButton(
                text = if (isFirebaseReady && signedInProfile != null) "Submit Form" else "Sign In & Submit",
                onClick = {
                  if (isFirebaseReady && signedInProfile == null) {
                    showLoginPromptDialog = true
                  } else {
                    onSubmitAdmission(
                      signedInProfile,
                      studentName,
                      fatherName,
                      dateOfBirth,
                      permanentAddress,
                      presentAddress,
                      mobileNumber,
                      email,
                      selectedCourse,
                      selectedBatch,
                      guardianName,
                      guardianPhone,
                      GenderPolicy.FEMALE_KEY,
                      consentAccepted,
                      academicYear,
                    )
                  }
                },
                testTag = "admission_submit_button",
                gradientColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = PureWhite,
                  )
                },
                modifier = Modifier.weight(0.56f),
              )
            }
          }
        }
      }
    }

    if (showLoginPromptDialog) {
      AlertDialog(
        onDismissRequest = { showLoginPromptDialog = false },
        confirmButton = {
          TextButton(
            onClick = {
              showLoginPromptDialog = false
              onOpenLogin()
            }
          ) {
            Text("Go to Login", color = SkyRoyalBlue, fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          TextButton(onClick = { showLoginPromptDialog = false }) { Text("Stay on Form") }
        },
        title = { Text("Account Sign-In Required / লগইন প্রয়োজন") },
        text = {
          Text(
            "You can save your application as a Draft right now. To submit directly to Cloud Firestore, please sign in with your Student or Guardian account first."
          )
        },
      )
    }
  }
}

@Composable
private fun AdmissionInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  placeholder: String = "",
  keyboardType: KeyboardType = KeyboardType.Text,
  testTag: String = "",
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder) }) else null,
    leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = accentColor) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    shape = RoundedCornerShape(18.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentColor,
        unfocusedBorderColor = BorderSoft,
        focusedContainerColor = PureWhite,
        unfocusedContainerColor = PureWhite,
      ),
    modifier = modifier.fillMaxWidth().let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
  )
}

@Composable
private fun AdmissionChoicePill(
  label: String,
  selected: Boolean,
  color: Color,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(50),
    color = if (selected) color else color.copy(alpha = 0.08f),
    border = BorderStroke(1.5.dp, color.copy(alpha = if (selected) 1f else 0.45f)),
  ) {
    Text(
      text = label,
      color = if (selected) PureWhite else color,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
    )
  }
}
