package com.core.networkclient.clientfactory

import kotlinx.serialization.json.Json

val json by lazy { Json { ignoreUnknownKeys = true } }

interface NetworkClientFactory {
    fun <T> create(clientService: Class<T>): T
}
