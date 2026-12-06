package com.example.quali.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.quali.data.remote.EnderecoCep
import com.example.quali.data.remote.ViaCep
import com.google.gson.JsonParseException
import java.io.IOException
import retrofit2.HttpException

private sealed interface EstadoConsultaCep {
    data object Inicial : EstadoConsultaCep
    data object Carregando : EstadoConsultaCep
    data class Pronto(val endereco: EnderecoCep, val cidadeUf: String) : EstadoConsultaCep
    data class Erro(val mensagem: String, val podeRepetir: Boolean) : EstadoConsultaCep
}

@Composable
internal fun ConsultaCep(habilitada: Boolean, aoUsarCidade: (String) -> Unit) {
    var cep by rememberSaveable { mutableStateOf("") }
    var cepSolicitado by remember { mutableStateOf<String?>(null) }
    var tentativa by remember { mutableIntStateOf(0) }
    var estado by remember { mutableStateOf<EstadoConsultaCep>(EstadoConsultaCep.Inicial) }
    var formatoInvalido by remember { mutableStateOf(false) }
    val foco = LocalFocusManager.current

    LaunchedEffect(cepSolicitado, tentativa) {
        val numero = cepSolicitado ?: return@LaunchedEffect
        estado = try {
            val endereco = ViaCep.servico.consultar(numero)
            val cidadeUf = endereco.cidadeUf
            when {
                endereco.erro == "true" -> EstadoConsultaCep.Erro(
                    "CEP não encontrado. Confira o número e tente outro.",
                    podeRepetir = false
                )
                cidadeUf == null -> EstadoConsultaCep.Erro(
                    "O ViaCEP não retornou cidade e UF. Tente novamente.",
                    podeRepetir = true
                )
                else -> EstadoConsultaCep.Pronto(endereco, cidadeUf)
            }
        } catch (_: HttpException) {
            EstadoConsultaCep.Erro(
                "O ViaCEP retornou um erro. Tente novamente.",
                podeRepetir = true
            )
        } catch (_: IOException) {
            EstadoConsultaCep.Erro(
                "Não foi possível conectar ao ViaCEP. Verifique sua internet.",
                podeRepetir = true
            )
        } catch (_: JsonParseException) {
            EstadoConsultaCep.Erro(
                "O ViaCEP enviou uma resposta inválida. Tente novamente.",
                podeRepetir = true
            )
        }
    }

    val consulta = estado
    val carregando = consulta == EstadoConsultaCep.Carregando
    val repetir = consulta is EstadoConsultaCep.Erro && consulta.podeRepetir

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = cep,
            onValueChange = { novoCep ->
                cep = novoCep
                cepSolicitado = null
                estado = EstadoConsultaCep.Inicial
                formatoInvalido = false
            },
            enabled = habilitada,
            label = { Text("CEP") },
            placeholder = { Text("Ex.: 92425-900") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = formatoInvalido,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = if (formatoInvalido) {
                { Text("Informe um CEP com oito dígitos.") }
            } else {
                null
            }
        )
        when (consulta) {
            EstadoConsultaCep.Inicial -> Unit
            EstadoConsultaCep.Carregando -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Consultando CEP…")
            }
            is EstadoConsultaCep.Erro -> Text(
                text = consulta.mensagem,
                color = MaterialTheme.colorScheme.error
            )
            is EstadoConsultaCep.Pronto -> {
                val ruaEBairro = listOfNotNull(
                    consulta.endereco.logradouro,
                    consulta.endereco.bairro
                ).filter { it.isNotBlank() }.joinToString(" · ")
                if (ruaEBairro.isNotEmpty()) Text(ruaEBairro)
                Text(consulta.cidadeUf, style = MaterialTheme.typography.titleSmall)
            }
        }
        Button(
            enabled = habilitada && !carregando,
            onClick = {
                val entrada = cep.trim()
                if (!entrada.matches(Regex("[0-9]{5}-?[0-9]{3}"))) {
                    formatoInvalido = true
                } else {
                    foco.clearFocus()
                    estado = EstadoConsultaCep.Carregando
                    cepSolicitado = entrada.replace("-", "")
                    tentativa++
                }
            }
        ) {
            Text(if (repetir) "Tentar de novo" else "Buscar CEP")
        }
        if (consulta is EstadoConsultaCep.Pronto) {
            Button(
                enabled = habilitada,
                onClick = { aoUsarCidade(consulta.cidadeUf) }
            ) {
                Text("Usar cidade na reposição")
            }
        }
    }
}
