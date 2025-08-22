package com.salvavidas.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.salvavidas.app.home.HomeScreen
import com.salvavidas.app.login.LoginScreem
import com.salvavidas.app.login.LoginViewModel

@Composable
fun NavigationWrapper(auth: FirebaseAuth, googleSignInClient: GoogleSignInClient, shortcutId: String?) {

    val startDestination = if (auth.currentUser != null) Home else Login // 🔹 Validamos sesión

    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = startDestination){
        composable<Login>{
            LoginScreem { navController.navigate(Home) }
        }
        composable<Home>{
            MainScreen(shortcutId){ navController.navigate(Login) }
        }
    }
}