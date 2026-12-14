package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AcademyUiCatalog
import com.example.model.ChatThreadPreview
import com.example.model.ConversationThread
import com.example.model.ExamGrade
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
import kotlin.math.roundToInt

@Composable
fun ResultsScreen(
  unreadNotifications: Int,
  portalState: StudentPortalUiState = StudentPortalUiState(),
  onOpenStudentDashboard: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val isLive = portalState.isSignedIn
  val avgText =
    if (isLive) {
      val avg = portalState.averageExamPercentage
      if (portalState.examResults.isEmpty()) "No Exams Yet"
      else "${avg.roundToInt()}% • ${ExamGrade.fromPercentage(avg.toDouble()).titleEn}"
    } else {
      "92.3% • Mumtaz (Preview)"
    }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Results & Progress",
        subtitle = if (isLive) "ফলাফল ও মূল্যায়ন • Live Portal" else "ফলাফল ও মূল্যায়ন • UI Preview",
        onNotificationsClick = onOpenNotifications,
        unreadNotificationCount = unreadNotifications,
        gradientColors = listOf(SunsetOrange, VibrantRed, BlossomPink),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Overall Performance Card
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .shadow(
                10.dp,
                RoundedCornerShape(26.dp),
                ambientColor = SunsetOrange.copy(alpha = 0.3f),
              )
              .clip(RoundedCornerShape(26.dp))
              .background(Brush.linearGradient(listOf(SunsetOrange, VibrantRed, BlossomPink)))
              .padding(18.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "Overall Term Performance",
                  color = PureWhite.copy(alpha = 0.9f),
                  style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = avgText,
                  color = PureWhite,
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.ExtraBold,
                )
              }
              Box(
                modifier =
                  Modifier.size(52.dp).clip(CircleShape).background(PureWhite.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.EmojiEvents,
                  contentDescription = null,
                  tint = SunnyYellow,
                  modifier = Modifier.size(28.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text =
                if (isLive) "Year ${portalState.selectedAcademicYear} • ${portalState.examResults.size} published exam(s)"
                else "Sign in to load your live examination marks & certificates.",
              color = PureWhite.copy(alpha = 0.92f),
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }

        ColorfulGradientButton(
          text = "Open Full Student Dashboard",
          onClick = onOpenStudentDashboard,
          testTag = "results_open_dashboard_button",
          gradientColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
          leadingIcon = { Icon(Icons.Rounded.Dashboard, null, tint = PureWhite) },
          modifier = Modifier.fillMaxWidth(),
        )

        Text(
          text = "Subject Evaluations",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )

        if (isLive) {
          PortalSectionStateBox(
            isLoading = portalState.isLoading,
            errorMessage = portalState.sectionErrors["results"],
            isEmpty = portalState.examResults.isEmpty(),
            emptyTitleEn = "No examination marks published for ${portalState.selectedAcademicYear} yet.",
            emptyTitleBn = "এখনও কোনো পরীক্ষার ফলাফল প্রকাশিত হয়নি।",
            accentColor = SunsetOrange,
          )
          portalState.examResults.forEach { res ->
            val pct = res.percentage().toFloat().coerceIn(0f, 100f)
            FloralBorderCard(
              modifier = Modifier.fillMaxWidth(),
              borderColors = listOf(BrightGreen, AquaCyan),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = res.examTitleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                  )
                  Text(
                    text = res.examTitleBn.ifBlank { res.courseId },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                  )
                }
                Surface(shape = RoundedCornerShape(50), color = BrightGreen.copy(alpha = 0.14f)) {
                  Text(
                    text = "${res.marksObtained}/${res.totalMarks} • ${res.gradeLabelEn}",
                    color = BrightGreen,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(10.dp))
              LinearProgressIndicator(
                progress = { pct / 100f },
                color = BrightGreen,
                trackColor = BrightGreen.copy(alpha = 0.15f),
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
              )
              if (res.remarksEn.isNotBlank() || res.remarksBn.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = listOf(res.remarksEn, res.remarksBn).filter { it.isNotBlank() }.joinToString(" / "),
                  style = MaterialTheme.typography.bodySmall,
                  color = InkSecondary,
                )
              }
            }
          }
        } else {
          AcademyUiCatalog.results.forEach { item ->
            FloralBorderCard(
              modifier = Modifier.fillMaxWidth(),
              borderColors = listOf(item.accentColor, AquaCyan),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.subject,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                  )
                  Text(
                    text = item.teacher,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                  )
                }
                Surface(shape = RoundedCornerShape(50), color = item.accentColor.copy(alpha = 0.14f)) {
                  Text(
                    text = "${item.scorePercent}% • ${item.grade}",
                    color = item.accentColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(10.dp))
              LinearProgressIndicator(
                progress = { item.scorePercent / 100f },
                color = item.accentColor,
                trackColor = item.accentColor.copy(alpha = 0.15f),
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = item.remarks,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
          }
        }

        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(BrightGreen, SkyRoyalBlue),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = null,
              tint = BrightGreen,
              modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Certificate Readiness",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Text(
                text =
                  if (isLive && portalState.certificates.any { !it.isRevoked }) {
                    val cert = portalState.certificates.first { !it.isRevoked }
                    "Issued: #${cert.certificateNumber} (${cert.courseTitleEn})"
                  } else if (isLive && portalState.isCertificateEligible) {
                    "Eligible! Admin may issue your official academy certificate."
                  } else {
                    "Certificates unlock upon >=75% attendance and >=70% final evaluation."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(92.dp))
      }
    }
  }
}

