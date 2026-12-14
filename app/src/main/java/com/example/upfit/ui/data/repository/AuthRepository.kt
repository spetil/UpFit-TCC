package com.example.upfit.ui.data.repository

import com.example.upfit.ui.data.api.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AuthRepository {
    // Cadastrar
    suspend fun cadastrar(email: String, senha: String): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.auth.signUpWith(Email) {
                this.email = email
                this.password = senha
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Login
    suspend fun login(email: String, senha: String): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.auth.signInWith(Email) {
                this.email = email
                this.password = senha
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    // Login com o Google

    //corrigir login ao efetuar login não esta redirecionando para as perguntas do usuario
    // Login com o Google
    suspend fun loginComGoogle(context: android.content.Context): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.auth.signInWith(
                provider = io.github.jan.supabase.auth.providers.Google,
                redirectUrl = "upfit://login-callback"
            )

            // TRAVA: Só retorna 'true' se o usuário realmente concluiu a sessão no Supabase
            val usuarioAutenticado = SupabaseClient.client.auth.currentUserOrNull() != null
            usuarioAutenticado
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Sair
    suspend fun logout() = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}