package com.bksd.foundation

import assertk.assertThat
import assertk.assertions.isSameInstanceAs
import kotlin.test.Test

private data object BridgedFault : Fault

class FaultExceptionTest {
    @Test
    fun `wrapping preserves the fault value`() {
        val thrown =
            try {
                throw FaultException(BridgedFault)
            } catch (expected: FaultException) {
                expected
            }
        assertThat(thrown.fault).isSameInstanceAs(BridgedFault)
    }
}
