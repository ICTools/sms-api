package be.ictools.smsgateway

import be.ictools.smsgateway.data.auth.AuthTokens
import be.ictools.smsgateway.data.auth.ServerConfig
import be.ictools.smsgateway.data.auth.mercureSubscription
import be.ictools.smsgateway.data.auth.parseAuthTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthTokenResponseTest {
    @Test
    fun parsesDedicatedMercureSubscriberToken() {
        val tokens = parseAuthTokens(
            """
            {
              "token": "api-jwt",
              "expires_in": 3600,
              "scope": "sms_gateway",
              "mercure": {
                "token": "mercure-jwt",
                "url": "https://hub.example.test/.well-known/mercure",
                "topic": "sms/outgoing"
              }
            }
            """.trimIndent(),
        )

        assertEquals(
            AuthTokens(
                jwt = "api-jwt",
                mercureToken = "mercure-jwt",
                mercureUrl = "https://hub.example.test/.well-known/mercure",
                mercureTopic = "sms/outgoing",
            ),
            tokens,
        )
    }

    @Test
    fun mercureBlockIsOptional() {
        val tokens = parseAuthTokens("""{"token": "api-jwt"}""")

        assertEquals("api-jwt", tokens.jwt)
        assertNull(tokens.mercureToken)
        assertNull(tokens.mercureUrl)
        assertNull(tokens.mercureTopic)
    }

    @Test
    fun subscribesWithMercureTokenUrlAndTopicFromServer() {
        val config = ServerConfig(
            baseUrl = "https://app.example.test",
            jwt = "api-jwt",
            mercureToken = "mercure-jwt",
            mercureUrl = "https://hub.example.test/.well-known/mercure",
            mercureTopic = "sms/custom",
        )

        val subscription = mercureSubscription(config)

        assertEquals("Bearer mercure-jwt", subscription.authorization)
        assertEquals(
            "https://hub.example.test/.well-known/mercure?topic=sms%2Fcustom",
            subscription.url,
        )
    }

    @Test
    fun fallsBackToApiJwtAndBaseUrlWhenServerSendsNoMercureBlock() {
        val config = ServerConfig(baseUrl = "https://app.example.test/", jwt = "api-jwt")

        val subscription = mercureSubscription(config)

        assertEquals("Bearer api-jwt", subscription.authorization)
        assertEquals(
            "https://app.example.test/.well-known/mercure?topic=sms%2Foutgoing",
            subscription.url,
        )
    }
}
