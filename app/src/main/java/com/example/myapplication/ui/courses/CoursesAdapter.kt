package com.example.myapplication.ui.courses

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.domain.model.Course
import com.example.myapplication.ui.course.CourseCoverResolver
import java.text.SimpleDateFormat
import java.util.Locale

class CoursesAdapter(
    private val onFavoriteClicked: (Course) -> Unit,
    private val onCourseClicked: (Course) -> Unit
) : ListAdapter<Course, CoursesAdapter.CourseViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)
        return CourseViewHolder(view, onFavoriteClicked, onCourseClicked)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CourseViewHolder(
        itemView: View,
        private val onFavoriteClicked: (Course) -> Unit,
        private val onCourseClicked: (Course) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val cover = itemView.findViewById<ImageView>(R.id.ivCover)
        private val title = itemView.findViewById<TextView>(R.id.tvTitle)
        private val text = itemView.findViewById<TextView>(R.id.tvDescription)
        private val price = itemView.findViewById<TextView>(R.id.tvPrice)
        private val rate = itemView.findViewById<TextView>(R.id.tvRate)
        private val startDate = itemView.findViewById<TextView>(R.id.tvStartDateBadge)
        private val favorite = itemView.findViewById<ImageButton>(R.id.btnFavorite)
        private val details = itemView.findViewById<TextView>(R.id.tvDetails)

        fun bind(course: Course) {
            title.text = course.title
            text.text = course.text
            price.text = itemView.context.getString(R.string.course_price, "${course.price} ₽")
            rate.text = course.rate
            startDate.text = formatDate(course.startDate)
            cover.setImageResource(CourseCoverResolver.resolve(course.title))

            val icon = if (course.isFavorite) {
                R.drawable.ic_bookmark_filled
            } else {
                R.drawable.ic_bookmark_border
            }
            favorite.setImageResource(icon)
            favorite.imageTintList = ContextCompat.getColorStateList(
                itemView.context,
                if (course.isFavorite) R.color.favorite_green else android.R.color.white
            )
            favorite.setOnClickListener { onFavoriteClicked(course) }

            itemView.setOnClickListener { onCourseClicked(course) }
            details.setOnClickListener { onCourseClicked(course) }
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

    private class DiffCallback : DiffUtil.ItemCallback<Course>() {
        override fun areItemsTheSame(oldItem: Course, newItem: Course): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Course, newItem: Course): Boolean =
            oldItem == newItem
    }
}
