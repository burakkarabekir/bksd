package com.bksd.network

import io.ktor.client.engine.HttpClientEngineFactory

internal expect fun httpClientEngineFactory(): HttpClientEngineFactory<*>
