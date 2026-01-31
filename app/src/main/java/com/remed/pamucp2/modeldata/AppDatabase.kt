package com.remed.pamucp2.modeldata

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.remed.pamucp2.modeldata.dao.*
import com.remed.pamucp2.modeldata.entitas.*

/**
 * Room Database untuk Sistem Manajemen Buku
 */
@Database(
    entities = [
        Buku::class,
        Pengarang::class,
        BukuPengarang::class,
        Kategori::class,
        EksemplarBuku::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun bukuDao(): BukuDao
    abstract fun pengarangDao(): PengarangDao
    abstract fun bukuPengarangDao(): BukuPengarangDao
    abstract fun kategoriDao(): KategoriDao
    abstract fun eksemplarBukuDao(): EksemplarBukuDao
    abstract fun auditLogDao(): AuditLogDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sistem_manajemen_buku_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
