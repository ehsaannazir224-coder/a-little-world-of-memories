package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioEngine
import com.example.data.FriendshipCatalog
import com.example.data.FriendshipLetter
import com.example.data.LetterChapter
import com.example.data.LetterProgressEntity
import com.example.data.LittleWorldDatabase
import com.example.data.LittleWorldRepository
import com.example.data.MemoryEntryEntity
import com.example.data.QuizAttemptEntity
import com.example.data.QuizQuestion
import com.example.data.WorldProgressEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WorldDestination(val label: String) {
    WORLD("World"),
    LETTERS("Letters"),
    MEMORY_LANE("Memories"),
    QUIZ("Quiz"),
    LITTLE_THINGS("Little Things"),
    REASONS("Reasons")
}

data class ActiveQuizSession(
    val modeName: String,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val answersByQuestionId: Map<Int, Int> = emptyMap(),
    val showFeedback: Boolean = false,
    val isFinished: Boolean = false
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val score: Int get() = questions.count { q -> answersByQuestionId[q.id] == q.correctOptionIndex }
    val selectedOptionForCurrent: Int?
        get() = currentQuestion?.let { answersByQuestionId[it.id] }
}

data class UiState(
    val hasEnteredWorld: Boolean = false,
    val currentDestination: WorldDestination = WorldDestination.WORLD,
    val selectedLetterId: Int? = null,
    val selectedChapterFilter: LetterChapter? = null,
    val showBookmarkedOnly: Boolean = false,
    val isMusicPlaying: Boolean = false,
    val isMusicMuted: Boolean = false,
    val showSurpriseModal: Boolean = false,
    val activeQuiz: ActiveQuizSession? = null,
    val showScoreHistorySheet: Boolean = false,
    val envelopeOpenedOnLettersHome: Boolean = false
)

