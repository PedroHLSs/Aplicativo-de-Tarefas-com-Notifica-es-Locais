package com.example.todoreminder.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Cria um DataStore único ligado ao Context da aplicação.
private val Context.dataStore by preferencesDataStore(name = "configuracoes")

/**
 * Salva e lê a preferência de tema (claro/escuro) do usuário.
 * O estado escolhido é mantido mesmo após fechar o aplicativo.
 */
class ThemePreferences(private val context: Context) {

    companion object {
        private val DARK_MODE = booleanPreferencesKey("modo_escuro")
    }

    /** Fluxo que emite "true" quando o modo escuro está ativo. Padrão: false (claro). */
    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[DARK_MODE] ?: false }

    /** Salva a nova preferência de tema. */
    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[DARK_MODE] = enabled }
    }
}
