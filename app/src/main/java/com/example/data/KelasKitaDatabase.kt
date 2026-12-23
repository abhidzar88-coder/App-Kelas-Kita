package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        SiswaEntity::class,
        PengaturanEntity::class,
        HariLiburEntity::class,
        AbsensiEntity::class,
        RekapAbsensiEntity::class,
        KasTransaksiEntity::class,
        JadwalPiketEntity::class,
        PengumumanEntity::class,
        DisiplinEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KelasKitaDatabase : RoomDatabase() {
    abstract fun dao(): KelasKitaDao

    companion object {
        @Volatile
        private var INSTANCE: KelasKitaDatabase? = null

        fun getInstance(context: Context): KelasKitaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KelasKitaDatabase::class.java,
                    "kelaskita_vii9.db"
                ).fallbackToDestructiveMigration(true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
