package com.dirtyredz.astromath.math

import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class RankedPatrolTest {
    @Test fun freightKeepsSlotsFactsAndFallbackCapacityIncludingZero() {
        val constant = object : Random() {
            override fun nextBits(bitCount: Int) = 0
        }
        for (source in listOf(constant, Random(7), Random(31), Random(120))) {
            val generator = ProblemGenerator(source)
            for (saved in 0..324) {
                val patrol = generator.rankedPatrol(saved, nonnegative = true)
                assertEquals(PatrolMix.forPatrol(saved), patrol.map { it.slot })
                assertEquals(6, patrol.distinctBy { it.prompt }.size)
                for (p in patrol) {
                    assertTrue(p.answer >= 0)
                    checkExpression(p.slot.band, p.expression)
                }
                when (saved) {
                    74 -> {
                        val sum = patrol[3].expression as Arithmetic
                        assertEquals(sum.a, sum.b)
                        assertEquals(Arithmetic(sum.a, Op.MUL, 2), patrol.last().expression)
                    }
                    80 -> {
                        val product = patrol[1].expression as Arithmetic
                        assertEquals(Arithmetic(product.answer, Op.DIV, product.b), patrol.last().expression)
                    }
                    238 -> {
                        val affine = patrol.filter { it.slot.band == 40 }
                        assertEquals(4, affine.size)
                        assertTrue(affine.any { it.answer == 0 })
                    }
                }
            }
        }
    }

    @Test fun firstMultiplicationAndDivisionBuildOnEarlierFacts() {
        val generator = ProblemGenerator(Random(9))
        repeat(100) {
            val doubles = generator.rankedPatrol(74)
            val sum = doubles[3].expression as Arithmetic
            assertEquals(Op.ADD, sum.op)
            assertEquals(sum.a, sum.b)
            assertEquals(Arithmetic(sum.a, Op.MUL, 2), doubles.last().expression)
            val inverses = generator.rankedPatrol(80)
            val product = inverses[1].expression as Arithmetic
            assertEquals(Op.MUL, product.op)
            assertEquals(Arithmetic(product.answer, Op.DIV, product.b), inverses.last().expression)
        }
    }

    @Test fun everyPatrolAcrossOneHundredSeeds() {
        repeat(100) { seed ->
            val generator = ProblemGenerator(Random(seed))
            for (saved in 0..312) checkPatrol(generator, saved)
        }
    }

    @Test fun fallbackAndRepeatableLaunch() {
        val constant = ProblemGenerator(object : Random() {
            override fun nextBits(bitCount: Int) = 0
        })
        for (saved in 0..324) {
            checkPatrol(constant, saved)
            assertEquals(ProblemGenerator(Random(7)).rankedPatrol(saved),
                ProblemGenerator(Random(7)).rankedPatrol(saved))
        }
    }

    private fun checkPatrol(generator: ProblemGenerator, saved: Int) {
        val patrol = generator.rankedPatrol(saved)
        assertEquals(PatrolMix.forPatrol(saved), patrol.map { it.slot })
        assertEquals(6, patrol.map { it.prompt }.distinct().size)
        for (p in patrol) {
            assertEquals(3, p.choices.size)
            assertEquals(3, p.choices.distinct().size)
            assertEquals(1, p.choices.count { it == p.answer })
            val range = when (p.slot.band) {
                in 0..24 -> 0..198
                in 29..32, in 34..40 -> -99..99
                else -> 0..999
            }
            assertTrue(p.choices.all { it in range })
        }
    }

    @Test fun eachBandHasCapacityAndExactAnswers() {
        for (band in 0..52) {
            val prompts = mutableSetOf<String>()
            for (index in Curriculum.indices) {
                val expression = Curriculum.candidate(band, index)
                prompts.add(expression.prompt)
                assertTrue(expression.steps.size in 1..3)
                assertTrue(expression.steps.all { it.caption.isNotBlank() && it.equation.isNotBlank() })
                assertTrue(expression.steps.last().equation.contains(expression.answer.toString()))
                checkExpression(band, expression)
            }
            assertTrue("Band $band", prompts.size >= 6)
        }
    }

    private fun checkExpression(band: Int, e: Expression) {
        when (e) {
            is Arithmetic -> {
                when (e.op) {
                    Op.ADD -> assertEquals(e.a + e.b, e.answer)
                    Op.SUB -> assertEquals(e.a - e.b, e.answer)
                    Op.MUL -> assertEquals(e.a * e.b, e.answer)
                    Op.DIV -> {
                        assertTrue(e.b != 0)
                        assertEquals(e.a, e.answer * e.b)
                    }
                }
                when (band) {
                    in 0..12 -> {
                        val bounds = listOf(4, 5, 5, 8, 10, 12, 15, 18, 20, 30, 50, 75, 100)
                        assertTrue(listOf(e.a, e.b, e.answer).all { it in 0..bounds[band] })
                        if (band <= 1) assertEquals(Op.ADD, e.op)
                        if (band == 2) assertEquals(Op.SUB, e.op)
                        if (band == 9) assertTrue(e.b % 10 <= maxOf(e.answer, e.a) % 10)
                    }
                    in 13..24 -> checkFactors(band, e)
                    else -> {
                        assertTrue(band in 29..32)
                        assertEquals(listOf(Op.ADD, Op.SUB, Op.MUL, Op.DIV)[band - 29], e.op)
                        assertTrue(e.answer in -99..99)
                        assertTrue(e.prompt.contains("(−"))
                    }
                }
            }
            is Rate -> {
                assertTrue(band in 25..26 && e.hours in 2..12 && e.answer in 1..12)
                assertEquals(e.distance, e.hours * e.answer)
            }
            is Percent -> {
                assertTrue(band in 27..28 && e.percent in 1..99)
                assertEquals(e.total * e.percent, e.answer * 100)
            }
            is Root -> {
                assertEquals(33, band)
                assertTrue(e.answer in 1..12)
                assertEquals(e.radicand, e.answer * e.answer)
            }
            is Equation -> {
                assertTrue(band in 34..36 && e.a in 1..9 && e.answer in -12..12)
                assertEquals(band == 36, e.grouped)
                assertEquals(band == 34, e.b == 0)
                assertEquals(e.rhs, if (e.grouped) e.a * (e.answer + e.b) else e.a * e.answer + e.b)
            }
            is Affine -> {
                assertTrue(band in 37..40 && abs(e.a) <= 9 && abs(e.x) <= 9 && abs(e.b) <= 9)
                assertEquals(e.a * e.x + e.b, e.answer)
            }
            is Quadratic -> {
                val inner = e.x - e.h
                assertTrue(band in 41..44 && abs(inner) <= 9)
                assertEquals(inner * inner + e.k, e.answer)
            }
            is Power -> {
                assertTrue(e.base in 2..5 && e.exponent in 1..9)
                var power = 1
                repeat(e.exponent) { power *= e.base }
                assertTrue(power in 1..999)
                when (band) {
                    in 45..48 -> {
                        assertEquals(PowerTask.VALUE, e.task)
                        assertEquals(power, e.answer)
                    }
                    in 49..52 -> {
                        assertEquals(if (band <= 50) PowerTask.EXPONENT else PowerTask.LOG, e.task)
                        assertEquals(e.exponent, e.answer)
                        assertTrue(e.prompt.endsWith(" $power"))
                    }
                    else -> fail("Unexpected power in band $band")
                }
            }
        }
    }

    private fun checkFactors(band: Int, e: Arithmetic) {
        val factor = if (e.op == Op.DIV) e.answer else e.a
        assertTrue(maxOf(e.a, e.answer) <= 198)
        when (band) {
            13, 14 -> assertTrue(factor in 1..10 && e.b in listOf(2, 5))
            15 -> assertTrue(factor in 1..10 && e.b in 3..4)
            16 -> assertTrue(factor in 1..9 && e.b in 6..9)
            17, 19 -> assertTrue(factor in 11..19 && e.b in 2..5)
            18, 20 -> assertTrue(factor in 11..19 && e.b in 6..9)
            21 -> assertTrue(e.b in 10..12)
            22 -> assertTrue(e.b in 13..19)
            23 -> assertTrue(factor in 10..19 && e.b == 10)
            24 -> assertTrue(factor in 11..16 && e.b in 11..12)
        }
        when (band) {
            14, in 19..22 -> assertEquals(Op.DIV, e.op)
            15, 16 -> assertTrue(e.op == Op.MUL || e.op == Op.DIV)
            else -> assertEquals(Op.MUL, e.op)
        }
    }
}
