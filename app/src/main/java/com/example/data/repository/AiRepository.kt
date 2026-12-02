package com.example.data.repository

import com.example.data.local.QuestionEntity
import com.example.model.AppLanguage
import com.example.model.Difficulty
import com.example.model.Subject
import kotlinx.coroutines.delay

data class AiInsightResponse(
    val title: String,
    val body: String,
    val isPlaceholder: Boolean = true
)

data class AiQuestionDraft(
    val topic: String,
    val promptVi: String,
    val promptEn: String,
    val optionsVi: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationVi: String,
    val explanationEn: String,
    val formulaHintVi: String,
    val formulaHintEn: String,
    val isPlaceholder: Boolean = true
)

/**
 * Clean abstraction for AI Tutor & Content Generation.
 * Currently backed by PlaceholderAiRepository because Firebase AI Logic setup was declined.
 * Connect FirebaseAiRepository here once Firebase AI Logic is enabled in AI Studio.
 */
interface AiRepository {
    val isPlaceholderMode: Boolean

    suspend fun explainMistake(
        question: QuestionEntity,
        selectedIndex: Int,
        language: AppLanguage
    ): AiInsightResponse

    suspend fun generateWeaknessPlan(
        weakSubject: Subject,
        weakTopic: String,
        mistakeCount: Int,
        language: AppLanguage
    ): AiInsightResponse

    suspend fun draftSampleQuestion(
        gradeLevel: Int,
        subject: Subject,
        difficulty: Difficulty,
        language: AppLanguage
    ): AiQuestionDraft
}

class PlaceholderAiRepository : AiRepository {
    override val isPlaceholderMode: Boolean = true

    override suspend fun explainMistake(
        question: QuestionEntity,
        selectedIndex: Int,
        language: AppLanguage
    ): AiInsightResponse {
        delay(250)
        return if (language == AppLanguage.VI) {
            val chosen = question.optionsVi().getOrNull(selectedIndex) ?: "Chưa chọn"
            val correct = question.optionsVi().getOrNull(question.correctIndex) ?: ""
            AiInsightResponse(
                title = "Phân tích lỗi sai (Mẫu ngoại tuyến)",
                body = buildString {
                    appendLine("• Chủ đề: ${question.topic} (Lớp ${question.gradeLevel})")
                    appendLine("• Bạn đã chọn: \"$chosen\"")
                    appendLine("• Đáp án đúng: \"$correct\"")
                    appendLine("• Điểm cần nhớ: ${question.formulaHintVi}")
                    appendLine("• Hướng dẫn từng bước: ${question.explanationVi}")
                    append("• Mẹo ghi nhớ: Hãy làm lại câu này trong Sổ tay lỗi sai sau 24 giờ để củng cố trí nhớ dài hạn.")
                },
                isPlaceholder = true
            )
        } else {
            val chosen = question.optionsEn().getOrNull(selectedIndex) ?: "Not selected"
            val correct = question.optionsEn().getOrNull(question.correctIndex) ?: ""
            AiInsightResponse(
                title = "Mistake Breakdown (Offline Sample)",
                body = buildString {
                    appendLine("• Topic: ${question.topic} (Grade ${question.gradeLevel})")
                    appendLine("• Your choice: \"$chosen\"")
                    appendLine("• Correct answer: \"$correct\"")
                    appendLine("• Key formula: ${question.formulaHintEn}")
                    appendLine("• Step-by-step: ${question.explanationEn}")
                    append("• Study tip: Re-drill this card in your Mistake Notebook in 24h for long-term retention.")
                },
                isPlaceholder = true
            )
        }
    }

