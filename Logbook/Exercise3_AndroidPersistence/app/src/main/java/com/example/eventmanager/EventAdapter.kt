package com.example.eventmanager

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.math.BigDecimal

class EventAdapter(
    private val onEdit: (EventEntity) -> Unit,
    private val onDelete: (EventEntity) -> Unit
) : ListAdapter<EventEntity, EventAdapter.EventViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class EventViewHolder(
        itemView: View,
        private val onEdit: (EventEntity) -> Unit,
        private val onDelete: (EventEntity) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.eventItemName)
        private val dateText: TextView = itemView.findViewById(R.id.eventItemDate)
        private val locationText: TextView = itemView.findViewById(R.id.eventItemLocation)
        private val organiserText: TextView = itemView.findViewById(R.id.eventItemOrganiser)
        private val typeChip: TextView = itemView.findViewById(R.id.eventItemType)
        private val statusChip: TextView = itemView.findViewById(R.id.eventItemStatus)
        private val amountText: TextView = itemView.findViewById(R.id.eventItemAmount)

        fun bind(event: EventEntity) {
            nameText.text = event.name
            dateText.text = itemView.context.getString(R.string.event_date_line, event.date)
            locationText.text = itemView.context.getString(R.string.event_location_line, event.location)
            organiserText.text = itemView.context.getString(R.string.event_organiser_line, event.organiser)
            typeChip.text = event.type
            statusChip.text = event.status
            statusChip.background = chipBackground(when (event.status) {
                EventStatuses.UPCOMING -> Color.rgb(39, 105, 153)
                EventStatuses.COMPLETED -> Color.rgb(46, 119, 102)
                else -> Color.rgb(158, 70, 65)
            })
            val typeColor = when (event.type) {
                EventTypes.CONFERENCE -> Color.rgb(37, 76, 119)
                EventTypes.WORKSHOP -> Color.rgb(46, 119, 154)
                EventTypes.SEMINAR -> Color.rgb(58, 117, 102)
                EventTypes.SOCIAL -> Color.rgb(166, 104, 49)
                else -> Color.rgb(92, 105, 121)
            }
            typeChip.background = chipBackground(typeColor)
            if (event.amount == null) {
                amountText.visibility = View.GONE
            } else {
                amountText.visibility = View.VISIBLE
                amountText.text = itemView.context.getString(
                    R.string.event_amount_line,
                    BigDecimal.valueOf(event.amount).stripTrailingZeros().toPlainString()
                )
            }
            itemView.findViewById<Button>(R.id.editEventButton).setOnClickListener { onEdit(event) }
            itemView.findViewById<Button>(R.id.deleteEventButton).setOnClickListener { onDelete(event) }
        }

        private fun chipBackground(color: Int) = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 100f
            setColor(color)
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<EventEntity>() {
            override fun areItemsTheSame(oldItem: EventEntity, newItem: EventEntity) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: EventEntity, newItem: EventEntity) = oldItem == newItem
        }
    }
}
