package com.example.myapplication.ui.course

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.myapplication.R
import com.example.myapplication.domain.model.Course
import com.example.myapplication.ui.courses.CoursesViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class CourseDetailFragment : Fragment(R.layout.fragment_course_detail) {

    private val viewModel: CoursesViewModel by activityViewModels()
    private var course: Course? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val title = view.findViewById<TextView>(R.id.tvCourseTitle)
        val author = view.findViewById<TextView>(R.id.tvAuthor)
        val about = view.findViewById<TextView>(R.id.tvAboutText)
        val badgeRate = view.findViewById<TextView>(R.id.tvRate)
        val badgeDate = view.findViewById<TextView>(R.id.tvDate)
        val bookmark = view.findViewById<ImageButton>(R.id.btnBookmark)
        val cover = view.findViewById<ImageView>(R.id.ivCourseCover)

        val courseId = arguments?.getInt(ARG_ID) ?: -1
        val found = viewModel.getCourseById(courseId)
        course = found

        val current = found ?: return
        title.text = current.title
        author.text = getString(R.string.course_author_name)
        about.text = current.text
        badgeRate.text = current.rate
        badgeDate.text = formatDate(current.startDate)
        cover.setImageResource(CourseCoverResolver.resolve(current.title))

        fun bindBookmark(isFavorite: Boolean) {
            bookmark.setImageResource(if (isFavorite) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_border)
            bookmark.imageTintList = ContextCompat.getColorStateList(
                requireContext(),
                if (isFavorite) R.color.favorite_green else R.color.app_background
            )
        }

        bindBookmark(current.isFavorite)

        bookmark.setOnClickListener {
            val c = course ?: return@setOnClickListener
            viewModel.toggleFavorite(c)
            course = c.copy(isFavorite = !c.isFavorite)
            bindBookmark(course?.isFavorite == true)
        }

        view.findViewById<ImageButton>(R.id.btnBack).setOnClickListener { findNavController().navigateUp() }
    }

    private fun formatDate(value: String): String {
        return runCatching {
            val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val output = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("ru-RU"))
            val date = input.parse(value) ?: return value
            output.format(date)
        }.getOrDefault(value)
    }

    companion object {
        const val ARG_ID = "course_id"
    }
}
