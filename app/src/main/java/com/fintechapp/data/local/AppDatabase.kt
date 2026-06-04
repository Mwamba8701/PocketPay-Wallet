package com.fintechapp.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.fintechapp.data.local.dao.AccountDao
import com.fintechapp.data.local.dao.TransactionDao
import com.fintechapp.data.local.entity.AccountEntity
import com.fintechapp.data.local.entity.BigDecimalConverter
import com.fintechapp.data.local.entity.TransactionEntity
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [AccountEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = true     // keep true — exports schema for migration tracking
)
@TypeConverters(BigDecimalConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        private const val DB_NAME = "fintech_wallet.db"

        /**
         * Creates an ENCRYPTED Room database using SQLCipher.
         * The passphrase comes from Android Keystore — never hardcoded.
         * Called from DatabaseModule (Hilt) which supplies the passphrase.
         */
        fun create(context: Context, passphrase: ByteArray): AppDatabase {
            val factory = SupportFactory(passphrase)

            return Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .openHelperFactory(factory)
                // Never allow main-thread DB access
                .fallbackToDestructiveMigration()   // swap for proper Migrations in production
                .build()
        }
    }
}
