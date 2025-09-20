package com.example.delivery.data.db.model.repository

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CarreraEntity::class, ConfigEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun carreraDao(): CarreraDao
    abstract fun configDao(): ConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "delivery.db"
                )

                    // IMPORTANTE: NO usar fallbackToDestructiveMigration() para no borrar datos.
                    // Cuando cambies el esquema, agrega .addMigrations(MIGRATION_1_2, MIGRATION_2_3, ...)
                    .build()
                    .also { INSTANCE = it }
            }

        // ───────────────────────────────────────────────────────────────────────────────
        // EJEMPLO de migración futura (deja comentado hasta que la necesites):
        //
        // val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
        //     override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        //         // Ejemplo: agregar columnas a la tabla 'carreras' con default 0 (no null)
        //         db.execSQL("ALTER TABLE carreras ADD COLUMN gasCost INTEGER NOT NULL DEFAULT 0")
        //         db.execSQL("ALTER TABLE carreras ADD COLUMN net INTEGER NOT NULL DEFAULT 0")
        //     }
        // }
        //
        // Y en el builder:
        // Room.databaseBuilder(context, AppDatabase::class.java, "delivery.db")
        //     .addMigrations(MIGRATION_1_2)
        //     .build()
        // ───────────────────────────────────────────────────────────────────────────────
    }
}