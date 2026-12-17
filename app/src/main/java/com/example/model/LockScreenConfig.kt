package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import com.example.ui.theme.BebasNeueFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PacificoFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Immutable
enum class ClockLayout(val label: String) {
  BOLD_STACKED("Stacked"),
  ANALOG_MINIMAL("Analog Dial"),
  ANALOG_HYBRID("Hybrid Ring"),
  ROMAN_LUXURY("Roman Dial"),
  CHRONO_SPORT("Chronograph"),
  MATRIX_DOT("Dot Matrix"),
  RETRO_FLIP("Flip Tiles"),
  SOLAR_ORBIT("Solar Orbit"),
  WORD_TYPO("Word Clock"),
  NEON_RADAR("Radar Sweep"),
  SEVEN_SEGMENT("Retro LED"),
  COMPASS_ASTRO("Compass Dial"),
  WATER_WAVE("Liquid Tide"),
  BINARY_GEEK("Binary Grid"),
  KALEIDO_MANDALA("Mandala Art"),
  ARC_GAUGE("Speedometer"),
  VERTICAL_RAIL("Cinema Strip"),
  EDITORIAL_SERIF("Editorial"),
  MINIMAL_PILL("Capsule"),
  NEON_MONO("Mono Tech"),
  SIDE_EDITORIAL("Left Align"),
  CLASSIC_CENTER("Classic"),
  OUTLINE_HOLLOW("Hollow"),
  DUOTONE_SPLIT("Duotone"),
}

@Immutable
enum class ClockFrameShape(val label: String) {
  NONE("None"),
  CAPSULE("Capsule"),
  ORB("Orb"),
  SQUIRCLE("Squircle"),
  ARCH("Arch"),
  HEXAGON("Hexagon"),
  DIAMOND("Diamond"),
  TICKET("Tag"),
}

@Immutable
enum class ClockFrameStyle(val label: String) {
  FROSTED("Frosted"),
  NEON_BORDER("Neon Edge"),
  SOLID_DARK("Obsidian"),
  GRADIENT_GLASS("Prism"),
}

@Immutable
enum class ClockFillMode(val label: String, val colors: List<Long>) {
  SOLID("Solid", emptyList()),
  GRADIENT_AURORA("Aurora", listOf(0xFF56E0E0L, 0xFF8FF5C5L, 0xFFB79CFFL)),
  GRADIENT_SUNSET("Sunset", listOf(0xFFFFD180L, 0xFFFF8E72L, 0xFFE066FFL)),
  GRADIENT_CYBER("Cyber", listOf(0xFF00F5D4L, 0xFF3A86FFL, 0xFF9B5DE5L)),
  GRADIENT_CHROME("Chrome", listOf(0xFFFFFFFFL, 0xFFB0BEC5L, 0xFFF4F6FBL)),
}

@Immutable
enum class ClockVerticalAlign(val label: String) {
  TOP("Top"),
  MIDDLE("Center"),
  LOWER("Lower"),
}

@Immutable
enum class ClockFont(val label: String, val fontFamily: FontFamily) {
  OUTFIT("Outfit", OutfitFontFamily),
  PLAYFAIR("Playfair", PlayfairDisplayFontFamily),
  SPACE_GROTESK("Grotesk", SpaceGroteskFontFamily),
  JETBRAINS_MONO("JetBrains", JetBrainsMonoFontFamily),
  PLUS_JAKARTA("Jakarta", PlusJakartaSansFontFamily),
  BEBAS_NEUE("Poster", BebasNeueFontFamily),
  PACIFICO("Script", PacificoFontFamily),
}

@Immutable
enum class ShortcutAction(val label: String) {
  FLASHLIGHT("Flashlight"),
  CAMERA("Camera"),
  CALCULATOR("Calculator"),
  DND("Focus"),
  WALLET("Wallet"),
  QR_SCAN("QR Scan"),
  NONE("Hidden"),
}

@Immutable
enum class WallpaperKind(val label: String) {
  CURATED_IMAGE("Curated"),
  GRADIENT_MESH("Gradient"),
  CUSTOM_PHOTO("Photo"),
}

@Immutable
enum class WallpaperWakeAnimation(val label: String, val description: String) {
  NONE("Static", "Instant display with no wake motion"),
  SHATTER_ASSEMBLE("Shatter Pieces", "Broken glass shards fly together and assemble"),
  SPIRAL_COIL("Spiral Coil", "Swirling spiral path unwinds across the screen"),
  ROTATE_VORTEX("Spin Vortex", "Wallpaper spins and locks cleanly into frame"),
  SERPENTINE_WAVE("Serpentine", "Snake-like wave strips weave together smoothly"),
  HEX_HONEYCOMB("Hex Mosaic", "Hexagonal tiles pop open and fuse seamlessly"),
  STAR_BLOOM("Star Burst", "Spinning 8-point star expands into full screen"),
  ZOOM_REVEAL("Zoom Wake", "Smooth cinematic zoom-out on screen wake"),
  IRIS_BLOOM("Radial Bloom", "Expanding circular light reveal from center"),
  CURTAIN_RISE("Horizon Rise", "Upward parallax glide as phone wakes"),
  BLUR_SHARPEN("Focus Pull", "Soft dreamy blur sharpening into focus"),
  AMBIENT_BREATHE("Living Breathe", "Gentle continuous breathing motion"),
  SHUTTER_SPLIT("Cinema Split", "Dual curtain split open from center"),
  TILT_DROPS("3D Perspective", "Tilted depth settle into crisp lock screen"),
  RADIANT_BURST("Aurora Flash", "Luminous radial burst as screen lights up"),
  RIPPLE_WAVE("Liquid Ripple", "Concentric wave rippling across wallpaper"),
}

