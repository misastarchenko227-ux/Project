package com.example.myapplication.data.repository

import com.example.myapplication.data.local.FavoriteCourseDao
import com.example.myapplication.data.local.FavoriteCourseEntity
import com.example.myapplication.data.local.LocalCoursesDataSource
import com.example.myapplication.data.remote.CourseDto
import com.example.myapplication.data.remote.CoursesApi
import com.example.myapplication.domain.model.Course
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class CoursesRepository(
    private val api: CoursesApi,
    private val favoriteDao: FavoriteCourseDao,
    private val localCoursesDataSource: LocalCoursesDataSource
) {

    private val remoteCoursesFlow = MutableStateFlow<List<CourseDto>>(emptyList())

    private val favoriteIdsFlow = favoriteDao.observeAll().map { entities ->
        entities.map { it.courseId }.toSet()
    }

    fun observeCourses(): Flow<List<Course>> {
        return combine(favoriteIdsFlow, remoteCoursesFlow) { favoriteIds, courses ->
            courses.map { dto ->
                Course(
                    id = dto.id,
                    title = dto.title,
                    text = dto.text,
                    price = dto.price,
                    rate = dto.rate,
                    startDate = dto.startDate,
                    publishDate = dto.publishDate,
                    isFavorite = dto.hasLike || favoriteIds.contains(dto.id)
                )
            }
        }
    }

    suspend fun refreshCourses() {
        val localCourses = localCoursesDataSource.getCourses().courses
        val remoteCoursesSafe = runCatching { api.getCourses().courses }.getOrDefault(emptyList())
        remoteCoursesFlow.value = if (localCourses.isNotEmpty()) {
            localCourses
        } else {
            remoteCoursesSafe
        }
    }

    suspend fun toggleFavorite(course: Course) {
        if (course.isFavorite) {
            favoriteDao.deleteById(course.id)
        } else {
            favoriteDao.upsert(FavoriteCourseEntity(course.id))
        }
    }
}
