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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.databasa.data.AppDatabase
import pt.ipp.estg.chatgrupo5.databasa.data.Place
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper
import pt.ipp.estg.chatgrupo5.ui.components.navigation.BottomBar
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import java.util.UUID

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    HomeScreen(navController)
}
@Composable
fun HomeScreen(navController: NavController) {
    Scaffold (bottomBar = {
        BottomBar(
        navController = navController
    )
    }) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título
            Text(
                text = "Home",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            //Todos os botões com mesmo estilo e largura
            val buttonModifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)

            Button(
                onClick = { navController.popBackStack() },
                modifier = buttonModifier,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Back")
            }

            Button(
                onClick = { navController.navigate(Routes.PLACES) },
                modifier = buttonModifier,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Places List")
            }

            Button(
                onClick = { navController.navigate(Routes.CREATEPLACE) },
                modifier = buttonModifier,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Create Place")
            }

            Button(
                onClick = { navController.navigate(Routes.CREATEUSER) },
                modifier = buttonModifier,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Create User")
            }

            Button(
                onClick = { navController.navigate(Routes.CREATEMESSAGE) },
                modifier = buttonModifier,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Create Message")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val db = AppDatabase.getDatabase(
                                navController.context
                            )
                            val placesDao = db.getPlaceDao()
                            val placesApi = RetrofitHelper.getInstance().create(PlacesAPI::class.java)

                            val response = placesApi.searchPlaces(
                                category = "education",
                                name = "Escola Superior de Tecnologia e Gestão",
                                bias = "proximity:-8.1822796,41.3024979"
                            )

                            if (response.isSuccessful) {
                                val features = response.body()?.features ?: emptyList()
                                Log.i("API_SUCCESS", "Encontrados ${features.size} lugares.")

                                features.forEach { feature ->
                                    val prop = feature.properties
                                    val place = Place(
                                        place_Id = prop.place_id.ifBlank {
                                            UUID.randomUUID().toString()
                                        },
                                        name = prop.name ?: "Sem nome",
                                        latitude = prop.lat,
                                        longitude = prop.lon,
                                        categoria = prop.categories?.firstOrNull() ?: "Desconhecida",
                                        photoUri = null
                                    )

                                    val rowId = placesDao.insert(place)
                                    Log.i("DB_INSERT", "Guardado lugar: ${place.name} (rowId=$rowId)")
                                }

                                withContext(Dispatchers.Main) {
                                    Log.i("UI_UPDATE", "Lugares guardados com sucesso na BD local.")
                                }
                            } else {
                                Log.e(
                                    "API_ERROR",
                                    "HTTP ${response.code()}: ${response.errorBody()?.string()}"
                                )
                            }
                        } catch (e: Exception) {
                            Log.e("API_EXCEPTION", "Erro: ${e.message}", e)
                        }
                    }
                },
                modifier = buttonModifier,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Search & Save")
            }
        }
    }


}
