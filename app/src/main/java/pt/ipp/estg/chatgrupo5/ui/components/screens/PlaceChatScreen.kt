package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes

@Composable
fun PlaceChatScreenPreview() {
    val navController = rememberNavController()
    PlaceChatScreen(navController)
}
@Composable
fun PlaceChatScreen(navController: NavController){
    var expanded by remember { mutableStateOf(false) } // controla menu

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top row com título e botão de menu
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Título destacado
            Text(
                text = "CHAT DO LUGAR",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            // Botão de 3 pontinhos (overflow menu)
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Leaderboard") },
                        onClick = {
                            expanded = false
                            navController.navigate(Routes.LEADERBOARD) // ou a rota da leaderboard
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("User List") },
                        onClick = {
                            expanded = false
                            navController.navigate(Routes.MEMBERS) // ou a rota da userlist
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Conteúdo do chat
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Enviar mensagens")
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Ver mensagens anteriores")
            Spacer(modifier = Modifier.height(24.dp))

            // Botão para voltar à página anterior
            Button(onClick = {
                navController.popBackStack()
            }) {
                Text(text = "Back")
            }
        }
    }
}
