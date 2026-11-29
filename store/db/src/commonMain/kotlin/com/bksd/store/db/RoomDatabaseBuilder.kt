package com.bksd.store.db

import androidx.room3.RoomDatabase
import com.bksd.foundation.coroutines.DispatcherProvider

/**
 * Creates a Room builder for the database file at the absolute [path], preconfigured
 * with the bundled SQLite driver and queries on [dispatcherProvider]'s io dispatcher.
 * [factory] is the generated constructor, e.g. `AppDatabaseConstructor::initialize`.
 * Add migrations and callbacks, call `build()` once and hold the instance for the
 * app's lifetime. Destructive migration fallback is never enabled here.
 */
public expect inline fun <reified T : RoomDatabase> roomDatabaseBuilder(
    path: String,
    noinline factory: () -> T,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): RoomDatabase.Builder<T>
