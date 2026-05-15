package dev.johnoreilly.confetti.utils

import com.apollographql.apollo.ApolloClient

actual fun ApolloClient.registerApolloDebugServer(conference: String) {}

actual fun ApolloClient.unregisterApolloDebugServer() {}