package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.data.model.BallItem
import com.example.data.model.BootItem
import com.example.data.model.KitItem
import com.example.data.model.StadiumItem
import com.example.ui.theme.TekoDisplayFont

@Composable
fun AvatarPreviewCanvas(
    kit: KitItem,
    boot: BootItem,
    ball: BallItem,
    stadium: StadiumItem,
    skinColor: Color,
    hairColor: Color,
    hairStyle: String,
    jerseyNumber: Int,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Stadium locker / pitch backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(stadium.skyTop, stadium.skyBottom, stadium.turfDark)
            )
        )

        // Floodlight halo behind player
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(stadium.floodlightColor.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.38f),
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = Offset(w * 0.5f, h * 0.38f)
        )

        // Turf ground ellipse
        drawOval(
            color = stadium.turfLight.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.14f, h * 0.78f),
            size = Size(w * 0.72f, h * 0.14f)
        )

        val cx = w * 0.46f
        val topY = h * 0.16f
        val bodyH = h * 0.66f
        val bodyW = w * 0.28f

        // Legs
        drawLine(
            color = skinColor,
            start = Offset(cx - bodyW * 0.24f, topY + bodyH * 0.62f),
            end = Offset(cx - bodyW * 0.26f, topY + bodyH * 0.94f),
            strokeWidth = bodyW * 0.22f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = skinColor,
            start = Offset(cx + bodyW * 0.24f, topY + bodyH * 0.62f),
            end = Offset(cx + bodyW * 0.26f, topY + bodyH * 0.94f),
            strokeWidth = bodyW * 0.22f,
            cap = StrokeCap.Round
        )

        // Socks
        drawLine(
            color = kit.primaryColor,
            start = Offset(cx - bodyW * 0.25f, topY + bodyH * 0.78f),
            end = Offset(cx - bodyW * 0.26f, topY + bodyH * 0.94f),
            strokeWidth = bodyW * 0.23f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = kit.primaryColor,
            start = Offset(cx + bodyW * 0.25f, topY + bodyH * 0.78f),
            end = Offset(cx + bodyW * 0.26f, topY + bodyH * 0.94f),
            strokeWidth = bodyW * 0.23f,
            cap = StrokeCap.Round
        )

        // Customized Football Boots
        drawOval(
            color = boot.primaryColor,
            topLeft = Offset(cx - bodyW * 0.44f, topY + bodyH * 0.91f),
            size = Size(bodyW * 0.38f, bodyH * 0.08f)
        )
        drawOval(
            color = boot.primaryColor,
            topLeft = Offset(cx + bodyW * 0.08f, topY + bodyH * 0.91f),
            size = Size(bodyW * 0.40f, bodyH * 0.08f)
        )
        drawOval(
            color = boot.soleColor,
            topLeft = Offset(cx + bodyW * 0.10f, topY + bodyH * 0.97f),
            size = Size(bodyW * 0.36f, bodyH * 0.025f)
        )

        // Shorts
        drawRoundRect(
            color = kit.secondaryColor,
            topLeft = Offset(cx - bodyW * 0.45f, topY + bodyH * 0.50f),
            size = Size(bodyW * 0.90f, bodyH * 0.16f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // Arms
        drawLine(
            color = skinColor,
            start = Offset(cx - bodyW * 0.46f, topY + bodyH * 0.23f),
            end = Offset(cx - bodyW * 0.72f, topY + bodyH * 0.46f),
            strokeWidth = bodyW * 0.17f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = skinColor,
            start = Offset(cx + bodyW * 0.46f, topY + bodyH * 0.23f),
            end = Offset(cx + bodyW * 0.72f, topY + bodyH * 0.46f),
            strokeWidth = bodyW * 0.17f,
            cap = StrokeCap.Round
        )

        // Jersey Torso
        val jerseyTop = topY + bodyH * 0.18f
        val jerseyH = bodyH * 0.34f
        drawRoundRect(
            color = kit.primaryColor,
            topLeft = Offset(cx - bodyW * 0.50f, jerseyTop),
            size = Size(bodyW, jerseyH),
            cornerRadius = CornerRadius(16f, 16f)
        )

        // Jersey pattern
        when (kit.pattern) {
            "STRIPES" -> {
                for (i in 0..2) {
                    drawRect(
                        color = kit.secondaryColor.copy(alpha = 0.85f),
                        topLeft = Offset(cx - bodyW * 0.38f + i * bodyW * 0.30f, jerseyTop + 4f),
                        size = Size(bodyW * 0.14f, jerseyH - 8f)
                    )
                }
            }
            "SASH" -> {
                drawLine(
                    color = kit.accentColor.copy(alpha = 0.88f),
                    start = Offset(cx - bodyW * 0.42f, jerseyTop + 8f),
                    end = Offset(cx + bodyW * 0.42f, jerseyTop + jerseyH - 8f),
                    strokeWidth = bodyW * 0.22f
                )
            }
            "CHEVRON", "STARLIGHT" -> {
                drawRect(
                    color = kit.accentColor.copy(alpha = 0.75f),
                    topLeft = Offset(cx - bodyW * 0.46f, jerseyTop + jerseyH * 0.22f),
                    size = Size(bodyW * 0.92f, jerseyH * 0.16f)
                )
            }
        }

        // Jersey Number
        val numText = textMeasurer.measure(
            text = jerseyNumber.toString(),
            style = TextStyle(
                fontFamily = TekoDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = if (kit.primaryColor == Color.White || kit.primaryColor.red > 0.8f && kit.primaryColor.green > 0.75f)
                    Color(0xFF101820) else Color.White
            )
        )
        drawText(
            textLayoutResult = numText,
            topLeft = Offset(cx - numText.size.width / 2f, jerseyTop + jerseyH * 0.42f)
        )

        // Head & Hair
        val headCenter = Offset(cx, topY + bodyH * 0.08f)
        val headR = bodyW * 0.26f
        drawCircle(color = skinColor, radius = headR, center = headCenter)
        // Eyes
        drawCircle(Color(0xFF161618), radius = 2.4f, center = Offset(headCenter.x - headR * 0.32f, headCenter.y - 2f))
        drawCircle(Color(0xFF161618), radius = 2.4f, center = Offset(headCenter.x + headR * 0.32f, headCenter.y - 2f))

        when (hairStyle) {
            "mohawk" -> drawRoundRect(
                color = hairColor,
                topLeft = Offset(headCenter.x - headR * 0.35f, headCenter.y - headR * 1.28f),
                size = Size(headR * 0.70f, headR * 0.82f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            "curl" -> {
                drawCircle(hairColor, radius = headR * 0.72f, center = Offset(headCenter.x, headCenter.y - headR * 0.58f))
                drawCircle(hairColor, radius = headR * 0.48f, center = Offset(headCenter.x - headR * 0.54f, headCenter.y - headR * 0.35f))
                drawCircle(hairColor, radius = headR * 0.48f, center = Offset(headCenter.x + headR * 0.54f, headCenter.y - headR * 0.35f))
            }
            "braids" -> {
                drawArc(
                    color = hairColor,
                    startAngle = 175f,
                    sweepAngle = 190f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headR * 1.05f, headCenter.y - headR * 1.1f),
                    size = Size(headR * 2.1f, headR * 1.5f)
                )
                drawLine(hairColor, Offset(headCenter.x - headR * 0.9f, headCenter.y), Offset(headCenter.x - headR * 1.0f, headCenter.y + headR * 0.7f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(hairColor, Offset(headCenter.x + headR * 0.9f, headCenter.y), Offset(headCenter.x + headR * 1.0f, headCenter.y + headR * 0.7f), strokeWidth = 5f, cap = StrokeCap.Round)
            }
            else -> drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headR * 1.02f, headCenter.y - headR * 1.12f),
                size = Size(headR * 2.04f, headR * 1.55f)
            )
        }

        // Custom Ball beside feet
        val ballCenter = Offset(cx + bodyW * 0.92f, topY + bodyH * 0.90f)
        val ballR = bodyW * 0.25f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, ball.baseColor, Color(0xFF1B2028)),
                center = Offset(ballCenter.x - ballR * 0.3f, ballCenter.y - ballR * 0.3f),
                radius = ballR * 1.4f
            ),
            radius = ballR,
            center = ballCenter
        )
        drawCircle(ball.panelColor, radius = ballR * 0.34f, center = ballCenter)
        drawCircle(ball.trailColor.copy(alpha = 0.65f), radius = ballR, center = ballCenter, style = Stroke(width = 2.5f))
    }
}
