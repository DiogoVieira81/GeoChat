package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.repository.DirectMessageRepository
import pt.ipp.estg.chatgrupo5.repository.MessageRepository
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.repository.UserRepository
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper
import pt.ipp.estg.chatgrupo5.ui.components.maps.LocationUpdatesWithPermisions
import pt.ipp.estg.chatgrupo5.ui.components.maps.MapBoxComponent
import pt.ipp.estg.chatgrupo5.ui.components.navigation.BottomBar
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.PlacesViewModel
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.ViewModelFactory
import java.util.UUID

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    HomeScreen(navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val ctx = LocalContext.current

    // Criar ViewModel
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

    // Observar LiveData
    val places by viewModel.places.observeAsState(emptyList())
    val categories by viewModel.categories.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        viewModel.fetchNearbyPlaces()
    }

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    // Filtra os lugares pela categoria selecionada
    val filteredPlaces = remember(places, selectedCategory) {
        if (selectedCategory.isNullOrEmpty()) places
        else places.filter { it.categoria.equals(selectedCategory, ignoreCase = true) }
    }

    Scaffold(bottomBar = {
        BottomBar(navController = navController)
    }) { contentPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            // Dropdown com as categorias
            if (categories.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory ?: stringResource(R.string.all_categories),
                        onValueChange = {},
                        readOnly = true,
                        label = { stringResource(R.string.filter_by_category) },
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

            Spacer(modifier = Modifier.height(12.dp))

            //chamada para o mapa
            LocationUpdatesWithPermisions {
                MapBoxComponent(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            // Lista de lugares
//            if (filteredPlaces.isEmpty()) {
//                Text(
//                    text = "No places found",
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(top = 20.dp),
//                    textAlign = TextAlign.Center,
//                    fontSize = 16.sp,
//                    color = Color.Gray
//                )
//            } else {
//                LazyColumn(
//                    verticalArrangement = Arrangement.spacedBy(8.dp),
//                    modifier = Modifier.weight(1f)
//                ) {
//                    itemsIndexed(filteredPlaces) { _, place ->
//                        PlaceItem(
//                            place = place,
//                            onDelete = {
//                                viewModel.deletePlace(place)
//                            },
//                            onClick = {
//                                navController.navigate(Routes.placeChat(place.place_Id))
//                            }
//                        )
//                    }
//                }
//            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.back))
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
                    contentDescription = stringResource(R.string.info),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = Color.Red
                )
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
}


//package pt.ipp.estg.chatgrupo5.ui.components.screens
//
//import androidx.compose.material3.*
//import androidx.compose.foundation.layout.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavController
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import android.util.Log
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.navigation.compose.rememberNavController
//import pt.ipp.estg.chatgrupo5.database.AppDatabase
//import pt.ipp.estg.chatgrupo5.database.Place
//import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
//import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper
//import pt.ipp.estg.chatgrupo5.ui.components.navigation.BottomBar
//import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
//import java.util.UUID
//
//@Preview(showBackground = true)
//@Composable
//fun HomeScreenPreview() {
//    val navController = rememberNavController()
//    HomeScreen(navController)
//}
//@Composable
//fun HomeScreen(navController: NavController) {
//    Scaffold (bottomBar = {
//        BottomBar(
//        navController = navController
//    )
//    }) { contentPadding ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(contentPadding),
//            verticalArrangement = Arrangement.Top,
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            // Título
//            Text(
//                text = "Home",
//                fontSize = 30.sp,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.primary
//            )
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            //Todos os botões com mesmo estilo e largura
//            val buttonModifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 6.dp)
//
//            Button(
//                onClick = { navController.popBackStack() },
//                modifier = buttonModifier,
//                shape = RoundedCornerShape(16.dp)
//            ) {
//                Text("Back")
//            }
//
//            Button(
//                onClick = { navController.navigate(Routes.PLACES) },
//                modifier = buttonModifier,
//                shape = RoundedCornerShape(16.dp)
//            ) {
//                Text("Places List")
//            }
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            Button(
//                onClick = {
//                    CoroutineScope(Dispatchers.IO).launch {
//                        try {
//                            val db = AppDatabase.getDatabase(
//                                navController.context
//                            )
//                            val placesDao = db.getPlaceDao()
//                            val placesApi = RetrofitHelper.getInstance().create(PlacesAPI::class.java)
//
//                            val response = placesApi.searchPlaces(
//                                category = "education",
//                                //name = "Escola Superior de Tecnologia e Gestão",
//                                filter = "circle:-8.1822796,41.3024979,20000"
//
//                            )
//
//                            if (response.isSuccessful) {
//                                val features = response.body()?.features ?: emptyList()
//                                Log.i("API_SUCCESS", "Encontrados ${features.size} lugares.")
//
//                                features.forEach { feature ->
//                                    val prop = feature.properties
//                                    val place = Place(
//                                        place_Id = prop.place_id.ifBlank {
//                                            UUID.randomUUID().toString()
//                                        },
//                                        name = prop.name ?: "Sem nome",
//                                        latitude = prop.lat,
//                                        longitude = prop.lon,
//                                        categoria = prop.categories?.firstOrNull() ?: "Desconhecida",
//                                        photoUri = null
//                                    )
//
//                                    val rowId = placesDao.insert(place)
//                                    Log.i("DB_INSERT", "Guardado lugar: ${place.name} (rowId=$rowId)")
//                                }
//
//                                withContext(Dispatchers.Main) {
//                                    Log.i("UI_UPDATE", "Lugares guardados com sucesso na BD local.")
//                                }
//                            } else {
//                                Log.e(
//                                    "API_ERROR",
//                                    "HTTP ${response.code()}: ${response.errorBody()?.string()}"
//                                )
//                            }
//                        } catch (e: Exception) {
//                            Log.e("API_EXCEPTION", "Erro: ${e.message}", e)
//                        }
//                    }
//                },
//                modifier = buttonModifier,
//                shape = RoundedCornerShape(16.dp)
//            ) {
//                Text("Search & Save")
//            }
//        }
//    }
//
//
//}
