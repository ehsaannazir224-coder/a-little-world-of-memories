package com.example.data

object FriendshipCatalog {
    val allLetters: List<FriendshipLetter> = lettersPart1 + lettersPart2 + lettersPart3

    val allQuizQuestions: List<QuizQuestion> = quizQuestionsPart1 + quizQuestionsPart2

    val littleThingsCards: List<LittleThingCard> = listOf(
        LittleThingCard(1, "Lobby Coin Flip", "Free Fire", "Two random teammates queued the exact same second—and somehow unlocked an entire friendship."),
        LittleThingCard(2, "The Calm Voice Effect", "Comms", "Even when the final zone shrinks to the size of a living room, your tone stops me from panicking."),
        LittleThingCard(3, "Unreliable Timers", "Study Life", "Our '5-minute study breaks' deserve a formal investigation from time-travel scientists."),
        LittleThingCard(4, "The Sulk Disclaimer", "Honest Fact", "Yes, Azhar still owes everyone a chuckle over how dramatic his late-reply silent mode gets."),
        LittleThingCard(5, "May & September", "Calendar", "1st May brings the warm start of summer; 11th September brings the calmest teammate on the squad."),
        LittleThingCard(6, "Shared Medkits", "Loyalty", "You drop extra healing items before anyone even asks—pure team-first habit."),
        LittleThingCard(7, "Zero Pretending", "Comfort", "Neither of us has to sound polished or impressively smart just to start a conversation."),
        LittleThingCard(8, "The Nickname", "Signature", "Azaan is on every form; Azhar sounds uniquely like our corner of the world."),
        LittleThingCard(9, "12-Damage Comedy", "Humor", "Bad rounds somehow turn into better stories than effortless clean sweeps."),
        LittleThingCard(10, "Quiet Respect", "Heritage", "Mutual respect for faith, values, and peace makes this bond feel genuinely grounded."),
        LittleThingCard(11, "Parallel Focus", "Study", "Knowing someone else is turning tough textbook pages makes the desk twice as bearable."),
        LittleThingCard(12, "Always Repairing", "Growth", "Silly arguments pass because neither of us values ego more than honest company.")
    )

    val specialReasonCards: List<SpecialReasonCard> = listOf(
        SpecialReasonCard(1, "01", "Unforced Kindness", "You stay gentle in small everyday moments when nobody is keeping score or applauding."),
        SpecialReasonCard(2, "02", "Easy Comfort", "Talking to you never feels tense, rehearsed, or draining—just calm and real."),
        SpecialReasonCard(3, "03", "Real Teamwork", "Whether inside Free Fire or across heavy study chapters, you actually show up for your teammate."),
        SpecialReasonCard(4, "04", "Patient Grace", "You stay honest when I'm stubborn over late replies, helping me become a fairer friend."),
        SpecialReasonCard(5, "05", "Sharp Curiosity", "You care about actually understanding things instead of rushing past them for appearances."),
        SpecialReasonCard(6, "06", "Natural Respect", "You honor who I am, my community, and my beliefs with quiet maturity and warmth."),
        SpecialReasonCard(7, "07", "Grounded Humor", "You turn embarrassing drops, tough drafts, and plain Tuesdays into laughter worth keeping."),
        SpecialReasonCard(8, "08", "Honest Voice", "When advice is needed, you speak plainly without ever talking down or hurting feelings."),
        SpecialReasonCard(9, "09", "Zero Scorekeeping", "You don't treat friendship like a petty contest of reply clocks or kill counts."),
        SpecialReasonCard(10, "10", "Unexpected Blessing", "Out of thousands of ordinary days, meeting a friend like you turned luck into something lasting.")
    )

    fun getLetter(id: Int): FriendshipLetter =
        allLetters.firstOrNull { it.id == id } ?: allLetters.first()

    fun getQuestionsForChapter(chapter: LetterChapter): List<QuizQuestion> =
        allQuizQuestions.filter { it.chapter == chapter }

    fun getQuickTenQuestions(): List<QuizQuestion> =
        allQuizQuestions.shuffled().take(10)
}
