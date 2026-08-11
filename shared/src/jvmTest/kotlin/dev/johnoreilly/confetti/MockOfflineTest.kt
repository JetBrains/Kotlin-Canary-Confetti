package dev.johnoreilly.confetti

import com.apollographql.apollo.ApolloClient
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.apollographql.cache.normalized.normalizedCache
import dev.johnoreilly.confetti.utils.MockGraphQLHttpInterceptor
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Reproduces the "internet disconnected" scenario: the server URL points to an unreachable
 * address, so any request that is NOT intercepted by the mock fails. This proves the mock
 * serves data fully offline for **any** conference (APQ + normalized cache + interceptor).
 */
class MockOfflineTest {

    private fun offlineClient(conference: String) = ApolloClient.Builder()
        // Unreachable address == no internet. Anything hitting the network here will fail.
        .serverUrl("http://localhost:1/graphql")
        .addHttpHeader("conference", conference)
        .normalizedCache(MemoryCacheFactory())
        .autoPersistedQueries()
        .addHttpInterceptor(MockGraphQLHttpInterceptor())
        .build()

    // Deliberately NOT androidmakers2025: proves the mock is conference-agnostic.
    private val someConference = "kotlinconf2025"

    @Test
    fun conferenceData_servedOffline_forAnyConference() = runBlocking {
        val client = offlineClient(someConference)
        val response = client.query(GetConferenceDataQuery())
            .fetchPolicy(FetchPolicy.NetworkOnly)
            .execute()

        assertNull(response.exception, "should not hit the network: ${response.exception}")
        assertNotNull(response.data, "GetConferenceData must be served from the fixture offline")
        assertEquals(91, response.data!!.sessions.nodes.size)
        client.close()
    }

    @Test
    fun bookmarks_servedOffline_forAnyConference() = runBlocking {
        val client = offlineClient(someConference)
        val response = client.query(GetBookmarksQuery())
            .fetchPolicy(FetchPolicy.NetworkOnly)
            .execute()

        assertNull(response.exception, "should not hit the network: ${response.exception}")
        assertNotNull(response.data, "GetBookmarks must be served from the fixture offline")
        client.close()
    }

    @Test
    fun session_servedOffline_forAnyConference() = runBlocking {
        val client = offlineClient(someConference)
        val response = client.query(GetSessionQuery("864450"))
            .fetchPolicy(FetchPolicy.NetworkOnly)
            .execute()

        assertNull(response.exception, "should not hit the network: ${response.exception}")
        assertNotNull(response.data?.session, "GetSession must be served from the fixture offline")
        client.close()
    }
}
