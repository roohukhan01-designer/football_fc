package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.model.BallItem
import com.example.data.model.BootItem
import com.example.data.model.KitItem
import com.example.data.model.StadiumItem
import com.example.engine.PenaltyPhysicsEngine
import com.example.engine.ShotInput
import com.example.engine.SimulationFrame
import com.example.engine.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class CameraViewMode {
    SHOOTER_BEHIND_BALL,
    KEEPER_BEHIND_LINE
}

@Composable
fun Penalty3DCanvas(
    stadium: StadiumItem,
    ball: BallItem,
    strikerKit: KitItem,
    strikerBoot: BootItem,
    strikerSkinColor: Color,
    strikerHairColor: Color,
    strikerHairStyle: String,
    keeperKit: KitItem,
    currentFrame: SimulationFrame?,
    trailPoints: List<Vec3>,
    cameraMode: CameraViewMode,
    inputEnabled: Boolean,
    showDiveHintTarget: ShotInput?,
    onSwipeShot: (ShotInput) -> Unit,
    onSwipeKeeperDive: (diveX: Float, diveY: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val dragPath = remember { mutableStateListOf<Offset>() }
    var isDragging by remember { mutableStateOf(false) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(inputEnabled, cameraMode) {
                if (!inputEnabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { start ->
                        dragPath.clear()
                        dragPath.add(start)
                        isDragging = true
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        dragPath.add(change.position)
                    },
                    onDragEnd = {
                        isDragging = false
                        if (dragPath.size >= 2) {
                            val start = dragPath.first()
                            val end = dragPath.last()
                            val mid = dragPath[dragPath.size / 2]
                            if (cameraMode == CameraViewMode.SHOOTER_BEHIND_BALL) {
                                if (start.y - end.y > 24f) {
                                    val shot = PenaltyPhysicsEngine.swipeToShotInput(
                                        startX = start.x,
                                        startY = start.y,
                                        endX = end.x,
                                        endY = end.y,
                                        midX = mid.x,
                                        canvasWidth = size.width.toFloat(),
                                        canvasHeight = size.height.toFloat()
                                    )
                                    onSwipeShot(shot)
                                }
                            } else {
                                // Keeper swipe anywhere toward left/right/top corner
                                val dxNorm = ((end.x - start.x) / (size.width * 0.28f)).coerceIn(-1f, 1f)
                                val dyNorm = ((start.y - end.y) / (size.height * 0.24f)).coerceIn(-0.4f, 1f)
                                val diveX = dxNorm * (PenaltyPhysicsEngine.GOAL_HALF_WIDTH - 0.3f)
                                val diveY = (0.95f + dyNorm * 1.25f).coerceIn(0.45f, PenaltyPhysicsEngine.GOAL_HEIGHT - 0.2f)
                                onSwipeKeeperDive(diveX, diveY)
                            }
                        }
                        dragPath.clear()
                    },
                    onDragCancel = {
                        isDragging = false
                        dragPath.clear()
                    }
                )
            }
    ) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.34f

        // 3D Perspective Projection helper
        // Camera is behind penalty spot at z = +16.4m, y = 2.05m looking toward goal (z = 0)
        val camZ = if (cameraMode == CameraViewMode.SHOOTER_BEHIND_BALL) 16.5f else 13.8f
        val camY = if (cameraMode == CameraViewMode.SHOOTER_BEHIND_BALL) 2.10f else 1.55f
        val focal = min(w, h) * 1.18f

        fun project(v: Vec3): Pair<Offset, Float> {
            val dz = (camZ - v.z).coerceAtLeast(0.6f)
            val scale = focal / dz
            val sx = w * 0.5f + v.x * scale
            val sy = horizonY + (camY - v.y) * scale
            return Offset(sx, sy) to scale
        }

        // 1. Sky & Stadium Floodlights
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(stadium.skyTop, stadium.skyBottom, stadium.turfDark),
                startY = 0f,
                endY = horizonY + 40f
            ),
            size = Size(w, horizonY + 40f)
        )

        // Stadium upper stands & roof silhouette
        drawStadiumBowl(w, horizonY, stadium)

        // 2. Perspective Striped Pitch
        drawPitchTurf(w, h, horizonY, stadium, ::project)

        // 3. 3D Goal Frame + Dynamic Rippling Net
        val netImpact = currentFrame?.netImpactPoint
        val netRipple = currentFrame?.netRippleStrength ?: 0f
        drawGoalAndNet(stadium, netImpact, netRipple, ::project)

        // 4. Keeper Dive Hint / Incoming Shot Target Ring (when player is defending)
        if (showDiveHintTarget != null && cameraMode == CameraViewMode.KEEPER_BEHIND_LINE) {
            val (hintPt, hintScale) = project(Vec3(showDiveHintTarget.targetX, showDiveHintTarget.targetY, 0f))
            drawCircle(
                color = Color(0xFFFF4D6A).copy(alpha = 0.55f),
                radius = (0.42f * hintScale).coerceIn(14f, 44f),
                center = hintPt,
                style = Stroke(width = 4f)
            )
            drawCircle(
                color = Color(0xFFFFD147).copy(alpha = 0.35f),
                radius = (0.20f * hintScale).coerceIn(7f, 22f),
                center = hintPt
            )
        }

        // 5. Goalkeeper 3D Avatar
        val keeperX = currentFrame?.keeperX ?: 0f
        val keeperY = currentFrame?.keeperY ?: 0.95f
        val keeperTilt = currentFrame?.keeperTiltDeg ?: 0f
        drawGoalkeeper3D(keeperX, keeperY, keeperTilt, keeperKit, ::project)

        // 6. Ball Shadow on Pitch + 3D Spinning Ball + Magnus Trail
        val ballPos = currentFrame?.ballPos ?: Vec3(0f, PenaltyPhysicsEngine.BALL_RADIUS, PenaltyPhysicsEngine.PENALTY_SPOT_Z)
        val ballRot = currentFrame?.ballRotationDeg ?: 0f

        drawBallTrail(trailPoints, ball.trailColor, ::project)
        drawBallShadow(ballPos, ::project)

        // Draw Striker before ball if behind spot, or in order of z
        val strikerRunProgress = if (currentFrame == null) 0f else (currentFrame.timeSec / 0.25f).coerceIn(0f, 1f)
        if (cameraMode == CameraViewMode.SHOOTER_BEHIND_BALL) {
            drawStriker3D(
                runProgress = strikerRunProgress,
                kit = strikerKit,
                boot = strikerBoot,
                skinColor = strikerSkinColor,
                hairColor = strikerHairColor,
                hairStyle = strikerHairStyle,
                project = ::project
            )
        }

        drawBall3D(ballPos, ballRot, ball, ::project)

        // 7. Interactive Swipe Aim/Curve Arc Preview
        if (isDragging && dragPath.size >= 2) {
            val swipeBrush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.35f), ball.trailColor)
            )
            val path = Path().apply {
                moveTo(dragPath.first().x, dragPath.first().y)
                for (i in 1 until dragPath.size) {
                    lineTo(dragPath[i].x, dragPath[i].y)
                }
            }
            drawPath(
                path = path,
                brush = swipeBrush,
                style = Stroke(
                    width = 10f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                )
            )
            drawCircle(
                color = ball.trailColor,
                radius = 16f,
                center = dragPath.last(),
                style = Stroke(width = 4f)
            )
        }
    }
}

