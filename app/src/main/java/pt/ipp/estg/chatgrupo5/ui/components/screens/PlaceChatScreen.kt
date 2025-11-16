package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.auth.UserSession
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Message
import pt.ipp.estg.chatgrupo5.repository.DirectMessageRepository
import pt.ipp.estg.chatgrupo5.repository.MessageRepository
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.repository.UserRepository
import pt.ipp.estg.chatgrupo5.ui.components.navigation.MyNavigationDrawerContent
import pt.ipp.estg.chatgrupo5.ui.components.navigation.MyTopAppBar
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import pt.ipp.estg.chatgrupo5.ui.components.navigation.prepareNavigationDrawerItems
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.PlaceChatViewModel
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*
import pt.ipp.estg.chatgrupo5.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceChatScreen(
    navController: NavController,
    placeId: String = "default_place_id"
) {
    val ctx = LocalContext.current
    val currentUserId = UserSession.currentUserId

    var expanded by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val db = AppDatabase.getDatabase(ctx)
    val viewModel: PlaceChatViewModel = viewModel(
        factory = ViewModelFactory(
            UserRepository(db.getUserDao()),
            PlaceRepository(db.getPlaceDao(), ctx),
            MessageRepository(db.getMessageDao()),
            DirectMessageRepository(db.getDirectMessageDao()),
            db.getUserDao(),
        )
    )

    val messages by viewModel.getMessagesForPlace(placeId).observeAsState(emptyList())
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MyNavigationDrawerContent(
                drawerItemList = prepareNavigationDrawerItems(),
                selectedItem = prepareNavigationDrawerItems()[0],
                updateSelected = {},
                navController = navController as NavHostController,
                drawerState = drawerState
            )
        }
    ) {
        Scaffold(
            topBar = {
                MyTopAppBar(
                    title = "Chat",
                    onNavIconClick = {
                        scope.launch {
                            drawerState.open()
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { expanded = true }) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = "Menu",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Leaderboard") },
                                    onClick = {
                                        expanded = false
                                        navController.navigate(Routes.placeLeaderboard(placeId))
                                    }
                                )
                                DropdownMenuItem(
                                    text = { stringResource(R.string.user_list) },
                                    onClick = {
                                        expanded = false
                                        navController.navigate(Routes.members(placeId))
                                    }
                                )
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            val newMessage = Message(
                                placeId = placeId,
                                userId = currentUserId,
                                text = messageText,
                                date = System.currentTimeMillis()
                            )
                            viewModel.sendMessage(newMessage)
                            messageText = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = stringResource(R.string.send))
                }
            }
        ) { contentPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .padding(horizontal = 16.dp)
                    .imePadding()
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { message ->
                        MessageItem(message)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Type a message...") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun MessageItem(message: Message) {
    val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeString = dateFormat.format(Date(message.date))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.userId,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = timeString,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = message.text, fontSize = 16.sp)
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceChatContent(
    navController: NavController,
    placeId: String,
    placeName: String,
    messages: List<Message>,
    onSendMessage: (String) -> Unit,
    onDeleteMessage: (Message) -> Unit
) {
    var messageText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(placeName) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(Routes.members(placeId))
                    }) {
                        Icon(Icons.Default.Person, stringResource(R.string.user_list))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                reverseLayout = true
            ) {
                items(messages.reversed()) { message ->
                    MessageItem(
                        message = message
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type a message...") }
                )
                IconButton(onClick = {
                    if (messageText.isNotBlank()) {
                        onSendMessage(messageText)
                        messageText = ""
                    }
                }) {
                    Icon(Icons.Default.Send, stringResource(R.string.send))
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PlaceChatContentPreview() {
    val navController = rememberNavController()

    val mockMessages = listOf(
        Message(
            messageId = 1,
            placeId = "place1",
            userId = "user1",
            text = "Olá! Alguém já foi à Torre dos Clérigos?",
            date = System.currentTimeMillis() - 3600000
        ),
        Message(
            messageId = 2,
            placeId = "place1",
            userId = "user2",
            text = "Sim! A vista é incrível!",
            date = System.currentTimeMillis() - 1800000
        ),
        Message(
            messageId = 3,
            placeId = "place1",
            userId = "user1",
            text = "Vou visitar amanhã então 😊",
            date = System.currentTimeMillis()
        )
    )

    PlaceChatContent(
        navController = navController,
        placeId = "place1",
        placeName = "Torre dos Clérigos",
        messages = mockMessages,
        onSendMessage = {},
        onDeleteMessage = {}
    )
}

