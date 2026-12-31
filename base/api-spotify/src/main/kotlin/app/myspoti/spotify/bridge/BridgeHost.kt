package app.myspoti.spotify.bridge

import app.myspoti.spotify.AccountPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

/**
 * Where the Web Player page runs: an Android WebView or desktop Chrome over CDP.
 *
 * A host loads open.spotify.com with the user's session, injects [BridgeScript] after each
 * page load, blocks ad audio ([AdBlock.blockedHosts]) and relays the page's messages.
 */
interface BridgeHost {
    /** Runs [script] in the page. Fire and forget: answers come back through [messages]. */
    suspend fun evaluate(script: String)

    /**
     * Runs [script] like [evaluate] and returns the JSON of its value once the page ran it, or
     * null when this host cannot tell. Throws when the script could not be handed to the page,
     * so a call fails at once instead of waiting for an answer that cannot come.
     */
    suspend fun evaluateValue(script: String): String? { evaluate(script); return null }

    /** JSON strings posted by the bridge (`MyspotiHost.postMessage` / `__mspHostPost`). */
    val messages: Flow<String>
}

/** The bridge's source, bundled as a resource of this module. */
object BridgeScript {
    val source: String by lazy {
        BridgeScript::class.java.getResourceAsStream("/bridge/player-bridge.js")!!
            .bufferedReader().use { it.readText() }
    }
}

/**
 * Ad-blocking has been removed from Alen Music core and extracted to a private extension.
 * Only basic third-party analytics trackers remain in [trackerHosts].
 * Non-ad-blocking helpers ([isDeviceRegistration], [withDeviceName]) remain here.
 */
object AdBlock {
    /** Third-party audience trackers the page loads (nothing it needs to play). */
    private val trackerHosts = listOf(
        "googletagmanager.com",
        "google-analytics.com",
        "scorecardresearch.com",
        "fastly-insights.com",
    )

    /** Hosts refused by the host layer (trackers only; ad blocking removed). */
    val blockedHosts = trackerHosts

    /** Whether [url] is refused (trackers only; ad hosts are no longer blocked). */
    fun isBlocked(url: String): Boolean {
        val rest = url.substringAfter("://")
        val host = rest.substringBefore('/').substringBefore('?').substringBefore(':').lowercase()
        return trackerHosts.any { host == it || host.endsWith(".$it") }
    }

    /** Ad-blocking removed from core: state machines are returned unchanged (null). */
    fun withoutAds(body: String): Pair<String, List<String>>? = null

    /** Placeholder kept for playback state compatibility; always null when ad-blocking is removed. */
    data class AdAhead(val songUid: String?, val songUri: String?, val nextUri: String)

    /** The last [AdAhead] value (unused when ad-blocking is removed). */
    val ahead = MutableStateFlow<AdAhead?>(null)

    /** Ad-blocking removed from core: always returns null. */
    fun adAhead(body: String): AdAhead? = null

    /**
     * A track of a state machine that is an ad: `content_type` "AD", or metadata flagging it
     * (`is_advertisement` true, an `spotify:ad:` uri, an `ad_id`).
     */
    fun isAdTrack(track: JsonObject?): Boolean {
        track ?: return false
        if ((track["content_type"] as? JsonPrimitive)?.contentOrNull == "AD") return true
        val metadata = track["metadata"] as? JsonObject ?: return false
        val flag = (metadata["is_advertisement"] as? JsonPrimitive)?.contentOrNull
        if (flag.equals("true", ignoreCase = true)) return true
        if ((metadata["uri"] as? JsonPrimitive)?.contentOrNull?.startsWith("spotify:ad:") == true) return true
        return !(metadata["ad_id"] as? JsonPrimitive)?.contentOrNull.isNullOrBlank()
    }

    /** Ad-blocking removed from core: always returns null. */
    fun whyKept(body: String): String? = null

    /** The player's registration (POST track-playback/v1/devices), to rewrite with [withDeviceName]. */
    fun isDeviceRegistration(method: String, url: String): Boolean =
        method.equals("POST", ignoreCase = true) && url.substringBefore('?').endsWith("/track-playback/v1/devices")

    /**
     * The name the player registers itself under is the name Spotify shows on every other device.
     * The Web Player's own ("Web Player (Chrome)") is replaced by the name the phone already has,
     * so this client appears as the phone it runs on; **nothing else is touched** — capabilities,
     * platform, versions stay byte-for-byte what the real Web Player sends.
     *
     * An earlier version also removed `manifest_urls_audio_ad` from the manifest formats, which made
     * this registration the only one of its kind (the real one declares it twice) and was the prime
     * suspect for the `402 COMMAND_FAILED` refusals. Ads are blocked at the URL level instead
     * ([blockedHosts]), not by lying about what this client can play.
     */
    fun withDeviceName(body: String, name: String): String = runCatching {
        val device = Json.parseToJsonElement(body).jsonObject["device"]?.jsonObject ?: return body
        val raw = device["name"] as? kotlinx.serialization.json.JsonPrimitive ?: return body
        if (raw is kotlinx.serialization.json.JsonNull) return body
        val old = raw.content
        if (old.isBlank() || old == name || name.isBlank()) return body
        // A plain string swap, not a re-serialisation: the registration keeps its exact shape,
        // duplicate array entries included.
        val quoted = name.replace("\\", "\\\\").replace("\"", "\\\"")
        body.replace("\"$old\"", "\"$quoted\"")
    }.getOrDefault(body)
}

/**
 * The media manifests Spotify sent the player: each song of a track-playback reply's state
 * machines, its `manifest` (formats and file ids) as it came. Read by extensions
 * (`spotify.media`), never changed; the last [MAX] songs are kept.
 */
object MediaManifests {
    private const val MAX = 200
    private val byUri = object : LinkedHashMap<String, JsonObject>(MAX, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, JsonObject>?) = size > MAX
    }

    /** Keeps the manifests of a track-playback reply's songs. */
    fun record(body: String) {
        if ("\"manifest\"" !in body) return
        val root = runCatching { Json.parseToJsonElement(body).jsonObject }.getOrNull() ?: return
        for (key in listOf("state_machine", "previous_state_machine")) {
            val tracks = (root[key] as? JsonObject)?.get("tracks") as? JsonArray ?: continue
            tracks.forEach { t ->
                val track = t as? JsonObject ?: return@forEach
                val uri = ((track["metadata"] as? JsonObject)?.get("uri") as? JsonPrimitive)?.contentOrNull ?: return@forEach
                val manifest = track["manifest"] as? JsonObject ?: return@forEach
                if (uri.startsWith("spotify:track:") && manifest.isNotEmpty()) synchronized(byUri) { byUri[uri] = manifest }
            }
        }
    }

    fun of(trackUri: String): JsonObject? = synchronized(byUri) { byUri[trackUri] }
}
