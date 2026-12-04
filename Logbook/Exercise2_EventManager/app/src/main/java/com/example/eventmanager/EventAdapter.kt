package com.example.eventmanager

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EventAdapter : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {
    private val items = mutableListOf<Event>()

    fun submitEvents(events: List<Event>) {
        items.clear()
        items.addAll(events)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.eventItemName)
        private val dateText: TextView = itemView.findViewById(R.id.eventItemDate)
        private val locationText: TextView = itemView.findViewById(R.id.eventItemLocation)
        private val organiserText: TextView = itemView.findViewById(R.id.eventItemOrganiser)
        private val typeChip: TextView = itemView.findViewById(R.id.eventItemType)

        fun bind(event: Event) {
            nameText.text = event.name
            dateText.text = itemView.context.getString(R.string.event_date_line, event.date)
            locationText.text = itemView.context.getString(R.string.event_location_line, event.location)
            organiserText.text = itemView.context.getString(R.string.event_organiser_line, event.organiser)
            typeChip.text = event.type
            val chipColor = when (event.type) {
                EventTypes.CONFERENCE -> Color.rgb(37, 76, 119)
                EventTypes.WORKSHOP -> Color.rgb(46, 119, 154)
                EventTypes.SEMINAR -> Color.rgb(58, 117, 102)
                EventTypes.SOCIAL -> Color.rgb(166, 104, 49)
                else -> Color.rgb(92, 105, 121)
            }
            typeChip.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 100f
                setColor(chipColor)
            }
        }
    }
}