@Immutable
enum class ClockWakeAnimation(val label: String, val description: String) {
  NONE("Instant", "Clock appears immediately with no entrance delay"),
  FADE_FLOAT("Float Up", "Clock glides smoothly upward as screen wakes"),
  BOUNCE_POP("Spring Pop", "Elastic spring bounce-in reveal for clock"),
  INK_EXPAND("Bloom Scale", "Clock expands cleanly from focal point"),
  TILT_FLIP("3D Flip", "Perspective tilt-in reveal for clock digits"),
  GLITCH_PULSE("Cyber Pulse", "Energetic double-pulse lock-on flash"),
}

@Immutable
enum class WakeEasingStyle(val label: String) {
  SMOOTH("Smooth"),
  BOUNCY("Bouncy"),
  SNAPPY("Snappy"),
  CINEMATIC("Cinematic"),
}

@Immutable
enum class WakeFlashEffect(val label: String, val description: String) {
  NONE("Off", "Clean reveal with no extra light sweep"),
  EDGE_GLOW("Edge Glow", "Illuminated bezel border pulse on wakeup"),
  CENTER_HALO("Center Halo", "Soft glowing spotlight behind the clock"),
  TOP_SHIMMER("Light Sweep", "Diagonal glass shimmer across the screen"),
  RAINBOW_BORDER("Prism Rim", "Iridescent multi-color border sweep"),
}

@Immutable
enum class WakeTimingPreset(
  val label: String,
  val wallpaperDurationMs: Int,
  val startDelayMs: Int,
  val clockDelayMs: Int,
  val clockDurationMs: Int,
) {
  INSTANT("Instant", 300, 0, 0, 260),
  FAST("Fast", 550, 0, 80, 450),
  BALANCED("Balanced", 950, 0, 140, 650),
  DRAMATIC("Dramatic", 1500, 120, 220, 900),
  SLOW_MO("Slow Mo", 2400, 180, 320, 1200),
}

@Immutable
data class CuratedWallpaper(
  val id: String,
  val title: String,
  @DrawableRes val drawableRes: Int,
  val recommendedClockColorHex: Long,
)

@Immutable
data class GradientWallpaper(
  val id: String,
  val title: String,
  val topColorHex: Long,
  val middleColorHex: Long,
  val bottomColorHex: Long,
  val recommendedClockColorHex: Long,
)

@Immutable
data class ColorSwatchOption(
  val id: String,
  val label: String,
  val colorHex: Long,
)

@Immutable
enum class LockTextStyle(val label: String) {
  CLEAN("Clean"),
  FROSTED_PILL("Glass Pill"),
  NEON_TAG("Neon Glow"),
  OUTLINE_TAG("Outline"),
  SOLID_BADGE("Badge"),
}

@Immutable
data class LockScreenTextItem(
  val id: String,
  val text: String,
  val font: ClockFont = ClockFont.OUTFIT,
  val colorHex: Long = 0xFFF4F6FBL,
  val style: LockTextStyle = LockTextStyle.FROSTED_PILL,
  val sizeSp: Float = 16f,
  val posX: Float = 0.5f,
  val posY: Float = 0.65f,
  val rotationDeg: Float = 0f,
)

@Immutable
enum class NowBarStyle(val label: String) {
  AURORA_GLOW("Aurora Glow"),
  FROSTED_GLASS("Frosted Pill"),
  AMOLED_DARK("Obsidian"),
  NEON_WAVE("Neon Pulse"),
}

@Immutable
enum class NowBarPlaybackStatus {
  PLAYING,
  PAUSED,
  STOPPED,
}

@Immutable
data class NowBarTrack(
  val id: String,
  val title: String,
  val artist: String,
  val durationSec: Int,
  val accentStartHex: Long,
  val accentEndHex: Long,
)

@Immutable
data class NowBarSizePreset(
  val id: String,
  val label: String,
  val scale: Float,
  val widthFraction: Float,
)

@Immutable
enum class IconPackStyle(val label: String, val description: String) {
  ROUNDED_CLASSIC("Rounded Glass", "Smooth rounded icons with soft glass pill"),
  OUTLINE_LINE("Crisp Outline", "Clean thin-stroke minimalist line icons"),
  DUOTONE_FILLED("Bold Filled", "High-contrast solid icon silhouettes"),
  NEON_GLOW("Neon Glow", "Luminous glowing rims & vibrant neon tint"),
  PASTEL_SOFT("Soft Pastel", "Warm tinted pastel capsule icons"),
  RETRO_MONO("Tech Sharp", "Sharp geometric angular tech icons"),
}

@Immutable
enum class LockIconShape(val label: String) {
  CIRCLE("Circle"),
  SQUIRCLE("Squircle"),
  ROUNDED_BOX("Rounded Box"),
  HEXAGON("Hexagon"),
  DIAMOND("Diamond"),
  PILL("Capsule"),
}

@Immutable
enum class VolumePanelStyle(val label: String, val description: String) {
  FROSTED_GLASS("Frosted Pill", "Translucent frosted glass volume HUD"),
  NEON_CYBER("Neon Cyber", "Glowing cyber gradient border & track"),
  OBSIDIAN_DARK("Obsidian", "Deep AMOLED matte dark surface"),
  AURORA_PRISM("Aurora Prism", "Vibrant multi-color gradient track"),
  MINIMAL_LINE("Minimal HUD", "Ultra-sleek floating slim bar"),
  LIQUID_CHROME("Liquid Chrome", "Metallic glass with bright specular rim"),
  SOFT_PASTEL("Soft Pastel", "Creamy warm tinted frosted surface"),
}

