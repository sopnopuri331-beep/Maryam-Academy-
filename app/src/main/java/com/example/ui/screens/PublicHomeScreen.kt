package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
fun PublicHomeScreen(
  unreadNotifications: Int,
  userRole: com.example.model.UserRole? = null,
  onOpenCourses: () -> Unit,
  onOpenCourseDetails: (String) -> Unit,
  onOpenAdmission: () -> Unit,
  onOpenDashboard: () -> Unit,
  onOpenTeacherPortal: () -> Unit = {},
  onOpenAdminPortal: () -> Unit = {},
  onOpenSuperAdminPortal: () -> Unit = {},
  onOpenLogin: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val isAdminRole =
    userRole == com.example.model.UserRole.ADMIN ||
      userRole == com.example.model.UserRole.SUPER_ADMIN
  val isTeacherOrAdmin =
    userRole == com.example.model.UserRole.FEMALE_TEACHER || isAdminRole
  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(modifier = Modifier.fillMaxSize()) {
      AcademyTopHeader(
        title = stringResource(id = R.string.academy_name_en),
        subtitle = stringResource(id = R.string.academy_name_bn),
        onNotificationsClick = onOpenNotifications,
        unreadNotificationCount = unreadNotifications,
        gradientColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
      )

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Colorful Hero Banner Card
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue, BlossomPink),
          cornerRadius = 26.dp,
          contentPadding = PaddingValues(14.dp),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(18.dp))
          ) {
            Image(
              painter = painterResource(id = R.drawable.quran_hero_art_1797246259968),
              contentDescription = stringResource(id = R.string.cd_quran_hero),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      listOf(Color.Transparent, InkPrimary.copy(alpha = 0.62f))
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
            ) {
              Surface(shape = RoundedCornerShape(50), color = SunnyYellow) {
                Text(
                  text = "Admissions Open 2026",
                  color = InkPrimary,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Noorani, Nazera, Hifz & Tajweed",
                color = PureWhite,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ColorfulGradientButton(
              text = "Apply Admission",
              onClick = onOpenAdmission,
              testTag = "home_apply_admission_button",
              gradientColors = listOf(BrightGreen, AquaCyan),
              modifier = Modifier.weight(1f),
            )
            ColorfulGradientButton(
              text = if (userRole == com.example.model.UserRole.FEMALE_TEACHER) "Teacher Portal" else "Student Portal",
              onClick = {
                if (userRole == com.example.model.UserRole.FEMALE_TEACHER) onOpenTeacherPortal()
                else onOpenDashboard()
              },
              testTag = "home_student_dashboard_button",
              gradientColors = listOf(RoyalPurple, BlossomPink),
              modifier = Modifier.weight(1f),
            )
          }
          if (isTeacherOrAdmin && userRole != com.example.model.UserRole.FEMALE_TEACHER) {
            Spacer(modifier = Modifier.height(8.dp))
            ColorfulGradientButton(
              text = "Open Female Teacher Portal",
              onClick = onOpenTeacherPortal,
              testTag = "home_teacher_portal_button",
              gradientColors = listOf(ElectricViolet, SkyRoyalBlue),
              modifier = Modifier.fillMaxWidth(),
            )
          }
          if (isAdminRole) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ColorfulGradientButton(
                text = "Admin Portal",
                onClick = onOpenAdminPortal,
                testTag = "home_admin_portal_button",
                gradientColors = listOf(SkyRoyalBlue, ElectricViolet),
                modifier = Modifier.weight(1f),
              )
              if (userRole == com.example.model.UserRole.SUPER_ADMIN) {
                ColorfulGradientButton(
                  text = "Super Admin",
                  onClick = onOpenSuperAdminPortal,
                  testTag = "home_super_admin_portal_button",
                  gradientColors = listOf(VibrantRed, ElectricViolet),
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        // Quick Action Colorful Tiles
        Text(
          text = "Academy Quick Access",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = InkPrimary,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HomeQuickTile(
              title = "All Courses",
              subtitle = "5 Programs",
              icon = Icons.Rounded.MenuBook,
              colors = listOf(SkyRoyalBlue, RoyalPurple),
              testTag = "home_tile_courses",
              onClick = onOpenCourses,
              modifier = Modifier.weight(1f),
            )
            HomeQuickTile(
              title = "Admission",
              subtitle = "Online Form",
              icon = Icons.Rounded.School,
              colors = listOf(BrightGreen, AquaCyan),
              testTag = "home_tile_admission",
              onClick = onOpenAdmission,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HomeQuickTile(
              title = "Dashboard",
              subtitle = "Hifz & Routine",
              icon = Icons.Rounded.Dashboard,
              colors = listOf(SunsetOrange, VibrantRed),
              testTag = "home_tile_dashboard",
              onClick = onOpenDashboard,
              modifier = Modifier.weight(1f),
            )
            HomeQuickTile(
              title = "Student Login",
              subtitle = "Account Access",
              icon = Icons.Rounded.Login,
              colors = listOf(BlossomPink, ElectricViolet),
              testTag = "home_tile_login",
              onClick = onOpenLogin,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Featured Courses Horizontal Carousel
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Featured Quran Courses",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Text(
            text = "See all",
            color = SkyRoyalBlue,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier =
              Modifier.clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenCourses)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("home_see_all_courses"),
          )
        }

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(end = 6.dp),
        ) {
          items(AcademyUiCatalog.courses, key = { it.id }) { course ->
            FeaturedCourseCard(
              course = course,
              onClick = { onOpenCourseDetails(course.id) },
            )
          }
        }

        // Islamic Floral Banner Strip
        Image(
          painter = painterResource(id = R.drawable.islamic_floral_banner_1797246258483),
          contentDescription = stringResource(id = R.string.cd_floral_banner),
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.fillMaxWidth()
              .height(56.dp)
              .clip(RoundedCornerShape(20.dp)),
        )

        // Academy Highlights Section
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth(),
          borderColors = listOf(SunsetOrange, BlossomPink, ElectricViolet),
          cornerRadius = 24.dp,
        ) {
          Text(
            text = "Why Families Trust Us",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(10.dp))
          HighlightRow(
            icon = Icons.Rounded.Verified,
            title = "Certified Huffaz & Qariyah Teachers",
            subtitle = "Dedicated male & female instructors for all age groups.",
            tint = BrightGreen,
          )
          Spacer(modifier = Modifier.height(10.dp))
          HighlightRow(
            icon = Icons.Rounded.CalendarMonth,
            title = "Flexible Global Class Batches",
            subtitle = "Morning, afternoon, and weekend Tajweed timings.",
            tint = SkyRoyalBlue,
          )
          Spacer(modifier = Modifier.height(10.dp))
          HighlightRow(
            icon = Icons.Rounded.EmojiEvents,
            title = "Daily Sabaq & Guardian Progress Reports",
            subtitle = "Structured milestones from Noorani Qaida to full Hifz.",
            tint = SunsetOrange,
          )
        }

        // Extra bottom space to clear the floating rounded navigation bar cleanly
        Spacer(modifier = Modifier.height(92.dp))
      }
    }
  }
}

