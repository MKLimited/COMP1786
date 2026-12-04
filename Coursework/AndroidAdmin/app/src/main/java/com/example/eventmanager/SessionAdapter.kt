package com.example.eventmanager

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/**
 * RecyclerView adapter for the sessions belonging to one event.
 *
 * Use explicit AndroidX imports here. In particular, do not use
 * `android.widget.*` together with `androidx.recyclerview.widget.*`, because
 * Android also defines a different ListAdapter interface for AdapterView.
 */
class SessionAdapter(
    private val onEdit: (SessionEntity) -> Unit,
    private val onDelete: (SessionEntity) -> Unit
) : ListAdapter<SessionEntity, SessionAdapter.SessionViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session, parent, false)
        return SessionViewHolder(view, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SessionViewHolder(
        itemView: View,
        private val onEdit: (SessionEntity) -> Unit,
        private val onDelete: (SessionEntity) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        fun bind(session: SessionEntity) {
            itemView.findViewById<TextView>(R.id.sessionName).text = session.name
            itemView.findViewById<TextView>(R.id.sessionMeta).text = buildString {
                append(session.time)
                append(" · ")
                append(session.type)
                session.room?.takeIf { it.isNotBlank() }?.let {
                    append(" · ")
                    append(it)
                }
            }

            itemView.findViewById<Button>(R.id.editSession).setOnClickListener {
                onEdit(session)
            }
            itemView.findViewById<Button>(R.id.deleteSession).setOnClickListener {
                onDelete(session)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<SessionEntity>() {
            override fun areItemsTheSame(oldItem: SessionEntity, newItem: SessionEntity): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: SessionEntity, newItem: SessionEntity): Boolean =
                oldItem == newItem
        }
    }
}
