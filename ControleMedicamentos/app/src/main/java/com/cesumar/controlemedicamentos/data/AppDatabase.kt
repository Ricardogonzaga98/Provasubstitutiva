package com.cesumar.controlemedicamentos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Banco de dados local do aplicativo.
 *
 * Utiliza o padrão Singleton para garantir que exista apenas uma
 * instância do banco durante todo o ciclo de vida do app, evitando
 * problemas de concorrência e consumo desnecessário de memória.
 */
@Database(entities = [Medicamento::class, Horario::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicamentoDao(): MedicamentoDao
    abstract fun horarioDao(): HorarioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "controle_medicamentos_db"
                )
                    // Introdução da tabela de horários (múltiplos horários por
                    // medicamento); como o app ainda não está em produção,
                    // recriar o banco é mais simples que escrever uma migração.
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}
