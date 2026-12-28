package com.dirtyredz.astromath.math

enum class Op(val symbol: String) {
    ADD("+"), SUB("−"), MUL("×"), DIV("÷");

    fun evaluate(a: Int, b: Int) = when (this) {
        ADD -> a + b
        SUB -> a - b
        MUL -> a * b
        DIV -> a / b
    }
}

data class RankedProblem(val slot: PatrolMix.Slot, val expression: Expression, val choices: List<Int>) {
    val prompt get() = expression.prompt
    val answer get() = expression.answer
    val steps = expression.steps

    fun display(solved: Boolean): String {
        val value = if (solved) answer.toString() else "?"
        return when {
            expression is Affine || expression is Quadratic ->
                if (solved) "$prompt = $value" else prompt.replace("\n", "\nFind ")
            expression is Equation || (expression is Power && expression.task == PowerTask.EXPONENT) ->
                "$prompt\nx = $value"
            expression is Rate -> "${expression.distance} km in ${expression.hours} h\n$value km in 1 h"
            else -> "$prompt = $value"
        }
    }
}

private fun signed(n: Int) = n.toString().replace('-', '−')
internal fun operand(n: Int) = if (n < 0) "(−${-n})" else n.toString()
private fun offset(n: Int) = when {
    n < 0 -> " − ${-n}"
    n > 0 -> " + $n"
    else -> ""
}

sealed interface Expression {
    val prompt: String
    val answer: Int
    val steps: List<String>
}

data class Arithmetic(val a: Int, val op: Op, val b: Int) : Expression {
    override val prompt = "${operand(a)} ${op.symbol} ${operand(b)}"
    override val answer = op.evaluate(a, b)
    override val steps get() = when {
        op == Op.DIV -> listOf("${operand(answer)} × ${operand(b)} = $a", "$prompt = $answer")
        op == Op.MUL && a >= 10 -> {
            val tens = a / 10 * 10
            listOf("$tens × $b = ${tens * b}", "${a % 10} × $b = ${a % 10 * b}",
                "${tens * b} + ${a % 10 * b} = $answer")
        }
        op == Op.SUB && b < 0 -> listOf("$prompt = ${operand(a)} + ${-b}", "${operand(a)} + ${-b} = $answer")
        op == Op.MUL && (a < 0 || b < 0) -> listOf(
            "${kotlin.math.abs(a)} × ${kotlin.math.abs(b)} = ${kotlin.math.abs(answer)}", "$prompt = $answer")
        (op == Op.ADD || op == Op.SUB) && a >= 10 && b > 0 -> {
            val tens = b / 10 * 10
            val partial = op.evaluate(a, tens)
            listOf("$a ${op.symbol} $tens = $partial", "$partial ${op.symbol} ${b % 10} = $answer")
        }
        else -> listOf("$prompt = $answer")
    }
}

data class Rate(val distance: Int, val hours: Int) : Expression {
    override val prompt = "$distance km in $hours h. How many km in 1 h?"
    override val answer = distance / hours
    override val steps get() = listOf("$distance ÷ $hours = $answer", "$answer km in 1 h")
}

data class Percent(val percent: Int, val total: Int) : Expression {
    override val prompt = "$percent% of $total"
    override val answer = total * percent / 100
    override val steps get() = listOf("$total × $percent = ${total * percent}", "${total * percent} ÷ 100 = $answer")
}

data class Root(override val answer: Int) : Expression {
    val radicand = answer * answer
    override val prompt = "√$radicand"
    override val steps get() = listOf("$answer × $answer = $radicand", "$prompt = $answer")
}

data class Equation(val a: Int, val b: Int, val rhs: Int, val grouped: Boolean) : Expression {
    override val prompt = if (grouped) "$a(x${offset(b)}) = $rhs" else "${a}x${offset(b)} = $rhs"
    override val answer = if (grouped) rhs / a - b else (rhs - b) / a
    override val steps get() = when {
        grouped -> listOf("x${offset(b)} = $rhs ÷ $a", "x = ${rhs / a}${offset(-b)}", "x = $answer")
        b == 0 -> listOf("x = $rhs ÷ $a", "x = $answer")
        else -> listOf("${a}x = $rhs${offset(-b)}", "x = ${rhs - b} ÷ $a", "x = $answer")
    }
}

data class Affine(val a: Int, val b: Int, val x: Int) : Expression {
    override val prompt = "f(x) = ${operand(a)}x${offset(b)}\nf(${signed(x)})"
    override val answer = a * x + b
    override val steps get() = listOf("${operand(a)} × ${operand(x)} = ${a * x}", "${a * x}${offset(b)} = $answer")
}

data class Quadratic(val h: Int, val k: Int, val x: Int) : Expression {
    private val inner = x - h
    override val prompt = "f(x) = ${if (h == 0) "x" else "(x${offset(-h)})"}²${offset(k)}\nf(${signed(x)})"
    override val answer = inner * inner + k
    override val steps get() = listOf("(${signed(x)}${offset(-h)})²${offset(k)}",
        "${operand(inner)}² = ${inner * inner}", "${inner * inner}${offset(k)} = $answer")
}

enum class PowerTask { VALUE, EXPONENT, LOG }

data class Power(val base: Int, val exponent: Int, val task: PowerTask) : Expression {
    private val value = (1..exponent).fold(1) { product, _ -> product * base }
    private val power = "$base${"⁰¹²³⁴⁵⁶⁷⁸⁹"[exponent]}"
    override val prompt = when (task) {
        PowerTask.VALUE -> power
        PowerTask.EXPONENT -> "${base}ˣ = $value"
        PowerTask.LOG -> "log${"₀₁₂₃₄₅"[base]} $value"
    }
    override val answer = if (task == PowerTask.VALUE) value else exponent
    override val steps get() = listOf(
        List(exponent) { base }.joinToString(" × ") + " = $value",
        "$power = $value",
        when (task) {
            PowerTask.VALUE -> "Value = $value"
            PowerTask.EXPONENT -> "x = $exponent"
            PowerTask.LOG -> "$prompt = $exponent"
        }
    )
}
