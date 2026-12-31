package io.github.glw907.semaphone.phone

import android.content.SharedPreferences
import android.content.SharedPreferences.OnSharedPreferenceChangeListener

/** The part of Android's [SharedPreferences] that keeps whole numbers. The rest isn't written. */
class TestPreferences : SharedPreferences {
    private val numbers = mutableMapOf<String, Int>()
    val listeners = mutableSetOf<OnSharedPreferenceChangeListener>()

    override fun getInt(key: String, defValue: Int): Int = numbers[key] ?: defValue

    override fun contains(key: String): Boolean = key in numbers

    override fun getAll(): Map<String, *> = numbers.toMap()

    override fun edit(): SharedPreferences.Editor = Editor()

    override fun registerOnSharedPreferenceChangeListener(
        listener: OnSharedPreferenceChangeListener
    ) {
        listeners += listener
    }

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: OnSharedPreferenceChangeListener
    ) {
        listeners -= listener
    }

    override fun getString(key: String, defValue: String?): String? = TODO()

    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? = TODO()

    override fun getLong(key: String, defValue: Long): Long = TODO()

    override fun getFloat(key: String, defValue: Float): Float = TODO()

    override fun getBoolean(key: String, defValue: Boolean): Boolean = TODO()

    /** Holds each change until it is applied, as Android does. */
    private inner class Editor : SharedPreferences.Editor {
        private val changes = mutableMapOf<String, Int>()

        override fun putInt(key: String, value: Int) = apply { changes[key] = value }

        override fun apply() {
            numbers += changes
            for (key in changes.keys) {
                listeners.forEach { it.onSharedPreferenceChanged(this@TestPreferences, key) }
            }
        }

        override fun commit(): Boolean = TODO()

        override fun putString(key: String, value: String?) = TODO()

        override fun putStringSet(key: String, values: Set<String>?) = TODO()

        override fun putLong(key: String, value: Long) = TODO()

        override fun putFloat(key: String, value: Float) = TODO()

        override fun putBoolean(key: String, value: Boolean) = TODO()

        override fun remove(key: String) = TODO()

        override fun clear() = TODO()
    }
}
