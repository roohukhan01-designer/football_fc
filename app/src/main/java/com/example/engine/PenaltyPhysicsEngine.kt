package com.example.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class KickOutcome {
    NONE,
    GOAL,
    SAVED,
    POST_MISS,
    WIDE_MISS
}

data class Vec3(
    val x: Float,
    val y: Float,
    val z: Float
)

data class ShotInput(
    val targetX: Float,       // -4.8f .. +4.8f meters at goal line (goalposts are +-3.66f)
    val targetY: Float,       // 0.1f .. 3.4f meters at goal line (crossbar is 2.44f)
    val curveAmount: Float,   // -1.0f (left bend) .. +1.0f (right bend)
    val powerNormalized: Float // 0.35f .. 1.0f
)

data class SimulationFrame(
    val timeSec: Float,
    val ballPos: Vec3,
    val ballVel: Vec3,
    val ballRotationDeg: Float,
    val keeperX: Float,
    val keeperY: Float,
    val keeperTiltDeg: Float,
    val netImpactPoint: Vec3?,
    val netRippleStrength: Float
)

data class PenaltySimulationResult(
    val frames: List<SimulationFrame>,
    val outcome: KickOutcome,
    val peakSpeedKmh: Int,
    val spinRpm: Int,
    val keeperDiveX: Float,
    val keeperDiveY: Float,
    val finalBallPos: Vec3,
    val hitPost: Boolean
)

/**
 * 3D Football Penalty Physics Engine
 * Coordinates (meters):
 *   x: horizontal (+right, -left), goal posts at +-3.66m
 *   y: vertical (+up, 0 = turf), crossbar at 2.44m
 *   z: depth (0 = goal line, +11.0m = penalty spot, -2.0m = back of net)
 */
object PenaltyPhysicsEngine {

    const val PENALTY_SPOT_Z = 11.0f
    const val GOAL_HALF_WIDTH = 3.66f
    const val GOAL_HEIGHT = 2.44f
    const val NET_DEPTH = 2.0f
    const val BALL_RADIUS = 0.11f
    const val POST_RADIUS = 0.065f

    private const val GRAVITY = -9.81f
    private const val AIR_DRAG_COEFF = 0.022f
    private const val MAGNUS_COEFF = 0.028f
    private const val GROUND_RESTITUTION = 0.56f
    private const val POST_RESTITUTION = 0.76f
    private const val DT = 1f / 120f

