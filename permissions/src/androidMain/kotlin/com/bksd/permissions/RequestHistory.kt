package com.bksd.permissions

import android.content.Context

internal class RequestHistory(
    context: Context,
) {
    private val preferences = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun wasRequested(manifestName: String): Boolean = preferences.getBoolean(manifestName, false)

    fun markRequested(manifestName: String) {
        preferences.edit().putBoolean(manifestName, true).apply()
    }

    private companion object {
        const val FILE_NAME = "bksd_permissions"
    }
}
