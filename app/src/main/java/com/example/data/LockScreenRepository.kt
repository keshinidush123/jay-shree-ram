package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.BatteryManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockFillMode
import com.example.model.ClockFont
import com.example.model.ClockFrameShape
import com.example.model.ClockFrameStyle
import com.example.model.ClockLayout
import com.example.model.ClockVerticalAlign
import com.example.model.ClockWakeAnimation
import com.example.model.EdgeHandleShape
import com.example.model.EdgePanelStyle
import com.example.model.EdgeSide
import com.example.model.EdgeTriggerMode
import com.example.model.IconPackStyle
import com.example.model.LockIconShape
import com.example.model.LockScreenConfig
import com.example.model.LockScreenPreset
import com.example.model.LockScreenTextItem
import com.example.model.LockTextStyle
import com.example.model.NowBarStyle
import com.example.model.ShortcutAction
import com.example.model.SmartSelectShape
import com.example.model.VolumePanelEffect
import com.example.model.VolumePanelOrientation
import com.example.model.VolumePanelShape
import com.example.model.VolumePanelStyle
import com.example.model.VolumeTrackStyle
import com.example.model.WakeEasingStyle
import com.example.model.WakeFlashEffect
import com.example.model.WallpaperKind
import com.example.model.WallpaperWakeAnimation
import com.example.model.WidgetKind
import com.example.model.WidgetShape
import com.example.model.WidgetSurfaceStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.lockCraftDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "lockcraft_prefs")

data class DeviceBatteryInfo(
  val levelPercent: Int,
  val isCharging: Boolean,
)

class LockScreenRepository(private val context: Context) {

  private object Keys {
    val ACTIVE_CONFIG = stringPreferencesKey("active_config_json")
    val SAVED_PRESETS = stringPreferencesKey("saved_presets_json")
    val GALLERY_PHOTOS = stringPreferencesKey("gallery_photos_json")
  }

  val activeConfigFlow: Flow<LockScreenConfig> =
    context.lockCraftDataStore.data.map { prefs ->
      val raw = prefs[Keys.ACTIVE_CONFIG]
      if (raw.isNullOrBlank()) LockScreenConfig()
      else runCatching { decodeConfig(JSONObject(raw)) }.getOrElse { LockScreenConfig() }
    }

  val savedPresetsFlow: Flow<List<LockScreenPreset>> =
    context.lockCraftDataStore.data.map { prefs ->
      val raw = prefs[Keys.SAVED_PRESETS]
      if (raw.isNullOrBlank()) emptyList()
      else runCatching { decodePresetList(JSONArray(raw)) }.getOrElse { emptyList() }
    }

  val userGalleryPhotosFlow: Flow<List<String>> =
    context.lockCraftDataStore.data.map { prefs ->
      val raw = prefs[Keys.GALLERY_PHOTOS]
      if (raw.isNullOrBlank()) emptyList()
      else runCatching { decodeStringList(JSONArray(raw)) }
        .getOrElse { emptyList() }
        .filter { File(it).exists() }
    }

  suspend fun saveActiveConfig(config: LockScreenConfig) {
    context.lockCraftDataStore.edit { prefs ->
      prefs[Keys.ACTIVE_CONFIG] = encodeConfig(config).toString()
    }
  }