@Immutable
enum class VolumePanelShape(val label: String) {
  CAPSULE("Capsule"),
  SQUIRCLE("Squircle"),
  SHARP_TECH("Sharp Tech"),
  RECTANGLE("Sharp Box"),
  NOTCH_CARD("Leaf Card"),
  REVERSE_LEAF("Reverse Leaf"),
  PILL_CUTOUT("Cutout Pill"),
  HEX_BEVEL("Hex Bevel"),
  STADIUM_ARCH("Arch Dome"),
  INVERTED_ARCH("Bowl Arch"),
  OCTAGON_SHIELD("Octagon"),
  DIAMOND_TAG("Diamond Tag"),
  TICKET_NOTCH("Ticket Stub"),
  WAVE_SCALLOP("Wave Edge"),
  CHEVRON_BLADE("Aero Blade"),
  DROPLET_TEAR("Droplet"),
}

@Immutable
enum class VolumePanelEffect(val label: String, val description: String) {
  NONE("Clean", "Crisp static HUD surface"),
  GLOW_PULSE("Aurora Glow", "Soft pulsing halo matching volume level"),
  WAVE_EQ("Sound Wave", "Animated wave bars dancing with volume"),
  SHIMMER_SWEEP("Glass Shimmer", "Subtle specular light sweep across panel"),
  RIPPLE_BOUNCE("Spring Ripple", "Elastic bounce & expanding ring feedback"),
  NEON_SPECTRUM("Prism Rim", "Animated rainbow spectrum border glow"),
  SPARKLE_MIST("Sparkle Mist", "Floating glowing audio particles"),
}

@Immutable
enum class VolumeTrackStyle(val label: String) {
  SMOOTH_FILL("Smooth Fill"),
  SEGMENTED_BLOCKS("Segmented"),
  WAVE_RIBBON("Wave Ribbon"),
  THUMB_PILL("Thumb Pill"),
}

@Immutable
enum class VolumePanelOrientation(val label: String) {
  VERTICAL("Vertical"),
  HORIZONTAL("Horizontal"),
}

@Immutable
enum class VolumeRingerMode(val label: String) {
  SOUND("Sound"),
  VIBRATE("Vibrate"),
  SILENT("Silent"),
}

@Immutable
data class VolumePanelPreset(
  val id: String,
  val label: String,
  val style: VolumePanelStyle,
  val shape: VolumePanelShape,
  val effect: VolumePanelEffect,
  val trackStyle: VolumeTrackStyle,
  val orientation: VolumePanelOrientation,
  val primaryColorHex: Long,
  val secondaryColorHex: Long,
  val opacity: Float,
  val borderWidthDp: Float,
)

@Immutable
enum class WidgetKind(val label: String, val description: String) {
  QUICK_STATS("Dashboard", "Time, battery, focus & quick info"),
  DIGITAL_CLOCK_DATE("Clock & Date", "Styled digital clock with date & greeting"),
  BATTERY_POWER("Battery Gauge", "Live device charge bar & charging badge"),
  WEATHER_SKY("Weather Card", "Temperature, sky condition & daily high/low"),
  FOCUS_TIMER("Focus Timer", "Mindful countdown focus badge & progress"),
  MUSIC_NOW("Now Playing", "Live track title, artist & playback bar"),
  CUSTOM_NOTE("Quote / Note", "Personal motto, note, or Gujarati text"),
  COUNTDOWN_DAY("Day Progress", "Daily completion gauge & inspiring subtext"),
}

@Immutable
enum class WidgetSurfaceStyle(val label: String) {
  FROSTED_GLASS("Frosted Glass"),
  AMOLED_DARK("AMOLED Dark"),
  AURORA_GRADIENT("Aurora Prism"),
  NEON_CYBER("Neon Cyber"),
  SOFT_PASTEL("Soft Pastel"),
  MINIMAL_CLEAR("Minimal Clear"),
}

@Immutable
enum class WidgetShape(val label: String) {
  SQUIRCLE("Squircle"),
  CAPSULE("Capsule Pill"),
  SHARP_TECH("Sharp Tech"),
  NOTCH_CARD("Leaf Card"),
  HEX_BEVEL("Hex Bevel"),
  RECTANGLE("Sharp Box"),
}

@Immutable
data class CustomWidgetPreset(
  val id: String,
  val label: String,
  val kind: WidgetKind,
  val style: WidgetSurfaceStyle,
  val shape: WidgetShape,
  val font: ClockFont,
  val primaryColorHex: Long,
  val secondaryColorHex: Long,
  val textColorHex: Long,
  val opacity: Float,
  val borderWidthDp: Float,
  val cornerRadiusDp: Float,
)

@Immutable
enum class EdgeSide(val label: String) {
  RIGHT("Right Edge"),
  LEFT("Left Edge"),
}

@Immutable
enum class EdgePanelStyle(val label: String, val description: String) {
  FROSTED_GLASS("Frosted Glass", "Translucent studio blur surface"),
  AURORA_NEON("Aurora Glow", "Luminous dual-tone aurora sheen"),
  AMOLED_DARK("AMOLED Dark", "Pure pitch-black crisp contrast"),
  LIQUID_CHROME("Liquid Chrome", "Metallic glass with bright rim"),
  SOFT_PASTEL("Soft Pastel", "Airy cream-tinted light panel"),
  CYBER_GRID("Cyber HUD", "Sharp sci-fi tech border glow"),
}

@Immutable
enum class EdgeHandleShape(val label: String) {
  PILL_BAR("Pill Bar"),
  CURVED_TAB("Curved Tab"),
  NOTCH_WING("Notch Wing"),
  GLOW_LINE("Glow Line"),
  DOT_CAPSULE("Dot Trio"),
}

