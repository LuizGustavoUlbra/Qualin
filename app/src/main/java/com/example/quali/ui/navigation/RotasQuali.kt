package com.example.quali.ui.navigation

object RotasQuali {
    const val REGISTRO = "registro"
    const val HISTORICO = "historico"
    const val ARGUMENTO_REGISTRO_ID = "registroId"
    const val ROTA_HISTORICO_COM_ARGUMENTO = "historico?registroId={registroId}"

    fun historico(registroId: Long): String = "$HISTORICO?$ARGUMENTO_REGISTRO_ID=$registroId"
}
