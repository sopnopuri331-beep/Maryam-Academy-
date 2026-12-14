package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AppRegistration
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AcademyBilingualTitleBlock
import com.example.ui.components.AcademyLogoBadge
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
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onContinueToWelcome: () -> Unit) {
  var revealed by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    revealed = true
    delay(2100)
    onContinueToWelcome()
  }

  val logoScale by
    animateFloatAsState(
      targetValue = if (revealed) 1f else 0.72f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "splash_logo_scale",
    )

  val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
  val haloScale by
    infiniteTransition.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1300, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "splash_halo",
    )

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top decorative Bismillah / Welcome pill
      Surface(
        shape = RoundedCornerShape(50),
        color = PureWhite.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(BrightGreen, AquaCyan, SkyRoyalBlue))),
        shadowElevation = 4.dp,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = SunsetOrange,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
          )
        }
      }

      // Center Animated Emblem & Bilingual Title
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.scale(logoScale),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Box(
            modifier =
              Modifier.size(168.dp)
                .scale(haloScale)
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(
                    listOf(
                      BrightGreen.copy(alpha = 0.25f),
                      AquaCyan.copy(alpha = 0.14f),
                      BlossomPink.copy(alpha = 0.05f),
                    )
                  )
                )
          )
          AcademyLogoBadge(size = 132.dp)
        }

        Spacer(modifier = Modifier.height(22.dp))

        AnimatedVisibility(
          visible = revealed,
          enter = fadeIn(tween(600)) + slideInVertically { it / 4 },
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AcademyBilingualTitleBlock(darkText = true)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(id = R.string.academy_tagline_bn),
              fontFamily = BengaliFontFamily,
              fontSize = 14.sp,
              color = InkSecondary,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(id = R.string.academy_tagline),
              style = MaterialTheme.typography.bodyMedium,
              color = RoyalPurple,
              fontWeight = FontWeight.Medium,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Bottom interactive skip/enter button + colorful dots
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(BrightGreen, AquaCyan, SkyRoyalBlue, RoyalPurple, BlossomPink, SunsetOrange, SunnyYellow, VibrantRed)
            .forEach { dotColor ->
              Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(dotColor))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        ColorfulGradientButton(
          text = "Enter Academy",
          onClick = onContinueToWelcome,
          testTag = "splash_enter_button",
          gradientColors = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
          leadingIcon = {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = PureWhite,
            )
          },
          modifier = Modifier.fillMaxWidth().widthIn(max = 280.dp),
        )
      }
    }
  }
}

@Composable
fun WelcomeScreen(
  onExplorePublicHome: () -> Unit,
  onOpenAdmission: () -> Unit,
  onOpenLogin: () -> Unit,
  onOpenRegister: () -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { visible = true }

  IslamicFloralBackdrop(showFloralFrame = true) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.height(6.dp))

      // Academy Emblem & Name
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth(),
      ) {
        AcademyLogoBadge(size = 64.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = stringResource(id = R.string.academy_name_bn),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = InkPrimary,
          )
          Text(
            text = stringResource(id = R.string.academy_name_en),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            color = SkyRoyalBlue,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Colorful Hero Card with Open Quran Illustration
      AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically { it / 6 },
      ) {
        FloralBorderCard(
          modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
          borderColors = listOf(BrightGreen, AquaCyan, BlossomPink, SunsetOrange),
          cornerRadius = 28.dp,
          contentPadding = PaddingValues(14.dp),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(195.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PureWhite)
          ) {
            Image(
              painter = painterResource(id = R.drawable.quran_hero_art_1797246259968),
              contentDescription = stringResource(id = R.string.cd_quran_hero),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Surface(
              modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
              shape = RoundedCornerShape(50),
              color = BrightGreen,
            ) {
              Text(
                text = "Online Quran Academy",
                color = PureWhite,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "Learn Quran with Joy, Tajweed & Adab",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "Interactive Noorani Qaida, Nazera, Hifzul Quran & Tajweed classes with caring Ustads and live progress tracking.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Colorful feature tags
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            WelcomePillBadge("Qaida", BrightGreen, Modifier.weight(1f))
            WelcomePillBadge("Nazera", SkyRoyalBlue, Modifier.weight(1f))
            WelcomePillBadge("Hifz", BlossomPink, Modifier.weight(1f))
            WelcomePillBadge("Tajweed", SunsetOrange, Modifier.weight(1f))
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Islamic floral strip accent
      Image(
        painter = painterResource(id = R.drawable.islamic_floral_banner_1797246258483),
        contentDescription = stringResource(id = R.string.cd_floral_banner),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 560.dp)
            .height(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
              1.dp,
              Brush.horizontalGradient(listOf(AquaCyan, RoyalPurple, BlossomPink)),
              RoundedCornerShape(18.dp),
            ),
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Primary CTAs
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ColorfulGradientButton(
          text = "Explore Public Home",
          onClick = onExplorePublicHome,
          testTag = "welcome_explore_home_button",
          gradientColors = listOf(BrightGreen, AquaCyan),
          leadingIcon = {
            Icon(imageVector = Icons.Rounded.Explore, contentDescription = null, tint = PureWhite)
          },
          modifier = Modifier.fillMaxWidth(),
        )

        ColorfulGradientButton(
          text = "Apply for Admission",
          onClick = onOpenAdmission,
          testTag = "welcome_admission_button",
          gradientColors = listOf(SunsetOrange, VibrantRed),
          leadingIcon = {
            Icon(imageVector = Icons.Rounded.School, contentDescription = null, tint = PureWhite)
          },
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          WelcomeOutlineAction(
            text = "Student Login",
            icon = Icons.Rounded.Login,
            accentColor = SkyRoyalBlue,
            testTag = "welcome_login_button",
            onClick = onOpenLogin,
            modifier = Modifier.weight(1f),
          )
          WelcomeOutlineAction(
            text = "Register",
            icon = Icons.Rounded.AppRegistration,
            accentColor = ElectricViolet,
            testTag = "welcome_register_button",
            onClick = onOpenRegister,
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun WelcomePillBadge(
  label: String,
  color: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.13f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
  ) {
    Text(
      text = label,
      color = color,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
    )
  }
}

@Composable
private fun WelcomeOutlineAction(
  text: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accentColor: androidx.compose.ui.graphics.Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(22.dp)
  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(50.dp)
        .shadow(4.dp, shape, ambientColor = accentColor.copy(alpha = 0.25f))
        .clip(shape)
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = shape,
    color = PureWhite,
    border = BorderStroke(1.5.dp, accentColor),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = text,
        color = accentColor,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
