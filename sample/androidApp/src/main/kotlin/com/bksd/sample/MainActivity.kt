package com.bksd.sample

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.bksd.sample.composeapp.App

class MainActivity : ComponentActivity() {
    private val dependencies get() = (application as SampleApplication).dependencies

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) postDeepLink(intent)
        setContent {
            App(dependencies)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        postDeepLink(intent)
    }

    private fun postDeepLink(intent: Intent?) {
        intent?.data?.let { uri -> dependencies.handleDeepLink(uri.toString()) }
    }
}
