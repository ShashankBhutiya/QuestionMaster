package com.shash.questionmaster.data.repository

import com.shash.questionmaster.data.SupabaseClient
import com.shash.questionmaster.data.model.Question
import com.shash.questionmaster.data.model.Report
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class QuestionRepository {

    @Serializable
    data class PaperDate(
        @SerialName("paper_date") val paperDate: String
    )

    suspend fun getAvailablePapers(exam: String, subject: String): List<String> {
        return try {
            val result = SupabaseClient.client.from("questions")
                .select(columns = Columns.list("paper_date")) {
                    filter {
                        eq("exam_name", exam)
                        eq("subject", subject)
                    }
                }.decodeList<PaperDate>()
            
            result.map { it.paperDate }.distinct().sorted()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getQuestions(exam: String, subject: String, date: String, limit: Int): List<Question> {
        return try {
            SupabaseClient.client.from("questions")
                .select {
                    filter {
                        eq("exam_name", exam)
                        eq("subject", subject)
                        eq("paper_date", date)
                    }
                    limit(limit.toLong())
                }.decodeList<Question>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun submitReport(report: Report): Boolean {
        return try {
            SupabaseClient.client.from("reports").insert(report)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getLatestAppVersion(): com.shash.questionmaster.data.model.AppVersion? {
        return try {
            SupabaseClient.client.from("app_versions")
                .select {
                    order("id", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                    limit(1)
                }.decodeSingleOrNull<com.shash.questionmaster.data.model.AppVersion>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
