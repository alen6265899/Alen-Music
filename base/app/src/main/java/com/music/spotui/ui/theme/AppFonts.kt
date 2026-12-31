package com.music.spotui.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import app.myspoti.engine.R
import com.music.spotui.data.preferences.AppFont

/**
 * Bundled and system font families for Alen Music. All bundled variable fonts include complete
 * Latin Extended / Hungarian glyph coverage (á é í ó ö ő ú ü ű) and are licensed under SIL OFL 1.1
 * (see OFL license files under base/licenses/).
 */
@OptIn(ExperimentalTextApi::class)
object AppFonts {
    private fun variable(resId: Int, weight: Int, minWeight: Int, maxWeight: Int, opsz: Float? = null): Font {
        val clamped = weight.coerceIn(minWeight, maxWeight)
        val settings = if (opsz != null) {
            FontVariation.Settings(
                FontVariation.weight(clamped),
                FontVariation.Setting("opsz", opsz),
            )
        } else {
            FontVariation.Settings(
                FontVariation.weight(clamped),
            )
        }
        return Font(
            resId = resId,
            weight = FontWeight(weight),
            variationSettings = settings,
        )
    }

    private val weights = listOf(400, 500, 600, 700, 800)

    val manrope: FontFamily by lazy {
        FontFamily(
            (weights + 900).map { variable(R.font.app_sans, it, 200, 800) },
        )
    }

    val interText: FontFamily by lazy {
        FontFamily(weights.map { variable(R.font.inter, it, 100, 900, opsz = 14f) })
    }

    val interDisplay: FontFamily by lazy {
        FontFamily(weights.map { variable(R.font.inter, it, 100, 900, opsz = 32f) })
    }

    val plusJakarta: FontFamily by lazy {
        FontFamily(weights.map { variable(R.font.font_plus_jakarta, it, 200, 800) })
    }

    val outfit: FontFamily by lazy {
        FontFamily(weights.map { variable(R.font.font_outfit, it, 100, 900) })
    }

    val spaceGrotesk: FontFamily by lazy {
        FontFamily(weights.map { variable(R.font.font_space_grotesk, it, 300, 700) })
    }

    val lora: FontFamily by lazy {
        FontFamily(weights.map { variable(R.font.font_lora, it, 400, 700) })
    }

    val jetbrainsMono: FontFamily by lazy {
        FontFamily(weights.map { variable(R.font.font_jetbrains_mono, it, 100, 800) })
    }

    /** Resolves the active [FontFamily] for the requested role and look. */
    fun resolve(font: AppFont, display: Boolean = false, classic: Boolean = false): FontFamily = when (font) {
        AppFont.DEFAULT -> if (classic) manrope else if (display) interDisplay else interText
        AppFont.MANROPE -> manrope
        AppFont.INTER -> if (display) interDisplay else interText
        AppFont.PLUS_JAKARTA -> plusJakarta
        AppFont.OUTFIT -> outfit
        AppFont.SPACE_GROTESK -> spaceGrotesk
        AppFont.LORA -> lora
        AppFont.JETBRAINS_MONO -> jetbrainsMono
        AppFont.SYSTEM_SANS -> FontFamily.Default
        AppFont.SYSTEM_SERIF -> FontFamily.Serif
        AppFont.SYSTEM_MONO -> FontFamily.Monospace
    }

    /** Display font family used in the picker preview row for each [AppFont]. */
    fun preview(font: AppFont, classic: Boolean = false): FontFamily = resolve(font, display = true, classic = classic)

    /** Display name string resource for each [AppFont]. */
    fun labelRes(font: AppFont): Int = when (font) {
        AppFont.DEFAULT -> R.string.font_default_title
        AppFont.MANROPE -> R.string.font_manrope_title
        AppFont.INTER -> R.string.font_inter_title
        AppFont.PLUS_JAKARTA -> R.string.font_plus_jakarta_title
        AppFont.OUTFIT -> R.string.font_outfit_title
        AppFont.SPACE_GROTESK -> R.string.font_space_grotesk_title
        AppFont.LORA -> R.string.font_lora_title
        AppFont.JETBRAINS_MONO -> R.string.font_jetbrains_mono_title
        AppFont.SYSTEM_SANS -> R.string.font_system_sans_title
        AppFont.SYSTEM_SERIF -> R.string.font_system_serif_title
        AppFont.SYSTEM_MONO -> R.string.font_system_mono_title
    }

    /** Short style description resource for each [AppFont]. */
    fun detailRes(font: AppFont): Int = when (font) {
        AppFont.DEFAULT -> R.string.font_default_detail
        AppFont.MANROPE -> R.string.font_manrope_detail
        AppFont.INTER -> R.string.font_inter_detail
        AppFont.PLUS_JAKARTA -> R.string.font_plus_jakarta_detail
        AppFont.OUTFIT -> R.string.font_outfit_detail
        AppFont.SPACE_GROTESK -> R.string.font_space_grotesk_detail
        AppFont.LORA -> R.string.font_lora_detail
        AppFont.JETBRAINS_MONO -> R.string.font_jetbrains_mono_detail
        AppFont.SYSTEM_SANS -> R.string.font_system_sans_detail
        AppFont.SYSTEM_SERIF -> R.string.font_system_serif_detail
        AppFont.SYSTEM_MONO -> R.string.font_system_mono_detail
    }
}
