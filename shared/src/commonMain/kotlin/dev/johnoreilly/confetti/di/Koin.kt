@file:OptIn(ExperimentalSettingsApi::class)

package dev.johnoreilly.confetti.di

import com.apollographql.cache.normalized.api.NormalizedCacheFactory
import com.russhwolf.settings.ExperimentalSettingsApi
import dev.johnoreilly.confetti.ApolloClientCache
import dev.johnoreilly.confetti.AppSettings
import dev.johnoreilly.confetti.ConfettiRepository
import dev.johnoreilly.confetti.ui.components.ConferenceComponents
import dev.johnoreilly.confetti.ui.components.NativeComponents
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

expect fun platformModule(): Module

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        modules(commonModule())
        appDeclaration()
    }

// called by iOS client
fun initKoin() = initKoin {}

fun commonModule() = module {
    includes(platformModule())

    // Enabled on all platforms so UI tests get deterministic data regardless of backend
    // availability. Safe to leave on: the interceptor only serves recorded responses for a
    // known set of operations and otherwise falls through to the real network. Flip to
    // `MockNetworkConfig(enabled = false)` (or gate per platform) to always hit the server.
    single { MockNetworkConfig(enabled = true) }

    singleOf(::ConfettiRepository)
    singleOf(::AppSettings)
    singleOf(::ApolloClientCache)

    // What the app draws its conference components with: Confetti's own, unless a platform's
    // module overrides it.
    single<ConferenceComponents> { NativeComponents() }
}

/**
 * Toggles serving of pre-recorded GraphQL responses (see
 * [dev.johnoreilly.confetti.utils.MockGraphQLHttpInterceptor]) instead of hitting the
 * live backend. Used to keep UI tests deterministic when the server is slow/unavailable.
 */
data class MockNetworkConfig(val enabled: Boolean = false)

expect fun getNormalizedCacheFactory(conference: String, uid: String?): NormalizedCacheFactory
