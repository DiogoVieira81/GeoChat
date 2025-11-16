package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.repository.DirectMessageRepository
import pt.ipp.estg.chatgrupo5.repository.MessageRepository
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.repository.UserRepository
import pt.ipp.estg.chatgrupo5.ui.components.navigation.BottomBar
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import pt.ipp.estg.chatgrupo5.ui.components.utils.LocationHelper
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.PlacesViewModel
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.ViewModelFactory
import pt.ipp.estg.chatgrupo5.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(navController: NavController) {
    val ctx = LocalContext.current

    val db = AppDatabase.getDatabase(ctx)
    val viewModel: PlacesViewModel = viewModel(
        factory = ViewModelFactory(
            UserRepository(db.getUserDao()),
            PlaceRepository(db.getPlaceDao(), ctx),
            MessageRepository(db.getMessageDao()),
            DirectMessageRepository(db.getDirectMessageDao()),
            db.getUserDao()
        )
    )

    val places by viewModel.places.observeAsState(emptyList())
    val categories by viewModel.categories.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false) ///problemas aqui

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(LocationHelper.hasLocationPermission(ctx)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            viewModel.fetchNearbyPlaces()
        }
    }

    // 🔹 Busca places ao carregar o screen
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.fetchNearbyPlaces()
        }
    }

    val filteredPlaces = remember(places, selectedCategory) {
        if (selectedCategory.isNullOrEmpty()) places
        else places.filter { it.categoria.equals(selectedCategory, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.places)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { viewModel.fetchNearbyPlaces() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { contentPadding ->

        if (!hasPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Location permission required")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }) {
                    Text("Grant Permission")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Dropdown de categorias
                if (categories.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory ?: stringResource(R.string.all_categories),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(text = stringResource(R.string.filter_by_category)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { stringResource(R.string.all_categories) },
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

                // 🔹 Loading indicator
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (filteredPlaces.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_data_available),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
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
                                    viewModel.deletePlace(place)
                                },
                                onClick = {
                                    navController.navigate(Routes.placeChat(place.place_Id))
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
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
            .clickable { onClick() }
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
            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = Color.Red)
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


@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Places Screen With Data")
@Composable
fun PlacesScreenPreview() {
    // Mock de dados para a lista de locais
    val mockPlaces = listOf(
        Place(
            place_Id = "1",
            name = "Café Central",
            latitude = 41.1,
            longitude = -8.6,
            categoria = "Café"
        ),
        Place(
            place_Id = "2",
            name = "Parque da Cidade",
            latitude = 41.2,
            longitude = -8.7,
            categoria = "Parque"
        ),
        Place(
            place_Id = "3",
            name = "Restaurante Saboroso",
            latitude = 41.3,
            longitude = -8.8,
            categoria = "Restaurante"
        ),
        Place(
            place_Id = "4",
            name = "Cinema Plaza",
            latitude = 41.4,
            longitude = -8.9,
            categoria = "Entretenimento"
        )
    )

    // Mock de dados para as categorias
    val mockCategories = listOf("Café", "Parque", "Restaurante", "Entretenimento")

    val navController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Places Nearby") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { /* Ação de refresh no preview */ }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            var expanded by remember { mutableStateOf(false) }
            var selectedCategory by remember { mutableStateOf<String?>(null) }

            // Dropdown de categorias (igual ao original)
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
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(text = { Text("All categories") }, onClick = { expanded = false })
                    mockCategories.forEach { category ->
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

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de locais
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(mockPlaces) { _, place ->
                    PlaceItem(
                        place = place,
                        onDelete = { /* Ação de delete no preview */ },
                        onClick = { /* Ação de click no preview */ }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Places Screen Loading")
@Composable
fun PlacesScreenLoadingPreview() {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Places Nearby") }) }
    ) { contentPadding ->
        Box(            modifier = Modifier.fillMaxSize().padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Places Screen No Permission")
@Composable
fun PlacesScreenNoPermissionPreview() {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Places Nearby") }) }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Location permission required")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* Ação de pedir permissão no preview */ }) {
                Text("Grant Permission")
            }
        }
    }
}

