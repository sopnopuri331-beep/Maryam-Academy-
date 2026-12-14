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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AppRegistration
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.AuthUiState
import com.example.model.FirebaseConnectionState
import com.example.model.UserRole
import com.example.ui.components.AcademyBilingualTitleBlock
import com.example.ui.components.AcademyLogoBadge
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

@Composable
fun LoginScreen(
  connectionState: FirebaseConnectionState,
  authState: AuthUiState,
  isBusy: Boolean,
  actionMessage: String?,
  onSignInEmail: (String, String, UserRole) -> Unit,
  onSendPasswordReset: (String) -> Unit,
  onClearMessage: () -> Unit,
  onBackClick: () -> Unit,
  onAuthenticatedSuccess: () -> Unit,
  onPreviewDashboardUi: () -> Unit,
  onNavigateToRegister: () -> Unit,
  onOpenDiagnostics: () -> Unit,
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var rememberMe by remember { mutableStateOf(true) }
  var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
  var validationError by remember { mutableStateOf<String?>(null) }
  var showForgotDialog by remember { mutableStateOf(false) }

  LaunchedEffect(authState) {
    if (authState is AuthUiState.Authenticated) {
      onAuthenticatedSuccess()
    }
  }

  val roleColors =
    mapOf(
      UserRole.SUPER_ADMIN to VibrantRed,
      UserRole.ADMIN to SunsetOrange,
      UserRole.FEMALE_TEACHER to BlossomPink,
      UserRole.STUDENT to BrightGreen,
    )

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Academy Login",
        subtitle = "ইমেইল ও পাসওয়ার্ড লগইন • Role-Based Access",
        onBackClick = onBackClick,
        gradientColors = listOf(SkyRoyalBlue, ElectricViolet, BlossomPink),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        AcademyLogoBadge(size = 76.dp)
        Spacer(modifier = Modifier.height(8.dp))
        AcademyBilingualTitleBlock(darkText = true)
        Spacer(modifier = Modifier.height(12.dp))

        FirebaseStatusChip(
          connectionState = connectionState,
          onClick = onOpenDiagnostics,
        )
        Spacer(modifier = Modifier.height(12.dp))

        FloralBorderCard(
          modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
          borderColors = listOf(SkyRoyalBlue, RoyalPurple, BlossomPink, AquaCyan),
        ) {
          Text(
            text = "Select Portal Role",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text = "Email/Password sign-in verifies your role against Firestore.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            UserRole.entries.forEach { role ->
              val color = roleColors[role] ?: SkyRoyalBlue
              ChoiceChipPill(
                label = role.displayName,
                selected = selectedRole == role,
                color = color,
                onClick = {
                  selectedRole = role
                  onClearMessage()
                },
                testTag = "login_role_${role.firestoreKey}",
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          AcademyInputField(
            value = email,
            onValueChange = {
              email = it
              validationError = null
              onClearMessage()
            },
            label = "Email Address",
            icon = Icons.Rounded.Email,
            accentColor = SkyRoyalBlue,
            keyboardType = KeyboardType.Email,
            testTag = "login_email_input",
          )

          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = password,
            onValueChange = {
              password = it
              validationError = null
              onClearMessage()
            },
            label = { Text("Password") },
            leadingIcon = {
              Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = RoyalPurple)
            },
            trailingIcon = {
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  imageVector =
                    if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = if (passwordVisible) "Hide password" else "Show password",
                  tint = RoyalPurple,
                )
              }
            },
            visualTransformation =
              if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalPurple,
                unfocusedBorderColor = BorderSoft,
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
              ),
            modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
          )

          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                colors = CheckboxDefaults.colors(checkedColor = BrightGreen),
              )
              Text(
                text = "Keep session",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
            Text(
              text = "Forgot Password?",
              color = BlossomPink,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.clickable { showForgotDialog = true }.padding(6.dp),
            )
          }

          val displayError =
            validationError
              ?: actionMessage
              ?: (authState as? AuthUiState.Error)?.message

          if (!displayError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = VibrantRed.copy(alpha = 0.1f),
              border = BorderStroke(1.dp, VibrantRed.copy(alpha = 0.35f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = displayError,
                color = VibrantRed,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(10.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          if (isBusy) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(24.dp), color = SkyRoyalBlue)
              Spacer(modifier = Modifier.width(10.dp))
              Text("Verifying credentials...", color = InkSecondary)
            }
          } else {
            ColorfulGradientButton(
              text = "Sign In (${selectedRole.displayName})",
              onClick = {
                if (email.isBlank() || password.isBlank()) {
                  validationError = "Please enter both Email Address and Password."
                } else {
                  onSignInEmail(email, password, selectedRole)
                }
              },
              testTag = "login_submit_button",
              gradientColors = listOf(SkyRoyalBlue, ElectricViolet, BlossomPink),
              leadingIcon = {
                Icon(imageVector = Icons.Rounded.Login, contentDescription = null, tint = PureWhite)
              },
              modifier = Modifier.fillMaxWidth(),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onPreviewDashboardUi)
                .testTag("login_preview_dashboard_button"),
            shape = RoundedCornerShape(18.dp),
            color = BrightGreen.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, BrightGreen.copy(alpha = 0.45f)),
          ) {
            Text(
              text = "Preview Student Dashboard UI (Offline Layout Only)",
              color = BrightGreen,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "New student? ",
              style = MaterialTheme.typography.bodyMedium,
              color = InkSecondary,
            )
            Text(
              text = "Create Account",
              color = BrightGreen,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              modifier =
                Modifier.clickable(onClick = onNavigateToRegister)
                  .padding(4.dp)
                  .testTag("login_to_register_link"),
            )
          }
        }
      }
    }

    if (showForgotDialog) {
      AlertDialog(
        onDismissRequest = { showForgotDialog = false },
        confirmButton = {
          TextButton(
            onClick = {
              onSendPasswordReset(email)
              showForgotDialog = false
            }
          ) {
            Text("Send Reset Email", color = SkyRoyalBlue, fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          TextButton(onClick = { showForgotDialog = false }) { Text("Cancel") }
        },
        title = { Text("Reset Password") },
        text = {
          Text(
            if (email.isBlank()) {
              "Enter your email address in the Login field first, then tap Send Reset Email once Firebase is linked."
            } else {
              "Send a Firebase password reset link to ${email.trim()}?"
            }
          )
        },
      )
    }
  }
}

