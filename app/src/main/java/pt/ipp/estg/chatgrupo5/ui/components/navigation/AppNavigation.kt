package pt.ipp.estg.chatgrupo5.ui.components.navigation

import androidx.compose.foundation.layout.Column

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

import pt.ipp.estg.chatgrupo5.ui.components.screens.CreateAccountScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.CreateUserScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.CreateMessageScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.LoginScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlacesScreen

import pt.ipp.estg.chatgrupo5.ui.components.screens.Profile
import pt.ipp.estg.chatgrupo5.ui.components.screens.SettingsScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.CreatePlaceScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.HomeScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.LeaderboardScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.MembersScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.PlaceChatScreen
import pt.ipp.estg.chatgrupo5.ui.components.screens.UsersScreen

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
                composable(Routes.LOGIN) { LoginScreen(navController) }
                composable(Routes.PROFILE) { Profile() }
                composable(Routes.SETTINGS) { SettingsScreen(navController) }
                composable(Routes.CREATEACCOUNT) { CreateAccountScreen() }
                composable(Routes.PLACES) { PlacesScreen(navController) }
                composable(Routes.USERS) { UsersScreen(navController) }
                composable(Routes.CREATEPLACE) { CreatePlaceScreen(navController) }
                composable(Routes.CREATEMESSAGE) { CreateMessageScreen(navController) }
                composable(Routes.CREATEUSER) { CreateUserScreen(navController) }
                composable(Routes.HOME) { HomeScreen(navController) }
                composable(Routes.PLACECHAT) { PlaceChatScreen(navController) }
                composable(Routes.LEADERBOARD) { LeaderboardScreen(navController) }
                composable(Routes.MEMBERS) { MembersScreen(navController) }

            }
        }
    }
}
