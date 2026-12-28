package com.dirtyredz.astromath.bonus

import com.dirtyredz.astromath.game.RankCatalog
import kotlin.random.Random

internal fun Int.ringLabel() = toString().replace('-', '−')

internal data class Ring(
    val prompt: String,
    val choices: List<Int>,
    val answer: Int,
    val working: String,
    val dots: Int = 0,
)

internal class RingCourse(level: Int, private val random: Random = Random.Default) {
    private val grade = RankCatalog.atLevel(level).grade
    private val pool = when (grade) {
        0 -> (1..5).toList()
        1 -> (1..19).toList()
        2 -> (10..89).toList()
        4 -> (2..5).toList()
        5 -> listOf(12, 18, 24, 36)
        7 -> (-10..10).filter { it != 0 }
        9, 10 -> (1..9).toList()
        11, 12 -> (1..6).toList()
        else -> (1..10).toList()
    }

    val rings = buildList<Ring> {
        var last: Int? = null
        while (size < 8) {
            val cycle = pool.shuffled(random).toMutableList()
            if (cycle.first() == last) cycle.add(cycle.removeAt(0))
            for (n in cycle) {
                add(question(n))
                last = n
                if (size == 8) break
            }
        }
    }

    private fun question(n: Int): Ring {
        fun ring(prompt: String, answer: Int, working: String,
                 distractors: List<Int> = listOf(answer - 1, answer + 1)): Ring {
            val choices = (distractors + answer).shuffled(random)
            return Ring(prompt, choices, answer, working, if (grade == 0) n else 0)
        }
        return when (grade) {
            0 -> ring("Count the dots", n, "$n ${if (n == 1) "dot needs" else "dots need"} ring $n.",
                pool.filter { it != n }.shuffled(random).take(2))
            1 -> ring("One more than $n", n + 1, "$n + 1 = ${n + 1}")
            2 -> ring("Ten more than $n", n + 10, "$n + 10 = ${n + 10}", listOf(n + 1, n - 10))
            3 -> ring("Double $n", 2 * n, "$n + $n = ${2 * n}")
            4 -> {
                val k = random.nextInt(2, 11)
                val a = n * k
                val wrong = (1..50).filter { it % n != 0 && kotlin.math.abs(it - a) <= 4 }
                ring("A multiple of $n", a, "$n × $k = $a", wrong.shuffled(random).take(2))
            }
            5 -> {
                val (factors, wrong) = (2..10).partition { n % it == 0 }
                val a = factors.random(random)
                ring("A factor of $n", a, "$a × ${n / a} = $n", wrong.shuffled(random).take(2))
            }
            6 -> ring("10% of ${10 * n}", n, "${10 * n} ÷ 10 = $n")
            7 -> {
                val x = n.ringLabel()
                ring("Opposite of $x", -n, "$x + (${(-n).ringLabel()}) = 0", listOf(n, 0))
            }
            8 -> ring("Find √${n * n}", n, "$n × $n = ${n * n}")
            9 -> ring("f(x) = 2x + 1\nFind f($n)", 2 * n + 1, "2 × $n + 1 = ${2 * n + 1}")
            10 -> ring("f(x) = x² + 1\nFind f($n)", n * n + 1, "$n × $n + 1 = ${n * n + 1}")
            else -> {
                val power = 1 shl n
                val work = List(n) { "2" }.joinToString(" × ") + " = $power"
                if (grade == 11) ring("Find 2${"⁰¹²³⁴⁵⁶"[n]}", power, work, listOf(power / 2, power * 2))
                else ring("Find x in 2ˣ = $power", n, "$work\nx = $n")
            }
        }
    }
}
