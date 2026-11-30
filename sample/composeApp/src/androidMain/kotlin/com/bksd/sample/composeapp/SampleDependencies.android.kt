package com.bksd.sample.composeapp

import android.content.Context
import com.bksd.notifications.NotificationChannelSpec
import com.bksd.notifications.notifier
import com.bksd.state.appStateStore
import com.bksd.store.db.roomDatabaseBuilder
import kotlinx.coroutines.CoroutineScope

fun sampleDependencies(
    context: Context,
    scope: CoroutineScope,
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
    )
