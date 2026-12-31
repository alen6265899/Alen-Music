package app.myspoti.spotify.bridge

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AdBlockTest {
    @Test
    fun `ad hosts are no longer blocked by core`() {
        assertFalse(AdBlock.isBlocked("https://adstudio-assets.scdn.co/mp3/d0448345e619692e0b13626ad4994d4b824f7107.mp3"))
        assertFalse(AdBlock.isBlocked("https://pubads.g.doubleclick.net/gampad/ads?x=1"))
        assertFalse(AdBlock.isBlocked("https://imasdk.googleapis.com/js/sdkloader/ima3.js"))
        assertFalse(AdBlock.isBlocked("https://s0.2mdn.net/ads/richmedia/studio/abc.mp4"))
        assertFalse(AdBlock.isBlocked("https://audio-fa.scdn.co/audio/abc"))
        assertFalse(AdBlock.isBlocked("https://i.scdn.co/image/ab67616d0000b273"))
    }

    @Test
    fun `third-party trackers stay refused and spotify endpoints stay reachable`() {
        assertTrue(AdBlock.isBlocked("https://www.googletagmanager.com/gtm.js?id=x"))
        assertTrue(AdBlock.isBlocked("https://www.google-analytics.com/collect"))
        assertFalse(AdBlock.isBlocked("https://spclient.wg.spotify.com/ads/v2/config"))
        assertFalse(AdBlock.isBlocked("https://gew4-spclient.spotify.com/track-playback/v1/devices"))
        assertFalse(AdBlock.isBlocked("https://api-partner.spotify.com/pathfinder/v2/query"))
        assertFalse(AdBlock.isBlocked("https://open.spotify.com/ads/"))
    }

    @Test
    fun `promotion shelves and sponsored cards are told apart`() {
        assertTrue(app.myspoti.spotify.isPromotion("HomePromotionSectionData"))
        assertTrue(app.myspoti.spotify.isPromotion("HomePromotionShelf"))
        assertTrue(app.myspoti.spotify.isPromotion("SponsoredPlaylist"))
        assertTrue(app.myspoti.spotify.isPromotion("EmbeddedAdVisual"))
        assertFalse(app.myspoti.spotify.isPromotion("HomeGenericSectionData"))
        assertFalse(app.myspoti.spotify.isPromotion("PlaylistResponseWrapper"))
        assertFalse(app.myspoti.spotify.isPromotion("AlbumResponseWrapper"))
        assertFalse(app.myspoti.spotify.isPromotion("Audiobook"))
    }

    @Test
    fun `base62 ids convert to metadata gids`() {
        assertTrue(app.myspoti.spotify.base62ToHex("55vPnuXfuzXNW75JpuSczF") == "a734c1d4e4d84c4093c32d5bce9797a3")
    }

    @Test
    fun `bridge script is bundled`() {
        assertTrue(BridgeScript.source.contains("window.Myspoti"))
    }
}
