package com.music.spotui.data.preferences

/*
 * Appearance choices on top of the look: the wallpaper's colours (Material You) for the Classic
 * look, and the font of both looks. Compose state, so every screen redraws when one changes.
 */

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

private const val PREF = "settings_prefs"

private fun prefs(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)

/**
 * "Dynamic colors (Material You)": the Classic look's accent taken from the wallpaper (Android 12
 * and later), in place of the accent chosen in the settings. Off by default. The Immersive look
 * keeps its own colours, taken from the playing cover.
 */
object DynamicColorPref {
    private const val KEY = "dynamic_color"

    /** The phone has wallpaper colours to give (Android 12 and later). */
    val available: Boolean get() = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

    var on by mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    /** On, and the phone can give the colours. */
    val active: Boolean get() = on && available

    fun set(c: Context, value: Boolean) {
        on = value
        cached = null
        prefs(c).edit().putBoolean(KEY, value).apply()
    }

    // The wallpaper's accent, read once per configuration (see [refresh]): it is asked at every draw.
    @Volatile private var cached: Color? = null

    /** The configuration changed (a new wallpaper recreates the activity): the accent is read again. */
    fun refresh() { cached = null }

    /**
     * The wallpaper's accent for the Classic look, or null (off, Immersive, before Android 12). The
     * same tone Material's dynamic dark scheme gives its primary colour (system_accent1_200).
     */
    fun accent(): Color? {
        if (!on || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S || LookPref.look != Look.CLASSIC) return null
        cached?.let { return it }
        return runCatching { Color(com.music.spotui.di.Graph.app.getColor(android.R.color.system_accent1_200)) }
            .getOrNull()?.also { cached = it }
    }
}

/**
 * Selectable app fonts: built-in open-source typefaces (all with full Hungarian diacritic support)
 * plus the phone's system font families. [DEFAULT] keeps each look's signature font
 * (Manrope in Classic, Inter in Immersive).
 */
enum class AppFont(val key: String) {
    DEFAULT("default"),
    MANROPE("manrope"),
    INTER("inter"),
    PLUS_JAKARTA("plus_jakarta"),
    OUTFIT("outfit"),
    SPACE_GROTESK("space_grotesk"),
    LORA("lora"),
    JETBRAINS_MONO("jetbrains_mono"),
    SYSTEM_SANS("system_sans"),
    SYSTEM_SERIF("system_serif"),
    SYSTEM_MONO("system_mono");

    companion object {
        fun of(key: String?): AppFont = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

/**
 * "App font": picks the typeface used everywhere across both looks. Compose state, so every
 * screen and bar redraws immediately when changed.
 */
object AppFontPref {
    private const val KEY = "system_font"
    private const val KEY_FONT = "app_font_choice"

    private fun load(c: Context): AppFont {
        val p = prefs(c)
        val saved = p.getString(KEY_FONT, null)
        if (saved != null) return AppFont.of(saved)
        return if (p.getBoolean(KEY, false)) AppFont.SYSTEM_SANS else AppFont.DEFAULT
    }

    /** Currently selected font family across the app. */
    var current by mutableStateOf(load(com.music.spotui.di.Graph.app))
        private set

    /** True when the phone's system sans-serif font is selected (legacy compatibility). */
    val system: Boolean get() = current == AppFont.SYSTEM_SANS

    fun set(c: Context, value: AppFont) {
        current = value
        prefs(c).edit()
            .putString(KEY_FONT, value.key)
            .putBoolean(KEY, value == AppFont.SYSTEM_SANS)
            .apply()
    }

    fun set(c: Context, value: Boolean) {
        set(c, if (value) AppFont.SYSTEM_SANS else AppFont.DEFAULT)
    }
}

/**
 * "Download lyrics with songs": a downloaded song's lyrics are looked up and kept with it, so the
 * lyrics show without a connection. On by default.
 */
object LyricsOfflinePref {
    private const val KEY = "download_lyrics"

    var on by mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}