private fun DrawScope.drawStadiumBowl(
    w: Float,
    horizonY: Float,
    stadium: StadiumItem
) {
    // Tiered stands silhouette
    val standPath = Path().apply {
        moveTo(0f, horizonY)
        lineTo(0f, horizonY * 0.42f)
        quadraticTo(w * 0.5f, horizonY * 0.22f, w, horizonY * 0.42f)
        lineTo(w, horizonY)
        close()
    }
    drawPath(
        path = standPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF060D0A), Color(0xFF10201A)),
            startY = horizonY * 0.25f,
            endY = horizonY
        )
    )

    // Stadium roof beams & floodlight towers
    val lightCenters = listOf(w * 0.16f, w * 0.38f, w * 0.62f, w * 0.84f)
    lightCenters.forEachIndexed { idx, lx ->
        val ly = horizonY * (if (idx == 0 || idx == 3) 0.28f else 0.18f)
        // Light beam cone
        val beam = Path().apply {
            moveTo(lx - 18f, ly)
            lineTo(lx + 18f, ly)
            lineTo(lx + 140f, horizonY + 120f)
            lineTo(lx - 140f, horizonY + 120f)
            close()
        }
        drawPath(
            path = beam,
            brush = Brush.verticalGradient(
                colors = listOf(stadium.floodlightColor.copy(alpha = 0.22f), Color.Transparent),
                startY = ly,
                endY = horizonY + 120f
            )
        )
        drawCircle(
            color = stadium.floodlightColor.copy(alpha = 0.9f),
            radius = 12f,
            center = Offset(lx, ly)
        )
        drawCircle(
            color = stadium.floodlightColor.copy(alpha = 0.30f),
            radius = 34f,
            center = Offset(lx, ly)
        )
    }

    // Crowd banner & lights along stands
    for (i in 0..38) {
        val cx = (i / 38f) * w
        val cy = horizonY * (0.56f + ((i * 37) % 10) * 0.032f)
        val dotColor = when {
            i % 7 == 0 -> stadium.crowdAccent.copy(alpha = 0.72f)
            i % 5 == 0 -> Color.White.copy(alpha = 0.55f)
            else -> stadium.floodlightColor.copy(alpha = 0.32f)
        }
        drawCircle(color = dotColor, radius = if (i % 7 == 0) 3.8f else 2.2f, center = Offset(cx, cy))
    }

    // Perimeter LED advertising board
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                stadium.crowdAccent.copy(alpha = 0.75f),
                stadium.floodlightColor.copy(alpha = 0.65f),
                stadium.crowdAccent.copy(alpha = 0.75f)
            )
        ),
        topLeft = Offset(0f, horizonY - 12f),
        size = Size(w, 12f)
    )
}

