package com.example.eventmanager

import androidx.activity.ComponentActivity
import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: EventViewModel
    private lateinit var eventAdapter: EventAdapter
    private lateinit var eventCountText: TextView
    private lateinit var emptyState: View
    private lateinit var eventsRecyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applySystemBarInsets(findViewById(R.id.mainRoot))

        eventCountText = findViewById(R.id.eventCountText)
        emptyState = findViewById(R.id.emptyState)
        eventsRecyclerView = findViewById(R.id.eventsRecyclerView)

        viewModel = ViewModelProvider.create(this)[EventViewModel::class.java]
        eventAdapter = EventAdapter(
            onEdit = { event -> openEditScreen(event) },
            onDelete = { event -> confirmDelete(event) }
        )
        eventsRecyclerView.layoutManager = LinearLayoutManager(this)
        eventsRecyclerView.adapter = eventAdapter

        findViewById<Button>(R.id.addEventButton).setOnClickListener {
            startActivity(Intent(this, AddEventActivity::class.java))
        }

        observeEvents()
    }

    private fun observeEvents() {
        viewModel.allEvents.observe(this) { events ->
            eventAdapter.submitList(events)
            eventCountText.text = resources.getQuantityString(
                R.plurals.event_count,
                events.size,
                events.size
            )
            val hasEvents = events.isNotEmpty()
            emptyState.visibility = if (hasEvents) View.GONE else View.VISIBLE
            eventsRecyclerView.visibility = if (hasEvents) View.VISIBLE else View.GONE
        }
    }

    private fun openEditScreen(event: EventEntity) {
        val intent = Intent(this, AddEventActivity::class.java).apply {
            putExtra(AddEventActivity.EXTRA_ID, event.id)
            putExtra(AddEventActivity.EXTRA_NAME, event.name)
            putExtra(AddEventActivity.EXTRA_DATE, event.date)
            putExtra(AddEventActivity.EXTRA_LOCATION, event.location)
            putExtra(AddEventActivity.EXTRA_ORGANISER, event.organiser)
            putExtra(AddEventActivity.EXTRA_TYPE, event.type)
            putExtra(AddEventActivity.EXTRA_STATUS, event.status)
            putExtra(AddEventActivity.EXTRA_AMOUNT, event.amount ?: Double.NaN)
        }
        startActivity(intent)
    }

    private fun confirmDelete(event: EventEntity) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_event_title)
            .setMessage(getString(R.string.delete_event_message, event.name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.delete(event) {
                    Toast.makeText(this, R.string.event_deleted_message, Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun applySystemBarInsets(root: View) {
        val initialLeft = root.paddingLeft
        val initialTop = root.paddingTop
        val initialRight = root.paddingRight
        val initialBottom = root.paddingBottom
        root.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                view.setPadding(
                    initialLeft + bars.left,
                    initialTop + bars.top,
                    initialRight + bars.right,
                    initialBottom + bars.bottom
                )
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(
                    initialLeft + insets.systemWindowInsetLeft,
                    initialTop + insets.systemWindowInsetTop,
                    initialRight + insets.systemWindowInsetRight,
                    initialBottom + insets.systemWindowInsetBottom
                )
            }
            insets
        }
        root.requestApplyInsets()
    }
}
