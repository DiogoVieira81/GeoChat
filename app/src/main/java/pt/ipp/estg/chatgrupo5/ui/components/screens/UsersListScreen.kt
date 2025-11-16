package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.auth.UserSession
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.repository.DirectMessageRepository
import pt.ipp.estg.chatgrupo5.repository.MessageRepository
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.repository.UserRepository
import pt.ipp.estg.chatgrupo5.ui.components.navigation.BottomBar
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.UserViewModel
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.ViewModelFactory
import pt.ipp.estg.chatgrupo5.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersListScreen(navController: NavController) {
    val ctx = LocalContext.current
    val currentUserId = UserSession.currentUserId

    val db = AppDatabase.getDatabase(ctx)
    val viewModel: UserViewModel = viewModel(
        factory = ViewModelFactory(
            UserRepository(db.getUserDao()),
            PlaceRepository(db.getPlaceDao(), ctx),
            MessageRepository(db.getMessageDao()),
            DirectMessageRepository(db.getDirectMessageDao()),
            db.getUserDao()
        )
    )

    val users by viewModel.users.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        viewModel.syncUsersFromFirebase()  //Aqui está bem???
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.user_list)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            if (users.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = stringResource(R.string.no_users_found))
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(users.filter { it.user_Id != currentUserId }) { user ->
                        UserListItem(
                            user = user,
                            onClick = {
                                navController.navigate(Routes.directChat(user.user_Id, user.name))
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun UserListItem(
    user: User,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = user.bio,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Users List Screen - With Data")
@Composable
fun UsersListScreenPreview() {
    // 1. Mock de dados com a estrutura correta da classe User
    val mockUsers = listOf(        User(user_Id = "1", name = "Alice", bio = "Designer and coffee enthusiast"),
        User(user_Id = "2", name = "Bob", bio = "Mobile developer living in Porto"),
        User(user_Id = "3", name = "Carla", bio = "Loves hiking and exploring new places")
    )

    // 2. Mock do NavController
    val navController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Users") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->

        // 3. Recriação da UI interna com dados mock
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(mockUsers) { user ->
                    UserListItem(
                        user = user,
                        onClick = { /* Ação de clique vazia para a preview */ }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Users List Screen - No Data")
@Composable
fun UsersListScreenEmptyPreview() {
    val navController = rememberNavController()

    Scaffold(
        topBar = {TopAppBar(
            title = { Text("Users") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Simula o estado de lista vazia
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No users found")
            }
        }
    }
}

