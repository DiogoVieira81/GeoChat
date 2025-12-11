package pt.ipp.estg.chatgrupo5.ui.components.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import pt.ipp.estg.chatgrupo5.ui.components.screens.PeopleScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlacesScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.UsersListScreen

@Composable
fun HomeNavGraph(rootNavController: NavHostController, navController: NavHostController) {
    NavHost(
        navController = navController,
        route = Graphs.HOME,
        startDestination = Routes.PLACES
    ) {
        composable(route = Routes.PLACES) {
            PlacesScreen(navController = rootNavController)
        }

        composable(route = Routes.PEOPLE) {
            UsersListScreen(navController = rootNavController)
        }
    }
}