package com.bksd.sample

import android.app.Application
import com.bksd.sample.composeapp.SampleDependencies
import com.bksd.sample.composeapp.sampleDependencies
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SampleApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val dependencies: SampleDependencies by lazy { sampleDependencies(this, appScope) }
}
