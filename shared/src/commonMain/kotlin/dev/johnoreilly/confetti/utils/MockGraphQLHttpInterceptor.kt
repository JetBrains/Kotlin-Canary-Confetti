package dev.johnoreilly.confetti.utils

import com.apollographql.apollo.api.http.HttpMethod
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpInterceptor
import com.apollographql.apollo.network.http.HttpInterceptorChain
import confetti.shared.generated.resources.Res
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okio.Buffer

/**
 * Serves pre-recorded, real GraphQL responses so that UI tests are not affected by a slow or
 * unavailable backend. The fixtures are verbatim captures of `https://confetti-app.dev/graphql`,
 * so all UI-relevant data (session titles, tags, ...) is identical to production.
 *
 * The response is matched purely by GraphQL operation name and is served for **every**
 * conference — i.e. opening any conference returns the same mocked data. This keeps the app
 * fully functional offline regardless of which conference the test navigates to. (The
 * normalized cache is per-conference, so serving the same payload into different conferences is
 * fine.)
 *
 * The interceptor sits below the normalized cache, so a mocked `GetConferenceData` response is
 * normalized into the cache and a subsequent `GetSession` read can resolve from it as well.
 *
 * Any operation without a fixture (mutations, speaker/venue screens we didn't record, ...) falls
 * through to the real network via [HttpInterceptorChain.proceed].
 */
internal class MockGraphQLHttpInterceptor : HttpInterceptor {

    override suspend fun intercept(
        request: HttpRequest,
        chain: HttpInterceptorChain,
    ): HttpResponse {
        val operationName = request.operationName()
        val fixturePath = FIXTURES[operationName]
            ?: return chain.proceed(request)

        val bytes = runCatching { Res.readBytes(fixturePath) }.getOrNull()
            ?: return chain.proceed(request)

        return HttpResponse.Builder(statusCode = 200)
            .body(Buffer().write(bytes))
            .addHeader("content-type", "application/json")
            .build()
    }

    /**
     * Extracts the operation name from an outgoing GraphQL request. Apollo sends the initial (APQ)
     * hashed query as a GET with query params and the full-document fallback as a POST with a JSON
     * body, so both are handled.
     */
    private fun HttpRequest.operationName(): String? = when (method) {
        HttpMethod.Post, HttpMethod.Query -> {
            val body = body ?: return null
            val text = Buffer().also { body.writeTo(it) }.readUtf8()
            runCatching { lenientJson.parseToJsonElement(text).jsonObject }
                .getOrNull()
                ?.get("operationName")
                ?.jsonPrimitive
                ?.contentOrNull
        }

        HttpMethod.Get -> url.queryParam("operationName")
    }

    private companion object {
        const val MOCK_DIR = "files/mock"

        /** GraphQL operation name -> fixture path. Same payload for all conferences. */
        val FIXTURES = mapOf(
            "GetConferences" to "$MOCK_DIR/GetConferences.json",
            "GetConferenceData" to "$MOCK_DIR/GetConferenceData.json",
            "GetSession" to "$MOCK_DIR/GetSession.json",
            "GetBookmarks" to "$MOCK_DIR/GetBookmarks.json",
        )

        val lenientJson = Json { ignoreUnknownKeys = true; isLenient = true }
    }
}

/** Returns the percent-decoded value of the query [name] in this URL, or null. */
private fun String.queryParam(name: String): String? {
    val query = substringAfter('?', missingDelimiterValue = "")
    if (query.isEmpty()) return null
    return query.split('&')
        .map { it.split('=', limit = 2) }
        .firstOrNull { it.size == 2 && it[0] == name }
        ?.get(1)
        ?.percentDecode()
}

/** Minimal, multiplatform percent-decoding for application/x-www-form-urlencoded values. */
private fun String.percentDecode(): String {
    val out = Buffer()
    var i = 0
    while (i < length) {
        val c = this[i]
        when {
            c == '%' && i + 2 < length -> {
                val byte = substring(i + 1, i + 3).toIntOrNull(radix = 16)
                if (byte != null) {
                    out.writeByte(byte)
                    i += 3
                } else {
                    out.writeUtf8CodePoint(c.code)
                    i++
                }
            }

            c == '+' -> {
                out.writeByte(' '.code)
                i++
            }

            else -> {
                out.writeUtf8CodePoint(c.code)
                i++
            }
        }
    }
    return out.readUtf8()
}
