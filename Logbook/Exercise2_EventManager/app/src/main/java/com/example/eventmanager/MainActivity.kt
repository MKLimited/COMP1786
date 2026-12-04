package com.example.eventmanager

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : Activity() {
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

        eventAdapter = EventAdapter()
        eventsRecyclerView.layoutManager = LinearLayoutManager(this)
        eventsRecyclerView.adapter = eventAdapter
        eventsRecyclerView.setHasFixedSize(false)

        findViewById<Button>(R.id.addEventButton).setOnClickListener {
            startActivity(Intent(this, AddEventActivity::class.java))
        }

        refreshEventList()
    }

    override fun onResume() {
        super.onResume()
        refreshEventList()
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

    private fun refreshEventList() {
        val events = EventStore.getAll()
        eventAdapter.submitEvents(events)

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
