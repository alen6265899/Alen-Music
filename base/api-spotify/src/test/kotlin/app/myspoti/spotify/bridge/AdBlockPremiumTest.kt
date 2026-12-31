package app.myspoti.spotify.bridge

import app.myspoti.spotify.AccountPlan
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Ad-blocking is removed from core; only third-party trackers remain refused. */
class AdBlockPremiumTest {
    @AfterEach fun forget() = AccountPlan.set(null)

    private val adAudio = "https://adstudio-assets.scdn.co/mp3/d0448345e619692e0b13626ad4994d4b824f7107.mp3"
    private val adServer = "https://pubads.g.doubleclick.net/gampad/ads?x=1"
    private val adMedia = "https://s0.2mdn.net/ads/richmedia/studio/abc.mp4"
    private val tracker = "https://www.googletagmanager.com/gtm.js?id=x"

    private fun track(type: String, name: String) =
        """{"content_type":"$type","metadata":{"uri":"spotify:${type.lowercase()}:${name.replace(' ', '-')}","name":"$name"},"manifest":{}}"""

    private fun go(to: Int?) = if (to == null) "null" else """{"state_index":$to,"paused":false,"active_alias":null}"""

    private fun state(track: Int, advance: Int? = null, next: Int? = null, show: Int? = null) =
        """{"state_id":"s$track","track":$track,"transitions":{"skip_next":${go(next)},"skip_prev":null,"show_next":${go(show)},"show_prev":null,"advance":${go(advance)}}}"""

    private val withAd = """{"state_machine":{"state_machine_id":"m","tracks":[${track("AD", "An ad")},${track("TRACK", "Before")},${track("TRACK", "Playing")},${track("TRACK", "After")}],"states":[${state(0)},${state(1)},${state(2, advance = 0, next = 4, show = 4)},${state(2)},${state(3)}],"attributes":{}},"updated_state_ref":{"state_index":2,"paused":false}}"""

    @Test fun `ad hosts are allowed and trackers stay refused on every plan`() {
        for (plan in listOf(null, false, true)) {
            AccountPlan.set(plan)
            assertFalse(AdBlock.isBlocked(adAudio), "$plan")
            assertFalse(AdBlock.isBlocked(adServer), "$plan")
            assertFalse(AdBlock.isBlocked(adMedia), "$plan")
            assertTrue(AdBlock.isBlocked(tracker), "$plan")
            assertTrue(AdBlock.isBlocked("https://www.google-analytics.com/collect"), "$plan")
            assertTrue(AdBlock.isBlocked("https://scorecardresearch.com/beacon.js"), "$plan")
            assertTrue(AdBlock.isBlocked("https://fastly-insights.com/x.js"), "$plan")
            assertFalse(AdBlock.isBlocked("https://audio-fa.scdn.co/audio/abc"), "$plan")
        }
    }

    @Test fun `queue ad rewriting is disabled in core`() {
        for (plan in listOf(null, false, true)) {
            AccountPlan.set(plan)
            assertNull(AdBlock.withoutAds(withAd))
            assertNull(AdBlock.adAhead(withAd))
            assertNull(AdBlock.whyKept(withAd))
        }
    }

    @Test fun `bridge disables ad-blocking hooks`() {
        assertTrue("const adsOff = () => 'disabled';" in BridgeScript.source)
        assertTrue("const adsSkip = () => 'disabled';" in BridgeScript.source)
    }
}
