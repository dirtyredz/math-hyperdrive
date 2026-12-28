package com.dirtyredz.astromath.bonus

internal enum class Wave(val duration: Long = 0) {
    INTRO, APPROACH(3200), RETURN(950), CROSS(600), MATCH(980), WRONG, DONE
}

internal class RushEngine(course: RingCourse, reduced: Boolean) {
    private val rings = course.rings
    var phase = Wave.INTRO
        private set
    var still = reduced
        private set
    var matches = 0
        private set
    var lane: Int? = null
        private set
    var locked = false
        private set
    var elapsed = 0L
        private set
    var motion = 0L
        private set
    private var startDepth = 0f
    val ring get() = rings[if (phase == Wave.MATCH || phase == Wave.DONE) matches - 1 else matches]
    val chosen get() = lane?.let { ring.choices[it] }
    val steering get() = !locked && (phase == Wave.APPROACH || phase == Wave.RETURN)
    val animated get() = phase == Wave.MATCH || (!still && phase.duration > 0)
    val progress get() = elapsed.toFloat() / phase.duration.coerceAtLeast(1)
    val depth get() = when {
        still -> .7f
        phase == Wave.RETURN -> 1 - progress
        phase == Wave.CROSS -> startDepth + (1 - startDepth) * progress
        phase == Wave.APPROACH -> progress
        else -> 1f
    }

    private fun enter(next: Wave) {
        elapsed = 0
        phase = next
    }

    fun start() {
        if (phase == Wave.INTRO) enter(Wave.APPROACH)
    }

    fun steer(index: Int) {
        if (steering && index in 0..2) lane = index
    }

    fun fly() {
        if (!steering || lane == null) return
        locked = true
        if (still) cross()
        else if (phase == Wave.APPROACH) {
            startDepth = depth
            enter(Wave.CROSS)
        }
    }

    private fun cross() {
        if (chosen == ring.answer) {
            matches++
            enter(Wave.MATCH)
        } else enter(Wave.WRONG)
    }

    private fun reset() {
        locked = false
        lane = null
        enter(Wave.APPROACH)
    }

    fun retry() {
        if (phase == Wave.WRONG) reset()
    }

    fun motionOff(value: Boolean) {
        still = value
        if (still && (phase == Wave.CROSS || phase == Wave.RETURN)) {
            if (locked) cross() else enter(Wave.APPROACH)
        }
    }

    fun tick(ms: Long) {
        if (!animated) return
        elapsed += ms
        if (!still) motion += ms
        if (elapsed < phase.duration) return
        when (phase) {
            Wave.APPROACH -> enter(Wave.RETURN)
            Wave.RETURN -> {
                startDepth = 0f
                enter(if (locked) Wave.CROSS else Wave.APPROACH)
            }
            Wave.CROSS -> cross()
            Wave.MATCH -> if (matches == rings.size) enter(Wave.DONE) else reset()
            else -> Unit
        }
    }

    fun settle() {
        if (matches == rings.size && phase == Wave.MATCH) enter(Wave.DONE)
    }
}
