package be.ictools.smsgateway.data.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

const val DEFAULT_MERCURE_TOPIC = "sms/outgoing"

/**
 * Tokens returned by `POST /api/authentication_token`.
 *
 * The API JWT ([jwt]) authorizes the `/api/mobile/...` calls. The Mercure hub only
 * accepts its own subscriber JWT ([mercureToken], signed with the hub key and limited
 * to the `sms/outgoing` topic): the API JWT is rejected with a 401.
 */
data class AuthTokens(
    val jwt: String,
    val mercureToken: String? = null,
    val mercureUrl: String? = null,
    val mercureTopic: String? = null,
)

data class MercureSubscription(
    val url: String,
    val authorization: String,
)

@Serializable
private data class MercureBlock(
    @SerialName("token") val token: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("topic") val topic: String? = null,
)

@Serializable
private data class TokenResponse(
    @SerialName("token") val token: String,
    @SerialName("mercure") val mercure: MercureBlock? = null,
)

private val json = Json { ignoreUnknownKeys = true }

fun parseAuthTokens(body: String): AuthTokens {
    val response = json.decodeFromString<TokenResponse>(body)
    return AuthTokens(
        jwt = response.token,
        mercureToken = response.mercure?.token?.takeIf { it.isNotBlank() },
        mercureUrl = response.mercure?.url?.takeIf { it.isNotBlank() },
        mercureTopic = response.mercure?.topic?.takeIf { it.isNotBlank() },
    )
}

/**
 * Hub URL and credentials for the SSE subscription. Uses what the server sent with the
 * token; falls back to the API JWT and `<baseUrl>/.well-known/mercure` for a server that
 * does not send a `mercure` block.
 */
fun mercureSubscription(config: ServerConfig): MercureSubscription {
    val hub = config.mercureUrl?.takeIf { it.isNotBlank() }
        ?: (config.baseUrl.trimEnd('/') + "/.well-known/mercure")
    val topic = config.mercureTopic?.takeIf { it.isNotBlank() } ?: DEFAULT_MERCURE_TOPIC
    val url = hub.toHttpUrlOrNull()
        ?.newBuilder()
        ?.addQueryParameter("topic", topic)
        ?.build()
        ?.toString()
        ?: error("Invalid Mercure URL")
    val token = config.mercureToken?.takeIf { it.isNotBlank() } ?: config.jwt

    return MercureSubscription(url = url, authorization = "Bearer $token")
}
