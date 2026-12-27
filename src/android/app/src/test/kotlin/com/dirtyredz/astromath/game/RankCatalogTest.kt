package com.dirtyredz.astromath.game

import com.dirtyredz.astromath.math.PatrolMix
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.math.PatrolMix.Role
import org.junit.Assert.*
import org.junit.Test

class RankCatalogTest {
    @Test fun meterResetsOnPromotionAndStopsAtTheEndOfTheLadder() {
        val pilot = Player("Maya", Picture.SUN, savedPatrols = 3)
        assertEquals(18, pilot.remaining)
        assertEquals("Cadet II", pilot.nextGoal)
        val promoted = pilot.copy(savedPatrols = 24)
        assertEquals("Level 5 of 52", promoted.levelLabel)
        assertEquals(36, promoted.remaining)
        assertEquals("Scout II", promoted.nextGoal)
        val last = pilot.copy(savedPatrols = 311)
        assertEquals("finish", last.nextGoal)
        assertEquals(6, last.remaining)
        for (saved in 312..313) {
            val practice = last.copy(savedPatrols = saved)
            assertTrue(practice.ladderComplete)
            assertEquals(0, practice.remaining)
        }
    }

    @Test fun patrolSizeKeepsSavedCreditAndRunLength() {
        assertEquals(6, RankCatalog.QUESTIONS_PER_PATROL)
        assertEquals(RankCatalog.QUESTIONS_PER_PATROL, RunEngine.QUESTION_COUNT)
        assertEquals(18, Player("Maya", Picture.SUN, savedPatrols = 3).completedQuestions)
    }

    @Test fun everyPromotionAndFinalCap() {
        assertEquals("Cadet I", RankCatalog.earned(0).title)
        assertEquals("Scout I", RankCatalog.earned(144).title)
        assertEquals("Fleet Admiral IV", RankCatalog.earned(1836).title)
        assertEquals(1872, RankCatalog.completion)
        for (level in 1..52) {
            val rank = RankCatalog.atLevel(level)
            assertEquals((level - 1) / 4, rank.grade)
            assertEquals((level - 1) * 36, rank.entry)
            for (offset in 0..35) assertEquals(rank, RankCatalog.earned(rank.entry + offset))
            assertEquals(maxOf(20000L, 25000L - 100L * (level - 1)), RankCatalog.approachDuration(level))
        }
        for (total in listOf(1872, 2000, Int.MAX_VALUE)) assertEquals(52, RankCatalog.earned(total).level)
    }

    @Test fun reviewAndCarryoverAcrossAllPatrols() {
        for (saved in 0..359) {
            val slots = PatrolMix.forPatrol(saved)
            assertEquals(slots, PatrolMix.forPatrol(saved))
            val level = minOf(52, saved / 6 + 1)
            val grade = (level - 1) / 4
            assertEquals(6, slots.size)
            assertEquals(listOf(0, 3), slots.indices.filter { slots[it].role == Role.REVIEW })
            if (grade == 0) {
                assertTrue(slots[0].band in 0 until level)
                assertTrue(slots[3].band in 0 until level)
            } else {
                assertEquals(grade - 1, RankCatalog.atLevel(slots[0].band).grade)
                val older = RankCatalog.atLevel(slots[3].band).grade
                if (grade == 1) assertEquals(0, older) else assertTrue(older in 0..grade - 2)
            }
            val count = if (saved >= 312) 4 else listOf(0, 0, 1, 3, 4, 4)[saved % 6]
            val progress = listOf(slots[1], slots[2], slots[4], slots[5])
            assertEquals(List(4 - count) { PatrolMix.Slot(Role.OPENING, level - 1) } +
                List(count) { PatrolMix.Slot(Role.DESTINATION, level) }, progress)
        }
    }

    @Test fun olderGradesCycleBeforeRepeating() {
        for (grade in 2..12) {
            val start = grade * 24
            val grades = (start until start + 24).map {
                RankCatalog.atLevel(PatrolMix.forPatrol(it)[3].band).grade
            }
            for (cycle in grades.windowed(grade - 1)) assertEquals((0..grade - 2).toSet(), cycle.toSet())
        }
    }
}
