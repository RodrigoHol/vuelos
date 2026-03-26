package com.example.vuelos.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vuelos.ui.FlightViewModel
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.FavoriteBorder

@Composable
fun FavoriteScreen(
    viewModel: FlightViewModel,
    modifier: Modifier = Modifier
) {
    // Observamos los favoritos y la lista completa de aeropuertos para el mapeo
    val favorites by viewModel.favoriteFlights.collectAsState()
    val allAirports by viewModel.allAirports.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Mis Rutas Favoritas",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )

        if (favorites.isEmpty()) {
            // Estado vacío: Satisfacción visual
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aún no tienes rutas guardadas.",
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn {
                items(favorites) { favorite ->
                    // Buscamos la información de los aeropuertos basándonos en los códigos IATA
                    val departureAirport = allAirports.find { it.iataCode == favorite.departureCode }
                    val destinationAirport = allAirports.find { it.iataCode == favorite.destinationCode }

                    // Reutilizamos la FlightCard que ya tiene el estilo moderno
                    FlightCard(
                        departureCode = favorite.departureCode,
                        departureName = departureAirport?.name ?: "Cargando...",
                        destinationCode = favorite.destinationCode,
                        destinationName = destinationAirport?.name ?: "Cargando...",
                        isFavorite = true, // Siempre es true en esta pantalla
                        onFavoriteClick = { viewModel.removeFavorite(favorite) }
                    )
                }
            }
        }
    }
}
@Composable
fun EmptyFavoritesMessage() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.LightGray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Tus rutas favoritas aparecerán aquí",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
    }
}