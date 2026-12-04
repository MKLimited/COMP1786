package com.example.eventmanager

import androidx.activity.ComponentActivity
import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import java.util.Calendar
import java.util.Locale

class AddEventActivity : ComponentActivity() {
    private lateinit var viewModel: EventViewModel
    private lateinit var nameInput: EditText
    private lateinit var locationInput: EditText
    private lateinit var organiserInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var typeSpinner: Spinner
    private lateinit var statusSpinner: Spinner
    private lateinit var dateValue: TextView
    private lateinit var dateErrorText: TextView
    private lateinit var typeErrorText: TextView
    private lateinit var statusErrorText: TextView

    private var selectedDate: String? = null
    private var editingId: Long = NO_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event)
        applySystemBarInsets(findViewById(R.id.addEventScrollView))
        viewModel = ViewModelProvider.create(this)[EventViewModel::class.java]
        bindViews()
        configureSpinners()
        configureDatePicker()
        configureButtons()
        configureErrorClearing()

        if (savedInstanceState != null) {
            selectedDate = savedInstanceState.getString(STATE_SELECTED_DATE)
            editingId = savedInstanceState.getLong(STATE_EDITING_ID, NO_ID)
        } else {
            populateFromIntent()
        }
        renderSelectedDate()
        renderScreenMode()
    }

    private fun bindViews() {
        nameInput = findViewById(R.id.eventNameInput)
        locationInput = findViewById(R.id.eventLocationInput)
        organiserInput = findViewById(R.id.eventOrganiserInput)
        amountInput = findViewById(R.id.eventAmountInput)
        typeSpinner = findViewById(R.id.eventTypeSpinner)
        statusSpinner = findViewById(R.id.eventStatusSpinner)
        dateValue = findViewById(R.id.eventDateValue)
        dateErrorText = findViewById(R.id.dateErrorText)
        typeErrorText = findViewById(R.id.typeErrorText)
        statusErrorText = findViewById(R.id.statusErrorText)
    }

    private fun configureSpinners() {
        configureSpinner(typeSpinner, listOf(EventTypes.PLACEHOLDER) + EventTypes.allowed)
        configureSpinner(statusSpinner, EventStatuses.allowed)
        statusSpinner.setSelection(EventStatuses.allowed.indexOf(EventStatuses.UPCOMING), false)
    }

    private fun configureSpinner(spinner: Spinner, options: List<String>) {
        val adapter = ArrayAdapter(this, R.layout.spinner_selected_item, options)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun populateFromIntent() {
        editingId = intent.getLongExtra(EXTRA_ID, NO_ID)
        if (editingId == NO_ID) return

        nameInput.setText(intent.getStringExtra(EXTRA_NAME).orEmpty())
        selectedDate = intent.getStringExtra(EXTRA_DATE)
        locationInput.setText(intent.getStringExtra(EXTRA_LOCATION).orEmpty())
        organiserInput.setText(intent.getStringExtra(EXTRA_ORGANISER).orEmpty())
        amountInput.setText(intent.getDoubleExtra(EXTRA_AMOUNT, Double.NaN).let {
            if (it.isNaN()) "" else BigDecimalFormatter.format(it)
        })
        val type = intent.getStringExtra(EXTRA_TYPE)
        val typePosition = (listOf(EventTypes.PLACEHOLDER) + EventTypes.allowed).indexOf(type)
        typeSpinner.setSelection(typePosition.coerceAtLeast(0), false)
        val status = intent.getStringExtra(EXTRA_STATUS)
        statusSpinner.setSelection(EventStatuses.allowed.indexOf(status).coerceAtLeast(0), false)
    }

    private fun renderScreenMode() {
        val editing = editingId != NO_ID
        findViewById<TextView>(R.id.addEventTitle).setText(
            if (editing) R.string.edit_event_title else R.string.add_event_title
        )
        findViewById<TextView>(R.id.addEventSubtitle).setText(
            if (editing) R.string.edit_event_subtitle else R.string.add_event_subtitle
        )
        findViewById<Button>(R.id.saveEventButton).setText(
            if (editing) R.string.update_event else R.string.save_event
        )
    }

    private fun configureDatePicker() {
        dateValue.setOnClickListener { showDatePicker() }
        findViewById<Button>(R.id.chooseDateButton).setOnClickListener { showDatePicker() }
    }

    private fun showDatePicker() {
        val today = Calendar.getInstance()
        val initial = selectedDate?.let { parseDateToCalendar(it) } ?: today
        DatePickerDialog(
            this,
            { _, year, month, day ->
                selectedDate = String.format(Locale.UK, "%02d/%02d/%04d", day, month + 1, year)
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
        val value = selectedDate
        if (value.isNullOrBlank()) {
            dateValue.text = getString(R.string.date_placeholder)
            dateValue.setTextColor(getColor(R.color.text_hint))
        } else {
            dateValue.text = value
            dateValue.setTextColor(getColor(R.color.text_primary))
        }
    }

    private fun configureButtons() {
        findViewById<Button>(R.id.saveEventButton).setOnClickListener { saveEvent() }
        findViewById<Button>(R.id.cancelButton).setOnClickListener { finish() }
        findViewById<TextView>(R.id.backText).setOnClickListener { finish() }
    }

    private fun configureErrorClearing() {
        listOf(nameInput, locationInput, organiserInput, amountInput).forEach { input ->
            input.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: android.text.Editable?) { input.error = null }
            })
        }
        typeSpinner.setOnTouchListener { _, _ -> typeErrorText.visibility = View.GONE; false }
        statusSpinner.setOnTouchListener { _, _ -> statusErrorText.visibility = View.GONE; false }
    }

    private fun saveEvent() {
        val name = nameInput.text.toString().trim()
        val date = selectedDate.orEmpty()
        val location = locationInput.text.toString().trim()
        val organiser = organiserInput.text.toString().trim()
        val type = if (typeSpinner.selectedItemPosition > 0) typeSpinner.selectedItem.toString() else ""
        val status = statusSpinner.selectedItem?.toString().orEmpty()
        val amountText = amountInput.text.toString().trim()

        val validation = EventValidator.validate(name, date, location, organiser, type, status, amountText)
        if (!validation.isValid) {
            showValidationError(validation)
            return
        }

        val event = EventEntity(
            id = if (editingId == NO_ID) 0 else editingId,
            name = name,
            date = date,
            location = location,
            organiser = organiser,
            type = type,
            status = status,
            amount = validation.amount
        )

        if (editingId == NO_ID) {
            viewModel.insert(event) {
                Toast.makeText(this, R.string.event_added_message, Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            viewModel.update(event) { updatedRows ->
                if (updatedRows > 0) Toast.makeText(this, R.string.event_updated_message, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun showValidationError(result: ValidationResult) {
        when (result.field) {
            "name" -> nameInput.error = result.message
            "date" -> { dateErrorText.text = result.message; dateErrorText.visibility = View.VISIBLE }
            "location" -> locationInput.error = result.message
            "organiser" -> organiserInput.error = result.message
            "type" -> { typeErrorText.text = result.message; typeErrorText.visibility = View.VISIBLE }
            "status" -> { statusErrorText.text = result.message; statusErrorText.visibility = View.VISIBLE }
            "amount" -> amountInput.error = result.message
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_SELECTED_DATE, selectedDate)
        outState.putLong(STATE_EDITING_ID, editingId)
        super.onSaveInstanceState(outState)
    }

    private fun applySystemBarInsets(root: View) {
        val initialLeft = root.paddingLeft
        val initialTop = root.paddingTop
        val initialRight = root.paddingRight
        val initialBottom = root.paddingBottom
        root.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(initialLeft + bars.left, initialTop + bars.top, initialRight + bars.right, initialBottom + bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(initialLeft + insets.systemWindowInsetLeft, initialTop + insets.systemWindowInsetTop, initialRight + insets.systemWindowInsetRight, initialBottom + insets.systemWindowInsetBottom)
            }
            insets
        }
        root.requestApplyInsets()
    }

    companion object {
        const val EXTRA_ID = "extra_event_id"
        const val EXTRA_NAME = "extra_event_name"
        const val EXTRA_DATE = "extra_event_date"
        const val EXTRA_LOCATION = "extra_event_location"
        const val EXTRA_ORGANISER = "extra_event_organiser"
        const val EXTRA_TYPE = "extra_event_type"
        const val EXTRA_STATUS = "extra_event_status"
        const val EXTRA_AMOUNT = "extra_event_amount"
        private const val STATE_SELECTED_DATE = "selected_date"
        private const val STATE_EDITING_ID = "editing_id"
        private const val NO_ID = -1L
    }
}

private object BigDecimalFormatter {
    fun format(value: Double): String = java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
}
