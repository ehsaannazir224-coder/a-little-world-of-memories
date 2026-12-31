package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.FriendshipCatalog
import com.example.data.LittleThingCard
import com.example.data.SpecialReasonCard
import com.example.ui.components.GlassCard
import com.example.ui.components.TagPill
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.MistText
import com.example.ui.theme.MoonlightText
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WarmGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LittleThingsScreen(onBackToWorld: () -> Unit) {
    BackHandler { onBackToWorld() }
    val flippedStates = remember { mutableStateMapOf<Int, Boolean>() }
    val transition = rememberInfiniteTransition(label = "floating_cards")
    val bobPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "bob"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 72.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToWorld,
                        modifier = Modifier.testTag("little_things_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Moonlit World",
                            tint = MoonlightText
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Little Things",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MoonlightText
                        )
                        Text(
                            text = "Tap any floating card to flip it open",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistText
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            itemsIndexed(FriendshipCatalog.littleThingsCards, key = { _, it -> it.id }) { idx, card ->
                val isFlipped = flippedStates[card.id] == true
                val floatOffsetY = sin(bobPhase + idx * 0.7f) * 3.5f
                FlipLittleThingCard(
                    card = card,
                    isFlipped = isFlipped,
                    floatOffsetY = floatOffsetY,
                    onClick = { flippedStates[card.id] = !isFlipped }
                )
            }
        }
    }
}

@Composable
private fun FlipLittleThingCard(
    card: LittleThingCard,
    isFlipped: Boolean,
    floatOffsetY: Float,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 240f),
        label = "flip_card"
    )
    val showingBack = rotation >= 90f

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = floatOffsetY
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .testTag("little_thing_card_${card.id}"),
        highlighted = isFlipped,
        onClick = onClick
    ) {
        if (!showingBack) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TagPill(text = card.tag, accent = LavenderGlow)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MoonlightText
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = "Tap to flip card",
                        tint = WarmGold.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            // Un-mirror text when card rotates past 90 degrees
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationY = 180f }
            ) {
                TagPill(text = card.title, accent = WarmGold)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = card.detail,
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = MoonlightText
                )
            }
        }
    }
}

@Composable
fun ReasonsSpecialScreen(
    revealedReasonIds: Set<Int>,
    onRevealReason: (Int) -> Unit,
    onBackToWorld: () -> Unit
) {
    BackHandler { onBackToWorld() }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 72.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToWorld,
                        modifier = Modifier.testTag("reasons_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Moonlit World",
                            tint = MoonlightText
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Reasons You're Special",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MoonlightText
                        )
                        Text(
                            text = "${revealedReasonIds.size} of ${FriendshipCatalog.specialReasonCards.size} unlocked — tap to reveal",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGold
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            itemsIndexed(FriendshipCatalog.specialReasonCards, key = { _, it -> it.id }) { _, reason ->
                val isRevealed = reason.id in revealedReasonIds
                ReasonRevealCard(
                    reason = reason,
                    isRevealed = isRevealed,
                    onClick = { onRevealReason(reason.id) }
                )
            }
        }
    }
}

@Composable
private fun ReasonRevealCard(
    reason: SpecialReasonCard,
    isRevealed: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reason_card_${reason.id}"),
        highlighted = isRevealed,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = CircleShape,
                    color = if (isRevealed) WarmGold.copy(alpha = 0.2f) else GlassSurface,
                    border = BorderStroke(1.dp, if (isRevealed) WarmGold.copy(alpha = 0.55f) else GlassBorder),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isRevealed) Icons.Rounded.Star else Icons.Rounded.Lock,
                            contentDescription = if (isRevealed) "Unlocked reason" else "Tap to unlock",
                            tint = if (isRevealed) WarmGold else LavenderGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Reason ${reason.numberLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isRevealed) SoftPink else MistText
                    )
                    Text(
                        text = if (isRevealed) reason.title else "Tap to unseal this note",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isRevealed) MoonlightText else MistText.copy(alpha = 0.8f)
                    )
                }
            }
            if (isRevealed) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = WarmGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        AnimatedVisibility(visible = isRevealed, enter = fadeIn()) {
            Text(
                text = reason.note,
                style = MaterialTheme.typography.bodyLarge,
                color = MoonlightText.copy(alpha = 0.92f),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}
