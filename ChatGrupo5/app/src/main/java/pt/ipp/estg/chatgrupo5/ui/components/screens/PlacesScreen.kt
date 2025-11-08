package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Places")
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Listar lugares")
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Filtrar categorias")
        Spacer(modifier = Modifier.height(24.dp))

        // Botão para voltar à página anterior
        Button(onClick = {
            navController.popBackStack()
        }) {
            Text(text = "Back")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botão para criar um novo Place
        Button(onClick = {
            navController.navigate(Routes.CREATEPLACE) // Navega para a tela de criar lugar
        }) {
            Text(text = "Create Place")
        }
        Button(
            onClick = {

                CoroutineScope(Dispatchers.IO).launch {
                    try{
                        val placesApi =
                            RetrofitHelper.getInstance().create(PlacesAPI::class.java)
                        val response =
                            placesApi.searchPlaces("education", "estg","proximity:41.3024979,-8.1822796")

                        if (response.code() == 200) {
                            var body = response.body()
                        }
                        else{
                            val errorBody = response.errorBody()?.string()
                            Log.e("API_ERROR", "HTTP ${response.code()}: $errorBody")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        ) {
            Text("Search")
        }



    }
}
