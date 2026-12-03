package com.stickmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

enum class Mood(val label: String) {
    REST("Reposo"),
    CURIOUS("Curioso"),
    SURPRISED("Sorpresa"),
    BORED("Aburrido"),
    SLEEP("Dormido")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { StickMateScreen() } }
    }
}

@Composable
fun StickMateScreen() {
    var mood by remember { mutableStateOf(Mood.REST) }

    LaunchedEffect(mood) {
        if (mood == Mood.SURPRISED) {
            delay(1500)
            mood = Mood.REST
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14161B))
            .systemBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("StickMate", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Text("Etapa 1 · Toca al personaje", color = Color.Gray)

        Stickman(
            mood = mood,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable { mood = Mood.SURPRISED }
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Mood.values().forEach { m ->
                Button(onClick = { mood = m }) { Text(m.label) }
            }
        }
    }
}

@Composable
fun Stickman(mood: Mood, modifier: Modifier = Modifier) {
    val t by rememberInfiniteTransition(label = "tiempo").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "t"
    )
    val ang = (t * 2.0 * PI).toFloat()

    Canvas(modifier = modifier) {
        val u = size.minDimension / 10f
        val cx = size.width / 2f
        val ground = size.height * 0.9f
        val sw = u * 0.5f
        val s = sin(ang)
        val orange = Color(0xFFFF8A00)

        fun line(a: Offset, b: Offset) {
            drawLine(color = orange, start = a, end = b, strokeWidth = sw, cap = StrokeCap.Round)
        }

        fun eyes(head: Offset, closed: Boolean, big: Boolean, lookX: Float) {
            val dx = u * 0.38f
            val y = head.y - u * 0.1f
            for (side in listOf(-1f, 1f)) {
                val c = Offset(head.x + side * dx + lookX, y)
                if (closed) {
                    drawLine(
                        color = orange,
                        start = Offset(c.x - u * 0.15f, c.y),
                        end = Offset(c.x + u * 0.15f, c.y),
                        strokeWidth = u * 0.1f,
                        cap = StrokeCap.Round
                    )
                } else {
                    drawCircle(color = orange, radius = if (big) u * 0.22f else u * 0.14f, center = c)
                }
            }
        }

        drawLine(
            color = Color(0x33FFFFFF),
            start = Offset(cx - 4f * u, ground + sw / 2f),
            end = Offset(cx + 4f * u, ground + sw / 2f),
            strokeWidth = u * 0.12f,
            cap = StrokeCap.Round
        )

        if (mood == Mood.SLEEP) {
            val y = ground - u * 0.6f + s * u * 0.05f
            val head = Offset(cx - 3.2f * u, y - 0.4f * u)
            drawCircle(color = orange, radius = u, center = head, style = Stroke(width = sw))
            line(Offset(cx - 2.2f * u, y), Offset(cx + 1.8f * u, y))
            line(Offset(cx + 1.8f * u, y), Offset(cx + 3.8f * u, y + 0.1f * u))
            line(Offset(cx - 1.0f * u, y), Offset(cx - 0.2f * u, y - 0.9f * u))
            eyes(head, closed = true, big = false, lookX = 0f)
            for (i in 0..2) {
                val p = (t + i / 3f) % 1f
                drawCircle(
                    color = orange.copy(alpha = 1f - p),
                    radius = u * 0.15f * (1f + p),
                    center = Offset(head.x + u * (1.2f + p * 1.5f), head.y - u * (1.5f + p * 2.5f))
                )
            }
            return@Canvas
        }

        val lift = if (mood == Mood.SURPRISED) abs(sin(ang * 2f)) * u * 0.9f else 0f
        val slouch = if (mood == Mood.BORED) u * 0.7f else 0f
        val breath = s * u * 0.12f
        val feetY = ground - lift

        val hip = Offset(cx, feetY - 3.2f * u + slouch * 0.3f)
        val shoulder = Offset(cx + slouch * 0.4f, hip.y - 2.6f * u + slouch + breath)
        val tilt = if (mood == Mood.CURIOUS) u * 0.5f else 0f
        val head = Offset(shoulder.x + tilt + slouch * 0.5f, shoulder.y - 1.0f * u + slouch * 0.3f)

        val spread = if (mood == Mood.SURPRISED) 1.6f * u else 1.2f * u
        val footL = Offset(cx - spread, feetY)
        val footR = Offset(cx + spread, feetY - if (mood == Mood.BORED) max(0f, s) * u * 0.5f else 0f)

        val handL: Offset
        val handR: Offset
        when (mood) {
            Mood.CURIOUS -> {
                handL = shoulder + Offset(-u, 2.2f * u)
                handR = head + Offset(u * 0.3f, u * 1.3f + s * u * 0.1f)
            }
            Mood.SURPRISED -> {
                handL = shoulder + Offset(-1.6f * u, -1.6f * u + s * u * 0.2f)
                handR = shoulder + Offset(1.6f * u, -1.6f * u - s * u * 0.2f)
            }
            Mood.BORED -> {
                handL = shoulder + Offset(-0.6f * u + s * u * 0.4f, 2.6f * u)
                handR = shoulder + Offset(0.6f * u + s * u * 0.4f, 2.6f * u)
            }
            else -> {
                handL = shoulder + Offset(-u * (1f + 0.15f * s), 2.2f * u)
                handR = shoulder + Offset(u * (1f - 0.15f * s), 2.2f * u)
            }
        }

        line(shoulder, hip)
        line(hip, footL)
        line(hip, footR)
        line(shoulder, handL)
        line(shoulder, handR)
        drawCircle(color = orange, radius = u, center = head, style = Stroke(width = sw))

        val blink = t > 0.93f
        val lookX = if (mood == Mood.CURIOUS) u * 0.2f else 0f
        eyes(head, closed = blink, big = mood == Mood.SURPRISED, lookX = lookX)
        if (mood == Mood.SURPRISED) {
            drawCircle(
                color = orange,
                radius = u * 0.18f,
                center = Offset(head.x, head.y + u * 0.45f),
                style = Stroke(width = u * 0.08f)
            )
        }
    }
}
