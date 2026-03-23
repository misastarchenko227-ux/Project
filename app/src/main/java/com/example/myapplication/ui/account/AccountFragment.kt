package com.example.myapplication.ui.account

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.ui.courses.CoursesViewModel
import kotlinx.coroutines.launch

class AccountFragment : Fragment(R.layout.fragment_account_stub) {

    private val viewModel: CoursesViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ProfileCoursesAdapter()
        val list = view.findViewById<RecyclerView>(R.id.rvProfileCourses)
        val empty = view.findViewById<TextView>(R.id.tvProfileEmpty)

        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submit(state.courses)
                    empty.visibility = if (state.courses.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
