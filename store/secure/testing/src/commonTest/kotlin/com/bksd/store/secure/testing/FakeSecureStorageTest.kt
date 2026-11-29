package com.bksd.store.secure.testing

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.bksd.foundation.Outcome
import com.bksd.foundation.getOrNull
import com.bksd.store.secure.SecureStoreFault
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class FakeSecureStorageTest {

    private val fake = FakeSecureStorage()

    @Test
    fun `honors round trip and missing-key and remove semantics`() =
        runTest {
            assertThat(fake.get("token")).isEqualTo(Outcome.Success(null))
            assertThat(fake.remove("token")).isEqualTo(Outcome.Success(Unit))

            fake.put("token", "first")
            fake.put("token", "second")
            assertThat(fake.get("token").getOrNull()).isEqualTo("second")
            assertThat(fake.stored).isEqualTo(mapOf("token" to "second"))

            fake.remove("token")
            assertThat(fake.get("token").getOrNull()).isNull()
        }

    @Test
    fun `fails exactly the next operation with the configured fault`() =
        runTest {
            fake.failNextWith(SecureStoreFault.Unavailable)

            assertThat(fake.put("token", "secret")).isEqualTo(Outcome.Failure(SecureStoreFault.Unavailable))
            assertThat(fake.put("token", "secret")).isEqualTo(Outcome.Success(Unit))
            assertThat(fake.get("token").getOrNull()).isEqualTo("secret")
        }
}
