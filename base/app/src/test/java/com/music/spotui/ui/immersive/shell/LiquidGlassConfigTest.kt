package com.music.spotui.ui.immersive.shell

import android.os.Build
import com.music.spotui.data.preferences.LiquidGlassConfig
import com.music.spotui.data.preferences.LiquidGlassHighlightStyle
import com.music.spotui.data.preferences.LiquidGlassPreset
import com.music.spotui.data.preferences.LiquidGlassQuality
import com.music.spotui.data.preferences.LiquidGlassTintTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidGlassConfigTest {
    @Test fun defaultMatchesBalancedPreset() {
        val def = LiquidGlassConfig.Default
        assertEquals(LiquidGlassPreset.BALANCED, def.preset)
        assertEquals(LiquidGlassPreset.BALANCED, def.matchingPreset())
        assertEquals(LiquidGlassQuality.BALANCED, def.quality)
        assertEquals(LiquidGlassTintTone.DARK, def.tintTone)
        assertEquals(LiquidGlassHighlightStyle.DIRECTIONAL, def.rimStyle)
    }

    @Test fun presetApplicationPreservesEnabledAndSurfaceToggles() {
        val off = LiquidGlassConfig.Default.copy(
            enabled = false,
            applyToTabBar = false,
            applyToSheets = false,
        )
        val crystal = off.withPreset(LiquidGlassPreset.CRYSTAL)
        assertFalse(crystal.enabled)
        assertFalse(crystal.applyToTabBar)
        assertFalse(crystal.applyToSheets)
        assertEquals(LiquidGlassPreset.CRYSTAL, crystal.preset)
        assertEquals(LiquidGlassPreset.CRYSTAL, crystal.matchingPreset())
        assertTrue(crystal.refractionScale > off.refractionScale)
        assertTrue(crystal.blurScale < off.blurScale)

        val aurora = off.withPreset(LiquidGlassPreset.AURORA)
        assertEquals(LiquidGlassPreset.AURORA, aurora.matchingPreset())
        assertEquals(LiquidGlassTintTone.ACCENT, aurora.tintTone)
        assertEquals(LiquidGlassHighlightStyle.AMBIENT, aurora.rimStyle)
    }

    @Test fun tweakingSingleValueSwitchesToCustom() {
        val tweaked = LiquidGlassConfig.Default.copy(blurScale = 1.35f)
        assertEquals(LiquidGlassPreset.CUSTOM, tweaked.matchingPreset())
        val frosted = LiquidGlassConfig.Default.withPreset(LiquidGlassPreset.FROSTED)
        assertEquals(LiquidGlassPreset.FROSTED, frosted.matchingPreset())
        assertFalse(frosted.chromaticAberration)
        // Dispersion value is ignored while chromatic aberration is disabled.
        assertEquals(LiquidGlassPreset.FROSTED, frosted.copy(dispersionStrength = 1.5f).matchingPreset())
    }

    @Test fun clampedEnforcesSupportedRanges() {
        val raw = LiquidGlassConfig(
            blurScale = 99f,
            refractionScale = -5f,
            tintOpacity = 0.0f,
            saturation = 10f,
            brightnessOffset = -1f,
            contrastScale = 9f,
            dispersionStrength = -1f,
            rimIntensity = 4f,
            rimWidthScale = 9f,
            highlightAngle = -45f,
            highlightFalloff = 99f,
            shadowOpacity = 9f,
            shadowRadiusDp = 1f,
            pressBulgeStrength = 5f,
            accentMix = 5f,
            frostBlurScale = 0.01f,
        ).clamped()
        assertEquals(LiquidGlassConfig.MAX_BLUR_SCALE, raw.blurScale, 0.0001f)
        assertEquals(LiquidGlassConfig.MIN_REFRACTION_SCALE, raw.refractionScale, 0.0001f)
        assertEquals(LiquidGlassConfig.MIN_TINT_OPACITY, raw.tintOpacity, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_SATURATION, raw.saturation, 0.0001f)
        assertEquals(LiquidGlassConfig.MIN_BRIGHTNESS, raw.brightnessOffset, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_CONTRAST, raw.contrastScale, 0.0001f)
        assertEquals(LiquidGlassConfig.MIN_DISPERSION, raw.dispersionStrength, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_RIM_INTENSITY, raw.rimIntensity, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_RIM_WIDTH_SCALE, raw.rimWidthScale, 0.0001f)
        assertEquals(315f, raw.highlightAngle, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_HIGHLIGHT_FALLOFF, raw.highlightFalloff, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_SHADOW_OPACITY, raw.shadowOpacity, 0.0001f)
        assertEquals(LiquidGlassConfig.MIN_SHADOW_RADIUS_DP, raw.shadowRadiusDp, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_PRESS_BULGE, raw.pressBulgeStrength, 0.0001f)
        assertEquals(LiquidGlassConfig.MAX_ACCENT_MIX, raw.accentMix, 0.0001f)
        assertEquals(LiquidGlassConfig.MIN_FROST_BLUR_SCALE, raw.frostBlurScale, 0.0001f)
    }

    @Test fun surfaceParamsScaleBetweenThinAndLarge() {
        val cfg = LiquidGlassConfig.Default
        val thin = cfg.computeSurfaceParams(minDp = 56f, adaptiveTint = true, pressProgress = 0f)
        val large = cfg.computeSurfaceParams(minDp = 240f, adaptiveTint = true, pressProgress = 0f)
        assertEquals(0f, thin.depth, 0.0001f)
        assertEquals(1f, large.depth, 0.0001f)
        assertTrue(large.blurDp > thin.blurDp)
        assertTrue(large.tintAlpha > thin.tintAlpha)
        assertTrue(large.refractionHeightDp > thin.refractionHeightDp)
    }

    @Test fun shareCodeRoundTripRestoresConfig() {
        val custom = LiquidGlassConfig.Default.copy(
            blurScale = 1.25f,
            refractionScale = 1.40f,
            depthEffectEnabled = false,
            tintTone = LiquidGlassTintTone.MIDNIGHT,
            rimStyle = LiquidGlassHighlightStyle.AMBIENT,
            highlightAngle = 120f,
            shadowOpacity = 0.40f,
            applyToMiniPlayer = false,
        )
        val code = custom.toShareCode()
        assertTrue(code.startsWith("LG1:"))
        val parsed = LiquidGlassConfig.fromShareCode(code, keepEnabled = true)
        assertNotNull(parsed)
        assertEquals(1.25f, parsed!!.blurScale, 0.01f)
        assertEquals(1.40f, parsed.refractionScale, 0.01f)
        assertFalse(parsed.depthEffectEnabled)
        assertEquals(LiquidGlassTintTone.MIDNIGHT, parsed.tintTone)
        assertEquals(LiquidGlassHighlightStyle.AMBIENT, parsed.rimStyle)
        assertEquals(120f, parsed.highlightAngle, 0.5f)
        assertFalse(parsed.applyToMiniPlayer)
        assertNull(LiquidGlassConfig.fromShareCode("invalid"))
    }

    @Test fun glassPathFollowsSdkAndAvailability() {
        assertEquals(GlassPath.FROST, glassPathOf(false, LiquidGlassAvailability.AVAILABLE, Build.VERSION_CODES.TIRAMISU))
        assertEquals(GlassPath.FROST, glassPathOf(true, LiquidGlassAvailability.REDUCED, Build.VERSION_CODES.TIRAMISU))
        assertEquals(GlassPath.FROST, glassPathOf(true, LiquidGlassAvailability.UNSUPPORTED, Build.VERSION_CODES.R))
        assertEquals(GlassPath.LIVE_BLUR, glassPathOf(true, LiquidGlassAvailability.AVAILABLE, Build.VERSION_CODES.S))
        assertEquals(GlassPath.LENS, glassPathOf(true, LiquidGlassAvailability.AVAILABLE, Build.VERSION_CODES.TIRAMISU))
    }
}
