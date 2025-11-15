package pt.ipp.estg.chatgrupo5.ui.components.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

data class NavigationDrawerData(
    val label: String,
    val route: String,
    val icon: ImageVector
)

fun prepareNavigationDrawerItems(): List<NavigationDrawerData> {
    return listOf(
        NavigationDrawerData("Login", Routes.LOGIN, Icons.Filled.AccountCircle),
        NavigationDrawerData("Contacts", Routes.CONTACTS, Icons.Filled.Person),
        NavigationDrawerData("Profile", Routes.PROFILE, Icons.Filled.Person),
        NavigationDrawerData("Settings", Routes.SETTINGS, Icons.Filled.Settings)
    )
}
