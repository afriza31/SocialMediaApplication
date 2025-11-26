package com.example.socialmediaapplication

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Post::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mediasocialapplication_db"
                )
                    .fallbackToDestructiveMigration() // drop & recreate saat versi naik
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(dbx: SupportSQLiteDatabase) {
                            super.onCreate(dbx)
                            AppExecutor().diskIO.execute {
                                val dao = get(context).postDao()
                                dao.insert(
                                    Post(username = "Asep",
                                        caption  = "Nongkrong dulu bray",
                                        imageRes = R.drawable.demo_placeholder)
                                )
                                dao.insert(
                                    Post(username = "Rohidin",
                                        caption  = "Garasi baru nich ☀️",
                                        imageRes = R.drawable.demo_placeholder2)
                                )
                                dao.insert(
                                    Post(username = "Andre",
                                        caption  = "Bosan banget nich",
                                        imageRes = R.drawable.demo_placeholder3)
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = db
                db
            }
        }
    }
}
