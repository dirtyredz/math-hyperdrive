package com.dirtyredz.astromath.freight

import com.dirtyredz.astromath.audio.Cue
import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.RunCommit
import org.junit.Assert.*
import org.junit.Test

internal fun FreightController.submitRoute(wrong: Boolean = false) {
    val token = engine.token
    engine.board.path(wrong = wrong).forEach { move(it, token) }
    assertEquals(engine.board.dock, engine.train.head)
    assertNotNull(engine.submitted)
}

class FreightControllerTest {
    private var time = 0L
    private val cues = mutableListOf<Cue>()
    private val completed = mutableListOf<RunCommit>()
    private val quiet = mutableListOf<RunCommit>()
    private val game = FreightController(Player("Test", Picture.SHIP), true, { time }, { false },
        { cues.add(it) }, { completed.add(it) }, { quiet.add(it) })
    private val engine get() = game.engine

    @Test fun blockedDragCancelsQueuedStepsAndDeliveryCannotRepeat() {
        val token = engine.token
        game.begin(token)
        game.move(Direction.DOWN, token)
        game.move(Direction.UP, token)
        assertEquals(engine.board.start, engine.train.head)
        assertFalse(engine.steering)
        game.submitRoute(wrong = true)
        game.move(Direction.DOWN, engine.token)
        assertEquals(listOf(Cue.START, Cue.KNOCK), cues)
        assertTrue(engine.run.canRetry)
    }

    @Test fun gestureAndPresentationCannotSurvivePauseWithStaleTokens() {
        val token = engine.token
        game.begin(token)
        engine.board.path().forEach { game.move(it, token) }
        assertEquals(FreightPhase.CHECK, engine.phase)
        assertFalse(engine.steering)
        game.pause()
        game.resume()
        game.move(Direction.DOWN, token)
        assertEquals(engine.board.dock, engine.train.head)
        game.presented(engine.token)
        time += 60_000
        game.pause()
        assertEquals(0L, engine.elapsed)
        game.resume()
        time += 60_000
        game.advanceFrame()
        assertEquals(0L, engine.elapsed)
        game.presented(engine.token)
        repeat(17) {
            time += 50
            game.advanceFrame()
        }
        time += 50
        game.advanceFrame()
        assertEquals(FreightPhase.LOCKED, engine.phase)
        assertEquals(listOf(Cue.START, Cue.BOLT), cues)
        assertTrue(quiet.isEmpty())
    }

    @Test fun onlyOneProtectionAndCompletionEvenAfterRepeatedInterruptions() {
        repeat(6) { index ->
            game.submitRoute()
            if (index == 5) repeat(2) {
                game.pause()
                game.resume()
            }
            repeat(2) {
                game.presented(engine.token)
                val frames = engine.phase.duration / 50
                repeat(frames.toInt()) {
                    time += 50
                    game.advanceFrame()
                }
            }
        }
        game.advanceFrame()
        repeat(2) { game.saveSucceeded() }
        assertSame(quiet.single(), completed.single())
        assertEquals(60, completed.single().score)
        assertEquals(listOf(Cue.START) + List(6) { Cue.BOLT } + Cue.COMPLETE, cues)
    }
}
