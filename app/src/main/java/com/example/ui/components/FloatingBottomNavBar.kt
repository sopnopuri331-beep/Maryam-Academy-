package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AquaCyan
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BrightGreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunsetOrange

enum class AcademyBottomTab(
  val route: String,
  val label: String,
  val icon: ImageVector,
  val activeStartColor: Color,
  val activeEndColor: Color,
  val testTag: String,
) {
  HOME(
    route = "public_home",
    label = "Home",
    icon = Icons.Rounded.Home,
    activeStartColor = BrightGreen,
    activeEndColor = AquaCyan,
    testTag = "nav_tab_home",
  ),
  COURSES(
    route = "courses",
    label = "Courses",
    icon = Icons.Rounded.MenuBook,
    activeStartColor = SkyRoyalBlue,
    activeEndColor = RoyalPurple,
    testTag = "nav_tab_courses",
  ),
  RESULTS(
    route = "results",
    label = "Results",
    icon = Icons.Rounded.EmojiEvents,
    activeStartColor = SunsetOrange,
    activeEndColor = Color(0xFFFF3B5C),
    testTag = "nav_tab_results",
  ),
  CHAT(
    route = "chat",
    label = "Chat",
    icon = Icons.Rounded.Forum,
    activeStartColor = BlossomPink,
    activeEndColor = ElectricViolet,
    testTag = "nav_tab_chat",
  ),
  PROFILE(
    route = "student_profile",
    label = "Profile",
    icon = Icons.Rounded.Person,
    activeStartColor = ElectricViolet,
    activeEndColor = SkyRoyalBlue,
    testTag = "nav_tab_profile",
  ),
}

@Composable
fun FloatingBottomNavBar(
  currentRoute: String?,
  onTabSelected: (AcademyBottomTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val barShape = RoundedCornerShape(32.dp)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 14.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.widthIn(max = 560.dp)
          .fillMaxWidth()
          .shadow(
            elevation = 16.dp,
            shape = barShape,
            ambientColor = SkyRoyalBlue.copy(alpha = 0.28f),
            spotColor = BlossomPink.copy(alpha = 0.28f),
          )
          .border(
            border =
              BorderStroke(
                width = 1.5.dp,
                brush =
                  Brush.horizontalGradient(
                    listOf(
                      BrightGreen.copy(alpha = 0.65f),
                      AquaCyan.copy(alpha = 0.65f),
                      SkyRoyalBlue.copy(alpha = 0.65f),
                      BlossomPink.copy(alpha = 0.65f),
                      SunsetOrange.copy(alpha = 0.65f),
                    )
                  ),
              ),
            shape = barShape,
          ),
      shape = barShape,
      color = PureWhite.copy(alpha = 0.97f),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AcademyBottomTab.entries.forEach { tab ->
          val isSelected = currentRoute == tab.route
          FloatingNavTabItem(
            tab = tab,
            selected = isSelected,
            onClick = { onTabSelected(tab) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun FloatingNavTabItem(
  tab: AcademyBottomTab,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scale by
    animateFloatAsState(
      targetValue = if (selected) 1.06f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "nav_tab_scale",
    )
  val labelColor by
    animateColorAsState(
      targetValue = if (selected) tab.activeStartColor else InkMuted,
      label = "nav_tab_label_color",
    )

  Column(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .scale(scale)
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onClick)
        .testTag(tab.testTag)
        .padding(vertical = 4.dp, horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier.height(34.dp)
          .clip(CircleShape)
          .then(
            if (selected) {
              Modifier.background(
                  Brush.horizontalGradient(listOf(tab.activeStartColor, tab.activeEndColor))
                )
                .padding(horizontal = 14.dp)
            } else {
              Modifier.background(tab.activeStartColor.copy(alpha = 0.10f))
                .padding(horizontal = 10.dp)
            }
          ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = tab.icon,
        contentDescription = tab.label,
        tint = if (selected) PureWhite else tab.activeStartColor,
        modifier = Modifier.size(20.dp),
      )
    }
    Spacer(modifier = Modifier.height(3.dp))
    Text(
      text = tab.label,
      color = labelColor,
      style = MaterialTheme.typography.labelSmall,
      fontSize = 10.5.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
