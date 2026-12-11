package ba.untz.attendance1

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class SortOrder { NAME, INDEX }

data class Settings(val sort: SortOrder = SortOrder.NAME, val lastSync: Long? = null)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    private val sortKey = stringPreferencesKey("sort_order")
    private val lastSyncKey = longPreferencesKey("last_sync")

    val settings: Flow<Settings> = dataStore.data.map { preferences ->
        Settings(
            sort = preferences[sortKey]?.let { runCatching { SortOrder.valueOf(it) }.getOrNull() } ?: SortOrder.NAME,
            lastSync = preferences[lastSyncKey]
        )
    }

    suspend fun setSort(sort: SortOrder) {
        dataStore.edit { it[sortKey] = sort.name }
    }

    suspend fun setLastSync(timestamp: Long) {
        dataStore.edit { it[lastSyncKey] = timestamp }
    }
}

// PREDICT: (a) After choosing Index and reopening the app, Index remains selected. (b) After clearing storage and opening offline, sorting defaults to Name, the label is "Never synced", and the list is empty. (c) Device Explorer shows the database at /data/data/ba.untz.attendancel/databases/attendance.db and DataStore at /data/data/ba.untz.attendancel/files/datastore/settings.preferences_pb.
