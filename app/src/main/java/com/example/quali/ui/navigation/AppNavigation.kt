package com.example.quali.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quali.R
import com.example.quali.data.local.BancoDeDados
import com.example.quali.data.local.RegistroReposicao
import com.example.quali.data.repository.RepositorioHistorico
import com.example.quali.ui.screens.HistoricoScreen
import com.example.quali.ui.screens.RegistroScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(temaEscuro: Boolean, onAlternarTema: () -> Unit) {
    val navController = rememberNavController()
    val contexto = LocalContext.current.applicationContext
    val repositorio = remember(contexto) {
        RepositorioHistorico(contexto, BancoDeDados.obter(contexto).reposicoes())
    }
    val registros by remember(repositorio) { repositorio.listar() }
        .collectAsState(initial = emptyList())
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    val estaNoHistorico = rotaAtual?.startsWith(RotasQuali.HISTORICO) == true

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (estaNoHistorico) "Histórico de reposições" else "Controle de qualidade",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onAlternarTema) {
                        Icon(
                            imageVector = if (temaEscuro) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (temaEscuro) "Ativar tema claro" else "Ativar tema escuro"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            BarraDeNavegacao(
                historicoSelecionado = estaNoHistorico,
                onSelecionarRegistro = {
                    navController.navegarParaAba(RotasQuali.REGISTRO)
                },
                onSelecionarHistorico = {
                    navController.navegarParaAba(RotasQuali.HISTORICO)
                }
            )
        }
    ) { innerPadding ->
//Bloco 6
        NavHost(
            navController = navController,
            startDestination = RotasQuali.REGISTRO,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RotasQuali.REGISTRO) {
//Bloco 7
                RegistroScreen { codigo, descricao, quantidade, motivo, foto, cidadeUf ->
                    repositorio.salvar(
                        registro = RegistroReposicao(
                            codigo = codigo,
                            descricao = descricao,
                            quantidade = quantidade,
                            motivo = motivo,
                            cidadeUf = cidadeUf
                        ),
                        foto = foto
                    )
                }
            }

            composable(
                route = RotasQuali.ROTA_HISTORICO_COM_ARGUMENTO,
                arguments = listOf(
                    navArgument(RotasQuali.ARGUMENTO_REGISTRO_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entrada ->
                val registroId = entrada.arguments
                    ?.getString(RotasQuali.ARGUMENTO_REGISTRO_ID)?.toLongOrNull()
//Bloco 8
                HistoricoScreen(
                    registros = registros,
                    registroIdDaRota = registroId,
                    onSelecionarRegistro = { id ->
                        navController.navigate(RotasQuali.historico(id)) {
                            launchSingleTop = true
                        }
                    },
                    onNovaReposicao = {
                        navController.navegarParaAba(RotasQuali.REGISTRO)
                    }
                )
            }
        }
    }
}
//Bloco 9
private fun NavHostController.navegarParaAba(rota: String) {
    navigate(rota) {
        popUpTo(RotasQuali.REGISTRO) {
            inclusive = false
        }
        launchSingleTop = true
    }
}
//Bloco 10
@Composable
private fun BarraDeNavegacao(
    historicoSelecionado: Boolean,
    onSelecionarRegistro: () -> Unit,
    onSelecionarHistorico: () -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = !historicoSelecionado,
            onClick = onSelecionarRegistro,
            icon = {
                IconeDeDestino(historico = false)
            },
            label = { Text("Registrar") },
            colors = coresDaBarra()
        )
        NavigationBarItem(
            selected = historicoSelecionado,
            onClick = onSelecionarHistorico,
            icon = {
                IconeDeDestino(historico = true)
            },
            label = { Text("Histórico") },
            colors = coresDaBarra()
        )
    }
}

@Composable
private fun coresDaBarra() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun IconeDeDestino(historico: Boolean) {
    Icon(
        imageVector = if (historico) Icons.Filled.History else Icons.AutoMirrored.Filled.Assignment,
        contentDescription = null
    )
}
