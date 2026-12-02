package com.example.trifonov_zd2_v6.presentation

import android.content.Context
import androidx.room.*

data class UserJsonProfile(val username: String)
@Entity(tableName = "relax_table")
data class RelaxLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val minutes: Int
)

@Dao
interface RelaxDao {
    @Insert
    fun insertLog(log: RelaxLog) // Удалили suspend

    @Query("SELECT * FROM relax_table")
    fun getAllLogs(): List<RelaxLog> // Удалили suspend

    @Query("DELETE FROM relax_table WHERE id = :id")
    fun deleteLogById(id: Int) // Удалили suspend
}

@Database(entities = [RelaxLog::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun relaxDao(): RelaxDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "relax_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}