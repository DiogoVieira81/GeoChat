package pt.ipp.estg.chatgrupo5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.ui.components.navigation.AppNavigation
import pt.ipp.estg.chatgrupo5.ui.theme.ChatGrupo5Theme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChatGrupo5Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                   // Column(modifier = Modifier.padding(innerPadding)) {
//                        Login(
//                            modifier = Modifier.padding(innerPadding)
//                        )
                       //firestoreComponent()
                    //}
                }
            }
        }
    }
}



//
//@Composable
//fun Login(modifier: Modifier = Modifier) {
//    var isLoggedIn by remember { mutableStateOf(false) }
//    val scope = rememberCoroutineScope()
//    var email by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//
//    TextField(value = email, onValueChange = { email = it })
//    TextField(value = password, onValueChange = { password = it })
//    Button(onClick = {
//        scope.launch {
//            try {
//                val auth = Firebase.auth
//                val result = auth
//                    // criar utilizador
//                    .signInWithEmailAndPassword(email, password)
//                    .await()
//                if (result != null) {
//                    isLoggedIn = true
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    ) {
//        Text(text = "Login")
//    }
//    Button(onClick = {
//        scope.launch {
//            try {
//                val auth = Firebase.auth
//                val db = Firebase.firestore
//                val result = auth
//                    // criar utilizador
//                    .createUserWithEmailAndPassword(email, password)
//                    .await()
//                if (result != null && result.user?.isAnonymous == false) {
//                    isLoggedIn = true
//                    //adicionar obj ao firebase
//                    val storeObj = hashMapOf(
//                        "username" to email,
//                    )
//
//                    val obj1 = db
//                        .collection("profiles")
//                        .document(email)
//                        .set(storeObj)
//                        .await()
//                }
//            } catch (e: Exception) {
//
//            }
//        }
//    }) {
//        Text(text = "Register")
//    }
//    Text(text = "Is logged in: $isLoggedIn")
//}
//
//@Composable
//fun firestoreComponent(modifier: Modifier = Modifier) {
//
//    //metodo de execução em segundo plano
//    val scope = rememberCoroutineScope()
//    var dbText by remember { mutableStateOf("") }
//
//    LaunchedEffect(true) {
//        scope.launch {
//            val db = Firebase.firestore
//
//            val obj2 = db
//                .collection("profiles")
//                .whereGreaterThan("age", 20)
//                .orderBy("age", Query.Direction.DESCENDING)
//                .limit(10).addSnapshotListener { snapshot, e ->
//                    for (elem in snapshot?.documents!!) {
//                        //Todo
//                    }
//                }
//        }
//
//    }
//    Text("From Firestone: " + dbText)
//}