# OkHttp optional platform integrations
-dontwarn okhttp3.internal.graal.**
-dontwarn okhttp3.internal.platform.BouncyCastlePlatform
-dontwarn okhttp3.internal.platform.BouncyCastlePlatform$*
-dontwarn okhttp3.internal.platform.ConscryptPlatform
-dontwarn okhttp3.internal.platform.ConscryptPlatform$*
-dontwarn okhttp3.internal.platform.OpenJSSEPlatform
-dontwarn okhttp3.internal.platform.OpenJSSEPlatform$*
-dontwarn okhttp3.internal.sse.RealEventSource
-dontwarn okhttp3.internal.sse.ServerSentEventReader$Companion
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.openjsse.**
-dontwarn org.graalvm.**
-dontwarn com.oracle.svm.core.annotate.**

# Ktor optional dependencies
-dontwarn io.ktor.network.sockets.SocketBase$*

# Keep all ServiceLoader-registered implementations
-keep class * implements kotlinx.coroutines.CoroutineExceptionHandler { *; }
-keep class * implements kotlinx.coroutines.internal.MainDispatcherFactory { *; }
-keep class kotlinx.coroutines.JobSupport { *; }
-keep class * implements com.arkivanov.decompose.mainthread.MainThreadChecker { *; }

# Coil3
-keep class * implements coil3.fetch.FetcherFactory { *; }
-keep class * implements coil3.decode.DecoderFactory { *; }
-keep class * implements coil3.intercept.Interceptor { *; }
-keep class * implements coil3.ImageLoader.Factory { *; }
-keep class coil3.** { *; }
-dontwarn coil3.**

# Ktor
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**

# kotlinx.io
-keep class kotlinx.io.** { *; }
-dontwarn kotlinx.io.**

# OkHttp
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**

# Apollo
-keep class com.apollographql.** { *; }
-dontwarn com.apollographql.**

# SQLite
-keep class org.sqlite.** { *; }
-dontwarn org.sqlite.**
-keep class * implements java.sql.Driver { *; }

# SQLDelight
-keep class app.cash.sqldelight.** { *; }
-dontwarn app.cash.sqldelight.**

# Koog
-dontwarn io.opentelemetry.**
-dontwarn com.google.auto.value.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.osgi.**

# kotlin-logging
-dontwarn ch.qos.logback.**

# Apache
-dontwarn com.aayushatharva.brotli4j.**
-dontwarn com.github.luben.zstd.**
-dontwarn org.apache.commons.compress.**

-dontwarn java.lang.invoke.MethodHandle
-dontwarn androidx.compose.ui.window.LocalWindowKt
