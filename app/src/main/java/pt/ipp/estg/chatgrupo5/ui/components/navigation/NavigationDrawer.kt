package pt.ipp.estg.chatgrupo5.ui.components.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun MyNavigationDrawer(
    navController: NavHostController,
    content: @Composable (onOpenDrawer: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerItemList = prepareNavigationDrawerItems()
    var selectedItem by remember { mutableStateOf(drawerItemList.first()) }
    val scope = rememberCoroutineScope()
    var showLogoutDialog by remember { mutableStateOf(false) }

    // ============ DIALOG DE CONFIRMAÇÃO DE LOGOUT ============
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Terminar Sessão") },
            text = { Text("Tens a certeza que queres fazer logout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        Firebase.auth.signOut()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                        showLogoutDialog = false
                    }
                ) {
                    Text("Sim, sair", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = false, // se false bloqueia o Drawer
        drawerContent = {
            MyNavigationDrawerContent(
                drawerItemList = drawerItemList,
                selectedItem = selectedItem,
                updateSelected = { selectedItem = it },
                navController = navController,
                drawerState = drawerState,
                onLogoutClick = {
                    scope.launch { drawerState.close() }
                    showLogoutDialog = true
                }
            )
        }) {
        content { scope.launch { drawerState.open() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyNavigationDrawerContent(
    drawerItemList: List<NavigationDrawerData>,
    selectedItem: NavigationDrawerData,
    updateSelected: (NavigationDrawerData) -> Unit,
    navController: NavHostController,
    drawerState: DrawerState,
    onLogoutClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp)
        ) {
            // ============ ITENS NORMAIS DO MENU ============
            drawerItemList.forEach { item ->
                MyDrawerItem(
                    item = item,
                    selectedItem = selectedItem,
                    updateSelected = updateSelected,
                    navController = navController,
                    drawerState = drawerState
                )
            }

            // ============ EMPURRA LOGOUT PARA O FUNDO ============
            Spacer(modifier = Modifier.weight(1f))

            // ============ SEPARADOR VISUAL ============
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                color = Color.White.copy(alpha = 0.3f)
            )

            // ============ BOTÃO DE LOGOUT (VERMELHO, NO FUNDO) ============
            NavigationDrawerItem(
                icon = {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                label = {
                    Text(
                        text = "Terminar Sessão",
                        color = MaterialTheme.colorScheme.error
                    )
                },
                selected = false,
                onClick = onLogoutClick,
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = Color.Transparent
                ),
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDrawerItem(
    item: NavigationDrawerData,
    selectedItem: NavigationDrawerData,
    updateSelected: (NavigationDrawerData) -> Unit,
    navController: NavHostController,
    drawerState: DrawerState
) {
    val coroutineScope = rememberCoroutineScope()

    NavigationDrawerItem(
        icon = {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        },
        label = { Text(text = item.label, color = Color.White) },
        selected = item == selectedItem,
        onClick = {
            coroutineScope.launch {
                navController.navigate(item.route) { launchSingleTop = true }
                drawerState.close()
            }
            updateSelected(item)
        },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Color(0xFF1565C0),
            unselectedContainerColor = Color.Transparent
        ),
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
    )
}