class LittleWorldViewModel(application: Application) : AndroidViewModel(application) {
    private val database = LittleWorldDatabase.getInstance(application)
    private val repository = LittleWorldRepository(database.dao())
    private val audioEngine = AmbientAudioEngine()

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val letterProgress: StateFlow<Map<Int, LetterProgressEntity>> =
        repository.letterProgress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val memories: StateFlow<List<MemoryEntryEntity>> =
        repository.memories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> =
        repository.quizAttempts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val worldProgress: StateFlow<WorldProgressEntity> =
        repository.worldProgress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorldProgressEntity())

    init {
        viewModelScope.launch {
            repository.ensureDefaultMemoryPlaceholders()
        }
    }

    fun enterWorld() {
        _uiState.update { it.copy(hasEnteredWorld = true, isMusicPlaying = true) }
        audioEngine.setMuted(_uiState.value.isMusicMuted)
        audioEngine.start()
    }

    fun toggleMusicPlayPause() {
        val nextPlaying = !_uiState.value.isMusicPlaying
        _uiState.update { it.copy(isMusicPlaying = nextPlaying) }
        if (nextPlaying) audioEngine.resume() else audioEngine.pause()
    }

    fun toggleMusicMute() {
        val nextMuted = !_uiState.value.isMusicMuted
        _uiState.update { it.copy(isMusicMuted = nextMuted) }
        audioEngine.setMuted(nextMuted)
    }

    fun onHostPause() {
        if (_uiState.value.isMusicPlaying) {
            audioEngine.pause()
        }
    }

    fun onHostResume() {
        if (_uiState.value.hasEnteredWorld && _uiState.value.isMusicPlaying) {
            audioEngine.resume()
        }
    }

    fun navigateTo(destination: WorldDestination) {
        _uiState.update {
            it.copy(
                currentDestination = destination,
                selectedLetterId = null
            )
        }
    }

    fun openLetter(letterId: Int) {
        val clamped = letterId.coerceIn(1, FriendshipCatalog.allLetters.size)
        _uiState.update {
            it.copy(
                currentDestination = WorldDestination.LETTERS,
                selectedLetterId = clamped,
                envelopeOpenedOnLettersHome = true
            )
        }
        viewModelScope.launch {
            repository.markLetterRead(clamped)
        }
    }

    fun closeLetterDetail() {
        _uiState.update { it.copy(selectedLetterId = null) }
    }

    fun setChapterFilter(chapter: LetterChapter?) {
        _uiState.update { it.copy(selectedChapterFilter = chapter) }
    }

    fun toggleBookmarkedFilter() {
        _uiState.update { it.copy(showBookmarkedOnly = !it.showBookmarkedOnly) }
    }

    fun toggleLetterBookmark(letterId: Int) {
        viewModelScope.launch {
            repository.toggleBookmark(letterId)
        }
    }

    fun toggleHeroEnvelope() {
        _uiState.update { it.copy(envelopeOpenedOnLettersHome = !it.envelopeOpenedOnLettersHome) }
        if (_uiState.value.envelopeOpenedOnLettersHome) {
            viewModelScope.launch { repository.markLetterRead(1) }
        }
    }

    fun revealReason(reasonId: Int) {
        viewModelScope.launch {
            repository.markReasonRevealed(reasonId, worldProgress.value)
        }
    }

    fun triggerSurpriseDiscovery() {
        _uiState.update { it.copy(showSurpriseModal = true) }
        viewModelScope.launch {
            repository.markSurpriseDiscovered(worldProgress.value.revealedReasonsCsv)
        }
    }

    fun dismissSurpriseModal() {
        _uiState.update { it.copy(showSurpriseModal = false) }
    }

    fun addMemorySlot() {
        viewModelScope.launch {
            val nextOrder = (memories.value.maxOfOrNull { it.slotOrder } ?: -1) + 1
            repository.addMemorySlot(nextOrder)
        }
    }

    fun saveMemory(entry: MemoryEntryEntity) {
        viewModelScope.launch {
            repository.saveMemory(entry)
        }
    }

    fun deleteMemory(id: Int) {
        viewModelScope.launch {
            repository.deleteMemory(id)
        }
    }

    // Quiz actions
    fun startFullQuiz(shuffled: Boolean = false) {
        val list = if (shuffled) FriendshipCatalog.allQuizQuestions.shuffled() else FriendshipCatalog.allQuizQuestions
        _uiState.update {
            it.copy(
                currentDestination = WorldDestination.QUIZ,
                activeQuiz = ActiveQuizSession(
                    modeName = if (shuffled) "Full 50-Letter Quiz (Shuffled)" else "Full 50-Letter Quiz",
                    questions = list
                )
            )
        }
    }

    fun startQuickTenQuiz() {
        _uiState.update {
            it.copy(
                currentDestination = WorldDestination.QUIZ,
                activeQuiz = ActiveQuizSession(
                    modeName = "Quick 10 Challenge",
                    questions = FriendshipCatalog.getQuickTenQuestions()
                )
            )
        }
    }

    fun startChapterQuiz(chapter: LetterChapter) {
        _uiState.update {
            it.copy(
                currentDestination = WorldDestination.QUIZ,
                activeQuiz = ActiveQuizSession(
                    modeName = "${chapter.shortTitle} Quiz (${chapter.rangeLabel})",
                    questions = FriendshipCatalog.getQuestionsForChapter(chapter)
                )
            )
        }
    }

    fun selectQuizAnswer(optionIndex: Int) {
        val session = _uiState.value.activeQuiz ?: return
        val q = session.currentQuestion ?: return
        if (session.showFeedback) return
        val updatedAnswers = session.answersByQuestionId.toMutableMap().apply {
            put(q.id, optionIndex)
        }
        _uiState.update {
            it.copy(
                activeQuiz = session.copy(
                    answersByQuestionId = updatedAnswers,
                    showFeedback = true
                )
            )
        }
    }

    fun advanceQuizQuestion() {
        val session = _uiState.value.activeQuiz ?: return
        if (session.currentIndex + 1 < session.questions.size) {
            _uiState.update {
                it.copy(
                    activeQuiz = session.copy(
                        currentIndex = session.currentIndex + 1,
                        showFeedback = false
                    )
                )
            }
        } else {
            val finishedSession = session.copy(isFinished = true, showFeedback = false)
            _uiState.update { it.copy(activeQuiz = finishedSession) }
            viewModelScope.launch {
                val summaryCsv = finishedSession.questions.joinToString(",") { q ->
                    val chosen = finishedSession.answersByQuestionId[q.id] ?: -1
                    "${q.id}:$chosen"
                }
                repository.saveQuizAttempt(
                    modeName = finishedSession.modeName,
                    score = finishedSession.score,
                    totalQuestions = finishedSession.questions.size,
                    summaryCsv = summaryCsv
                )
            }
        }
    }

    fun exitActiveQuiz() {
        _uiState.update { it.copy(activeQuiz = null) }
    }

    fun toggleScoreHistorySheet(show: Boolean) {
        _uiState.update { it.copy(showScoreHistorySheet = show) }
    }

    fun getFilteredLetters(): List<FriendshipLetter> {
        val state = _uiState.value
        val prog = letterProgress.value
        return FriendshipCatalog.allLetters.filter { letter ->
            val matchesChapter = state.selectedChapterFilter == null || letter.chapter == state.selectedChapterFilter
            val matchesBookmark = !state.showBookmarkedOnly || (prog[letter.id]?.isBookmarked == true)
            matchesChapter && matchesBookmark
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
