package com.bksd.sample.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import com.bksd.state.appStateDataStore
import com.bksd.state.appStateStore
import com.bksd.store.db.databasePath
import com.bksd.store.db.roomDatabaseBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import platform.UIKit.UIViewController

private val dependencies: SampleDependencies by lazy {
    val stateDataStore = appStateDataStore()
    SampleDependencies(
        productsDatabase =
            roomDatabaseBuilder(databasePath("products.db"), ProductsDatabaseConstructor::initialize).build(),
        stateDataStore = stateDataStore,
        stateStore = appStateStore(stateDataStore, CoroutineScope(SupervisorJob() + Dispatchers.Default)),
    )
}

fun MainViewController(): UIViewController = ComposeUIViewController { App(dependencies) }

fun handleDeepLink(uri: String) {
    dependencies.handleDeepLink(uri)
}
