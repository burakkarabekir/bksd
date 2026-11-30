package com.bksd.sample.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import com.bksd.store.db.databasePath
import com.bksd.store.db.roomDatabaseBuilder
import platform.UIKit.UIViewController

private val dependencies: SampleDependencies by lazy {
    SampleDependencies(
        productsDatabase =
            roomDatabaseBuilder(databasePath("products.db"), ProductsDatabaseConstructor::initialize).build(),
    )
}

fun MainViewController(): UIViewController = ComposeUIViewController { App(dependencies) }