@Composable
fun ChatScreen(
  unreadNotifications: Int,
  portalState: StudentPortalUiState = StudentPortalUiState(),
  onSelectThread: (ConversationThread) -> Unit = {},
  onSendDirectMessage: (String) -> Unit = {},
  onDismissBanner: () -> Unit = {},
  onOpenNotifications: () -> Unit,
) {
  val isLive = portalState.isSignedIn
  var selectedPreviewThread by remember { mutableStateOf(AcademyUiCatalog.chats.first()) }
  var draftMessage by remember { mutableStateOf("") }
  val previewMessages = remember {
    mutableStateListOf(
      "Ustad" to "Assalamu Alaikum! Please review Surah Al-Mulk Ayah 1–10 before today's class.",
      "You" to "Wa Alaikumussalam Ustadha! Ready for the 4:00 PM recitation session.",
    )
  }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Academy Chat",
        subtitle = if (isLive) "উস্তাদ ও শিক্ষার্থী বার্তা • Live Messaging" else "উস্তাদ ও ক্লাস মেসেজ • UI Preview",
        onNotificationsClick = onOpenNotifications,
        unreadNotificationCount = unreadNotifications,
        gradientColors = listOf(BlossomPink, ElectricViolet, SkyRoyalBlue),
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 104.dp),
      ) {
        item {
          PortalFeedbackBannerCard(
            banner = portalState.actionBanner,
            onDismiss = onDismissBanner,
          )
        }

        if (isLive) {
          item {
            PortalSectionStateBox(
              isLoading = portalState.isLoading,
              errorMessage = portalState.sectionErrors["chat"] ?: portalState.sectionErrors["chat_messages"],
              isEmpty = portalState.threads.isEmpty(),
              emptyTitleEn = "No Ustadha conversation threads assigned yet.",
              emptyTitleBn = "এখনও কোনো শিক্ষিকা-শিক্ষার্থী চ্যাট শুরু হয়নি।",
              accentColor = BlossomPink,
            )
          }
        }

        item {
          FloralBorderCard(
            modifier = Modifier.fillMaxWidth(),
            borderColors = listOf(BlossomPink, ElectricViolet, AquaCyan),
          ) {
            val headerName =
              if (isLive) portalState.selectedThread?.teacherName?.ifBlank { "Teacher Thread" } ?: "Select a Thread"
              else selectedPreviewThread.senderName
            val headerRole =
              if (isLive) "Student–Teacher Direct Messaging"
              else "${selectedPreviewThread.senderRole} • Local UI Preview"

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier.size(40.dp)
                      .clip(CircleShape)
                      .background(BlossomPink.copy(alpha = 0.16f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Forum,
                    contentDescription = null,
                    tint = BlossomPink,
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = headerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                  )
                  Text(
                    text = headerRole,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              if (isLive) {
                portalState.selectedThreadMessages.forEach { msg ->
                  val isMine = msg.senderUid == portalState.authProfile?.uid
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                  ) {
                    Surface(
                      shape = RoundedCornerShape(18.dp),
                      color = if (isMine) SkyRoyalBlue else BrightGreen.copy(alpha = 0.12f),
                      border =
                        if (isMine) null else BorderStroke(1.dp, BrightGreen.copy(alpha = 0.35f)),
                    ) {
                      Text(
                        text = msg.body,
                        color = if (isMine) PureWhite else InkPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      )
                    }
                  }
                }
              } else {
                previewMessages.forEach { (sender, body) ->
                  val isMine = sender == "You"
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                  ) {
                    Surface(
                      shape = RoundedCornerShape(18.dp),
                      color = if (isMine) SkyRoyalBlue else BrightGreen.copy(alpha = 0.12f),
                      border =
                        if (isMine) null else BorderStroke(1.dp, BrightGreen.copy(alpha = 0.35f)),
                    ) {
                      Text(
                        text = body,
                        color = if (isMine) PureWhite else InkPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      )
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = draftMessage,
                onValueChange = { draftMessage = it },
                placeholder = { Text(if (isLive) "Message your teacher..." else "Type a message preview...") },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BlossomPink,
                    unfocusedBorderColor = BorderSoft,
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                  ),
                modifier = Modifier.weight(1f).testTag("chat_message_input"),
              )
              Spacer(modifier = Modifier.width(8.dp))
              IconButton(
                onClick = {
                  val trimmed = draftMessage.trim()
                  if (trimmed.isNotEmpty()) {
                    if (isLive) onSendDirectMessage(trimmed)
                    else previewMessages.add("You" to trimmed)
                    draftMessage = ""
                  }
                },
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(BlossomPink, ElectricViolet)))
                    .testTag("chat_send_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = "Send message",
                  tint = PureWhite,
                )
              }
            }
          }
        }

        item {
          Text(
            text = "Class & Ustad Channels",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
        }

        if (isLive) {
          items(portalState.threads, key = { it.id }) { thread ->
            ChatThreadRowCard(
              thread =
                ChatThreadPreview(
                  id = thread.id,
                  senderName = thread.teacherName.ifBlank { thread.studentName },
                  senderRole = "Assigned Instructor",
                  lastMessage = thread.lastMessagePreview,
                  timeLabel = "Live",
                  unreadCount = thread.unreadCountForStudent,
                  accentColor = BlossomPink,
                ),
              isSelected = thread.id == portalState.selectedThread?.id,
              onClick = { onSelectThread(thread) },
            )
          }
        } else {
          items(AcademyUiCatalog.chats, key = { it.id }) { thread ->
            ChatThreadRowCard(
              thread = thread,
              isSelected = thread.id == selectedPreviewThread.id,
              onClick = { selectedPreviewThread = thread },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChatThreadRowCard(
  thread: ChatThreadPreview,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  FloralBorderCard(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("chat_thread_${thread.id}"),
    borderColors =
      if (isSelected) listOf(thread.accentColor, BlossomPink, ElectricViolet)
      else listOf(thread.accentColor.copy(alpha = 0.45f), BorderSoft),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(thread.accentColor, RoyalPurple))),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = thread.senderName.take(1),
          color = PureWhite,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleMedium,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = thread.senderName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Text(text = thread.timeLabel, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = thread.lastMessage,
          style = MaterialTheme.typography.bodySmall,
          color = InkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (thread.unreadCount > 0) {
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          modifier = Modifier.size(22.dp).clip(CircleShape).background(VibrantRed),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = thread.unreadCount.toString(),
            color = PureWhite,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
