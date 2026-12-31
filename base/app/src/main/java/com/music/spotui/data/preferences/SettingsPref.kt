package com.music.spotui.data.preferences

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Trimmed from Spotui: stream quality, YouTube and web-playback settings are gone (the Web
// Player engine streams Spotify's own audio). Crossfade is ours: a fade, not an overlap.

private const val PREF = "settings_prefs"
private const val KEY_LIBRARY_GRID = "library_grid_view"
private const val KEY_LYRIC_TRANSLATE_LANG = "lyric_translate_lang"
private const val KEY_LYRICS_EXTRA = "lyrics_extra_sources"
private const val KEY_CROSSFADE = "crossfade_seconds"

/** Extra lyrics sources (NetEase, Genius) when Spotify and LRCLIB have none. Off by default. */
fun isLyricsExtraSources(c: Context): Boolean = prefs(c).getBoolean(KEY_LYRICS_EXTRA, false)
fun setLyricsExtraSources(c: Context, v: Boolean) = prefs(c).edit().putBoolean(KEY_LYRICS_EXTRA, v).apply()
/** The extra sources were turned off by hand (never touched: Genius is still the last resort). */
fun isLyricsExtraSourcesOff(c: Context): Boolean = prefs(c).let { it.contains(KEY_LYRICS_EXTRA) && !it.getBoolean(KEY_LYRICS_EXTRA, false) }

/** Lyrics timed word by word first (karaoke); off: line by line, Spotify's first. */
fun isLyricsWordSync(c: Context): Boolean = prefs(c).getBoolean("lyrics_word_sync", true)
fun setLyricsWordSync(c: Context, v: Boolean) = prefs(c).edit().putBoolean("lyrics_word_sync", v).apply()

private fun prefs(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)

/**
 * "Show romanization" under the lyrics' lines (the song in Latin letters), offered when the lyrics
 * carry one. Off by default; read as state by both looks, so the menu and the lines agree.
 */
object LyricsRomanizationPref {
    private const val KEY = "lyrics_romanization"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/** The bottom bar: fading into the list (the default), or solid black. Read by the bar as state. */
object SolidNavBar {
    private const val KEY = "solid_nav_bar"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/** "When your music ends, keep playing similar songs" (on by default). Read by the player. */
object AutoplayPref {
    private const val KEY = "autoplay_similar"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Myspoti shuffle" (off by default): with shuffle on, a list plays every one of its songs once, in
 * an order Myspoti draws, before it starts over, instead of Spotify's shuffle (see
 * [com.music.spotui.di.AppShuffle]). Off: Spotify shuffles, as before.
 */
object AppShufflePref {
    private const val KEY = "myspoti_shuffle"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        if (!value) com.music.spotui.di.AppShuffle.forget()
    }
}

/**
 * "Count extension plays on Spotify" (on by default): a song an extension streams is played by the
 * Web Player too, unheard, so Spotify counts it and Spotify Connect sees and controls it (see
 * [com.music.spotui.di.ConnectMirror]). Off: the extension's stream alone, as before.
 */
object ConnectMirrorPref {
    private const val KEY = "connect_mirror"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        com.music.spotui.di.ConnectMirror.settingChanged()
    }
}

/**
 * "Sync downloaded songs with Spotify" (on by default): a downloaded song with a Spotify id, played
 * from its file while the phone is online, is played by the Web Player too, unheard, as an
 * extension's stream is (see [com.music.spotui.di.ConnectMirror]): Spotify counts it, Spotify Connect
 * sees and controls it. Off, or offline: the file plays alone, as before.
 */
object DownloadSyncPref {
    private const val KEY = "download_spotify_sync"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        com.music.spotui.di.ConnectMirror.settingChanged()
    }
}

/**
 * The automatic update check at launch (on by default: the app behaved that way before this
 * option existed). Off means no check when the app starts — a check asked for in Settings still
 * works, it reads the same release list.
 */
