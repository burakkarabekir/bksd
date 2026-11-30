package com.bksd.navigation

import androidx.navigation3.runtime.deeplink.BackStackMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import androidx.navigation3.runtime.deeplink.withBackStack
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.serializer
import kotlin.reflect.KClass

/** Every route the app navigates to, with their serializers and deep-link patterns. */
public class RouteRegistry internal constructor(
    internal val serializersModule: SerializersModule,
    private val matchers: List<BackStackMatcher<Route, Route>>,
) {
    internal fun match(uri: String): List<Route>? {
        val request = DeepLinkRequest(uri = DeepLinkUri(uri))
        return matchers
            .mapNotNull { matcher -> matcher.match(request) }
            .maxWithOrNull { first, second -> first.compareTo(second) }
            ?.backStack
            ?.takeIf { it.isNotEmpty() }
    }
}

/** Builds a [RouteRegistry]; features contribute `RouteRegistryBuilder` extension functions. */
public fun routeRegistry(build: RouteRegistryBuilder.() -> Unit): RouteRegistry =
    RouteRegistryBuilder().apply(build).build()

/** Registers routes for a [RouteRegistry]. */
public class RouteRegistryBuilder internal constructor() {
    private val subclasses = mutableListOf<PolymorphicModuleBuilder<Route>.() -> Unit>()
    private val matchers = mutableListOf<BackStackMatcher<Route, Route>>()

    /**
     * Registers route [R]. Each of [deepLinkPatterns] (e.g. `bksd://product/{id}`, where
     * placeholders fill [R]'s properties by name) opens [backStack] of the matched route.
     */
    public inline fun <reified R : Route> route(
        vararg deepLinkPatterns: String,
        noinline backStack: (R) -> List<Route> = { listOf(it) },
    ) {
        register(R::class, serializer<R>(), deepLinkPatterns.asList(), backStack)
    }

    @PublishedApi
    internal fun <R : Route> register(
        kClass: KClass<R>,
        serializer: KSerializer<R>,
        patterns: List<String>,
        backStack: (R) -> List<Route>,
    ) {
        subclasses += { subclass(kClass, serializer) }
        patterns.forEach { pattern ->
            matchers += UriDeepLinkMatcher(DeepLinkUri(pattern), serializer).withBackStack { backStack(it.key) }
        }
    }

    internal fun build(): RouteRegistry =
        RouteRegistry(
            serializersModule = SerializersModule { polymorphic(Route::class) { subclasses.forEach { it() } } },
            matchers = matchers.toList(),
        )
}
