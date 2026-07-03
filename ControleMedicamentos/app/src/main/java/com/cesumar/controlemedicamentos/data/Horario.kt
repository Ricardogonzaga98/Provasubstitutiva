package com.cesumar.controlemedicamentos.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Um horário de uso de um medicamento (um medicamento pode ter vários,
 * ex: 08:00, 14:00 e 20:00). Guarda também se já foi marcado como
 * "tomado" nesse horário no dia atual.
 */
@Entity(
    tableName = "horarios",
    foreignKeys = [
        ForeignKey(
            entity = Medicamento::class,
            parentColumns = ["id"],
            childColumns = ["medicamentoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicamentoId")]
)
data class Horario(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val medicamentoId: Long,

    // Horário armazenado como texto no formato HH:mm (ex: "08:30")
    val horario: String,

    // Indica se o usuário já marcou este horário como tomado hoje
    val tomado: Boolean = false,

    // Guarda a data (yyyy-MM-dd) em que foi marcado como tomado,
    // usada para reiniciar o status automaticamente em um novo dia.
    val dataUltimoTomado: String? = null
)
