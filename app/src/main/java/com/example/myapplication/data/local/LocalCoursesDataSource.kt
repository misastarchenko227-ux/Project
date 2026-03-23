package com.example.myapplication.data.local

import android.content.Context
import com.example.myapplication.data.remote.CourseResponseDto
import com.google.gson.Gson

class LocalCoursesDataSource(
    private val context: Context,
    private val gson: Gson = Gson()
) {

    fun getCourses(): CourseResponseDto {
        val json = context.assets.open("courses.json").bufferedReader().use { it.readText() }
        return gson.fromJson(json, CourseResponseDto::class.java)
    }
}
