package pt.ipp.estg.chatgrupo5.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Graphs
import pt.ipp.estg.chatgrupo5.ui.components.screens.PeopleScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlacesScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.UsersListScreen

@Composable
fun HomeNav(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        route = Graphs.HOME,
        startDestination = HomeTab.Places.route,
        modifier = modifier
    ) {
        composable(route = HomeTab.Places.route) {
            PlacesScreen(navController = navController)
        }

        composable(route = HomeTab.People.route) {
            UsersListScreen(navController = navController)
        }
    }
}
