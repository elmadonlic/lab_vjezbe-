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

data class Settings(
    val sort: SortOrder = SortOrder.NAME,
    val lastSync: Long? = null
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private val sortKey = stringPreferencesKey("sort")
    private val lastSyncKey = longPreferencesKey("last_sync")

    val settings: Flow<Settings> = dataStore.data.map { prefs ->
        val sortName = prefs[sortKey] ?: SortOrder.NAME.name
        val sortOrder = runCatching { SortOrder.valueOf(sortName) }.getOrDefault(SortOrder.NAME)
        val lastSync = prefs[lastSyncKey]
        Settings(sort = sortOrder, lastSync = lastSync)
    }

    suspend fun setSort(sort: SortOrder) {
        dataStore.edit { prefs ->
            prefs[sortKey] = sort.name
        }
    }

    suspend fun setLastSync(time: Long) {
        dataStore.edit { prefs ->
            prefs[lastSyncKey] = time
        }
    }
}