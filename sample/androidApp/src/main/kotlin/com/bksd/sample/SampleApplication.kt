package com.bksd.sample

import android.app.Application
import com.bksd.sample.composeapp.SampleDependencies
import com.bksd.sample.composeapp.sampleDependencies

class SampleApplication : Application() {
    val dependencies: SampleDependencies by lazy { sampleDependencies(this) }
}
