package com.example.eventmanager

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar
import java.util.Locale

class AddEventActivity : Activity() {
    private lateinit var nameInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var organiserInput: EditText
    private lateinit var typeSpinner: Spinner
    private lateinit var dateValue: TextView
    private lateinit var dateErrorText: TextView
    private lateinit var typeErrorText: TextView

    private var selectedDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event)
        applySystemBarInsets(findViewById(R.id.addEventScrollView))

        bindViews()
        configureTypeSpinner()
        configureDatePicker()
        configureButtons()
        configureErrorClearing()

        selectedDate = savedInstanceState?.getString(STATE_SELECTED_DATE)
        renderSelectedDate()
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

    private fun bindViews() {
        nameInput = findViewById(R.id.eventNameInput)
        locationInput = findViewById(R.id.eventLocationInput)
        organiserInput = findViewById(R.id.eventOrganiserInput)
        typeSpinner = findViewById(R.id.eventTypeSpinner)
        dateValue = findViewById(R.id.eventDateValue)
        dateErrorText = findViewById(R.id.dateErrorText)
        typeErrorText = findViewById(R.id.typeErrorText)
    }

    private fun configureTypeSpinner() {
        val options = listOf(EventTypes.PLACEHOLDER) + EventTypes.allowed
        val adapter = ArrayAdapter(
            this,
            R.layout.spinner_selected_item,
            options
        )
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        typeSpinner.adapter = adapter
        typeSpinner.setSelection(0, false)
    }

    private fun configureDatePicker() {
        dateValue.setOnClickListener { showDatePicker() }
        findViewById<Button>(R.id.chooseDateButton).setOnClickListener { showDatePicker() }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val initial = selectedDate?.let { parseDateToCalendar(it) } ?: calendar

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate = String.format(
                    Locale.UK,
                    "%02d/%02d/%04d",
                    dayOfMonth,
                    month + 1,
                    year
                )
                renderSelectedDate()
                dateErrorText.visibility = View.GONE
            },
            initial.get(Calendar.YEAR),
            initial.get(Calendar.MONTH),
            initial.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun parseDateToCalendar(value: String): Calendar? {
        if (!EventValidator.isValidDate(value)) return null
        val parts = value.split("/")
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, parts[2].toInt())
            set(Calendar.MONTH, parts[1].toInt() - 1)
            set(Calendar.DAY_OF_MONTH, parts[0].toInt())
        }
    }

    private fun renderSelectedDate() {
        val date = selectedDate
        if (date.isNullOrBlank()) {
            dateValue.text = getString(R.string.date_placeholder)
            dateValue.setTextColor(getColor(R.color.text_hint))
        } else {
            dateValue.text = date
            dateValue.setTextColor(getColor(R.color.text_primary))
        }
    }

    private fun configureButtons() {
        findViewById<Button>(R.id.saveEventButton).setOnClickListener { saveEvent() }
        findViewById<Button>(R.id.cancelButton).setOnClickListener { finish() }
        findViewById<TextView>(R.id.backText).setOnClickListener { finish() }
    }

    private fun configureErrorClearing() {
        clearErrorWhileTyping(nameInput)
        clearErrorWhileTyping(locationInput)
        clearErrorWhileTyping(organiserInput)
        typeSpinner.setOnTouchListener { _, _ ->
            typeErrorText.visibility = View.GONE
            false
        }
    }

    private fun clearErrorWhileTyping(input: EditText) {
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                input.error = null
            }
        })
    }

    private fun saveEvent() {
        val name = nameInput.text.toString().trim()
        val date = selectedDate.orEmpty()
        val location = locationInput.text.toString().trim()
        val organiser = organiserInput.text.toString().trim()
        val type = if (typeSpinner.selectedItemPosition > 0) {
            typeSpinner.selectedItem.toString()
        } else {
            ""
        }

        val validation = EventValidator.validate(name, date, location, organiser, type)
        if (!validation.isValid) {
            showValidationError(validation)
            return
        }

        EventStore.add(
            Event(
                name = name,
                date = date,
                location = location,
                organiser = organiser,
                type = type
            )
        )

        Toast.makeText(this, R.string.event_added_message, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun showValidationError(result: ValidationResult) {
        when (result.field) {
            "name" -> nameInput.error = result.message
            "date" -> dateErrorText.visibility = View.VISIBLE
            "location" -> locationInput.error = result.message
            "organiser" -> organiserInput.error = result.message
            "type" -> typeErrorText.visibility = View.VISIBLE
        }

        if (result.field == "date") {
            dateErrorText.text = result.message
        }
        if (result.field == "type") {
            typeErrorText.text = result.message
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_SELECTED_DATE, selectedDate)
        super.onSaveInstanceState(outState)
    }

    companion object {
        private const val STATE_SELECTED_DATE = "selected_date"
    }
}
