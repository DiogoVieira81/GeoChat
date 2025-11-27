package pt.ipp.estg.chatgrupo5

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pt.ipp.estg.chatgrupo5.auth.AuthState
import pt.ipp.estg.chatgrupo5.ui.components.navigation.AppNavigation
import pt.ipp.estg.chatgrupo5.ui.theme.ChatGrupo5Theme


class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val content: View = findViewById(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener { mainViewModel.authState.value != AuthState.Loading }

        setContent {
            ChatGrupo5Theme {
                val authState = mainViewModel.authState.collectAsStateWithLifecycle().value
                if (authState != AuthState.Loading) {
                    AppNavigation(modifier = Modifier, authState = authState)
                }
            }
        }
    }
}