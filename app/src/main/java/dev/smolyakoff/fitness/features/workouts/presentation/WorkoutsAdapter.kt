package dev.smolyakoff.fitness.features.workouts.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import dev.smolyakoff.fitness.R
import dev.smolyakoff.fitness.databinding.ItemWorkoutBinding
import dev.smolyakoff.fitness.features.workouts.domain.Workout

class WorkoutsAdapter(
    private val onClick: (workout: Workout) -> Unit
) : ListAdapter<Workout, WorkoutsAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val binding = ItemWorkoutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemWorkoutBinding,
        private val onClick: (workout: Workout) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(workout: Workout) = with(binding) {
            titleText.text = workout.title
            descriptionText.text = workout.description
            descriptionText.isVisible = !workout.description.isNullOrBlank()

            val minutes = workout.durationMinutes
            durationText.isVisible = minutes != null
            durationText.text = minutes?.let {
                root.context.getString(R.string.workout_duration, it)
            }

            typeText.isVisible = workout.type != null
            workout.type?.let {
                typeText.setText(it.toResId())
            }
            root.setOnClickListener {
                onClick(workout)
            }
        }
    }

    private companion object DiffCallback : DiffUtil.ItemCallback<Workout>() {

        override fun areItemsTheSame(
            oldItem: Workout,
            newItem: Workout,
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: Workout,
            newItem: Workout,
        ): Boolean {
            return oldItem == newItem
        }
    }
}
