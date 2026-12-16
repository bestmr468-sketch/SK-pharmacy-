package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.BatchDao
import com.example.data.local.dao.MedicineDao
import com.example.data.local.dao.SalesDao
import com.example.data.local.dao.SettingsDao
import com.example.data.local.dao.ShelfDao
import com.example.data.local.entity.AppSettings
import com.example.data.local.entity.Medicine
import com.example.data.local.entity.MedicineBatch
import com.example.data.local.entity.PriceHistory
import com.example.data.local.entity.SaleLineItem
import com.example.data.local.entity.SaleTransaction
import com.example.data.local.entity.Shelf

@Database(
    entities = [
        Shelf::class,
        Medicine::class,
        MedicineBatch::class,
        PriceHistory::class,
        SaleTransaction::class,
        SaleLineItem::class,
        AppSettings::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class PharmacyDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun shelfDao(): ShelfDao
    abstract fun batchDao(): BatchDao
    abstract fun salesDao(): SalesDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: PharmacyDatabase? = null

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE medicines ADD COLUMN strengthValue TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE medicines ADD COLUMN strengthUnit TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE medicines ADD COLUMN packageSize TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE medicines ADD COLUMN purchasePrice REAL NOT NULL DEFAULT 0.0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE medicines ADD COLUMN concentrationValue TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE medicines ADD COLUMN concentrationUnit TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    UPDATE medicines
                    SET concentrationValue = strengthValue,
                        concentrationUnit = strengthUnit,
                        strengthValue = '',
                        strengthUnit = ''
                    WHERE LOWER(category) = 'syrup'
                      AND concentrationValue = ''
                      AND strengthValue != ''
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): PharmacyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PharmacyDatabase::class.java,
                    "sk_pharmacy.db",
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
