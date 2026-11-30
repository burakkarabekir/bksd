package com.bksd.navigation

import androidx.compose.runtime.Immutable

/** A main-root tab: its stable [id] and the [root] route its back stack starts from. */
@Immutable
public data class Tab(
    public val id: String,
    public val root: Route,
)
