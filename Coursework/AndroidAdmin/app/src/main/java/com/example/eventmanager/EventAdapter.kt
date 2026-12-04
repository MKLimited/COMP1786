package com.example.eventmanager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class EventAdapter(private val onEdit:(EventEntity)->Unit, private val onDelete:(EventEntity)->Unit, private val onSessions:(EventEntity)->Unit)
 : ListAdapter<EventSummary,EventAdapter.Holder>(DIFF) {
 override fun onCreateViewHolder(parent:ViewGroup,viewType:Int)=Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_event,parent,false),onEdit,onDelete,onSessions)
 override fun onBindViewHolder(holder:Holder,position:Int)=holder.bind(getItem(position))
 class Holder(v:View, val edit:(EventEntity)->Unit,val delete:(EventEntity)->Unit,val sessions:(EventEntity)->Unit):RecyclerView.ViewHolder(v) {
  private val title=v.findViewById<TextView>(R.id.eventItemName); private val meta=v.findViewById<TextView>(R.id.eventItemDate)
  private val status=v.findViewById<TextView>(R.id.eventItemStatus); private val count=v.findViewById<TextView>(R.id.eventItemAmount)
  fun bind(summary:EventSummary) { val e=summary.event; title.text=e.name; meta.text="${e.date}  ·  ${e.location}  ·  ${e.organiser}"; status.text=e.status
   count.visibility=View.VISIBLE; count.text="${summary.sessionCount} sessions"
   itemView.findViewById<Button>(R.id.editEventButton).setOnClickListener{edit(e)}
   itemView.findViewById<Button>(R.id.deleteEventButton).setOnClickListener{delete(e)}
   itemView.findViewById<Button>(R.id.manageSessionsButton).setOnClickListener{sessions(e)}
   itemView.setOnClickListener{sessions(e)}
  }
 }
 companion object { val DIFF=object:DiffUtil.ItemCallback<EventSummary>() { override fun areItemsTheSame(a:EventSummary,b:EventSummary)=a.event.id==b.event.id; override fun areContentsTheSame(a:EventSummary,b:EventSummary)=a==b } }
}