object AutoUpdateCheckPref {
    private const val KEY = "auto_update_check"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/** Screen rotation: portrait (the default), automatic (follows the system), or landscape. */
object OrientationPref {
    private const val KEY = "screen_orientation"
    const val PORTRAIT = "portrait"
    const val AUTO = "auto"
    const val LANDSCAPE = "landscape"
    var mode by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getString(KEY, PORTRAIT) ?: PORTRAIT)
        private set

    fun set(c: Context, value: String) {
        mode = value
        prefs(c).edit().putString(KEY, value).apply()
    }

    /** The [android.content.pm.ActivityInfo] value for the chosen mode. */
    fun requested(): Int = when (mode) {
        AUTO -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        LANDSCAPE -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        else -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
}

/** Library layout: false = rows (default), true = Spotify-style 3-column grid. */
fun isLibraryGridView(c: Context): Boolean = prefs(c).getBoolean(KEY_LIBRARY_GRID, false)
fun setLibraryGridView(c: Context, v: Boolean) = prefs(c).edit().putBoolean(KEY_LIBRARY_GRID, v).apply()

/**
 * Crossfade length in seconds, 0 = off (the default: nothing changes unless asked for).
 *
 * It is a fade, not an overlap: the page plays one media element, so the next song cannot
 * start before this one ends. The song fades out over its last N seconds, the next one fades
 * in. The value is Compose state, so the settings row redraws when it changes.
 */
object CrossfadePref {
    const val MAX = 12
    var seconds by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getInt(KEY_CROSSFADE, 0).coerceIn(0, MAX),
    )
        private set

    /** Saves it and hands it to the player: the change applies to the song playing now. */
    fun set(c: Context, value: Int) {
        val v = value.coerceIn(0, MAX)
        seconds = v
        prefs(c).edit().putInt(KEY_CROSSFADE, v).apply()
        applyCrossfade(v)
    }
}

/**
 * How the local player's songs follow each other: one choice over [CrossfadePref] and AutoMix,
 * which never run together (AutoMix on, the crossfade's length is kept for later but unused).
 * Spotify songs, which AutoMix cannot mix (the app never has the Web Player's audio), then change
 * with a short fade of [SPOTIFY_FADE_SECONDS] rather than with that kept length (up to 12 s).
 */
object TransitionPref {
    enum class Mode { OFF, CROSSFADE, AUTOMIX }

    /** The Spotify songs' fade while AutoMix is on, seconds. */
    const val SPOTIFY_FADE_SECONDS = 3

    val mode: Mode get() = when {
        com.music.spotui.automix.AutoMix.on -> Mode.AUTOMIX
        CrossfadePref.seconds > 0 -> Mode.CROSSFADE
        else -> Mode.OFF
    }

    fun set(c: Context, mode: Mode) {
        val automix = mode == Mode.AUTOMIX
        if (automix != com.music.spotui.automix.AutoMix.on) {
            com.music.spotui.automix.AutoMix.set(automix)
            com.music.spotui.di.LocalPlayer.autoMixChanged(automix)
        }
        when (mode) {
            Mode.OFF -> CrossfadePref.set(c, 0)
            // Back to the crossfade: its last length, 6 s the first time.
            Mode.CROSSFADE -> if (CrossfadePref.seconds == 0) CrossfadePref.set(c, 6)
            Mode.AUTOMIX -> Unit
        }
    }
}

/**
 * "Music videos": the video button in the player, the lookup behind it and a clip that starts
 * by itself on the next song. On by default; off, the player is audio (and Canvas) only.
 */
object MusicVideoPref {
    private const val KEY = "music_video_enabled"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
        if (!value) com.music.spotui.video.MusicVideoController.setOn(false)
    }
}

/**
 * "Hide the DJ" on Home (off by default): Spotify's DJ, which comes in the home feed as a
 * playlist card, leaves the shelves. Read by both Home screens as state.
 */
object HideDjPref {
    private const val KEY = "hide_dj"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    /** Hidden here or by an extension's look (`home.dj`). */
    val hidden: Boolean get() = on || com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.HOME_DJ)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

fun getCrossfadeSeconds(c: Context): Int =
    prefs(c).getInt(KEY_CROSSFADE, 0).coerceIn(0, CrossfadePref.MAX)

