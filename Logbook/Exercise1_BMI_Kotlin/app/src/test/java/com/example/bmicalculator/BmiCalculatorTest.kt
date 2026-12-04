package com.example.bmicalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BmiCalculatorTest {

    @Test
    fun calculatesHealthyWeightForMetricInputs() {
        val result = BmiCalculator.calculate(
            weight = 70.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 175.0,
            heightUnit = HeightUnit.CENTIMETRES
        )

        assertTrue(result is BmiCalculationOutcome.Success)
        result as BmiCalculationOutcome.Success
        assertEquals(22.857, result.bmi, 0.01)
        assertEquals(BmiCategory.HEALTHY_WEIGHT, result.category)
    }

    @Test
    fun convertsPoundsAndMetresBeforeCalculating() {
        val result = BmiCalculator.calculate(
            weight = 154.3235835,
            weightUnit = WeightUnit.POUNDS,
            height = 1.75,
            heightUnit = HeightUnit.METRES
        )

        assertTrue(result is BmiCalculationOutcome.Success)
        result as BmiCalculationOutcome.Success
        assertEquals(22.857, result.bmi, 0.02)
    }

    @Test
    fun identifiesUnderweightCategory() {
        val result = BmiCalculator.calculate(
            weight = 50.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 180.0,
            heightUnit = HeightUnit.CENTIMETRES
        )

        assertTrue(result is BmiCalculationOutcome.Success)
        result as BmiCalculationOutcome.Success
        assertEquals(BmiCategory.UNDERWEIGHT, result.category)
    }

    @Test
    fun identifiesOverweightCategory() {
        val result = BmiCalculator.calculate(
            weight = 80.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 170.0,
            heightUnit = HeightUnit.CENTIMETRES
        )

        assertTrue(result is BmiCalculationOutcome.Success)
        result as BmiCalculationOutcome.Success
        assertEquals(BmiCategory.OVERWEIGHT, result.category)
    }

    @Test
    fun identifiesObesityCategory() {
        val result = BmiCalculator.calculate(
            weight = 90.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 170.0,
            heightUnit = HeightUnit.CENTIMETRES
        )

        assertTrue(result is BmiCalculationOutcome.Success)
        result as BmiCalculationOutcome.Success
        assertEquals(BmiCategory.OBESITY, result.category)
    }

    @Test
    fun acceptsBoundaryValuesForConfiguredRanges() {
        val minimum = BmiCalculator.calculate(
            weight = 1.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 0.50,
            heightUnit = HeightUnit.METRES
        )
        val maximum = BmiCalculator.calculate(
            weight = 500.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 2.50,
            heightUnit = HeightUnit.METRES
        )

        assertTrue(minimum is BmiCalculationOutcome.Success)
        assertTrue(maximum is BmiCalculationOutcome.Success)
    }

    @Test
    fun rejectsWeightOutsideTheConfiguredRange() {
        val result = BmiCalculator.calculate(
            weight = 0.5,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 170.0,
            heightUnit = HeightUnit.CENTIMETRES
        )

        assertTrue(result is BmiCalculationOutcome.ValidationError)
        result as BmiCalculationOutcome.ValidationError
        assertEquals(InputField.WEIGHT, result.field)
    }

    @Test
    fun rejectsHeightOutsideTheConfiguredRange() {
        val result = BmiCalculator.calculate(
            weight = 70.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 260.0,
            heightUnit = HeightUnit.CENTIMETRES
        )

        assertTrue(result is BmiCalculationOutcome.ValidationError)
        result as BmiCalculationOutcome.ValidationError
        assertEquals(InputField.HEIGHT, result.field)
    }

    @Test
    fun rejectsNonPositiveAndNonFiniteValues() {
        val zeroWeight = BmiCalculator.calculate(
            weight = 0.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = 1.7,
            heightUnit = HeightUnit.METRES
        )
        val infiniteHeight = BmiCalculator.calculate(
            weight = 70.0,
            weightUnit = WeightUnit.KILOGRAMS,
            height = Double.POSITIVE_INFINITY,
            heightUnit = HeightUnit.METRES
        )

        assertTrue(zeroWeight is BmiCalculationOutcome.ValidationError)
        assertTrue(infiniteHeight is BmiCalculationOutcome.ValidationError)
    }
}
