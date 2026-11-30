package com.bksd.permissions

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class PermissionStatusTest {
    @Test
    fun `android granted wins over history`() {
        assertThat(androidStatus(granted = true, requestedBefore = true, showRationale = false))
            .isEqualTo(PermissionStatus.Granted)
    }

    @Test
    fun `android never asked is requestable`() {
        assertThat(androidStatus(granted = false, requestedBefore = false, showRationale = false))
            .isEqualTo(PermissionStatus.NotGranted(canRequest = true))
    }

    @Test
    fun `android denied once with rationale is requestable`() {
        assertThat(androidStatus(granted = false, requestedBefore = true, showRationale = true))
            .isEqualTo(PermissionStatus.NotGranted(canRequest = true))
    }

    @Test
    fun `android denied for good is not requestable`() {
        assertThat(androidStatus(granted = false, requestedBefore = true, showRationale = false))
            .isEqualTo(PermissionStatus.NotGranted(canRequest = false))
    }

    @Test
    fun `ios authorizations map to statuses`() {
        val expected =
            mapOf(
                IosAuthorization.Authorized to PermissionStatus.Granted,
                IosAuthorization.Provisional to PermissionStatus.Granted,
                IosAuthorization.Ephemeral to PermissionStatus.Granted,
                IosAuthorization.NotDetermined to PermissionStatus.NotGranted(canRequest = true),
                IosAuthorization.Denied to PermissionStatus.NotGranted(canRequest = false),
                IosAuthorization.Restricted to PermissionStatus.NotGranted(canRequest = false),
            )
        expected.forEach { (authorization, status) -> assertThat(iosStatus(authorization)).isEqualTo(status) }
    }
}