private fun DrawScope.drawPitchTurf(
    w: Float,
    h: Float,
    horizonY: Float,
    stadium: StadiumItem,
    project: (Vec3) -> Pair<Offset, Float>
) {
    // Base grass gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(stadium.turfDark, stadium.turfLight),
            startY = horizonY,
            endY = h
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    // Mowed horizontal/perspective turf bands
    val zSteps = listOf(0f, 2.2f, 4.4f, 6.6f, 8.8f, 11.0f, 13.5f, 16.0f)
    for (i in 0 until zSteps.size - 1) {
        val z0 = zSteps[i]
        val z1 = zSteps[i + 1]
        if (i % 2 == 0) {
            val (tl, _) = project(Vec3(-18f, 0f, z0))
            val (tr, _) = project(Vec3(18f, 0f, z0))
            val (br, _) = project(Vec3(18f, 0f, z1))
            val (bl, _) = project(Vec3(-18f, 0f, z1))
            val band = Path().apply {
                moveTo(tl.x, tl.y)
                lineTo(tr.x, tr.y)
                lineTo(br.x, br.y)
                lineTo(bl.x, bl.y)
                close()
            }
            drawPath(band, color = Color.White.copy(alpha = 0.045f))
        }
    }

    // Crisp pitch chalk lines (Goal line, 6-yard box, 18-yard box, penalty spot)
    val lineColor = Color.White.copy(alpha = 0.78f)
    fun drawLine3D(a: Vec3, b: Vec3, width: Float = 3.5f) {
        val (pa, _) = project(a)
        val (pb, _) = project(b)
        drawLine(lineColor, pa, pb, strokeWidth = width, cap = StrokeCap.Round)
    }

    // Goal line
    drawLine3D(Vec3(-16f, 0f, 0f), Vec3(16f, 0f, 0f), 4f)
    // 6-yard box
    drawLine3D(Vec3(-9.16f, 0f, 0f), Vec3(-9.16f, 0f, 5.5f), 3f)
    drawLine3D(Vec3(9.16f, 0f, 0f), Vec3(9.16f, 0f, 5.5f), 3f)
    drawLine3D(Vec3(-9.16f, 0f, 5.5f), Vec3(9.16f, 0f, 5.5f), 3f)
    // 18-yard penalty box
    drawLine3D(Vec3(-14f, 0f, 0f), Vec3(-14f, 0f, 16.5f), 3.2f)
    drawLine3D(Vec3(14f, 0f, 0f), Vec3(14f, 0f, 16.5f), 3.2f)

    // Penalty spot
    val (spotCenter, spotScale) = project(Vec3(0f, 0.01f, PenaltyPhysicsEngine.PENALTY_SPOT_Z))
    drawOval(
        color = Color.White.copy(alpha = 0.92f),
        topLeft = Offset(spotCenter.x - 0.14f * spotScale, spotCenter.y - 0.06f * spotScale),
        size = Size(0.28f * spotScale, 0.12f * spotScale)
    )
}

