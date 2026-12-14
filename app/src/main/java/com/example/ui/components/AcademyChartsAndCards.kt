package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcademicYearCatalog
import com.example.model.ClassScheduleRecord
import com.example.model.NoticeAnnouncement
import com.example.model.StudentExamResult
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
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import java.util.Calendar

data class PortalFeedbackBanner(
  val isError: Boolean,
  val messageEn: String,
  val messageBn: String,
)

data class BarChartEntry(
  val label: String,
  val valuePercent: Float,
  val valueLabel: String,
  val color: Color,
)

@Composable
fun PortalFeedbackBannerCard(
  banner: PortalFeedbackBanner?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (banner == null) return
  val accent = if (banner.isError) VibrantRed else BrightGreen
  val icon = if (banner.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle

  Surface(
    modifier = modifier.fillMaxWidth().testTag("portal_feedback_banner"),
    shape = RoundedCornerShape(18.dp),
    color = accent.copy(alpha = 0.11f),
    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = banner.messageEn,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )
        Text(
          text = banner.messageBn,
          fontFamily = BengaliFontFamily,
          fontSize = 11.5.sp,
          color = accent,
        )
      }
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize().size(36.dp),
      ) {
        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Dismiss message", tint = accent)
      }
    }
  }
}

@Composable
fun PortalSectionStateBox(
  isLoading: Boolean,
  errorMessage: String?,
  isEmpty: Boolean,
  emptyTitleEn: String,
  emptyTitleBn: String,
  accentColor: Color = SkyRoyalBlue,
  modifier: Modifier = Modifier,
) {
  when {
    isLoading -> {
      Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = accentColor.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          CircularProgressIndicator(
            color = accentColor,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Loading live academy records...",
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
    !errorMessage.isNullOrBlank() -> {
      Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = VibrantRed.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, VibrantRed.copy(alpha = 0.38f)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = VibrantRed,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Backend Access / Sync Notice",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = VibrantRed,
            )
            Text(
              text = errorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = InkPrimary,
            )
          }
        }
      }
    }
    isEmpty -> {
      Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = accentColor.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = emptyTitleEn,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = InkPrimary,
            )
            Text(
              text = emptyTitleBn,
              fontFamily = BengaliFontFamily,
              fontSize = 11.5.sp,
              color = InkSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
fun CircularPercentageRingChart(
  percentage: Float,
  primaryColor: Color,
  secondaryColor: Color,
  centerLabel: String,
  caption: String,
  modifier: Modifier = Modifier,
) {
  val clamped = percentage.coerceIn(0f, 100f)
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
        val strokePx = 10.dp.toPx()
        drawArc(
          color = primaryColor.copy(alpha = 0.16f),
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
          brush = Brush.sweepGradient(listOf(primaryColor, secondaryColor, primaryColor)),
          startAngle = -90f,
          sweepAngle = (clamped / 100f) * 360f,
          useCenter = false,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
      }
      Text(
        text = centerLabel,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = InkPrimary,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = caption,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = InkSecondary,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
fun MultiMetricBarChart(
  entries: List<BarChartEntry>,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  FloralBorderCard(
    modifier = modifier.fillMaxWidth(),
    borderColors = listOf(SkyRoyalBlue, AquaCyan, BrightGreen),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = InkPrimary,
    )
    Text(
      text = subtitle,
      fontFamily = BengaliFontFamily,
      fontSize = 12.sp,
      color = InkSecondary,
    )
    Spacer(modifier = Modifier.height(12.dp))
    if (entries.isEmpty()) {
      Text(
        text = "No metrics available yet to plot chart.",
        style = MaterialTheme.typography.bodySmall,
        color = InkMuted,
      )
    } else {
      val shown = entries.take(6)
      Canvas(modifier = Modifier.fillMaxWidth().height(132.dp)) {
        val gridLines = 4
        for (i in 0..gridLines) {
          val y = size.height * (i.toFloat() / gridLines)
          drawLine(
            color = BorderSoft,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
          )
        }
        val slotWidth = size.width / shown.size.coerceAtLeast(1)
        val barWidth = (slotWidth * 0.48f).coerceAtLeast(14.dp.toPx())
        shown.forEachIndexed { idx, entry ->
          val ratio = (entry.valuePercent / 100f).coerceIn(0.04f, 1f)
          val barHeight = size.height * ratio
          val left = idx * slotWidth + (slotWidth - barWidth) / 2f
          val top = size.height - barHeight
          drawRoundRect(
            brush = Brush.verticalGradient(listOf(entry.color, entry.color.copy(alpha = 0.55f))),
            topLeft = Offset(left, top),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        shown.forEach { entry ->
          Column(
            modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = entry.valueLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.ExtraBold,
              color = entry.color,
              maxLines = 1,
            )
            Text(
              text = entry.label,
              style = MaterialTheme.typography.labelSmall,
              color = InkSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AcademicYearSelectorRow(
  selectedYear: Int,
  onYearSelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = listOf(BrightGreen, SkyRoyalBlue, BlossomPink, ElectricViolet, SunsetOrange, AquaCyan)
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AcademicYearCatalog.supportedYears.forEachIndexed { index, year ->
      val accent = palette[index % palette.size]
      val selected = year == selectedYear
      Surface(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable { onYearSelected(year) }
            .testTag("academic_year_chip_$year"),
        shape = RoundedCornerShape(50),
        color = if (selected) accent else PureWhite,
        border = BorderStroke(1.2.dp, if (selected) accent else BorderSoft),
      ) {
        Text(
          text = "$year (${AcademicYearCatalog.toBengaliDigits(year)})",
          color = if (selected) PureWhite else InkPrimary,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
fun AcademicCalendarSection(
  selectedYear: Int,
  schedules: List<ClassScheduleRecord>,
  examResults: List<StudentExamResult>,
  notices: List<NoticeAnnouncement>,
  modifier: Modifier = Modifier,
) {
  var selectedMonth by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
  val monthNames =
    listOf(
      "January • জানুয়ারি",
      "February • ফেব্রুয়ারি",
      "March • মার্চ",
      "April • এপ্রিল",
      "May • মে",
      "June • জুন",
      "July • জুলাই",
      "August • আগস্ট",
      "September • সেপ্টেম্বর",
      "October • অক্টোবর",
      "November • নভেম্বর",
      "December • ডিসেম্বর",
    )

  val calendar =
    remember(selectedYear, selectedMonth) {
      Calendar.getInstance().apply {
        set(Calendar.YEAR, selectedYear)
        set(Calendar.MONTH, selectedMonth)
        set(Calendar.DAY_OF_MONTH, 1)
      }
    }
  val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
  val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun
  val scheduledDayTokens =
    remember(schedules) {
      schedules.flatMap { it.daysOfWeek }.map { it.take(3).lowercase() }.toSet()
    }
  val weekHeader = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

  FloralBorderCard(
    modifier = modifier.fillMaxWidth().testTag("academic_calendar_card"),
    borderColors = listOf(ElectricViolet, BlossomPink, SunsetOrange),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.CalendarMonth,
          contentDescription = null,
          tint = ElectricViolet,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Academic Calendar ($selectedYear)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text = "শিক্ষাপঞ্জি ২০২৬–২০৫০",
            fontFamily = BengaliFontFamily,
            fontSize = 11.5.sp,
            color = InkSecondary,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { selectedMonth = if (selectedMonth == 0) 11 else selectedMonth - 1 },
          modifier = Modifier.minimumInteractiveComponentSize().size(38.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Previous month",
            tint = SkyRoyalBlue,
          )
        }
        IconButton(
          onClick = { selectedMonth = (selectedMonth + 1) % 12 },
          modifier = Modifier.minimumInteractiveComponentSize().size(38.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Next month",
            tint = SkyRoyalBlue,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = ElectricViolet.copy(alpha = 0.08f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = "${monthNames[selectedMonth]} $selectedYear",
        color = ElectricViolet,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(vertical = 7.dp),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
      weekHeader.forEach { day ->
        Text(
          text = day,
          modifier = Modifier.weight(1f),
          textAlign = TextAlign.Center,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = if (day == "Fri") VibrantRed else InkSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    val totalCells = firstDayOfWeek + daysInMonth
    val rows = (totalCells + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      for (row in 0 until rows) {
        Row(modifier = Modifier.fillMaxWidth()) {
          for (col in 0 until 7) {
            val cellIndex = row * 7 + col
            val dayNumber = cellIndex - firstDayOfWeek + 1
            if (dayNumber in 1..daysInMonth) {
              val weekdayToken = weekHeader[col].lowercase()
              val hasClass = weekdayToken in scheduledDayTokens
              val isFriday = col == 5
              val badgeColor =
                when {
                  isFriday -> SunnyYellow.copy(alpha = 0.28f)
                  hasClass -> BrightGreen.copy(alpha = 0.16f)
                  else -> Color.Transparent
                }
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(34.dp)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = dayNumber.toString(),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (hasClass) FontWeight.Bold else FontWeight.Normal,
                  color =
                    when {
                      isFriday -> SunsetOrange
                      hasClass -> BrightGreen
                      else -> InkPrimary
                    },
                )
              }
            } else {
              Spacer(modifier = Modifier.weight(1f).height(34.dp))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      CalendarLegendChip("Live Classes (${schedules.size})", BrightGreen)
      CalendarLegendChip("Exams (${examResults.size})", RoyalPurple)
      CalendarLegendChip("Notices (${notices.size})", BlossomPink)
    }
  }
}

@Composable
private fun CalendarLegendChip(text: String, color: Color) {
  Surface(
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
