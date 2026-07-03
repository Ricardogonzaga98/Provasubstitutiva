package com.cesumar.controlemedicamentos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/**
 * Operações de acesso ao banco de dados local para os horários de uso
 * de cada medicamento (um medicamento pode ter vários horários por dia).
 */
@Dao
interface HorarioDao {

    @Query("SELECT * FROM horarios WHERE medicamentoId = :medicamentoId ORDER BY horario ASC")
    suspend fun listarPorMedicamento(medicamentoId: Long): List<Horario>

    @Insert
    suspend fun inserirTodos(horarios: List<Horario>)

    @Update
    suspend fun atualizar(horario: Horario)

    @Query("DELETE FROM horarios WHERE medicamentoId = :medicamentoId")
    suspend fun excluirPorMedicamento(medicamentoId: Long)
}
