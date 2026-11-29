package be.ictools.smsgateway.data.api

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class RemoteMessageDto(
    // The server (GET /api/mobile/messages/{ulid}) sends the identifier as `id`.
    @SerialName("ulid") @JsonNames("id") val ulid: String,
    @SerialName("phoneNumber") val phoneNumber: String,
    @SerialName("body") val body: String,
    @SerialName("direction") val direction: String = "outgoing",
    @SerialName("createdAt") val createdAt: String? = null,
)

@Serializable
data class IncomingMessageRequest(
    @SerialName("phoneNumber") val phoneNumber: String,
    @SerialName("body") val body: String,
    @SerialName("sentAt") val sentAt: String,
    @SerialName("deviceMessageId") val deviceMessageId: Long? = null,
)

@Serializable
data class OutgoingMessageRequest(
    @SerialName("phoneNumber") val phoneNumber: String,
    @SerialName("body") val body: String,
    @SerialName("createdAt") val createdAt: String,
    @SerialName("deviceMessageId") val deviceMessageId: Long? = null,
)

@Serializable
data class MessageStatusRequest(
    @SerialName("status") val status: String,
    // Event time read by the server; sentAt / deliveredAt are kept for older backends.
    @SerialName("timestamp") val timestamp: String? = null,
    @SerialName("deviceMessageId") val deviceMessageId: Long? = null,
    @SerialName("sentAt") val sentAt: String? = null,
    @SerialName("deliveredAt") val deliveredAt: String? = null,
    @SerialName("errorMessage") val errorMessage: String? = null,
)

@Serializable
data class MercureEnvelope(
    @SerialName("ulid") val ulid: String,
)

/** Body of POST /api/mobile/heartbeat (chapitreneuf#936); every field is optional server side. */
@Serializable
data class HeartbeatRequest(
    @SerialName("batteryLevel") val batteryLevel: Int? = null,
    @SerialName("charging") val charging: Boolean? = null,
    @SerialName("network") val network: String? = null,
    @SerialName("appVersion") val appVersion: String? = null,
)