@Immutable
enum class EdgeTriggerMode(val label: String) {
  TAP_OR_SWIPE("Tap & Swipe"),
  SWIPE_ONLY("Swipe Only"),
  TAP_ONLY("Tap Only"),
}

@Immutable
enum class SmartSelectShape(val label: String) {
  CORNER_BRACKETS("Pro Brackets"),
  ROUNDED_BOX("Rounded Frame"),
  AURORA_GLOW("Aurora Halo"),
  CYBER_RETICLE("Cyber Target"),
}

@Immutable
data class EdgePanelPreset(
  val id: String,
  val label: String,
  val side: EdgeSide,
  val style: EdgePanelStyle,
  val handleShape: EdgeHandleShape,
  val smartSelectShape: SmartSelectShape,
  val primaryColorHex: Long,
  val secondaryColorHex: Long,
  val panelOpacity: Float,
  val cornerRadiusDp: Float,
)

@Immutable
data class LockScreenConfig(
  val wallpaperKind: WallpaperKind = WallpaperKind.CURATED_IMAGE,
  val curatedWallpaperId: String = "aurora",
  val gradientWallpaperId: String = "midnight_velvet",
  val customPhotoUri: String? = null,
  val backdropBlurDp: Float = 0f,
  val backdropDimAlpha: Float = 0.16f,
  val vignetteEnabled: Boolean = true,
  val tintColorHex: Long = 0x00000000L,
  val wakeAnimation: WallpaperWakeAnimation = WallpaperWakeAnimation.ZOOM_REVEAL,
  val wakeAnimDurationMs: Int = 950,
  val wakeStartDelayMs: Int = 0,
  val clockWakeDelayMs: Int = 140,
  val clockWakeDurationMs: Int = 650,
  val clockWakeAnimation: ClockWakeAnimation = ClockWakeAnimation.FADE_FLOAT,
  val wakeEasingStyle: WakeEasingStyle = WakeEasingStyle.SMOOTH,
  val wakeFlashEffect: WakeFlashEffect = WakeFlashEffect.CENTER_HALO,
  val wakeFlashColorHex: Long = 0xFF56E0E0L,
  val wakeFromBlack: Boolean = true,
  val wakeStaggerWidgets: Boolean = true,
  val clockLayout: ClockLayout = ClockLayout.BOLD_STACKED,
  val clockFont: ClockFont = ClockFont.OUTFIT,
  val clockColorHex: Long = 0xFFF4F6FBL,
  val clockFillMode: ClockFillMode = ClockFillMode.SOLID,
  val clockFrameShape: ClockFrameShape = ClockFrameShape.NONE,
  val clockFrameStyle: ClockFrameStyle = ClockFrameStyle.FROSTED,
  val clockFrameOpacity: Float = 0.28f,
  val clockScale: Float = 1.0f,
  val clockPosX: Float = 0.5f,
  val clockPosY: Float = 0.27f,
  val clockRotationDeg: Float = 0f,
  val clockAlpha: Float = 1.0f,
  val attachDateToClock: Boolean = true,
  val clockLetterSpacingSp: Float = 0f,
  val clockGlowIntensity: Float = 0.25f,
  val clockVerticalAlign: ClockVerticalAlign = ClockVerticalAlign.TOP,
  val analogShowNumbers: Boolean = true,
  val is24HourFormat: Boolean = false,
  val showSeconds: Boolean = false,
  val showDatePill: Boolean = true,
  val showBatteryWidget: Boolean = true,
  val showWeatherWidget: Boolean = true,
  val showFocusWidget: Boolean = false,
  val showMediaCard: Boolean = false,
  val showNowBar: Boolean = true,
  val nowBarStyle: NowBarStyle = NowBarStyle.AURORA_GLOW,
  val nowBarScale: Float = 1.0f,
  val nowBarWidthFraction: Float = 0.88f,
  val showSampleNotifs: Boolean = false,
  val quoteText: String = "Stay focused, stay curious",
  val showQuotePill: Boolean = true,
  val customTexts: List<LockScreenTextItem> = emptyList(),
  val iconPackStyle: IconPackStyle = IconPackStyle.ROUNDED_CLASSIC,
  val iconShape: LockIconShape = LockIconShape.CIRCLE,
  val iconScale: Float = 1.0f,
  val showVolumePanel: Boolean = true,
  val volumePanelStyle: VolumePanelStyle = VolumePanelStyle.FROSTED_GLASS,
  val volumePanelShape: VolumePanelShape = VolumePanelShape.CAPSULE,
  val volumePanelEffect: VolumePanelEffect = VolumePanelEffect.GLOW_PULSE,
  val volumeTrackStyle: VolumeTrackStyle = VolumeTrackStyle.SMOOTH_FILL,
  val volumePanelOrientation: VolumePanelOrientation = VolumePanelOrientation.VERTICAL,
  val volumePanelScale: Float = 1.0f,
  val volumePanelLengthScale: Float = 1.0f,
  val volumeTrackThickness: Float = 1.0f,
  val volumePanelOpacity: Float = 0.86f,
  val volumeBorderWidthDp: Float = 1.2f,
  val volumePanelRotationDeg: Float = 0f,
  val volumePanelPosX: Float = 0.88f,
  val volumePanelPosY: Float = 0.44f,
  val volumeAccentColorHex: Long = 0xFF56E0E0L,
  val volumeSecondaryColorHex: Long = 0xFFB79CFFL,
  val volumeShowPercentage: Boolean = true,
  val volumeShowMuteButton: Boolean = true,
  val volumeShowDragHandle: Boolean = true,
  val volumeShowExpandBtn: Boolean = true,
  val volumePanelLockedPos: Boolean = false,
  val showLockCustomWidget: Boolean = true,
  val widgetKind: WidgetKind = WidgetKind.QUICK_STATS,
  val widgetStyle: WidgetSurfaceStyle = WidgetSurfaceStyle.AURORA_GRADIENT,
  val widgetShape: WidgetShape = WidgetShape.SQUIRCLE,
  val widgetFont: ClockFont = ClockFont.OUTFIT,
  val widgetPrimaryColorHex: Long = 0xFF56E0E0L,
  val widgetSecondaryColorHex: Long = 0xFFB79CFFL,
  val widgetTextColorHex: Long = 0xFFF4F6FBL,
  val widgetOpacity: Float = 0.88f,
  val widgetBorderWidthDp: Float = 1.4f,
  val widgetCornerRadiusDp: Float = 22f,
  val widgetScale: Float = 1.0f,
  val widgetWidthFraction: Float = 0.84f,
  val widgetPosX: Float = 0.50f,
  val widgetPosY: Float = 0.54f,
  val widgetShowTitle: Boolean = true,
  val widgetShowSubtitle: Boolean = true,
  val widgetShowIcon: Boolean = true,
  val widgetShowProgressBar: Boolean = true,
  val widgetCustomTitle: String = "Daily Focus",
  val widgetCustomSubtitle: String = "Stay calm & create something great",
  val widgetFocusMinutes: Int = 25,
  val widgetIs24Hour: Boolean = false,
  val edgePanelEnabled: Boolean = true,
  val edgeSide: EdgeSide = EdgeSide.RIGHT,
  val edgePanelStyle: EdgePanelStyle = EdgePanelStyle.AURORA_NEON,
  val edgeHandleShape: EdgeHandleShape = EdgeHandleShape.PILL_BAR,
  val edgeTriggerMode: EdgeTriggerMode = EdgeTriggerMode.TAP_OR_SWIPE,
  val edgeHandlePosY: Float = 0.48f,
  val edgeHandleWidthDp: Float = 9f,
  val edgeHandleHeightDp: Float = 96f,
  val edgeHandleOpacity: Float = 0.88f,
  val edgePanelWidthDp: Float = 148f,
  val edgePanelCornerRadiusDp: Float = 24f,
  val edgePanelOpacity: Float = 0.90f,
  val edgePrimaryColorHex: Long = 0xFF56E0E0L,
  val edgeSecondaryColorHex: Long = 0xFFB79CFFL,
  val edgeShowLabels: Boolean = true,
  val edgeShowSmartSelect: Boolean = true,
  val edgeShowOcrCopy: Boolean = true,
  val edgeShowScreenshotPick: Boolean = true,
  val edgeShowQuickTools: Boolean = true,
  val edgeSmartSelectShape: SmartSelectShape = SmartSelectShape.CORNER_BRACKETS,
  val leftShortcut: ShortcutAction = ShortcutAction.FLASHLIGHT,
  val rightShortcut: ShortcutAction = ShortcutAction.CAMERA,
)

