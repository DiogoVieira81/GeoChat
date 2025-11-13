package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes

@Composable
fun SettingsScreenPreview() {
    val navController = rememberNavController()
    SettingsScreen(navController)
}
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("QUIZZ_PREFS", Context.MODE_PRIVATE)


    var selectedLanguage by remember { mutableStateOf(prefs.getString("LANGUAGE", "PT") ?: "PT") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Título
        Text("Definições da aplicação", style = MaterialTheme.typography.titleLarge)


        // Seleção de Idioma
        LanguageSelector(
            selectedLanguage = selectedLanguage,
            onLanguageSelected = { lang ->
                selectedLanguage = lang
                prefs.edit().putString("LANGUAGE", lang).apply()
            }
        )
    }
}



@Composable
fun LanguageSelector(selectedLanguage: String, onLanguageSelected: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Idioma:")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("PT", "EN", "ES").forEach { lang ->
                Button(
                    onClick = { onLanguageSelected(lang) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedLanguage == lang)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(lang)
                }
            }
        }
    }
}
