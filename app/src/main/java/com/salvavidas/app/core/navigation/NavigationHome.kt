package com.salvavidas.app.core.navigation


import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.salvavidas.app.R
import com.salvavidas.app.configuration.ConfigurationScreen
import com.salvavidas.app.contact.ContactScreen
import com.salvavidas.app.device.DeviceScreen
import com.salvavidas.app.home.HomeScreen
import com.salvavidas.app.home.HomeViewModel
import com.salvavidas.app.location.LocationScreen
import com.salvavidas.app.modulehelp.HelpScreen
import com.salvavidas.app.modulehelp.TermAndConditionsPage
import com.salvavidas.app.setting.SettingScreen
import kotlinx.coroutines.launch

@Composable
fun MainScreen(shortcutId: String?,navigateToLogin: () -> Unit) {
    val navController = rememberNavController()
    var topBarHeight by remember { mutableStateOf(0) } // Estado para almacenar la altura de TopBar

    Scaffold(
        topBar = {
            TopBar(
                onHeightMeasured = { height -> topBarHeight = height },
                navController = navController,

            ){ navigateToLogin() }
        },
        bottomBar = { BottomNavigationBar(navController) },
        content = { padding ->
            Box(
                modifier = Modifier
                    .padding(
                        top = with(LocalDensity.current) { topBarHeight.toDp() },// Aplicamos la altura de TopBar
                        bottom = with(LocalDensity.current) { topBarHeight.toDp() }
                    )
                    .fillMaxSize()
            ) {
                Navigation(shortcutId,navController = navController)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(onHeightMeasured: (Int) -> Unit, navController: NavController, navigateToLogin: () -> Unit) {

    val coroutineScope = rememberCoroutineScope()
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF841A1E), // Color.fromRGBO(132, 26, 30, 1)
            Color(0xFF882727), // Color.fromRGBO(136, 39, 39, 1)
            Color(0xFFB70E21), // Color.fromRGBO(183, 14, 33, 1)
            Color(0xFFD80319), // Color.fromRGBO(216, 3, 25, 1)
            Color(0xFFE4001A)  // Color.fromRGBO(228, 0, 26, 1)
        ),
        startY = 0f, // Comienza en la parte superior
        endY = Float.POSITIVE_INFINITY // Termina en la parte inferior
    )
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    // Función para manejar el cierre de sesión
    fun handleSignOut() {
        coroutineScope.launch {
            try {
                signOut(
                    context = context,
                    onSuccess = {
                        // Navegar a la pantalla de inicio de sesión
                        // o realizar otras acciones post-cierre de sesión
                        Log.d("Auth", "Sesión cerrada exitosamente")
                    },
                    onFailure = { exception ->
                        Log.e("Auth", "Error al cerrar sesión: ${exception.message}")
                    }
                )
            } catch (e: Exception) {
                Log.e("Auth", "Excepción al cerrar sesión: ${e.message}")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()

            .background( Color.Black) // Aplica el degradado
        , contentAlignment = Alignment.TopEnd
    ) {

        Image(painter = painterResource(id = R.drawable.header_banner),
            contentDescription = "logo",
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter), // Posiciona la imagen en la parte inferior
            contentScale = ContentScale.FillWidth

        )
        TopAppBar(
            title = {

            },
            actions = {
                IconButton(onClick = { expanded = true }, modifier = Modifier.align(alignment = Alignment.Bottom)) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Localized description",
                        tint = Color.White
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(context.getString(R.string.settings)) },
                        onClick = {
                            //navController.navigate(NavigationItem.Setting.route) // 🔥 Navegación
                            expanded = false
                            // Acción para la opción 1
                            navController.navigate(NavigationItem.Setting.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Settings, // Cambia el icono según necesidad
                                contentDescription = "Icono 1"
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(context.getString(R.string.web)) },
                        onClick = {
                            expanded = false
                            // Acción para la opción 2
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.gottret.com/salvavidas/"))
                            context.startActivity(intent)
                        },
                        leadingIcon = {
                            Image(
                                painter = painterResource(id = R.drawable.baseline_public_24), // Reemplaza con tu imagen en drawable
                                contentDescription = "Icono Opción 1",
                                modifier = Modifier.size(24.dp) // Ajusta el tamaño según necesidad
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(context.getString(R.string.help)) },
                        onClick = {
                            expanded = false
                            // Acción para la opción 3
                            navController.navigate(NavigationItem.Term.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        leadingIcon = {
                            Image(
                                painter = painterResource(id = R.drawable.baseline_document_scanner_24), // Reemplaza con tu imagen en drawable
                                contentDescription = "Icono Opción 1",
                                modifier = Modifier.size(24.dp) // Ajusta el tamaño según necesidad
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(context.getString(R.string.guide)) },
                        onClick = {
                            expanded = false
                            // Acción para la opción 3
                            navController.navigate(NavigationItem.Help.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        leadingIcon = {
                            Image(
                                painter = painterResource(id = R.drawable.baseline_help_24), // Reemplaza con tu imagen en drawable
                                contentDescription = "Icono Opción 1",
                                modifier = Modifier.size(24.dp) // Ajusta el tamaño según necesidad
                            )
                        }
                    )

                    Divider()
                    DropdownMenuItem(
                        text = { Text(context.getString(R.string.logout)) },
                        onClick = {
                            expanded = false
                            handleSignOut()
                            navigateToLogin()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.ExitToApp, // Cambia el icono según necesidad
                                contentDescription = "Icono 3"
                            )
                        }
                    )
                }

            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent, // Para que no opaque el gradiente
                titleContentColor = Color.White
            ),
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .onGloballyPositioned { coordinates ->
                onHeightMeasured(coordinates.size.height) // Pasamos la altura de la barra
            }

        )
    }



}



@Composable
fun BottomNavigationBar(navController: NavController) {
    val context = LocalContext.current
    val items = listOf(
        NavigationItem.Home,
        NavigationItem.Contact,
        NavigationItem.Location,
        NavigationItem.Device,
        NavigationItem.Setting
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor =  Color(0xFF882727),
        contentColor =  Color(0xFF882727)
    ) {
        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(id = item.icon),
                        contentDescription = context.getString(item.title) ,
                        tint = Color.White
                    )
                },
                label = { Text(text = context.getString(item.title) , color = Color.White, style = TextStyle(fontSize = 10.sp )) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}


@Composable
fun Navigation(shortcutId: String?,navController: NavHostController) {
    NavHost(navController, startDestination = NavigationItem.Home.route) {
        composable(NavigationItem.Home.route) { HomeScreen(shortcutId,HomeViewModel()) }
        composable(NavigationItem.Contact.route) { ContactScreen() }
        composable(NavigationItem.Location.route) { LocationScreen() }
        composable(NavigationItem.Device.route) { DeviceScreen() }
        composable(NavigationItem.Setting.route) { ConfigurationScreen() }
        composable(NavigationItem.Term.route) { TermAndConditionsPage() }
        composable(NavigationItem.Help.route) { HelpScreen() }
    }
}


fun signOut(context: Context, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
    val firebaseAuth = FirebaseAuth.getInstance()
    val googleSignInClient = GoogleSignIn.getClient(
        context,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
    )

    // Cerrar sesión en Firebase
    firebaseAuth.signOut()

    // Cerrar sesión en Google
    googleSignInClient.signOut().addOnCompleteListener { task ->
        if (task.isSuccessful) {
            onSuccess()
        } else {
            onFailure(task.exception ?: Exception("Error desconocido al cerrar sesión"))
        }
    }
}
