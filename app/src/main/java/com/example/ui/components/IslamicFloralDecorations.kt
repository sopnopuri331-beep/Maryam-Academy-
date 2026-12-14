package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AquaCyan
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BrightGreen
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyRoyalBlue
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VibrantRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed colorful container featuring Islamic floral decorations in all four corners,
 * an attractive multi-hue floral inner frame, and subtle Islamic geometric lattice accents.
 */
@Composable
fun IslamicFloralBackdrop(
  modifier: Modifier = Modifier,
  showFloralFrame: Boolean = true,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  Color(0xFFE6FFF1), // Soft Bright Green tint
                  CloudWhite,
                  Color(0xFFEAF4FF), // Soft Sky Blue tint
                  Color(0xFFFFF1F7), // Soft Blossom Pink tint
                )
            )
        )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Subtle Islamic 8-point geometric star watermark in center-top and center-bottom
      drawIslamicStarMedallion(
        center = Offset(size.width * 0.5f, size.height * 0.24f),
        radius = size.minDimension * 0.28f,
        primary = AquaCyan.copy(alpha = 0.08f),
        secondary = RoyalPurple.copy(alpha = 0.06f),
      )
      drawIslamicStarMedallion(
        center = Offset(size.width * 0.5f, size.height * 0.78f),
        radius = size.minDimension * 0.24f,
        primary = BrightGreen.copy(alpha = 0.07f),
        secondary = SunsetOrange.copy(alpha = 0.06f),
      )

      if (showFloralFrame) {
        // Colorful floral border line inside edges
        val inset = 8.dp.toPx()
        drawRoundRect(
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  BrightGreen.copy(alpha = 0.35f),
                  AquaCyan.copy(alpha = 0.35f),
                  SkyRoyalBlue.copy(alpha = 0.35f),
                  RoyalPurple.copy(alpha = 0.35f),
                  BlossomPink.copy(alpha = 0.35f),
                  SunsetOrange.copy(alpha = 0.35f),
                )
            ),
          topLeft = Offset(inset, inset),
          size =
            androidx.compose.ui.geometry.Size(
              size.width - inset * 2,
              size.height - inset * 2,
            ),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(28.dp.toPx()),
          style = Stroke(width = 2.dp.toPx()),
        )
      }

      // Islamic floral decorations in ALL FOUR CORNERS
      val cornerRadius = 52.dp.toPx()
      drawCornerIslamicFloral(
        corner = CornerPosition.TOP_LEFT,
        reach = cornerRadius,
        petalColors = listOf(BrightGreen, AquaCyan, SunnyYellow, BlossomPink),
      )
      drawCornerIslamicFloral(
        corner = CornerPosition.TOP_RIGHT,
        reach = cornerRadius,
        petalColors = listOf(SkyRoyalBlue, RoyalPurple, BlossomPink, SunnyYellow),
      )
      drawCornerIslamicFloral(
        corner = CornerPosition.BOTTOM_LEFT,
        reach = cornerRadius,
        petalColors = listOf(SunsetOrange, VibrantRed, SunnyYellow, BrightGreen),
      )
      drawCornerIslamicFloral(
        corner = CornerPosition.BOTTOM_RIGHT,
        reach = cornerRadius,
        petalColors = listOf(ElectricViolet, BlossomPink, AquaCyan, BrightGreen),
      )
    }

    content()
  }
}

private enum class CornerPosition {
  TOP_LEFT,
  TOP_RIGHT,
  BOTTOM_LEFT,
  BOTTOM_RIGHT,
}

