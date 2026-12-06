package com.example.quali.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.quali.data.local.RegistroReposicao
import com.example.quali.data.local.RegistroReposicaoDao
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class RepositorioHistorico(contexto: Context, private val dao: RegistroReposicaoDao) {
    private val arquivos = contexto.applicationContext.filesDir

    fun listar() = dao.listarTodos()

    suspend fun salvar(registro: RegistroReposicao, foto: Bitmap?) {
        if (foto == null) {
            dao.inserir(registro)
            return
        }

        // Depois de começar a gravar a foto, conclui o cadastro mesmo se a tela fechar.
        withContext(Dispatchers.IO + NonCancellable) {
            val pasta = File(arquivos, "fotos-reposicoes")
            if (!pasta.mkdirs() && !pasta.isDirectory) {
                throw IOException("Não foi possível criar a pasta das fotos.")
            }
            val arquivo = File.createTempFile("reposicao-", ".jpg", pasta)
            var salvo = false
            try {
                arquivo.outputStream().use { saida ->
                    if (!foto.compress(Bitmap.CompressFormat.JPEG, 90, saida)) {
                        throw IOException("Não foi possível gravar a foto.")
                    }
                }
                dao.inserir(registro.copy(caminhoFoto = "fotos-reposicoes/${arquivo.name}"))
                salvo = true
            } finally {
                if (!salvo) arquivo.delete()
            }
        }
    }
}
