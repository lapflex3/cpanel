package com.example.data.cpanel

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CPanelFile::class,
        CPanelWebSite::class,
        CPanelSqlDatabase::class,
        CPanelDbUser::class,
        CPanelEmail::class,
        CPanelMailMessage::class,
        CPanelDnsRecord::class,
        CPanelDomain::class,
        CPanelDeployProject::class,
        CPanelFirewallRule::class,
        CPanelUser::class,
        CPanelSavedCard::class,
        CPanelMonitoringConfig::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CPanelDatabase : RoomDatabase() {

    abstract fun cpanelDao(): CPanelDao

    companion object {
        @Volatile
        private var INSTANCE: CPanelDatabase? = null

        fun getDatabase(context: Context): CPanelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CPanelDatabase::class.java,
                    "cpanel_admin_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
