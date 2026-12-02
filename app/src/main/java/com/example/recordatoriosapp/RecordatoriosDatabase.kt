
package com.example.recordatoriosapp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Define la base de datos local de recordatorios
@Database(
    entities = [RecordatorioEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RecordatoriosDatabase : RoomDatabase() {

    // Permite acceder a las operaciones del DAO
    abstract fun recordatorioDao(): RecordatorioDao

    companion object {

        // Mantiene una unica instancia de la base de datos
        @Volatile
        private var INSTANCE: RecordatoriosDatabase? = null

        fun obtenerInstancia(
            context: Context
        ): RecordatoriosDatabase {

            return INSTANCE ?: synchronized(this) {

                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    RecordatoriosDatabase::class.java,
                    "recordatorios_database"
                ).build()

                INSTANCE = instancia
                instancia
            }
        }
    }
}


