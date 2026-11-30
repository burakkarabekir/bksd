package com.bksd.navigation

import kotlinx.coroutines.channels.Channel

/**
 * Where platform entry points post deep links (Android intents, iOS URLs, notification
 * taps), from any thread and before any navigator exists; [rememberNavigator] applies them.
 */
public class DeepLinkInbox {
    private val links = Channel<String>(Channel.UNLIMITED)

    /** Queues [uri] for the navigator. */
    public fun post(uri: String) {
        links.trySend(uri)
    }

    internal suspend fun consume(handle: (String) -> Unit) {
        for (uri in links) handle(uri)
    }
}
