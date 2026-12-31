package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.WorldConfig
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.components.TagPill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.MistText
import com.example.ui.theme.MoonlightText
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class DriftParticle(val x: Float, val y: Float, val r: Float, val phase: Float, val speed: Float)

@Composable
fun OpeningScreen(
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onEnter: () -> Unit
) {
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(180)
        contentVisible = true
    }

    val infinite = rememberInfiniteTransition(label = "opening_sky")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "opening_phase"
    )

    val particles = remember {
        val rng = Random(7)
        List(75) {
            DriftParticle(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                r = 1.0f + rng.nextFloat() * 2.6f,
                phase = rng.nextFloat() * (2 * PI).toFloat(),
                speed = 0.4f + rng.nextFloat() * 0.9f
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated deep navy starfield backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF040715),
                        Color(0xFF0C122E),
                        Color(0xFF1B1940),
                        Color(0xFF090D21)
                    )
                )
            )

            // Soft ambient celestial glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x38B8A9E8), Color.Transparent),
                    center = Offset(w * 0.25f, h * 0.28f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.25f, h * 0.28f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x30E8A7BE), Color.Transparent),
                    center = Offset(w * 0.80f, h * 0.62f),
                    radius = w * 0.60f
                ),
                radius = w * 0.60f,
                center = Offset(w * 0.80f, h * 0.62f)
            )

            // Glowing crescent emblem above quote
            val moonPos = Offset(w * 0.5f, h * 0.25f + sin(phase) * 6f)
            val mr = w.coerceAtMost(h) * 0.085f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55F5C77E), Color.Transparent),
                    center = moonPos,
                    radius = mr * 3.1f
                ),
                radius = mr * 3.1f,
                center = moonPos
            )
            drawCircle(color = Color(0xFFFBE5B8), radius = mr, center = moonPos)
            drawCircle(
                color = Color(0xFF0D1330),
                radius = mr * 0.86f,
                center = Offset(moonPos.x - mr * 0.34f, moonPos.y - mr * 0.14f)
            )

            // Floating dust & starlight particles
            particles.forEach { p ->
                val px = ((p.x * w + sin(phase * p.speed + p.phase) * 20f) % w + w) % w
                val py = ((p.y * h + cos(phase * p.speed * 0.7f + p.phase) * 26f) % h + h) % h
                val alpha = 0.25f + 0.7f * (0.5f + 0.5f * sin(phase * 1.5f + p.phase))
                drawCircle(
                    color = if (p.r > 2.4f) Color(0xFFF5C77E).copy(alpha = alpha) else Color(0xFFF4F1FA).copy(alpha = alpha * 0.75f),
                    radius = p.r,
                    center = Offset(px, py)
                )
            }
        }

        // Mute toggle in top-right safe area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = GlassSurface.copy(alpha = 0.55f),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("opening_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isMuted) "Unmute ambient music" else "Mute ambient music",
                        tint = if (isMuted) SoftPink else LavenderGlow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Main poetic message & Enter CTA
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(108.dp))

            AnimatedVisibility(
                visible = contentVisible,
                enter = fadeIn(tween(900)) + slideInVertically(tween(900)) { it / 4 }
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TagPill(text = WorldConfig.WORLD_TITLE, accent = WarmGold)

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = "“${WorldConfig.OPENING_QUOTE}”",
                        style = MaterialTheme.typography.displayLarge.copy(fontStyle = FontStyle.Italic),
                        color = MoonlightText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = WorldConfig.OPENING_SUBTITLE,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Written by ${WorldConfig.SENDER_NICKNAME} (${WorldConfig.SENDER_REAL_NAME}) • ${WorldConfig.SENDER_BIRTHDAY} & ${WorldConfig.FRIEND_BIRTHDAY}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LavenderGlow.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(40.dp))

                    GoldenPrimaryButton(
                        text = "Enter",
                        onClick = onEnter,
                        modifier = Modifier.testTag("enter_world_button"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = DeepNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "Ambient night music starts gently when you enter",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