/** Gives the saved length to the player (at start, and at every change); 0 stops a fade at once. */
fun applyCrossfade(seconds: Int) {
    val runtime = app.myspoti.host.android.MyspotiRuntime
    if (!runtime.isStarted) return
    // AutoMix on: the crossfade length is only kept for later, the Spotify songs get a short fade.
    runtime.spotify.player.crossfadeSeconds = if (com.music.spotui.automix.AutoMix.on) TransitionPref.SPOTIFY_FADE_SECONDS else seconds
}

fun getLyricTranslateLang(c: Context): String =
    prefs(c).getString(KEY_LYRIC_TRANSLATE_LANG, "").orEmpty()

fun setLyricTranslateLang(c: Context, code: String) =
    prefs(c).edit().putString(KEY_LYRIC_TRANSLATE_LANG, code.trim()).apply()

/**
 * Liquid Glass in the Immersive look (Settings > Display > Liquid Glass): the floating bars
 * refract the page through a lens instead of only frosting it. On by default; it only takes
 * effect on Android 12+ and when the phone does not ask for less blur or motion (see
 * [com.music.spotui.ui.immersive.shell.rememberLiquidGlassActive]).
 */
object LiquidGlassPref {
    private const val KEY = "immersive_liquid_glass"
    private const val KEY_PRESET = "lg_preset"
    private const val KEY_BLUR = "lg_blur_scale"
    private const val KEY_REFRACTION = "lg_refraction_scale"
    private const val KEY_DEPTH_EFFECT = "lg_depth_effect"
    private const val KEY_TINT_OPACITY = "lg_tint_opacity"
    private const val KEY_ADAPTIVE_LARGE = "lg_adaptive_large_tint"
    private const val KEY_SATURATION = "lg_saturation"
    private const val KEY_BRIGHTNESS = "lg_brightness"
    private const val KEY_CONTRAST = "lg_contrast"
    private const val KEY_CHROMATIC = "lg_chromatic_aberration"
    private const val KEY_DISPERSION = "lg_dispersion_strength"
    private const val KEY_RIM_STYLE = "lg_rim_style"
    private const val KEY_RIM = "lg_rim_intensity"
    private const val KEY_RIM_WIDTH = "lg_rim_width_scale"
    private const val KEY_HIGHLIGHT_ANGLE = "lg_highlight_angle"
    private const val KEY_HIGHLIGHT_FALLOFF = "lg_highlight_falloff"
    private const val KEY_SHADOW = "lg_shadow_enabled"
    private const val KEY_SHADOW_OPACITY = "lg_shadow_opacity"
    private const val KEY_SHADOW_RADIUS = "lg_shadow_radius"
    private const val KEY_PRESS = "lg_press_effect_enabled"
    private const val KEY_PRESS_BULGE = "lg_press_bulge"
    private const val KEY_QUALITY = "lg_quality"
    private const val KEY_TINT_TONE = "lg_tint_tone"
    private const val KEY_ACCENT_MIX = "lg_accent_mix"
    private const val KEY_FROST_BLUR = "lg_frost_blur_scale"
    private const val KEY_SURF_TAB = "lg_surface_tab_bar"
    private const val KEY_SURF_MINI = "lg_surface_mini_player"
    private const val KEY_SURF_TOP = "lg_surface_top_bar"
    private const val KEY_SURF_SHEETS = "lg_surface_sheets"
    private const val KEY_SURF_PILL = "lg_surface_pill"

