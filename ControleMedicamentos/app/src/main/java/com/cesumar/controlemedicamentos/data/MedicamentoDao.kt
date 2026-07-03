package com.cesumar.controlemedicamentos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Operações de acesso ao banco de dados local (SQLite via Room)
 * para a tabela de medicamentos.
 */
@Dao
interface MedicamentoDao {

    // Retorna os medicamentos junto com seus horários de uso.
    // Usamos Flow para que a tela seja atualizada automaticamente
    // sempre que os dados mudarem.
    @Transaction
    @Query("SELECT * FROM medicamentos ORDER BY nome ASC")
    fun listarComHorarios(): Flow<List<MedicamentoComHorarios>>

    @Query("SELECT * FROM medicamentos WHERE id = :id")
    suspend fun buscarPorId(id: Long): Medicamento?

    @Insert
    suspend fun inserir(medicamento: Medicamento): Long

    @Update
    suspend fun atualizar(medicamento: Medicamento)

    @Delete
    suspend fun excluir(medicamento: Medicamento)
}
