package com.music.spotui.ui.immersive.pages

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.myspoti.engine.R
import com.music.spotui.data.preferences.LiquidGlassConfig
import com.music.spotui.data.preferences.LiquidGlassHighlightStyle
import com.music.spotui.data.preferences.LiquidGlassPref
import com.music.spotui.data.preferences.LiquidGlassPreset
import com.music.spotui.data.preferences.LiquidGlassQuality
import com.music.spotui.data.preferences.LiquidGlassTintTone
import com.music.spotui.ui.immersive.Immersive
import com.music.spotui.ui.immersive.shell.LiquidGlassAvailability
import com.music.spotui.ui.immersive.shell.backdrop.backdrops.layerBackdrop
import com.music.spotui.ui.immersive.shell.backdrop.backdrops.rememberLayerBackdrop
import com.music.spotui.ui.immersive.shell.immersiveLiquidGlass
import com.music.spotui.ui.immersive.shell.immersivePageFrost
import com.music.spotui.ui.immersive.shell.liquidGlassAvailability
import com.music.spotui.ui.immersive.shell.rememberGlassPress
import com.music.spotui.ui.look.ThinSlider
import kotlin.math.roundToInt

/** Label string resource for a [LiquidGlassPreset]. */
internal fun liquidGlassPresetLabel(preset: LiquidGlassPreset): Int = when (preset) {
    LiquidGlassPreset.CRYSTAL -> R.string.lg_preset_crystal
    LiquidGlassPreset.CLEAR -> R.string.lg_preset_clear
    LiquidGlassPreset.BALANCED -> R.string.lg_preset_balanced
    LiquidGlassPreset.AURORA -> R.string.lg_preset_aurora
    LiquidGlassPreset.FROSTED -> R.string.lg_preset_frosted
    LiquidGlassPreset.SUBTLE -> R.string.lg_preset_subtle
    LiquidGlassPreset.CUSTOM -> R.string.lg_preset_custom
}

private fun qualityLabel(quality: LiquidGlassQuality): Int = when (quality) {
    LiquidGlassQuality.PERFORMANCE -> R.string.lg_quality_performance
    LiquidGlassQuality.BALANCED -> R.string.lg_quality_balanced
    LiquidGlassQuality.HIGH -> R.string.lg_quality_high
}

private fun qualityDetail(quality: LiquidGlassQuality): Int = when (quality) {
    LiquidGlassQuality.PERFORMANCE -> R.string.lg_quality_performance_detail
    LiquidGlassQuality.BALANCED -> R.string.lg_quality_balanced_detail
    LiquidGlassQuality.HIGH -> R.string.lg_quality_high_detail
}

private fun tintToneLabel(tone: LiquidGlassTintTone): Int = when (tone) {
    LiquidGlassTintTone.DARK -> R.string.lg_tint_dark
    LiquidGlassTintTone.OBSIDIAN -> R.string.lg_tint_obsidian
    LiquidGlassTintTone.NEUTRAL -> R.string.lg_tint_neutral
    LiquidGlassTintTone.MIDNIGHT -> R.string.lg_tint_midnight
    LiquidGlassTintTone.PLUM -> R.string.lg_tint_plum
    LiquidGlassTintTone.FOREST -> R.string.lg_tint_forest
    LiquidGlassTintTone.ACCENT -> R.string.lg_tint_accent
}

private fun highlightStyleLabel(style: LiquidGlassHighlightStyle): Int = when (style) {
    LiquidGlassHighlightStyle.DIRECTIONAL -> R.string.lg_rim_style_directional
    LiquidGlassHighlightStyle.AMBIENT -> R.string.lg_rim_style_ambient
    LiquidGlassHighlightStyle.PLAIN -> R.string.lg_rim_style_plain
}

/**
 * Glass Studio: full customization page for Liquid Glass in the Immersive look.
 */
