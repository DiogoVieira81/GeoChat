package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.R.attr.onClick
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.AppDatabase
import pt.ipp.estg.chatgrupo5.databasa.data.Place
import pt.ipp.estg.chatgrupo5.ui.components.navigation.BottomBar

@Preview(showBackground = true)
@Composable
fun PlacesScreenPreview() {
    val navController = rememberNavController()
    PlacesScreen(navController)
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(navController: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    val places = remember { mutableStateListOf<Place>() }
    val categories = remember { mutableStateListOf<String>() }

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    // 🔹 Carrega os dados da base de dados Room
    LaunchedEffect(Unit) {
        scope.launch {
            val db = AppDatabase.getDatabase(ctx)
            val dao = db.getPlaceDao()

            val placesDb = dao.getPlaces()
            places.clear()
            places.addAll(placesDb)

            val categoriasUnicas = dao.getDistinctCategories()
            categories.clear()
            categories.addAll(categoriasUnicas)
        }
    }

    // 🔹 Filtra os lugares pela categoria selecionada
    val filteredPlaces = remember(places, selectedCategory) {
        if (selectedCategory.isNullOrEmpty()) places
        else places.filter { it.categoria.equals(selectedCategory, ignoreCase = true) }
    }

    Scaffold (bottomBar = {
        BottomBar(
            navController = navController
        )
    }) { contentPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            Text(
                text = "Place List",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center
            )

            // 🔹 Dropdown com as categorias da base de dados
            if (categories.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory ?: "All categories",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Filter by category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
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

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Lista de lugares
            if (filteredPlaces.isEmpty()) {
                Text(
                    text = "No places found",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp,
                    color = Color.Gray
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(filteredPlaces) { _, place ->
                        PlaceItem(
                            place = place,
                            onDelete = {
                                scope.launch {
                                    val db = AppDatabase.getDatabase(ctx)
                                    val dao = db.getPlaceDao()
                                    val deleted = dao.delete(place)
                                    if (deleted > 0) {
                                        // Atualiza lista e categorias diretamente do Room
                                        val updatedPlaces = dao.getPlaces()
                                        val updatedCategories = dao.getDistinctCategories()

                                        places.clear()
                                        places.addAll(updatedPlaces)

                                        categories.clear()
                                        categories.addAll(updatedCategories)
                                    }
                                }
                            },
                            onClick = {
                                navController.navigate("placeDetails/${place.place_Id}")
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Back")
            }
        }
    }
}

@Composable
fun PlaceItem(
    place: Place,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    var showDetails by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable { onClick() } // 🔹 Linha clicável
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = place.name,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = place.categoria,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
        IconButton(onClick = { showDetails = true }) {
            Icon(
                Icons.Default.Info,
                contentDescription = "Info",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
        }
    }

    if (showDetails) {
        PlaceDetailsDialog(place) { showDetails = false }
    }
}

@Composable
fun PlaceDetailsDialog(place: Place, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = place.name) },
        text = {
            Column {
                Text("Latitude: ${place.latitude}")
                Text("Longitude: ${place.longitude}")
                Text("Categoria: ${place.categoria}")
                Text("PhotoUri: ${place.photoUri ?: "Sem foto"}")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        }
    )
}
