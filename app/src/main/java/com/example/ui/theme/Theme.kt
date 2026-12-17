package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
  primary = StudioCyan,
  onPrimary = StudioCyanDark,
  primaryContainer = Color(0xFF0D353E),
  onPrimaryContainer = StudioCyan,
  secondary = StudioViolet,
  onSecondary = Color(0xFF1E1438),
  secondaryContainer = Color(0xFF281F47),
  onSecondaryContainer = StudioViolet,
  tertiary = StudioAmber,
  onTertiary = Color(0xFF3A1F00),
  background = ObsidianBg,
  onBackground = CrispSnow,
  surface = ObsidianSurface,
  onSurface = CrispSnow,
  surfaceVariant = ObsidianSurfaceHigh,
  onSurfaceVariant = MutedSlate,
  surfaceContainerLowest = ObsidianBg,
  surfaceContainerLow = ObsidianSurfaceLow,
  surfaceContainer = ObsidianSurface,
  surfaceContainerHigh = ObsidianSurfaceHigh,
  surfaceContainerHighest = ObsidianSurfaceHighest,
  outline = ObsidianOutline,
  outlineVariant = ObsidianOutlineSubtle,
)

private val StudioLightColorScheme = lightColorScheme(
  primary = LightPrimary,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFD0F4F4),
  onPrimaryContainer = Color(0xFF002020),
  secondary = LightSecondary,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFE7E4FF),
  onSecondaryContainer = Color(0xFF1B1068),
  tertiary = Color(0xFFB65F00),
  background = LightBg,
  onBackground = InkDark,
  surface = LightSurface,
  onSurface = InkDark,
  surfaceVariant = LightSurfaceHigh,
  onSurfaceVariant = Color(0xFF555E74),
  outline = LightOutline,
  outlineVariant = Color(0xFFE3E8F3),
)

val LockCraftShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun LockCraftTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> StudioDarkColorScheme
      else -> StudioLightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = LockCraftTypography,
    shapes = LockCraftShapes,
    content = content,
  )
}
