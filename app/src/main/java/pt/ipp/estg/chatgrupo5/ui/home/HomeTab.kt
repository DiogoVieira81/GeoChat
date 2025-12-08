package pt.ipp.estg.chatgrupo5.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes

sealed class HomeTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val contentDescription: String
) {
    data object Places : HomeTab(
        route = Routes.PLACES,
        labelRes = R.string.home_tab_places,
        icon = Icons.Default.LocationOn,
        contentDescription = "Places"
    )

    data object People : HomeTab(
        route = Routes.PEOPLE,
        labelRes = R.string.home_tab_people,
        icon = Icons.Default.Person,
        contentDescription = "People"
    )

    companion object {
        val items = listOf(Places, People)
    }
}