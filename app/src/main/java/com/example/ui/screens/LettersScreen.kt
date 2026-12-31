package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Drafts
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FriendshipCatalog
import com.example.data.FriendshipLetter
import com.example.data.LetterChapter
import com.example.data.LetterProgressEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.components.TagPill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.MoonlightText
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WarmGold

@Composable
fun LettersScreen(
    selectedLetterId: Int?,
    selectedChapter: LetterChapter?,
    showBookmarkedOnly: Boolean,
    envelopeOpened: Boolean,
    letterProgress: Map<Int, LetterProgressEntity>,
    onToggleEnvelope: () -> Unit,
    onSelectChapter: (LetterChapter?) -> Unit,
    onToggleBookmarkedFilter: () -> Unit,
    onOpenLetter: (Int) -> Unit,
    onCloseLetter: () -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onStartFullQuiz: () -> Unit
) {
    val activeLetter = selectedLetterId?.let { FriendshipCatalog.getLetter(it) }

    if (activeLetter != null) {
        BackHandler { onCloseLetter() }
        LetterReaderView(
            letter = activeLetter,
            isBookmarked = letterProgress[activeLetter.id]?.isBookmarked == true,
            onBack = onCloseLetter,
            onPrev = { if (activeLetter.id > 1) onOpenLetter(activeLetter.id - 1) },
            onNext = { if (activeLetter.id < 50) onOpenLetter(activeLetter.id + 1) },
            onToggleBookmark = { onToggleBookmark(activeLetter.id) },
            onTakeQuiz = onStartFullQuiz
        )
        return
    }

    val readCount = letterProgress.values.count { it.isRead }
    val filteredLetters = FriendshipCatalog.allLetters.filter { letter ->
        val matchesChapter = selectedChapter == null || letter.chapter == selectedChapter
        val matchesSave = !showBookmarkedOnly || (letterProgress[letter.id]?.isBookmarked == true)
        matchesChapter && matchesSave
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 76.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = "50 Letters from Azhar",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MoonlightText
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Each envelope holds its own topic and wording — pure friendship, written honestly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText
                    )
                    Spacer(Modifier.height(14.dp))

                    // Progress indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$readCount of 50 opened",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmGold
                        )
                        Text(
                            text = "${(readCount * 100) / 50}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = LavenderGlow
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { readCount / 50f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = WarmGold,
                        trackColor = GlassSurface
                    )
                }
            }

            // Animated 3D Hero Envelope card
            item {
                HeroEnvelopeCard(
                    isOpened = envelopeOpened,
                    onClick = {
                        if (!envelopeOpened) onToggleEnvelope() else onOpenLetter(1)
                    },
                    onReadFullLetter = { onOpenLetter(1) }
                )
            }

            // Chapter Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedChapter == null && !showBookmarkedOnly,
                        onClick = {
                            onSelectChapter(null)
                            if (showBookmarkedOnly) onToggleBookmarkedFilter()
                        },
                        label = { Text("All 50") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmGold.copy(alpha = 0.22f),
                            selectedLabelColor = WarmGold,
                            containerColor = GlassSurface.copy(alpha = 0.6f),
                            labelColor = MistText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedChapter == null && !showBookmarkedOnly,
                            borderColor = GlassBorder,
                            selectedBorderColor = WarmGold.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.testTag("filter_all_letters")
                    )
                    FilterChip(
                        selected = showBookmarkedOnly,
                        onClick = onToggleBookmarkedFilter,
                        label = { Text("Saved") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (showBookmarkedOnly) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SoftPink.copy(alpha = 0.22f),
                            selectedLabelColor = SoftPink,
                            selectedLeadingIconColor = SoftPink,
                            containerColor = GlassSurface.copy(alpha = 0.6f),
                            labelColor = MistText
                        ),
                        modifier = Modifier.testTag("filter_saved_letters")
                    )
                    LetterChapter.entries.forEach { chapter ->
                        val selected = selectedChapter == chapter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectChapter(if (selected) null else chapter) },
                            label = { Text("${chapter.shortTitle} (${chapter.rangeLabel})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LavenderGlow.copy(alpha = 0.24f),
                                selectedLabelColor = LavenderGlow,
                                containerColor = GlassSurface.copy(alpha = 0.6f),
                                labelColor = MistText
                            )
                        )
                    }
                }
            }

            if (filteredLetters.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = LavenderGlow,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No saved letters yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MoonlightText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap the bookmark icon while reading any letter to keep it here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText
                            )
                        }
                    }
                }
            } else {
                items(filteredLetters, key = { it.id }) { letter ->
                    val progress = letterProgress[letter.id]
                    LetterListRow(
                        letter = letter,
                        isRead = progress?.isRead == true,
                        isBookmarked = progress?.isBookmarked == true,
                        onClick = { onOpenLetter(letter.id) }
                    )
                }
            }

            // Final Quiz CTA at the bottom of the 50 letters
            item {
                Spacer(Modifier.height(8.dp))
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlighted = true
                ) {
                    Text(
                        text = "Finished reading the envelopes?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmGold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Test how well you remember all 50 letters — one question per letter, instant explanations, and saved scores.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText
                    )
                    Spacer(Modifier.height(16.dp))
                    GoldenPrimaryButton(
                        text = "Take the 50-Letter Quiz",
                        onClick = onStartFullQuiz,
                        modifier = Modifier.testTag("letters_bottom_quiz_cta"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = DeepNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroEnvelopeCard(
    isOpened: Boolean,
    onClick: () -> Unit,
    onReadFullLetter: () -> Unit
) {
    val flapRotation by animateFloatAsState(
        targetValue = if (isOpened) 165f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
        label = "envelope_flap"
    )
    val letter1 = FriendshipCatalog.getLetter(1)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_envelope_card"),
        highlighted = true,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            rotationX = flapRotation * 0.25f
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            cameraDistance = 12f * density
                        }
                        .background(
                            Brush.linearGradient(listOf(WarmGold, SoftPink)),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOpened) Icons.Rounded.Drafts else Icons.Rounded.Email,
                        contentDescription = if (isOpened) "Opened envelope" else "Sealed envelope",
                        tint = DeepNavy,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isOpened) "Envelope #01 Unsealed" else "Tap to Open Letter #01",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmGold
                    )
                    Text(
                        text = letter1.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText
                    )
                }
            }
            TagPill(text = if (isOpened) "Open" else "Sealed", accent = if (isOpened) MintSuccess else WarmGold)
        }

        AnimatedVisibility(
            visible = isOpened,
            enter = fadeIn() + slideInVertically { it / 4 }
        ) {
            Column(modifier = Modifier.padding(top = 14.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DeepNavy.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = letter1.body,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = MoonlightText.copy(alpha = 0.92f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Tap to read full letter & browse all 50 →",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmGold,
                            modifier = Modifier.clickable(onClick = onReadFullLetter)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterListRow(
    letter: FriendshipLetter,
    isRead: Boolean,
    isBookmarked: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("letter_row_${letter.id}"),
        contentPadding = PaddingValues(16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isRead) MintSuccess.copy(alpha = 0.14f) else WarmGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (isRead) MintSuccess.copy(alpha = 0.35f) else WarmGold.copy(alpha = 0.35f)),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letter.id.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isRead) MintSuccess else WarmGold
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = letter.chapter.shortTitle.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = LavenderGlow
                    )
                    Text(
                        text = "  •  ${letter.topicTag}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MistText.copy(alpha = 0.8f)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = letter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MoonlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = letter.previewLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            if (isBookmarked) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Bookmarked",
                    tint = SoftPink,
                    modifier = Modifier.size(18.dp)
                )
            } else if (isRead) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Read",
                    tint = MintSuccess.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LetterReaderView(
    letter: FriendshipLetter,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleBookmark: () -> Unit,
    onTakeQuiz: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 72.dp, bottom = 36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("letter_reader_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to all 50 letters",
                        tint = MoonlightText
                    )
                }
                TagPill(text = "Letter ${letter.id} of 50", accent = WarmGold)
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("letter_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Save letter",
                        tint = if (isBookmarked) SoftPink else LavenderGlow
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                highlighted = true,
                contentPadding = PaddingValues(24.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPill(text = letter.chapter.title, accent = LavenderGlow)
                    TagPill(text = letter.topicTag, accent = SoftPink)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = letter.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = MoonlightText
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(listOf(WarmGold.copy(alpha = 0.6f), Color.Transparent))
                        )
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = letter.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MoonlightText.copy(alpha = 0.94f)
                )
                Spacer(Modifier.height(26.dp))
                Text(
                    text = letter.closingSignOff,
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = WarmGold
                )
            }

            Spacer(Modifier.height(16.dp))

            // Prev / Next letter controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = GlassSurface.copy(alpha = if (letter.id > 1) 0.8f else 0.35f),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = letter.id > 1, onClick = onPrev)
                        .testTag("letter_prev_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = if (letter.id > 1) MoonlightText else MistText.copy(alpha = 0.4f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Previous",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (letter.id > 1) MoonlightText else MistText.copy(alpha = 0.4f)
                        )
                    }
                }

                if (letter.id < 50) {
                    Surface(
                        shape = CircleShape,
                        color = WarmGold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onNext)
                            .testTag("letter_next_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Next Letter",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepNavy
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = DeepNavy,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    GoldenPrimaryButton(
                        text = "Take Quiz Now",
                        onClick = onTakeQuiz,
                        modifier = Modifier.testTag("letter_50_take_quiz")
                    )
                }
            }
        }
    }
}
