package com.dirtyredz.astromath.reactor

import com.dirtyredz.astromath.math.*
import org.junit.Assert.*
import org.junit.Test

class ReactorLayoutTest {
    @Test fun boardCoreMatchesTheMockupAndFitsBetweenHeaderAndDeck() {
        val view = ReactorLayout(1080f, 1920f)
        assertEquals(.70f, view.coreScale, .03f)
        val phone = ReactorLayout(412f, 915f)
        assertEquals(.81f, phone.coreScale, .001f)
        assertEquals(234f, phone.coreY, 1f)
        assertEquals(329f, phone.deck, 1f)
        assertEquals(833f, phone.submit.y, 1f)
    }

    @Test fun portraitTargetsFitAndStaySeparateAcrossBothDepths() {
        for ((width, height) in listOf(320f to 569f, 360f to 800f, 412f to 915f, 1080f to 1920f)) {
            val view = ReactorLayout(width, height)
            for (single in listOf(true, false)) {
                val targets = mutableListOf(view.pause, view.undo, view.reset, view.submit)
                for (socket in Socket.entries) {
                    if (single && socket != Socket.ANSWER) continue
                    repeat(if (socket == Socket.ANSWER) 3 else 2) {
                        targets.add(view.chip(socket, it, single))
                    }
                }
                for (a in targets + view.action) {
                    assertTrue(minOf(a.w, a.h) * width / 412 >= 57.99f)
                    assertTrue(a.x >= 0 && a.y >= 0 && a.x + a.w <= 412 && a.y + a.h <= view.height)
                }
                for (a in targets) for (b in targets) if (a !== b) {
                    assertTrue(a.x + a.w <= b.x || b.x + b.w <= a.x || a.y + a.h <= b.y || b.y + b.h <= a.y)
                }
                assertTrue(view.pause.y + view.pause.h < view.clockTop)
                assertTrue(view.clockEnd <= view.coreY - 114 * view.coreScale)
                assertTrue(view.coreY + 114 * view.coreScale <= view.deck)
                assertTrue(view.equationTop > view.deck)
                assertTrue(view.equationEnd + 10 < view.hintY)
                assertTrue(view.hintY + 17 < view.columnY && view.columnY + 11 < view.tray)
                assertTrue(view.card.cardTop > view.equationEnd)
                assertTrue(view.card.bottom - view.card.cardTop >= 220)
                assertTrue(view.card.bottom < view.action.y)
                assertTrue(view.card.cardTop + 268 * view.card.cardScale <= view.action.y)
            }
        }
    }

    @Test fun lowerDeckRingsAreDrawnOnlyWhereTheControlsLeaveThemClear() {
        for ((width, height) in listOf(412f to 732f, 1080f to 1920f)) {
            assertFalse(ReactorLayout(width, height).lowerRings)
        }
        for ((width, height) in listOf(360f to 800f, 412f to 915f)) {
            assertTrue(ReactorLayout(width, height).lowerRings)
        }
    }

    @Test fun teachingTouchAreaCoversTheWholeDrawnButton() {
        for ((width, height) in listOf(320f to 569f, 360f to 800f, 412f to 915f, 1080f to 1920f)) {
            val view = ReactorLayout(width, height)
            assertTrue(view.action.y <= view.card.actionY - 1.5f)
            assertTrue(view.action.y + view.action.h >= view.card.actionY + 59.5f)
        }
    }

    @Test fun teachingHitRectangleEqualsThePaintedButtonAndStroke() {
        // Short viewports, where the minimum touch size does not exceed the painted height.
        for ((width, height) in listOf(412f to 732f, 1080f to 1920f)) {
            val view = ReactorLayout(width, height)
            // Art.button paints (46, actionY) 320 x 58 with a centred 3-unit stroke.
            assertEquals(Target(44.5f, view.card.actionY - 1.5f, 323f, 61f), view.action)
        }
    }

    @Test fun signedPartsAndBothLinesStayAttachedToTheRequestedValue() {
        val view = ReactorLayout(360f, 800f)
        fun puzzle(band: Int, expression: Expression) = EquationPuzzle(RankedProblem(
            PatrolMix.Slot(PatrolMix.Role.DESTINATION, band), expression, listOf(expression.answer, 7, 8)))
        val signed = puzzle(32, Arithmetic(-6, Op.DIV, -2))
        assertEquals("(−6) ÷ (−2) = 3", signed.row(signed.solution))
        val function = puzzle(44, Quadratic(2, 3, 5))
        assertEquals(listOf("f(x) = (x − 2)² + 3", "Find f(5)"), function.lines)
        assertEquals("f(5) = 12", function.row(function.solution))
        val rate = puzzle(25, Rate(12, 2))
        assertTrue(view.slot(Socket.ANSWER, rate).x < view.slot(Socket.ANSWER, function).x)
    }
}
