package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.math.*
import kotlin.random.Random

internal enum class Socket { SIGN, NUMBER, ANSWER }

internal data class Draft(val sign: Op? = null, val number: Int? = null, val answer: Int? = null) {
    fun label(socket: Socket): String? = when (socket) {
        Socket.SIGN -> sign?.symbol
        Socket.NUMBER -> number?.let(::operand)
        Socket.ANSWER -> answer?.toString()?.replace('-', '−')
    }
}

internal class EquationPuzzle(val problem: RankedProblem, random: Random = Random.Default) {
    private val fact = problem.expression as? Arithmetic
    val solution = Draft(fact?.op, fact?.b, problem.answer)
    val signs: List<Op>
    val numbers: List<Int>
    val answers = problem.choices
    val sockets = if (fact == null) listOf(Socket.ANSWER) else Socket.entries
    val lines = problem.display(false).replace('-', '−').lines()
    val request = lines.last().removePrefix("Find ").let { if ('?' in it) it else "$it = ?" }

    init {
        if (fact == null) {
            signs = emptyList()
            numbers = emptyList()
        } else {
            val band = problem.slot.band
            val parts = Curriculum.indices.map { Curriculum.candidate(band, it) as Arithmetic }
            fun valid(ops: List<Op>, values: List<Int>): Boolean {
                for (op in ops) for (b in values) {
                    if (op == Op.DIV && (b == 0 || fact.a % b != 0)) return false
                    val result = op.evaluate(fact.a, b)
                    if (band < 29 && result < 0) return false
                    if (result in answers && Draft(op, b, result) != solution) return false
                }
                return true
            }
            val extraSign = parts.map { it.op }.distinct().shuffled(random).firstOrNull {
                it != fact.op && valid(listOf(fact.op, it), listOf(fact.b))
            }
            signs = listOfNotNull(fact.op, extraSign).shuffled(random)
            val extraNumber = parts.map { it.b }.distinct().shuffled(random).firstOrNull {
                it != fact.b && valid(signs, listOf(fact.b, it))
            }
            numbers = listOfNotNull(fact.b, extraNumber).shuffled(random)
        }
    }

    fun fit(draft: Draft, socket: Socket, index: Int) = when (socket) {
        Socket.SIGN -> draft.copy(sign = signs[index])
        Socket.NUMBER -> draft.copy(number = numbers[index])
        Socket.ANSWER -> draft.copy(answer = answers[index])
    }

    fun count(socket: Socket) = when (socket) {
        Socket.SIGN -> signs.size
        Socket.NUMBER -> numbers.size
        Socket.ANSWER -> answers.size
    }

    fun row(draft: Draft): String {
        val value = draft.label(Socket.ANSWER) ?: "?"
        if (fact == null) return request.replace("?", value)
        val sign = draft.label(Socket.SIGN) ?: "?"
        val number = draft.label(Socket.NUMBER) ?: "?"
        return "${operand(fact.a)} $sign $number = $value"
    }
}
