package com.bksd.sample.composeapp

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class RealtimeState(
    val url: String,
    val gateOpen: Boolean = false,
    val status: String = "Idle: the gate is closed",
    val connected: Boolean = false,
    val canRetry: Boolean = false,
    val draft: String = "",
    val notice: String? = null,
    val frames: ImmutableList<String> = persistentListOf(),
)
