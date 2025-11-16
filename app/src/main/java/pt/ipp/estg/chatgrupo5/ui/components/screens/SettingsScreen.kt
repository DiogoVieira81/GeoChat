package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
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

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Settings Screen") // Adicione esta linha
@Composable
fun SettingsScreenPreview() {
    val navController = rememberNavController() // Mock do NavController
    // Como o SettingsScreen agora precisa do Scaffold, vamos envolvê-lo
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { contentPadding ->
        // Passamos o padding para o ecrã para que o conteúdo não fique por baixo da barra
        Box(modifier = Modifier.padding(contentPadding)) {
            SettingsScreen(navController)
        }
    }
}

