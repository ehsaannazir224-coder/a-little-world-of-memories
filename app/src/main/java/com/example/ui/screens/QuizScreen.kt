package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LetterChapter
import com.example.data.QuizAttemptEntity
import com.example.ui.ActiveQuizSession
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.components.TagPill
import com.example.ui.theme.CoralMuted
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MistText
import com.example.ui.theme.MoonlightText
import com.example.ui.theme.SoftPink
import com.example.ui.theme.WarmGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuizScreen(
    activeQuiz: ActiveQuizSession?,
    attempts: List<QuizAttemptEntity>,
    onStartFullQuiz: (Boolean) -> Unit,
    onStartQuickTen: () -> Unit,
    onStartChapterQuiz: (LetterChapter) -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit,
    onOpenLetter: (Int) -> Unit
) {
    if (activeQuiz != null) {
        BackHandler { onExitQuiz() }
        if (activeQuiz.isFinished) {
            QuizScoreResultView(
                session = activeQuiz,
                onRetake = { onStartFullQuiz(false) },
                onBackToHub = onExitQuiz,
                onOpenLetter = onOpenLetter
            )
        } else {
            QuizActiveQuestionView(
                session = activeQuiz,
                onSelectAnswer = onSelectAnswer,
                onNext = onNextQuestion,
                onExit = onExitQuiz
            )
        }
        return
    }

    val bestAttempt = attempts.maxByOrNull { (it.score.toFloat() / it.totalQuestions.coerceAtLeast(1)) }
    val bestFull50 = attempts.filter { it.totalQuestions == 50 }.maxByOrNull { it.score }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 76.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    TagPill(text = "50 Questions • 1 per Letter", accent = WarmGold)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "The 50-Letter Quiz",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MoonlightText
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Test how closely you remember Azhar's 50 letters and check your saved score history anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistText
                    )
                }
            }

            // Scoreboard Summary Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_scoreboard_card"),
                    highlighted = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Your Quiz Scoreboard",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmGold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (attempts.isEmpty()) "No quiz taken yet — pick a mode below!"
                                else "${attempts.size} attempt${if (attempts.size == 1) "" else "s"} recorded locally",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Quiz scoreboard",
                            tint = WarmGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ScoreStatPill(
                            label = "Best Overall",
                            value = bestAttempt?.let { "${(it.score * 100) / it.totalQuestions.coerceAtLeast(1)}%" } ?: "—",
                            accent = MintSuccess,
                            modifier = Modifier.weight(1f)
                        )
                        ScoreStatPill(
                            label = "Best Full 50",
                            value = bestFull50?.let { "${it.score}/50" } ?: "—",
                            accent = WarmGold,
                            modifier = Modifier.weight(1f)
                        )
                        ScoreStatPill(
                            label = "Attempts",
                            value = "${attempts.size}",
                            accent = LavenderGlow,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Main Launch Buttons
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Full 50-Letter Challenge",
                        style = MaterialTheme.typography.titleLarge,
                        color = MoonlightText
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Every single letter (#1 to #50) gets one question with instant explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoldenPrimaryButton(
                            text = "Start 50-Quiz",
                            onClick = { onStartFullQuiz(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_full_quiz_button")
                        )
                        Surface(
                            shape = CircleShape,
                            color = GlassSurface,
                            border = BorderStroke(1.dp, LavenderGlow.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onStartFullQuiz(true) }
                                .testTag("start_shuffled_quiz_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = "Start shuffled 50-letter quiz",
                                    tint = LavenderGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Shuffle", style = MaterialTheme.typography.labelLarge, color = LavenderGlow)
                            }
                        }
                    }
                }
            }

            // Quick 10 & Chapter Quizzes
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_quick_ten_button"),
                    onClick = onStartQuickTen
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            TagPill(text = "Fast Mode", accent = SoftPink)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Quick 10 Random Questions",
                                style = MaterialTheme.typography.titleMedium,
                                color = MoonlightText
                            )
                            Text(
                                text = "A quick warm-up sampled across all 50 letters.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = SoftPink
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Or Quiz by Chapter (10 Questions Each)",
                    style = MaterialTheme.typography.titleSmall,
                    color = LavenderGlow,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }

            items(LetterChapter.entries, key = { it.name }) { chapter ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chapter_quiz_${chapter.index}"),
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onStartChapterQuiz(chapter) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MoonlightText
                            )
                            Text(
                                text = "Letters ${chapter.rangeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText
                            )
                        }
                        TagPill(text = "10 Qs", accent = LavenderGlow)
                    }
                }
            }

            // Recent Score History
            if (attempts.isNotEmpty()) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 10.dp, start = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Past Quiz Scores",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmGold
                        )
                    }
                }

                items(attempts.take(15), key = { it.id }) { attempt ->
                    val pct = (attempt.score * 100) / attempt.totalQuestions.coerceAtLeast(1)
                    val dateStr = SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault())
                        .format(Date(attempt.completedAtMillis))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.modeName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MoonlightText
                                )
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistText
                                )
                            }
                            TagPill(
                                text = "${attempt.score}/${attempt.totalQuestions}  ($pct%)",
                                accent = if (pct >= 70) MintSuccess else WarmGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = DeepNavy.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MistText
            )
        }
    }
}