@Immutable
data class LockScreenPreset(
  val id: String,
  val name: String,
  val subtitle: String,
  val config: LockScreenConfig,
  val isBuiltIn: Boolean = false,
)

object LockCraftCatalog {
  val curatedWallpapers = listOf(
    CuratedWallpaper(
      id = "aurora",
      title = "Alpine Aurora",
      drawableRes = R.drawable.img_wall_aurora,
      recommendedClockColorHex = 0xFFF4F6FBL,
    ),
    CuratedWallpaper(
      id = "terracotta",
      title = "Terracotta Dusk",
      drawableRes = R.drawable.img_wall_terracotta,
      recommendedClockColorHex = 0xFFFFF7EDL,
    ),
    CuratedWallpaper(
      id = "glass_bloom",
      title = "Obsidian Silk",
      drawableRes = R.drawable.img_wall_glass_bloom,
      recommendedClockColorHex = 0xFFEBD9FFL,
    ),
    CuratedWallpaper(
      id = "botanical",
      title = "Nordic Mist",
      drawableRes = R.drawable.img_wall_botanical,
      recommendedClockColorHex = 0xFF16202AL,
    ),
  )

  val gradientWallpapers = listOf(
    GradientWallpaper(
      id = "midnight_velvet",
      title = "Midnight Velvet",
      topColorHex = 0xFF0A0D18L,
      middleColorHex = 0xFF1A1F3CL,
      bottomColorHex = 0xFF0F2D38L,
      recommendedClockColorHex = 0xFF56E0E0L,
    ),
    GradientWallpaper(
      id = "sunset_amber",
      title = "Solar Dusk",
      topColorHex = 0xFF1C1427L,
      middleColorHex = 0xFF6B2D5CL,
      bottomColorHex = 0xFFE27D60L,
      recommendedClockColorHex = 0xFFFFF3E0L,
    ),
    GradientWallpaper(
      id = "amoled_pure",
      title = "Pure AMOLED",
      topColorHex = 0xFF000000L,
      middleColorHex = 0xFF05070DL,
      bottomColorHex = 0xFF0B111EL,
      recommendedClockColorHex = 0xFFF4F6FBL,
    ),
    GradientWallpaper(
      id = "sage_horizon",
      title = "Sage Horizon",
      topColorHex = 0xFF102420L,
      middleColorHex = 0xFF20483FL,
      bottomColorHex = 0xFF6E9A84L,
      recommendedClockColorHex = 0xFFE9F7EFL,
    ),
  )

