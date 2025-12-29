package com.shash.questionmaster.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Report(
    @SerialName("question_id") val questionId: Long,
    @SerialName("issue_type") val issueType: String,
    @SerialName("description") val description: String,
    @SerialName("user_id") val userId: String? = null // Optional if auth is not fully set up yet
)
