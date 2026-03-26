package com.example.vuelos.data

import kotlinx.coroutines.flow.Flow

interface FlightRepository {
    fun searchAirports(query: String): Flow<List<Airport>>
    fun getAllAirports(): Flow<List<Airport>>

    fun getAllFavorites(): Flow<List<Favorite>>

    // Quitamos los retornos aquí también
    suspend fun insertFavorite(favorite: Favorite)
    suspend fun deleteFavorite(favorite: Favorite)

    fun getFavorite(departureCode: String, destinationCode: String): Flow<Favorite?>
}

class OfflineFlightRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) : FlightRepository {

    override fun searchAirports(query: String): Flow<List<Airport>> {
        return airportDao.searchAirports(query)
    }

    override fun getAllAirports(): Flow<List<Airport>> {
        return airportDao.getAllAirports()
    }

    override fun getAllFavorites(): Flow<List<Favorite>> {
        return favoriteDao.getAllFavorites()
    }

    // Quitamos la palabra "return" y llamamos a los métodos
    override suspend fun insertFavorite(favorite: Favorite) {
        favoriteDao.insertFavorite(favorite)
    }

    override suspend fun deleteFavorite(favorite: Favorite) {
        favoriteDao.deleteFavorite(favorite)
    }

    override fun getFavorite(departureCode: String, destinationCode: String): Flow<Favorite?> {
        return favoriteDao.getFavorite(departureCode, destinationCode)
    }
}