@Composable
private fun HomeQuickTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  colors: List<Color>,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(22.dp)
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .shadow(6.dp, shape, ambientColor = colors.first().copy(alpha = 0.28f))
        .clip(shape)
        .background(Brush.linearGradient(colors))
        .clickable(onClick = onClick)
        .testTag(testTag)
        .padding(14.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier.size(42.dp).clip(CircleShape).background(PureWhite.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = PureWhite)
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = title,
          color = PureWhite,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          color = PureWhite.copy(alpha = 0.9f),
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun FeaturedCourseCard(
  course: QuranCourse,
  onClick: () -> Unit,
) {
  val shape = RoundedCornerShape(24.dp)
  Box(
    modifier =
      Modifier.width(248.dp)
        .shadow(
          elevation = 8.dp,
          shape = shape,
          ambientColor = course.gradientStart.copy(alpha = 0.3f),
        )
        .clip(shape)
        .background(Brush.linearGradient(listOf(course.gradientStart, course.gradientEnd)))
        .clickable(onClick = onClick)
        .testTag("featured_course_${course.id}")
        .padding(16.dp)
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = PureWhite.copy(alpha = 0.24f),
          border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.45f)),
        ) {
          Text(
            text = course.category,
            color = PureWhite,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Icon(
          imageVector = Icons.Rounded.AutoStories,
          contentDescription = null,
          tint = PureWhite.copy(alpha = 0.9f),
          modifier = Modifier.size(22.dp),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = course.title,
        color = PureWhite,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = course.titleBn,
        color = SunnyYellow,
        fontFamily = BengaliFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "${course.duration} • ${course.monthlyFee}",
        color = PureWhite.copy(alpha = 0.92f),
        style = MaterialTheme.typography.bodySmall,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "View Details",
          color = PureWhite,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = PureWhite,
          modifier = Modifier.size(15.dp),
        )
      }
    }
  }
}

@Composable
private fun HighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  tint: Color,
) {
  Row(verticalAlignment = Alignment.Top) {
    Box(
      modifier = Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(20.dp),
      )
    }
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = InkPrimary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = InkSecondary,
      )
    }
  }
}
