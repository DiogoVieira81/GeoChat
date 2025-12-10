package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import pt.ipp.estg.chatgrupo5.ui.components.maps.LocationUpdatesWithPermisions
import pt.ipp.estg.chatgrupo5.ui.components.maps.MapBoxComponent
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import pt.ipp.estg.chatgrupo5.ui.components.utils.WindowSize
import pt.ipp.estg.chatgrupo5.ui.components.utils.rememberWindowSize
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.PlacesViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(navController: NavController) {
    val viewModel: PlacesViewModel = viewModel()
    val windowSize = rememberWindowSize()

    val places by viewModel.getAllPlaces().observeAsState(emptyList())
    val categories by viewModel.getCategories().observeAsState(emptyList())

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    val filteredPlaces = remember(places, selectedCategory) {
        if (selectedCategory.isNullOrEmpty()) places
        else places.filter { it.categoria.equals(selectedCategory, ignoreCase = true) }
    }

    // MOSTRAR INDICADOR DE LAYOUT ATIVO (para debug)
    val layoutInfo = when (windowSize) {
        WindowSize.Compact -> "📱 Telemóvel"
        WindowSize.Medium -> "📱 Tablet Portrait"
        WindowSize.Expanded -> "💻 Tablet Landscape"
    }

    // Layout adaptativo: horizontal para tablets LANDSCAPE, vertical para resto
    if (windowSize == WindowSize.Expanded) {
        // ============================================================
        // LAYOUT TABLET LANDSCAPE: Painel Lateral + Mapa Grande
        // ============================================================
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // ======= PAINEL LATERAL ESQUERDO (35%) =======
            Card(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Indicador de layout
                    Text(
                        text = layoutInfo,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Filtros e Lista",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dropdown das categorias
                    if (categories.isNotEmpty()) {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                        ) {
                            OutlinedTextField(
                                value = selectedCategory ?: "Todas as categorias",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Categoria") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Todas as categorias") },
                                    onClick = {
                                        selectedCategory = null
                                        expanded = false
                                    }
                                )
                                categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category) },
                                        onClick = {
                                            selectedCategory = category
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Contador de lugares
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "📍 ${filteredPlaces.size} lugares encontrados",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Lista de lugares (scrollable)
                    Text(
                        text = "Lugares próximos:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filteredPlaces.take(10)) { place ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = {
                                    navController.navigate(route = Routes.placeChat(place.place_Id))
                                }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = place.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = place.categoria ?: "Sem categoria",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // ======= MAPA GRANDE (65%) =======
            LocationUpdatesWithPermisions {
                MapBoxComponent(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxHeight()
                        .padding(8.dp),
                    places = filteredPlaces,
                    onLocationChanged = { lat, lon -> viewModel.getPlacesAround(lat, lon) },
                    onPlaceClick = {
                        navController.navigate(route = Routes.placeChat(it.place_Id))
                    }
                )
            }
        }
    } else {
        // ============================================================
        // LAYOUT ORIGINAL (Telemóvel e Tablet Portrait)
        // ============================================================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            // Indicador de layout (para debug)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = layoutInfo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Dropdown das categorias
            if (categories.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    OutlinedTextField(
                        value = selectedCategory ?: "All categories",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Filter by category") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All categories") },
                            onClick = {
                                selectedCategory = null
                                expanded = false
                            }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mapa
            LocationUpdatesWithPermisions {
                MapBoxComponent(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(370.dp)
                        .padding(horizontal = 8.dp),
                    places = filteredPlaces,
                    onLocationChanged = { lat, lon -> viewModel.getPlacesAround(lat, lon) },
                    onPlaceClick = {
                        navController.navigate(route = Routes.placeChat(it.place_Id))
                    }
                )
            }
        }
    }
}