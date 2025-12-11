package pt.ipp.estg.chatgrupo5.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.R
import pt.ipp.estg.chatgrupo5.ui.components.navigation.HomeNavGraph
import pt.ipp.estg.chatgrupo5.ui.components.navigation.MyNavigationDrawer
import pt.ipp.estg.chatgrupo5.ui.components.navigation.MyTopAppBar
import pt.ipp.estg.chatgrupo5.ui.components.navigation.Routes

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(rootNavController = rememberNavController())
}

@Composable
fun HomeScreen(
    rootNavController: NavHostController,
    navController: NavHostController = rememberNavController()
) {
    // Observa a rota atual
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Define o título baseado na rota
    val title = when (currentRoute) {
        Routes.PLACES -> stringResource(R.string.home_tab_places)
        Routes.PEOPLE -> stringResource(R.string.user_list)
        else -> "GeoChat"
    }

    MyNavigationDrawer(navController = rootNavController) { onOpenDrawer ->
        Scaffold(
            topBar = { MyTopAppBar(title = title, onNavIconClick = onOpenDrawer) },
            bottomBar = { HomeBottomBar(navController = navController) }) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                HomeNavGraph(rootNavController = rootNavController, navController = navController)
            }
        }
    }
}