    private fun load(c: Context): LiquidGlassConfig {
        val p = prefs(c)
        val d = LiquidGlassConfig.Default
        val quality = p.getString(KEY_QUALITY, null)
            ?.let { name -> LiquidGlassQuality.entries.firstOrNull { it.name == name } }
            ?: d.quality
        val tintTone = p.getString(KEY_TINT_TONE, null)
            ?.let { name -> LiquidGlassTintTone.entries.firstOrNull { it.name == name } }
            ?: d.tintTone
        val rimStyle = p.getString(KEY_RIM_STYLE, null)
            ?.let { name -> LiquidGlassHighlightStyle.entries.firstOrNull { it.name == name } }
            ?: d.rimStyle
        val raw = LiquidGlassConfig(
            enabled = p.getBoolean(KEY, d.enabled),
            preset = LiquidGlassPreset.CUSTOM,
            blurScale = p.getFloat(KEY_BLUR, d.blurScale),
            refractionScale = p.getFloat(KEY_REFRACTION, d.refractionScale),
            depthEffectEnabled = p.getBoolean(KEY_DEPTH_EFFECT, d.depthEffectEnabled),
            tintOpacity = p.getFloat(KEY_TINT_OPACITY, d.tintOpacity),
            adaptiveLargeTint = p.getBoolean(KEY_ADAPTIVE_LARGE, d.adaptiveLargeTint),
            saturation = p.getFloat(KEY_SATURATION, d.saturation),
            brightnessOffset = p.getFloat(KEY_BRIGHTNESS, d.brightnessOffset),
            contrastScale = p.getFloat(KEY_CONTRAST, d.contrastScale),
            chromaticAberration = p.getBoolean(KEY_CHROMATIC, d.chromaticAberration),
            dispersionStrength = p.getFloat(KEY_DISPERSION, d.dispersionStrength),
            rimStyle = rimStyle,
            rimIntensity = p.getFloat(KEY_RIM, d.rimIntensity),
            rimWidthScale = p.getFloat(KEY_RIM_WIDTH, d.rimWidthScale),
            highlightAngle = p.getFloat(KEY_HIGHLIGHT_ANGLE, d.highlightAngle),
            highlightFalloff = p.getFloat(KEY_HIGHLIGHT_FALLOFF, d.highlightFalloff),
            shadowEnabled = p.getBoolean(KEY_SHADOW, d.shadowEnabled),
            shadowOpacity = p.getFloat(KEY_SHADOW_OPACITY, d.shadowOpacity),
            shadowRadiusDp = p.getFloat(KEY_SHADOW_RADIUS, d.shadowRadiusDp),
            pressEffectEnabled = p.getBoolean(KEY_PRESS, d.pressEffectEnabled),
            pressBulgeStrength = p.getFloat(KEY_PRESS_BULGE, d.pressBulgeStrength),
            quality = quality,
            tintTone = tintTone,
            accentMix = p.getFloat(KEY_ACCENT_MIX, d.accentMix),
            frostBlurScale = p.getFloat(KEY_FROST_BLUR, d.frostBlurScale),
            applyToTabBar = p.getBoolean(KEY_SURF_TAB, d.applyToTabBar),
            applyToMiniPlayer = p.getBoolean(KEY_SURF_MINI, d.applyToMiniPlayer),
            applyToTopBar = p.getBoolean(KEY_SURF_TOP, d.applyToTopBar),
            applyToSheets = p.getBoolean(KEY_SURF_SHEETS, d.applyToSheets),
            applyToSelectionPill = p.getBoolean(KEY_SURF_PILL, d.applyToSelectionPill),
        ).clamped()
        val storedPreset = p.getString(KEY_PRESET, null)
            ?.let { name -> LiquidGlassPreset.entries.firstOrNull { it.name == name } }
        val resolvedPreset = storedPreset?.takeIf { it == raw.matchingPreset() } ?: raw.matchingPreset()
        return raw.copy(preset = resolvedPreset)
    }

