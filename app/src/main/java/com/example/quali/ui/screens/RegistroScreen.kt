package com.example.quali.ui.screens

import android.Manifest
import android.database.sqlite.SQLiteException
import android.location.Address
import android.location.Geocoder
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.launch
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.location.FusedLocationProviderClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private enum class CampoReposicao {
    CODIGO,
    DESCRICAO,
    QUANTIDADE,
    MOTIVO
}

private data class ErroReposicao(
    val campo: CampoReposicao,
    val mensagem: String
)

private fun validarReposicao(
    codigo: String,
    descricao: String,
    quantidade: String,
    motivo: String
): ErroReposicao? {
    val quantidadeNumero = quantidade.toIntOrNull()

    return when {
        codigo.isBlank() -> ErroReposicao(CampoReposicao.CODIGO, "Informe o código da peça.")
        descricao.isBlank() -> ErroReposicao(CampoReposicao.DESCRICAO, "Informe a descrição da peça.")
        quantidadeNumero == null -> ErroReposicao(
            CampoReposicao.QUANTIDADE,
            "Digite a quantidade usando apenas números inteiros."
        )
        quantidadeNumero <= 0 -> ErroReposicao(
            CampoReposicao.QUANTIDADE,
            "A quantidade precisa ser maior que zero."
        )
        motivo.isBlank() -> ErroReposicao(CampoReposicao.MOTIVO, "Informe o motivo da reposição.")
        else -> null
    }
}

