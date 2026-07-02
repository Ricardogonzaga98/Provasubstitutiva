package com.cesumar.controlemedicamentos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa um medicamento cadastrado pelo usuário.
 *
 * Cada registro guarda o nome, a dosagem, o horário de uso (formato HH:mm)
 * e se o medicamento já foi marcado como "tomado" no dia atual.
 */
@Entity(tableName = "medicamentos")
data class Medicamento(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nome: String,

    val dosagem: String,

    // Horário armazenado como texto no formato HH:mm (ex: "08:30")
    val horario: String,

    // Indica se o usuário já marcou este medicamento como tomado hoje
    val tomado: Boolean = false,

    // Guarda a data (yyyy-MM-dd) em que o medicamento foi marcado como tomado,
    // usada para reiniciar o status automaticamente em um novo dia.
    val dataUltimoTomado: String? = null
)
