package com.core.storage.preference

import kotlinx.coroutines.flow.Flow

interface Preference {
    fun <T> getValueFlow(key: PreferencesKey<T>, defaultValue: T): Flow<T>
    fun <T> getValueBlocking(key: PreferencesKey<T>, defaultValue: T): T
    suspend fun <T> setValue(key: PreferencesKey<T>, value: T)
}
