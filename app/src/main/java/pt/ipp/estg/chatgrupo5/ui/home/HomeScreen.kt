package pt.ipp.estg.chatgrupo5.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import pt.ipp.estg.chatgrupo5.ui.components.navigation.HomeNavGraph
import pt.ipp.estg.chatgrupo5.ui.components.navigation.MyNavigationDrawer
import pt.ipp.estg.chatgrupo5.ui.components.navigation.MyTopAppBar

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
    MyNavigationDrawer(navController = rootNavController) { onOpenDrawer ->
        Scaffold(
            topBar = { MyTopAppBar(title = "GeoChat", onNavIconClick = onOpenDrawer) },
            bottomBar = { HomeBottomBar(navController = navController) }) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                HomeNavGraph(rootNavController = rootNavController, navController = navController)
            }
        }
    }
}
