package com.example.data

/**
 * Editable constants for "A Little World of Memories".
 * Customize names, dates, quotes, and card messages here anytime.
 */
object WorldConfig {
    const val WORLD_TITLE = "A Little World of Memories"
    const val OPENING_QUOTE = "Some people make ordinary days unforgettable."
    const val OPENING_SUBTITLE = "Fifty letters, a quiet lake, and a small world built for genuine friendship."

    const val SENDER_REAL_NAME = "Azaan"
    const val SENDER_NICKNAME = "Azhar"
    const val SENDER_BIRTHDAY = "1st May"
    const val FRIEND_BIRTHDAY = "11th September"

    const val HIDDEN_SURPRISE_TITLE = "You Found the Drifting Lantern"
    const val HIDDEN_SURPRISE_BODY =
        "Not everyone wanders far enough across the water to notice the quietest light on the lake.\n\n" +
        "So here is the extra note I tucked away: thank you for staying my teammate long after the matches end, " +
        "for turning ordinary study evenings into good days, and for forgiving me when I sulk too long over a late reply. " +
        "Between 1st May and 11th September, across every round of Free Fire and every chapter ahead — I am genuinely glad " +
        "our paths crossed on the same team.\n\n" +
        "May your days stay peaceful, bright, and surrounded by barakah.\n— Azhar"
}

enum class LetterChapter(val index: Int, val title: String, val shortTitle: String, val rangeLabel: String) {
    FREE_FIRE(0, "Free Fire & Squad Days", "Squad", "1–10"),
    STUDY_SESSIONS(1, "Study Sessions & Focus", "Study", "11–20"),
    LATE_REPLIES(2, "Late Replies & Truces", "Truces", "21–30"),
    KINDNESS_FAITH(3, "Kindness, Faith & Calm", "Vibes", "31–40"),
    BIRTHDAYS_AHEAD(4, "Birthdays & Days Ahead", "Ahead", "41–50");

    companion object {
        fun fromIndex(i: Int): LetterChapter = entries.firstOrNull { it.index == i } ?: FREE_FIRE
    }
}

data class FriendshipLetter(
    val id: Int,
    val chapter: LetterChapter,
    val title: String,
    val topicTag: String,
    val previewLine: String,
    val body: String,
    val closingSignOff: String
)

data class QuizQuestion(
    val id: Int,
    val letterId: Int,
    val chapter: LetterChapter,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class LittleThingCard(
    val id: Int,
    val title: String,
    val tag: String,
    val detail: String
)

data class SpecialReasonCard(
    val id: Int,
    val numberLabel: String,
    val title: String,
    val note: String
)
