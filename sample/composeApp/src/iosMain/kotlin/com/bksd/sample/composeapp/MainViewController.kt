package com.bksd.sample.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import com.bksd.monetization.appStore
import com.bksd.notifications.installNotificationHandling
import com.bksd.notifications.notifier
import com.bksd.state.appStateStore
import com.bksd.store.db.databasePath
import com.bksd.store.db.roomDatabaseBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import platform.UIKit.UIViewController

private val dependencies: SampleDependencies by lazy {
    val built = SampleDependencies(
        productsDatabase =
            roomDatabaseBuilder(databasePath("products.db"), ProductsDatabaseConstructor::initialize).build(),
        stateStore = appStateStore(CoroutineScope(SupervisorJob() + Dispatchers.Default)),
        notifier = notifier(),
        platformStore = appStore(),
    )
    installNotificationHandling(built::handleDeepLink)
    built
}

fun MainViewController(): UIViewController = ComposeUIViewController { App(dependencies) }

fun handleDeepLink(uri: String) {
    dependencies.handleDeepLink(uri)
}
