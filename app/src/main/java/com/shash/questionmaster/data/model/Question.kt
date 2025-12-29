package com.shash.questionmaster.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class QuestionType {
    @SerialName("MCQ") MCQ,
    @SerialName("NUMERICAL") NUMERICAL
}

@Serializable
data class Question(
    @SerialName("id") val id: Long = 0, // Assuming an ID field exists
    @SerialName("subject") val subject: String,
    @SerialName("exam_name") val examName: String,
    @SerialName("paper_date") val paperDate: String,
    @SerialName("paper_code") val paperCode: String? = null,
    @SerialName("type") val type: QuestionType, // MCQ or NUMERICAL
    @SerialName("question") val question: String,
    @SerialName("options") val options: List<String>? = null, // List of option texts
    @SerialName("correct_option") val correctOption: String? = null, // e.g., "Option 1" or the text itself? Assuming text or index matching. Let's assume text for now.
    @SerialName("correct_answer") val correctAnswer: Double? = null,
    @SerialName("solution_text") val solutionText: String? = null,
    @SerialName("question_image") val questionImage: String? = null,
    @SerialName("option_image") val optionImage: String? = null, // URL to image showing options if they are visual
    @SerialName("explanation_image") val explanationImage: String? = null
)