@Composable
fun RegisterScreen(
  connectionState: FirebaseConnectionState,
  authState: AuthUiState,
  isBusy: Boolean,
  actionMessage: String?,
  onRegisterStudent: (String, String, String, String) -> Unit,
  onClearMessage: () -> Unit,
  onBackClick: () -> Unit,
  onAuthenticatedSuccess: () -> Unit,
  onPreviewDashboardUi: () -> Unit,
  onNavigateToLogin: () -> Unit,
  onOpenDiagnostics: () -> Unit,
) {
  var fullName by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(authState) {
    if (authState is AuthUiState.Authenticated) {
      onAuthenticatedSuccess()
    }
  }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Create Student Account",
        subtitle = "নতুন শিক্ষার্থী নিবন্ধন • Email/Password",
        onBackClick = onBackClick,
        gradientColors = listOf(BrightGreen, AquaCyan, RoyalPurple),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        FirebaseStatusChip(
          connectionState = connectionState,
          onClick = onOpenDiagnostics,
        )
        Spacer(modifier = Modifier.height(12.dp))

        FloralBorderCard(
          modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
          borderColors = listOf(BrightGreen, AquaCyan, BlossomPink, SunsetOrange),
        ) {
          Text(
            text = "Join MARYAM ADORSO ACADEMY",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text =
              "Self-registration creates a Student profile. Female Teacher, Admin, and Super Admin roles are provisioned by Academy Administration.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )

          Spacer(modifier = Modifier.height(12.dp))
          AcademyInputField(
            value = fullName,
            onValueChange = {
              fullName = it
              errorMessage = null
              onClearMessage()
            },
            label = "Student Full Name",
            icon = Icons.Rounded.Person,
            accentColor = BrightGreen,
            testTag = "register_name_input",
          )
          Spacer(modifier = Modifier.height(10.dp))
          AcademyInputField(
            value = email,
            onValueChange = {
              email = it
              errorMessage = null
              onClearMessage()
            },
            label = "Email Address",
            icon = Icons.Rounded.Email,
            accentColor = SkyRoyalBlue,
            keyboardType = KeyboardType.Email,
            testTag = "register_email_input",
          )
          Spacer(modifier = Modifier.height(10.dp))
          AcademyInputField(
            value = phone,
            onValueChange = { phone = it },
            label = "Phone Number",
            icon = Icons.Rounded.Phone,
            accentColor = SunsetOrange,
            keyboardType = KeyboardType.Phone,
            testTag = "register_phone_input",
          )
          Spacer(modifier = Modifier.height(10.dp))
          AcademyInputField(
            value = password,
            onValueChange = {
              password = it
              errorMessage = null
              onClearMessage()
            },
            label = "Create Password (min 6 chars)",
            icon = Icons.Rounded.Lock,
            accentColor = ElectricViolet,
            isPassword = true,
            testTag = "register_password_input",
          )

          val displayError = errorMessage ?: actionMessage
          if (!displayError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = VibrantRed.copy(alpha = 0.1f),
              border = BorderStroke(1.dp, VibrantRed.copy(alpha = 0.35f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = displayError,
                color = VibrantRed,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(10.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          if (isBusy) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrightGreen)
              Spacer(modifier = Modifier.width(10.dp))
              Text("Creating account...", color = InkSecondary)
            }
          } else {
            ColorfulGradientButton(
              text = "Register Student Account",
              onClick = {
                if (fullName.isBlank() || email.isBlank() || password.length < 6) {
                  errorMessage = "Enter name, email, and a password with at least 6 characters."
                } else {
                  onRegisterStudent(fullName, email, phone, password)
                }
              },
              testTag = "register_submit_button",
              gradientColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.AppRegistration,
                  contentDescription = null,
                  tint = PureWhite,
                )
              },
              modifier = Modifier.fillMaxWidth(),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onPreviewDashboardUi)
                .testTag("register_preview_dashboard_button"),
            shape = RoundedCornerShape(18.dp),
            color = SkyRoyalBlue.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, SkyRoyalBlue.copy(alpha = 0.4f)),
          ) {
            Text(
              text = "Preview Student Dashboard UI (Offline Layout Only)",
              color = SkyRoyalBlue,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Already registered? ",
              style = MaterialTheme.typography.bodyMedium,
              color = InkSecondary,
            )
            Text(
              text = "Login",
              color = SkyRoyalBlue,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              modifier =
                Modifier.clickable(onClick = onNavigateToLogin)
                  .padding(4.dp)
                  .testTag("register_to_login_link"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FirebaseStatusChip(
  connectionState: FirebaseConnectionState,
  onClick: () -> Unit,
) {
  val isReady = connectionState is FirebaseConnectionState.Configured
  val color = if (isReady) BrightGreen else SunsetOrange
  val label =
    when (connectionState) {
      is FirebaseConnectionState.Configured ->
        "Firebase Ready • Project: ${connectionState.projectId}"
      FirebaseConnectionState.MissingConfigFile ->
        "Firebase Config Pending • Tap to Check"
    }

  Surface(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .testTag("firebase_status_chip"),
    shape = RoundedCornerShape(50),
    color = PureWhite,
    border = BorderStroke(1.2.dp, color.copy(alpha = 0.6f)),
    shadowElevation = 3.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (isReady) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        color = color,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun AcademyInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  keyboardType: KeyboardType = KeyboardType.Text,
  isPassword: Boolean = false,
  testTag: String = "",
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = accentColor) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    visualTransformation =
      if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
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
private fun ChoiceChipPill(
  label: String,
  selected: Boolean,
  color: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "",
) {
  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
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
