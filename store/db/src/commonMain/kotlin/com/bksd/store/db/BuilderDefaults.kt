package com.bksd.store.db

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bksd.foundation.coroutines.DispatcherProvider

@PublishedApi
internal fun <T : RoomDatabase> RoomDatabase.Builder<T>.withStoreDefaults(
    dispatcherProvider: DispatcherProvider,
): RoomDatabase.Builder<T> =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(dispatcherProvider.io)
