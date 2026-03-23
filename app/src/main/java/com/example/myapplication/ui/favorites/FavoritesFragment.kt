package com.example.myapplication.ui.favorites

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.domain.model.Course
import com.example.myapplication.ui.course.CourseDetailFragment
import com.example.myapplication.ui.courses.CoursesAdapter
import com.example.myapplication.ui.courses.CoursesViewModel
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private val viewModel: CoursesViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val empty = view.findViewById<TextView>(R.id.tvEmpty)
        val recycler = view.findViewById<RecyclerView>(R.id.rvFavorites)
        val adapter = CoursesAdapter(
            onFavoriteClicked = viewModel::toggleFavorite,
            onCourseClicked = { course ->
                findNavController().navigate(
                    R.id.courseDetailFragment,
                    bundleOf(CourseDetailFragment.ARG_ID to course.id)
                )
            }
        )

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    filterAndSubmit(adapter, empty, state.courses)
                }
            }
        }
    }

    private fun filterAndSubmit(
        adapter: CoursesAdapter,
        empty: TextView,
        courses: List<Course>
    ) {
        val favorites = courses.filter { it.isFavorite }
        adapter.submitList(favorites)
        empty.visibility = if (favorites.isEmpty()) View.VISIBLE else View.GONE
    }
}
