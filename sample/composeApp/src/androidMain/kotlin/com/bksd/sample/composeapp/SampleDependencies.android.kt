package com.bksd.sample.composeapp

import android.content.Context
import com.bksd.store.db.roomDatabaseBuilder

fun sampleDependencies(context: Context): SampleDependencies =
    SampleDependencies(
        productsDatabase =
            roomDatabaseBuilder(context, "products.db", ProductsDatabaseConstructor::initialize).build(),
    )