private fun DrawScope.drawCornerIslamicFloral(
  corner: CornerPosition,
  reach: Float,
  petalColors: List<Color>,
) {
  val origin =
    when (corner) {
      CornerPosition.TOP_LEFT -> Offset(0f, 0f)
      CornerPosition.TOP_RIGHT -> Offset(size.width, 0f)
      CornerPosition.BOTTOM_LEFT -> Offset(0f, size.height)
      CornerPosition.BOTTOM_RIGHT -> Offset(size.width, size.height)
    }

  val baseAngleDeg =
    when (corner) {
      CornerPosition.TOP_LEFT -> 45f
      CornerPosition.TOP_RIGHT -> 135f
      CornerPosition.BOTTOM_LEFT -> -45f
      CornerPosition.BOTTOM_RIGHT -> -135f
    }

  // Soft radial floral glow
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(petalColors[0].copy(alpha = 0.22f), Color.Transparent),
        center = origin,
        radius = reach * 1.45f,
      ),
    radius = reach * 1.45f,
    center = origin,
  )

  // Arabesque corner scalloped arc
  drawCircle(
    color = petalColors[1].copy(alpha = 0.28f),
    radius = reach * 0.85f,
    center = origin,
    style = Stroke(width = 2.dp.toPx()),
  )

  // Multi-petal lotus fan radiating from corner
  val petalOffsets = listOf(-30f, -15f, 0f, 15f, 30f)
  petalOffsets.forEachIndexed { idx, delta ->
    val angleRad = ((baseAngleDeg + delta) * PI / 180.0).toFloat()
    val distance = reach * (if (idx % 2 == 0) 0.72f else 0.92f)
    val tip =
      Offset(
        origin.x + cos(angleRad) * distance,
        origin.y + sin(angleRad) * distance,
      )
    val petalColor = petalColors[idx % petalColors.size].copy(alpha = 0.42f)
    drawFloralPetal(origin = origin, tip = tip, width = reach * 0.22f, color = petalColor)
  }

  // Corner blossom dot accents
  val centerAngleRad = (baseAngleDeg * PI / 180.0).toFloat()
  val blossomCenter =
    Offset(
      origin.x + cos(centerAngleRad) * reach * 0.42f,
      origin.y + sin(centerAngleRad) * reach * 0.42f,
    )
  drawCircle(color = petalColors[2].copy(alpha = 0.75f), radius = 6.dp.toPx(), center = blossomCenter)
  drawCircle(color = PureWhite.copy(alpha = 0.9f), radius = 2.5.dp.toPx(), center = blossomCenter)
}

private fun DrawScope.drawFloralPetal(
  origin: Offset,
  tip: Offset,
  width: Float,
  color: Color,
) {
  val dx = tip.x - origin.x
  val dy = tip.y - origin.y
  val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
  val nx = -dy / len
  val ny = dx / len
  val mid = Offset((origin.x + tip.x) * 0.55f, (origin.y + tip.y) * 0.55f)
  val ctrl1 = Offset(mid.x + nx * width, mid.y + ny * width)
  val ctrl2 = Offset(mid.x - nx * width, mid.y - ny * width)

  val path =
    Path().apply {
      moveTo(origin.x, origin.y)
      quadraticTo(ctrl1.x, ctrl1.y, tip.x, tip.y)
      quadraticTo(ctrl2.x, ctrl2.y, origin.x, origin.y)
      close()
    }
  drawPath(path = path, color = color)
}

private fun DrawScope.drawIslamicStarMedallion(
  center: Offset,
  radius: Float,
  primary: Color,
  secondary: Color,
) {
  val half = radius * 0.72f
  rotate(degrees = 0f, pivot = center) {
    drawRect(
      color = primary,
      topLeft = Offset(center.x - half, center.y - half),
      size = androidx.compose.ui.geometry.Size(half * 2, half * 2),
      style = Stroke(width = 2.dp.toPx()),
    )
  }
  rotate(degrees = 45f, pivot = center) {
    drawRect(
      color = secondary,
      topLeft = Offset(center.x - half, center.y - half),
      size = androidx.compose.ui.geometry.Size(half * 2, half * 2),
      style = Stroke(width = 2.dp.toPx()),
    )
  }
  drawCircle(color = primary, radius = radius * 0.92f, center = center, style = Stroke(width = 1.5.dp.toPx()))
}

@Composable
fun AcademyLogoBadge(
  modifier: Modifier = Modifier,
  size: Dp = 84.dp,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .shadow(
          elevation = 10.dp,
          shape = CircleShape,
          ambientColor = BrightGreen.copy(alpha = 0.4f),
          spotColor = SkyRoyalBlue.copy(alpha = 0.4f),
        )
        .clip(CircleShape)
        .background(
          Brush.sweepGradient(
            listOf(
              BrightGreen,
              AquaCyan,
              SkyRoyalBlue,
              RoyalPurple,
              BlossomPink,
              SunsetOrange,
              SunnyYellow,
              BrightGreen,
            )
          )
        )
        .padding(4.dp)
        .clip(CircleShape)
        .background(PureWhite),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.academy_logo_icon_1797246257167),
      contentDescription = stringResource(id = R.string.cd_academy_logo),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().clip(CircleShape),
    )
  }
}

