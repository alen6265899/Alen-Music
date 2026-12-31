package app.myspoti.spotify.bridge

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Ad queue rewriting has been removed from core; only ad track classification remains. */
class AdQueueTest {
    private val sampleWithAd = """{"state_machine":{"state_machine_id":"m","tracks":[{"content_type":"AD","metadata":{"uri":"spotify:ad:123","name":"Ad"},"manifest":{}}],"states":[],"attributes":{}},"updated_state_ref":{"state_index":0,"paused":false}}"""

    @Test fun `queue ad rewriting returns null`() {
        assertNull(AdBlock.withoutAds(sampleWithAd))
        assertNull(AdBlock.adAhead(sampleWithAd))
        assertNull(AdBlock.whyKept(sampleWithAd))
    }

    @Test fun `ad tracks are still identified accurately`() {
        val ad = Json.parseToJsonElement("""{"content_type":"AD","metadata":{"uri":"spotify:ad:123"}}""").jsonObject
        val song = Json.parseToJsonElement("""{"content_type":"TRACK","metadata":{"uri":"spotify:track:123","name":"Adieu"}}""").jsonObject
        assertTrue(AdBlock.isAdTrack(ad))
        assertFalse(AdBlock.isAdTrack(song))
    }
}
