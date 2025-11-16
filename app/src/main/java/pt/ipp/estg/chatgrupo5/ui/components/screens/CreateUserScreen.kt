package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.AppDatabase
import pt.ipp.estg.chatgrupo5.databasa.data.User

@Preview(showBackground = true)
@Composable
fun CreateUserScreenPreview(){
    val navController = rememberNavController()
    CreateUserScreen(navController)
}

@Composable
fun CreateUserScreen(navController: NavController) {

    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val users = remember { mutableStateListOf<User>() }

    LaunchedEffect(true) {
        scope.launch {
            val db = AppDatabase.getDatabase(ctx)
            val usersDb = db.getUserDao().getUsersList()
            usersDb?.let { users.addAll(it) }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        InsertUser(modifier = Modifier.fillMaxWidth()) { users.add(it) }
        DisplayListUser(
            users = users,
            onUserDeleted = { users.remove(it) },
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
fun InsertUser(modifier: Modifier = Modifier, onUserInserted: (user: User) -> Unit) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }


    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Insert User",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = modifier.padding(20.dp, 10.dp)
        )

        TextField(
            value = id,
            label = { Text("Id") },
            onValueChange = { id = it },
            modifier = modifier.padding(20.dp, 5.dp)
        )

        TextField(
            value = name,
            label = { Text("Name") },
            onValueChange = { name = it },
            modifier = modifier.padding(20.dp, 5.dp)
        )

        TextField(
            value = bio,
            label = { Text("Bio") },
            onValueChange = { bio = it },
            modifier = modifier.padding(20.dp, 5.dp)
        )


        Button(
            shape = RoundedCornerShape(30.dp),
            onClick = {
                scope.launch {
                    val user = User(
                        user_Id = id,
                        name = name,
                        bio = bio
                    )

                    val db = AppDatabase.getDatabase(ctx)
                    val id = db.getUserDao().insert(user)
                    if (id > 0) {
                        onUserInserted(user)
                    }
                }
            }
        ) {
            Text("Add")
        }
    }
}

@Composable
fun DisplayUser(user: User, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text("Id: ${user.user_Id}")
        Text("Name: ${user.name}")
        Text("Bio: ${user.bio}")

    }
}

@Composable
fun DisplayListUserItem(user: User, onUserDeleted: (user: User) -> Unit, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var openDetailsDialog by remember { mutableStateOf(false) }

    Column {
        Row(modifier = modifier.padding(5.dp, 5.dp)) {
            DisplayUser(user = user, modifier = Modifier.weight(2f))
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = { openDetailsDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Detalhes")
                }
                IconButton(onClick = {
                    scope.launch {
                        val db = AppDatabase.getDatabase(ctx)
                        val deletedRows = db.getUserDao().delete(user)
                        if (deletedRows > 0) {
                            onUserDeleted(user)
                        }
                    }
                }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                }
            }
        }
        HorizontalDivider(thickness = 2.dp, color = Color.Black)
    }

    if (openDetailsDialog) {
        DetailsDialog(user) { openDetailsDialog = false }
    }
}

@Composable
fun DetailsDialog(user: User, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            DisplayUser(user = user, modifier = Modifier.padding(20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(onClick = { onDismiss() }, modifier = Modifier.padding(8.dp)) {
                Text("Ok", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun DisplayListUser(users: List<User>, onUserDeleted: (user: User) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            "User List",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = modifier.padding(5.dp, 20.dp)
        )
        LazyColumn(modifier = modifier) {
            items(users) {
                DisplayListUserItem(it, { onUserDeleted(it) }, modifier)
            }
        }
    }
}
