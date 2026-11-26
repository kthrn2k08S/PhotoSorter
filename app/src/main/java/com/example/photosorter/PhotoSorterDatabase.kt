package com.example.photosorter

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "media_decisions")
data class MediaDecisionEntity(
    @PrimaryKey val mediaId: Long,
    val status: String, // "SEEN" or "LATER"
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface MediaDecisionDao {
    @Query("SELECT mediaId FROM media_decisions WHERE status = :status")
    suspend fun getIdsByStatus(status: String): List<Long>

    @Query("SELECT COUNT(*) FROM media_decisions WHERE status = :status")
    suspend fun countByStatus(status: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MediaDecisionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MediaDecisionEntity>)

    @Query("DELETE FROM media_decisions WHERE mediaId = :id AND status = :status")
    suspend fun deleteByIdAndStatus(id: Long, status: String)
}

@Database(entities = [MediaDecisionEntity::class], version = 1, exportSchema = false)
abstract class PhotoSorterDatabase : RoomDatabase() {
    abstract fun decisionDao(): MediaDecisionDao

    companion object {
        @Volatile
        private var INSTANCE: PhotoSorterDatabase? = null

        fun getInstance(context: Context): PhotoSorterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PhotoSorterDatabase::class.java,
                    "photosorter_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}