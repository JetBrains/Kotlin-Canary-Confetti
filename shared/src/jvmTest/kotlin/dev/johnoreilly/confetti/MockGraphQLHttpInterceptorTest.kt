package dev.johnoreilly.confetti

import com.apollographql.apollo.api.http.HttpBody
import com.apollographql.apollo.api.http.HttpMethod
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpInterceptorChain
import dev.johnoreilly.confetti.utils.MockGraphQLHttpInterceptor
import kotlinx.coroutines.runBlocking
import okio.BufferedSink
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class RecordingChain : HttpInterceptorChain {
    var proceeded = false
    override suspend fun proceed(request: HttpRequest): HttpResponse {
        proceeded = true
        return HttpResponse.Builder(statusCode = 599).build()
    }
}

private fun jsonBody(text: String) = object : HttpBody {
    override val contentType = "application/json"
    override val contentLength = text.encodeToByteArray().size.toLong()
    override fun writeTo(bufferedSink: BufferedSink) {
        bufferedSink.writeUtf8(text)
    }
}

class MockGraphQLHttpInterceptorTest {

    @Test
    fun getConferences_viaApqGet_isServedFromFixture() = runBlocking {
        val url = "https://confetti-app.dev/graphql?operationName=GetConferences" +
                "&variables=%7B%7D" +
                "&extensions=%7B%22persistedQuery%22%3A%7B%22version%22%3A1%2C%22sha256Hash%22%3A%22abc%22%7D%7D"
        val chain = RecordingChain()

        val response = MockGraphQLHttpInterceptor()
            .intercept(HttpRequest.Builder(HttpMethod.Get, url).build(), chain)

        assertFalse(chain.proceeded, "GetConferences should be served from fixture, not the network")
        assertEquals(200, response.statusCode)
        assertTrue(response.body!!.readUtf8().contains("androidmakers2025"))
    }

    @Test
    fun conferenceData_viaPost_isServedFromFixture() = runBlocking {
        val body = jsonBody("""{"operationName":"GetConferenceData","variables":{"first":1000}}""")
        val chain = RecordingChain()

        val response = MockGraphQLHttpInterceptor().intercept(
            HttpRequest.Builder(HttpMethod.Post, "https://confetti-app.dev/graphql").body(body).build(),
            chain,
        )

        assertFalse(chain.proceeded)
        assertEquals(200, response.statusCode)
        assertTrue(response.body!!.readUtf8().contains("Kotlin and Compose Multiplatform patterns for iOS interop"))
    }

    @Test
    fun getSession_servedForAnyId() = runBlocking {
        // Any session id returns the same recorded session (conference-agnostic mock).
        val body = jsonBody("""{"operationName":"GetSession","variables":{"id":"does-not-matter"}}""")
        val chain = RecordingChain()

        val response = MockGraphQLHttpInterceptor().intercept(
            HttpRequest.Builder(HttpMethod.Post, "https://confetti-app.dev/graphql").body(body).build(),
            chain,
        )

        assertFalse(chain.proceeded)
        assertTrue(response.body!!.readUtf8().contains("864450"))
    }

    @Test
    fun unknownOperation_fallsThroughToNetwork() = runBlocking {
        val chain = RecordingChain()

        MockGraphQLHttpInterceptor().intercept(
            HttpRequest.Builder(HttpMethod.Get, "https://confetti-app.dev/graphql?operationName=SomethingElse").build(),
            chain,
        )

        assertTrue(chain.proceeded, "Unknown operations must fall through to the real network")
    }
}