    fun simulateKick(
        shot: ShotInput,
        keeperTargetX: Float,
        keeperTargetY: Float,
        shooterPowerStat: Int = 85,
        shooterCurveStat: Int = 85,
        keeperReactionDelaySec: Float = 0.16f
    ): PenaltySimulationResult {
        val powerFactor = 0.85f + (shooterPowerStat / 100f) * 0.28f
        val curveFactor = 0.80f + (shooterCurveStat / 100f) * 0.35f

        val speedMps = (19.5f + shot.powerNormalized.coerceIn(0.2f, 1.15f) * 14.5f) * powerFactor
        val flightTimeApprox = PENALTY_SPOT_Z / (speedMps * 0.92f)

        // Pre-compensate aim slightly so user's swipe direction feels intuitive while curve bends cleanly
        val spinOmegaY = shot.curveAmount.coerceIn(-1.2f, 1.2f) * 24f * curveFactor
        val lateralBendCompensation = -spinOmegaY * MAGNUS_COEFF * flightTimeApprox * 1.1f

        val dx = (shot.targetX + lateralBendCompensation * 0.35f)
        val dy = shot.targetY - BALL_RADIUS - 0.5f * GRAVITY * flightTimeApprox * flightTimeApprox * 0.82f
        val dz = -PENALTY_SPOT_Z

        val norm = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(0.01f)
        var vx = (dx / norm) * speedMps
        var vy = (dy / norm) * speedMps
        var vz = (dz / norm) * speedMps

        // Topspin dip on hard shots
        val topspinOmegaX = -(shot.powerNormalized * 8f)

        var x = 0f
        var y = BALL_RADIUS
        var z = PENALTY_SPOT_Z
        var rotDeg = 0f

        var outcome = KickOutcome.NONE
        var hitPost = false
        var saved = false
        var netImpact: Vec3? = null
        var netRipple = 0f

        var keeperX = 0f
        var keeperY = 0.95f
        var keeperTilt = 0f
        var peakSpeed = speedMps

        val frames = ArrayList<SimulationFrame>(240)
        val totalSimSec = 1.95f
        val totalSteps = (totalSimSec / DT).toInt()
        var prevZ = z

        for (step in 0..totalSteps) {
            val t = step * DT

            // Keeper dive kinematics (smooth ease-out after reaction delay)
            val diveProgress = ((t - keeperReactionDelaySec) / 0.42f).coerceIn(0f, 1f)
            val ease = 1f - (1f - diveProgress).pow(2.4f)
            keeperX = keeperTargetX * ease
            keeperY = 0.95f + (keeperTargetY - 0.95f) * ease + sin(diveProgress * PI.toFloat()) * 0.25f
            keeperTilt = (keeperTargetX / GOAL_HALF_WIDTH).coerceIn(-1f, 1f) * 68f * ease

            // Aerodynamic Drag + Magnus Force
            val speed = sqrt(vx * vx + vy * vy + vz * vz)
            if (speed > peakSpeed) peakSpeed = speed

            val axDrag = -AIR_DRAG_COEFF * speed * vx
            val ayDrag = -AIR_DRAG_COEFF * speed * vy
            val azDrag = -AIR_DRAG_COEFF * speed * vz

            // Magnus force: F_m proportional to (omega x v)
            val axMagnus = MAGNUS_COEFF * (-spinOmegaY * vz)
            val ayMagnus = MAGNUS_COEFF * (topspinOmegaX * vz)
            val azMagnus = MAGNUS_COEFF * (spinOmegaY * vx)

            vx += (axDrag + axMagnus) * DT
            vy += (GRAVITY + ayDrag + ayMagnus) * DT
            vz += (azDrag + azMagnus) * DT

            prevZ = z
            x += vx * DT
            y += vy * DT
            z += vz * DT

            rotDeg += (speed * 42f + abs(spinOmegaY) * 18f) * DT

            // Turf bounce
            if (y < BALL_RADIUS) {
                y = BALL_RADIUS
                if (vy < -0.5f) {
                    vy = -vy * GROUND_RESTITUTION
                    vx *= 0.88f
                    vz *= 0.88f
                } else {
                    vy = 0f
                    vx *= 0.96f
                    vz *= 0.96f
                }
            }

            // Goalkeeper save collision near goal line (z in -0.2..0.7)
            if (outcome == KickOutcome.NONE && !saved && z in -0.15f..0.65f && vz < 0f) {
                val keeperReachRadius = 0.84f
                val distToKeeper = hypot(x - keeperX, (y - keeperY) * 0.88f)
                if (distToKeeper <= keeperReachRadius) {
                    saved = true
                    outcome = KickOutcome.SAVED
                    val nx = ((x - keeperX) / max(0.1f, distToKeeper))
                    val ny = ((y - keeperY) / max(0.1f, distToKeeper))
                    vx = nx * 6.5f + vx * -0.25f
                    vy = max(2.2f, ny * 5.2f)
                    vz = abs(vz) * 0.42f + 3.0f
                }
            }

            // Goalposts & Crossbar collision (at z = 0)
            if (abs(z) <= BALL_RADIUS + POST_RADIUS) {
                // Left post
                if (y <= GOAL_HEIGHT + POST_RADIUS) {
                    val dLeft = hypot(x - (-GOAL_HALF_WIDTH), z)
                    if (dLeft < BALL_RADIUS + POST_RADIUS) {
                        hitPost = true
                        val nx = (x - (-GOAL_HALF_WIDTH)) / max(0.01f, dLeft)
                        val nz = z / max(0.01f, dLeft)
                        val dot = vx * nx + vz * nz
                        if (dot < 0f) {
                            vx = (vx - 2f * dot * nx) * POST_RESTITUTION
                            vz = (vz - 2f * dot * nz) * POST_RESTITUTION
                            x = -GOAL_HALF_WIDTH + nx * (BALL_RADIUS + POST_RADIUS)
                            z = nz * (BALL_RADIUS + POST_RADIUS)
                        }
                    }
                    // Right post
                    val dRight = hypot(x - GOAL_HALF_WIDTH, z)
                    if (dRight < BALL_RADIUS + POST_RADIUS) {
                        hitPost = true
                        val nx = (x - GOAL_HALF_WIDTH) / max(0.01f, dRight)
                        val nz = z / max(0.01f, dRight)
                        val dot = vx * nx + vz * nz
                        if (dot < 0f) {
                            vx = (vx - 2f * dot * nx) * POST_RESTITUTION
                            vz = (vz - 2f * dot * nz) * POST_RESTITUTION
                            x = GOAL_HALF_WIDTH + nx * (BALL_RADIUS + POST_RADIUS)
                            z = nz * (BALL_RADIUS + POST_RADIUS)
                        }
                    }
                }
                // Crossbar
                if (abs(x) <= GOAL_HALF_WIDTH + POST_RADIUS) {
                    val dBar = hypot(y - GOAL_HEIGHT, z)
                    if (dBar < BALL_RADIUS + POST_RADIUS) {
                        hitPost = true
                        val ny = (y - GOAL_HEIGHT) / max(0.01f, dBar)
                        val nz = z / max(0.01f, dBar)
                        val dot = vy * ny + vz * nz
                        if (dot < 0f) {
                            vy = (vy - 2f * dot * ny) * POST_RESTITUTION
                            vz = (vz - 2f * dot * nz) * POST_RESTITUTION
                            y = GOAL_HEIGHT + ny * (BALL_RADIUS + POST_RADIUS)
                            z = nz * (BALL_RADIUS + POST_RADIUS)
                        }
                    }
                }
            }

            // Goal detection: ball completely crosses goal line inside frame
            if (outcome == KickOutcome.NONE && prevZ >= -BALL_RADIUS && z < -BALL_RADIUS) {
                if (abs(x) < GOAL_HALF_WIDTH - BALL_RADIUS * 0.5f && y < GOAL_HEIGHT - BALL_RADIUS * 0.4f) {
                    outcome = KickOutcome.GOAL
                } else {
                    outcome = if (hitPost) KickOutcome.POST_MISS else KickOutcome.WIDE_MISS
                }
            }

            // Net containment & ripple when inside goal
            if (outcome == KickOutcome.GOAL) {
                if (z < -NET_DEPTH + BALL_RADIUS) {
                    z = -NET_DEPTH + BALL_RADIUS
                    if (netImpact == null) {
                        netImpact = Vec3(x, y, z)
                        netRipple = 1.0f
                    }
                    vz = -vz * 0.18f
                    vx *= 0.45f
                    vy *= 0.45f
                }
                if (abs(x) > GOAL_HALF_WIDTH - BALL_RADIUS && z < 0f) {
                    x = x.coerceIn(-(GOAL_HALF_WIDTH - BALL_RADIUS), GOAL_HALF_WIDTH - BALL_RADIUS)
                    vx = -vx * 0.25f
                    if (netImpact == null) {
                        netImpact = Vec3(x, y, z)
                        netRipple = 0.85f
                    }
                }
                if (y > GOAL_HEIGHT - BALL_RADIUS && z < 0f) {
                    y = GOAL_HEIGHT - BALL_RADIUS
                    vy = -vy * 0.25f
                }
            }

            if (netRipple > 0f) {
                netRipple = (netRipple - DT * 1.4f).coerceAtLeast(0f)
            }

            // Record every 2nd physics substep (60 fps playback)
            if (step % 2 == 0) {
                frames.add(
                    SimulationFrame(
                        timeSec = t,
                        ballPos = Vec3(x, y, z),
                        ballVel = Vec3(vx, vy, vz),
                        ballRotationDeg = rotDeg,
                        keeperX = keeperX,
                        keeperY = keeperY,
                        keeperTiltDeg = keeperTilt,
                        netImpactPoint = netImpact,
                        netRippleStrength = netRipple
                    )
                )
            }
        }

        if (outcome == KickOutcome.NONE) {
            outcome = if (hitPost) KickOutcome.POST_MISS else KickOutcome.WIDE_MISS
        }

        val peakKmh = (peakSpeed * 3.6f).toInt().coerceIn(45, 138)
        val spinRpm = (abs(spinOmegaY) * 60f / (2f * PI.toFloat())).toInt().coerceIn(0, 950)

        return PenaltySimulationResult(
            frames = frames,
            outcome = outcome,
            peakSpeedKmh = peakKmh,
            spinRpm = spinRpm,
            keeperDiveX = keeperTargetX,
            keeperDiveY = keeperTargetY,
            finalBallPos = Vec3(x, y, z),
            hitPost = hitPost
        )
    }