    private fun persist(c: Context, value: LiquidGlassConfig) {
        prefs(c).edit()
            .putBoolean(KEY, value.enabled)
            .putString(KEY_PRESET, value.preset.name)
            .putFloat(KEY_BLUR, value.blurScale)
            .putFloat(KEY_REFRACTION, value.refractionScale)
            .putBoolean(KEY_DEPTH_EFFECT, value.depthEffectEnabled)
            .putFloat(KEY_TINT_OPACITY, value.tintOpacity)
            .putBoolean(KEY_ADAPTIVE_LARGE, value.adaptiveLargeTint)
            .putFloat(KEY_SATURATION, value.saturation)
            .putFloat(KEY_BRIGHTNESS, value.brightnessOffset)
            .putFloat(KEY_CONTRAST, value.contrastScale)
            .putBoolean(KEY_CHROMATIC, value.chromaticAberration)
            .putFloat(KEY_DISPERSION, value.dispersionStrength)
            .putString(KEY_RIM_STYLE, value.rimStyle.name)
            .putFloat(KEY_RIM, value.rimIntensity)
            .putFloat(KEY_RIM_WIDTH, value.rimWidthScale)
            .putFloat(KEY_HIGHLIGHT_ANGLE, value.highlightAngle)
            .putFloat(KEY_HIGHLIGHT_FALLOFF, value.highlightFalloff)
            .putBoolean(KEY_SHADOW, value.shadowEnabled)
            .putFloat(KEY_SHADOW_OPACITY, value.shadowOpacity)
            .putFloat(KEY_SHADOW_RADIUS, value.shadowRadiusDp)
            .putBoolean(KEY_PRESS, value.pressEffectEnabled)
            .putFloat(KEY_PRESS_BULGE, value.pressBulgeStrength)
            .putString(KEY_QUALITY, value.quality.name)
            .putString(KEY_TINT_TONE, value.tintTone.name)
            .putFloat(KEY_ACCENT_MIX, value.accentMix)
            .putFloat(KEY_FROST_BLUR, value.frostBlurScale)
            .putBoolean(KEY_SURF_TAB, value.applyToTabBar)
            .putBoolean(KEY_SURF_MINI, value.applyToMiniPlayer)
            .putBoolean(KEY_SURF_TOP, value.applyToTopBar)
            .putBoolean(KEY_SURF_SHEETS, value.applyToSheets)
            .putBoolean(KEY_SURF_PILL, value.applyToSelectionPill)
            .apply()
    }

    var config by androidx.compose.runtime.mutableStateOf(load(com.music.spotui.di.Graph.app))
        private set

    val on: Boolean get() = config.enabled

    fun set(c: Context, value: Boolean) {
        val next = config.copy(enabled = value)
        config = next
        prefs(c).edit().putBoolean(KEY, value).apply()
    }

    fun applyPreset(c: Context, preset: LiquidGlassPreset) {
        val next = config.withPreset(preset).clamped()
        config = next
        persist(c, next)
    }

    fun update(c: Context, transform: (LiquidGlassConfig) -> LiquidGlassConfig) {
        val clamped = transform(config).clamped()
        val next = clamped.copy(preset = clamped.matchingPreset())
        config = next
        persist(c, next)
    }

    fun importShareCode(c: Context, raw: String): Boolean {
        val parsed = LiquidGlassConfig.fromShareCode(raw, keepEnabled = config.enabled) ?: return false
        config = parsed
        persist(c, parsed)
        return true
    }

    fun reset(c: Context) {
        val next = LiquidGlassConfig.Default.copy(enabled = config.enabled)
        config = next
        persist(c, next)
    }
}

/**
 * Custom design tokens for the redesigned Immersive look: background palette, card corner style,
 * and luminous card borders.
 */
enum class ImmersiveBgStyle(val pageHex: Long, val raisedHex: Long) {
    DEEP_PRISM(0xFF06060C, 0xFF13131E),
    MIDNIGHT_SLATE(0xFF0A0F18, 0xFF161F2E),
    VELVET_PLUM(0xFF0D0814, 0xFF1B1226),
    EMERALD_NOIR(0xFF040D0A, 0xFF0E1F19),
    OCEAN_DEEP(0xFF040914, 0xFF0E1A2E),
    PURE_BLACK(0xFF000000, 0xFF141418),
}

enum class ImmersiveCornerStyle(val cardDp: Int, val buttonDp: Int) {
    COMPACT(10, 10),
    MODERN(18, 16),
    PILL(26, 24),
}

enum class ImmersiveTabLayout {
    SEPARATED,
    UNIFIED,
}

enum class ImmersiveMiniPosition {
    ABOVE_TABS,
    BELOW_TABS,
}

