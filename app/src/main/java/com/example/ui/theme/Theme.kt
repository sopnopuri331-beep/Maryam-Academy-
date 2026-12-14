package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AcademyLightColorScheme =
  lightColorScheme(
    primary = BrightGreen,
    onPrimary = PureWhite,
    primaryContainer = BrightGreenSoft,
    onPrimaryContainer = BrightGreenDark,
    secondary = SkyRoyalBlue,
    onSecondary = PureWhite,
    secondaryContainer = SkyBlueSoft,
    onSecondaryContainer = SkyBlueDeep,
    tertiary = RoyalPurple,
    onTertiary = PureWhite,
    tertiaryContainer = RoyalPurpleSoft,
    onTertiaryContainer = ElectricViolet,
    error = VibrantRed,
    onError = PureWhite,
    errorContainer = VibrantRedSoft,
    onErrorContainer = Color(0xFF9F1239),
    background = CloudWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftIceSurface,
    onSurfaceVariant = InkSecondary,
    outline = BorderSoft,
    outlineVariant = Color(0xFFD6E0F2),
  )

private val AcademyDarkColorScheme =
  darkColorScheme(
    primary = BrightGreen,
    onPrimary = InkPrimary,
    primaryContainer = Color(0xFF0A4726),
    onPrimaryContainer = BrightGreenSoft,
    secondary = AquaCyan,
    onSecondary = InkPrimary,
    secondaryContainer = Color(0xFF0C3B4D),
    onSecondaryContainer = AquaCyanSoft,
    tertiary = BlossomPink,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFF4B1638),
    onTertiaryContainer = BlossomPinkSoft,
    error = VibrantRed,
    onError = PureWhite,
    background = Color(0xFF0F1526),
    onBackground = PureWhite,
    surface = Color(0xFF172038),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF1F2B47),
    onSurfaceVariant = Color(0xFFC8D3EA),
    outline = Color(0xFF2F3E63),
  )

val AcademyShapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun MaryamAcademyTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) AcademyDarkColorScheme else AcademyLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AcademyTypography,
    shapes = AcademyShapes,
    content = content,
  )
}
