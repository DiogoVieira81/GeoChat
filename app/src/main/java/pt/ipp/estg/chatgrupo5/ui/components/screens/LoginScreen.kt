package pt.ipp.estg.chatgrupo5.ui.components.screens

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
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
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.LoginState
import pt.ipp.estg.chatgrupo5.ui.components.viewmodels.LoginViewModel

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    Login(
        onLogin = {},
        onRegister = {},
        onEmailChanged = {},
        onPasswordChanged = {},
        onTogglePasswordVisibility = {},
        onGoogleLoginSuccess = {}
    )
}

@Composable
fun LoginScreen(navController: NavController, vm: LoginViewModel = viewModel()) {
    val state = vm.state.collectAsStateWithLifecycle()

    val onGoogleLoginSuccess = {
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.LOGIN) { inclusive = true }
        }
    }

    Login(
        state = state.value,
        onEmailChanged = vm::onEmailChanged,
        onPasswordChanged = vm::onPasswordChanged,
        onTogglePasswordVisibility = vm::onTogglePasswordVisibility,
        onLogin = vm::onLogin,
        onRegister = vm::onRegister,
        onGoogleLoginSuccess = onGoogleLoginSuccess
    )
}

@Composable
fun Login(
    state: LoginState = LoginState(),
    onEmailChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onGoogleLoginSuccess: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    //-------------------------------------------------------------
    // GOOGLE SIGN-IN - CONFIGURAÇÃO
    //-------------------------------------------------------------

    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(ctx.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        GoogleSignIn.getClient(ctx, gso)
    }

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)

                scope.launch {
                    try {
                        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                        val authResult = Firebase.auth.signInWithCredential(credential).await()

                        authResult.user?.let { user ->
                            val db = Firebase.firestore

                            // Criar/atualizar perfil no Firestore
                            db.collection("profiles")
                                .document(user.uid)
                                .set(
                                    hashMapOf(
                                        "username" to (user.displayName ?: "User"),
                                        "email" to (user.email ?: "")
                                    )
                                ).await()

                            onGoogleLoginSuccess()
                        }

                    } catch (e: Exception) {
                        Log.e("LoginScreen", "Erro no login Google", e)
                    }
                }

            } catch (e: ApiException) {
                Log.e("LoginScreen", "Google Sign-In falhou", e)
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.a),
                    contentDescription = stringResource(R.string.login_image),
                    modifier = Modifier.size(200.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.welcome) + " GeoChat",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(text = stringResource(R.string.login_to_your_account))

                Spacer(modifier = Modifier.height(16.dp))

                // Google sing-in
                Button(
                    onClick = {
                        googleLauncher.launch(googleSignInClient.signInIntent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.google),
                        contentDescription = "Google",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continuar com Google")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Email field
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = onEmailChanged,
                        label = { Text(stringResource(R.string.email_address)) },
                        placeholder = { Text("Enter your email...") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        isError = state.emailError != null
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedVisibility(visible = state.emailError != null) {
                        Text(
                            text = state.emailError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                // password field
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = state.password,
                        onValueChange = onPasswordChanged,
                        label = { Text(stringResource(R.string.password)) },
                        placeholder = { Text("Enter your password") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = onTogglePasswordVisibility) {
                                Icon(
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .size(24.dp),
                                    painter = painterResource(if (state.isPasswordVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_closed),
                                    contentDescription = "Toggle Password Visibility",
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        isError = state.passwordError != null
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedVisibility(visible = state.passwordError != null) {
                        Text(
                            text = state.passwordError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Login button
                Button(
                    onClick = onLogin,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(text = stringResource(R.string.login))
                    }
                }

                // Login error
                if (state.loginError != null) {
                    AnimatedVisibility(visible = true) {
                        Text(
                            text = state.loginError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Register button
                TextButton(onClick = onRegister, enabled = !state.isLoading) {
                    Text(text = stringResource(R.string.register))
                }
            }
        }
    }
}
