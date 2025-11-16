package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.Place
import pt.ipp.estg.chatgrupo5.databasa.data.AppDatabase

@Preview(showBackground = true)
@Composable
fun PlaceScreenPreview() {
    val navController = rememberNavController()
    CreatePlaceScreen(navController)
}
@Composable
fun CreatePlaceScreen(navController: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val places = remember { mutableStateListOf<Place>() }

    LaunchedEffect(true) {
        scope.launch {
            val db = AppDatabase.getDatabase(ctx)
            val placesDb = db.getPlaceDao().getPlacesList() // 🔹 Usa getPlacesList() em vez de getPlaces()
            places.clear()
            places.addAll(placesDb)
        }
    }

    Column(Modifier.fillMaxWidth()) {
        InsertPlace(modifier = Modifier.fillMaxWidth()) {
            places.add(it)
        }
        DisplayListPlace(
            places = places,
            onPlaceDeleted = { places.remove(it) },
            modifier = Modifier.fillMaxWidth()
        )
    }

    Button(onClick = {
        navController.popBackStack()
    }) {
        Text(text = "Back")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertPlace(modifier: Modifier = Modifier, onPlaceInserted: (place: Place) -> Unit) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var latitudeText by remember { mutableStateOf("") }
    var longitudeText by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var photoUriText by remember { mutableStateOf("") }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Insert Place",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = modifier.padding(20.dp, 10.dp)
        )

        TextField(
            value = id,
            label = { Text("Id") },
            onValueChange = { id = it },
            modifier = modifier.padding(20.dp, 5.dp)
        )

        TextField(
            value = name,
            label = { Text("Name") },
            onValueChange = { name = it },
            modifier = modifier.padding(20.dp, 5.dp)
        )

        TextField(
            value = latitudeText,
            onValueChange = { latitudeText = it },
            label = { Text("Latitude") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = modifier.padding(20.dp, 5.dp)
        )

        TextField(
            value = longitudeText,
            onValueChange = { longitudeText = it },
            label = { Text("Longitude") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = modifier.padding(20.dp, 5.dp)
        )
        TextField(
            value = categoria,
            label = { Text("Categoria") },
            onValueChange = { categoria = it },
            modifier = modifier.padding(20.dp, 5.dp)
        )
        TextField(
            value = photoUriText,
            label = { Text("Photo Uri") },
            onValueChange = { photoUriText = it },
            modifier = modifier.padding(20.dp, 5.dp)
        )

        Button(
            shape = RoundedCornerShape(30.dp),
            onClick = {
                scope.launch {
                    val place = Place(
                        place_Id = id,
                        name = name,
                        latitude = latitudeText.toDoubleOrNull() ?: 0.0,
                        longitude = longitudeText.toDoubleOrNull() ?: 0.0,
                        categoria = categoria,
                        photoUri = if (photoUriText.isNotBlank()) Uri.parse(photoUriText) else null
                    )

                    val db = AppDatabase.getDatabase(ctx)
                    val id = db.getPlaceDao().insert(place)
                    if (id > 0) {
                        onPlaceInserted(place)
                    }
                }
            }
        ) {
            Text("Add")
        }
    }
}

@Composable
fun DisplayPlace(place: Place, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text("Name: ${place.name}")
        Text("Latitude: ${place.latitude}")
        Text("Longitude: ${place.longitude}")
        Text("Categoria: ${place.categoria}")
        Text("PhotoUri: ${place.photoUri}")
    }
}

@Composable
fun DisplayListPlaceItem(place: Place, onPlaceDeleted: (place: Place) -> Unit, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var openDetailsDialog by remember { mutableStateOf(false) }

    Column {
        Row(modifier = modifier.padding(5.dp, 5.dp)) {
            DisplayPlace(place = place, modifier = Modifier.weight(2f))
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = { openDetailsDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Detalhes")
                }
                IconButton(onClick = {
                    scope.launch {
                        val db = AppDatabase.getDatabase(ctx)
                        val deletedRows = db.getPlaceDao().delete(place)
                        if (deletedRows > 0) {
                            onPlaceDeleted(place)
                        }
                    }
                }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                }
            }
        }
        HorizontalDivider(thickness = 2.dp, color = Color.Black)
    }

    if (openDetailsDialog) {
        DetailsDialog(place) { openDetailsDialog = false }
    }
}

@Composable
fun DetailsDialog(place: Place, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            DisplayPlace(place = place, modifier = Modifier.padding(20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(onClick = { onDismiss() }, modifier = Modifier.padding(8.dp)) {
                Text("Ok", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun DisplayListPlace(places: List<Place>, onPlaceDeleted: (place: Place) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            "Place List",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = modifier.padding(5.dp, 20.dp)
        )
        LazyColumn(modifier = modifier) {
            items(places) {
                DisplayListPlaceItem(it, { onPlaceDeleted(it) }, modifier)
            }
        }
    }

}
