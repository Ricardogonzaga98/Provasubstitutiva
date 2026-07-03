package com.cesumar.controlemedicamentos.data

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Combina um medicamento com todos os seus horários de uso cadastrados.
 * Usado para exibir a lista principal, onde cada medicamento pode ter
 * uma ou mais tomadas ao longo do dia.
 */
data class MedicamentoComHorarios(
    @Embedded val medicamento: Medicamento,

    @Relation(parentColumn = "id", entityColumn = "medicamentoId")
    val horarios: List<Horario>
)
