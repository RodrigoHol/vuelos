package com.example.vuelos.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vuelos.data.Airport
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.vuelos.ui.FlightViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        placeholder = { Text("Busca un aeropuerto (ej. MAD, London)") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                }
            }
        },
        shape = RoundedCornerShape(30.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.LightGray,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        singleLine = true
    )
}

@Composable
fun AirportSuggestionItem(
    airport: Airport,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = airport.iataCode,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(50.dp)
        )
        Text(
            text = airport.name,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun FlightCard(
    departureCode: String,
    departureName: String,
    destinationCode: String,
    destinationName: String,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Columna con los datos del vuelo
            Column(modifier = Modifier.weight(1f)) {
                Text("SALIDA", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = departureCode, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = departureName, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("LLEGADA", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = destinationCode, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = destinationName, style = MaterialTheme.typography.bodySmall)
                }
            }

            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorito",
                    tint = if (isFavorite) Color.Red else Color.Gray
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    viewModel: FlightViewModel
) {
    // Observamos los estados desde el ViewModel
    val query by viewModel.currentQuery.collectAsState()
    val searchResults by viewModel.airportSearchResults.collectAsState()
    val selectedAirport by viewModel.selectedAirport.collectAsState()
    val allAirports by viewModel.allAirports.collectAsState()
    // En un proyecto real, cruzaríamos esta lista para saber si el corazón está relleno o no
    val favorites by viewModel.favoriteFlights.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // 1. La Barra de Búsqueda siempre arriba
        FlightSearchBar(
            query = query,
            onQueryChange = { viewModel.updateQuery(it) },
            onClear = { viewModel.clearSelection() }
        )

        // 2. Lógica de qué mostrar debajo de la barra
        if (selectedAirport != null) {
            // MOSTRAR VUELOS DESDE EL AEROPUERTO SELECCIONADO
            Text(
                text = "Vuelos desde ${selectedAirport!!.iataCode}",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
            )

            LazyColumn {
                // Filtramos para no mostrar un vuelo hacia el mismo aeropuerto de salida
                val destinations = allAirports.filter { it.id != selectedAirport!!.id }

                items(destinations) { destination ->
                    // Verificamos si ya está en favoritos
                    val isFav = favorites.any {
                        it.departureCode == selectedAirport!!.iataCode &&
                                it.destinationCode == destination.iataCode
                    }

                    FlightCard(
                        departureCode = selectedAirport!!.iataCode,
                        departureName = selectedAirport!!.name,
                        destinationCode = destination.iataCode,
                        destinationName = destination.name,
                        isFavorite = isFav,
                        onFavoriteClick = {
                            if (isFav) {
                                // Buscar el favorito exacto y borrarlo
                                val favToDelete = favorites.first {
                                    it.departureCode == selectedAirport!!.iataCode &&
                                            it.destinationCode == destination.iataCode
                                }
                                viewModel.removeFavorite(favToDelete)
                            } else {
                                viewModel.addFavorite(selectedAirport!!.iataCode, destination.iataCode)
                            }
                        }
                    )
                }
            }
        } else if (query.isNotBlank()) {
            // MOSTRAR SUGERENCIAS DE AUTOCOMPLETADO
            LazyColumn {
                items(searchResults) { airport ->
                    AirportSuggestionItem(
                        airport = airport,
                        onClick = { viewModel.onAirportSelected(airport) }
                    )
                }
            }
        } else {
            // BARRA VACÍA: Aquí iría la lista de "Favoritos" por defecto (si la quieres fusionada)
            // O un mensaje de bienvenida.
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Ingresa un destino para comenzar",
                    color = Color.Gray
                )
            }
        }
    }
}