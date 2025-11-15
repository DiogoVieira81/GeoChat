package pt.ipp.estg.chatgrupo5.ui.components.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyNavigationDrawerContent(
    drawerItemList: List<NavigationDrawerData>,
    selectedItem: NavigationDrawerData,
    updateSelected: (NavigationDrawerData) -> Unit,
    navController: NavHostController,
    drawerState: DrawerState
) {
    val coroutineScope = rememberCoroutineScope()

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        Spacer(Modifier.height(12.dp))
        drawerItemList.forEach { item ->
            MyDrawerItem(
                item = item,
                selectedItem = selectedItem,
                updateSelected = updateSelected,
                navController = navController,
                drawerState = drawerState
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
        icon = { Icon(imageVector = item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer) },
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