@Composable
fun FloralBorderCard(
  modifier: Modifier = Modifier,
  borderColors: List<Color> = listOf(BrightGreen, AquaCyan, SkyRoyalBlue, BlossomPink),
  containerColor: Color = PureWhite,
  cornerRadius: Dp = 24.dp,
  shadowColor: Color = SkyRoyalBlue.copy(alpha = 0.22f),
  onClick: (() -> Unit)? = null,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  val cardModifier =
    modifier
      .shadow(
        elevation = 8.dp,
        shape = shape,
        ambientColor = shadowColor,
        spotColor = shadowColor,
      )
      .clip(shape)
      .background(containerColor)
      .border(
        border = BorderStroke(1.5.dp, Brush.linearGradient(borderColors)),
        shape = shape,
      )
      .let { base ->
        if (onClick != null) base.clickable(onClick = onClick) else base
      }

  Box(modifier = cardModifier) {
    // Delicate floral corner accents inside cards
    Canvas(modifier = Modifier.matchParentSize()) {
      val r = 16.dp.toPx()
      drawCornerIslamicFloral(
        corner = CornerPosition.TOP_RIGHT,
        reach = r,
        petalColors = listOf(borderColors.first(), borderColors.last(), SunnyYellow, AquaCyan),
      )
    }
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun ColorfulGradientButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "",
  gradientColors: List<Color> = listOf(BrightGreen, AquaCyan),
  contentColor: Color = PureWhite,
  enabled: Boolean = true,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  val shape = RoundedCornerShape(24.dp)
  val appliedColors =
    if (enabled) gradientColors
    else gradientColors.map { it.copy(alpha = 0.45f) }
  val baseModifier =
    modifier
      .minimumInteractiveComponentSize()
      .height(52.dp)
      .shadow(
        elevation = if (enabled) 8.dp else 2.dp,
        shape = shape,
        ambientColor = gradientColors.first().copy(alpha = 0.35f),
        spotColor = gradientColors.last().copy(alpha = 0.35f),
      )
      .clip(shape)
      .background(Brush.horizontalGradient(appliedColors))
      .clickable(enabled = enabled, onClick = onClick)
      .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it }

  Row(
    modifier = baseModifier.padding(horizontal = 20.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    if (leadingIcon != null) {
      leadingIcon()
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      color = contentColor,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun AcademyTopHeader(
  title: String,
  subtitle: String? = null,
  onBackClick: (() -> Unit)? = null,
  onNotificationsClick: (() -> Unit)? = null,
  unreadNotificationCount: Int = 0,
  gradientColors: List<Color> = listOf(BrightGreen, AquaCyan, SkyRoyalBlue),
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .shadow(
          elevation = 10.dp,
          shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
          ambientColor = gradientColors.last().copy(alpha = 0.35f),
          spotColor = gradientColors.first().copy(alpha = 0.35f),
        ),
    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
    color = Color.Transparent,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(Brush.linearGradient(gradientColors))
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (onBackClick != null) {
          IconButton(
            onClick = onBackClick,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(PureWhite.copy(alpha = 0.22f))
                .testTag("top_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(id = R.string.cd_back),
              tint = PureWhite,
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
        } else {
          AcademyLogoBadge(size = 44.dp)
          Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            color = PureWhite,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              color = PureWhite.copy(alpha = 0.92f),
              fontFamily = BengaliFontFamily,
              fontSize = 12.5.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (onNotificationsClick != null) {
          Spacer(modifier = Modifier.width(8.dp))
          IconButton(
            onClick = onNotificationsClick,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(PureWhite.copy(alpha = 0.22f))
                .testTag("top_notifications_button"),
          ) {
            BadgedBox(
              badge = {
                if (unreadNotificationCount > 0) {
                  Badge(containerColor = VibrantRed, contentColor = PureWhite) {
                    Text(text = unreadNotificationCount.toString())
                  }
                }
              }
            ) {
              Icon(
                imageVector = Icons.Rounded.Notifications,
                contentDescription = stringResource(id = R.string.cd_notifications),
                tint = PureWhite,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AcademyBilingualTitleBlock(
  modifier: Modifier = Modifier,
  darkText: Boolean = true,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(id = R.string.academy_name_bn),
      fontFamily = BengaliFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 22.sp,
      color = if (darkText) InkPrimary else PureWhite,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = stringResource(id = R.string.academy_name_en),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = 1.2.sp,
      color = if (darkText) SkyRoyalBlue else SunnyYellow,
    )
  }
}
