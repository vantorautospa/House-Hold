package com.example.houseexpense.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ExpenseEntity::class, ReceivedEntity::class, MemberEntity::class, ProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun receivedDao(): ReceivedDao
    abstract fun memberDao(): MemberDao
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /** Default family members shown in the Name options on first run. */
        private val defaultMembers = listOf(
            "Baba", "Mama", "Arjmand", "Unzila", "Tasad", "Alina", "Sarmad"
        )

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "house_expense.db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            defaultMembers.forEach { name ->
                                db.execSQL("INSERT INTO members (name) VALUES (?)", arrayOf(name))
                            }
                        }
                    })
                    .build()
                    .also { instance = it }
            }
    }
}
