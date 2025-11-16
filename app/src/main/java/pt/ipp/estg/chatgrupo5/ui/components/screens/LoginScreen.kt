package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.databasa.data.AppDatabase
import pt.ipp.estg.chatgrupo5.databasa.data.User
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes

@Preview
@Composable
fun LoginScreenPreview() {
    val navController = rememberNavController()
    LoginScreen(navController)
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    //Configuração Google Sign-In
    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(ctx.getString(R.string.default_web_client_id)) // 🔹 Precisas adicionar isto ao strings.xml
            .requestEmail()
            .build()
        GoogleSignIn.getClient(ctx, gso)
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                scope.launch {
                    try {
                        isLoading = true
                        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                        val authResult = Firebase.auth.signInWithCredential(credential).await()

                        //Adiciona user ao Room
                        authResult.user?.let { firebaseUser ->
                            val db = AppDatabase.getDatabase(ctx)
                            val userDao = db.getUserDao()

                            val existingUser = userDao.getOneUser(firebaseUser.uid)
                            if (existingUser == null) {
                                val newUser = User(
                                    user_Id = firebaseUser.uid,
                                    name = firebaseUser.displayName ?: "User",
                                    bio = "Hello, I'm using GeoChat!"
                                )
                                userDao.insert(newUser)
                            }

                            navController.navigate(Routes.PLACES) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    } catch (e: Exception) {
                        errorMessage = "Google Sign-In failed: ${e.message}"
                        Log.e("LoginScreen", "Google Sign-In error", e)
                    } finally {
                        isLoading = false
                    }
                }
            } catch (e: ApiException) {
                errorMessage = "Google Sign-In failed"
                Log.e("LoginScreen", "Google Sign-In error", e)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GeoChat") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { contentPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.a),
                contentDescription = "Login image",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Welcome to GeoChat",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Connect with people around you",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            //Google Sign-In Button
            Button(
                onClick = {
                    val signInIntent = googleSignInClient.signInIntent
                    googleSignInLauncher.launch(signInIntent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                enabled = !isLoading
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.google), // 🔹 Adiciona ícone do Google
                    contentDescription = "Google",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Continue with Google", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            //Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = "OR",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            //Email/Password fields
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))

            //Login Button
            Button(
                onClick = {
                    scope.launch {
                        try {
                            isLoading = true
                            errorMessage = null

                            val auth = Firebase.auth
                            val result = auth.signInWithEmailAndPassword(email, password).await()

                            result.user?.let { firebaseUser ->
                                val db = AppDatabase.getDatabase(ctx)
                                val userDao = db.getUserDao()

                                val existingUser = userDao.getOneUser(firebaseUser.uid)
                                if (existingUser == null) {
                                    val newUser = User(
                                        user_Id = firebaseUser.uid,
                                        name = email.substringBefore("@"),
                                        bio = "Hello, I'm using GeoChat!"
                                    )
                                    userDao.insert(newUser)
                                }

                                navController.navigate(Routes.PLACES) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                        } catch (e: Exception) {
                            errorMessage = "Login failed: ${e.message}"
                            Log.e("LoginScreen", "Login error", e)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = email.isNotBlank() && password.isNotBlank() && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Login", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            //Register Button
            OutlinedButton(
                onClick = {
                    scope.launch {
                        try {
                            val auth = Firebase.auth
                            val db = Firebase.firestore
                            val result = auth
                                .createUserWithEmailAndPassword(email, password)
                                .await()

                            if (result != null && result.user?.isAnonymous == false) {
                                val userId = result.user?.uid ?: ""


                                val storeObj = hashMapOf(
                                    "username" to email.substringBefore("@"),
                                    "email" to email
                                )

                                db.collection("profiles")
                                    .document(userId)
                                    .set(storeObj)
                                    .await()

                                val roomDb = AppDatabase.getDatabase(ctx)
                                val newUser = User(
                                    user_Id = userId,
                                    name = email.substringBefore("@"),
                                    bio = "Hello, I'm using GeoChat!"
                                )
                                roomDb.getUserDao().insert(newUser)

                                navController.navigate(Routes.PLACES) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                        } catch (e: Exception) {
                            errorMessage = "Registration failed: ${e.message}"
                            Log.e("LoginScreen", "Register error", e)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = email.isNotBlank() && password.isNotBlank() && !isLoading
            ) {
                Text("Create Account", fontSize = 16.sp)
            }

            errorMessage?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }
        }
    }
}