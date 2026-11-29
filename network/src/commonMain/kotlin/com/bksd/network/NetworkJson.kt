package com.bksd.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal val networkJson: Json =
    Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
    }

@Serializable
internal class ErrorBody(
    val code: String? = null,
)