@Composable
fun RegistroScreen(
    onRegistrar: suspend (
        codigo: String,
        descricao: String,
        quantidade: Int,
        motivo: String,
        foto: android.graphics.Bitmap?,
        cidadeUf: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val clienteLocalizacao = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }
    var foto by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var cidadeUf by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarConsultaCep by rememberSaveable { mutableStateOf(false) }
    var idBuscaGps by remember { mutableIntStateOf(0) }
    var estadoLocalizacao by rememberSaveable { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { imagem ->
        if (imagem != null) foto = imagem
    }

    fun buscarLocalizacaoGps() {
        val buscaAtual = ++idBuscaGps
        obterLocalizacaoAtual(clienteLocalizacao) { local ->
            if (buscaAtual != idBuscaGps) return@obterLocalizacaoAtual
            if (local == null) {
                estadoLocalizacao = "Não foi possível obter a localização. Você ainda pode registrar."
            } else {
                estadoLocalizacao = "Identificando cidade e estado..."
                obterCidadeUf(context, local) { resultado ->
                    if (buscaAtual != idBuscaGps) return@obterCidadeUf
                    if (resultado == null) {
                        estadoLocalizacao = "Não foi possível identificar Cidade - UF. Você ainda pode registrar."
                    } else {
                        cidadeUf = resultado
                        estadoLocalizacao = "Localização adicionada."
                    }
                }
            }
        }
    }

    val permissaoLocalizacaoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permitiu ->
        if (permitiu) {
            buscarLocalizacaoGps()
        } else {
            estadoLocalizacao = "Permissão negada. Você ainda pode registrar sem localização."
        }
    }
    var codigo by rememberSaveable { mutableStateOf("") }
    var descricao by rememberSaveable { mutableStateOf("") }
    var quantidade by rememberSaveable { mutableStateOf("") }
    var motivo by rememberSaveable { mutableStateOf("") }
    var tentouRegistrar by rememberSaveable { mutableStateOf(false) }
    var registroSalvo by rememberSaveable { mutableStateOf(false) }
    var salvando by remember { mutableStateOf(false) }
    var falhaAoSalvar by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    val erro = if (tentouRegistrar) {
        validarReposicao(codigo, descricao, quantidade, motivo)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "CONTROLE DE QUALIDADE",
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Nova reposição",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Informe os dados da peça que precisa ser reposta.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

        if (erro != null) {
            AvisoDeErro(mensagem = erro.mensagem)
        }
        if (falhaAoSalvar) {
            AvisoDeErro(mensagem = "Não foi possível salvar a reposição. Tente novamente.")
        }
        if (registroSalvo) {
            AvisoDeSucesso()
        }

        CampoReposicao(
            value = codigo,
            onValueChange = { codigo = it; registroSalvo = false },
            label = "Código da peça",
            placeholder = "Ex.: PEC-001",
            campo = CampoReposicao.CODIGO,
            habilitado = !salvando,
            erro = erro
        )
        CampoReposicao(
            value = descricao,
            onValueChange = { descricao = it; registroSalvo = false },
            label = "Descrição",
            placeholder = "Ex.: Suporte lateral",
            campo = CampoReposicao.DESCRICAO,
            habilitado = !salvando,
            erro = erro
        )
        CampoReposicao(
            value = quantidade,
            onValueChange = { quantidade = it; registroSalvo = false },
            label = "Quantidade",
            placeholder = "Ex.: 2",
            campo = CampoReposicao.QUANTIDADE,
            habilitado = !salvando,
            erro = erro,
            keyboardType = KeyboardType.Number
        )
        CampoReposicao(
            value = motivo,
            onValueChange = { motivo = it; registroSalvo = false },
            label = "Motivo da reposição",
            placeholder = "Ex.: Peça danificada",
            campo = CampoReposicao.MOTIVO,
            habilitado = !salvando,
            erro = erro,
            singleLine = false
        )

        Text(
            text = "Complementos opcionais",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { cameraLauncher.launch(null) },
                enabled = !salvando,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (foto == null) "Tirar foto" else "Refazer foto")
            }
            Button(
                enabled = !salvando,
                onClick = {
                    val jaPermitida = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (jaPermitida) {
                        buscarLocalizacaoGps()
                    } else {
                        permissaoLocalizacaoLauncher.launch(
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Localização")
            }
        }

        foto?.let { imagem ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Foto adicionada",
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = { foto = null }, enabled = !salvando) {
                    Text("Remover foto")
                }
            }
            Image(
                bitmap = imagem.asImageBitmap(),
                contentDescription = "Foto da reposição",
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )
        }
        if (estadoLocalizacao.isNotBlank()) {
            Text(
                text = estadoLocalizacao,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
        cidadeUf?.let { local ->
            Text(
                text = local,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedButton(
            onClick = { mostrarConsultaCep = !mostrarConsultaCep },
            enabled = !salvando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (mostrarConsultaCep) "Fechar busca por CEP" else "Buscar localização por CEP")
        }
        if (mostrarConsultaCep) {
            ConsultaCep(habilitada = !salvando) { cidadeConsultada ->
                idBuscaGps++
                cidadeUf = cidadeConsultada
                estadoLocalizacao = "Localização adicionada pelo CEP."
                mostrarConsultaCep = false
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            enabled = !salvando,
            onClick = {
                if (salvando) return@Button
                tentouRegistrar = true
                registroSalvo = false
                falhaAoSalvar = false
                val erroAoEnviar = validarReposicao(codigo, descricao, quantidade, motivo)
                if (erroAoEnviar == null) {
                    salvando = true
                    escopo.launch {
                        try {
                            onRegistrar(
                                codigo.trim(),
                                descricao.trim(),
                                quantidade.toInt(),
                                motivo.trim(),
                                foto,
                                cidadeUf
                            )
                            codigo = ""
                            descricao = ""
                            quantidade = ""
                            motivo = ""
                            foto = null
                            idBuscaGps++
                            cidadeUf = null
                            estadoLocalizacao = ""
                            mostrarConsultaCep = false
                            tentouRegistrar = false
                            registroSalvo = true
                        } catch (_: IOException) {
                            falhaAoSalvar = true
                        } catch (_: SQLiteException) {
                            falhaAoSalvar = true
                        } finally {
                            salvando = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(text = if (salvando) "Salvando…" else "Registrar reposição")
        }
    }
}

@Composable
private fun AvisoDeSucesso() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(24.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "✓",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Reposição registrada",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "O registro foi salvo no histórico deste aparelho.",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun CampoReposicao(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    campo: CampoReposicao,
    erro: ErroReposicao?,
    singleLine: Boolean = true,
    habilitado: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val mensagemDeErro = erro?.takeIf { it.campo == campo }?.mensagem

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = habilitado,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        isError = mensagemDeErro != null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = mensagemDeErro?.let { mensagem ->
            {
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        trailingIcon = if (mensagemDeErro != null) {
            { IndicadorDeErro() }
        } else {
            null
        }
    )
}

@Composable
private fun AvisoDeErro(mensagem: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IndicadorDeErro()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Confira os dados informados",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun IndicadorDeErro() {
    Surface(
        modifier = Modifier.size(24.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.error
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "!",
                color = MaterialTheme.colorScheme.onError,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@SuppressLint("MissingPermission")
private fun obterLocalizacaoAtual(
    cliente: FusedLocationProviderClient,
    aoObter: (Location?) -> Unit
) {
    cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener(aoObter)
        .addOnFailureListener { aoObter(null) }
}

private fun obterCidadeUf(
    context: Context,
    localizacao: Location,
    aoObter: (String?) -> Unit
) {
    if (!Geocoder.isPresent()) {
        aoObter(null)
        return
    }

    val geocoder = Geocoder(context, Locale.forLanguageTag("pt-BR"))
    try {
        geocoder.getFromLocation(
            localizacao.latitude,
            localizacao.longitude,
            1,
            object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) {
                    val endereco = addresses.firstOrNull()
                    val cidade = endereco?.locality ?: endereco?.subAdminArea
                    val regiao = endereco?.adminArea?.let { area ->
                        siglaDoEstado(area) ?: area
                    }

                    aoObter(
                        when {
                            !cidade.isNullOrBlank() && !regiao.isNullOrBlank() ->
                                "$cidade - $regiao"
                            !cidade.isNullOrBlank() -> cidade
                            else -> null
                        }
                    )
                }

                override fun onError(errorMessage: String?) {
                    aoObter(null)
                }
            }
        )
    } catch (_: IllegalArgumentException) {
        aoObter(null)
    }
}

private fun siglaDoEstado(estado: String): String? {
    val siglas = mapOf(
        "acre" to "AC",
        "alagoas" to "AL",
        "amapá" to "AP",
        "amazonas" to "AM",
        "bahia" to "BA",
        "ceará" to "CE",
        "distrito federal" to "DF",
        "espírito santo" to "ES",
        "goiás" to "GO",
        "maranhão" to "MA",
        "mato grosso" to "MT",
        "mato grosso do sul" to "MS",
        "minas gerais" to "MG",
        "pará" to "PA",
        "paraíba" to "PB",
        "paraná" to "PR",
        "pernambuco" to "PE",
        "piauí" to "PI",
        "rio de janeiro" to "RJ",
        "rio grande do norte" to "RN",
        "rio grande do sul" to "RS",
        "rondônia" to "RO",
        "roraima" to "RR",
        "santa catarina" to "SC",
        "são paulo" to "SP",
        "sergipe" to "SE",
        "tocantins" to "TO"
    )
    val valor = estado.trim()
    return if (valor.length == 2) valor.uppercase(Locale.ROOT)
    else siglas[valor.lowercase(Locale.forLanguageTag("pt-BR"))]
}
