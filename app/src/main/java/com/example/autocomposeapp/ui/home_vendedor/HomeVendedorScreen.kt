package com.example.autocomposeapp.ui.home_vendedor

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.autocomposeapp.ui.vendedor.catalogo.CatalogoVendedorScreen
import com.example.autocomposeapp.ui.vendedor.conversaciones.ConversacionesVendedorScreen

sealed class VendedorScreen(val route: String, val label: String, val icon: ImageVector) {
    object Catalogo : VendedorScreen("catalogo_vendedor", "Mi Catálogo", Icons.AutoMirrored.Filled.List)
    object Mensajes : VendedorScreen("mensajes_vendedor", "Mensajes", Icons.AutoMirrored.Filled.Chat)
}

val vendedorItems = listOf(
    VendedorScreen.Catalogo,
    VendedorScreen.Mensajes
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeVendedorScreen(
    navController: NavController,
    onSignOut: () -> Unit
) {
    val vendedorNavController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modo Vendedor") },
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by vendedorNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                vendedorItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            vendedorNavController.navigate(screen.route) {
                                popUpTo(vendedorNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = vendedorNavController,
            startDestination = VendedorScreen.Catalogo.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(VendedorScreen.Catalogo.route) {
                CatalogoVendedorScreen(
                    onPublicarClick = { navController.navigate("publicar_auto/new") },
                    onAutoClick = { autoId -> navController.navigate("publicar_auto/$autoId") }
                )
            }
            composable(VendedorScreen.Mensajes.route) {
                ConversacionesVendedorScreen {
                    clienteId, vendedorId, autoId ->
                    navController.navigate("chat/$clienteId/$vendedorId/$autoId")
                }
            }
        }
    }
}