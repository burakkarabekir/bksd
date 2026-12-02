package com.bksd.sample.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import com.bksd.haptics.haptics
import com.bksd.monetization.StoreKit2Bridge
import com.bksd.monetization.appStore
import com.bksd.notifications.installNotificationHandling
import com.bksd.notifications.notifier
import com.bksd.notifications.onApnsToken
import com.bksd.notifications.registerWithApns
import com.bksd.state.appStateStore
import com.bksd.store.db.databasePath
import com.bksd.store.db.roomDatabaseBuilder
import com.bksd.store.secure.secureStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import platform.Foundation.NSData
import platform.UIKit.UIViewController

private var storeBridge: StoreKit2Bridge? = null

private val dependencies: SampleDependencies by lazy {
    val built =
        SampleDependencies(
            productsDatabase =
                roomDatabaseBuilder(databasePath("products.db"), ProductsDatabaseConstructor::initialize).build(),
            stateStore = appStateStore(CoroutineScope(SupervisorJob() + Dispatchers.Default)),
            notifier = notifier(),
            platformStore = storeBridge?.let { appStore(it) } ?: appStore(),
            secureStorage = secureStorage("sample_secrets"),
            haptics = haptics(),
        )
    installNotificationHandling(built::handleDeepLink)
    built.push.registerWithApns()
    built
}

@Suppress("ktlint:standard:function-naming")
fun MainViewController(bridge: StoreKit2Bridge): UIViewController {
    storeBridge = bridge
    return ComposeUIViewController { App(dependencies) }
}

fun handleDeepLink(uri: String) {
    dependencies.handleDeepLink(uri)
}

fun onApnsToken(deviceToken: NSData) {
    dependencies.push.onApnsToken(deviceToken)
}

fun onApnsRegistrationFailed(message: String) {
    dependencies.push.onRegistrationFailed(message)
}