@Composable
internal fun LiquidGlassSettingsPage(back: () -> Unit) {
    val ctx = LocalContext.current
    val config = LiquidGlassPref.config
    val availability = liquidGlassAvailability()
    val unsupported = availability == LiquidGlassAvailability.UNSUPPORTED
    val reduced = availability == LiquidGlassAvailability.REDUCED
    val active = config.enabled && availability == LiquidGlassAvailability.AVAILABLE
    val lensSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    ImmersivePage(title = stringResource(R.string.settings_liquid_glass_title), onBack = back) {
        immersiveBlock("preview") {
            LiquidGlassPreviewCard(config = config, availability = availability)
        }

        immersiveGroup("enabled") {
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.settings_liquid_glass_title),
                    checked = config.enabled && !unsupported,
                    enabled = !unsupported,
                    onChecked = { LiquidGlassPref.set(ctx, it) },
                    detail = stringResource(
                        when {
                            unsupported -> R.string.settings_liquid_glass_unsupported
                            reduced -> R.string.settings_liquid_glass_reduced
                            !lensSupported && config.enabled -> R.string.lg_android12_note
                            else -> R.string.settings_liquid_glass_detail
                        },
                    ),
                )
            }
        }

        immersiveGroup(
            key = "presets",
            headerRes = R.string.lg_section_presets,
            footerRes = if (config.preset == LiquidGlassPreset.CUSTOM) R.string.lg_preset_custom_hint else null,
        ) {
            row {
                PresetGrid(
                    selected = config.preset,
                    enabled = !unsupported && config.enabled,
                    onSelect = { LiquidGlassPref.applyPreset(ctx, it) },
                )
            }
        }

        immersiveGroup("surfaces", headerRes = R.string.lg_section_surfaces) {
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_surface_tab_bar),
                    checked = config.applyToTabBar,
                    enabled = active,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(applyToTabBar = v) } },
                )
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_surface_mini_player),
                    checked = config.applyToMiniPlayer,
                    enabled = active,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(applyToMiniPlayer = v) } },
                )
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_surface_top_bar),
                    checked = config.applyToTopBar,
                    enabled = active,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(applyToTopBar = v) } },
                )
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_surface_sheets),
                    checked = config.applyToSheets,
                    enabled = active,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(applyToSheets = v) } },
                )
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_surface_pill),
                    checked = config.applyToSelectionPill,
                    enabled = active && lensSupported,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(applyToSelectionPill = v) } },
                )
            }
        }

        immersiveGroup("tint", headerRes = R.string.lg_section_tint) {
            row {
                TintToneRow(
                    selected = config.tintTone,
                    enabled = active,
                    onSelect = { tone -> LiquidGlassPref.update(ctx) { it.copy(tintTone = tone) } },
                )
            }
            if (config.tintTone == LiquidGlassTintTone.ACCENT) {
                row {
                    GlassSliderRow(
                        title = stringResource(R.string.lg_accent_mix_title),
                        valueText = "${(config.accentMix * 100f).roundToInt()}%",
                        value = config.accentMix,
                        range = LiquidGlassConfig.MIN_ACCENT_MIX..LiquidGlassConfig.MAX_ACCENT_MIX,
                        enabled = active,
                        onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(accentMix = v) } },
                    )
                }
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_tint_opacity_title),
                    valueText = "${(config.tintOpacity * 100f).roundToInt()}%",
                    value = config.tintOpacity,
                    range = LiquidGlassConfig.MIN_TINT_OPACITY..LiquidGlassConfig.MAX_TINT_OPACITY,
                    enabled = active,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(tintOpacity = v) } },
                )
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_adaptive_tint_title),
                    detail = stringResource(R.string.lg_adaptive_tint_detail),
                    checked = config.adaptiveLargeTint,
                    enabled = active,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(adaptiveLargeTint = v) } },
                )
            }
        }

        immersiveGroup("optics", headerRes = R.string.lg_section_optics) {
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_blur_title),
                    valueText = "${(config.blurScale * 100f).roundToInt()}%",
                    value = config.blurScale,
                    range = LiquidGlassConfig.MIN_BLUR_SCALE..LiquidGlassConfig.MAX_BLUR_SCALE,
                    enabled = active,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(blurScale = v) } },
                )
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_refraction_title),
                    detail = if (!lensSupported) stringResource(R.string.lg_lens_needs_android13) else null,
                    valueText = "${(config.refractionScale * 100f).roundToInt()}%",
                    value = config.refractionScale,
                    range = LiquidGlassConfig.MIN_REFRACTION_SCALE..LiquidGlassConfig.MAX_REFRACTION_SCALE,
                    enabled = active && lensSupported,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(refractionScale = v) } },
                )
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_depth_effect_title),
                    detail = stringResource(R.string.lg_depth_effect_detail),
                    checked = config.depthEffectEnabled,
                    enabled = active && lensSupported && config.refractionScale > 0.01f,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(depthEffectEnabled = v) } },
                )
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_vibrancy_title),
                    valueText = "${(config.saturation * 100f).roundToInt()}%",
                    value = config.saturation,
                    range = LiquidGlassConfig.MIN_SATURATION..LiquidGlassConfig.MAX_SATURATION,
                    enabled = active,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(saturation = v) } },
                )
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_brightness_title),
                    valueText = "${if (config.brightnessOffset >= 0f) "+" else ""}${(config.brightnessOffset * 100f).roundToInt()}%",
                    value = config.brightnessOffset,
                    range = LiquidGlassConfig.MIN_BRIGHTNESS..LiquidGlassConfig.MAX_BRIGHTNESS,
                    enabled = active,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(brightnessOffset = v) } },
                )
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_contrast_title),
                    valueText = "${(config.contrastScale * 100f).roundToInt()}%",
                    value = config.contrastScale,
                    range = LiquidGlassConfig.MIN_CONTRAST..LiquidGlassConfig.MAX_CONTRAST,
                    enabled = active,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(contrastScale = v) } },
                )
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_chromatic_title),
                    detail = stringResource(R.string.lg_chromatic_detail),
                    checked = config.chromaticAberration,
                    enabled = active && lensSupported && config.refractionScale > 0.01f,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(chromaticAberration = v) } },
                )
            }
            if (config.chromaticAberration && lensSupported) {
                row {
                    GlassSliderRow(
                        title = stringResource(R.string.lg_dispersion_title),
                        valueText = "${(config.dispersionStrength * 100f).roundToInt()}%",
                        value = config.dispersionStrength,
                        range = LiquidGlassConfig.MIN_DISPERSION..LiquidGlassConfig.MAX_DISPERSION,
                        enabled = active && config.refractionScale > 0.01f,
                        onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(dispersionStrength = v) } },
                    )
                }
            }
        }

        immersiveGroup("lighting", headerRes = R.string.lg_section_lighting) {
            row {
                HighlightStyleRow(
                    selected = config.rimStyle,
                    enabled = active,
                    onSelect = { st -> LiquidGlassPref.update(ctx) { it.copy(rimStyle = st) } },
                )
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_rim_title),
                    valueText = "${(config.rimIntensity * 100f).roundToInt()}%",
                    value = config.rimIntensity,
                    range = LiquidGlassConfig.MIN_RIM_INTENSITY..LiquidGlassConfig.MAX_RIM_INTENSITY,
                    enabled = active,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(rimIntensity = v) } },
                )
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_rim_width_title),
                    valueText = "${(config.rimWidthScale * 100f).roundToInt()}%",
                    value = config.rimWidthScale,
                    range = LiquidGlassConfig.MIN_RIM_WIDTH_SCALE..LiquidGlassConfig.MAX_RIM_WIDTH_SCALE,
                    enabled = active && config.rimIntensity > 0.01f,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(rimWidthScale = v) } },
                )
            }
            if (config.rimStyle == LiquidGlassHighlightStyle.DIRECTIONAL && lensSupported) {
                row {
                    GlassSliderRow(
                        title = stringResource(R.string.lg_light_angle_title),
                        valueText = "${config.highlightAngle.roundToInt()}°",
                        value = config.highlightAngle,
                        range = 0f..360f,
                        enabled = active && config.rimIntensity > 0.01f,
                        onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(highlightAngle = v) } },
                    )
                }
                row {
                    GlassSliderRow(
                        title = stringResource(R.string.lg_light_falloff_title),
                        valueText = "${(config.highlightFalloff * 100f).roundToInt()}%",
                        value = config.highlightFalloff,
                        range = LiquidGlassConfig.MIN_HIGHLIGHT_FALLOFF..LiquidGlassConfig.MAX_HIGHLIGHT_FALLOFF,
                        enabled = active && config.rimIntensity > 0.01f,
                        onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(highlightFalloff = v) } },
                    )
                }
            }
        }

        immersiveGroup("effects", headerRes = R.string.lg_section_effects) {
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_shadow_title),
                    detail = stringResource(R.string.lg_shadow_detail),
                    checked = config.shadowEnabled,
                    enabled = active,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(shadowEnabled = v) } },
                )
            }
            if (config.shadowEnabled) {
                row {
                    GlassSliderRow(
                        title = stringResource(R.string.lg_shadow_opacity_title),
                        valueText = "${(config.shadowOpacity * 100f).roundToInt()}%",
                        value = config.shadowOpacity,
                        range = LiquidGlassConfig.MIN_SHADOW_OPACITY..LiquidGlassConfig.MAX_SHADOW_OPACITY,
                        enabled = active,
                        onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(shadowOpacity = v) } },
                    )
                }
                row {
                    GlassSliderRow(
                        title = stringResource(R.string.lg_shadow_radius_title),
                        valueText = "${config.shadowRadiusDp.roundToInt()} dp",
                        value = config.shadowRadiusDp,
                        range = LiquidGlassConfig.MIN_SHADOW_RADIUS_DP..LiquidGlassConfig.MAX_SHADOW_RADIUS_DP,
                        enabled = active,
                        onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(shadowRadiusDp = v) } },
                    )
                }
            }
            row {
                ImmersiveSwitchRow(
                    title = stringResource(R.string.lg_press_title),
                    detail = stringResource(R.string.lg_press_detail),
                    checked = config.pressEffectEnabled,
                    enabled = active && !reduced,
                    onChecked = { v -> LiquidGlassPref.update(ctx) { it.copy(pressEffectEnabled = v) } },
                )
            }
            if (config.pressEffectEnabled && !reduced) {
                row {
                    GlassSliderRow(
                        title = stringResource(R.string.lg_press_bulge_title),
                        valueText = "${(config.pressBulgeStrength * 100f).roundToInt()}%",
                        value = config.pressBulgeStrength,
                        range = LiquidGlassConfig.MIN_PRESS_BULGE..LiquidGlassConfig.MAX_PRESS_BULGE,
                        enabled = active && lensSupported,
                        onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(pressBulgeStrength = v) } },
                    )
                }
            }
        }

        immersiveGroup("quality", headerRes = R.string.lg_section_quality) {
            LiquidGlassQuality.entries.forEach { q ->
                row {
                    ImmersiveChoiceRow(
                        title = stringResource(qualityLabel(q)),
                        selected = config.quality == q,
                        detail = stringResource(qualityDetail(q)),
                        onClick = { LiquidGlassPref.update(ctx) { it.copy(quality = q) } },
                    )
                }
            }
            row {
                GlassSliderRow(
                    title = stringResource(R.string.lg_frost_blur_title),
                    detail = stringResource(R.string.lg_frost_blur_detail),
                    valueText = "${(config.frostBlurScale * 100f).roundToInt()}%",
                    value = config.frostBlurScale,
                    range = LiquidGlassConfig.MIN_FROST_BLUR_SCALE..LiquidGlassConfig.MAX_FROST_BLUR_SCALE,
                    enabled = !unsupported,
                    onChange = { v -> LiquidGlassPref.update(ctx) { it.copy(frostBlurScale = v) } },
                )
            }
        }

        immersiveGroup("share", headerRes = R.string.lg_section_share) {
            row {
                ImmersiveGroupRow(
                    title = stringResource(R.string.lg_export_code_title),
                    detail = stringResource(R.string.lg_export_code_detail),
                    icon = Icons.Rounded.ContentCopy,
                    onClick = {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("LiquidGlass", config.toShareCode()))
                        Toast.makeText(ctx, ctx.getString(R.string.lg_export_code_copied), Toast.LENGTH_SHORT).show()
                    },
                )
            }
            row {
                ImmersiveGroupRow(
                    title = stringResource(R.string.lg_import_code_title),
                    detail = stringResource(R.string.lg_import_code_detail),
                    icon = Icons.Rounded.ContentPaste,
                    onClick = {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(ctx)?.toString().orEmpty()
                        val ok = LiquidGlassPref.importShareCode(ctx, clip)
                        Toast.makeText(
                            ctx,
                            ctx.getString(if (ok) R.string.lg_import_code_ok else R.string.lg_import_code_invalid),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                )
            }
        }

        immersiveGroup("reset") {
            row {
                ImmersiveGroupRow(
                    title = stringResource(R.string.lg_reset_title),
                    detail = stringResource(R.string.lg_reset_detail),
                    icon = Icons.Rounded.RestartAlt,
                    onClick = { LiquidGlassPref.reset(ctx) },
                )
            }
        }
    }
}

