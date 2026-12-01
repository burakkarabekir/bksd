package com.bksd.store.prefs

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import assertk.assertThat
import assertk.assertions.endsWith
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSFileManager
import kotlin.test.AfterTest
import kotlin.test.Test

class IosPreferencesStoreTest {
    @AfterTest
    fun tearDown() =
        runTest {
            closePreferencesStores()
        }

    @Test
    fun `named store lives under Application Support and round trips a value`() =
        runTest {
            val key = stringPreferencesKey("probe")
            val store = preferencesStore(name = "ios-factory-test")

            store.edit { it[key] = "value" }

            assertThat(store.data.first()[key]).isEqualTo("value")
            val expectedFile = defaultDataStoreDirectory() / "ios-factory-test.preferences_pb"
            assertThat(
                expectedFile.toString(),
            ).endsWith("Application Support/datastore/ios-factory-test.preferences_pb")
            assertThat(NSFileManager.defaultManager.fileExistsAtPath(expectedFile.toString())).isTrue()
        }
}
