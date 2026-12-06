package com.example.quali.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.preferenciasDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "preferencias_usuario"
)

/** Persiste a escolha de tema; null indica que o app deve seguir o tema do sistema. */
object PreferenciaTema {
    private val chaveTemaEscuro = booleanPreferencesKey("tema_escuro")

    fun observar(context: Context): Flow<Boolean?> =
        context.applicationContext.preferenciasDataStore.data.map { preferencias ->
            preferencias[chaveTemaEscuro]
        }

    suspend fun salvar(context: Context, temaEscuro: Boolean) {
        context.applicationContext.preferenciasDataStore.edit { preferencias ->
            preferencias[chaveTemaEscuro] = temaEscuro
        }
    }
}
