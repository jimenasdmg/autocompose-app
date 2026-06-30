package com.example.autocomposeapp.ui.cliente_main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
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
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.autocomposeapp.ui.cliente_conversaciones.ConversacionesClienteScreen
import com.example.autocomposeapp.ui.cliente_favoritos.FavoritosScreen
import com.example.autocomposeapp.ui.detalles_auto.DetalleAutoScreen
import com.example.autocomposeapp.ui.home_cliente.HomeClienteScreen
import com.example.autocomposeapp.ui.notificaciones.NotificacionesScreen
import com.google.firebase.auth.FirebaseAuth

sealed class ClienteScreen(val route: String, val label: String, val icon: ImageVector) {
    object Catalogo : ClienteScreen("catalogo", "Catálogo", Icons.Default.DirectionsCar)
    object Favoritos : ClienteScreen("favoritos", "Favoritos", Icons.Default.Favorite)
    object Notificaciones : ClienteScreen("notificaciones", "Notificaciones", Icons.Default.Notifications)
    object Mensajes : ClienteScreen("mensajes_cliente", "Mensajes", Icons.AutoMirrored.Filled.Chat)
}

val items = listOf(
    ClienteScreen.Catalogo,
    ClienteScreen.Favoritos,
    ClienteScreen.Notificaciones,
    ClienteScreen.Mensajes
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteMainScreen(
    onAutoClick: (String) -> Unit,
    onConversacionClick: (clienteId: String, vendedorId: String, autoId: String) -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modo Cliente") },
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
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
            navController = navController,
            startDestination = ClienteScreen.Catalogo.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ClienteScreen.Catalogo.route) {
                HomeClienteScreen(userId = userId, onAutoClick = onAutoClick)
            }
            composable(ClienteScreen.Favoritos.route) {
                FavoritosScreen(onAutoClick = onAutoClick)
            }
            composable(ClienteScreen.Notificaciones.route) {
                NotificacionesScreen(onNotificacionClick = onAutoClick)
            }
            composable(ClienteScreen.Mensajes.route) {
                ConversacionesClienteScreen(onConversacionClick = onConversacionClick)
            }
            composable(
                route = "detalle_auto/{autoId}",
                arguments = listOf(navArgument("autoId") { type = NavType.StringType })
            ) { backStackEntry ->
                val autoId = backStackEntry.arguments?.getString("autoId")
                DetalleAutoScreen(
                    autoId = autoId,
                    onNavigateBack = { navController.popBackStack() },
                    onContactar = onConversacionClick
                )
            }
        }
    }
}