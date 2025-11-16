package pt.ipp.estg.chatgrupo5.ui.components.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pt.ipp.estg.chatgrupo5.ui.components.screens.ContactsScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.DirectChatScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.HomeScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.LeaderboardScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.LoginScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.MembersScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlaceChatScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlaceLeaderboardScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlacesScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.ProfileScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.SettingsScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.UsersListScreen

@Preview(showBackground = true)
@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(navController)
        }

        composable(Routes.PLACES) {
            PlacesScreen(navController)
        }

        composable(
            route = Routes.PLACECHAT,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId") ?: ""
            PlaceChatScreen(
                navController = navController,
                placeId = placeId
            )
        }

        composable(
            route = Routes.MEMBERS,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId") ?: ""
            MembersScreen(
                navController = navController,
                placeId = placeId
            )
        }

        composable(
            route = Routes.PLACE_LEADERBOARD,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId") ?: ""
            PlaceLeaderboardScreen(
                navController = navController,
                placeId = placeId
            )
        }

        composable(
            route = Routes.DIRECT_CHAT,
            arguments = listOf(
                navArgument("contactId") { type = NavType.StringType },
                navArgument("contactName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId") ?: ""
            val contactName = backStackEntry.arguments?.getString("contactName") ?: "Contact"
            DirectChatScreen(
                navController = navController,
                contactId = contactId,
                contactName = contactName
            )
        }

        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(navController)
        }

        composable(Routes.PROFILE) {
            ProfileScreen()
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(navController)
        }

        composable(Routes.CONTACTS) {
            ContactsScreen(navController)
        }

        composable(Routes.USERS) {
            UsersListScreen(navController)
        }

        composable(Routes.HOME) {
            HomeScreen(navController)
        }
    }
}