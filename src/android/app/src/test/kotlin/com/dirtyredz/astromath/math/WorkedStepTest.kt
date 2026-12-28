package com.dirtyredz.astromath.math

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkedStepTest {
    private fun check(expression: Expression, vararg expected: Pair<String, String>) {
        val steps = expression.steps
        assertEquals(expected.map { WorkedStep(it.first, it.second) }, steps)
        assertEquals(expected.joinToString(". ") { it.second }, steps.spoken())
    }

    @Test fun arithmetic() {
        check(Arithmetic(3, Op.ADD, 2), "Find the answer" to "3 + 2 = 5")
        check(Arithmetic(25, Op.SUB, 12), "Work with the tens" to "25 − 10 = 15",
            "Find the answer" to "15 − 2 = 13")
        check(Arithmetic(4, Op.SUB, -2), "Add the opposite" to "4 − (−2) = 4 + 2",
            "Find the answer" to "4 + 2 = 6")
        check(Arithmetic(-3, Op.MUL, 2), "Multiply without signs" to "3 × 2 = 6",
            "Find the answer" to "(−3) × 2 = -6")
        check(Arithmetic(12, Op.MUL, 3), "Work with the tens" to "10 × 3 = 30",
            "Work with the ones" to "2 × 3 = 6", "Find the answer" to "30 + 6 = 36")
        check(Arithmetic(12, Op.MUL, -3), "Add the opposite" to "10 × -3 = -30",
            "Add the opposite" to "2 × -3 = -6", "Find the answer" to "-30 + -6 = -36")
        check(Arithmetic(12, Op.DIV, 3), "Check by multiplying" to "4 × 3 = 12",
            "Find the answer" to "12 ÷ 3 = 4")
    }

    @Test fun ratesPercentsAndRoots() {
        check(Rate(60, 3), "Divide by the hours" to "60 ÷ 3 = 20", "Distance in one hour" to "20 km in 1 h")
        check(Percent(25, 40), "Multiply by 25" to "40 × 25 = 1000", "Divide by 100" to "1000 ÷ 100 = 10")
        check(Root(5), "Check the square" to "5 × 5 = 25", "Take the square root" to "√25 = 5")
    }

    @Test fun equations() {
        check(Equation(2, 3, 12, true), "Divide by 2" to "x + 3 = 12 ÷ 2",
            "Subtract 3" to "x = 6 − 3", "Find x" to "x = 3")
        check(Equation(2, 0, 12, true), "Divide by 2" to "x = 12 ÷ 2",
            "Subtract 0" to "x = 6", "Find x" to "x = 6")
        check(Equation(2, 0, 12, false), "Divide by 2" to "x = 12 ÷ 2", "Find x" to "x = 6")
        check(Equation(2, -2, 12, false), "Subtract -2" to "2x = 12 + 2",
            "Divide by 2" to "x = 14 ÷ 2", "Find x" to "x = 7")
    }

    @Test fun functions() {
        check(Affine(2, -1, -3), "Replace x with −3" to "2 × (−3) = -6", "Find the value" to "-6 − 1 = -7")
        check(Quadratic(4, -9, -5), "Replace x with −5" to "(−5 − 4)² − 9",
            "Square the difference" to "(−9)² = 81", "Subtract 9" to "81 − 9 = 72")
        check(Quadratic(0, 0, 3), "Replace x with 3" to "(3)²",
            "Square the number" to "3² = 9", "Read the result" to "9 = 9")
        check(Quadratic(-1, 2, 3), "Replace x with 3" to "(3 + 1)² + 2",
            "Square the difference" to "4² = 16", "Add 2" to "16 + 2 = 18")
    }

    @Test fun powers() {
        val factors = "Multiply the factors" to "2 × 2 × 2 = 8"
        val power = "Write as a power" to "2³ = 8"
        check(Power(2, 3, PowerTask.VALUE), factors, power, "Find the value" to "Value = 8")
        check(Power(2, 3, PowerTask.EXPONENT), factors, power, "Read the exponent" to "x = 3")
        check(Power(2, 3, PowerTask.LOG), factors, power, "Read the exponent" to "log₂ 8 = 3")
    }
}
