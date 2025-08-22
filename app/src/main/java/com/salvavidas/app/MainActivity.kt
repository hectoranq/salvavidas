package com.salvavidas.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.salvavidas.app.core.navigation.NavigationWrapper
import com.salvavidas.app.ui.theme.SalvavidasTheme
import com.google.firebase.auth.GoogleAuthProvider

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private val viewModel: MainViewModel by viewModels()
    private var shortcutId: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Configurar Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            //.requestIdToken(getString(R.string.default_web_client_id)) // ID de cliente OAuth 2.0
            .requestIdToken("1023338983981-i7omd0qmtoj8ofgckojvphrb570uckq0.apps.googleusercontent.com")
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)


        enableEdgeToEdge()

        addDynamicShortcuts()

        // Leer shortcut_id del intent inicial
        shortcutId = intent.getStringExtra("shortcut_id")

        setContent {
            SalvavidasTheme {
                NavigationWrapper(auth, googleSignInClient, shortcutId)
            }
        }
    }

    private fun addDynamicShortcuts() {
        val redShortcut = ShortcutInfoCompat.Builder(applicationContext, "boton_rojo")
            .setShortLabel("Boton rojo")
            .setLongLabel("Boton rojo")
            .setIcon(IconCompat.createWithResource(applicationContext, R.drawable.security_red)) // 🔴 ícono rojo
            .setIntent(Intent(applicationContext, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                putExtra("shortcut_id", "boton_rojo")
            })
            .build()

        val yellowShortcut = ShortcutInfoCompat.Builder(applicationContext, "boton_amarillo")
            .setShortLabel("Boton amarillo")
            .setLongLabel("Boton amarillo")
            .setIcon(IconCompat.createWithResource(applicationContext, R.drawable.security_yellow)) // 🟡 ícono amarillo
            .setIntent(Intent(applicationContext, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                putExtra("shortcut_id", "boton_amarillo")
            })
            .build()

        val greenShortcut = ShortcutInfoCompat.Builder(applicationContext, "boton_verde")
            .setShortLabel("Boton verde")
            .setLongLabel("Boton verde")
            .setIcon(IconCompat.createWithResource(applicationContext, R.drawable.security_green)) // 🟢 ícono verde
            .setIntent(Intent(applicationContext, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                putExtra("shortcut_id", "boton_verde")
            })
            .build()

        val blueShortcut = ShortcutInfoCompat.Builder(applicationContext, "boton_azul")
            .setShortLabel("Boton azul")
            .setLongLabel("Boton azul")
            .setIcon(IconCompat.createWithResource(applicationContext, R.drawable.security_blue)) // 🔵 ícono azul
            .setIntent(Intent(applicationContext, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                putExtra("shortcut_id", "boton_azul")
            })
            .build()

        // Establece todos los shortcuts dinámicos de una vez
        ShortcutManagerCompat.setDynamicShortcuts(applicationContext, listOf(
            redShortcut,
            yellowShortcut,
            greenShortcut,
            blueShortcut
        ))
    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            when(intent.getStringExtra("shortcut_id")) {
                "static" -> viewModel.onShortcutClicked(ShortcutType.STATIC)
                "dynamic" -> viewModel.onShortcutClicked(ShortcutType.DYNAMIC)
                "pinned" -> viewModel.onShortcutClicked(ShortcutType.PINNED)
            }
        }
    }
}
