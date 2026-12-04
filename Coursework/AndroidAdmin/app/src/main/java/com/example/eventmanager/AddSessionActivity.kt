package com.example.eventmanager

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class AddSessionActivity : ComponentActivity() {
    private lateinit var viewModel: EventViewModel
    private lateinit var nameInput: EditText
    private lateinit var timeValue: TextView
    private lateinit var speakerInput: EditText
    private lateinit var roomInput: EditText
    private lateinit var typeSpinner: Spinner
    private lateinit var descriptionInput: EditText
    private var eventId: Long = 0L
    private var sessionId: String? = null
    private var selectedTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_session)
        SystemBarInsets.apply(this)
        viewModel = ViewModelProvider.create(this)[EventViewModel::class.java]

        eventId = intent.getLongExtra(EXTRA_EVENT_ID, 0L)
        sessionId = intent.getStringExtra(EXTRA_SESSION_ID)
        nameInput = findViewById(R.id.sessionNameInput)
        timeValue = findViewById(R.id.sessionTimeValue)
        speakerInput = findViewById(R.id.speakerInput)
        roomInput = findViewById(R.id.roomInput)
        typeSpinner = findViewById(R.id.sessionTypeSpinner)
        descriptionInput = findViewById(R.id.sessionDescriptionInput)
        typeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, SessionTypes.allowed)

        timeValue.setOnClickListener { pickTime() }
        findViewById<Button>(R.id.saveSessionButton).setOnClickListener { save() }
        findViewById<Button>(R.id.cancelSessionButton).setOnClickListener { finish() }

        if (sessionId != null) {
            title = "Edit session"
            nameInput.setText(intent.getStringExtra(EXTRA_NAME))
            selectedTime = intent.getStringExtra(EXTRA_TIME).orEmpty()
            timeValue.text = selectedTime
            speakerInput.setText(intent.getStringExtra(EXTRA_SPEAKER))
            roomInput.setText(intent.getStringExtra(EXTRA_ROOM))
            descriptionInput.setText(intent.getStringExtra(EXTRA_DESCRIPTION))
            val selectedType = intent.getStringExtra(EXTRA_TYPE)
            typeSpinner.setSelection(SessionTypes.allowed.indexOf(selectedType).coerceAtLeast(0))
        } else {
            title = "Add session"
        }
    }

    private fun pickTime() {
        val now = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour, minute ->
                selectedTime = String.format(Locale.UK, "%02d:%02d", hour, minute)
                timeValue.text = selectedTime
            },
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun save() {
        val sessionName = nameInput.text.toString().trim()
        if (sessionName.isBlank()) {
            nameInput.error = "Please enter the session name."
            return
        }
        if (selectedTime.isBlank()) {
            Toast.makeText(this, "Please choose a session time.", Toast.LENGTH_SHORT).show()
            return
        }
        val sessionType = typeSpinner.selectedItem?.toString().orEmpty()
        if (sessionType !in SessionTypes.allowed) {
            Toast.makeText(this, "Please choose a session type.", Toast.LENGTH_SHORT).show()
            return
        }
        val session = SessionEntity(
            id = sessionId ?: UUID.randomUUID().toString(),
            eventId = eventId,
            name = sessionName,
            time = selectedTime,
            speaker = speakerInput.text.toString().trim().ifBlank { null },
            room = roomInput.text.toString().trim().ifBlank { null },
            type = sessionType,
            description = descriptionInput.text.toString().trim().ifBlank { null }
        )
        val confirmation = listOf(
            session.name,
            session.time,
            session.type,
            "Speaker: ${session.speaker ?: "Not provided"}",
            "Room: ${session.room ?: "Not provided"}"
        ).joinToString("\n")

        AlertDialog.Builder(this)
            .setTitle("Confirm session")
            .setMessage(confirmation)
            .setNegativeButton("Go back and edit", null)
            .setPositiveButton(if (sessionId == null) "Save" else "Update") { _, _ ->
                if (sessionId == null) {
                    viewModel.insertSession(session) { error ->
                        if (error == null) finish() else Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
                    }
                } else {
                    viewModel.updateSession(session) { rows, error ->
                        if (error == null && rows > 0) finish()
                        else Toast.makeText(this, error?.message ?: "The session could not be updated.", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .show()
    }

    companion object {
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_SESSION_ID = "session_id"
        const val EXTRA_NAME = "name"
        const val EXTRA_TIME = "time"
        const val EXTRA_SPEAKER = "speaker"
        const val EXTRA_ROOM = "room"
        const val EXTRA_TYPE = "type"
        const val EXTRA_DESCRIPTION = "description"
    }
}
