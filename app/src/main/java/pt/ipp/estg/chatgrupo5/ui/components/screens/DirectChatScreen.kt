package pt.ipp.estg.chatgrupo5.ui.components.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.auth.UserSession
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.DirectMessage
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.DirectChatViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectChatScreen(
    navController: NavController,
    contactId: String,
    contactName: String = "Contact"
) {
    val ctx = LocalContext.current
    val currentUserId = UserSession.currentUserId

    var messageText by remember { mutableStateOf("") }

    val db = AppDatabase.getDatabase(ctx)
    val viewModel: DirectChatViewModel = viewModel()

    val messages by viewModel.getConversation(currentUserId, contactId).observeAsState(emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(contactName) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        val newMessage = DirectMessage(
                            senderId = currentUserId,
                            receiverId = contactId,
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

            // Lista de mensagens
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    DirectMessageItem(
                        message = message,
                        isOwnMessage = message.senderId == currentUserId
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Input de mensagem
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

@Composable
fun DirectMessageItem(message: DirectMessage, isOwnMessage: Boolean) {
    val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeString = dateFormat.format(Date(message.date))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isOwnMessage) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isOwnMessage)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = message.text,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timeString,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}


// Preview com dados mockados e a estrutura correta da classe DirectMessage
@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Direct Chat Screen Preview")
@Composable
fun DirectChatScreenPreview() {
    // 1. Definição de IDs para o mock
    val currentUserId = "my_user_id"
    val contactId = "contact_user_id"

    // 2. Mock da lista de mensagens (COM A ESTRUTURA CORRETA)
    val mockMessages = listOf(
        DirectMessage(
            messageId = 1,
            senderId = contactId,
            receiverId = currentUserId,
            text = "Olá! Tudo bem?",
            date = System.currentTimeMillis() - 60000 * 5, // 5 minutos atrás
            isRead = true
        ),
        DirectMessage(
            messageId = 2,
            senderId = currentUserId,
            receiverId = contactId,
            text = "Olá! Tudo ótimo por aqui, e contigo?",
            date = System.currentTimeMillis() - 60000 * 4,
            isRead = true
        ),
        DirectMessage(
            messageId = 3,
            senderId = contactId,
            receiverId = currentUserId,
            text = "Também estou bem. Estava a pensar se querias ir ao café mais logo.",
            date = System.currentTimeMillis() - 60000 * 3,
            isRead = true
        ),
        DirectMessage(
            messageId = 4,
            senderId = currentUserId,
            receiverId = contactId,
            text = "Claro! Parece-me uma ótima ideia. 😊",
            date = System.currentTimeMillis() - 60000 * 2,
            isRead = false // Simular uma mensagem ainda não lida pelo destinatário
        )
    )

    // 3. Mock do estado do campo de texto
    var messageText by remember { mutableStateOf("") }
    val navController = rememberNavController()

    // 4. Recriação da UI com dados mock
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nome do Contacto") }, // Nome do contacto mockado
                navigationIcon = {
                    IconButton(onClick = { /* Ação de voltar para a preview */ }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Ação de enviar para a preview */ }
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send")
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

            // Lista de mensagens com dados mock
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mockMessages) { message ->
                    DirectMessageItem(
                        message = message,
                        isOwnMessage = message.senderId == currentUserId
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Input de mensagem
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

