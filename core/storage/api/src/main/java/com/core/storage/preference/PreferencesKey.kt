package com.core.storage.preference

sealed class PreferencesKey<K> private constructor(val name: String) {

    class BooleanKey(name: String) : PreferencesKey<Boolean>(name)

    class IntKey(name: String) : PreferencesKey<Int>(name)

    class LongKey(name: String) : PreferencesKey<Long>(name)

    class FloatKey(name: String) : PreferencesKey<Float>(name)

    class DoubleKey(name: String) : PreferencesKey<Double>(name)

    class StringKey(name: String) : PreferencesKey<String>(name)

    class StringSetKey(name: String) : PreferencesKey<Set<String>>(name)
}
