package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IconPackStyle
import com.example.model.LockCraftCatalog
import com.example.model.LockIconShape
import com.example.model.LockScreenConfig
import com.example.model.ShortcutAction
import com.example.model.VolumePanelEffect
import com.example.model.VolumePanelOrientation
import com.example.model.VolumePanelShape
import com.example.model.VolumePanelStyle
import com.example.model.VolumeRingerMode
import com.example.model.VolumeTrackStyle
import kotlin.math.roundToInt

@Composable
fun PanelsAndIconsControls(
  config: LockScreenConfig,
  streams: VolumeStreamLevels,
  isVolumePanelExpanded: Boolean,
  onSelectIconPack: (IconPackStyle) -> Unit,
  onSelectIconShape: (LockIconShape) -> Unit,
  onUpdateIconScale: (Float) -> Unit,
  hudActions: VolumeHudActions,
  studioActions: VolumePanelStudioActions,
) {
  Text(
    text = "Icon Pack & Shape",
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
  )

  // Visual Icon Pack Cards
  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    items(IconPackStyle.entries, key = { it.name }) { pack ->
      val selected = config.iconPackStyle == pack
      val previewColors = iconPackColorsFor(
        pack = pack,
        baseTint = Color.White,
        accentColor = Color(config.volumeAccentColorHex),
        isActive = false,
      )
      val shape = lockIconShapeFor(config.iconShape)
      Surface(
        color =
          if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .width(122.dp)
          .testTag("icon_pack_${pack.name.lowercase()}")
          .border(
            width = if (selected) 2.dp else 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outlineVariant,
            shape = RoundedCornerShape(16.dp),
          )
          .clip(RoundedCornerShape(16.dp))
          .clickable { onSelectIconPack(pack) },
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
              ShortcutAction.FLASHLIGHT,
              ShortcutAction.CAMERA,
            ).forEach { act ->
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(30.dp)
                  .clip(shape)
                  .background(previewColors.containerColor)
                  .border(previewColors.borderWidthDp.dp, previewColors.borderColor, shape),
              ) {
                Icon(
                  imageVector = resolveShortcutIcon(act, pack),
                  contentDescription = null,
                  tint = previewColors.iconTint,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
          Text(
            text = pack.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color =
              if (selected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }

  Text(
    text = "Icon Container Shape",
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
  )
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(LockIconShape.entries, key = { it.name }) { iconShape ->
      val selected = config.iconShape == iconShape
      val shape = lockIconShapeFor(iconShape)
      FilterChip(
        selected = selected,
        onClick = { onSelectIconShape(iconShape) },
        leadingIcon = {
          Box(
            modifier = Modifier
              .size(16.dp)
              .clip(shape)
              .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
              ),
          )
        },
        label = { Text(iconShape.label) },
        modifier = Modifier.testTag("icon_shape_${iconShape.name.lowercase()}"),
      )
    }
  }

  PanelSliderRow(
    label = "Icon Size",
    valueText = "${(config.iconScale * 100f).roundToInt()}%",
    value = config.iconScale,
    valueRange = 0.75f..1.35f,
    onValueChange = onUpdateIconScale,
  )

  // Volume Panel Section
  Text(
    text = "Volume Panel Studio",
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
  )

  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { studioActions.onToggleVolumePanel(!config.showVolumePanel) },
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.VolumeUp,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Show Movable Volume Panel",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = "Full HUD styles, 4 audio streams, drag & custom geometry",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(
        checked = config.showVolumePanel,
        onCheckedChange = studioActions.onToggleVolumePanel,
        modifier = Modifier.testTag("toggle_volume_panel"),
      )
    }
  }

  AnimatedVisibility(visible = config.showVolumePanel) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Quick Action Row: Expand HUD Mixer + Randomize Style
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilledTonalButton(
            onClick = studioActions.onToggleExpandMixer,
            modifier = Modifier
              .weight(1f)
              .testTag("controls_volume_expand_mixer"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isVolumePanelExpanded) "Collapse HUD" else "Expand Mixer")
          }
          OutlinedButton(
            onClick = studioActions.onRandomize,
            modifier = Modifier.testTag("controls_volume_randomize"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Shuffle,
              contentDescription = "Randomize volume panel style",
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Mix")
          }
        }

        // Signature Volume Panel Presets
        Text(
          text = "Quick Presets",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(LockCraftCatalog.volumePanelPresets, key = { it.id }) { preset ->
            val selected =
              config.volumePanelStyle == preset.style &&
                config.volumePanelShape == preset.shape &&
                config.volumeTrackStyle == preset.trackStyle
            Surface(
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(
                width = if (selected) 1.6.dp else 1.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
              ),
              modifier = Modifier
                .testTag("volume_preset_${preset.id}")
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable { studioActions.onApplyPreset(preset) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.linearGradient(
                        listOf(Color(preset.primaryColorHex), Color(preset.secondaryColorHex)),
                      ),
                    ),
                )
                Text(
                  text = preset.label,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
              }
            }
          }
        }

        // Multi-Stream Audio Mixer & Ringer Mode
        Text(
          text = "Audio Streams & Ringer",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          VolumeRingerMode.entries.forEach { mode ->
            val selected = streams.ringerMode == mode
            val icon = when (mode) {
              VolumeRingerMode.SOUND -> Icons.Rounded.NotificationsActive
              VolumeRingerMode.VIBRATE -> Icons.Rounded.Vibration
              VolumeRingerMode.SILENT -> Icons.Rounded.NotificationsOff
            }
            FilterChip(
              selected = selected,
              onClick = { hudActions.onSelectRingerMode(mode) },
              leadingIcon = {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              label = { Text(mode.label) },
              modifier = Modifier
                .weight(1f)
                .testTag("controls_ringer_${mode.name.lowercase()}"),
            )
          }
        }

        // Media Slider + Mute Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                  text = "Media",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                )
              }
              Text(
                text = if (streams.isMuted) "Muted" else "${(streams.media * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
            Slider(
              value = if (streams.isMuted) 0f else streams.media,
              onValueChange = hudActions.onMediaVolumeChange,
              valueRange = 0f..1f,
              modifier = Modifier.testTag("controls_volume_slider"),
            )
          }
          OutlinedButton(
            onClick = hudActions.onToggleMute,
            modifier = Modifier.testTag("controls_volume_mute"),
          ) {
            Icon(
              imageVector =
                if (streams.isMuted) Icons.Rounded.VolumeMute else Icons.Rounded.VolumeUp,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (streams.isMuted) "Unmute" else "Mute")
          }
        }

        StreamIconSliderRow(
          icon = Icons.Rounded.PhoneAndroid,
          label = "Ringtone",
          value = streams.ring,
          onValueChange = hudActions.onRingVolumeChange,
        )
        StreamIconSliderRow(
          icon = Icons.Rounded.Notifications,
          label = "Notification",
          value = streams.notif,
          onValueChange = hudActions.onNotifVolumeChange,
        )
        StreamIconSliderRow(
          icon = Icons.Rounded.Alarm,
          label = "Alarm",
          value = streams.alarm,
          onValueChange = hudActions.onAlarmVolumeChange,
        )

        // Layout Orientation
        Text(
          text = "Panel Layout",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          VolumePanelOrientation.entries.forEach { orientation ->
            FilterChip(
              selected = config.volumePanelOrientation == orientation,
              onClick = { studioActions.onSelectOrientation(orientation) },
              label = { Text(orientation.label) },
              modifier = Modifier
                .weight(1f)
                .testTag("volume_orient_${orientation.name.lowercase()}"),
            )
          }
        }

        // Style (7)
        Text(
          text = "Panel Style",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(VolumePanelStyle.entries, key = { it.name }) { style ->
            FilterChip(
              selected = config.volumePanelStyle == style,
              onClick = { studioActions.onSelectStyle(style) },
              label = { Text(style.label) },
              modifier = Modifier.testTag("volume_style_${style.name.lowercase()}"),
            )
          }
        }

        // Shape (All 16 HUD Shapes with live visual silhouette preview)
        Text(
          text = "Panel Shape (${VolumePanelShape.entries.size})",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(VolumePanelShape.entries, key = { it.name }) { shape ->
            val selected = config.volumePanelShape == shape
            val previewShape = resolveVolumePanelShape(
              shape = shape,
              scale = 0.55f,
              isExpanded = false,
            )
            val isVertical = config.volumePanelOrientation == VolumePanelOrientation.VERTICAL
            Surface(
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(
                width = if (selected) 1.6.dp else 1.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
              ),
              modifier = Modifier
                .testTag("volume_shape_${shape.name.lowercase()}")
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable { studioActions.onSelectShape(shape) },
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(width = if (isVertical) 22.dp else 36.dp, height = if (isVertical) 32.dp else 20.dp)
                    .clip(previewShape)
                    .background(
                      if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
                      else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f),
                    )
                    .border(
                      width = 1.4.dp,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      shape = previewShape,
                    ),
                )
                Text(
                  text = shape.label,
                  fontSize = 11.sp,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                  maxLines = 1,
                  color =
                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // Track Style (4)
        Text(
          text = "Slider Track Style",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(VolumeTrackStyle.entries, key = { it.name }) { trackStyle ->
            FilterChip(
              selected = config.volumeTrackStyle == trackStyle,
              onClick = { studioActions.onSelectTrackStyle(trackStyle) },
              label = { Text(trackStyle.label) },
              modifier = Modifier.testTag("volume_track_${trackStyle.name.lowercase()}"),
            )
          }
        }

        // Effect (7)
        Text(
          text = "Panel Effect",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(VolumePanelEffect.entries, key = { it.name }) { effect ->
            FilterChip(
              selected = config.volumePanelEffect == effect,
              onClick = { studioActions.onSelectEffect(effect) },
              label = { Text(effect.label) },
              modifier = Modifier.testTag("volume_effect_${effect.name.lowercase()}"),
            )
          }
        }

        // Primary & Secondary Gradient Colors
        Text(
          text = "Primary Accent Glow",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        ColorSwatchRow(
          selectedHex = config.volumeAccentColorHex,
          onSelect = studioActions.onSelectAccentColor,
          tagPrefix = "volume_accent",
        )

        Text(
          text = "Secondary Gradient Tint",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        ColorSwatchRow(
          selectedHex = config.volumeSecondaryColorHex,
          onSelect = studioActions.onSelectSecondaryColor,
          tagPrefix = "volume_secondary",
        )

        // Fine Geometry & Surface Tuning
        Text(
          text = "Geometry & Surface Tuning",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        PanelSliderRow(
          label = "Panel Size",
          valueText = "${(config.volumePanelScale * 100f).roundToInt()}%",
          value = config.volumePanelScale,
          valueRange = 0.72f..1.40f,
          onValueChange = studioActions.onUpdateScale,
        )
        PanelSliderRow(
          label = "Slider Length",
          valueText = "${(config.volumePanelLengthScale * 100f).roundToInt()}%",
          value = config.volumePanelLengthScale,
          valueRange = 0.72f..1.45f,
          onValueChange = studioActions.onUpdateLength,
        )
        PanelSliderRow(
          label = "Track Thickness",
          valueText = "${(config.volumeTrackThickness * 100f).roundToInt()}%",
          value = config.volumeTrackThickness,
          valueRange = 0.65f..1.45f,
          onValueChange = studioActions.onUpdateTrackThickness,
        )
        PanelSliderRow(
          label = "Surface Opacity",
          valueText = "${(config.volumePanelOpacity * 100f).roundToInt()}%",
          value = config.volumePanelOpacity,
          valueRange = 0.25f..1.00f,
          onValueChange = studioActions.onUpdateOpacity,
        )
        PanelSliderRow(
          label = "Border Width",
          valueText = String.format("%.1f dp", config.volumeBorderWidthDp),
          value = config.volumeBorderWidthDp,
          valueRange = 0f..3.5f,
          onValueChange = studioActions.onUpdateBorderWidth,
        )
        PanelSliderRow(
          label = "Tilt / Rotation",
          valueText = "${config.volumePanelRotationDeg.roundToInt()}°",
          value = config.volumePanelRotationDeg,
          valueRange = -30f..30f,
          onValueChange = studioActions.onUpdateRotation,
        )

        // HUD Elements Visibility & Position Lock
        Text(
          text = "HUD Elements & Behavior",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        VolumeSwitchRow(
          label = "Show Volume Percentage",
          checked = config.volumeShowPercentage,
          onCheckedChange = studioActions.onToggleShowPercentage,
          tag = "toggle_volume_pct",
        )
        VolumeSwitchRow(
          label = "Show Mute Button",
          checked = config.volumeShowMuteButton,
          onCheckedChange = studioActions.onToggleShowMuteButton,
          tag = "toggle_volume_mute_btn",
        )
        VolumeSwitchRow(
          label = "Show Expand Mixer Button",
          checked = config.volumeShowExpandBtn,
          onCheckedChange = studioActions.onToggleShowExpandBtn,
          tag = "toggle_volume_expand_btn",
        )
        VolumeSwitchRow(
          label = "Show Drag Grip Indicator",
          checked = config.volumeShowDragHandle,
          onCheckedChange = studioActions.onToggleShowDragHandle,
          tag = "toggle_volume_drag_handle",
        )
        VolumeSwitchRow(
          label = "Lock Panel Position",
          leadingIcon =
            if (config.volumePanelLockedPos) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
          checked = config.volumePanelLockedPos,
          onCheckedChange = studioActions.onToggleLockedPos,
          tag = "toggle_volume_lock_pos",
        )

        // Move & Dock
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.OpenWith,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Position & Quick Dock",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        val quickDocks = listOf(
          Triple("Left Edge", 0.12f, 0.44f),
          Triple("Right Edge", 0.88f, 0.44f),
          Triple("Top", 0.50f, 0.18f),
          Triple("Bottom", 0.50f, 0.72f),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(quickDocks, key = { it.first }) { (label, dx, dy) ->
            val selected =
              kotlin.math.abs(config.volumePanelPosX - dx) < 0.04f &&
                kotlin.math.abs(config.volumePanelPosY - dy) < 0.04f
            FilterChip(
              selected = selected,
              onClick = { studioActions.onSnapDock(dx, dy) },
              label = { Text(label) },
              modifier = Modifier.testTag("volume_dock_${label.lowercase().replace(" ", "_")}"),
            )
          }
        }

        PanelSliderRow(
          label = "Horizontal (X)",
          valueText = "${(config.volumePanelPosX * 100f).roundToInt()}%",
          value = config.volumePanelPosX,
          valueRange = 0.08f..0.92f,
          onValueChange = studioActions.onUpdatePosX,
        )
        PanelSliderRow(
          label = "Vertical (Y)",
          valueText = "${(config.volumePanelPosY * 100f).roundToInt()}%",
          value = config.volumePanelPosY,
          valueRange = 0.14f..0.82f,
          onValueChange = studioActions.onUpdatePosY,
        )

        OutlinedButton(
          onClick = studioActions.onResetPosition,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("reset_volume_panel_pos"),
        ) {
          Icon(
            imageVector = Icons.Rounded.RestartAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Reset Position & Geometry")
        }
      }
    }
  }
}

@Composable
private fun ColorSwatchRow(
  selectedHex: Long,
  onSelect: (Long) -> Unit,
  tagPrefix: String,
) {
  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    items(LockCraftCatalog.wakeLightSwatches, key = { it.id }) { swatch ->
      val selected = selectedHex == swatch.colorHex
      Box(
        modifier = Modifier
          .testTag("${tagPrefix}_${swatch.id}")
          .minimumInteractiveComponentSize()
          .size(34.dp)
          .clip(CircleShape)
          .background(Color(swatch.colorHex))
          .border(
            width = if (selected) 2.5.dp else 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
            shape = CircleShape,
          )
          .clickable { onSelect(swatch.colorHex) },
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = swatch.label,
            tint = Color(0xFF11131E),
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun StreamIconSliderRow(
  icon: ImageVector,
  label: String,
  value: Float,
  onValueChange: (Float) -> Unit,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
        )
      }
      Text(
        text = "${(value * 100f).roundToInt()}%",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
      )
    }
    Slider(
      value = value.coerceIn(0f, 1f),
      onValueChange = onValueChange,
      valueRange = 0f..1f,
    )
  }
}

@Composable
private fun VolumeSwitchRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
  leadingIcon: ImageVector? = null,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(
      width = 1.dp,
      color = if (checked) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)
      } else {
        MaterialTheme.colorScheme.outlineVariant
      },
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable { onCheckedChange(!checked) },
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.weight(1f),
      )
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(tag),
      )
    }
  }
}

@Composable
private fun PanelSliderRow(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
      )
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
      }
    }
    Slider(
      value = value.coerceIn(valueRange.start, valueRange.endInclusive),
      onValueChange = onValueChange,
      valueRange = valueRange,
    )
  }
}
