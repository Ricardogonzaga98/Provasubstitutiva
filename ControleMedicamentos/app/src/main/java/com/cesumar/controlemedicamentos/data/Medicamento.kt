package com.cesumar.controlemedicamentos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa um medicamento cadastrado pelo usuário.
 *
 * Os horários de uso (um ou mais por dia) ficam na tabela relacionada
 * [Horario], já que um medicamento pode ter várias tomadas ao longo do dia.
 */
@Entity(tableName = "medicamentos")
data class Medicamento(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nome: String,

    val dosagem: String
)
