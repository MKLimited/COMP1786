package com.example.bmicalculator

/** Measurement units accepted by the BMI calculator. */
enum class WeightUnit {
    KILOGRAMS,
    POUNDS
}

enum class HeightUnit {
    CENTIMETRES,
    METRES
}

enum class InputField {
    WEIGHT,
    HEIGHT
}

enum class BmiCategory(val displayName: String) {
    UNDERWEIGHT("Underweight"),
    HEALTHY_WEIGHT("Healthy weight"),
    OVERWEIGHT("Overweight"),
    OBESITY("Obesity")
}

sealed class BmiCalculationOutcome {
    data class Success(
        val bmi: Double,
        val category: BmiCategory
    ) : BmiCalculationOutcome()

    data class ValidationError(
        val field: InputField,
        val message: String
    ) : BmiCalculationOutcome()
}

/**
 * Contains the BMI calculation and input validation rules.
 * This class has no Android dependencies, so its behaviour can be unit-tested
 * independently from the Activity and XML interface.
 *
 * The accepted input ranges are implementation assumptions. The coursework
 * brief asks for reasonable ranges but does not define exact numerical limits.
 */
object BmiCalculator {
    private const val POUNDS_TO_KILOGRAMS = 0.45359237
    private const val MIN_WEIGHT_KG = 1.0
    private const val MAX_WEIGHT_KG = 500.0
    private const val MIN_HEIGHT_METRES = 0.50
    private const val MAX_HEIGHT_METRES = 2.50

    fun calculate(
        weight: Double,
        weightUnit: WeightUnit,
        height: Double,
        heightUnit: HeightUnit
    ): BmiCalculationOutcome {
        if (!weight.isFinite() || weight <= 0.0) {
            return BmiCalculationOutcome.ValidationError(
                field = InputField.WEIGHT,
                message = "Enter a weight greater than zero."
            )
        }

        if (!height.isFinite() || height <= 0.0) {
            return BmiCalculationOutcome.ValidationError(
                field = InputField.HEIGHT,
                message = "Enter a height greater than zero."
            )
        }

        val weightInKilograms = when (weightUnit) {
            WeightUnit.KILOGRAMS -> weight
            WeightUnit.POUNDS -> weight * POUNDS_TO_KILOGRAMS
        }

        val heightInMetres = when (heightUnit) {
            HeightUnit.CENTIMETRES -> height / 100.0
            HeightUnit.METRES -> height
        }

        if (weightInKilograms !in MIN_WEIGHT_KG..MAX_WEIGHT_KG) {
            return BmiCalculationOutcome.ValidationError(
                field = InputField.WEIGHT,
                message = "Weight must be equivalent to a value between 1 kg and 500 kg."
            )
        }

        if (heightInMetres !in MIN_HEIGHT_METRES..MAX_HEIGHT_METRES) {
            return BmiCalculationOutcome.ValidationError(
                field = InputField.HEIGHT,
                message = "Height must be between 0.50 m and 2.50 m."
            )
        }

        val bmi = weightInKilograms / (heightInMetres * heightInMetres)
        val category = when {
            bmi < 18.5 -> BmiCategory.UNDERWEIGHT
            bmi < 25.0 -> BmiCategory.HEALTHY_WEIGHT
            bmi < 30.0 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESITY
        }

        return BmiCalculationOutcome.Success(
            bmi = bmi,
            category = category
        )
    }
}
