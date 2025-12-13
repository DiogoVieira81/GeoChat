package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.auth.UserSession
import pt.ipp.estg.chatgrupo5.database.DirectMessage
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.DirectChatViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Tela de chat direto entre dois utilizadores usando LiveData (conforme pedido pelo professor).
 * Usa Firebase Firestore para sincronização em tempo real.
 *
 * @param navController Navegação
 * @param userId ID do contacto com quem estamos a conversar
 * @param contactName Nome do contacto (para mostrar no topo)
 */
@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectChatScreen(
    navController: NavController,
    userId: String,
    contactName: String = "Contact"
) {
    val ctx = LocalContext.current
    val currentUserId = UserSession.currentUserId

    // Estado local do input de texto
    var messageText by remember { mutableStateOf("") }

    // ViewModel para gerir mensagens
    val viewModel: DirectChatViewModel = viewModel()

    // ✅ USAR LiveData com observeAsState() (conforme pedido pelo professor)
    val messages by viewModel.getConversation(currentUserId, userId).observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    // Lista de scroll para auto-scroll quando chega nova mensagem
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Auto-scroll para o fundo quando chegam novas mensagens
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    // Mostrar Snackbar com erro, se houver
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorMessage) {
        errorMessage?.let { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Short
            )
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(contactName)
                    }
                },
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
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { contentPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .imePadding()
        ) {
            // ✅ LISTA DE MENSAGENS
            if (messages.isEmpty()) {
                // Estado vazio - primeira mensagem
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Nenhuma mensagem ainda.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "Envia a primeira mensagem! 👋",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.messageId }) { message ->
                        DirectMessageItem(
                            message = message,
                            isOwnMessage = message.senderId == currentUserId,
                            onLongPress = {
                                // Opcional: adicionar menu de contexto para apagar, copiar, etc.
                            }
                        )
                    }
                }
            }

            // ✅ INPUT DE MENSAGEM
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                tonalElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 🆕 Botão de localização
                    IconButton(
                        onClick = {
                            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(ctx)
                            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                location?.let {
                                    val locationMessage = DirectMessage(
                                        senderId = currentUserId,
                                        receiverId = userId,
                                        text = "📍 Localização",
                                        date = System.currentTimeMillis(),
                                        latitude = it.latitude,
                                        longitude = it.longitude
                                    )
                                    viewModel.sendMessage(locationMessage)
                                }
                            }
                        },
                        enabled = !isLoading
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Enviar localização",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        placeholder = { Text("Escrever mensagem...") },
                        shape = MaterialTheme.shapes.large,
                        maxLines = 4,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (messageText.isNotBlank() && !isLoading) {
                                        val newMessage = DirectMessage(
                                            senderId = currentUserId,
                                            receiverId = userId,
                                            text = messageText.trim(),
                                            date = System.currentTimeMillis()
                                        )
                                        viewModel.sendMessage(newMessage)
                                        messageText = ""
                                    }
                                },
                                enabled = messageText.isNotBlank() && !isLoading
                            ) {
                                Icon(
                                    Icons.Default.Send,
                                    contentDescription = stringResource(R.string.send),
                                    tint = if (messageText.isNotBlank())
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Item individual de mensagem.
 * Mostra o texto, hora e alinhamento diferente para mensagens enviadas vs recebidas.
 */
@Composable
fun DirectMessageItem(
    message: DirectMessage,
    isOwnMessage: Boolean,
    onLongPress: () -> Unit = {}
) {
    val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeString = dateFormat.format(Date(message.date))

    // 🆕 Verificar se é mensagem de localização
    val isLocationMessage = message.latitude != null && message.longitude != null

    // 🆕 Estado para mostrar/esconder mapa
    var showMap by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isOwnMessage) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .then(
                    if (isLocationMessage) {
                        Modifier.clickable {
                            showMap = true
                        }
                    } else Modifier
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (isOwnMessage) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // 🆕 Mostrar localização se existir
                if (isLocationMessage) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Localização",
                            tint = if (isOwnMessage) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isOwnMessage) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = "Lat: ${String.format("%.6f", message.latitude)}\nLng: ${String.format("%.6f", message.longitude)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOwnMessage) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                }
                            )
                        }
                    }
                } else {
                    // Texto da mensagem normal
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isOwnMessage) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Hora + indicador de "lido"
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOwnMessage) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        }
                    )

                    // ✅ Indicador de "lido" (dois checks azuis)
                    if (isOwnMessage && message.isRead) {
                        Text(
                            text = "✓✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (isOwnMessage) {
                        Text(
                            text = "✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }

    // 🆕 Diálogo com mapa
    if (showMap && isLocationMessage) {
        LocationMapDialog(
            latitude = message.latitude!!,
            longitude = message.longitude!!,
            onDismiss = { showMap = false }
        )
    }
}

// 🆕 Diálogo que mostra o mapa
@OptIn(MapboxExperimental::class)
@Composable
fun LocationMapDialog(
    latitude: Double,
    longitude: Double,
    onDismiss: () -> Unit
) {
    val markerIcon = rememberIconImage(resourceId = R.drawable.red_marker)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        },
        title = { Text("📍 Localização") },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                MapboxMap(
                    mapViewportState = rememberMapViewportState {
                        setCameraOptions {
                            zoom(15.0)
                            center(Point.fromLngLat(longitude, latitude))
                        }
                    }
                ) {
                    PointAnnotation(
                        point = Point.fromLngLat(longitude, latitude)
                    ) {
                        iconImage = markerIcon
                    }
                }
            }
        }
    )
}