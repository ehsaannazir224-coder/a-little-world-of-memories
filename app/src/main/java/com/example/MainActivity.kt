package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.LittleWorldViewModel
import com.example.ui.WorldDestination
import com.example.ui.components.AudioControlPill
import com.example.ui.components.NightBackdrop
import com.example.ui.screens.LettersScreen
import com.example.ui.screens.LittleThingsScreen
import com.example.ui.screens.MemoryLaneScreen
import com.example.ui.screens.OpeningScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReasonsSpecialScreen
import com.example.ui.screens.WorldHomeScreen
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.LittleWorldTheme
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.MistText
import com.example.ui.theme.MoonlightText
import com.example.ui.theme.WarmGold

private data class NavTabItem(
    val destination: WorldDestination,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val testTag: String
)

private val primaryNavTabs = listOf(
    NavTabItem(WorldDestination.WORLD, "World", Icons.Outlined.Explore, Icons.Rounded.Explore, "nav_world"),
    NavTabItem(WorldDestination.LETTERS, "Letters", Icons.Outlined.Email, Icons.Rounded.Email, "nav_letters"),
    NavTabItem(WorldDestination.MEMORY_LANE, "Memories", Icons.Outlined.Timeline, Icons.Rounded.Timeline, "nav_memories"),
    NavTabItem(WorldDestination.QUIZ, "Quiz", Icons.Outlined.Quiz, Icons.Rounded.Quiz, "nav_quiz")
)

