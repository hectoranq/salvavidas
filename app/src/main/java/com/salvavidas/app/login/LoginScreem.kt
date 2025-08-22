package com.salvavidas.app.login

import android.content.Context
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.pm.PackageInfoCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.salvavidas.app.R
import com.salvavidas.app.ui.theme.comfortaaFamily
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.util.UUID
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CredentialManager
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
/**
 * Pantalla principal de login que muestra:
 * - Logo de la aplicación
 * - Botón de login con Google
 * - Checkbox para aceptar términos y condiciones
 * - Enlace a términos y condiciones
 * - Versión de la app
 */
@Composable
fun LoginScreem(
    navigateToHome: () -> Unit
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.toFloat()
    val policyAccepted = remember { mutableStateOf(true) }
    val context = LocalContext.current
    
    // Estados para manejo de autenticación
    var errorMessageAuth by remember { mutableStateOf<String?>(null) }
    var rememberMe by remember { mutableStateOf(false) } // Estado para el Checkbox
    val authManager = remember {
        AuthManager(context)
    }
    val userPreferences = remember { UserPreferences(context) } // Instancia de UserPreferences
    var emailValue by remember {
        mutableStateOf("")
    }



    var passwordValue by remember {
        mutableStateOf("")
    }

    var isLogin by remember {
        mutableStateOf(false)
    }

    val coroutineScope = rememberCoroutineScope()

    // Launcher para Google Sign-In
    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { idToken ->
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnCompleteListener { authResult ->
                        if (authResult.isSuccessful) {
                            navigateToHome()
                        } else {
                            val error = authResult.exception?.message ?: "Error desconocido al iniciar sesión"
                            errorMessageAuth = error
                        }
                    }
            } ?: run {
                errorMessageAuth = "El ID token es nulo"
            }
        } catch (e: ApiException) {
            errorMessageAuth = "Google Sign-In falló: ${e.localizedMessage}"
        }
    }

    LaunchedEffect(Unit) {
        val savedEmail = userPreferences.getEmail()
        if (savedEmail != null) {
            emailValue = savedEmail
        }
        rememberMe = userPreferences.shouldRememberMe()
        // Si 'rememberMe' es true y hay email, podrías directamente pedir la contraseña
        // o intentar un inicio de sesión si tu AuthManager lo soporta sin interacción.
        // Para este ejemplo, solo rellenamos el email.
    }

    // UI Principal
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(createLoginGradient())
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))
            
            // Logo y título
            AppLogoSection(screenWidth)
            

            Column(
                horizontalAlignment = Alignment.Start,


            ) {
                Text(
                    text = "Email",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal =  10.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                TextField(
                    value = emailValue,
                    onValueChange = { newValue ->
                        emailValue = newValue
                    },
                    placeholder = {
                        Text(
                            text = "john.doe@example.com",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = TextFieldDefaults.colors(
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,

                    ),
                    modifier = Modifier.fillMaxWidth()
                        .padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Password",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                TextField(
                    value = passwordValue,
                    onValueChange = { newValue ->
                        passwordValue = newValue
                    },
                    placeholder = {
                        Text(
                            text = "Enter your password",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(10.dp),
                    colors = TextFieldDefaults.colors(
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,

                    ),
                    modifier = Modifier.fillMaxWidth()
                        .padding(10.dp)
                )
            }




            if (isLogin) {
                Button(
                    onClick = {
                        authManager.signUpWithEmail(emailValue, passwordValue)
                            .onEach { result ->
                                if (result is AuthResponse.Success) {
                                    Log.d("auth", "Email Success")
                                    isLogin = false
                                } else {

                                    Log.d("auth", "Error al Email Success")
                                }
                            }
                            .launchIn(coroutineScope)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = context.getString(R.string.LabelRegistro),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }else{
                Button(
                    onClick = {
                        authManager.signInWithEmail(emailValue, passwordValue)
                            .onEach { result ->
                                if (result is AuthResponse.Success) {
                                    Log.d("auth", "Email Success")
                                    if (rememberMe) {
                                        userPreferences.saveEmail(emailValue)
                                        userPreferences.saveRememberMe(true)
                                    } else {
                                        // Si desmarcan "Recordarme" y luego inician sesión,
                                        // podrías querer borrar las preferencias guardadas.
                                        userPreferences.clear()
                                    }
                                    navigateToHome()
                                } else {

                                    errorMessageAuth = "Credentials error, please try again"

                                }
                            }
                            .launchIn(coroutineScope)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = context.getString(R.string.LabelSession),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            if (!isLogin) {

                Row(
                    modifier = Modifier.fillMaxWidth()
                            .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically

                ) {

                    Text(
                        text = context.getString(R.string.LabelRegistro),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            // Aquí navegas a tu pantalla de registro
                            // navController.navigate("signup_screen_route")
                            Log.d("LoginScreen", "Navigate to Sign Up Screen")
                            // Si no tienes una pantalla separada y quieres usar los mismos campos,
                            // podrías cambiar un estado aquí para indicar el modo "registro".
                            isLogin = true
                        }
                    )
                }
            }

            // CHECKBOX "RECORDARME"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recordarme",
                    color = Color.White,
                    modifier = Modifier.clickable { rememberMe = !rememberMe }
                )
            }
            
            // Checkbox de términos y condiciones
            RadioListTileComponent(
                title = context.getString(R.string.accept_terms),
                isSelected = policyAccepted.value,
                onSelectedChange = { newValue ->
                    policyAccepted.value = newValue
                }
            )
            
            // Botón para mostrar términos
            ShowTermsButton(context)
            
            // Versión de la app
            AppVersionText()
            
            Spacer(modifier = Modifier.weight(1f))
        }
        
        // Diálogo de error
        if (errorMessageAuth != null) {
            AlertDialog(
                onDismissRequest = { errorMessageAuth = null },
                confirmButton = {
                    TextButton(onClick = { errorMessageAuth = null }) {
                        Text("Cerrar")
                    }
                },
                title = { Text("Error") },
                text = { Text(errorMessageAuth!!) }
            )
        }
    }
}

// ================================
// FUNCIONES AUXILIARES
// ================================

/**
 * Crea el gradiente de fondo para la pantalla de login
 */
private fun createLoginGradient(): Brush {
    return Brush.verticalGradient(
        colors = listOf(
            Color(0xFF841A1E), // Color.fromRGBO(132, 26, 30, 1)
            Color(0xFF882727), // Color.fromRGBO(136, 39, 39, 1)
            Color(0xFFB70E21), // Color.fromRGBO(183, 14, 33, 1)
            Color(0xFFD80319), // Color.fromRGBO(216, 3, 25, 1)
            Color(0xFFE4001A)  // Color.fromRGBO(228, 0, 26, 1)
        ),
        startY = 0f,
        endY = Float.POSITIVE_INFINITY
    )
}

/**
 * Sección del logo y título de la aplicación
 */
@Composable
private fun AppLogoSection(screenWidth: Float) {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "logo",
        modifier = Modifier
            .padding(10.dp)
            .size((screenWidth / 2).dp)
    )
    
    Text(
        text = "Salvavidas",
        fontSize = 30.sp,
        fontFamily = comfortaaFamily,
        color = Color.White,
        fontWeight = FontWeight.Bold
    )
}

/**
 * Muestra la versión de la aplicación
 */
@Composable
fun AppVersionText() {
    val context = LocalContext.current
    val packageInfo = remember {
        context.packageManager.getPackageInfo(context.packageName, 0)
    }

    val versionName = packageInfo.versionName
    val versionCode = PackageInfoCompat.getLongVersionCode(packageInfo)

    Text(
        text = "Versión $versionName ($versionCode)",
        color = Color.White,
        fontSize = 12.sp
    )
}

/**
 * Componente tipo RadioListTile para aceptar términos y condiciones
 */
@Composable
fun RadioListTileComponent(
    title: String,
    isSelected: Boolean,
    onSelectedChange: (Boolean) -> Unit
) {
    val selected = remember { mutableStateOf(isSelected) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                selected.value = !selected.value
                onSelectedChange(selected.value)
            }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected.value,
            onClick = {
                selected.value = !selected.value
                onSelectedChange(selected.value)
            },
            modifier = Modifier.padding(end = 8.dp),
            colors = RadioButtonColors(
                selectedColor = Color.White,
                unselectedColor = Color.Gray,
                disabledSelectedColor = Color.Black,
                disabledUnselectedColor = Color.Black
            )
        )

        Text(
            text = title,
            style = TextStyle(
                color = Color.White,
                fontSize = 16.sp
            )
        )
    }
}

/**
 * Botón para mostrar términos y condiciones
 */
@Composable
fun ShowTermsButton(context: Context) {
    val uriHandler = LocalUriHandler.current

    TextButton(
        onClick = {
            uriHandler.openUri("https://gottret.com/salvavidas/sample-page/")
        }
    ) {
        Text(
            text = context.getString(R.string.show_terms),
            style = TextStyle(
                fontSize = 16.sp
            ),
            color = Color.White
        )
    }
}

/**
 * Botón de Google Sign-In personalizado
 */
@Composable
fun GoogleSignInButton(
    isEnabled: MutableState<Boolean>,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = isEnabled.value,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color.Black
        ),
        modifier = Modifier
            .padding(10.dp)
            .width(300.dp)
            .height(40.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_google),
                contentDescription = "Google Icon",
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = 8.dp)
            )
            Text(
                text = "Continuar con Google",
                fontWeight = FontWeight.Bold
            )
        }
    }
}



