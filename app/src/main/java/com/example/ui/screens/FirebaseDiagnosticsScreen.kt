package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.FirebaseConnectionState
import com.example.ui.components.AcademyTopHeader
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.IslamicFloralBackdrop
import com.example.ui.theme.AquaCyan
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BrightGreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed

/**
 * Read-only configuration diagnostics screen.
 * Performs zero live Firebase reads/writes and never exposes API keys or secrets.
 */
@Composable
fun FirebaseDiagnosticsScreen(
  connectionState: FirebaseConnectionState,
  onRefreshStatus: () -> Unit,
  onBackClick: () -> Unit,
) {
  val isConfigured = connectionState is FirebaseConnectionState.Configured
  val projectIdText =
    when (connectionState) {
      is FirebaseConnectionState.Configured -> connectionState.projectId
      FirebaseConnectionState.MissingConfigFile -> "Unverified (waiting for google-services.json)"
    }
  val databaseIdText =
    when (connectionState) {
      is FirebaseConnectionState.Configured -> connectionState.databaseId
      FirebaseConnectionState.MissingConfigFile -> "Supports (default) & custom named ID"
    }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Firebase Config Check",
        subtitle = "নিরাপদ সংযোগ যাচাই • Read-Only Diagnostics",
        onBackClick = onBackClick,
        gradientColors = listOf(SkyRoyalBlue, ElectricViolet, AquaCyan),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors =
            if (isConfigured) listOf(BrightGreen, AquaCyan)
            else listOf(SunsetOrange, VibrantRed, BlossomPink),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isConfigured) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
              contentDescription = null,
              tint = if (isConfigured) BrightGreen else SunsetOrange,
              modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text =
                  if (isConfigured) "Firebase Configuration Detected"
                  else "Awaiting Existing google-services.json",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Text(
                text =
                  if (isConfigured) "Ready for verified read-only connection checks."
                  else "No live Firebase requests are made until you provide app/google-services.json.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
          }
        }

        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(SkyRoyalBlue, RoyalPurple, BrightGreen),
        ) {
          Text(
            text = "Verification Checklist",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(10.dp))

          DiagnosticRow(
            icon = Icons.Rounded.CheckCircle,
            label = "Required Android Package Name",
            value = BuildConfig.APPLICATION_ID,
            accent = BrightGreen,
          )
          DiagnosticRow(
            icon = if (isConfigured) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
            label = "app/google-services.json Status",
            value = if (isConfigured) "Present & parsed" else "Missing (not uploaded yet)",
            accent = if (isConfigured) BrightGreen else VibrantRed,
          )
          DiagnosticRow(
            icon = Icons.Rounded.Info,
            label = "Firebase Project ID",
            value = projectIdText,
            accent = SkyRoyalBlue,
          )
          DiagnosticRow(
            icon = Icons.Rounded.Storage,
            label = "Firestore Database ID",
            value = databaseIdText,
            accent = RoyalPurple,
          )
          DiagnosticRow(
            icon = Icons.Rounded.Lock,
            label = "Auth & Google Sign-In Policy",
            value = "Email/Password enabled • Google Sign-In excluded",
            accent = BlossomPink,
          )
        }

        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(AquaCyan, SkyRoyalBlue),
        ) {
          Text(
            text = "Project ID vs Firestore Database ID",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "• Firebase Project ID identifies your overall Firebase project (found inside google-services.json under project_info.project_id).\n" +
                "• Firestore Database ID identifies a specific Firestore database inside that project — usually \"(default)\" on Spark Free Plan, or a custom name if you created a named database.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }

        ColorfulGradientButton(
          text = "Re-check Local Config Status",
          onClick = onRefreshStatus,
          testTag = "diagnostics_refresh_button",
          gradientColors = listOf(SkyRoyalBlue, AquaCyan, BrightGreen),
          leadingIcon = {
            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, tint = PureWhite)
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun DiagnosticRow(
  icon: ImageVector,
  label: String,
  value: String,
  accent: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    shape = RoundedCornerShape(14.dp),
    color = accent.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = accent,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.bodyMedium,
          color = InkPrimary,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}