class MainActivity : ComponentActivity() {
    private val viewModel: LittleWorldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LittleWorldTheme {
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> viewModel.onHostPause()
                            Lifecycle.Event.ON_RESUME -> viewModel.onHostResume()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                LittleWorldApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LittleWorldApp(viewModel: LittleWorldViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val letterProgress by viewModel.letterProgress.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val worldProgress by viewModel.worldProgress.collectAsStateWithLifecycle()

    val readCount = letterProgress.values.count { it.isRead }
    val bestQuizPercent = quizAttempts.maxOfOrNull { (it.score * 100) / it.totalQuestions.coerceAtLeast(1) }
    val revealedReasonIds = worldProgress.revealedReasonsCsv
        .split(",")
        .mapNotNull { it.toIntOrNull() }
        .toSet()

    Crossfade(
        targetState = uiState.hasEnteredWorld,
        animationSpec = tween(750),
        label = "opening_to_world"
    ) { entered ->
        if (!entered) {
            OpeningScreen(
                isMuted = uiState.isMusicMuted,
                onToggleMute = viewModel::toggleMusicMute,
                onEnter = viewModel::enterWorld
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 700.dp

                val activeTabDestination = when (uiState.currentDestination) {
                    WorldDestination.LITTLE_THINGS, WorldDestination.REASONS -> WorldDestination.WORLD
                    else -> uiState.currentDestination
                }

                Scaffold(
                    containerColor = DeepNavy,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!isWide) {
                            NavigationBar(
                                containerColor = MidnightIndigo.copy(alpha = 0.96f),
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                primaryNavTabs.forEach { tab ->
                                    val selected = activeTabDestination == tab.destination
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(tab.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = DeepNavy,
                                            selectedTextColor = WarmGold,
                                            indicatorColor = WarmGold,
                                            unselectedIconColor = MistText,
                                            unselectedTextColor = MistText
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWide) {
                            NavigationRail(
                                containerColor = MidnightIndigo.copy(alpha = 0.96f),
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                            ) {
                                Spacer(Modifier.weight(1f))
                                primaryNavTabs.forEach { tab ->
                                    val selected = activeTabDestination == tab.destination
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(tab.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = DeepNavy,
                                            selectedTextColor = WarmGold,
                                            indicatorColor = WarmGold,
                                            unselectedIconColor = MistText,
                                            unselectedTextColor = MistText
                                        ),
                                        modifier = Modifier.testTag("${tab.testTag}_rail")
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            NightBackdrop(modifier = Modifier.fillMaxSize()) {
                                AnimatedContent(
                                    targetState = uiState.currentDestination,
                                    transitionSpec = {
                                        fadeIn(tween(260)) togetherWith fadeOut(tween(180))
                                    },
                                    label = "destination_transition"
                                ) { destination ->
                                    when (destination) {
                                        WorldDestination.WORLD -> WorldHomeScreen(
                                            readLettersCount = readCount,
                                            bestQuizPercent = bestQuizPercent,
                                            surpriseDiscovered = worldProgress.surpriseDiscovered,
                                            showSurpriseModal = uiState.showSurpriseModal,
                                            onOpenDestination = viewModel::navigateTo,
                                            onTriggerSurprise = viewModel::triggerSurpriseDiscovery,
                                            onDismissSurprise = viewModel::dismissSurpriseModal
                                        )

                                        WorldDestination.LETTERS -> LettersScreen(
                                            selectedLetterId = uiState.selectedLetterId,
                                            selectedChapter = uiState.selectedChapterFilter,
                                            showBookmarkedOnly = uiState.showBookmarkedOnly,
                                            envelopeOpened = uiState.envelopeOpenedOnLettersHome,
                                            letterProgress = letterProgress,
                                            onToggleEnvelope = viewModel::toggleHeroEnvelope,
                                            onSelectChapter = viewModel::setChapterFilter,
                                            onToggleBookmarkedFilter = viewModel::toggleBookmarkedFilter,
                                            onOpenLetter = viewModel::openLetter,
                                            onCloseLetter = viewModel::closeLetterDetail,
                                            onToggleBookmark = viewModel::toggleLetterBookmark,
                                            onStartFullQuiz = { viewModel.startFullQuiz(false) }
                                        )

                                        WorldDestination.MEMORY_LANE -> MemoryLaneScreen(
                                            memories = memories,
                                            onAddSlot = viewModel::addMemorySlot,
                                            onSaveMemory = viewModel::saveMemory,
                                            onDeleteMemory = viewModel::deleteMemory
                                        )

                                        WorldDestination.QUIZ -> QuizScreen(
                                            activeQuiz = uiState.activeQuiz,
                                            attempts = quizAttempts,
                                            onStartFullQuiz = viewModel::startFullQuiz,
                                            onStartQuickTen = viewModel::startQuickTenQuiz,
                                            onStartChapterQuiz = viewModel::startChapterQuiz,
                                            onSelectAnswer = viewModel::selectQuizAnswer,
                                            onNextQuestion = viewModel::advanceQuizQuestion,
                                            onExitQuiz = viewModel::exitActiveQuiz,
                                            onOpenLetter = viewModel::openLetter
                                        )

                                        WorldDestination.LITTLE_THINGS -> LittleThingsScreen(
                                            onBackToWorld = { viewModel.navigateTo(WorldDestination.WORLD) }
                                        )

                                        WorldDestination.REASONS -> ReasonsSpecialScreen(
                                            revealedReasonIds = revealedReasonIds,
                                            onRevealReason = viewModel::revealReason,
                                            onBackToWorld = { viewModel.navigateTo(WorldDestination.WORLD) }
                                        )
                                    }
                                }
                            }

                            // Persistent floating glass top bar: small world pill + ambient music controls
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = GlassSurface.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, GlassBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Explore,
                                            contentDescription = null,
                                            tint = WarmGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Azhar • $readCount/50",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MoonlightText
                                        )
                                        if (bestQuizPercent != null) {
                                            Text(
                                                text = "  •  Best $bestQuizPercent%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = LavenderGlow
                                            )
                                        }
                                    }
                                }

                                AudioControlPill(
                                    isPlaying = uiState.isMusicPlaying,
                                    isMuted = uiState.isMusicMuted,
                                    onTogglePlayPause = viewModel::toggleMusicPlayPause,
                                    onToggleMute = viewModel::toggleMusicMute
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
