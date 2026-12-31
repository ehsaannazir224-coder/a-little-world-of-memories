package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.WorldConfig
import com.example.ui.WorldDestination
import com.example.ui.components.GlassCard
import com.example.ui.components.MoonlitWorldCanvas
import com.example.ui.components.TagPill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.MistText
import com.example.ui.theme.MoonlightText
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WarmGold

@Composable
fun WorldHomeScreen(
    readLettersCount: Int,
    bestQuizPercent: Int?,
    surpriseDiscovered: Boolean,
    showSurpriseModal: Boolean,
    onOpenDestination: (WorldDestination) -> Unit,
    onTriggerSurprise: () -> Unit,
    onDismissSurprise: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Live interactive 3D-parallax moonlit town & lake reflections
        MoonlitWorldCanvas(
            surpriseDiscovered = surpriseDiscovered,
            onHotspotTap = { id ->
                when (id) {
                    "letters" -> onOpenDestination(WorldDestination.LETTERS)
                    "little_things" -> onOpenDestination(WorldDestination.LITTLE_THINGS)
                    "memories" -> onOpenDestination(WorldDestination.MEMORY_LANE)
                    "reasons" -> onOpenDestination(WorldDestination.REASONS)
                    "quiz" -> onOpenDestination(WorldDestination.QUIZ)
                    "secret" -> onTriggerSurprise()
                }
            }
        )

        // Subtle top editorial caption over night sky
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 64.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = WorldConfig.WORLD_TITLE,
                style = MaterialTheme.typography.headlineLarge,
                color = MoonlightText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Drag the sky to pan  •  Tap glowing lights to explore",
                style = MaterialTheme.typography.bodySmall,
                color = MistText.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        // Bottom interactive explorer strip floating over the lake
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 18.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!surpriseDiscovered) {
                Surface(
                    shape = CircleShape,
                    color = GlassSurface.copy(alpha = 0.60f),
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.35f)),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Hidden surprise drifting on the right side of the lake",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmGold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorldLandmarkChip(
                    title = "50 Letters",
                    subtitle = "$readLettersCount/50 read",
                    icon = Icons.Rounded.Email,
                    accent = WarmGold,
                    tag = "world_chip_letters",
                    onClick = { onOpenDestination(WorldDestination.LETTERS) }
                )
                WorldLandmarkChip(
                    title = "Little Things",
                    subtitle = "12 flip cards",
                    icon = Icons.Rounded.Lightbulb,
                    accent = LavenderGlow,
                    tag = "world_chip_little_things",
                    onClick = { onOpenDestination(WorldDestination.LITTLE_THINGS) }
                )
                WorldLandmarkChip(
                    title = "Memory Lane",
                    subtitle = "Editable slots",
                    icon = Icons.Rounded.Timeline,
                    accent = SoftPink,
                    tag = "world_chip_memories",
                    onClick = { onOpenDestination(WorldDestination.MEMORY_LANE) }
                )
                WorldLandmarkChip(
                    title = "Reasons",
                    subtitle = "10 sealed notes",
                    icon = Icons.Rounded.Star,
                    accent = LavenderGlow,
                    tag = "world_chip_reasons",
                    onClick = { onOpenDestination(WorldDestination.REASONS) }
                )
                WorldLandmarkChip(
                    title = "Quiz (50)",
                    subtitle = bestQuizPercent?.let { "Best $it%" } ?: "Check score",
                    icon = Icons.Rounded.Quiz,
                    accent = WarmGold,
                    tag = "world_chip_quiz",
                    onClick = { onOpenDestination(WorldDestination.QUIZ) }
                )
            }
        }
    }

    // Hidden Surprise Modal
    AnimatedVisibility(
        visible = showSurpriseModal,
        enter = fadeIn() + scaleIn(initialScale = 0.9f),
        exit = fadeOut()
    ) {
        SurpriseKeepsakeDialog(onDismiss = onDismissSurprise)
    }
}

@Composable
private fun WorldLandmarkChip(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(20.dp),
        color = GlassSurface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MoonlightText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MistText
                )
            }
        }
    }
}

@Composable
private fun SurpriseKeepsakeDialog(onDismiss: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_keepsake_lantern)
    } else null

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            highlighted = true,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_keepsake_lantern,
                        contentDescription = "Glowing golden paper lantern floating on the moonlit lake",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DeepNavy.copy(alpha = 0.90f))
                                )
                            )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(DeepNavy.copy(alpha = 0.55f), CircleShape)
                            .testTag("surprise_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close hidden surprise",
                            tint = MoonlightText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    TagPill(
                        text = "Secret Found",
                        accent = WarmGold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    )
                }
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = WorldConfig.HIDDEN_SURPRISE_TITLE,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmGold
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = WorldConfig.HIDDEN_SURPRISE_BODY,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MoonlightText
                    )
                    Spacer(Modifier.height(18.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("surprise_keep_button"),
                        shape = CircleShape,
                        color = WarmGold
                    ) {
                        Text(
                            text = "Keep This Note & Return to the Lake",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepNavy,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 13.dp)
                        )
                    }
                }
            }
        }
    }
}
