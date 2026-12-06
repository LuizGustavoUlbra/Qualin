package com.example.quali.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

internal data class EnderecoCep(
    val logradouro: String?,
    val bairro: String?,
    val localidade: String?,
    val uf: String?,
    val erro: String?
) {
    val cidadeUf: String?
        get() {
            val cidade = localidade?.takeIf { it.isNotBlank() } ?: return null
            val estado = uf?.takeIf { it.isNotBlank() } ?: return null
            return "$cidade - $estado"
        }
}

internal interface ServicoViaCep {
    @GET("ws/{cep}/json/")
    suspend fun consultar(@Path("cep") cep: String): EnderecoCep
}

internal object ViaCep {
    val servico: ServicoViaCep by lazy {
        Retrofit.Builder()
            .baseUrl("https://viacep.com.br/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServicoViaCep::class.java)
    }
}
