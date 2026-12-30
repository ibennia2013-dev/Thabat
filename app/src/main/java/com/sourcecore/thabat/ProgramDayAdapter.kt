package com.sourcecore.thabat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sourcecore.thabat.databinding.ItemProgramDayBinding

class ProgramDayAdapter(
    private val tasks: List<String>,
    private val isDoneProvider: (Int) -> Boolean,
    private val onDoneChanged: (dayIndex: Int, done: Boolean) -> Unit
) : RecyclerView.Adapter<ProgramDayAdapter.DayViewHolder>() {

    inner class DayViewHolder(val binding: ItemProgramDayBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val binding = ItemProgramDayBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val dayNumber = position + 1
        val binding = holder.binding

        binding.textDayLabel.text = binding.root.context.getString(R.string.day_format, dayNumber)
        binding.textDayTask.text = tasks.getOrNull(position).orEmpty()

        // Clear the previous listener before setting checked state, so recycled
        // view holders don't fire onDoneChanged for a position they no longer represent.
        binding.checkDayDone.setOnCheckedChangeListener(null)
        binding.checkDayDone.isChecked = isDoneProvider(position)
        binding.checkDayDone.setOnCheckedChangeListener { _, isChecked ->
            onDoneChanged(position, isChecked)
        }
    }

    override fun getItemCount(): Int = tasks.size
}