@Composable
private fun QuizActiveQuestionView(
    session: ActiveQuizSession,
    onSelectAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit
) {
    val question = session.currentQuestion ?: return
    val chosen = session.selectedOptionForCurrent
    val progress = (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 72.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("quiz_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit quiz",
                            tint = MoonlightText
                        )
                    }
                    Text(
                        text = "Question ${session.currentIndex + 1} / ${session.questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmGold
                    )
                    TagPill(text = "Score: ${session.score}", accent = MintSuccess)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = WarmGold,
                    trackColor = GlassSurface
                )
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TagPill(text = "Letter #${question.letterId}", accent = WarmGold)
                        TagPill(text = question.chapter.shortTitle, accent = LavenderGlow)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MoonlightText
                    )
                }
            }

            items(question.options.size) { idx ->
                val optionText = question.options[idx]
                val isSelected = chosen == idx
                val isCorrect = idx == question.correctOptionIndex
                val borderColor = when {
                    !session.showFeedback -> GlassBorder
                    isCorrect -> MintSuccess
                    isSelected && !isCorrect -> CoralMuted
                    else -> GlassBorder.copy(alpha = 0.25f)
                }
                val bgColor = when {
                    !session.showFeedback -> GlassSurface.copy(alpha = 0.65f)
                    isCorrect -> MintSuccess.copy(alpha = 0.16f)
                    isSelected && !isCorrect -> CoralMuted.copy(alpha = 0.16f)
                    else -> GlassSurface.copy(alpha = 0.35f)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !session.showFeedback) { onSelectAnswer(idx) }
                        .testTag("quiz_option_$idx"),
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    border = BorderStroke(1.2.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val badgeLabel = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(DeepNavy.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(badgeLabel, style = MaterialTheme.typography.labelLarge, color = WarmGold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoonlightText,
                            modifier = Modifier.weight(1f)
                        )
                        if (session.showFeedback && isCorrect) {
                            Icon(Icons.Rounded.CheckCircle, "Correct", tint = MintSuccess, modifier = Modifier.size(20.dp))
                        } else if (session.showFeedback && isSelected && !isCorrect) {
                            Icon(Icons.Rounded.Cancel, "Incorrect", tint = CoralMuted, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            if (session.showFeedback) {
                item {
                    AnimatedVisibility(visible = true, enter = fadeIn()) {
                        val gotItRight = chosen == question.correctOptionIndex
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            highlighted = true
                        ) {
                            Text(
                                text = if (gotItRight) "Spot on!" else "Close one — here's the note:",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (gotItRight) MintSuccess else SoftPink
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoonlightText
                            )
                            Spacer(Modifier.height(14.dp))
                            GoldenPrimaryButton(
                                text = if (session.currentIndex + 1 < session.questions.size) "Next Question" else "See Final Score",
                                onClick = onNext,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizScoreResultView(
    session: ActiveQuizSession,
    onRetake: () -> Unit,
    onBackToHub: () -> Unit,
    onOpenLetter: (Int) -> Unit
) {
    val total = session.questions.size.coerceAtLeast(1)
    val score = session.score
    val pct = (score * 100) / total
    val tier = when {
        pct >= 90 -> "Certified Squad Best Friend"
        pct >= 75 -> "Moonlit Memory Keeper"
        pct >= 55 -> "Steady Co-op Teammate"
        else -> "Time to Re-Read the Envelopes"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 76.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_result_card"),
                    highlighted = true
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TagPill(text = session.modeName, accent = LavenderGlow)
                        Spacer(Modifier.height(18.dp))

                        // Circular Score Ring
                        Box(
                            modifier = Modifier.size(156.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 14.dp.toPx()
                                val inset = stroke / 2f
                                drawArc(
                                    color = GlassBorder,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - stroke, size.height - stroke),
                                    style = Stroke(stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = if (pct >= 70) MintSuccess else WarmGold,
                                    startAngle = -90f,
                                    sweepAngle = (pct / 100f) * 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - stroke, size.height - stroke),
                                    style = Stroke(stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$score/$total",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MoonlightText
                                )
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmGold
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = tier,
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "This score has been saved to your Quiz Scoreboard.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldenPrimaryButton(
                                text = "Scoreboard",
                                onClick = onBackToHub,
                                modifier = Modifier.testTag("quiz_result_scoreboard_button")
                            )
                            Surface(
                                shape = CircleShape,
                                color = GlassSurface,
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onRetake)
                                    .testTag("quiz_retake_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Refresh, null, tint = MoonlightText, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retake", style = MaterialTheme.typography.labelLarge, color = MoonlightText)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Answer Review (Tap to Re-Read Letter)",
                    style = MaterialTheme.typography.titleSmall,
                    color = LavenderGlow,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }

            items(session.questions, key = { it.id }) { q ->
                val userChoice = session.answersByQuestionId[q.id]
                val correct = userChoice == q.correctOptionIndex
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onOpenLetter(q.letterId) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = if (correct) "Correct" else "Incorrect",
                                tint = if (correct) MintSuccess else CoralMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Letter #${q.letterId}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (correct) MintSuccess else CoralMuted
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MenuBook, null, tint = WarmGold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Read", style = MaterialTheme.typography.labelMedium, color = WarmGold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.titleSmall,
                        color = MoonlightText
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Correct: ${q.options[q.correctOptionIndex]}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MintSuccess.copy(alpha = 0.9f)
                    )
                    if (!correct && userChoice != null && userChoice in q.options.indices) {
                        Text(
                            text = "Your pick: ${q.options[userChoice]}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralMuted.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}
