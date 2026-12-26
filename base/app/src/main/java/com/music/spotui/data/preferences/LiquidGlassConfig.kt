package com.music.spotui.data.preferences

import kotlin.math.abs

/**
 * Built-in presets for Liquid Glass appearance in the Immersive look.
 * [CUSTOM] is selected automatically when the user adjusts any individual control.
 */
enum class LiquidGlassPreset {
    CRYSTAL,
    CLEAR,
    BALANCED,
    AURORA,
    FROSTED,
    SUBTLE,
    CUSTOM,
}

/**
 * Offscreen backdrop recording scale for Liquid Glass: lower values reduce GPU cost,
 * higher values keep refracted edges and highlights sharper.
 */
enum class LiquidGlassQuality(val scale: Float) {
    PERFORMANCE(0.25f),
    BALANCED(0.33f),
    HIGH(0.50f),
}

/**
 * Specular rim lighting style (maps onto the vendored backdrop HighlightStyle).
 */
enum class LiquidGlassHighlightStyle {
    DIRECTIONAL,
    AMBIENT,
    PLAIN,
}

/**
 * Base glass body tint colour (always mixed dark enough to keep white foreground text legible).
 */
enum class LiquidGlassTintTone(val rgbHex: Int) {
    DARK(0x1C1C22),
    OBSIDIAN(0x0A0A0E),
    NEUTRAL(0x2E2E36),
    MIDNIGHT(0x0E182B),
    PLUM(0x24132B),
    FOREST(0x10221A),
    ACCENT(0x000000),
}

/** Computed draw-phase parameters for a single Liquid Glass surface at a given [minDp] size. */
data class LiquidGlassSurfaceParams(
    val depth: Float,
    val blurDp: Float,
    val refractionHeightDp: Float,
    val refractionAmountDp: Float,
    val depthEffect: Boolean,
    val saturation: Float,
    val brightness: Float,
    val contrast: Float,
    val chromaticAberration: Boolean,
    val dispersionStrength: Float,
    val tintAlpha: Float,
    val rimStyle: LiquidGlassHighlightStyle,
    val rimWidthDp: Float,
    val rimAlpha: Float,
    val highlightAngle: Float,
    val highlightFalloff: Float,
    val shadowEnabled: Boolean,
    val shadowAlpha: Float,
    val shadowRadiusDp: Float,
    val resolutionScale: Float,
)

/**
 * All user-tunable Liquid Glass parameters. Pure Kotlin so bounds clamping, preset matching,
 * share-code serialization, and surface math can be verified directly in JVM unit tests.
 */
