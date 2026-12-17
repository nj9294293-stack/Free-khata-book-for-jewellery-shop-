package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [KhataEntryEntity::class, PaymentEntity::class],
    version = 2,
    exportSchema = false
)
abstract class KhataDatabase : RoomDatabase() {
    abstract fun khataDao(): KhataDao

    companion object {
        @Volatile
        private var INSTANCE: KhataDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN ratePerGram REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN makingChargeAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN wastageAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN gstAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN gstIncluded INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN rateCalculationSummary TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): KhataDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KhataDatabase::class.java,
                    "abhishek_jewellers_khata.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