  val clockColorSwatches = listOf(
    ColorSwatchOption("snow", "Snow", 0xFFF4F6FBL),
    ColorSwatchOption("cream", "Cream", 0xFFFFF3E0L),
    ColorSwatchOption("cyan", "Cyan", 0xFF56E0E0L),
    ColorSwatchOption("coral", "Coral", 0xFFFF8E72L),
    ColorSwatchOption("lavender", "Lilac", 0xFFD5B8FFL),
    ColorSwatchOption("mint", "Mint", 0xFF8FF5C5L),
    ColorSwatchOption("ink", "Ink", 0xFF16202AL),
  )

  val tintOptions = listOf(
    ColorSwatchOption("none", "None", 0x00000000L),
    ColorSwatchOption("cyan", "Teal", 0x3300A8A8L),
    ColorSwatchOption("amber", "Warm", 0x33D97706L),
    ColorSwatchOption("violet", "Violet", 0x337C3AEDL),
    ColorSwatchOption("noir", "Noir", 0x44000000L),
  )

  val wakeLightSwatches = listOf(
    ColorSwatchOption("cyan", "Cyan", 0xFF56E0E0L),
    ColorSwatchOption("gold", "Gold", 0xFFFFD180L),
    ColorSwatchOption("coral", "Coral", 0xFFFF8E72L),
    ColorSwatchOption("violet", "Violet", 0xFFB79CFFL),
    ColorSwatchOption("mint", "Mint", 0xFF8FF5C5L),
    ColorSwatchOption("white", "Pure", 0xFFFFFFFFL),
  )

  val nowBarTracks = listOf(
    NowBarTrack(
      id = "midnight_echoes",
      title = "Midnight Echoes",
      artist = "Ambient Sessions",
      durationSec = 222,
      accentStartHex = 0xFF56E0E0L,
      accentEndHex = 0xFF6B4BFFL,
    ),
    NowBarTrack(
      id = "monsoon_lofi",
      title = "Monsoon Lo-Fi",
      artist = "Studio Beats",
      durationSec = 194,
      accentStartHex = 0xFFFF8E72L,
      accentEndHex = 0xFFE066FFL,
    ),
    NowBarTrack(
      id = "alpine_drift",
      title = "Alpine Horizon",
      artist = "Nordic Wave",
      durationSec = 248,
      accentStartHex = 0xFF8FF5C5L,
      accentEndHex = 0xFF3A86FFL,
    ),
    NowBarTrack(
      id = "golden_sitar",
      title = "Evening Raga Chill",
      artist = "Acoustic Flow",
      durationSec = 210,
      accentStartHex = 0xFFFFD180L,
      accentEndHex = 0xFFFF6B6BL,
    ),
  )

  val nowBarSizePresets = listOf(
    NowBarSizePreset("compact", "Compact", scale = 0.80f, widthFraction = 0.70f),
    NowBarSizePreset("standard", "Standard", scale = 1.00f, widthFraction = 0.88f),
    NowBarSizePreset("large", "Large", scale = 1.18f, widthFraction = 0.95f),
    NowBarSizePreset("max", "Max Wide", scale = 1.34f, widthFraction = 1.00f),
  )

  val volumePanelPresets = listOf(
    VolumePanelPreset(
      id = "ios_glass",
      label = "iOS Glass",
      style = VolumePanelStyle.FROSTED_GLASS,
      shape = VolumePanelShape.CAPSULE,
      effect = VolumePanelEffect.SHIMMER_SWEEP,
      trackStyle = VolumeTrackStyle.SMOOTH_FILL,
      orientation = VolumePanelOrientation.VERTICAL,
      primaryColorHex = 0xFFFFFFFFL,
      secondaryColorHex = 0xFF56E0E0L,
      opacity = 0.78f,
      borderWidthDp = 1.0f,
    ),
    VolumePanelPreset(
      id = "one_ui_pill",
      label = "One UI Pill",
      style = VolumePanelStyle.AURORA_PRISM,
      shape = VolumePanelShape.CAPSULE,
      effect = VolumePanelEffect.GLOW_PULSE,
      trackStyle = VolumeTrackStyle.THUMB_PILL,
      orientation = VolumePanelOrientation.VERTICAL,
      primaryColorHex = 0xFF56E0E0L,
      secondaryColorHex = 0xFF8FF5C5L,
      opacity = 0.90f,
      borderWidthDp = 1.4f,
    ),
    VolumePanelPreset(
      id = "cyber_neon",
      label = "Cyber Neon",
      style = VolumePanelStyle.NEON_CYBER,
      shape = VolumePanelShape.SHARP_TECH,
      effect = VolumePanelEffect.NEON_SPECTRUM,
      trackStyle = VolumeTrackStyle.WAVE_RIBBON,
      orientation = VolumePanelOrientation.VERTICAL,
      primaryColorHex = 0xFF56E0E0L,
      secondaryColorHex = 0xFFFF8E72L,
      opacity = 0.94f,
      borderWidthDp = 2.0f,
    ),
    VolumePanelPreset(
      id = "nothing_matrix",
      label = "Segmented HUD",
      style = VolumePanelStyle.OBSIDIAN_DARK,
      shape = VolumePanelShape.HEX_BEVEL,
      effect = VolumePanelEffect.WAVE_EQ,
      trackStyle = VolumeTrackStyle.SEGMENTED_BLOCKS,
      orientation = VolumePanelOrientation.VERTICAL,
      primaryColorHex = 0xFFFF8E72L,
      secondaryColorHex = 0xFFFFD180L,
      opacity = 0.96f,
      borderWidthDp = 1.3f,
    ),
    VolumePanelPreset(
      id = "chrome_bar",
      label = "Chrome Bar",
      style = VolumePanelStyle.LIQUID_CHROME,
      shape = VolumePanelShape.PILL_CUTOUT,
      effect = VolumePanelEffect.SPARKLE_MIST,
      trackStyle = VolumeTrackStyle.SMOOTH_FILL,
      orientation = VolumePanelOrientation.HORIZONTAL,
      primaryColorHex = 0xFFB79CFFL,
      secondaryColorHex = 0xFF56E0E0L,
      opacity = 0.88f,
      borderWidthDp = 1.6f,
    ),
    VolumePanelPreset(
      id = "pastel_card",
      label = "Soft Card",
      style = VolumePanelStyle.SOFT_PASTEL,
      shape = VolumePanelShape.NOTCH_CARD,
      effect = VolumePanelEffect.RIPPLE_BOUNCE,
      trackStyle = VolumeTrackStyle.THUMB_PILL,
      orientation = VolumePanelOrientation.HORIZONTAL,
      primaryColorHex = 0xFFFFD180L,
      secondaryColorHex = 0xFFFF8E72L,
      opacity = 0.88f,
      borderWidthDp = 1.2f,
    ),
  )

