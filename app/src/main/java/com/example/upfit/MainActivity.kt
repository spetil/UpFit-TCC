package com.example.upfit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.upfit.ui.data.api.SupabaseClient
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.navigation.AppNavHost
import com.example.upfit.ui.theme.ThemeController
import com.example.upfit.ui.theme.UpFitTheme
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.status.SessionStatus

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SupabaseClient.client.handleDeeplinks(intent)

        setContent {
            val sessionStatus by SupabaseClient.client.auth.sessionStatus.collectAsState()

            LaunchedEffect(sessionStatus) {
                if (sessionStatus is SessionStatus.Authenticated) {
                    val perfil = SupabaseRepository.obterPerfil()
                    if (perfil.id.isNotBlank()) {
                        ThemeController.temaAtual = perfil.tema
                    }
                }
            }

            val usarTemaEscuro = when (ThemeController.temaAtual) {
                "CLARO" -> false
                "ESCURO" -> true
                else -> isSystemInDarkTheme()
            }

            UpFitTheme(
                darkTheme = usarTemaEscuro,
                dynamicColor = false
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                    AppNavHost()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        SupabaseClient.client.handleDeeplinks(intent)
    }
}