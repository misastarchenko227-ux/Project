package com.example.myapplication.ui.account

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.domain.model.Course
import com.example.myapplication.ui.course.CourseCoverResolver
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.absoluteValue

class ProfileCoursesAdapter : RecyclerView.Adapter<ProfileCoursesAdapter.Holder>() {

    private val items = mutableListOf<Course>()

    fun submit(data: List<Course>) {
        items.clear()
        items.addAll(data.take(2))
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_profile_course, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val cover = view.findViewById<ImageView>(R.id.ivProfileCourseCover)
        private val rate = view.findViewById<TextView>(R.id.tvProfileRate)
        private val date = view.findViewById<TextView>(R.id.tvProfileDate)
        private val title = view.findViewById<TextView>(R.id.tvProfileTitle)
        private val progressText = view.findViewById<TextView>(R.id.tvProgressPercent)
        private val lessons = view.findViewById<TextView>(R.id.tvLessons)
        private val progress = view.findViewById<ProgressBar>(R.id.progressCourse)
        private val bookmark = view.findViewById<ImageView>(R.id.ivProfileBookmark)

        fun bind(course: Course) {
            cover.setImageResource(CourseCoverResolver.resolve(course.title))
            rate.text = course.rate
            date.text = formatDate(course.startDate)
            title.text = course.title
            val total = 48
            val completed = ((course.id * 7).absoluteValue % 40) + 8
            val percent = (completed * 100) / total
            progress.progress = percent
            progressText.text = "$percent%"
            lessons.text = "$completed/$total уроков"
            bookmark.setImageResource(if (course.isFavorite) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_border)
        }

        private fun formatDate(value: String): String {
            return runCatching {
                val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val output = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("ru-RU"))
                val date = input.parse(value) ?: return value
                output.format(date)
            }.getOrDefault(value)
        }
    }
}
