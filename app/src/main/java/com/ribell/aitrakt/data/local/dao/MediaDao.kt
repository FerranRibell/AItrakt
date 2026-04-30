package com.ribell.aitrakt.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ribell.aitrakt.data.local.entities.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMedia(media: List<MediaEntity>)

    @Update
    suspend fun updateMedia(media: List<MediaEntity>)

    @Query("SELECT * FROM media WHERE traktId = :traktId")
    suspend fun getMediaById(traktId: Int): MediaEntity?

    @Query("SELECT * FROM media")
    fun getAllMedia(): Flow<List<MediaEntity>>
}
