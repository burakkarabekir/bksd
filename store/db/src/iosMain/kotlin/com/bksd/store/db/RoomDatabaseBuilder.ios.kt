package com.bksd.store.db

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.bksd.foundation.coroutines.DispatcherProvider

public actual inline fun <reified T : RoomDatabase> roomDatabaseBuilder(
    path: String,
    noinline factory: () -> T,
    dispatcherProvider: DispatcherProvider,
): RoomDatabase.Builder<T> =
    Room.databaseBuilder<T>(name = path, factory = factory).withStoreDefaults(dispatcherProvider)