    override suspend fun generateWeaknessPlan(
        weakSubject: Subject,
        weakTopic: String,
        mistakeCount: Int,
        language: AppLanguage
    ): AiInsightResponse {
        delay(250)
        return if (language == AppLanguage.VI) {
            AiInsightResponse(
                title = "Lộ trình vá lỗ hổng (Mẫu ngoại tuyến)",
                body = buildString {
                    appendLine("Phát hiện $mistakeCount lỗi ở dạng bài \"$weakTopic\":")
                    appendLine("1. Đọc lại công thức cốt lõi trong thẻ Flashcard trước khi làm bài mới.")
                    appendLine("2. Mở Sổ tay lỗi sai và hoàn thành 1 lượt ôn tập không nhìn gợi ý.")
                    append("3. Thử sức 1 ván Mini-game 60 giây để tăng tốc độ phản xạ.")
                },
                isPlaceholder = true
            )
        } else {
            AiInsightResponse(
                title = "Targeted Study Plan (Offline Sample)",
                body = buildString {
                    appendLine("Detected $mistakeCount mistakes in \"$weakTopic\" (${weakSubject.code}):")
                    appendLine("1. Flip the core concept Flashcards before attempting new stages.")
                    appendLine("2. Drill due items in your Mistake Notebook without hints.")
                    append("3. Play one 60-second Mini-game round to sharpen recall speed.")
                },
                isPlaceholder = true
            )
        }
    }

    override suspend fun draftSampleQuestion(
        gradeLevel: Int,
        subject: Subject,
        difficulty: Difficulty,
        language: AppLanguage
    ): AiQuestionDraft {
        delay(200)
        return when (subject) {
            Subject.MATH -> AiQuestionDraft(
                topic = "Biểu thức đại số (Mẫu)",
                promptVi = "Cho x = 3, giá trị của biểu thức 2x² - 4x + 1 là bao nhiêu?",
                promptEn = "If x = 3, what is the value of 2x² - 4x + 1?",
                optionsVi = listOf("5", "7", "9", "11"),
                optionsEn = listOf("5", "7", "9", "11"),
                correctIndex = 1,
                explanationVi = "Thay x = 3: 2·(3²) - 4·3 + 1 = 18 - 12 + 1 = 7.",
                explanationEn = "Substitute x = 3: 2(9) - 12 + 1 = 7.",
                formulaHintVi = "Thực hiện lũy thừa trước, nhân chia rồi cộng trừ",
                formulaHintEn = "Apply order of operations: exponents -> multiply -> add/subtract"
            )
            Subject.ENGLISH -> AiQuestionDraft(
                topic = "Grammar Practice (Sample)",
                promptVi = "Chọn đáp án đúng: 'By the time we arrived, the class ____.'",
                promptEn = "Choose the best option: 'By the time we arrived, the class ____.'",
                optionsVi = listOf("starts", "had started", "is starting", "will start"),
                optionsEn = listOf("starts", "had started", "is starting", "will start"),
                correctIndex = 1,
                explanationVi = "Hành động xảy ra trước một mốc quá khứ dùng Quá khứ hoàn thành (had + V3).",
                explanationEn = "An action completed before a past event uses Past Perfect (had + V3).",
                formulaHintVi = "By the time + Past Simple, S + had + V3",
                formulaHintEn = "By the time + Past Simple, S + had + V3"
            )
            Subject.SCIENCE -> AiQuestionDraft(
                topic = "Vật lý cơ bản (Mẫu)",
                promptVi = "Đơn vị chuẩn đo công cơ học trong hệ SI là gì?",
                promptEn = "What is the standard SI unit for mechanical work?",
                optionsVi = listOf("Newton (N)", "Watt (W)", "Joule (J)", "Pascal (Pa)"),
                optionsEn = listOf("Newton (N)", "Watt (W)", "Joule (J)", "Pascal (Pa)"),
                correctIndex = 2,
                explanationVi = "Công cơ học A = F · s có đơn vị chuẩn SI là Jun (Joule, ký hiệu J).",
                explanationEn = "Mechanical work W = F · d is measured in Joules (J).",
                formulaHintVi = "A = F · s (1 J = 1 N·m)",
                formulaHintEn = "W = F · d (1 J = 1 N·m)"
            )
            Subject.LOGIC -> AiQuestionDraft(
                topic = "Quy luật số (Mẫu)",
                promptVi = "Tìm số còn thiếu: 3, 9, 27, 81, ___",
                promptEn = "Find the missing term: 3, 9, 27, 81, ___",
                optionsVi = listOf("162", "243", "324", "108"),
                optionsEn = listOf("162", "243", "324", "108"),
                correctIndex = 1,
                explanationVi = "Cấp số nhân với công bội 3: 81 × 3 = 243.",
                explanationEn = "Geometric progression multiplying by 3 each step: 81 × 3 = 243.",
                formulaHintVi = "aₙ = 3ⁿ",
                formulaHintEn = "aₙ = 3ⁿ"
            )
        }
    }
}
