package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.map
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.AppDatabase
import pt.ipp.estg.chatgrupo5.databasa.data.Message
import java.text.SimpleDateFormat
import java.util.*

@Preview(showBackground = true)
@Composable
fun CreateMessageScreenPreview() {
    val navController = rememberNavController()
    CreateMessageScreen(navController)
}

@Composable
fun CreateMessageScreen(navController: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<Message>() }

    // Carregar mensagens da BD
    LaunchedEffect(Unit) {
        scope.launch {
            val db = AppDatabase.getDatabase(ctx)
            val messagesDb = db.getMessageDao().getAllMessages()
            messages.clear()
            messages.addAll(messagesDb)
        }
    }

    Column(Modifier.fillMaxWidth()) {
        InsertMessage(modifier = Modifier.fillMaxWidth()) { messages.add(it) }
        DisplayListMessage(
            messages = messages,
            onMessageDeleted = { messages.remove(it) },
            modifier = Modifier.fillMaxWidth()
        )
    }
    Button(onClick = {
        navController.popBackStack() // Volta para a tela anterior
    }) {
        Text(text = "Back")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertMessage(
    modifier: Modifier = Modifier,
    onMessageInserted: (message: Message) -> Unit
) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    var placeId by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }

    val users = remember { mutableStateListOf<Pair<String, String>>() }
    val places = remember { mutableStateListOf<Pair<String, String>>() }

    var expandedUsers by remember { mutableStateOf(false) }
    var expandedPlaces by remember { mutableStateOf(false) }

    // 🔹 Carrega dados usando suspend functions
    LaunchedEffect(Unit) {
        scope.launch {
            val db = AppDatabase.getDatabase(ctx)
            val userList = db.getUserDao().getUsersList()
            val placeList = db.getPlaceDao().getPlacesList()

            users.clear()
            places.clear()

            users.addAll(userList.map { it.user_Id to it.name }) //problemas aqui
            places.addAll(placeList.map { it.place_Id to it.name })
        }
    }

    Column(modifier = modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Insert Message",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(20.dp, 10.dp)
        )

        // Dropdown para selecionar Place
        ExposedDropdownMenuBox(
            expanded = expandedPlaces,
            onExpandedChange = { expandedPlaces = !expandedPlaces },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 5.dp)
        ) {
            TextField(
                value = if (placeId.isNotEmpty())
                    places.find { it.first == placeId }?.second ?: ""
                else "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Place") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPlaces) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandedPlaces,
                onDismissRequest = { expandedPlaces = false }
            ) {
                places.forEach { (id, name) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            placeId = id
                            expandedPlaces = false
                        }
                    )
                }
            }
        }

        // Dropdown para selecionar User
        ExposedDropdownMenuBox(
            expanded = expandedUsers,
            onExpandedChange = { expandedUsers = !expandedUsers },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 5.dp)
        ) {
            TextField(
                value = if (userId.isNotEmpty())
                    users.find { it.first == userId }?.second ?: ""
                else "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Select User") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedUsers) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandedUsers,
                onDismissRequest = { expandedUsers = false }
            ) {
                users.forEach { (id, name) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            userId = id
                            expandedUsers = false
                        }
                    )
                }
            }
        }

        // Campo texto da mensagem
        TextField(
            value = text,
            label = { Text("Message Text") },
            onValueChange = { text = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 5.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        // Botão Adicionar
        Button(
            shape = RoundedCornerShape(30.dp),
            onClick = {
                scope.launch {
                    if (placeId.isNotBlank() && userId.isNotBlank() && text.isNotBlank()) {
                        val messageToInsert = Message(
                            messageId = 0,
                            placeId = placeId,
                            userId = userId,
                            text = text,
                            date = System.currentTimeMillis() // 🔹 Melhor usar System.currentTimeMillis()
                        )

                        val db = AppDatabase.getDatabase(ctx)
                        val newId = db.getMessageDao().insertMessage(messageToInsert)
                        if (newId > 0) {
                            onMessageInserted(messageToInsert.copy(messageId = newId.toInt()))
                            placeId = ""
                            userId = ""
                            text = ""
                        }
                    }
                }
            },
            modifier = Modifier.padding(20.dp, 5.dp)
        ) {
            Text("Add")
        }
    }
}



@Composable
fun DisplayMessage(message: Message, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var userName by remember { mutableStateOf("") }
    var placeName by remember { mutableStateOf("") }

    LaunchedEffect(message.userId, message.placeId) {
        scope.launch {
            val db = AppDatabase.getDatabase(ctx)
            userName = db.getUserDao().getOneUser(message.userId)?.name ?: "Unknown User"
            placeName = db.getPlaceDao().getOnePlace(message.placeId)?.name ?: "Unknown Place"
        }
    }

    val sdf = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    Column(modifier = modifier.padding(8.dp)) {
        Text("Message ID: ${message.messageId}")
        Text("Place: $placeName")
        Text("User: $userName")
        Text("Text: ${message.text}")
        Text("Date: ${sdf.format(Date(message.date))}")
    }
}


@Composable
fun DisplayListMessageItem(
    message: Message,
    onMessageDeleted: (message: Message) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var openDetailsDialog by remember { mutableStateOf(false) }

    Column {
        Row(modifier = modifier.padding(5.dp, 5.dp)) {
            DisplayMessage(message = message, modifier = Modifier.weight(2f))
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = { openDetailsDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Details")
                }
                IconButton(onClick = {
                    scope.launch {
                        val db = AppDatabase.getDatabase(ctx)
                        val deletedRows = db.getMessageDao().deleteMessage(message)
                        if (deletedRows > 0) {
                            onMessageDeleted(message)
                        }
                    }
                }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                }
            }
        }
        Divider(thickness = 1.dp)
    }

    if (openDetailsDialog) {
        MessageDetailsDialog(message) { openDetailsDialog = false }
    }
}

@Composable
fun MessageDetailsDialog(message: Message, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            DisplayMessage(message = message, modifier = Modifier.padding(20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(onClick = { onDismiss() }, modifier = Modifier.padding(8.dp)) {
                Text("Ok", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun DisplayListMessage(
    messages: List<Message>,
    onMessageDeleted: (message: Message) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            "Messages List",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(5.dp, 20.dp)
        )
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(items = messages, key = { it.messageId }) { msg ->
                DisplayListMessageItem(msg, { onMessageDeleted(it) }, Modifier.fillMaxWidth())
            }
        }
    }
}
