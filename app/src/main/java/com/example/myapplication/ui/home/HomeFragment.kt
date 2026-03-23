package com.example.myapplication.ui.home

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.ui.course.CourseDetailFragment
import com.example.myapplication.ui.courses.CoursesAdapter
import com.example.myapplication.ui.courses.CoursesViewModel
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: CoursesViewModel by activityViewModels()
    private lateinit var adapter: CoursesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.rvCourses)
        val progress = view.findViewById<ProgressBar>(R.id.progressBar)
        val error = view.findViewById<TextView>(R.id.tvError)
        val sortButton = view.findViewById<ImageButton>(R.id.btnSort)
        val sortStatus = view.findViewById<TextView>(R.id.tvSortStatus)
        val search = view.findViewById<EditText>(R.id.etSearch)

        adapter = CoursesAdapter(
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

        sortButton.setOnClickListener { viewModel.toggleSort() }
        sortStatus.setOnClickListener { viewModel.toggleSort() }

        search.doAfterTextChanged { value ->
            viewModel.updateSearchQuery(value?.toString().orEmpty())
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    error.visibility = if (state.errorMessage == null) View.GONE else View.VISIBLE
                    error.text = state.errorMessage
                    sortStatus.text = if (state.sortedByPublishDateDesc) {
                        getString(R.string.sort_by_publish_desc)
                    } else {
                        getString(R.string.sort_by_publish_asc)
                    }
                    adapter.submitList(state.courses)
                }
            }
        }
    }
}
