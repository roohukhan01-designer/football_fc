package com.example.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PenaltyPhysicsTest {

    @Test
    fun `centered hard shot scores when keeper dives away`() {
        val shot = ShotInput(
            targetX = 2.4f,
            targetY = 1.2f,
            curveAmount = 0.0f,
            powerNormalized = 0.92f
        )
        val result = PenaltyPhysicsEngine.simulateKick(
            shot = shot,
            keeperTargetX = -2.8f,
            keeperTargetY = 0.8f
        )
        assertEquals(KickOutcome.GOAL, result.outcome)
        assertTrue(result.peakSpeedKmh in 70..138)
        assertTrue(result.frames.isNotEmpty())
    }

    @Test
    fun `shot directly at diving keeper is saved`() {
        val shot = ShotInput(
            targetX = 1.8f,
            targetY = 1.0f,
            curveAmount = 0.0f,
            powerNormalized = 0.72f
        )
        val result = PenaltyPhysicsEngine.simulateKick(
            shot = shot,
            keeperTargetX = 1.8f,
            keeperTargetY = 1.0f,
            keeperReactionDelaySec = 0.05f
        )
        assertEquals(KickOutcome.SAVED, result.outcome)
    }

    @Test
    fun `curved shot produces significant lateral Magnus spin RPM`() {
        val shot = ShotInput(
            targetX = 1.5f,
            targetY = 1.4f,
            curveAmount = 0.85f,
            powerNormalized = 0.88f
        )
        val result = PenaltyPhysicsEngine.simulateKick(
            shot = shot,
            keeperTargetX = -2.0f,
            keeperTargetY = 0.9f
        )
        assertTrue("Expected noticeable spin RPM, got ${result.spinRpm}", result.spinRpm > 120)
    }

    @Test
    fun `high skyed swipe misses over crossbar`() {
        val shot = ShotInput(
            targetX = 0.0f,
            targetY = 3.6f,
            curveAmount = 0.0f,
            powerNormalized = 1.0f
        )
        val result = PenaltyPhysicsEngine.simulateKick(
            shot = shot,
            keeperTargetX = 0.0f,
            keeperTargetY = 0.9f
        )
        assertTrue(result.outcome == KickOutcome.WIDE_MISS || result.outcome == KickOutcome.POST_MISS)
    }
}
