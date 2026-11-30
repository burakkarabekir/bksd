package com.bksd.permissions.testing

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.bksd.permissions.Permission
import com.bksd.permissions.PermissionStatus
import kotlin.test.Test

class FakePermissionStateTest {
    @Test
    fun `records requests and applies the configured result`() {
        val fake = FakePermissionState(Permission.Camera, resultOfRequest = PermissionStatus.Granted)

        fake.request()
        fake.openSettings()

        assertThat(fake.requestCount).isEqualTo(1)
        assertThat(fake.settingsOpenCount).isEqualTo(1)
        assertThat(fake.status).isEqualTo(PermissionStatus.Granted)
    }
}
