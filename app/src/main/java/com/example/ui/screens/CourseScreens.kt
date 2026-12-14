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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AcademyUiCatalog
import com.example.model.QuranCourse
import com.example.ui.components.AcademyTopHeader
import com.example.ui.components.ColorfulGradientButton
import com.example.ui.components.FloralBorderCard
import com.example.ui.components.IslamicFloralBackdrop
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

@Composable
fun CourseListingScreen(
  unreadNotifications: Int,
  onOpenCourseDetails: (String) -> Unit,
  onOpenNotifications: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("All") }

  val categories =
    listOf(
      "All" to BrightGreen,
      "Qaida" to AquaCyan,
      "Nazera" to SkyRoyalBlue,
      "Hifz" to BlossomPink,
      "Tajweed" to SunsetOrange,
      "Tafsir" to RoyalPurple,
    )

  val filteredCourses =
    remember(searchQuery, selectedCategory) {
      AcademyUiCatalog.courses.filter { course ->
        val matchesCategory = selectedCategory == "All" || course.category == selectedCategory
        val matchesQuery =
          searchQuery.isBlank() ||
            course.title.contains(searchQuery, ignoreCase = true) ||
            course.titleBn.contains(searchQuery, ignoreCase = true) ||
            course.teacherName.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesQuery
      }
    }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = "Quran Courses",
        subtitle = "কুরআন ও তাজবীদ বিভাগসমূহ",
        onNotificationsClick = onOpenNotifications,
        unreadNotificationCount = unreadNotifications,
        gradientColors = listOf(SkyRoyalBlue, RoyalPurple, BlossomPink),
      )

      Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search Qaida, Nazera, Hifz, Ustad...") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = stringResource(id = R.string.cd_menu_search),
              tint = SkyRoyalBlue,
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(22.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = PureWhite,
              unfocusedContainerColor = PureWhite,
              focusedBorderColor = SkyRoyalBlue,
              unfocusedBorderColor = BorderSoft,
            ),
          modifier = Modifier.fillMaxWidth().testTag("courses_search_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          categories.forEach { (category, chipColor) ->
            val selected = selectedCategory == category
            Surface(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(50))
                  .clickable { selectedCategory = category }
                  .testTag("course_filter_$category"),
              shape = RoundedCornerShape(50),
              color = if (selected) chipColor else PureWhite,
              border = BorderStroke(1.5.dp, chipColor),
              shadowElevation = if (selected) 4.dp else 1.dp,
            ) {
              Text(
                text = category,
                color = if (selected) PureWhite else chipColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredCourses.isEmpty()) {
          FloralBorderCard(
            modifier = Modifier.fillMaxWidth(),
            borderColors = listOf(SunsetOrange, BlossomPink),
          ) {
            Text(
              text = "No matching courses found",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = InkPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Try clearing your search or selecting 'All' to view every Quran track.",
              style = MaterialTheme.typography.bodyMedium,
              color = InkSecondary,
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 104.dp),
          ) {
            items(filteredCourses, key = { it.id }) { course ->
              CourseCatalogCard(
                course = course,
                onClick = { onOpenCourseDetails(course.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CourseCatalogCard(
  course: QuranCourse,
  onClick: () -> Unit,
) {
  FloralBorderCard(
    modifier = Modifier.fillMaxWidth().testTag("course_card_${course.id}"),
    borderColors = listOf(course.gradientStart, course.gradientEnd, SunnyYellow),
    shadowColor = course.gradientStart.copy(alpha = 0.25f),
    onClick = onClick,
    contentPadding = PaddingValues(0.dp),
  ) {
    // Colorful gradient banner top
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(Brush.horizontalGradient(listOf(course.gradientStart, course.gradientEnd)))
          .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(50), color = PureWhite.copy(alpha = 0.25f)) {
            Text(
              text = "${course.category} • ${course.level}",
              color = PureWhite,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = course.title,
            color = PureWhite,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = course.titleBn,
            color = SunnyYellow,
            fontFamily = BengaliFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Box(
          modifier =
            Modifier.size(46.dp).clip(CircleShape).background(PureWhite.copy(alpha = 0.22f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoStories,
            contentDescription = null,
            tint = PureWhite,
          )
        }
      }
    }

    // White readable body
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = course.shortDescription,
        style = MaterialTheme.typography.bodyMedium,
        color = InkSecondary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = course.gradientStart,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = course.teacherName,
            style = MaterialTheme.typography.labelMedium,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(shape = RoundedCornerShape(12.dp), color = course.gradientStart.copy(alpha = 0.14f)) {
          Text(
            text = course.monthlyFee,
            color = course.gradientStart,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.AccessTime,
            contentDescription = null,
            tint = InkSecondary,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${course.duration} • ${course.schedule}",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "Details",
            color = course.gradientEnd,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = course.gradientEnd,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
fun CourseDetailsScreen(
  courseId: String,
  onBackClick: () -> Unit,
  onApplyAdmission: (String) -> Unit,
) {
  val course =
    remember(courseId) {
      AcademyUiCatalog.courses.firstOrNull { it.id == courseId } ?: AcademyUiCatalog.courses.first()
    }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = course.title,
        subtitle = course.titleBn,
        onBackClick = onBackClick,
        gradientColors = listOf(course.gradientStart, course.gradientEnd, ElectricViolet),
      )

      Column(
        modifier =
          Modifier.weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Overview Floral Card
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(course.gradientStart, course.gradientEnd, BlossomPink),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(shape = RoundedCornerShape(50), color = course.gradientStart.copy(alpha = 0.14f)) {
              Text(
                text = course.seatsLabel,
                color = course.gradientStart,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }
            Surface(shape = RoundedCornerShape(50), color = SunnyYellow.copy(alpha = 0.3f)) {
              Text(
                text = course.monthlyFee,
                color = InkPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Course Overview",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = course.shortDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
          )

          Spacer(modifier = Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CourseStatBadge("Duration", course.duration, SkyRoyalBlue, Modifier.weight(1f))
            CourseStatBadge("Level", course.level, BlossomPink, Modifier.weight(1f))
            CourseStatBadge("Timing", course.schedule, SunsetOrange, Modifier.weight(1f))
          }
        }

        // Instructor Card
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(AquaCyan, BrightGreen),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier =
                Modifier.size(48.dp)
                  .clip(CircleShape)
                  .background(Brush.linearGradient(listOf(BrightGreen, AquaCyan))),
              contentAlignment = Alignment.Center,
            ) {
              Icon(imageVector = Icons.Rounded.Person, contentDescription = null, tint = PureWhite)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Lead Instructor",
                style = MaterialTheme.typography.labelMedium,
                color = BrightGreen,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = course.teacherName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
              )
              Text(
                text = "Interactive Live Zoom/Class & Daily Feedback",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
          }
        }

        // Colorful Syllabus Modules
        Text(
          text = "What You Will Learn",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )

        val moduleColors = listOf(BrightGreen, SkyRoyalBlue, BlossomPink, SunsetOrange)
        course.syllabusTopics.forEachIndexed { index, topic ->
          val accent = moduleColors[index % moduleColors.size]
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = accent.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(accent),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "${index + 1}",
                  color = PureWhite,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = topic,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      // Bottom Admission CTA Bar respecting navigationBars insets
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite.copy(alpha = 0.96f),
        shadowElevation = 12.dp,
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
          ColorfulGradientButton(
            text = "Apply for This Course",
            onClick = { onApplyAdmission(course.title) },
            testTag = "course_details_apply_button",
            gradientColors = listOf(course.gradientStart, VibrantRed, SunsetOrange),
            leadingIcon = {
              Icon(imageVector = Icons.Rounded.School, contentDescription = null, tint = PureWhite)
            },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun CourseStatBadge(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = color.copy(alpha = 0.11f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(
        text = label,
        color = color,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        color = InkPrimary,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
