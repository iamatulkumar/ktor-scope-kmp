package com.example.ktorscope.client

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

actual fun createEngine(): HttpClientEngine = Darwin.create()