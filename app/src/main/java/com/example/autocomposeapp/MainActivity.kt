package com.example.autocomposeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.autocomposeapp.ui.chat.ChatScreen
import com.example.autocomposeapp.ui.cliente_main.ClienteMainScreen
import com.example.autocomposeapp.ui.detalles_auto.DetalleAutoScreen
import com.example.autocomposeapp.ui.home_vendedor.HomeVendedorScreen
import com.example.autocomposeapp.ui.loading.LoadingScreen
import com.example.autocomposeapp.ui.login.LoginScreen
import com.example.autocomposeapp.ui.register.RegisterScreen
import com.example.autocomposeapp.ui.role.RoleSelectionScreen
import com.example.autocomposeapp.ui.theme.AutoComposeAppTheme
import com.example.autocomposeapp.ui.vendedor.catalogo.PublicarAutoScreen
import com.example.autocomposeapp.viewmodel.AuthState
import com.example.autocomposeapp.viewmodel.MainViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    
    private val mainViewModel: MainViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AutoComposeAppTheme {
                AppEntry(mainViewModel)
            }
        }
    }
}

@Composable
fun AppEntry(viewModel: MainViewModel) {
    val authState by viewModel.authState.collectAsState()
    val navController = rememberNavController()

    when (val state = authState) {
        is AuthState.Loading -> {
            LoadingScreen()
        }
        is AuthState.NoAuth -> {
            NoAuthNavigation(navController = navController, viewModel = viewModel)
        }
        is AuthState.Authenticated -> {
            AuthenticatedNavigation(
                navController = navController,
                rol = state.rol,
                onSignOut = { viewModel.signOut() }
            )
        }
    }
}

@Composable
fun NoAuthNavigation(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    NavHost(
        navController = navController,
        startDestination = "role"
    ) {
        composable("role") {
            RoleSelectionScreen { role ->
                navController.navigate("login/$role")
            }
        }

        composable("login/{role}") { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "cliente"

            LoginScreen(
                role = role,
                onLoginSuccess = {
                    viewModel.checkAuth()
                },
                onGoToRegister = {
                    navController.navigate("register/$role")
                }
            )
        }

        composable("register/{role}") { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "cliente"

            RegisterScreen(
                role = role,
                onRegisterSuccess = {
                    navController.popBackStack("login/$role", inclusive = false)
                },
                onGoToLogin = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun AuthenticatedNavigation(
    navController: NavHostController,
    rol: String,
    onSignOut: () -> Unit
) {
    val startDestination = if (rol == "vendedor") "vendedor" else "cliente_main"

    NavHost(navController = navController, startDestination = startDestination) {

        composable("cliente_main") {
            ClienteMainScreen(
                onAutoClick = { autoId ->
                    navController.navigate("detalle_auto/$autoId")
                },
                onConversacionClick = { clienteId, vendedorId, autoId ->
                    navController.navigate("chat/$clienteId/$vendedorId/$autoId")
                },
                onSignOut = onSignOut
            )
        }

        composable("vendedor") {
            HomeVendedorScreen(
                navController = navController,
                onSignOut = onSignOut
            )
        }
        
        composable(
            route = "detalle_auto/{autoId}",
            arguments = listOf(navArgument("autoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val autoId = backStackEntry.arguments?.getString("autoId")
            DetalleAutoScreen(
                autoId = autoId,
                onNavigateBack = { navController.popBackStack() },
                onContactar = { clienteId, vendedorId, aId ->
                    navController.navigate("chat/$clienteId/$vendedorId/$aId")
                }
            )
        }

        composable(
            route = "chat/{clienteId}/{vendedorId}/{autoId}",
            arguments = listOf(
                navArgument("clienteId") { type = NavType.StringType },
                navArgument("vendedorId") { type = NavType.StringType },
                navArgument("autoId") { type = NavType.StringType },
            )
        ) { backStackEntry ->
            val clienteId = backStackEntry.arguments?.getString("clienteId") ?: ""
            val vendedorId = backStackEntry.arguments?.getString("vendedorId") ?: ""
            val autoId = backStackEntry.arguments?.getString("autoId") ?: ""
            ChatScreen(clienteId = clienteId, vendedorId = vendedorId, autoId = autoId)
        }
        
        composable(
            route = "publicar_auto/{autoId}",
            arguments = listOf(navArgument("autoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val autoId = backStackEntry.arguments?.getString("autoId") ?: "new"
            val firebaseAuth = FirebaseAuth.getInstance()
            PublicarAutoScreen(
                vendedorId = firebaseAuth.currentUser!!.uid,
                autoId = autoId,
                onPublicacionExitosa = { navController.popBackStack() },
                onAutoEliminado = { navController.popBackStack() }
            )
        }
    }
}