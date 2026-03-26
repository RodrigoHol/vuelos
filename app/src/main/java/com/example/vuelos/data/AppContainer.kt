package com.example.vuelos.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private const val USER_PREFERENCES_NAME = "flight_search_preferences"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

interface AppContainer {
    val flightRepository: FlightRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class AppDataContainer(private val context: Context) : AppContainer {

    override val flightRepository: FlightRepository by lazy {
        OfflineFlightRepository(
            AppDatabase.getDatabase(context).airportDao(),
            AppDatabase.getDatabase(context).favoriteDao()
        )
    }

    // 3. Inicializamos el repositorio pasándole el dataStore del contexto
    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }
}