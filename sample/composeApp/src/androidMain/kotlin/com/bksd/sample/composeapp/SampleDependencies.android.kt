package com.bksd.sample.composeapp

import android.app.Activity
import android.content.Context
import com.bksd.haptics.haptics
import com.bksd.monetization.playStore
import com.bksd.notifications.NotificationChannelSpec
import com.bksd.notifications.notifier
import com.bksd.state.appStateStore
import com.bksd.store.db.roomDatabaseBuilder
import com.bksd.store.secure.secureStorage
import kotlinx.coroutines.CoroutineScope

fun sampleDependencies(
    context: Context,
    scope: CoroutineScope,
    currentActivity: () -> Activity?,
): SampleDependencies =
    SampleDependencies(
        productsDatabase = roomDatabaseBuilder(context, "products.db", ProductsDatabaseConstructor::initialize).build(),
        stateStore = appStateStore(context, scope),
        notifier =
            notifier(
                context,
                NotificationChannelSpec(id = "sample_updates", name = "Sample updates"),
                android.R.drawable.ic_dialog_info,
            ),
        platformStore = playStore(context, currentActivity),
        secureStorage = secureStorage(context, "sample_secrets"),
        haptics = haptics(context),
    )
