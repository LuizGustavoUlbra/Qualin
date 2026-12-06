package com.example.quali

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.quali.data.preferences.PreferenciaTema
import com.example.quali.ui.navigation.AppNavigation
import com.example.quali.ui.theme.QualiTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val temaDoSistema = isSystemInDarkTheme()
            val temaSalvo by remember(context) {
                PreferenciaTema.observar(context)
            }.collectAsState(initial = null)
            val temaEscuro = temaSalvo ?: temaDoSistema
            val escopo = rememberCoroutineScope()

            QualiTheme(darkTheme = temaEscuro) {
                AppNavigation(
                    temaEscuro = temaEscuro,
                    onAlternarTema = {
                        escopo.launch {
                            PreferenciaTema.salvar(context, !temaEscuro)
                        }
                    }
                )
            }
        }
    }
}
