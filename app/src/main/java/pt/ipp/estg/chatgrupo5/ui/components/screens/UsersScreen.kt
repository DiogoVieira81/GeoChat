package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.foundation.background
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
import pt.ipp.estg.chatgrupo5.databasa.data.User
import pt.ipp.estg.chatgrupo5.ui.components.navigation.BottomBar

@Preview(showBackground = true)
@Composable
fun UsersScreenPreview() {
    val navController = rememberNavController()
    UsersScreen(navController = navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(navController: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    val users = remember { mutableStateListOf<User>() }
    val categories = remember { mutableStateListOf<String>() }

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    //Carrega os dados da base de dados Room
    LaunchedEffect(Unit) {
        scope.launch {
            val db = AppDatabase.getDatabase(ctx)
            val dao = db.getUserDao()

            val usersDb = dao.getUsers()
            users.clear()
            users.addAll(usersDb)
        }
    }

    //Filtra os lugares pela categoria selecionada
    val filteredUsers = remember(users, selectedCategory) {
        if (selectedCategory.isNullOrEmpty()) users
        else users.filter { it.user_Id.equals(selectedCategory, ignoreCase = true) }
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
                text = "User List",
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

            //Lista de lugares
            if (filteredUsers.isEmpty()) {
                Text(
                    text = "No users found",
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
                    itemsIndexed(filteredUsers) { _, user ->
                        UserItem(
                            user = user,
                            onDelete = {
                                scope.launch {
                                    val db = AppDatabase.getDatabase(ctx)
                                    val dao = db.getUserDao()
                                    val deleted = dao.delete(user)
                                    if (deleted > 0) {
                                        // Atualiza lista e categorias diretamente do Room
//                                    val updatedUsers = dao.getUsers()
//                                    val updatedCategories = dao.getDistinctCategories()
//
//                                    users.clear()
//                                    users.addAll(updatedUsers)
//
//                                    categories.clear()
//                                    categories.addAll(updatedCategories)
                                    }
                                }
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
fun UserItem(user: User, onDelete: () -> Unit) {
    var showDetails by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = user.name, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
//            Text(
//                text = user.categoria,
//                fontSize = 14.sp,
//                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
//            )
        }
        IconButton(onClick = { showDetails = true }) {
            Icon(Icons.Default.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
        }
    }

    if (showDetails) {
        PersonDetailsDialog(user) { showDetails = false }
    }
}

@Composable
fun PersonDetailsDialog(user: User, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = user.name) },
        text = {
            Column {
                Text("Latitude: ${user.name}")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        }
    )
}
