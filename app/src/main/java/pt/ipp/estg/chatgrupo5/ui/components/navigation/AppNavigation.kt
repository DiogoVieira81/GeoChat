package pt.ipp.estg.chatgrupo5.ui.components.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.auth.UserSession
import pt.ipp.estg.chatgrupo5.ui.components.screens.LeaderboardScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.LoginScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.MembersScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlaceChatScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlaceLeaderboardScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlacesScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.ProfileScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.SettingsScreen

@Preview(showBackground = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val navController = rememberNavController()
    val drawerItemList = prepareNavigationDrawerItems()
    var selectedItem by remember { mutableStateOf(drawerItemList.first()) }
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MyNavigationDrawerContent(
                drawerItemList = drawerItemList,
                selectedItem = selectedItem,
                updateSelected = { selectedItem = it },
                navController = navController,
                drawerState = drawerState
            )
        }
    ) {
        Column(){
            MyTopAppBar {
                scope.launch { drawerState.open() }
            }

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
                        placeId = placeId,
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

                composable(Routes.LEADERBOARD) {
                    LeaderboardScreen(navController)
                }

                composable(Routes.PROFILE) {
                    ProfileScreen()
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(navController)
                }
            }
        }
    }
}
