package com.bksd.sample.composeapp

import android.content.Context
import com.bksd.state.appStateDataStore
import com.bksd.state.appStateStore
import com.bksd.store.db.roomDatabaseBuilder
import kotlinx.coroutines.CoroutineScope

fun sampleDependencies(
    context: Context,
    scope: CoroutineScope,
): SampleDependencies {
    val stateDataStore = appStateDataStore(context)
    return SampleDependencies(
        productsDatabase = roomDatabaseBuilder(context, "products.db", ProductsDatabaseConstructor::initialize).build(),
        stateDataStore = stateDataStore,
        stateStore = appStateStore(stateDataStore, scope),
    )
}
