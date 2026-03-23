package com.example.myapplication.ui.courses

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.LocalCoursesDataSource
import com.example.myapplication.data.remote.NetworkModule
import com.example.myapplication.data.repository.CoursesRepository
import com.example.myapplication.domain.model.Course
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CoursesUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val courses: List<Course> = emptyList(),
    val sortedByPublishDateDesc: Boolean = true,
    val searchQuery: String = ""
)

class CoursesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CoursesRepository(
        api = NetworkModule.api,
        favoriteDao = AppDatabase.getInstance(application).favoriteCourseDao(),
        localCoursesDataSource = LocalCoursesDataSource(application)
    )

    private val _uiState = MutableStateFlow(CoursesUiState(isLoading = true))
    val uiState: StateFlow<CoursesUiState> = _uiState.asStateFlow()

    private var rawCourses: List<Course> = emptyList()

    init {
        observeCourses()
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.refreshCourses() }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Не удалось загрузить курсы"
                        )
                    }
                }
        }
    }

    fun toggleSort() {
        _uiState.update { state ->
            state.copy(sortedByPublishDateDesc = !state.sortedByPublishDateDesc)
        }
        applyFilters()
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun toggleFavorite(course: Course) {
        viewModelScope.launch {
            repository.toggleFavorite(course)
        }
    }

    private fun observeCourses() {
        viewModelScope.launch {
            repository.observeCourses().collect { courses ->
                rawCourses = courses
                _uiState.update { it.copy(isLoading = false) }
                applyFilters()
            }
        }
    }

    private fun applyFilters() {
        _uiState.update { state ->
            val query = state.searchQuery.trim()
            val searched = if (query.isBlank()) {
                rawCourses
            } else {
                rawCourses.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.text.contains(query, ignoreCase = true)
                }
            }

            val sorted = if (state.sortedByPublishDateDesc) {
                searched.sortedByDescending { it.publishDate }
            } else {
                searched.sortedBy { it.publishDate }
            }

            state.copy(courses = sorted)
        }
    }

    fun getCourseById(id: Int): Course? {
        return rawCourses.firstOrNull { it.id == id }
    }
}
