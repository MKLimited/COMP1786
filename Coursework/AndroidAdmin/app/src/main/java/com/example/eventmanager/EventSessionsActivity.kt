package com.example.eventmanager

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class EventSessionsActivity : ComponentActivity() {
    private lateinit var viewModel: EventViewModel
    private lateinit var adapter: SessionAdapter
    private var eventId: Long = 0L
    private var eventName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sessions)
        SystemBarInsets.apply(this)
        viewModel = ViewModelProvider.create(this)[EventViewModel::class.java]
        eventId = intent.getLongExtra(EXTRA_EVENT_ID, 0L)
        eventName = intent.getStringExtra(EXTRA_EVENT_NAME).orEmpty()
        findViewById<TextView>(R.id.sessionsTitle).text = eventName
        val details = listOf(
            intent.getStringExtra("event_date").orEmpty(),
            intent.getStringExtra("event_location").orEmpty(),
            intent.getStringExtra("event_organiser").orEmpty(),
            intent.getStringExtra("event_type").orEmpty(),
            intent.getStringExtra("event_description").orEmpty()
        ).filter { it.isNotBlank() }.joinToString(" · ")
        findViewById<TextView>(R.id.eventDetailMeta).text = details

        val list = findViewById<RecyclerView>(R.id.sessionsList)
        list.layoutManager = LinearLayoutManager(this)
        adapter = SessionAdapter(::openEdit, ::confirmDelete)
        list.adapter = adapter

        findViewById<Button>(R.id.addSessionButton).setOnClickListener {
            startActivity(Intent(this, AddSessionActivity::class.java).putExtra(EXTRA_EVENT_ID, eventId))
        }
        findViewById<Button>(R.id.exportScheduleButton).setOnClickListener { exportSchedule() }

        viewModel.sessions(eventId).observe(this) { sessions ->
            adapter.submitList(sessions)
            findViewById<TextView>(R.id.sessionCount).text = "${sessions.size} sessions"
            findViewById<TextView>(R.id.emptySessions).visibility =
                if (sessions.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    private fun openEdit(session: SessionEntity) {
        startActivity(Intent(this, AddSessionActivity::class.java).apply {
            putExtra(AddSessionActivity.EXTRA_EVENT_ID, eventId)
            putExtra(AddSessionActivity.EXTRA_SESSION_ID, session.id)
            putExtra(AddSessionActivity.EXTRA_NAME, session.name)
            putExtra(AddSessionActivity.EXTRA_TIME, session.time)
            putExtra(AddSessionActivity.EXTRA_SPEAKER, session.speaker)
            putExtra(AddSessionActivity.EXTRA_ROOM, session.room)
            putExtra(AddSessionActivity.EXTRA_TYPE, session.type)
            putExtra(AddSessionActivity.EXTRA_DESCRIPTION, session.description)
        })
    }

    private fun confirmDelete(session: SessionEntity) {
        AlertDialog.Builder(this)
            .setTitle("Delete session?")
            .setMessage("Delete '${session.name}' from this event?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteSession(session) { rows, error ->
                    if (error == null && rows > 0) Toast.makeText(this, "Session deleted", Toast.LENGTH_SHORT).show()
                    else Toast.makeText(this, error?.message ?: "The session could not be deleted.", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun exportSchedule() {
        val schedule = buildString {
            append(eventName).append("\n\n")
            adapter.currentList.forEach { session ->
                append(session.time).append(" - ").append(session.name).append("\n")
                append(session.type).append("\n")
                append("Speaker: ").append(session.speaker ?: "Not specified").append("\n")
                append("Room: ").append(session.room ?: "Not specified").append("\n\n")
            }
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "$eventName schedule")
            putExtra(Intent.EXTRA_TEXT, schedule)
        }
        startActivity(Intent.createChooser(sendIntent, "Export schedule"))
    }

    companion object {
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_EVENT_NAME = "event_name"
    }
}
