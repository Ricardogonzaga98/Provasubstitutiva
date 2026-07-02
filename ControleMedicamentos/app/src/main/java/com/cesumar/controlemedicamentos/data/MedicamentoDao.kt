package com.cesumar.controlemedicamentos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Operações de acesso ao banco de dados local (SQLite via Room)
 * para a tabela de medicamentos.
 */
@Dao
interface MedicamentoDao {

    // Retorna a lista de medicamentos ordenada por horário.
    // Usamos Flow para que a tela seja atualizada automaticamente
    // sempre que os dados mudarem.
    @Query("SELECT * FROM medicamentos ORDER BY horario ASC")
    fun listarTodos(): Flow<List<Medicamento>>

    @Query("SELECT * FROM medicamentos WHERE id = :id")
    suspend fun buscarPorId(id: Long): Medicamento?

    @Insert
    suspend fun inserir(medicamento: Medicamento): Long

    @Update
    suspend fun atualizar(medicamento: Medicamento)

    @Delete
    suspend fun excluir(medicamento: Medicamento)
}
