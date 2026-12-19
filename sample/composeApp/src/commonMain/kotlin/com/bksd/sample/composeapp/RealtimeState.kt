package com.bksd.sample.composeapp

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class RealtimeState(
    val gateOpen: Boolean = false,
    val status: String = "Idle: the gate is closed",
    val connected: Boolean = false,
    val canRetry: Boolean = false,
    val canSend: Boolean = false,
    val notice: String? = null,
    val frames: ImmutableList<String> = persistentListOf(),
)