/**
 * Interactive preview card: renders colourful artwork shapes into a private [LayerBackdrop]
 * and places a sibling floating glass capsule on top so every slider change is immediately visible.
 * Tapping the background cycles between 3 preview scenes; tapping the capsule tests press & play state.
 */
@Composable
private fun LiquidGlassPreviewCard(
    config: LiquidGlassConfig,
    availability: LiquidGlassAvailability,
) {
    val previewBackdrop = rememberLayerBackdrop()
    val pillSource = remember { MutableInteractionSource() }
    val press = rememberGlassPress(pillSource)
    var playing by remember { mutableStateOf(true) }
    var scene by remember { mutableIntStateOf(0) }
    val shape = remember { RoundedCornerShape(percent = 50) }
    val cardShape = remember { RoundedCornerShape(24.dp) }
    val liveGlass = config.enabled && availability == LiquidGlassAvailability.AVAILABLE

    val bgBrush = remember(scene) {
        when (scene) {
            1 -> Brush.linearGradient(listOf(Color(0xFF2B0B3F), Color(0xFFFF6B35), Color(0xFFF7B801)))
            2 -> Brush.linearGradient(listOf(Color(0xFF0A192F), Color(0xFF172A45), Color(0xFF64FFDA)))
            else -> Brush.linearGradient(listOf(Color(0xFF140D33), Color(0xFF9333EA), Color(0xFF06B6D4)))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(184.dp)
            .clip(cardShape)
            .border(1.dp, Immersive.CardBorder, cardShape)
            .clickable { scene = (scene + 1) % 3 },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(previewBackdrop)
                .background(bgBrush),
        ) {
            Box(
                Modifier
                    .size(136.dp)
                    .offset(x = (-18).dp, y = (-26).dp)
                    .clip(CircleShape)
                    .background(Immersive.Accent.copy(alpha = 0.85f)),
            )
            Box(
                Modifier
                    .size(152.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 26.dp, y = 34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22D3EE).copy(alpha = 0.72f)),
            )
            Box(
                Modifier
                    .size(86.dp)
                    .align(Alignment.Center)
                    .offset(x = (-32).dp, y = 26.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFF59E0B).copy(alpha = 0.80f)),
            )
            Text(
                text = "GLASS STUDIO",
                color = Color.White.copy(alpha = 0.34f),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 18.dp),
            )
            Text(
                text = stringResource(R.string.lg_preview_tap_bg),
                color = Color.White.copy(alpha = 0.60f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 12.dp),
            )
        }

        val pillModifier = Modifier
            .align(Alignment.Center)
            .padding(horizontal = 22.dp)
            .fillMaxWidth()
            .height(64.dp)
            .then(
                when {
                    liveGlass -> Modifier.immersiveLiquidGlass(
                        shape = shape,
                        page = previewBackdrop,
                        press = press,
                        configOverride = config,
                    )
                    availability != LiquidGlassAvailability.UNSUPPORTED -> Modifier
                        .clip(shape)
                        .immersivePageFrost(
                            page = previewBackdrop,
                            tint = Immersive.GlassFill.copy(alpha = 0.55f),
                            blur = 24f * config.frostBlurScale,
                        )
                        .border(1.dp, Immersive.GlassEdge, shape)
                    else -> Modifier
                        .clip(shape)
                        .background(Immersive.GlassFill, shape)
                        .border(1.dp, Immersive.GlassEdge, shape)
                },
            )
            .clickable(interactionSource = pillSource, indication = null) { playing = !playing }
            .padding(horizontal = 16.dp)

        Row(modifier = pillModifier, verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Immersive.Accent, Color(0xFF22D3EE)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.lg_preview_title),
                    style = Immersive.BodyStrong.copy(fontSize = 15.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        if (!config.enabled || availability != LiquidGlassAvailability.AVAILABLE) R.string.lg_preview_frost
                        else liquidGlassPresetLabel(config.preset),
                    ),
                    style = Immersive.Caption.copy(color = Immersive.Text.copy(alpha = 0.80f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Immersive.Text,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = null,
                tint = Immersive.Text.copy(alpha = 0.85f),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetGrid(
    selected: LiquidGlassPreset,
    enabled: Boolean,
    onSelect: (LiquidGlassPreset) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3,
    ) {
        LiquidGlassConfig.BUILT_IN_PRESETS.forEach { preset ->
            val isSelected = selected == preset
            val bg by animateColorAsState(
                if (isSelected) Immersive.Accent else Color.White.copy(alpha = 0.08f),
                label = "lgPresetBg",
            )
            val fg = when {
                !enabled -> Immersive.TextTertiary
                isSelected -> Color.White
                else -> Immersive.Text
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (enabled) bg else Color.White.copy(alpha = 0.04f))
                    .semantics { role = Role.RadioButton }
                    .clickable(enabled = enabled) { onSelect(preset) }
                    .padding(horizontal = 8.dp),
            ) {
                Text(
                    text = stringResource(liquidGlassPresetLabel(preset)),
                    style = Immersive.Caption.copy(
                        color = fg,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TintToneRow(
    selected: LiquidGlassTintTone,
    enabled: Boolean,
    onSelect: (LiquidGlassTintTone) -> Unit,
) {
    val accent = Immersive.Accent
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 4,
    ) {
        LiquidGlassTintTone.entries.forEach { tone ->
            val isSelected = selected == tone
            val name = stringResource(tintToneLabel(tone))
            val swatch = if (tone == LiquidGlassTintTone.ACCENT) {
                val dark = Color(0xFF14141E)
                Color(
                    red = dark.red + (accent.red - dark.red) * 0.50f,
                    green = dark.green + (accent.green - dark.green) * 0.50f,
                    blue = dark.blue + (accent.blue - dark.blue) * 0.50f,
                    alpha = 1f,
                )
            } else {
                Color(0xFF000000L or tone.rgbHex.toLong())
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = enabled) { onSelect(tone) }
                    .padding(vertical = 6.dp, horizontal = 2.dp),
            ) {
                Box(
                    Modifier
                        .size(32.dp)
                        .semantics { contentDescription = name; role = Role.RadioButton }
                        .clip(CircleShape)
                        .background(swatch.copy(alpha = if (enabled) 1f else 0.4f))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected && enabled) Immersive.Text else Color.White.copy(alpha = 0.24f),
                            shape = CircleShape,
                        ),
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = name,
                    style = Immersive.Caption.copy(
                        color = when {
                            !enabled -> Immersive.TextTertiary
                            isSelected -> Immersive.Text
                            else -> Immersive.TextSecondary
                        },
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HighlightStyleRow(
    selected: LiquidGlassHighlightStyle,
    enabled: Boolean,
    onSelect: (LiquidGlassHighlightStyle) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = stringResource(R.string.lg_rim_style_title),
            style = Immersive.Body.copy(color = if (enabled) Immersive.Text else Immersive.TextTertiary),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LiquidGlassHighlightStyle.entries.forEach { style ->
                val isSelected = selected == style
                val bg by animateColorAsState(
                    if (isSelected) Immersive.Accent else Color.White.copy(alpha = 0.08f),
                    label = "lgRimStyleBg",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (enabled) bg else Color.White.copy(alpha = 0.04f))
                        .semantics { role = Role.RadioButton }
                        .clickable(enabled = enabled) { onSelect(style) }
                        .padding(horizontal = 6.dp),
                ) {
                    Text(
                        text = stringResource(highlightStyleLabel(style)),
                        style = Immersive.Caption.copy(
                            color = when {
                                !enabled -> Immersive.TextTertiary
                                isSelected -> Color.White
                                else -> Immersive.Text
                            },
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassSliderRow(
    title: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onChange: (Float) -> Unit,
    detail: String? = null,
) {
    val span = (range.endInclusive - range.start).coerceAtLeast(0.0001f)
    val fraction = ((value - range.start) / span).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = Immersive.Body.copy(color = if (enabled) Immersive.Text else Immersive.TextTertiary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!detail.isNullOrBlank()) {
                    Text(
                        text = detail,
                        style = Immersive.Caption.copy(color = if (enabled) Immersive.TextSecondary else Immersive.TextTertiary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = valueText,
                style = Immersive.Subhead.copy(
                    color = if (enabled) Immersive.Accent else Immersive.TextTertiary,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
        if (enabled) {
            ThinSlider(
                value = fraction,
                onValueChange = { f -> onChange(range.start + f.coerceIn(0f, 1f) * span) },
                activeColor = Immersive.Accent,
                inactiveColor = Color.White.copy(alpha = 0.16f),
                idleHeight = 6.dp,
                activeHeight = 10.dp,
                modifier = Modifier.padding(top = 2.dp),
            )
        } else {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 10.dp)
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Immersive.TextTertiary.copy(alpha = 0.5f)),
                )
            }
        }
    }
}
