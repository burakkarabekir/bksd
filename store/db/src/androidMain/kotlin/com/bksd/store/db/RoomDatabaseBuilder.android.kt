package com.bksd.store.db

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.bksd.foundation.coroutines.DispatcherProvider

public actual inline fun <reified T : RoomDatabase> roomDatabaseBuilder(
    path: String,
    noinline factory: () -> T,
    dispatcherProvider: DispatcherProvider,
): RoomDatabase.Builder<T> =
    Room.databaseBuilder<T>(name = path, factory = factory).withStoreDefaults(dispatcherProvider)

/** Creates a preconfigured Room builder for the app database file [name] in the app's database directory. */
public inline fun <reified T : RoomDatabase> roomDatabaseBuilder(
    context: Context,
    name: String,
    noinline factory: () -> T,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): RoomDatabase.Builder<T> =
    roomDatabaseBuilder(
        path = context.applicationContext.getDatabasePath(name).absolutePath,
        factory = factory,
        dispatcherProvider = dispatcherProvider,
    )
