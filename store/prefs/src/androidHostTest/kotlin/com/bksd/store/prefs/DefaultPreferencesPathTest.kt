package com.bksd.store.prefs

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class DefaultPreferencesPathTest {
    @Test
    fun `default path is filesDir slash datastore slash name dot preferences_pb`() {
        val path = defaultPreferencesPath(filesDir = "/data/user/0/com.bksd.sample/files", name = "settings")
        assertThat(path.toString()).isEqualTo("/data/user/0/com.bksd.sample/files/datastore/settings.preferences_pb")
    }
}
