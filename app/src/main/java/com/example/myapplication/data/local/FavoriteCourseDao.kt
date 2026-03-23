package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteCourseDao {

    @Query("SELECT * FROM favorite_courses")
    fun observeAll(): Flow<List<FavoriteCourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteCourseEntity)

    @Query("DELETE FROM favorite_courses WHERE course_id = :courseId")
    suspend fun deleteById(courseId: Int)
}
