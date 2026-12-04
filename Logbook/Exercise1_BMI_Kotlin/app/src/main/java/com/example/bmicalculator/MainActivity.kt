package com.example.bmicalculator

import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.text.Editable
import android.text.TextWatcher
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var weightInput: EditText
    private lateinit var heightInput: EditText
    private lateinit var weightUnitSpinner: Spinner
    private lateinit var heightUnitSpinner: Spinner
    private lateinit var resultCard: LinearLayout
    private lateinit var bmiValueText: TextView
    private lateinit var categoryText: TextView
    private lateinit var resultMessageText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        applySystemBarInsets()
        bindViews()
        configureUnitSpinners()
        configureInputBehaviour()

        findViewById<Button>(R.id.calculateButton).setOnClickListener {
            hideKeyboard()
            calculateAndDisplayBmi()
        }

        findViewById<Button>(R.id.resetButton).setOnClickListener {
            resetForm()
        }
    }

    /** Keeps the scrollable content clear of system bars on edge-to-edge devices. */
    private fun applySystemBarInsets() {
        val rootView = findViewById<View>(R.id.mainScrollView)
        val initialLeft = rootView.paddingLeft
        val initialTop = rootView.paddingTop
        val initialRight = rootView.paddingRight
        val initialBottom = rootView.paddingBottom

        rootView.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val systemBars = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                view.setPadding(
                    initialLeft + systemBars.left,
                    initialTop + systemBars.top,
                    initialRight + systemBars.right,
                    initialBottom + systemBars.bottom
                )
            } else {
                view.setPadding(
                    initialLeft + insets.systemWindowInsetLeft,
                    initialTop + insets.systemWindowInsetTop,
                    initialRight + insets.systemWindowInsetRight,
                    initialBottom + insets.systemWindowInsetBottom
                )
            }
            insets
        }
        rootView.requestApplyInsets()
    }

    private fun bindViews() {
        weightInput = findViewById(R.id.weightInput)
        heightInput = findViewById(R.id.heightInput)
        weightUnitSpinner = findViewById(R.id.weightUnitSpinner)
        heightUnitSpinner = findViewById(R.id.heightUnitSpinner)
        resultCard = findViewById(R.id.resultCard)
        bmiValueText = findViewById(R.id.bmiValueText)
        categoryText = findViewById(R.id.categoryText)
        resultMessageText = findViewById(R.id.resultMessageText)
    }

    private fun configureUnitSpinners() {
        ArrayAdapter.createFromResource(
            this,
            R.array.weight_units,
            R.layout.spinner_selected_item
        ).also { adapter ->
            adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
            weightUnitSpinner.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            this,
            R.array.height_units,
            R.layout.spinner_selected_item
        ).also { adapter ->
            adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
            heightUnitSpinner.adapter = adapter
        }

        weightUnitSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                weightInput.error = null
                hideResult()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        heightUnitSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                heightInput.error = null
                hideResult()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun configureInputBehaviour() {
        addInputChangeListener(weightInput)
        addInputChangeListener(heightInput)

        heightInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard()
                calculateAndDisplayBmi()
                true
            } else {
                false
            }
        }
    }

    private fun addInputChangeListener(input: EditText) {
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                input.error = null
                hideResult()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun calculateAndDisplayBmi() {
        weightInput.error = null
        heightInput.error = null
        hideResult()

        val weight = parseNumber(weightInput, getString(R.string.weight_label)) ?: return
        val height = parseNumber(heightInput, getString(R.string.height_label)) ?: return

        val selectedWeightUnit = if (weightUnitSpinner.selectedItemPosition == 0) {
            WeightUnit.KILOGRAMS
        } else {
            WeightUnit.POUNDS
        }

        val selectedHeightUnit = if (heightUnitSpinner.selectedItemPosition == 0) {
            HeightUnit.CENTIMETRES
        } else {
            HeightUnit.METRES
        }

        when (
            val outcome = BmiCalculator.calculate(
                weight = weight,
                weightUnit = selectedWeightUnit,
                height = height,
                heightUnit = selectedHeightUnit
            )
        ) {
            is BmiCalculationOutcome.Success -> displayResult(outcome)
            is BmiCalculationOutcome.ValidationError -> displayValidationError(outcome)
        }
    }

    private fun parseNumber(input: EditText, fieldName: String): Double? {
        val rawValue = input.text.toString().trim()
        // Accept a comma as a decimal separator as well as a full stop.
        val parsedValue = rawValue.replace(',', '.').toDoubleOrNull()

        if (parsedValue == null || !parsedValue.isFinite()) {
            input.error = getString(
                R.string.error_valid_number,
                fieldName.lowercase(Locale.ROOT)
            )
            input.requestFocus()
            return null
        }

        return parsedValue
    }

    private fun displayValidationError(error: BmiCalculationOutcome.ValidationError) {
        val targetInput = when (error.field) {
            InputField.WEIGHT -> weightInput
            InputField.HEIGHT -> heightInput
        }
        targetInput.error = error.message
        targetInput.requestFocus()
    }

    private fun displayResult(result: BmiCalculationOutcome.Success) {
        bmiValueText.text = String.format(Locale.US, "%.1f", result.bmi)
        categoryText.text = result.category.displayName

        val appearance = when (result.category) {
            BmiCategory.UNDERWEIGHT -> CategoryAppearance(
                foreground = getColor(R.color.result_underweight),
                background = getColor(R.color.result_underweight_soft),
                message = getString(R.string.message_underweight)
            )

            BmiCategory.HEALTHY_WEIGHT -> CategoryAppearance(
                foreground = getColor(R.color.result_healthy),
                background = getColor(R.color.result_healthy_soft),
                message = getString(R.string.message_healthy)
            )

            BmiCategory.OVERWEIGHT -> CategoryAppearance(
                foreground = getColor(R.color.result_overweight),
                background = getColor(R.color.result_overweight_soft),
                message = getString(R.string.message_overweight)
            )

            BmiCategory.OBESITY -> CategoryAppearance(
                foreground = getColor(R.color.result_obesity),
                background = getColor(R.color.result_obesity_soft),
                message = getString(R.string.message_obesity)
            )
        }

        categoryText.setTextColor(appearance.foreground)
        resultMessageText.text = appearance.message
        categoryText.background = roundedBackground(
            colour = getColor(R.color.card_background),
            radius = resources.getDimension(R.dimen.card_corner_radius),
            strokeColour = appearance.foreground
        )
        resultCard.background = roundedBackground(
            colour = appearance.background,
            radius = resources.getDimension(R.dimen.card_corner_radius),
            strokeColour = appearance.foreground
        )
        resultCard.visibility = android.view.View.VISIBLE
        resultCard.announceForAccessibility(
            "BMI ${String.format(Locale.US, "%.1f", result.bmi)}. ${result.category.displayName}."
        )
    }

    private fun roundedBackground(
        colour: Int,
        radius: Float,
        strokeColour: Int? = null
    ): GradientDrawable = GradientDrawable().apply {
        setColor(colour)
        cornerRadius = radius
        strokeColour?.let {
            setStroke(resources.getDimensionPixelSize(R.dimen.result_border_width), it)
        }
    }

    private fun hideResult() {
        resultCard.visibility = android.view.View.GONE
    }

    private fun resetForm() {
        weightInput.text.clear()
        heightInput.text.clear()
        weightInput.error = null
        heightInput.error = null
        weightUnitSpinner.setSelection(0)
        heightUnitSpinner.setSelection(0)
        hideResult()
        hideKeyboard()
    }

    private fun hideKeyboard() {
        val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
    }

    private data class CategoryAppearance(
        val foreground: Int,
        val background: Int,
        val message: String
    )
}