  suspend fun importGalleryPhoto(uri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val dir = File(context.filesDir, "gallery_walls").apply { mkdirs() }
        val targetFile = File(dir, "wall_${System.currentTimeMillis()}.jpg")

        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, opts)
        }
        val reqMax = 1440
        var sample = 1
        while (opts.outWidth / sample > reqMax * 2 || opts.outHeight / sample > reqMax * 2) {
          sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@runCatching null

        FileOutputStream(targetFile).use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        if (!bitmap.isRecycled) bitmap.recycle()

        val savedPath = targetFile.absolutePath
        context.lockCraftDataStore.edit { prefs ->
          val current = prefs[Keys.GALLERY_PHOTOS]?.let { raw ->
            runCatching { decodeStringList(JSONArray(raw)) }.getOrNull()
          } ?: emptyList()
          val updated = (listOf(savedPath) + current.filter { File(it).exists() }).take(16)
          prefs[Keys.GALLERY_PHOTOS] = JSONArray(updated).toString()
        }
        savedPath
      }.getOrNull()
    }

  suspend fun saveCapturedBitmapAsWallpaper(bitmap: Bitmap): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val dir = File(context.filesDir, "gallery_walls").apply { mkdirs() }
        val targetFile = File(dir, "capture_wall_${System.currentTimeMillis()}.jpg")
        FileOutputStream(targetFile).use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }
        val savedPath = targetFile.absolutePath
        context.lockCraftDataStore.edit { prefs ->
          val current = prefs[Keys.GALLERY_PHOTOS]?.let { raw ->
            runCatching { decodeStringList(JSONArray(raw)) }.getOrNull()
          } ?: emptyList()
          val updated = (listOf(savedPath) + current.filter { File(it).exists() }).take(16)
          prefs[Keys.GALLERY_PHOTOS] = JSONArray(updated).toString()
        }
        savedPath
      }.getOrNull()
    }

  suspend fun removeGalleryPhoto(path: String) {
    withContext(Dispatchers.IO) {
      runCatching { File(path).delete() }
    }
    context.lockCraftDataStore.edit { prefs ->
      val current = prefs[Keys.GALLERY_PHOTOS]?.let { raw ->
        runCatching { decodeStringList(JSONArray(raw)) }.getOrNull()
      } ?: emptyList()
      val updated = current.filterNot { it == path }
      prefs[Keys.GALLERY_PHOTOS] = JSONArray(updated).toString()
    }
  }

  suspend fun saveCustomPreset(preset: LockScreenPreset) {
    context.lockCraftDataStore.edit { prefs ->
      val current =
        prefs[Keys.SAVED_PRESETS]?.let { raw ->
          runCatching { decodePresetList(JSONArray(raw)) }.getOrNull()
        } ?: emptyList()
      val updated = listOf(preset) + current.filterNot { it.id == preset.id }
      prefs[Keys.SAVED_PRESETS] = encodePresetList(updated).toString()
    }
  }

  suspend fun deleteCustomPreset(presetId: String) {
    context.lockCraftDataStore.edit { prefs ->
      val current =
        prefs[Keys.SAVED_PRESETS]?.let { raw ->
          runCatching { decodePresetList(JSONArray(raw)) }.getOrNull()
        } ?: emptyList()
      val updated = current.filterNot { it.id == presetId }
      prefs[Keys.SAVED_PRESETS] = encodePresetList(updated).toString()
    }
  }

  fun readDeviceBattery(): DeviceBatteryInfo {
    val intentStatus =
      context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intentStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intentStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val status = intentStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val percent =
      if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 86
    val charging =
      status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL
    return DeviceBatteryInfo(levelPercent = percent, isCharging = charging)
  }

  private fun encodeConfig(c: LockScreenConfig): JSONObject =
    JSONObject().apply {
      put("wallpaperKind", c.wallpaperKind.name)
      put("curatedWallpaperId", c.curatedWallpaperId)
      put("gradientWallpaperId", c.gradientWallpaperId)
      put("customPhotoUri", c.customPhotoUri ?: "")
      put("backdropBlurDp", c.backdropBlurDp.toDouble())
      put("backdropDimAlpha", c.backdropDimAlpha.toDouble())
      put("vignetteEnabled", c.vignetteEnabled)
      put("tintColorHex", c.tintColorHex)
      put("wakeAnimation", c.wakeAnimation.name)
      put("wakeAnimDurationMs", c.wakeAnimDurationMs)
      put("wakeStartDelayMs", c.wakeStartDelayMs)
      put("clockWakeDelayMs", c.clockWakeDelayMs)
      put("clockWakeDurationMs", c.clockWakeDurationMs)
      put("clockWakeAnimation", c.clockWakeAnimation.name)
      put("wakeEasingStyle", c.wakeEasingStyle.name)
      put("wakeFlashEffect", c.wakeFlashEffect.name)
      put("wakeFlashColorHex", c.wakeFlashColorHex)
      put("wakeFromBlack", c.wakeFromBlack)
      put("wakeStaggerWidgets", c.wakeStaggerWidgets)
      put("clockLayout", c.clockLayout.name)
      put("clockFont", c.clockFont.name)
      put("clockColorHex", c.clockColorHex)
      put("clockFillMode", c.clockFillMode.name)
      put("clockFrameShape", c.clockFrameShape.name)
      put("clockFrameStyle", c.clockFrameStyle.name)
      put("clockFrameOpacity", c.clockFrameOpacity.toDouble())
      put("clockScale", c.clockScale.toDouble())
      put("clockPosX", c.clockPosX.toDouble())
      put("clockPosY", c.clockPosY.toDouble())
      put("clockRotationDeg", c.clockRotationDeg.toDouble())
      put("clockAlpha", c.clockAlpha.toDouble())
      put("attachDateToClock", c.attachDateToClock)
      put("clockLetterSpacingSp", c.clockLetterSpacingSp.toDouble())
      put("clockGlowIntensity", c.clockGlowIntensity.toDouble())
      put("clockVerticalAlign", c.clockVerticalAlign.name)
      put("analogShowNumbers", c.analogShowNumbers)
      put("is24HourFormat", c.is24HourFormat)
      put("showSeconds", c.showSeconds)
      put("showDatePill", c.showDatePill)
      put("showBatteryWidget", c.showBatteryWidget)
      put("showWeatherWidget", c.showWeatherWidget)
      put("showFocusWidget", c.showFocusWidget)
      put("showMediaCard", c.showMediaCard)
      put("showNowBar", c.showNowBar)
      put("nowBarStyle", c.nowBarStyle.name)
      put("nowBarScale", c.nowBarScale.toDouble())
      put("nowBarWidthFraction", c.nowBarWidthFraction.toDouble())
      put("showSampleNotifs", c.showSampleNotifs)
      put("quoteText", c.quoteText)
      put("showQuotePill", c.showQuotePill)
      put("customTexts", encodeTextItems(c.customTexts))
      put("iconPackStyle", c.iconPackStyle.name)
      put("iconShape", c.iconShape.name)
      put("iconScale", c.iconScale.toDouble())
      put("showVolumePanel", c.showVolumePanel)
      put("volumePanelStyle", c.volumePanelStyle.name)
      put("volumePanelShape", c.volumePanelShape.name)
      put("volumePanelEffect", c.volumePanelEffect.name)
      put("volumeTrackStyle", c.volumeTrackStyle.name)
      put("volumePanelOrientation", c.volumePanelOrientation.name)
      put("volumePanelScale", c.volumePanelScale.toDouble())
      put("volumePanelLengthScale", c.volumePanelLengthScale.toDouble())
      put("volumeTrackThickness", c.volumeTrackThickness.toDouble())
      put("volumePanelOpacity", c.volumePanelOpacity.toDouble())
      put("volumeBorderWidthDp", c.volumeBorderWidthDp.toDouble())
      put("volumePanelRotationDeg", c.volumePanelRotationDeg.toDouble())
      put("volumePanelPosX", c.volumePanelPosX.toDouble())
      put("volumePanelPosY", c.volumePanelPosY.toDouble())
      put("volumeAccentColorHex", c.volumeAccentColorHex)
      put("volumeSecondaryColorHex", c.volumeSecondaryColorHex)
      put("volumeShowPercentage", c.volumeShowPercentage)
      put("volumeShowMuteButton", c.volumeShowMuteButton)
      put("volumeShowDragHandle", c.volumeShowDragHandle)
      put("volumeShowExpandBtn", c.volumeShowExpandBtn)
      put("volumePanelLockedPos", c.volumePanelLockedPos)
      put("showLockCustomWidget", c.showLockCustomWidget)
      put("widgetKind", c.widgetKind.name)
      put("widgetStyle", c.widgetStyle.name)
      put("widgetShape", c.widgetShape.name)
      put("widgetFont", c.widgetFont.name)
      put("widgetPrimaryColorHex", c.widgetPrimaryColorHex)
      put("widgetSecondaryColorHex", c.widgetSecondaryColorHex)
      put("widgetTextColorHex", c.widgetTextColorHex)
      put("widgetOpacity", c.widgetOpacity.toDouble())
      put("widgetBorderWidthDp", c.widgetBorderWidthDp.toDouble())
      put("widgetCornerRadiusDp", c.widgetCornerRadiusDp.toDouble())
      put("widgetScale", c.widgetScale.toDouble())
      put("widgetWidthFraction", c.widgetWidthFraction.toDouble())
      put("widgetPosX", c.widgetPosX.toDouble())
      put("widgetPosY", c.widgetPosY.toDouble())
      put("widgetShowTitle", c.widgetShowTitle)
      put("widgetShowSubtitle", c.widgetShowSubtitle)
      put("widgetShowIcon", c.widgetShowIcon)
      put("widgetShowProgressBar", c.widgetShowProgressBar)
      put("widgetCustomTitle", c.widgetCustomTitle)
      put("widgetCustomSubtitle", c.widgetCustomSubtitle)
      put("widgetFocusMinutes", c.widgetFocusMinutes)
      put("widgetIs24Hour", c.widgetIs24Hour)
      put("edgePanelEnabled", c.edgePanelEnabled)
      put("edgeSide", c.edgeSide.name)
      put("edgePanelStyle", c.edgePanelStyle.name)
      put("edgeHandleShape", c.edgeHandleShape.name)
      put("edgeTriggerMode", c.edgeTriggerMode.name)
      put("edgeHandlePosY", c.edgeHandlePosY.toDouble())
      put("edgeHandleWidthDp", c.edgeHandleWidthDp.toDouble())
      put("edgeHandleHeightDp", c.edgeHandleHeightDp.toDouble())
      put("edgeHandleOpacity", c.edgeHandleOpacity.toDouble())
      put("edgePanelWidthDp", c.edgePanelWidthDp.toDouble())
      put("edgePanelCornerRadiusDp", c.edgePanelCornerRadiusDp.toDouble())
      put("edgePanelOpacity", c.edgePanelOpacity.toDouble())
      put("edgePrimaryColorHex", c.edgePrimaryColorHex)
      put("edgeSecondaryColorHex", c.edgeSecondaryColorHex)
      put("edgeShowLabels", c.edgeShowLabels)
      put("edgeShowSmartSelect", c.edgeShowSmartSelect)
      put("edgeShowOcrCopy", c.edgeShowOcrCopy)
      put("edgeShowScreenshotPick", c.edgeShowScreenshotPick)
      put("edgeShowQuickTools", c.edgeShowQuickTools)
      put("edgeSmartSelectShape", c.edgeSmartSelectShape.name)
      put("leftShortcut", c.leftShortcut.name)
      put("rightShortcut", c.rightShortcut.name)
    }

  private fun decodeConfig(json: JSONObject): LockScreenConfig {
    val photoUri = json.optString("customPhotoUri", "").takeIf { it.isNotBlank() }
    return LockScreenConfig(
      wallpaperKind =
        enumValueOrDefault(json.optString("wallpaperKind"), WallpaperKind.CURATED_IMAGE),
      curatedWallpaperId = json.optString("curatedWallpaperId", "aurora"),
      gradientWallpaperId = json.optString("gradientWallpaperId", "midnight_velvet"),
      customPhotoUri = photoUri,
      backdropBlurDp = json.optDouble("backdropBlurDp", 0.0).toFloat(),
      backdropDimAlpha = json.optDouble("backdropDimAlpha", 0.16).toFloat(),
      vignetteEnabled = json.optBoolean("vignetteEnabled", true),
      tintColorHex = json.optLong("tintColorHex", 0x00000000L),
      wakeAnimation =
        enumValueOrDefault(json.optString("wakeAnimation"), WallpaperWakeAnimation.ZOOM_REVEAL),
      wakeAnimDurationMs = json.optInt("wakeAnimDurationMs", 950).coerceIn(250, 3500),
      wakeStartDelayMs = json.optInt("wakeStartDelayMs", 0).coerceIn(0, 800),
      clockWakeDelayMs = json.optInt("clockWakeDelayMs", 140).coerceIn(0, 700),
      clockWakeDurationMs = json.optInt("clockWakeDurationMs", 650).coerceIn(250, 1800),
      clockWakeAnimation =
        enumValueOrDefault(json.optString("clockWakeAnimation"), ClockWakeAnimation.FADE_FLOAT),
      wakeEasingStyle =
        enumValueOrDefault(json.optString("wakeEasingStyle"), WakeEasingStyle.SMOOTH),
      wakeFlashEffect =
        enumValueOrDefault(json.optString("wakeFlashEffect"), WakeFlashEffect.CENTER_HALO),
      wakeFlashColorHex = json.optLong("wakeFlashColorHex", 0xFF56E0E0L),
      wakeFromBlack = json.optBoolean("wakeFromBlack", true),
      wakeStaggerWidgets = json.optBoolean("wakeStaggerWidgets", true),
      clockLayout = enumValueOrDefault(json.optString("clockLayout"), ClockLayout.BOLD_STACKED),
      clockFont = enumValueOrDefault(json.optString("clockFont"), ClockFont.OUTFIT),
      clockColorHex = json.optLong("clockColorHex", 0xFFF4F6FBL),
      clockFillMode = enumValueOrDefault(json.optString("clockFillMode"), ClockFillMode.SOLID),
      clockFrameShape = enumValueOrDefault(json.optString("clockFrameShape"), ClockFrameShape.NONE),
      clockFrameStyle = enumValueOrDefault(json.optString("clockFrameStyle"), ClockFrameStyle.FROSTED),
      clockFrameOpacity = json.optDouble("clockFrameOpacity", 0.28).toFloat(),
      clockScale = json.optDouble("clockScale", 1.0).toFloat(),
      clockPosX = json.optDouble("clockPosX", 0.5).toFloat(),
      clockPosY = json.optDouble("clockPosY", 0.27).toFloat(),
      clockRotationDeg = json.optDouble("clockRotationDeg", 0.0).toFloat(),
      clockAlpha = json.optDouble("clockAlpha", 1.0).toFloat(),
      attachDateToClock = json.optBoolean("attachDateToClock", true),
      clockLetterSpacingSp = json.optDouble("clockLetterSpacingSp", 0.0).toFloat(),
      clockGlowIntensity = json.optDouble("clockGlowIntensity", 0.25).toFloat(),
      clockVerticalAlign = enumValueOrDefault(json.optString("clockVerticalAlign"), ClockVerticalAlign.TOP),
      analogShowNumbers = json.optBoolean("analogShowNumbers", true),
      is24HourFormat = json.optBoolean("is24HourFormat", false),
      showSeconds = json.optBoolean("showSeconds", false),
      showDatePill = json.optBoolean("showDatePill", true),
      showBatteryWidget = json.optBoolean("showBatteryWidget", true),
      showWeatherWidget = json.optBoolean("showWeatherWidget", true),
      showFocusWidget = json.optBoolean("showFocusWidget", false),
      showMediaCard = json.optBoolean("showMediaCard", false),
      showNowBar = json.optBoolean("showNowBar", true),
      nowBarStyle = enumValueOrDefault(json.optString("nowBarStyle"), NowBarStyle.AURORA_GLOW),
      nowBarScale = json.optDouble("nowBarScale", 1.0).toFloat().coerceIn(0.72f, 1.40f),
      nowBarWidthFraction = json.optDouble("nowBarWidthFraction", 0.88).toFloat().coerceIn(0.58f, 1.00f),
      showSampleNotifs = json.optBoolean("showSampleNotifs", false),
      quoteText = json.optString("quoteText", "Stay focused, stay curious"),
      showQuotePill = json.optBoolean("showQuotePill", true),
      customTexts = json.optJSONArray("customTexts")?.let { decodeTextItems(it) } ?: emptyList(),
      iconPackStyle = enumValueOrDefault(json.optString("iconPackStyle"), IconPackStyle.ROUNDED_CLASSIC),
      iconShape = enumValueOrDefault(json.optString("iconShape"), LockIconShape.CIRCLE),
      iconScale = json.optDouble("iconScale", 1.0).toFloat().coerceIn(0.75f, 1.35f),
      showVolumePanel = json.optBoolean("showVolumePanel", true),
      volumePanelStyle = enumValueOrDefault(json.optString("volumePanelStyle"), VolumePanelStyle.FROSTED_GLASS),
      volumePanelShape = enumValueOrDefault(json.optString("volumePanelShape"), VolumePanelShape.CAPSULE),
      volumePanelEffect = enumValueOrDefault(json.optString("volumePanelEffect"), VolumePanelEffect.GLOW_PULSE),
      volumeTrackStyle = enumValueOrDefault(json.optString("volumeTrackStyle"), VolumeTrackStyle.SMOOTH_FILL),
      volumePanelOrientation = enumValueOrDefault(json.optString("volumePanelOrientation"), VolumePanelOrientation.VERTICAL),
      volumePanelScale = json.optDouble("volumePanelScale", 1.0).toFloat().coerceIn(0.72f, 1.40f),
      volumePanelLengthScale = json.optDouble("volumePanelLengthScale", 1.0).toFloat().coerceIn(0.72f, 1.45f),
      volumeTrackThickness = json.optDouble("volumeTrackThickness", 1.0).toFloat().coerceIn(0.65f, 1.45f),
      volumePanelOpacity = json.optDouble("volumePanelOpacity", 0.86).toFloat().coerceIn(0.25f, 1.0f),
      volumeBorderWidthDp = json.optDouble("volumeBorderWidthDp", 1.2).toFloat().coerceIn(0f, 3.5f),
      volumePanelRotationDeg = json.optDouble("volumePanelRotationDeg", 0.0).toFloat().coerceIn(-30f, 30f),
      volumePanelPosX = json.optDouble("volumePanelPosX", 0.88).toFloat().coerceIn(0.08f, 0.92f),
      volumePanelPosY = json.optDouble("volumePanelPosY", 0.44).toFloat().coerceIn(0.14f, 0.82f),
      volumeAccentColorHex = json.optLong("volumeAccentColorHex", 0xFF56E0E0L),
      volumeSecondaryColorHex = json.optLong("volumeSecondaryColorHex", 0xFFB79CFFL),
      volumeShowPercentage = json.optBoolean("volumeShowPercentage", true),
      volumeShowMuteButton = json.optBoolean("volumeShowMuteButton", true),
      volumeShowDragHandle = json.optBoolean("volumeShowDragHandle", true),
      volumeShowExpandBtn = json.optBoolean("volumeShowExpandBtn", true),
      volumePanelLockedPos = json.optBoolean("volumePanelLockedPos", false),
      showLockCustomWidget = json.optBoolean("showLockCustomWidget", true),
      widgetKind = enumValueOrDefault(json.optString("widgetKind"), WidgetKind.QUICK_STATS),
      widgetStyle = enumValueOrDefault(json.optString("widgetStyle"), WidgetSurfaceStyle.AURORA_GRADIENT),
      widgetShape = enumValueOrDefault(json.optString("widgetShape"), WidgetShape.SQUIRCLE),
      widgetFont = enumValueOrDefault(json.optString("widgetFont"), ClockFont.OUTFIT),
      widgetPrimaryColorHex = json.optLong("widgetPrimaryColorHex", 0xFF56E0E0L),
      widgetSecondaryColorHex = json.optLong("widgetSecondaryColorHex", 0xFFB79CFFL),
      widgetTextColorHex = json.optLong("widgetTextColorHex", 0xFFF4F6FBL),
      widgetOpacity = json.optDouble("widgetOpacity", 0.88).toFloat().coerceIn(0.25f, 1.0f),
      widgetBorderWidthDp = json.optDouble("widgetBorderWidthDp", 1.4).toFloat().coerceIn(0f, 3.5f),
      widgetCornerRadiusDp = json.optDouble("widgetCornerRadiusDp", 22.0).toFloat().coerceIn(0f, 36f),
      widgetScale = json.optDouble("widgetScale", 1.0).toFloat().coerceIn(0.75f, 1.35f),
      widgetWidthFraction = json.optDouble("widgetWidthFraction", 0.84).toFloat().coerceIn(0.52f, 0.96f),
      widgetPosX = json.optDouble("widgetPosX", 0.50).toFloat().coerceIn(0.12f, 0.88f),
      widgetPosY = json.optDouble("widgetPosY", 0.54).toFloat().coerceIn(0.18f, 0.82f),
      widgetShowTitle = json.optBoolean("widgetShowTitle", true),
      widgetShowSubtitle = json.optBoolean("widgetShowSubtitle", true),
      widgetShowIcon = json.optBoolean("widgetShowIcon", true),
      widgetShowProgressBar = json.optBoolean("widgetShowProgressBar", true),
      widgetCustomTitle = json.optString("widgetCustomTitle", "Daily Focus"),
      widgetCustomSubtitle = json.optString("widgetCustomSubtitle", "Stay calm & create something great"),
      widgetFocusMinutes = json.optInt("widgetFocusMinutes", 25).coerceIn(5, 120),
      widgetIs24Hour = json.optBoolean("widgetIs24Hour", false),
      edgePanelEnabled = json.optBoolean("edgePanelEnabled", true),
      edgeSide = enumValueOrDefault(json.optString("edgeSide"), EdgeSide.RIGHT),
      edgePanelStyle = enumValueOrDefault(json.optString("edgePanelStyle"), EdgePanelStyle.AURORA_NEON),
      edgeHandleShape = enumValueOrDefault(json.optString("edgeHandleShape"), EdgeHandleShape.PILL_BAR),
      edgeTriggerMode = enumValueOrDefault(json.optString("edgeTriggerMode"), EdgeTriggerMode.TAP_OR_SWIPE),
      edgeHandlePosY = json.optDouble("edgeHandlePosY", 0.48).toFloat().coerceIn(0.18f, 0.82f),
      edgeHandleWidthDp = json.optDouble("edgeHandleWidthDp", 9.0).toFloat().coerceIn(6f, 18f),
      edgeHandleHeightDp = json.optDouble("edgeHandleHeightDp", 96.0).toFloat().coerceIn(56f, 160f),
      edgeHandleOpacity = json.optDouble("edgeHandleOpacity", 0.88).toFloat().coerceIn(0.30f, 1.0f),
      edgePanelWidthDp = json.optDouble("edgePanelWidthDp", 148.0).toFloat().coerceIn(110f, 220f),
      edgePanelCornerRadiusDp = json.optDouble("edgePanelCornerRadiusDp", 24.0).toFloat().coerceIn(12f, 36f),
      edgePanelOpacity = json.optDouble("edgePanelOpacity", 0.90).toFloat().coerceIn(0.40f, 1.0f),
      edgePrimaryColorHex = json.optLong("edgePrimaryColorHex", 0xFF56E0E0L),
      edgeSecondaryColorHex = json.optLong("edgeSecondaryColorHex", 0xFFB79CFFL),
      edgeShowLabels = json.optBoolean("edgeShowLabels", true),
      edgeShowSmartSelect = json.optBoolean("edgeShowSmartSelect", true),
      edgeShowOcrCopy = json.optBoolean("edgeShowOcrCopy", true),
      edgeShowScreenshotPick = json.optBoolean("edgeShowScreenshotPick", true),
      edgeShowQuickTools = json.optBoolean("edgeShowQuickTools", true),
      edgeSmartSelectShape = enumValueOrDefault(json.optString("edgeSmartSelectShape"), SmartSelectShape.CORNER_BRACKETS),
      leftShortcut = enumValueOrDefault(json.optString("leftShortcut"), ShortcutAction.FLASHLIGHT),
      rightShortcut = enumValueOrDefault(json.optString("rightShortcut"), ShortcutAction.CAMERA),
    )
  }

  private fun encodeTextItems(items: List<LockScreenTextItem>): JSONArray =
    JSONArray().apply {
      items.forEach { item ->
        put(
          JSONObject().apply {
            put("id", item.id)
            put("text", item.text)
            put("font", item.font.name)
            put("colorHex", item.colorHex)
            put("style", item.style.name)
            put("sizeSp", item.sizeSp.toDouble())
            put("posX", item.posX.toDouble())
            put("posY", item.posY.toDouble())
            put("rotationDeg", item.rotationDeg.toDouble())
          },
        )
      }
    }

  private fun decodeTextItems(array: JSONArray): List<LockScreenTextItem> =
    buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val text = obj.optString("text", "")
        if (text.isBlank()) continue
        add(
          LockScreenTextItem(
            id = obj.optString("id", "txt_$i"),
            text = text,
            font = enumValueOrDefault(obj.optString("font"), ClockFont.OUTFIT),
            colorHex = obj.optLong("colorHex", 0xFFF4F6FBL),
            style = enumValueOrDefault(obj.optString("style"), LockTextStyle.FROSTED_PILL),
            sizeSp = obj.optDouble("sizeSp", 16.0).toFloat().coerceIn(11f, 44f),
            posX = obj.optDouble("posX", 0.5).toFloat().coerceIn(0.10f, 0.90f),
            posY = obj.optDouble("posY", 0.65).toFloat().coerceIn(0.12f, 0.86f),
            rotationDeg = obj.optDouble("rotationDeg", 0.0).toFloat().coerceIn(-45f, 45f),
          ),
        )
      }
    }

  private fun encodePresetList(presets: List<LockScreenPreset>): JSONArray =
    JSONArray().apply {
      presets.forEach { preset ->
        put(
          JSONObject().apply {
            put("id", preset.id)
            put("name", preset.name)
            put("subtitle", preset.subtitle)
            put("config", encodeConfig(preset.config))
          },
        )
      }
    }

  private fun decodePresetList(array: JSONArray): List<LockScreenPreset> =
    buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val configObj = obj.optJSONObject("config") ?: continue
        add(
          LockScreenPreset(
            id = obj.optString("id", "custom_$i"),
            name = obj.optString("name", "Custom Theme"),
            subtitle = obj.optString("subtitle", "Saved custom look"),
            config = decodeConfig(configObj),
            isBuiltIn = false,
          ),
        )
      }
    }

  private fun decodeStringList(array: JSONArray): List<String> =
    buildList {
      for (i in 0 until array.length()) {
        val value = array.optString(i, "")
        if (value.isNotBlank()) add(value)
      }
    }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default
}