  val customWidgetPresets = listOf(
    CustomWidgetPreset(
      id = "aurora_dash",
      label = "Aurora Dash",
      kind = WidgetKind.QUICK_STATS,
      style = WidgetSurfaceStyle.AURORA_GRADIENT,
      shape = WidgetShape.SQUIRCLE,
      font = ClockFont.OUTFIT,
      primaryColorHex = 0xFF56E0E0L,
      secondaryColorHex = 0xFFB79CFFL,
      textColorHex = 0xFFF4F6FBL,
      opacity = 0.90f,
      borderWidthDp = 1.4f,
      cornerRadiusDp = 22f,
    ),
    CustomWidgetPreset(
      id = "amoled_clock",
      label = "AMOLED Clock",
      kind = WidgetKind.DIGITAL_CLOCK_DATE,
      style = WidgetSurfaceStyle.AMOLED_DARK,
      shape = WidgetShape.SHARP_TECH,
      font = ClockFont.SPACE_GROTESK,
      primaryColorHex = 0xFF8FF5C5L,
      secondaryColorHex = 0xFF56E0E0L,
      textColorHex = 0xFFFFFFFFL,
      opacity = 0.96f,
      borderWidthDp = 1.1f,
      cornerRadiusDp = 14f,
    ),
    CustomWidgetPreset(
      id = "cyber_battery",
      label = "Cyber Power",
      kind = WidgetKind.BATTERY_POWER,
      style = WidgetSurfaceStyle.NEON_CYBER,
      shape = WidgetShape.HEX_BEVEL,
      font = ClockFont.JETBRAINS_MONO,
      primaryColorHex = 0xFF56E0E0L,
      secondaryColorHex = 0xFFFF8E72L,
      textColorHex = 0xFFF4F6FBL,
      opacity = 0.94f,
      borderWidthDp = 2.0f,
      cornerRadiusDp = 16f,
    ),
    CustomWidgetPreset(
      id = "pastel_focus",
      label = "Pastel Focus",
      kind = WidgetKind.FOCUS_TIMER,
      style = WidgetSurfaceStyle.SOFT_PASTEL,
      shape = WidgetShape.CAPSULE,
      font = ClockFont.PLUS_JAKARTA,
      primaryColorHex = 0xFF3A86FFL,
      secondaryColorHex = 0xFFB79CFFL,
      textColorHex = 0xFF16202AL,
      opacity = 0.92f,
      borderWidthDp = 1.2f,
      cornerRadiusDp = 28f,
    ),
    CustomWidgetPreset(
      id = "glass_weather",
      label = "Glass Sky",
      kind = WidgetKind.WEATHER_SKY,
      style = WidgetSurfaceStyle.FROSTED_GLASS,
      shape = WidgetShape.NOTCH_CARD,
      font = ClockFont.OUTFIT,
      primaryColorHex = 0xFFFFD180L,
      secondaryColorHex = 0xFF56E0E0L,
      textColorHex = 0xFFF4F6FBL,
      opacity = 0.78f,
      borderWidthDp = 1.2f,
      cornerRadiusDp = 22f,
    ),
    CustomWidgetPreset(
      id = "editorial_note",
      label = "Editorial Note",
      kind = WidgetKind.CUSTOM_NOTE,
      style = WidgetSurfaceStyle.MINIMAL_CLEAR,
      shape = WidgetShape.SQUIRCLE,
      font = ClockFont.PLAYFAIR,
      primaryColorHex = 0xFFFFD180L,
      secondaryColorHex = 0xFFFF8E72L,
      textColorHex = 0xFFFFF3E0L,
      opacity = 0.56f,
      borderWidthDp = 1.0f,
      cornerRadiusDp = 20f,
    ),
  )

