package be.ictools.smsgateway

import be.ictools.smsgateway.data.api.MessageStatusRequest
import be.ictools.smsgateway.data.api.RemoteMessageDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

/** Payloads as the Chapitre Neuf backend (MobileSmsController) actually sends and reads them. */
class ServerContractTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun readsOutgoingMessageAsSentByServer() {
        val remote = json.decodeFromString<RemoteMessageDto>(
            """
            {
              "id": "01M6YB5B0G9A1YYTHV2JRESEVZ",
              "phoneNumber": "+32470000000",
              "body": "Bonjour",
              "createdAt": "2026-11-08T20:46:28+01:00"
            }
            """.trimIndent(),
        )

        assertEquals("01M6YB5B0G9A1YYTHV2JRESEVZ", remote.ulid)
        assertEquals("+32470000000", remote.phoneNumber)
        assertEquals("Bonjour", remote.body)
        assertEquals("outgoing", remote.direction)
    }

    @Test
    fun stillReadsUlidKey() {
        val remote = json.decodeFromString<RemoteMessageDto>(
            """{"ulid": "01ABC", "phoneNumber": "+32470000000", "body": "x", "direction": "outgoing"}""",
        )

        assertEquals("01ABC", remote.ulid)
    }

    @Test
    fun statusUpdateCarriesTimestampReadByServer() {
        val encoded = json.parseToJsonElement(
            json.encodeToString(
                MessageStatusRequest.serializer(),
                MessageStatusRequest(status = "sent", timestamp = "2026-11-08T19:46:30Z"),
            ),
        ).jsonObject

        assertEquals("sent", encoded["status"]?.jsonPrimitive?.content)
        assertEquals("2026-11-08T19:46:30Z", encoded["timestamp"]?.jsonPrimitive?.content)
    }
}
