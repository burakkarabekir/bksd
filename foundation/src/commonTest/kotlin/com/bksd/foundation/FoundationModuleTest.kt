package com.bksd.foundation

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class FoundationModuleTest {
    @Test
    fun moduleNameIsFoundation() {
        assertThat(FoundationModule.NAME).isEqualTo("foundation")
    }
}
