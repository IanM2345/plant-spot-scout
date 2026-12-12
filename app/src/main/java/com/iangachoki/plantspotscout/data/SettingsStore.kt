package com.iangachoki.plantspotscout.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

/** Settings are a few flat key-value flags, so DataStore. Room holds the app's data (spots, plants, readings). */
class SettingsStore(context: Context) {
    private val store = context.applicationContext.dataStore
    private val demoKey = booleanPreferencesKey("demo_mode")

    val demoMode: Flow<Boolean> = store.data.map { it[demoKey] ?: false }

    suspend fun setDemoMode(enabled: Boolean) {
        store.edit { it[demoKey] = enabled }
    }

    /** Back to the defaults. */
    suspend fun reset() {
        store.edit { it.clear() }
    }
}