  val edgePanelPresets = listOf(
    EdgePanelPreset(
      id = "aurora_smart",
      label = "Aurora Smart",
      side = EdgeSide.RIGHT,
      style = EdgePanelStyle.AURORA_NEON,
      handleShape = EdgeHandleShape.PILL_BAR,
      smartSelectShape = SmartSelectShape.CORNER_BRACKETS,
      primaryColorHex = 0xFF56E0E0L,
      secondaryColorHex = 0xFFB79CFFL,
      panelOpacity = 0.92f,
      cornerRadiusDp = 24f,
    ),
    EdgePanelPreset(
      id = "galaxy_glass",
      label = "Galaxy Glass",
      side = EdgeSide.RIGHT,
      style = EdgePanelStyle.FROSTED_GLASS,
      handleShape = EdgeHandleShape.CURVED_TAB,
      smartSelectShape = SmartSelectShape.ROUNDED_BOX,
      primaryColorHex = 0xFFFFFFFFL,
      secondaryColorHex = 0xFF56E0E0L,
      panelOpacity = 0.84f,
      cornerRadiusDp = 28f,
    ),
    EdgePanelPreset(
      id = "cyber_scan",
      label = "Cyber Scanner",
      side = EdgeSide.LEFT,
      style = EdgePanelStyle.CYBER_GRID,
      handleShape = EdgeHandleShape.GLOW_LINE,
      smartSelectShape = SmartSelectShape.CYBER_RETICLE,
      primaryColorHex = 0xFF8FF5C5L,
      secondaryColorHex = 0xFF56E0E0L,
      panelOpacity = 0.94f,
      cornerRadiusDp = 16f,
    ),
    EdgePanelPreset(
      id = "amoled_pro",
      label = "AMOLED Edge",
      side = EdgeSide.RIGHT,
      style = EdgePanelStyle.AMOLED_DARK,
      handleShape = EdgeHandleShape.DOT_CAPSULE,
      smartSelectShape = SmartSelectShape.AURORA_GLOW,
      primaryColorHex = 0xFFFF8E72L,
      secondaryColorHex = 0xFFFFD180L,
      panelOpacity = 0.96f,
      cornerRadiusDp = 22f,
    ),
    EdgePanelPreset(
      id = "pastel_wing",
      label = "Soft Wing",
      side = EdgeSide.LEFT,
      style = EdgePanelStyle.SOFT_PASTEL,
      handleShape = EdgeHandleShape.NOTCH_WING,
      smartSelectShape = SmartSelectShape.ROUNDED_BOX,
      primaryColorHex = 0xFF3A86FFL,
      secondaryColorHex = 0xFFB79CFFL,
      panelOpacity = 0.90f,
      cornerRadiusDp = 26f,
    ),
    EdgePanelPreset(
      id = "chrome_bar",
      label = "Liquid Chrome",
      side = EdgeSide.RIGHT,
      style = EdgePanelStyle.LIQUID_CHROME,
      handleShape = EdgeHandleShape.PILL_BAR,
      smartSelectShape = SmartSelectShape.CORNER_BRACKETS,
      primaryColorHex = 0xFFB79CFFL,
      secondaryColorHex = 0xFF56E0E0L,
      panelOpacity = 0.88f,
      cornerRadiusDp = 24f,
    ),
  )

  val builtInPresets = listOf(
    LockScreenPreset(
      id = "preset_aurora_stacked",
      name = "Aurora Stacked",
      subtitle = "Bold two-line clock over alpine aurora",
      isBuiltIn = true,
      config = LockScreenConfig(
        wallpaperKind = WallpaperKind.CURATED_IMAGE,
        curatedWallpaperId = "aurora",
        clockLayout = ClockLayout.BOLD_STACKED,
        clockFont = ClockFont.OUTFIT,
        clockColorHex = 0xFFF4F6FBL,
        showDatePill = true,
        showBatteryWidget = true,
        showWeatherWidget = true,
        quoteText = "Quiet minds build bright futures",
      ),
    ),
    LockScreenPreset(
      id = "preset_hybrid_orb",
      name = "Orbital Hybrid",
      subtitle = "Radial seconds ring + glass orb frame",
      isBuiltIn = true,
      config = LockScreenConfig(
        wallpaperKind = WallpaperKind.CURATED_IMAGE,
        curatedWallpaperId = "glass_bloom",
        clockLayout = ClockLayout.ANALOG_HYBRID,
        clockFrameShape = ClockFrameShape.ORB,
        clockFrameStyle = ClockFrameStyle.GRADIENT_GLASS,
        clockFillMode = ClockFillMode.GRADIENT_AURORA,
        clockFont = ClockFont.SPACE_GROTESK,
        clockColorHex = 0xFF56E0E0L,
        showSeconds = true,
        showDatePill = true,
        showBatteryWidget = true,
        quoteText = "Precision in every second",
      ),
    ),
    LockScreenPreset(
      id = "preset_hollow_poster",
      name = "Hollow Poster",
      subtitle = "Outlined condensed display in arch frame",
      isBuiltIn = true,
      config = LockScreenConfig(
        wallpaperKind = WallpaperKind.CURATED_IMAGE,
        curatedWallpaperId = "terracotta",
        clockLayout = ClockLayout.OUTLINE_HOLLOW,
        clockFrameShape = ClockFrameShape.ARCH,
        clockFrameStyle = ClockFrameStyle.NEON_BORDER,
        clockFont = ClockFont.BEBAS_NEUE,
        clockColorHex = 0xFFFFF3E0L,
        clockLetterSpacingSp = 3f,
        showDatePill = true,
        showFocusWidget = true,
        quoteText = "Slow down and breathe",
      ),
    ),
    LockScreenPreset(
      id = "preset_analog_zen",
      name = "Hex Analog Dial",
      subtitle = "Live analog hands inside frosted hexagon",
      isBuiltIn = true,
      config = LockScreenConfig(
        wallpaperKind = WallpaperKind.CURATED_IMAGE,
        curatedWallpaperId = "botanical",
        clockLayout = ClockLayout.ANALOG_MINIMAL,
        clockFrameShape = ClockFrameShape.HEXAGON,
        clockFrameStyle = ClockFrameStyle.FROSTED,
        clockFrameOpacity = 0.35f,
        clockColorHex = 0xFF16202AL,
        backdropDimAlpha = 0.0f,
        vignetteEnabled = false,
        showSeconds = true,
        showDatePill = true,
        showBatteryWidget = true,
        quoteText = "Fresh start every morning",
      ),
    ),
  )

  fun findCurated(id: String): CuratedWallpaper =
    curatedWallpapers.firstOrNull { it.id == id } ?: curatedWallpapers.first()

  fun findGradient(id: String): GradientWallpaper =
    gradientWallpapers.firstOrNull { it.id == id } ?: gradientWallpapers.first()
}