object ImmersiveDesignPref {
    private const val KEY_BG = "design_bg_style"
    private const val KEY_CORNER = "design_corner_style"
    private const val KEY_BORDER = "design_card_border"
    private const val KEY_TAB_LAYOUT = "design_tab_layout"
    private const val KEY_MINI_POS = "design_mini_position"
    private const val KEY_TAB_LABELS = "design_tab_labels"
    private const val KEY_TAB_FOLD = "design_tab_auto_minimize"
    private const val KEY_MINI_PROGRESS = "design_mini_progress"
    private const val KEY_QUICK_ACTIONS = "design_quick_actions"
    private const val KEY_AMBIENT_GLOW = "design_ambient_glow"
    private const val KEY_ACCENT_CHIPS = "design_accent_chips"

    private fun loadBg(c: Context): ImmersiveBgStyle =
        prefs(c).getString(KEY_BG, null)?.let { n -> ImmersiveBgStyle.entries.firstOrNull { it.name == n } }
            ?: ImmersiveBgStyle.DEEP_PRISM

    private fun loadCorner(c: Context): ImmersiveCornerStyle =
        prefs(c).getString(KEY_CORNER, null)?.let { n -> ImmersiveCornerStyle.entries.firstOrNull { it.name == n } }
            ?: ImmersiveCornerStyle.MODERN

    private fun loadTabLayout(c: Context): ImmersiveTabLayout =
        prefs(c).getString(KEY_TAB_LAYOUT, null)?.let { n -> ImmersiveTabLayout.entries.firstOrNull { it.name == n } }
            ?: ImmersiveTabLayout.SEPARATED

    private fun loadMiniPos(c: Context): ImmersiveMiniPosition =
        prefs(c).getString(KEY_MINI_POS, null)?.let { n -> ImmersiveMiniPosition.entries.firstOrNull { it.name == n } }
            ?: ImmersiveMiniPosition.ABOVE_TABS

    var bgStyle by androidx.compose.runtime.mutableStateOf(loadBg(com.music.spotui.di.Graph.app))
        private set

    var cornerStyle by androidx.compose.runtime.mutableStateOf(loadCorner(com.music.spotui.di.Graph.app))
        private set

    var cardBorders by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getBoolean(KEY_BORDER, true),
    )
        private set

    var tabLayout by androidx.compose.runtime.mutableStateOf(loadTabLayout(com.music.spotui.di.Graph.app))
        private set

    var miniPosition by androidx.compose.runtime.mutableStateOf(loadMiniPos(com.music.spotui.di.Graph.app))
        private set

    var showTabLabels by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getBoolean(KEY_TAB_LABELS, true),
    )
        private set

    var tabBarAutoMinimize by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getBoolean(KEY_TAB_FOLD, true),
    )
        private set

    var miniPlayerProgressBar by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getBoolean(KEY_MINI_PROGRESS, true),
    )
        private set

    var showQuickActions by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getBoolean(KEY_QUICK_ACTIONS, true),
    )
        private set

    var homeAmbientGlow by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getBoolean(KEY_AMBIENT_GLOW, true),
    )
        private set

    var accentChips by androidx.compose.runtime.mutableStateOf(
        prefs(com.music.spotui.di.Graph.app).getBoolean(KEY_ACCENT_CHIPS, true),
    )
        private set

    fun setBgStyle(c: Context, value: ImmersiveBgStyle) {
        bgStyle = value
        prefs(c).edit().putString(KEY_BG, value.name).apply()
    }

    fun setCornerStyle(c: Context, value: ImmersiveCornerStyle) {
        cornerStyle = value
        prefs(c).edit().putString(KEY_CORNER, value.name).apply()
    }

    fun setCardBorders(c: Context, value: Boolean) {
        cardBorders = value
        prefs(c).edit().putBoolean(KEY_BORDER, value).apply()
    }

    fun setTabLayout(c: Context, value: ImmersiveTabLayout) {
        tabLayout = value
        prefs(c).edit().putString(KEY_TAB_LAYOUT, value.name).apply()
    }

    fun setMiniPosition(c: Context, value: ImmersiveMiniPosition) {
        miniPosition = value
        prefs(c).edit().putString(KEY_MINI_POS, value.name).apply()
    }

    fun setShowTabLabels(c: Context, value: Boolean) {
        showTabLabels = value
        prefs(c).edit().putBoolean(KEY_TAB_LABELS, value).apply()
    }

    fun setTabBarAutoMinimize(c: Context, value: Boolean) {
        tabBarAutoMinimize = value
        prefs(c).edit().putBoolean(KEY_TAB_FOLD, value).apply()
    }

    fun setMiniPlayerProgressBar(c: Context, value: Boolean) {
        miniPlayerProgressBar = value
        prefs(c).edit().putBoolean(KEY_MINI_PROGRESS, value).apply()
    }

    fun setShowQuickActions(c: Context, value: Boolean) {
        showQuickActions = value
        prefs(c).edit().putBoolean(KEY_QUICK_ACTIONS, value).apply()
    }

    fun setHomeAmbientGlow(c: Context, value: Boolean) {
        homeAmbientGlow = value
        prefs(c).edit().putBoolean(KEY_AMBIENT_GLOW, value).apply()
    }

    fun setAccentChips(c: Context, value: Boolean) {
        accentChips = value
        prefs(c).edit().putBoolean(KEY_ACCENT_CHIPS, value).apply()
    }
}

