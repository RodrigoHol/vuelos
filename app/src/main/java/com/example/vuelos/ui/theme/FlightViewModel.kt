package com.example.vuelos.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.vuelos.VuelosApplication
import com.example.vuelos.data.Airport
import com.example.vuelos.data.Favorite
import com.example.vuelos.data.FlightRepository
import com.example.vuelos.data.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FlightViewModel(
    private val flightRepository: FlightRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _currentQuery = MutableStateFlow("")
    val currentQuery: StateFlow<String> = _currentQuery.asStateFlow()

    private val _selectedAirport = MutableStateFlow<Airport?>(null)
    val selectedAirport: StateFlow<Airport?> = _selectedAirport.asStateFlow()

    init {
        // Cargamos la búsqueda inicial una sola vez para evitar bucles
        viewModelScope.launch {
            userPreferencesRepository.searchQuery
                .take(1)
                .collect { savedQuery ->
                    _currentQuery.value = savedQuery
                }
        }

        // OPTIMIZACIÓN: Guardado automático con retraso (Debounce)
        // Esto evita el crash al borrar rápido porque solo guarda cuando dejas de escribir
        viewModelScope.launch {
            _currentQuery
                .debounce(500) // Espera 500ms de calma antes de guardar
                .distinctUntilChanged()
                .collect { query ->
                    try {
                        userPreferencesRepository.saveSearchQuery(query)
                    } catch (e: Exception) {
                        Log.e("FlightViewModel", "Error en DataStore", e)
                    }
                }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val airportSearchResults: StateFlow<List<Airport>> = _currentQuery
        .flatMapLatest { query ->
            if (query.isNotBlank()) {
                flightRepository.searchAirports(query)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAirports: StateFlow<List<Airport>> = flightRepository.getAllAirports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteFlights: StateFlow<List<Favorite>> = flightRepository.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateQuery(query: String) {
        _currentQuery.value = query
        // Si el usuario cambia el texto, escondemos los vuelos anteriores
        if (_selectedAirport.value?.iataCode != query) {
            _selectedAirport.value = null
        }
    }

    fun onAirportSelected(airport: Airport) {
        _selectedAirport.value = airport
        _currentQuery.value = airport.iataCode
    }

    fun clearSelection() {
        _selectedAirport.value = null
        _currentQuery.value = ""
    }

    fun addFavorite(departureCode: String, destinationCode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            flightRepository.insertFavorite(Favorite(0, departureCode, destinationCode))
        }
    }

    fun removeFavorite(favorite: Favorite) {
        viewModelScope.launch(Dispatchers.IO) {
            flightRepository.deleteFavorite(favorite)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as VuelosApplication)
                FlightViewModel(
                    application.container.flightRepository,
                    application.container.userPreferencesRepository
                )
            }
        }
    }
}