    /**
     * AI Keeper decision scaled by stage difficulty (1..5).
     */
    fun chooseAiKeeperDive(
        shot: ShotInput,
        difficultyLevel: Int,
        keeperReflexStat: Int = 82
    ): Pair<Float, Float> {
        val readChance = (0.30f + difficultyLevel * 0.09f + (keeperReflexStat - 75) * 0.005f).coerceIn(0.25f, 0.85f)
        val roll = kotlin.random.Random.nextFloat()
        return if (roll < readChance) {
            val jitterX = (kotlin.random.Random.nextFloat() - 0.5f) * (1.8f - difficultyLevel * 0.22f)
            val jitterY = (kotlin.random.Random.nextFloat() - 0.5f) * 0.7f
            val tx = (shot.targetX + jitterX).coerceIn(-GOAL_HALF_WIDTH + 0.35f, GOAL_HALF_WIDTH - 0.35f)
            val ty = (shot.targetY + jitterY).coerceIn(0.45f, GOAL_HEIGHT - 0.25f)
            tx to ty
        } else {
            val side = if (kotlin.random.Random.nextBoolean()) 1f else -1f
            val tx = side * (1.5f + kotlin.random.Random.nextFloat() * 1.85f)
            val ty = 0.55f + kotlin.random.Random.nextFloat() * 1.45f
            tx to ty
        }
    }

