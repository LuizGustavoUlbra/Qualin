package com.example.quali.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// Cada reposição é uma linha. A foto fica em um arquivo privado do app.
@Entity(tableName = "reposicoes")
data class RegistroReposicao(
    val codigo: String,
    val descricao: String,
    val quantidade: Int,
    val motivo: String,
    val registradoEm: Long = System.currentTimeMillis(),
    val caminhoFoto: String? = null,
    val cidadeUf: String? = null,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Dao
interface RegistroReposicaoDao {
    @Query("SELECT * FROM reposicoes ORDER BY registradoEm DESC, id DESC")
    fun listarTodos(): Flow<List<RegistroReposicao>>

    @Insert
    suspend fun inserir(registro: RegistroReposicao): Long

    @Query("DELETE FROM reposicoes WHERE id = :id")
    suspend fun apagar(id: Long)
}

@Database(entities = [RegistroReposicao::class], version = 1, exportSchema = false)
abstract class BancoDeDados : RoomDatabase() {
    abstract fun reposicoes(): RegistroReposicaoDao

    companion object {
        @Volatile
        private var instancia: BancoDeDados? = null

        fun obter(contexto: Context): BancoDeDados =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    BancoDeDados::class.java,
                    "quali.db"
                ).build().also { instancia = it }
            }
    }
}
