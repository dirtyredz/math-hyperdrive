package com.dirtyredz.astromath.math

internal object Curriculum {
    // Each band maps a finite index range to legal operands, including repeated
    // facts. Scanning it in order also works when the random source never varies.
    val indices = 0 until 360

    fun candidate(band: Int, index: Int): Expression = when (band) {
        in 0..12 -> sums(band, index)
        in 13..24 -> factors(band, index)
        in 25..36 -> middleSchool(band, index)
        in 37..52 -> highSchool(band, index)
        else -> error("Unknown band $band")
    }

    val limits = listOf(4, 5, 5, 8, 10, 12, 15, 18, 20, 30, 50, 75, 100)

    private fun sums(band: Int, index: Int): Arithmetic {
        val subtract = band == 2 || (band >= 3 && index % 2 == 1)
        val n = if (band >= 3) index / 2 else index
        val limit = limits[band]
        val total = when (band) {
            in 0..4 -> 2 + n % (limit - 1)
            in 5..8 -> 9 + n % (limit - 8)
            9 -> 20 + n % 11
            else -> 21 + n % (limit - 20)
        }
        val split = when (band) {
            in 0..4 -> 1 + n / (limit - 1) % (total - 1)
            in 5..8 -> 1 + n / (limit - 8) % (total - 1)
            9 -> 10 + n / 11 % (total % 10 + 1)
            else -> {
                val ones = total % 10
                val carry = ones < 9 && n / (limit - 20) % 2 == 0
                val units = if (carry) ones + 1 + n % (9 - ones) else n % (ones + 1)
                10 * (1 + n % (total / 10 - 1)) + units
            }
        }
        return if (subtract) Arithmetic(total, Op.SUB, split) else Arithmetic(total - split, Op.ADD, split)
    }

    private fun factors(band: Int, index: Int): Arithmetic {
        val mixed = band == 15 || band == 16
        val n = if (mixed) index / 2 else index
        val divide = band == 14 || band in 19..22 || (mixed && index % 2 == 1)
        val (x, y) = when (band) {
            13, 14 -> 1 + n % 10 to if (n / 10 % 2 == 0) 2 else 5
            15 -> 1 + n % 10 to 3 + n / 10 % 2
            16 -> 1 + n % 9 to 6 + n / 9 % 4
            17, 19 -> 11 + n % 9 to 2 + n / 9 % 4
            18, 20 -> 11 + n % 9 to 6 + n / 9 % 4
            21 -> 2 + n % 15 to 10 + n / 15 % 3
            22 -> 2 + n % 9 to 13 + n / 9 % 7
            23 -> 10 + n % 10 to 10
            else -> 11 + n % 6 to 11 + n / 6 % 2
        }
        return if (divide) Arithmetic(x * y, Op.DIV, y) else Arithmetic(x, Op.MUL, y)
    }

    private fun middleSchool(band: Int, n: Int): Expression {
        val a = 1 + n % 9
        val b = 1 + n / 9 % 9
        val signed = if (n / 81 % 2 == 0) a else -a
        val x = n % 25 - 12
        return when (band) {
            25, 26 -> {
                val hours = if (band == 25) 2 + n / 6 % 4 else 6 + n / 12 % 7
                Rate(hours * (1 + n % (if (band == 25) 6 else 12)), hours)
            }
            27 -> Percent(if (n % 2 == 0) 50 else 25, 4 * (1 + n / 2 % 24))
            28 -> Percent(listOf(10, 20, 30, 40, 60, 75)[n % 6], 20 * (1 + n / 6 % 5))
            29 -> Arithmetic(if (a + b <= 10) signed else a, Op.ADD, -b)
            30 -> Arithmetic(signed, Op.SUB, -b)
            31 -> Arithmetic(signed, Op.MUL, -b)
            32 -> Arithmetic(signed * -b, Op.DIV, -b)
            33 -> Root(1 + n % 12)
            34 -> Equation(a, 0, a * x, false)
            35 -> Equation(a, b, a * x + b, false)
            else -> Equation(a, b, a * (x + b), true)
        }
    }

    private fun highSchool(band: Int, n: Int): Expression {
        val input = 1 + n % 9
        val coefficient = 1 + n / 9 % 9
        val shift = 1 + n / 81 % 4
        return when (band) {
            37 -> Affine(coefficient, 0, input)
            38 -> Affine(coefficient, shift, input)
            39 -> Affine(coefficient, shift, -input)
            40 -> Affine(-coefficient, if (n % 2 == 0) shift else -shift, input)
            41 -> Quadratic(0, 0, input)
            42 -> Quadratic(0, coefficient, input)
            43 -> Quadratic(shift, 0, input)
            44 -> Quadratic(shift, coefficient, input)
            else -> {
                val task = when (band) {
                    in 45..48 -> PowerTask.VALUE
                    49, 50 -> PowerTask.EXPONENT
                    else -> PowerTask.LOG
                }
                val base = when (band) {
                    45, 49, 51 -> 2
                    46 -> 2 + n / 6 % 2
                    47 -> 3 + n / 6 % 2
                    else -> 3 + n / 6 % 3
                }
                val maxExponent = when (base) {
                    2 -> if (band == 45) 6 else 9
                    3 -> 6
                    else -> 4
                }
                Power(base, 1 + n % maxExponent, task)
            }
        }
    }
}
