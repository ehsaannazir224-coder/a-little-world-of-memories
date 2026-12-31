package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LittleWorldRepository(private val dao: LittleWorldDao) {
    val letterProgress: Flow<Map<Int, LetterProgressEntity>> =
        dao.observeLetterProgress().map { list -> list.associateBy { it.letterId } }

    val memories: Flow<List<MemoryEntryEntity>> = dao.observeMemories()

    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()

    val worldProgress: Flow<WorldProgressEntity> =
        dao.observeWorldProgress().map { it ?: WorldProgressEntity() }

    /**
     * Seeds 5 empty editable placeholder timeline slots on first launch.
     * No invented memories or dates are created.
     */
    suspend fun ensureDefaultMemoryPlaceholders() {
        if (dao.countMemories() == 0) {
            repeat(5) { idx ->
                dao.insertMemory(
                    MemoryEntryEntity(
                        dateLabel = "",
                        title = "",
                        description = "",
                        slotOrder = idx
                    )
                )
            }
        }
    }

    suspend fun markLetterRead(letterId: Int) {
        val current = dao.getLetterProgress(letterId)
        dao.upsertLetterProgress(
            LetterProgressEntity(
                letterId = letterId,
                isRead = true,
                isBookmarked = current?.isBookmarked ?: false
            )
        )
    }

    suspend fun toggleBookmark(letterId: Int) {
        val current = dao.getLetterProgress(letterId)
        dao.upsertLetterProgress(
            LetterProgressEntity(
                letterId = letterId,
                isRead = current?.isRead ?: false,
                isBookmarked = !(current?.isBookmarked ?: false)
            )
        )
    }

    suspend fun addMemorySlot(order: Int) {
        dao.insertMemory(
            MemoryEntryEntity(
                dateLabel = "",
                title = "",
                description = "",
                slotOrder = order
            )
        )
    }

    suspend fun saveMemory(entry: MemoryEntryEntity) {
        dao.updateMemory(entry.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteMemory(id: Int) {
        dao.deleteMemoryById(id)
    }

    suspend fun saveQuizAttempt(
        modeName: String,
        score: Int,
        totalQuestions: Int,
        summaryCsv: String
    ) {
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                modeName = modeName,
                score = score,
                totalQuestions = totalQuestions,
                summaryCsv = summaryCsv
            )
        )
    }

    suspend fun markSurpriseDiscovered(currentCsv: String) {
        dao.upsertWorldProgress(
            WorldProgressEntity(
                id = 1,
                surpriseDiscovered = true,
                revealedReasonsCsv = currentCsv
            )
        )
    }

    suspend fun markReasonRevealed(reasonId: Int, currentProgress: WorldProgressEntity) {
        val ids = currentProgress.revealedReasonsCsv
            .split(",")
            .mapNotNull { it.toIntOrNull() }
            .toMutableSet()
        ids.add(reasonId)
        dao.upsertWorldProgress(
            currentProgress.copy(
                id = 1,
                revealedReasonsCsv = ids.sorted().joinToString(",")
            )
        )
    }
}
