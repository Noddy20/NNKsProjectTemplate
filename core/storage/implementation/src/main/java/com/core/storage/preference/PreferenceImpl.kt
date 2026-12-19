package com.core.storage.preference

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.core.logger.Logger
import com.core.multithreading.coroutines.DispatchersProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.io.IOException

internal class PreferenceImpl(
    private val dataStore: DataStore<Preferences>,
    private val dispatchersProvider: DispatchersProvider
) : Preference {

    override fun <T> getValueFlow(
        key: PreferencesKey<T>,
        defaultValue: T
    ): Flow<T> {
        return dataStore.data.catch { exception ->
            Logger.e("getValueFlow", exception)
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            val dataStoreKey = getDataStorePreferencesKey(key)
            Logger.d("getValueFlow -> ${preferences[dataStoreKey]} $defaultValue")
            preferences[dataStoreKey] ?: defaultValue
        }.flowOn(dispatchersProvider.io)
    }

    override fun <T> getValueBlocking(
        key: PreferencesKey<T>,
        defaultValue: T
    ): T {
        return runBlocking {
            getValueFlow(key, defaultValue).first()
        }
    }

    override suspend fun <T> setValue(
        key: PreferencesKey<T>,
        value: T
    ) {
        dataStore.edit { preferences ->
            val dataStoreKey = getDataStorePreferencesKey(key)
            preferences[dataStoreKey] = value
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getDataStorePreferencesKey(key: PreferencesKey<T>): Preferences.Key<T> {
        return when(key) {
            is PreferencesKey.BooleanKey -> booleanPreferencesKey(key.name) as Preferences.Key<T>
            is PreferencesKey.IntKey -> intPreferencesKey(key.name) as Preferences.Key<T>
            is PreferencesKey.LongKey -> longPreferencesKey(key.name) as Preferences.Key<T>
            is PreferencesKey.FloatKey -> floatPreferencesKey(key.name) as Preferences.Key<T>
            is PreferencesKey.DoubleKey -> doublePreferencesKey(key.name) as Preferences.Key<T>
            is PreferencesKey.StringKey -> stringPreferencesKey(key.name) as Preferences.Key<T>
            is PreferencesKey.StringSetKey -> stringSetPreferencesKey(key.name) as Preferences.Key<T>
        }
    }
}