/**
 * "Lyrics preview in the player" (Settings > Display, Classic look): the lyrics card under the
 * player. On by default; off, the lyrics still open with a flick up on the cover.
 */
object PlayerLyricsCardPref {
    private const val KEY = "player_lyrics_card"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    /** Shown: on here and not hidden by an extension's look (`player.lyrics-card`). */
    val shown: Boolean get() = on && !com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.PLAYER_LYRICS_CARD)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Source and quality in the player" (Settings > Display, both looks): the line that says what
 * plays and how (under the title in the Immersive look, under the device in the Classic one). On
 * by default; off, the player's menu has the Sound quality row (and Stats for nerds) instead.
 */
object PlayerSourceLinePref {
    private const val KEY = "player_source_line"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    /** Shown: on here and not hidden by an extension's look (`player.source`). */
    val shown: Boolean get() = on && !com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.PLAYER_SOURCE)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Capsule in the player" (Settings > Display, Immersive look): the capsule at the bottom of the
 * player (devices, with shuffle and repeat when [PlayerModesPref] is on). On by default; off, the
 * player's menu has a Listen on row for the devices.
 */
object PlayerCapsulePref {
    private const val KEY = "immersive_player_capsule"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    /** Shown: on here and not hidden by an extension's look (`player.capsule`). */
    val shown: Boolean get() = on && !com.music.spotui.extensions.ExtensionLook.hides(app.myspoti.extensions.UiPart.PLAYER_CAPSULE)

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Shuffle and repeat in the player" (Settings > Display, Immersive look): on, the player's
 * bottom capsule holds shuffle, repeat and devices (2.2); off, only devices, as in 2.1.0 (the
 * queue panel keeps shuffle and repeat). Off by default: the owner's call, and asked on Discord.
 */
object PlayerModesPref {
    private const val KEY = "immersive_player_modes"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Volume bar in the player" (Settings > Display, Immersive look): the volume slider under the
 * transport. On by default; off, the phone's volume keys still do it, and the controls sit lower.
 */
object PlayerVolumePref {
    private const val KEY = "immersive_player_volume"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Keep the screen on with lyrics" (Settings > Playback, both looks): while the lyrics are open
 * the screen does not go dark, so the lines can be followed. On by default. Read as state by the
 * lyrics of both looks.
 */
object LyricsKeepAwakePref {
    private const val KEY = "lyrics_keep_screen_on"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, true))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}

/**
 * "Picture-in-picture" (Settings > Display, both looks): leaving the app while a song plays opens
 * a small window with its cover, the line being sung and previous, play/pause and next buttons
 * ([com.music.spotui.ui.components.SongPip]). Off by default: asked for on Discord, and "keep it
 * optional" there too. A music video keeps its own window whatever this says.
 */
object SongPipPref {
    private const val KEY = "song_pip"
    var on by androidx.compose.runtime.mutableStateOf(prefs(com.music.spotui.di.Graph.app).getBoolean(KEY, false))
        private set

    fun set(c: Context, value: Boolean) {
        on = value
        prefs(c).edit().putBoolean(KEY, value).apply()
    }
}
