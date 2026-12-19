package com.core.ktx.androidktx.bundle

import android.os.Bundle
import android.os.Parcelable
import androidx.core.os.BundleCompat
import androidx.lifecycle.SavedStateHandle
import com.core.logger.Logger
import com.core.networkclient.clientfactory.json
import java.io.Serializable
import kotlinx.serialization.encodeToString

inline fun <reified T : Parcelable> Bundle.getParcelableCompat(key: String): T? =
    BundleCompat.getParcelable(this, key, T::class.java)

inline fun <reified T : Serializable> Bundle.getSerializableCompat(key: String): T? =
    BundleCompat.getSerializable(this, key, T::class.java)

inline fun <reified T : Any?> Bundle.putJsonSerializable(key: String, value: T) {
    putString(key, json.encodeToString(value))
}

inline fun <reified T : Any?> Bundle.getJsonSerializable(key: String): T? {
    val jsonString = getString(key)
    return jsonString?.let {
        try {
            json.decodeFromString(it)
        } catch (e: Exception) {
            Logger.e(e)
            null
        }
    }
}

inline fun <reified T : Any> SavedStateHandle.setSerializable(key: String, value: T) {
    set(key, json.encodeToString(value))
}

inline fun <reified T : Any> SavedStateHandle.getSerializable(key: String): T? {
    val jsonString = get<String>(key)
    return jsonString?.let {
        try {
            json.decodeFromString(it)
        } catch (e: Exception) {
            Logger.e(e)
            null
        }
    }
}
