package com.bksd.state

import kotlinx.serialization.Serializable

/** The app theme choice. Auto follows the platform setting. */
@Serializable
public enum class ThemeMode { Auto, Light, Dark }
