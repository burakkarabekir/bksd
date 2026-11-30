package com.bksd.sample.composeapp

import android.content.Context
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
    )