data class LiquidGlassConfig(
    val enabled: Boolean = true,
    val preset: LiquidGlassPreset = LiquidGlassPreset.BALANCED,
    val blurScale: Float = 1.0f,
    val refractionScale: Float = 1.0f,
    val depthEffectEnabled: Boolean = true,
    val tintOpacity: Float = 0.42f,
    val adaptiveLargeTint: Boolean = true,
    val saturation: Float = 1.60f,
    val brightnessOffset: Float = -0.03f,
    val contrastScale: Float = 1.0f,
    val chromaticAberration: Boolean = true,
    val dispersionStrength: Float = 1.0f,
    val rimStyle: LiquidGlassHighlightStyle = LiquidGlassHighlightStyle.DIRECTIONAL,
    val rimIntensity: Float = 0.90f,
    val rimWidthScale: Float = 1.0f,
    val highlightAngle: Float = 45f,
    val highlightFalloff: Float = 1.0f,
    val shadowEnabled: Boolean = true,
    val shadowOpacity: Float = 0.22f,
    val shadowRadiusDp: Float = 18f,
    val pressEffectEnabled: Boolean = true,
    val pressBulgeStrength: Float = 0.35f,
    val quality: LiquidGlassQuality = LiquidGlassQuality.BALANCED,
    val tintTone: LiquidGlassTintTone = LiquidGlassTintTone.DARK,
    val accentMix: Float = 0.24f,
    val frostBlurScale: Float = 1.0f,
    val applyToTabBar: Boolean = true,
    val applyToMiniPlayer: Boolean = true,
    val applyToTopBar: Boolean = true,
    val applyToSheets: Boolean = true,
    val applyToSelectionPill: Boolean = true,
) {
    /** Clamps every numeric field into its supported range. */
    fun clamped(): LiquidGlassConfig = copy(
        blurScale = blurScale.coerceIn(MIN_BLUR_SCALE, MAX_BLUR_SCALE),
        refractionScale = refractionScale.coerceIn(MIN_REFRACTION_SCALE, MAX_REFRACTION_SCALE),
        tintOpacity = tintOpacity.coerceIn(MIN_TINT_OPACITY, MAX_TINT_OPACITY),
        saturation = saturation.coerceIn(MIN_SATURATION, MAX_SATURATION),
        brightnessOffset = brightnessOffset.coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS),
        contrastScale = contrastScale.coerceIn(MIN_CONTRAST, MAX_CONTRAST),
        dispersionStrength = dispersionStrength.coerceIn(MIN_DISPERSION, MAX_DISPERSION),
        rimIntensity = rimIntensity.coerceIn(MIN_RIM_INTENSITY, MAX_RIM_INTENSITY),
        rimWidthScale = rimWidthScale.coerceIn(MIN_RIM_WIDTH_SCALE, MAX_RIM_WIDTH_SCALE),
        highlightAngle = ((highlightAngle % 360f) + 360f) % 360f,
        highlightFalloff = highlightFalloff.coerceIn(MIN_HIGHLIGHT_FALLOFF, MAX_HIGHLIGHT_FALLOFF),
        shadowOpacity = shadowOpacity.coerceIn(MIN_SHADOW_OPACITY, MAX_SHADOW_OPACITY),
        shadowRadiusDp = shadowRadiusDp.coerceIn(MIN_SHADOW_RADIUS_DP, MAX_SHADOW_RADIUS_DP),
        pressBulgeStrength = pressBulgeStrength.coerceIn(MIN_PRESS_BULGE, MAX_PRESS_BULGE),
        accentMix = accentMix.coerceIn(MIN_ACCENT_MIX, MAX_ACCENT_MIX),
        frostBlurScale = frostBlurScale.coerceIn(MIN_FROST_BLUR_SCALE, MAX_FROST_BLUR_SCALE),
    )

    /** Returns the named preset whose visual parameters match this config, or [LiquidGlassPreset.CUSTOM]. */
    fun matchingPreset(): LiquidGlassPreset {
        for (candidate in BUILT_IN_PRESETS) {
            val target = presetValues(candidate)
            if (sameVisuals(this, target)) return candidate
        }
        return LiquidGlassPreset.CUSTOM
    }

    /** Returns a copy with [target] preset applied, preserving [enabled] and per-surface toggles. */
    fun withPreset(target: LiquidGlassPreset): LiquidGlassConfig {
        if (target == LiquidGlassPreset.CUSTOM) return copy(preset = LiquidGlassPreset.CUSTOM)
        return presetValues(target).copy(
            enabled = enabled,
            preset = target,
            applyToTabBar = applyToTabBar,
            applyToMiniPlayer = applyToMiniPlayer,
            applyToTopBar = applyToTopBar,
            applyToSheets = applyToSheets,
            applyToSelectionPill = applyToSelectionPill,
        )
    }

    /** Encodes all visual and surface settings into a compact copyable code (`LG1:...`). */
    fun toShareCode(): String {
        val c = clamped()
        fun f(v: Float): String = ((v * 100f).toInt()).toString()
        fun b(v: Boolean): String = if (v) "1" else "0"
        val surfaces = "${b(c.applyToTabBar)}${b(c.applyToMiniPlayer)}${b(c.applyToTopBar)}${b(c.applyToSheets)}${b(c.applyToSelectionPill)}"
        return listOf(
            SHARE_PREFIX,
            f(c.blurScale),
            f(c.refractionScale),
            b(c.depthEffectEnabled),
            f(c.tintOpacity),
            b(c.adaptiveLargeTint),
            f(c.saturation),
            f(c.brightnessOffset),
            f(c.contrastScale),
            b(c.chromaticAberration),
            f(c.dispersionStrength),
            c.rimStyle.ordinal.toString(),
            f(c.rimIntensity),
            f(c.rimWidthScale),
            c.highlightAngle.toInt().toString(),
            f(c.highlightFalloff),
            b(c.shadowEnabled),
            f(c.shadowOpacity),
            c.shadowRadiusDp.toInt().toString(),
            b(c.pressEffectEnabled),
            f(c.pressBulgeStrength),
            c.quality.ordinal.toString(),
            c.tintTone.ordinal.toString(),
            f(c.accentMix),
            f(c.frostBlurScale),
            surfaces,
        ).joinToString(":")
    }

    /** Resolves concrete optical parameters for a surface whose shorter side is [minDp]. */
    fun computeSurfaceParams(
        minDp: Float,
        adaptiveTint: Boolean = true,
        explicitTintAlpha: Float = tintOpacity,
        pressProgress: Float = 0f,
    ): LiquidGlassSurfaceParams {
        val c = clamped()
        val depth = ((minDp - THIN_DP) / (LARGE_DP - THIN_DP)).coerceIn(0f, 1f)
        val clampedPress = if (c.pressEffectEnabled) pressProgress.coerceIn(0f, 1f) else 0f
        val bulge = 1f + c.pressBulgeStrength * clampedPress
        val blurDp = mix(3.5f, 14f, depth) * c.blurScale
        val baseHeight = mix((minDp * 0.42f).coerceAtMost(22f), 30f, depth)
        val refractionHeightDp = baseHeight * c.refractionScale
        val refractionAmountDp = refractionHeightDp * mix(1.7f, 1.2f, depth) * bulge
        val largeTintAlpha = if (c.adaptiveLargeTint) {
            (c.tintOpacity + LARGE_TINT_ALPHA_BOOST).coerceIn(c.tintOpacity, 0.90f)
        } else {
            c.tintOpacity
        }
        val resolvedTintAlpha = if (adaptiveTint) mix(c.tintOpacity, largeTintAlpha, depth) else explicitTintAlpha
        val rimAlpha = c.rimIntensity.coerceIn(0f, 1f)
        val rimWidthDp = if (c.rimIntensity <= 0.001f) 0f else ((0.50f + 0.28f * c.rimIntensity) * c.rimWidthScale)
        val effectiveDispersion = if (c.chromaticAberration) c.dispersionStrength else 0f
        val effectiveChromatic = c.chromaticAberration && effectiveDispersion > 0.01f && refractionHeightDp > 0.01f

        return LiquidGlassSurfaceParams(
            depth = depth,
            blurDp = blurDp,
            refractionHeightDp = refractionHeightDp,
            refractionAmountDp = refractionAmountDp,
            depthEffect = c.depthEffectEnabled,
            saturation = c.saturation,
            brightness = c.brightnessOffset,
            contrast = c.contrastScale,
            chromaticAberration = effectiveChromatic,
            dispersionStrength = effectiveDispersion,
            tintAlpha = resolvedTintAlpha,
            rimStyle = c.rimStyle,
            rimWidthDp = rimWidthDp,
            rimAlpha = rimAlpha,
            highlightAngle = c.highlightAngle,
            highlightFalloff = c.highlightFalloff,
            shadowEnabled = c.shadowEnabled,
            shadowAlpha = c.shadowOpacity,
            shadowRadiusDp = c.shadowRadiusDp,
            resolutionScale = c.quality.scale,
        )
    }

    companion object {
        const val SHARE_PREFIX = "LG1"

        const val MIN_BLUR_SCALE = 0.0f
        const val MAX_BLUR_SCALE = 2.0f
        const val MIN_REFRACTION_SCALE = 0.0f
        const val MAX_REFRACTION_SCALE = 2.0f
        const val MIN_TINT_OPACITY = 0.05f
        const val MAX_TINT_OPACITY = 0.85f
        const val MIN_SATURATION = 1.0f
        const val MAX_SATURATION = 2.2f
        const val MIN_BRIGHTNESS = -0.25f
        const val MAX_BRIGHTNESS = 0.20f
        const val MIN_CONTRAST = 0.70f
        const val MAX_CONTRAST = 1.50f
        const val MIN_DISPERSION = 0.0f
        const val MAX_DISPERSION = 2.0f
        const val MIN_RIM_INTENSITY = 0.0f
        const val MAX_RIM_INTENSITY = 1.5f
        const val MIN_RIM_WIDTH_SCALE = 0.4f
        const val MAX_RIM_WIDTH_SCALE = 2.2f
        const val MIN_HIGHLIGHT_FALLOFF = 0.5f
        const val MAX_HIGHLIGHT_FALLOFF = 3.0f
        const val MIN_SHADOW_OPACITY = 0.05f
        const val MAX_SHADOW_OPACITY = 0.60f
        const val MIN_SHADOW_RADIUS_DP = 4f
        const val MAX_SHADOW_RADIUS_DP = 36f
        const val MIN_PRESS_BULGE = 0.0f
        const val MAX_PRESS_BULGE = 0.80f
        const val MIN_ACCENT_MIX = 0.10f
        const val MAX_ACCENT_MIX = 0.60f
        const val MIN_FROST_BLUR_SCALE = 0.3f
        const val MAX_FROST_BLUR_SCALE = 2.0f

        const val THIN_DP = 56f
        const val LARGE_DP = 200f
        private const val LARGE_TINT_ALPHA_BOOST = 0.18f
        private const val EPS = 0.015f

        val Default = LiquidGlassConfig()

        val BUILT_IN_PRESETS: List<LiquidGlassPreset> = listOf(
            LiquidGlassPreset.CRYSTAL,
            LiquidGlassPreset.CLEAR,
            LiquidGlassPreset.BALANCED,
            LiquidGlassPreset.AURORA,
            LiquidGlassPreset.FROSTED,
            LiquidGlassPreset.SUBTLE,
        )

        /** Parses a code produced by [toShareCode], returning null if invalid. */
        fun fromShareCode(raw: String, keepEnabled: Boolean = true): LiquidGlassConfig? {
            val parts = raw.trim().split(':')
            if (parts.size != 26 || parts[0] != SHARE_PREFIX) return null
            return runCatching {
                val surfaces = parts[25]
                if (surfaces.length != 5) return null
                val cfg = LiquidGlassConfig(
                    enabled = keepEnabled,
                    blurScale = parts[1].toInt() / 100f,
                    refractionScale = parts[2].toInt() / 100f,
                    depthEffectEnabled = parts[3] == "1",
                    tintOpacity = parts[4].toInt() / 100f,
                    adaptiveLargeTint = parts[5] == "1",
                    saturation = parts[6].toInt() / 100f,
                    brightnessOffset = parts[7].toInt() / 100f,
                    contrastScale = parts[8].toInt() / 100f,
                    chromaticAberration = parts[9] == "1",
                    dispersionStrength = parts[10].toInt() / 100f,
                    rimStyle = LiquidGlassHighlightStyle.entries.getOrNull(parts[11].toInt()) ?: LiquidGlassHighlightStyle.DIRECTIONAL,
                    rimIntensity = parts[12].toInt() / 100f,
                    rimWidthScale = parts[13].toInt() / 100f,
                    highlightAngle = parts[14].toFloat(),
                    highlightFalloff = parts[15].toInt() / 100f,
                    shadowEnabled = parts[16] == "1",
                    shadowOpacity = parts[17].toInt() / 100f,
                    shadowRadiusDp = parts[18].toFloat(),
                    pressEffectEnabled = parts[19] == "1",
                    pressBulgeStrength = parts[20].toInt() / 100f,
                    quality = LiquidGlassQuality.entries.getOrNull(parts[21].toInt()) ?: LiquidGlassQuality.BALANCED,
                    tintTone = LiquidGlassTintTone.entries.getOrNull(parts[22].toInt()) ?: LiquidGlassTintTone.DARK,
                    accentMix = parts[23].toInt() / 100f,
                    frostBlurScale = parts[24].toInt() / 100f,
                    applyToTabBar = surfaces[0] == '1',
                    applyToMiniPlayer = surfaces[1] == '1',
                    applyToTopBar = surfaces[2] == '1',
                    applyToSheets = surfaces[3] == '1',
                    applyToSelectionPill = surfaces[4] == '1',
                ).clamped()
                cfg.copy(preset = cfg.matchingPreset())
            }.getOrNull()
        }

        fun presetValues(preset: LiquidGlassPreset): LiquidGlassConfig = when (preset) {
            LiquidGlassPreset.CRYSTAL -> LiquidGlassConfig(
                preset = LiquidGlassPreset.CRYSTAL,
                blurScale = 0.25f,
                refractionScale = 1.65f,
                depthEffectEnabled = true,
                tintOpacity = 0.16f,
                adaptiveLargeTint = true,
                saturation = 1.85f,
                brightnessOffset = 0.0f,
                contrastScale = 1.08f,
                chromaticAberration = true,
                dispersionStrength = 1.40f,
                rimStyle = LiquidGlassHighlightStyle.DIRECTIONAL,
                rimIntensity = 1.20f,
                rimWidthScale = 1.15f,
                highlightAngle = 40f,
                highlightFalloff = 1.2f,
                shadowEnabled = true,
                shadowOpacity = 0.28f,
                shadowRadiusDp = 22f,
                pressEffectEnabled = true,
                pressBulgeStrength = 0.50f,
                quality = LiquidGlassQuality.HIGH,
                tintTone = LiquidGlassTintTone.OBSIDIAN,
                frostBlurScale = 0.65f,
            )
            LiquidGlassPreset.CLEAR -> LiquidGlassConfig(
                preset = LiquidGlassPreset.CLEAR,
                blurScale = 0.60f,
                refractionScale = 1.25f,
                depthEffectEnabled = true,
                tintOpacity = 0.26f,
                adaptiveLargeTint = true,
                saturation = 1.75f,
                brightnessOffset = -0.02f,
                contrastScale = 1.04f,
                chromaticAberration = true,
                dispersionStrength = 1.15f,
                rimStyle = LiquidGlassHighlightStyle.DIRECTIONAL,
                rimIntensity = 1.05f,
                rimWidthScale = 1.0f,
                highlightAngle = 45f,
                highlightFalloff = 1.0f,
                shadowEnabled = true,
                shadowOpacity = 0.24f,
                shadowRadiusDp = 18f,
                pressEffectEnabled = true,
                pressBulgeStrength = 0.40f,
                quality = LiquidGlassQuality.HIGH,
                tintTone = LiquidGlassTintTone.DARK,
                frostBlurScale = 0.75f,
            )
            LiquidGlassPreset.BALANCED -> Default
            LiquidGlassPreset.AURORA -> LiquidGlassConfig(
                preset = LiquidGlassPreset.AURORA,
                blurScale = 0.85f,
                refractionScale = 1.35f,
                depthEffectEnabled = true,
                tintOpacity = 0.36f,
                adaptiveLargeTint = true,
                saturation = 1.95f,
                brightnessOffset = 0.02f,
                contrastScale = 1.08f,
                chromaticAberration = true,
                dispersionStrength = 1.50f,
                rimStyle = LiquidGlassHighlightStyle.AMBIENT,
                rimIntensity = 1.10f,
                rimWidthScale = 1.25f,
                highlightAngle = 60f,
                highlightFalloff = 0.85f,
                shadowEnabled = true,
                shadowOpacity = 0.30f,
                shadowRadiusDp = 24f,
                pressEffectEnabled = true,
                pressBulgeStrength = 0.45f,
                quality = LiquidGlassQuality.HIGH,
                tintTone = LiquidGlassTintTone.ACCENT,
                accentMix = 0.42f,
                frostBlurScale = 1.05f,
            )
            LiquidGlassPreset.FROSTED -> LiquidGlassConfig(
                preset = LiquidGlassPreset.FROSTED,
                blurScale = 1.75f,
                refractionScale = 0.45f,
                depthEffectEnabled = false,
                tintOpacity = 0.58f,
                adaptiveLargeTint = true,
                saturation = 1.25f,
                brightnessOffset = -0.05f,
                contrastScale = 0.96f,
                chromaticAberration = false,
                dispersionStrength = 0.0f,
                rimStyle = LiquidGlassHighlightStyle.PLAIN,
                rimIntensity = 0.65f,
                rimWidthScale = 0.90f,
                highlightAngle = 45f,
                highlightFalloff = 1.0f,
                shadowEnabled = true,
                shadowOpacity = 0.18f,
                shadowRadiusDp = 16f,
                pressEffectEnabled = true,
                pressBulgeStrength = 0.20f,
                quality = LiquidGlassQuality.BALANCED,
                tintTone = LiquidGlassTintTone.NEUTRAL,
                frostBlurScale = 1.40f,
            )
            LiquidGlassPreset.SUBTLE -> LiquidGlassConfig(
                preset = LiquidGlassPreset.SUBTLE,
                blurScale = 0.85f,
                refractionScale = 0.55f,
                depthEffectEnabled = false,
                tintOpacity = 0.32f,
                adaptiveLargeTint = true,
                saturation = 1.35f,
                brightnessOffset = -0.04f,
                contrastScale = 1.0f,
                chromaticAberration = false,
                dispersionStrength = 0.0f,
                rimStyle = LiquidGlassHighlightStyle.PLAIN,
                rimIntensity = 0.50f,
                rimWidthScale = 0.75f,
                highlightAngle = 45f,
                highlightFalloff = 1.0f,
                shadowEnabled = false,
                shadowOpacity = 0.16f,
                shadowRadiusDp = 14f,
                pressEffectEnabled = true,
                pressBulgeStrength = 0.20f,
                quality = LiquidGlassQuality.PERFORMANCE,
                tintTone = LiquidGlassTintTone.OBSIDIAN,
                frostBlurScale = 0.85f,
            )
            LiquidGlassPreset.CUSTOM -> Default.copy(preset = LiquidGlassPreset.CUSTOM)
        }

        private fun sameVisuals(a: LiquidGlassConfig, b: LiquidGlassConfig): Boolean =
            abs(a.blurScale - b.blurScale) <= EPS &&
                abs(a.refractionScale - b.refractionScale) <= EPS &&
                a.depthEffectEnabled == b.depthEffectEnabled &&
                abs(a.tintOpacity - b.tintOpacity) <= EPS &&
                a.adaptiveLargeTint == b.adaptiveLargeTint &&
                abs(a.saturation - b.saturation) <= EPS &&
                abs(a.brightnessOffset - b.brightnessOffset) <= EPS &&
                abs(a.contrastScale - b.contrastScale) <= EPS &&
                a.chromaticAberration == b.chromaticAberration &&
                (!a.chromaticAberration || abs(a.dispersionStrength - b.dispersionStrength) <= EPS) &&
                a.rimStyle == b.rimStyle &&
                abs(a.rimIntensity - b.rimIntensity) <= EPS &&
                abs(a.rimWidthScale - b.rimWidthScale) <= EPS &&
                (a.rimStyle != LiquidGlassHighlightStyle.DIRECTIONAL ||
                    (abs(a.highlightAngle - b.highlightAngle) <= 1f && abs(a.highlightFalloff - b.highlightFalloff) <= EPS)) &&
                a.shadowEnabled == b.shadowEnabled &&
                (!a.shadowEnabled || (abs(a.shadowOpacity - b.shadowOpacity) <= EPS && abs(a.shadowRadiusDp - b.shadowRadiusDp) <= 0.5f)) &&
                a.pressEffectEnabled == b.pressEffectEnabled &&
                (!a.pressEffectEnabled || abs(a.pressBulgeStrength - b.pressBulgeStrength) <= EPS) &&
                a.quality == b.quality &&
                a.tintTone == b.tintTone &&
                (a.tintTone != LiquidGlassTintTone.ACCENT || abs(a.accentMix - b.accentMix) <= EPS) &&
                abs(a.frostBlurScale - b.frostBlurScale) <= EPS

        private fun mix(a: Float, b: Float, t: Float): Float = a + (b - a) * t
    }
}