    /**
     * AI Shooter kick generator scaled by stage difficulty (1..5) for keeper defense turns.
     */
    fun generateAiShot(difficultyLevel: Int): ShotInput {
        val corners = listOf(-3.1f, -2.5f, -1.6f, 0.2f, 1.7f, 2.6f, 3.15f)
        val tx = corners.random() + (kotlin.random.Random.nextFloat() - 0.5f) * 0.5f
        val ty = (0.38f + kotlin.random.Random.nextFloat() * 1.85f).coerceIn(0.35f, 2.35f)
        val curve = (kotlin.random.Random.nextFloat() - 0.5f) * (0.7f + difficultyLevel * 0.14f)
        val power = (0.62f + difficultyLevel * 0.07f + kotlin.random.Random.nextFloat() * 0.18f).coerceIn(0.55f, 1.0f)
        return ShotInput(
            targetX = tx.coerceIn(-4.0f, 4.0f),
            targetY = ty,
            curveAmount = curve.coerceIn(-0.95f, 0.95f),
            powerNormalized = power
        )
    }

    /**
     * Converts a 2D swipe gesture delta (in screen pixels) into a 3D ShotInput.
     */
    fun swipeToShotInput(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        midX: Float,
        canvasWidth: Float,
        canvasHeight: Float
    ): ShotInput {
        val dx = endX - startX
        val dy = (startY - endY).coerceAtLeast(40f) // upward swipe distance
        val swipeLength = hypot(dx, dy)

        // Horizontal target mapped across goal mouth (-4.3m .. +4.3m)
        val horizontalRatio = (dx / (canvasWidth * 0.42f)).coerceIn(-1.25f, 1.25f)
        val targetX = horizontalRatio * 3.85f

        // Vertical height mapped from turf to above crossbar (0.28m .. 3.05m)
        val verticalRatio = (dy / (canvasHeight * 0.46f)).coerceIn(0.12f, 1.15f)
        val targetY = 0.25f + verticalRatio * 2.45f

        // Curve measured from bow/deviation of swipe midpoint relative to straight line
        val lineMidX = (startX + endX) * 0.5f
        val bowPx = midX - lineMidX
        val curve = (bowPx / (canvasWidth * 0.12f)).coerceIn(-1.0f, 1.0f)

        val power = (swipeLength / (canvasHeight * 0.45f)).coerceIn(0.38f, 1.05f)

        return ShotInput(
            targetX = targetX,
            targetY = targetY,
            curveAmount = curve,
            powerNormalized = power
        )
    }
}