private fun DrawScope.drawGoalAndNet(
    stadium: StadiumItem,
    impactPoint: Vec3?,
    rippleStrength: Float,
    project: (Vec3) -> Pair<Offset, Float>
) {
    val hw = PenaltyPhysicsEngine.GOAL_HALF_WIDTH
    val gh = PenaltyPhysicsEngine.GOAL_HEIGHT
    val nd = -PenaltyPhysicsEngine.NET_DEPTH

    fun netWarp(p: Vec3): Vec3 {
        if (impactPoint == null || rippleStrength <= 0.01f) return p
        val d = hypot(p.x - impactPoint.x, p.y - impactPoint.y)
        val wave = sin(d * 3.8f - (1f - rippleStrength) * 14f) * rippleStrength * 0.28f / (1f + d * 0.6f)
        return Vec3(p.x, p.y, p.z - kotlin.math.abs(wave))
    }

    val netStroke = stadium.netColor.copy(alpha = 0.42f)

    // Back net grid (with spring ripple!)
    val cols = 12
    val rows = 6
    for (c in 0..cols) {
        val x = -hw + (c / cols.toFloat()) * (hw * 2f)
        val path = Path()
        for (r in 0..rows) {
            val y = (r / rows.toFloat()) * gh
            val (pt, _) = project(netWarp(Vec3(x, y, nd)))
            if (r == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(path, color = netStroke, style = Stroke(width = 1.6f))
    }
    for (r in 0..rows) {
        val y = (r / rows.toFloat()) * gh
        val path = Path()
        for (c in 0..cols) {
            val x = -hw + (c / cols.toFloat()) * (hw * 2f)
            val (pt, _) = project(netWarp(Vec3(x, y, nd)))
            if (c == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(path, color = netStroke, style = Stroke(width = 1.6f))
    }

    // Side & top net lines
    val depthSteps = 4
    for (d in 0..depthSteps) {
        val z = (d / depthSteps.toFloat()) * nd
        val (lt, _) = project(Vec3(-hw, gh, z))
        val (lb, _) = project(Vec3(-hw, 0f, z))
        val (rt, _) = project(Vec3(hw, gh, z))
        val (rb, _) = project(Vec3(hw, 0f, z))
        drawLine(netStroke, lt, lb, strokeWidth = 1.5f)
        drawLine(netStroke, rt, rb, strokeWidth = 1.5f)
        drawLine(netStroke, lt, rt, strokeWidth = 1.4f)
    }

    // Back support frame
    val (blb, _) = project(Vec3(-hw, 0f, nd))
    val (blt, _) = project(Vec3(-hw, gh, nd))
    val (brt, _) = project(Vec3(hw, gh, nd))
    val (brb, _) = project(Vec3(hw, 0f, nd))
    val supportColor = Color.White.copy(alpha = 0.55f)
    drawLine(supportColor, blb, blt, strokeWidth = 3f)
    drawLine(supportColor, blt, brt, strokeWidth = 3f)
    drawLine(supportColor, brt, brb, strokeWidth = 3f)

    // Front Goalposts & Crossbar
    val (flb, s1) = project(Vec3(-hw, 0f, 0f))
    val (flt, _) = project(Vec3(-hw, gh, 0f))
    val (frt, _) = project(Vec3(hw, gh, 0f))
    val (frb, _) = project(Vec3(hw, 0f, 0f))
    val postWidth = (0.14f * s1).coerceIn(6f, 15f)

    // Post shadows on grass
    val (flbBack, _) = project(Vec3(-hw, 0f, nd))
    val (frbBack, _) = project(Vec3(hw, 0f, nd))
    drawLine(Color.Black.copy(alpha = 0.35f), flb, flbBack, strokeWidth = postWidth * 0.8f)
    drawLine(Color.Black.copy(alpha = 0.35f), frb, frbBack, strokeWidth = postWidth * 0.8f)

    drawLine(Color.White, flb, flt, strokeWidth = postWidth, cap = StrokeCap.Round)
    drawLine(Color.White, flt, frt, strokeWidth = postWidth, cap = StrokeCap.Round)
    drawLine(Color.White, frt, frb, strokeWidth = postWidth, cap = StrokeCap.Round)
}

private fun DrawScope.drawGoalkeeper3D(
    keeperX: Float,
    keeperY: Float,
    tiltDeg: Float,
    kit: KitItem,
    project: (Vec3) -> Pair<Offset, Float>
) {
    val (center, scale) = project(Vec3(keeperX, keeperY, 0.25f))
    val (shadowPt, _) = project(Vec3(keeperX, 0f, 0.25f))

    // Keeper ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.40f),
        topLeft = Offset(shadowPt.x - 0.55f * scale, shadowPt.y - 0.14f * scale),
        size = Size(1.10f * scale, 0.28f * scale)
    )

    rotate(degrees = tiltDeg, pivot = center) {
        val h = 1.65f * scale
        val w = 0.56f * scale

        // Legs / shorts
        drawLine(
            color = kit.secondaryColor,
            start = Offset(center.x - w * 0.25f, center.y + h * 0.15f),
            end = Offset(center.x - w * 0.35f, center.y + h * 0.50f),
            strokeWidth = w * 0.26f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = kit.secondaryColor,
            start = Offset(center.x + w * 0.25f, center.y + h * 0.15f),
            end = Offset(center.x + w * 0.35f, center.y + h * 0.50f),
            strokeWidth = w * 0.26f,
            cap = StrokeCap.Round
        )

        // Torso jersey
        drawRoundRect(
            color = kit.primaryColor,
            topLeft = Offset(center.x - w * 0.5f, center.y - h * 0.24f),
            size = Size(w, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.25f, w * 0.25f)
        )

        // Stretched arms + goalkeeper gloves
        val armReach = w * 1.35f
        drawLine(
            color = kit.primaryColor,
            start = Offset(center.x - w * 0.4f, center.y - h * 0.16f),
            end = Offset(center.x - armReach, center.y - h * 0.36f),
            strokeWidth = w * 0.20f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = kit.primaryColor,
            start = Offset(center.x + w * 0.4f, center.y - h * 0.16f),
            end = Offset(center.x + armReach, center.y - h * 0.36f),
            strokeWidth = w * 0.20f,
            cap = StrokeCap.Round
        )
        // Neon gloves
        drawCircle(Color(0xFFB8FF2C), radius = w * 0.19f, center = Offset(center.x - armReach, center.y - h * 0.36f))
        drawCircle(Color(0xFFB8FF2C), radius = w * 0.19f, center = Offset(center.x + armReach, center.y - h * 0.36f))

        // Head
        drawCircle(
            color = Color(0xFFE0A97E),
            radius = w * 0.26f,
            center = Offset(center.x, center.y - h * 0.38f)
        )
    }
}

private fun DrawScope.drawStriker3D(
    runProgress: Float,
    kit: KitItem,
    boot: BootItem,
    skinColor: Color,
    hairColor: Color,
    hairStyle: String,
    project: (Vec3) -> Pair<Offset, Float>
) {
    // Striker stands behind and left of the penalty spot, runs forward into kick
    val sx = -0.85f + runProgress * 0.65f
    val sz = PenaltyPhysicsEngine.PENALTY_SPOT_Z + 1.55f - runProgress * 1.15f
    val (base, scale) = project(Vec3(sx, 0f, sz))
    val h = 1.72f * scale
    val w = 0.54f * scale

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(base.x - w * 0.7f, base.y - w * 0.2f),
        size = Size(w * 1.4f, w * 0.4f)
    )

    val leanDeg = 8f + runProgress * 14f
    rotate(degrees = leanDeg, pivot = base) {
        // Planted left leg + boot
        drawLine(
            color = skinColor,
            start = Offset(base.x - w * 0.22f, base.y - h * 0.40f),
            end = Offset(base.x - w * 0.30f, base.y - h * 0.04f),
            strokeWidth = w * 0.22f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = boot.primaryColor,
            topLeft = Offset(base.x - w * 0.46f, base.y - h * 0.08f),
            size = Size(w * 0.34f, w * 0.16f)
        )

        // Kicking right leg + customized football boot
        val kickSwing = sin(runProgress * PI.toFloat()) * w * 0.45f
        drawLine(
            color = skinColor,
            start = Offset(base.x + w * 0.22f, base.y - h * 0.40f),
            end = Offset(base.x + w * 0.30f + kickSwing, base.y - h * 0.10f),
            strokeWidth = w * 0.22f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = boot.primaryColor,
            topLeft = Offset(base.x + w * 0.15f + kickSwing, base.y - h * 0.14f),
            size = Size(w * 0.38f, w * 0.18f)
        )
        drawOval(
            color = boot.soleColor,
            topLeft = Offset(base.x + w * 0.18f + kickSwing, base.y - h * 0.06f),
            size = Size(w * 0.32f, w * 0.06f)
        )

        // Shorts
        drawRoundRect(
            color = kit.secondaryColor,
            topLeft = Offset(base.x - w * 0.44f, base.y - h * 0.50f),
            size = Size(w * 0.88f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f)
        )

        // Jersey Torso
        drawRoundRect(
            color = kit.primaryColor,
            topLeft = Offset(base.x - w * 0.50f, base.y - h * 0.82f),
            size = Size(w, h * 0.35f),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
        )
        // Kit accent stripe
        drawRect(
            color = kit.accentColor.copy(alpha = 0.85f),
            topLeft = Offset(base.x - w * 0.14f, base.y - h * 0.82f),
            size = Size(w * 0.28f, h * 0.35f)
        )

        // Arms for balance
        drawLine(
            color = skinColor,
            start = Offset(base.x - w * 0.48f, base.y - h * 0.76f),
            end = Offset(base.x - w * 0.90f, base.y - h * 0.54f),
            strokeWidth = w * 0.17f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = skinColor,
            start = Offset(base.x + w * 0.48f, base.y - h * 0.76f),
            end = Offset(base.x + w * 0.82f, base.y - h * 0.62f),
            strokeWidth = w * 0.17f,
            cap = StrokeCap.Round
        )

        // Head & Customized Hair
        val headCenter = Offset(base.x, base.y - h * 0.94f)
        val headR = w * 0.25f
        drawCircle(color = skinColor, radius = headR, center = headCenter)
        when (hairStyle) {
            "mohawk" -> drawRoundRect(
                color = hairColor,
                topLeft = Offset(headCenter.x - headR * 0.35f, headCenter.y - headR * 1.25f),
                size = Size(headR * 0.70f, headR * 0.85f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            "curl" -> {
                drawCircle(hairColor, radius = headR * 0.75f, center = Offset(headCenter.x, headCenter.y - headR * 0.55f))
                drawCircle(hairColor, radius = headR * 0.52f, center = Offset(headCenter.x - headR * 0.55f, headCenter.y - headR * 0.35f))
                drawCircle(hairColor, radius = headR * 0.52f, center = Offset(headCenter.x + headR * 0.55f, headCenter.y - headR * 0.35f))
            }
            else -> drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headR * 1.02f, headCenter.y - headR * 1.08f),
                size = Size(headR * 2.04f, headR * 1.55f)
            )
        }
    }
}

private fun DrawScope.drawBallShadow(
    ballPos: Vec3,
    project: (Vec3) -> Pair<Offset, Float>
) {
    val (shadowPt, scale) = project(Vec3(ballPos.x, 0.01f, ballPos.z))
    val heightFactor = (1f - (ballPos.y / 3.5f)).coerceIn(0.25f, 1f)
    val rx = PenaltyPhysicsEngine.BALL_RADIUS * scale * 1.15f * heightFactor
    val ry = rx * 0.38f
    drawOval(
        color = Color.Black.copy(alpha = 0.45f * heightFactor),
        topLeft = Offset(shadowPt.x - rx, shadowPt.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )
}

private fun DrawScope.drawBallTrail(
    points: List<Vec3>,
    trailColor: Color,
    project: (Vec3) -> Pair<Offset, Float>
) {
    if (points.size < 2) return
    for (i in 1 until points.size) {
        val alpha = (i.toFloat() / points.size).coerceIn(0.05f, 0.65f)
        val (p0, s0) = project(points[i - 1])
        val (p1, _) = project(points[i])
        val width = (PenaltyPhysicsEngine.BALL_RADIUS * s0 * 0.9f * alpha).coerceIn(3f, 20f)
        drawLine(
            color = trailColor.copy(alpha = alpha),
            start = p0,
            end = p1,
            strokeWidth = width,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBall3D(
    ballPos: Vec3,
    rotDeg: Float,
    ball: BallItem,
    project: (Vec3) -> Pair<Offset, Float>
) {
    val (center, scale) = project(ballPos)
    val radius = (PenaltyPhysicsEngine.BALL_RADIUS * scale * 1.35f).coerceIn(6f, 44f)

    // 3D shaded sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, ball.baseColor, Color(0xFF1A1E24)),
            center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )

    // Rotating custom panel seam geometry
    rotate(degrees = rotDeg, pivot = center) {
        when (ball.pattern) {
            "STAR" -> {
                for (i in 0 until 5) {
                    val ang = (i * 72f) * (PI / 180.0)
                    val px = center.x + (cos(ang) * radius * 0.55f).toFloat()
                    val py = center.y + (sin(ang) * radius * 0.55f).toFloat()
                    drawCircle(ball.panelColor, radius = radius * 0.22f, center = Offset(px, py))
                }
                drawCircle(ball.panelColor, radius = radius * 0.24f, center = center)
            }
            "INFERNO" -> {
                drawArc(
                    color = ball.panelColor,
                    startAngle = 15f,
                    sweepAngle = 135f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.85f),
                    size = Size(radius * 1.7f, radius * 1.7f)
                )
                drawArc(
                    color = ball.trailColor,
                    startAngle = 195f,
                    sweepAngle = 115f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
                    size = Size(radius * 1.56f, radius * 1.56f)
                )
            }
            else -> {
                // Classic/Diamond rotating pentagons
                drawCircle(ball.panelColor, radius = radius * 0.30f, center = center)
                for (i in 0 until 4) {
                    val ang = (i * 90f) * (PI / 180.0)
                    val px = center.x + (cos(ang) * radius * 0.68f).toFloat()
                    val py = center.y + (sin(ang) * radius * 0.68f).toFloat()
                    drawCircle(ball.panelColor, radius = radius * 0.21f, center = Offset(px, py))
                }
            }
        }
    }

    // Crisp rim outline
    drawCircle(
        color = Color.Black.copy(alpha = 0.28f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.5f)
    )
}
