package com.dirtyredz.astromath.cockpit

import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.RunCommit
import org.junit.Assert.*
import org.junit.Test

class PatrolControllerTest {
    private var time = 0L
    private val player = Player("Pilot", Picture.SHIP, savedPatrols = 24)
    private val cues = mutableListOf<Cue>()
    private val receipts = mutableListOf<RunCommit>()
    private val flight = PatrolController(
        player, foreground = true, now = { time }, reduced = { true },
        play = { cues.add(it) }, onComplete = { receipts.add(it) },
    )

    private fun tick(ms: Long) {
        time += ms
        flight.advanceFrame()
    }

    private fun fire(correct: Boolean) {
        val q = flight.current
        flight.press(1, q.choices.indexOfFirst { (it == q.answer) == correct })
        flight.release(1)
    }

    @Test fun completionFreezesLaunchAndWaitsForSaveBeforePlayingComplete() {
        assertEquals(24_600L, flight.deadline)
        assertEquals(1, flight.current.slot.band)
        repeat(6) { index ->
            fire(true)
            tick(Phase.HIT.duration)
            if (index < 5) tick(360)
        }
        assertEquals(Phase.DONE, flight.phase)
        val frame = flight.frame
        flight.resume()
        tick(500)
        flight.release(1)
        flight.proceed()
        assertEquals(frame, flight.frame)
        val receipt = receipts.single()
        assertSame(player, receipt.launch.player)
        assertEquals(1, receipt.launch.grade)
        assertEquals(60, receipt.score)
        val expected = listOf(Cue.START) + List(6) { Cue.BOLT }
        assertEquals(expected, cues)
        repeat(2) { flight.saveSucceeded() }
        assertEquals(expected + Cue.COMPLETE, cues)
    }

    @Test fun staleReportAndCancelledPressCannotSpendAnAttemptButDeadlineBeatsRelease() {
        val stale = flight.viewToken
        flight.pause()
        val paused = flight.frame
        tick(5000)
        assertEquals(paused, flight.frame)
        flight.resume()
        flight.viewPresented(stale, 0)
        tick(500)
        assertEquals(0L, flight.age)
        flight.viewPresented(flight.viewToken, 200)
        assertEquals(200L, flight.age)
        val frame = flight.frame
        val correct = flight.current.choices.indexOf(flight.current.answer)
        flight.press(1, correct)
        flight.cancel()
        assertEquals(frame, flight.frame)
        flight.release(1)
        assertEquals(frame + 1, flight.frame)
        assertEquals(Phase.AIM, flight.phase)
        flight.press(2, correct)
        time += flight.deadline - flight.age
        flight.release(2)
        assertEquals(Phase.RETRY, flight.phase)
        assertEquals("Time’s up! Shield hit!", flight.description)
        assertEquals(listOf(Cue.START, Cue.KNOCK), cues)
    }

    @Test fun animatedTimeoutOnlyKnocksAtImpact() {
        val sounds = mutableListOf<Cue>()
        val patrol = PatrolController(player, true, { time }, { false }, { sounds.add(it) }, {})
        patrol.viewPresented(patrol.viewToken, 0)
        time += Phase.ARRIVAL.duration
        patrol.advanceFrame()
        patrol.viewPresented(patrol.viewToken, 0)
        time += patrol.deadline
        patrol.advanceFrame()
        repeat(12) {
            assertEquals(Phase.MISS, patrol.phase)
            assertEquals(listOf(Cue.START), sounds)
            patrol.missDrawn()
            time += 50
            patrol.advanceFrame()
        }
        assertEquals(Phase.RETRY, patrol.phase)
        assertEquals(listOf(Cue.START, Cue.KNOCK), sounds)
    }

    private fun miss() {
        fire(false)
        tick(1500)
        assertEquals(Phase.MISS, flight.phase)
        assertEquals(0L, flight.age)
        time += 200
        val frame = flight.frame
        flight.missDrawn()
        assertEquals(frame, flight.frame)
        assertEquals(0L, flight.age)
        tick(100)
        assertEquals(100L, flight.age)
        repeat(8) {
            flight.missDrawn()
            tick(100)
        }
    }

    @Test fun correctionPlaysBoltAfterImpact() {
        miss()
        time += CockpitEngine.IMPACT_MS
        flight.proceed()
        fire(true)
        assertEquals(Phase.CORRECTED, flight.phase)
        assertEquals(listOf(Cue.START, Cue.MISS, Cue.KNOCK, Cue.BOLT), cues)
    }

    @Test fun thirdImpactRestartsSamePatrolWithoutSavingOrRepeatingStart() {
        val first = flight.current
        for (phase in listOf(Phase.RETRY, Phase.REVEAL, Phase.GAME_OVER)) {
            miss()
            assertEquals(phase, flight.phase)
            if (phase != Phase.GAME_OVER) {
                time += CockpitEngine.IMPACT_MS
                flight.proceed()
            }
        }
        tick(Phase.GAME_OVER.duration)
        assertSame(first, flight.current)
        assertEquals(Phase.AIM, flight.phase)
        assertEquals(3, flight.shield)
        assertTrue(receipts.isEmpty())
        assertEquals(listOf(Cue.START, Cue.MISS, Cue.KNOCK, Cue.MISS, Cue.KNOCK,
            Cue.MISS, Cue.KNOCK), cues)
    }
}
