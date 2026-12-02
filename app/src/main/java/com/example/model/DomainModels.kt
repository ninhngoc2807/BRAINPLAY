package com.example.model

enum class Subject(val code: String) {
    MATH("MATH"),
    ENGLISH("ENGLISH"),
    SCIENCE("SCIENCE"),
    LOGIC("LOGIC");

    companion object {
        fun fromCode(code: String): Subject = entries.firstOrNull { it.code == code } ?: MATH
    }
}

enum class Difficulty(val code: String) {
    EASY("EASY"),
    MEDIUM("MEDIUM"),
    HARD("HARD");

    companion object {
        fun fromCode(code: String): Difficulty = entries.firstOrNull { it.code == code } ?: EASY
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK"),
    AMOLED("AMOLED");

    companion object {
        fun fromCode(code: String): ThemeMode = entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class AccentTheme(val code: String) {
    EMERALD("EMERALD"),
    OCEAN("OCEAN"),
    BERRY("BERRY"),
    AMBER("AMBER"),
    CYBER("CYBER"),
    PASTEL("PASTEL");

    companion object {
        fun fromCode(code: String): AccentTheme = entries.firstOrNull { it.code == code } ?: EMERALD
    }
}

enum class PetMoodState(val code: String) {
    HAPPY("HAPPY"),
    EXCITED("EXCITED"),
    HUNGRY("HUNGRY"),
    SLEEPY("SLEEPY"),
    TRAINING("TRAINING");

    companion object {
        fun fromCode(code: String): PetMoodState = entries.firstOrNull { it.code == code } ?: HAPPY
    }
}

enum class AiPersonality(val code: String) {
    ENCOURAGING("ENCOURAGING"),
    SERIOUS("SERIOUS"),
    GENZ("GENZ");

    companion object {
        fun fromCode(code: String): AiPersonality = entries.firstOrNull { it.code == code } ?: ENCOURAGING
    }
}

enum class AppLanguage(val code: String) {
    VI("VI"),
    EN("EN");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: VI
    }
}

enum class QuestType(val code: String) {
    DAILY("DAILY"),
    WEEKLY("WEEKLY");

    companion object {
        fun fromCode(code: String): QuestType = entries.firstOrNull { it.code == code } ?: DAILY
    }
}

enum class AppTab(val route: String) {
    HOME("home"),
    LEARN("learn"),
    GAMES("games"),
    PET("pet"),
    SETTINGS("settings")
}

enum class LearnMode {
    STAGE_QUIZ,
    FLASHCARDS,
    MISTAKES,
    MOCK_EXAM,
    SCHEDULE,
    FOCUS_TIMER
}

enum class MiniGameKind {
    HUB,
    MATH_BLITZ,
    WORD_SPRINT,
    LOGIC_LAB,
    MATCH_PAIRS,
    WORD_BUILDER,
    BOSS_BATTLE,
    FRIEND_CHALLENGE
}

enum class AmbientFocusMode {
    OFF,
    RAIN,
    OCEAN,
    WHITE_NOISE
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.VI,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentTheme: AccentTheme = AccentTheme.EMERALD,
    val reduceMotion: Boolean = false,
    val soundEnabled: Boolean = true,
    val selectedGrade: Int = 8,
    val adminPinHash: String = "",
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "19:30",
    val fontScale: Float = 1.0f,
    val cardCornerDp: Int = 24,
    val glassAlpha: Float = 0.68f,
    val dailyGoalMinutes: Int = 30,
    val aiPersonality: AiPersonality = AiPersonality.ENCOURAGING,
    val curriculumOnlyMode: Boolean = true,
    val ttsSpeed: Float = 1.0f
)

data class FormulaReferenceItem(
    val subject: Subject,
    val titleVi: String,
    val titleEn: String,
    val formula: String,
    val noteVi: String,
    val noteEn: String
)

data class WeakTopicStat(
    val subject: Subject,
    val topic: String,
    val mistakeCount: Int,
    val unresolvedCount: Int,
    val dueCount: Int
)

data class SubjectMasteryStat(
    val subject: Subject,
    val totalQuestions: Int,
    val unresolvedMistakes: Int,
    val masteredFlashcards: Int,
    val totalFlashcards: Int,
    val masteryPercent: Int
)

data class GlobalSearchResult(
    val id: Long,
    val kind: SearchResultKind,
    val title: String,
    val subtitle: String,
    val subject: Subject
)

enum class SearchResultKind {
    QUESTION,
    FLASHCARD,
    MISTAKE
}

sealed interface UiDataState<out T> {
    data object Loading : UiDataState<Nothing>
    data class Success<T>(val data: T) : UiDataState<T>
    data class Error(val message: String) : UiDataState<Nothing>
}
