package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import pt.ipp.estg.chatgrupo5.ui.components.utils.AndroidIntegration
import pt.ipp.estg.chatgrupo5.utils.Contact
import pt.ipp.estg.chatgrupo5.utils.ContactsHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(navController: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var contacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var hasPermission by remember { mutableStateOf(ContactsHelper.hasContactsPermission(ctx)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            scope.launch {
                contacts = ContactsHelper.getContacts(ctx)
            }
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            contacts = ContactsHelper.getContacts(ctx)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contacts") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->

        if (!hasPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Contacts permission required")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                }) {
                    Text("Grant Permission")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(contacts) { contact ->
                    ContactItem(
                        contact = contact,
                        onCallClick = {
                            contact.phoneNumber?.let {
                                AndroidIntegration.makePhoneCall(ctx, it)
                            }
                        },
                        onSmsClick = {
                            contact.phoneNumber?.let {
                                AndroidIntegration.sendSMS(ctx, it)
                            }
                        },
                        onChatClick = {
                            navController.navigate(Routes.directChat(contact.id))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ContactItem(
    contact: Contact,
    onCallClick: () -> Unit,
    onSmsClick: () -> Unit,
    onChatClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    text = contact.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                contact.phoneNumber?.let {
                    Text(
                        text = it,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // Botão de chamada
            IconButton(onClick = onCallClick) {
                Icon(Icons.Default.Call, contentDescription = "Call")
            }

            // Botão de SMS
            IconButton(onClick = onSmsClick) {
                Icon(Icons.Default.MailOutline, contentDescription = "SMS")
            }

            // Botão de chat in-app
            IconButton(onClick = onChatClick) {
                Icon(
                    Icons.Default.MailOutline,
                    contentDescription = "Chat",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Contacts Screen - With Data")
@Composable
fun ContactsScreenWithDataPreview() {
    //1. Mock de dados para a lista de contactos
    val mockContacts = listOf(
        Contact(id = "1", name = "Ana Silva", phoneNumber = "912345678"),
        Contact(id = "2", name = "Bruno Costa", phoneNumber = "934567890"),
        Contact(
            id = "3",
            name = "Carlos Martins",
            phoneNumber = null
        ), // Simula um contacto sem número
        Contact(id = "4", name = "Diana Reis", phoneNumber = "965678901")
    )

    // 2. Recriação da UI com dados mock, simulando que a permissão foi concedida
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contacts") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mockContacts) { contact ->
                ContactItem(
                    contact = contact,
                    onCallClick = { /* Ações vazias na preview */ },
                    onSmsClick = { /* Ações vazias na preview */ },
                    onChatClick = { /* Ações vazias na preview */ }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Contacts Screen - No Permission")
@Composable
fun ContactsScreenNoPermissionPreview() {
    // 1. Recriação da UI simulando que a permissão NÃO foi concedida
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contacts") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Contacts permission required")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* Ação vazia na preview */ }) {
                Text("Grant Permission")
            }
        }
    }
}
