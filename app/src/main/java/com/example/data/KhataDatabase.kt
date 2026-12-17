package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [KhataEntryEntity::class, PaymentEntity::class, BillItemEntity::class],
    version = 3,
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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN subtotalAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN discountType TEXT NOT NULL DEFAULT 'FLAT'")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN discountValue REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN dueReminderDateMillis INTEGER")
                db.execSQL("ALTER TABLE khata_entries ADD COLUMN dueReminderNote TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bill_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        entryId INTEGER NOT NULL,
                        itemName TEXT NOT NULL,
                        purity TEXT NOT NULL,
                        netWeightGrams REAL NOT NULL,
                        ratePerGram REAL NOT NULL,
                        wastagePercent REAL NOT NULL,
                        wastageAmount REAL NOT NULL,
                        makingType TEXT NOT NULL,
                        makingValue REAL NOT NULL,
                        makingChargeAmount REAL NOT NULL,
                        metalPrice REAL NOT NULL,
                        itemTotal REAL NOT NULL,
                        FOREIGN KEY(entryId) REFERENCES khata_entries(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bill_items_entryId ON bill_items(entryId)")
            }
        }

        fun getInstance(context: Context): KhataDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KhataDatabase::class.java,
                    "abhishek_jewellers_khata.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