sealed interface AuthResponse {
    data object Success : AuthResponse
    data class Error(val message: String?) : AuthResponse
    data object UserCancelled : AuthResponse
}

/**
 * Maneja la respuesta de autenticación y determina el tipo de resultado
 */
private fun handleAuthError(exception: Exception): AuthResponse {
    return when {
        exception.message?.contains("cancelled by the user", ignoreCase = true) == true ||
        exception.message?.contains("cancelled", ignoreCase = true) == true -> {
            AuthResponse.UserCancelled
        }
        exception.message?.contains("network", ignoreCase = true) == true -> {
            AuthResponse.Error("Error de conexión. Verifica tu internet.")
        }
        else -> {
            AuthResponse.Error(exception.localizedMessage ?: "Error desconocido al iniciar sesión")
        }
    }
}

class AuthManager(
    private val context: Context
) {

    private val supabase = createSupabaseClient(
        supabaseUrl = "https://thhwhvukwyxdntknxlkf.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRoaHdodnVrd3l4ZG50a254bGtmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTQ4MzA4OTMsImV4cCI6MjA3MDQwNjg5M30.fjlzwPTM6XD_17m1ToKjmf-9Euv01TeKI31QpLq4h4U"
    ) {
        install(Auth)
    }

    fun signUpWithEmail(emailValue: String, passwordValue: String): Flow<AuthResponse> = flow {
        try {
            supabase.auth.signUpWith(Email) {
                email = emailValue
                password = passwordValue
            }

            emit(AuthResponse.Success)
        } catch (e: Exception) {
            emit(AuthResponse.Error(e.localizedMessage))
        }
    }

    fun signInWithEmail(emailValue: String, passwordValue: String): Flow<AuthResponse> = flow {
        try {
            supabase.auth.signInWith(Email) {
                email = emailValue
                password = passwordValue
            }
            emit(AuthResponse.Success)

        } catch (e: Exception) {
            emit(AuthResponse.Error(e.localizedMessage))
        }
    }

    fun createNonce(): String {
        val rawNonce = UUID.randomUUID().toString()
        val bytes = rawNonce.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)

        return digest.fold("") { str, it ->
            str + "%02x".format(it)
        }
    }

    fun loginGoogleUser(): Flow<AuthResponse> = flow {
        val hashedNonce = createNonce()

        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId("474944282389-0m9q6inbq0j6v8chti3b9h8u232ees4a.apps.googleusercontent.com")
            .setNonce(hashedNonce)
            .setAutoSelectEnabled(false)
            .setFilterByAuthorizedAccounts(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credentialManager = CredentialManager.create(context)

        try {
            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val googleIdTokenCredential = GoogleIdTokenCredential
                .createFrom(result.credential.data)

            val googleIdToken = googleIdTokenCredential.idToken

            supabase.auth.signInWith(IDToken) {
                idToken = googleIdToken
                provider = Google
            }

            emit(AuthResponse.Success)

        } catch (e: Exception) {
            Log.e("google", "Error en autenticación: ${e.localizedMessage}")
            emit(handleAuthError(e))
        }
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun SimpleComposablePreview() {
    LoginScreem {}
}
