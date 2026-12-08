package com.example.recordatoriosapp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Define la base de datos local de recordatorios
@Database(
    entities = [RecordatorioEntity::class],
    version = 2,
    exportSchema = false
)
abstract class RecordatoriosDatabase : RoomDatabase() {

    // Permite acceder a las operaciones del DAO
    abstract fun recordatorioDao(): RecordatorioDao

    companion object {

        @Volatile
        private var INSTANCE: RecordatoriosDatabase? = null

        // Migra la base de datos sin eliminar registros
        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(database: SupportSQLiteDatabase) {

                database.execSQL(
                    "ALTER TABLE recordatorios ADD COLUMN usuarioUid TEXT"
                )

                database.execSQL(
                    "ALTER TABLE recordatorios ADD COLUMN idRemoto TEXT"
                )

                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                            "index_recordatorios_usuarioUid_idRemoto " +
                            "ON recordatorios (usuarioUid, idRemoto)"
                )
            }
        }

        // Mantiene una unica instancia de la base de datos
        fun obtenerInstancia(
            context: Context
        ): RecordatoriosDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RecordatoriosDatabase::class.java,
                    "recordatorios_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}