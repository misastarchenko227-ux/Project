package com.example.myapplication.ui.course

import com.example.myapplication.R

object CourseCoverResolver {

    fun resolve(title: String): Int {
        val t = title.lowercase()
        return when {
            t.contains("java") -> R.drawable.course_java
            t.contains("3d") || t.contains("дженералист") -> R.drawable.course_3d
            t.contains("python") -> R.drawable.course_python
            t.contains("аналит") || t.contains("data") -> R.drawable.course_analytics
            t.contains("дизайн") || t.contains("ux") || t.contains("ui") -> R.drawable.course_design
            t.contains("android") -> R.drawable.course_android
            t.contains("frontend") || t.contains("web") -> R.drawable.course_frontend
            else -> R.drawable.course_default
        }
    }
}
