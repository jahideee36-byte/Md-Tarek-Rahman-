package com.example.data.ai

import kotlinx.coroutines.delay

enum class ChatRole {
    USER,
    ASSISTANT
}

data class AiChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val isPlaceholder: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

interface AiRepository {
    val isPlaceholderMode: Boolean
    suspend fun sendMessage(
        prompt: String,
        history: List<AiChatMessage> = emptyList()
    ): Result<String>
}

object AiChatConstants {
    const val OFFICIAL_CHATGPT_URL = "https://chatgpt.com/"
}

/**
 * Placeholder implementation used while Firebase AI Logic is not enabled.
 * Always returns clearly labeled sample responses without calling any external API
 * or embedding any API keys.
 */
class PlaceholderAiRepository : AiRepository {

    override val isPlaceholderMode: Boolean = true

    override suspend fun sendMessage(
        prompt: String,
        history: List<AiChatMessage>
    ): Result<String> {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a question first."))
        }

        delay(250L)

        val lower = cleaned.lowercase()
        val sampleBody = when {
            lower.contains("routine") || lower.contains("রুটিন") || lower.contains("class 6") || lower.contains("class 10") -> {
                "Class Routine 2027 (৬ষ্ঠ – ১০ম) runs from Assembly (09:45 AM) to 7th Period (04:00 PM). Open the 'Routine 6-10' tab to filter by class or teacher and zoom the official routine sheet."
            }
            lower.contains("attendance") || lower.contains("হাজিরা") || lower.contains("present") || lower.contains("absent") -> {
                "To record attendance, open the Attendance tab, select the class and date, mark P/A/L/E, and tap Save. Students below 75% automatically appear on the Dashboard alert list."
            }
            lower.contains("grade") || lower.contains("gpa") || lower.contains("exam") ||
                lower.contains("মূল্যায়ন") || lower.contains("অর্ধ") || lower.contains("বার্ষিক") || lower.contains("result") -> {
                "For অর্ধ-বার্ষিক/বার্ষিক মূল্যায়ন, open Grades & GPA → 'অর্ধ/বার্ষিক মূল্যায়ন'. Enter Continuous (30%) and Summative (70%) marks (ICT 25+25) to view combined GPA, merit rank, promotion status, and Report Cards."
            }
            lower.contains("admission") || lower.contains("ভর্তি") -> {
                "For Online Admission (অনলাইন ভর্তি ফরম), tap 'অনলাইন ভর্তি ফরম' on the Dashboard E-Services portal, fill in student & guardian details for Class 6–10, and submit to generate a Student ID & Roll Number."
            }
            lower.contains("hotline") || lower.contains("হটলাইন") || lower.contains("999") || lower.contains("phone") || lower.contains("number") -> {
                "Emergency Hotlines: School Office (01731038694), National Emergency (999), Govt. Info (333), Child Helpline (1098), Women & Child Protection (109), Health (16263), ACC (106)."
            }
            lower.contains("bcc") || lower.contains("কম্পিউটার") || lower.contains("bangladesh") || lower.contains("website") || lower.contains("assimhs") -> {
                "Quick Portal Links are on the Dashboard: Official School Website (assimhs.edu.bd), Bangladesh National Portal (bangladesh.gov.bd), and Bangladesh Computer Council / বিসিসি (bcc.gov.bd)."
            }
            lower.contains("chatgpt") || lower.contains("ai") || lower.contains("hi") || lower.contains("hello") || lower.contains("সালাম") -> {
                "Ami Tarek Help Desk Assistant! You can ask about Class Routine, Attendance, অর্ধ-বার্ষিক/বার্ষিক মূল্যায়ন, Online Admission, or tap 'Open ChatGPT' above to launch chatgpt.com directly."
            }
            else -> {
                "I received your question: \"$cleaned\". This preview assistant can answer sample questions about Class Routine, Attendance, Grades/GPA, Online Admission, and School Hotlines—or tap 'Open ChatGPT' to ask ChatGPT directly."
            }
        }

        return Result.success("[Sample Response • Live AI requires Firebase]\n$sampleBody")
    }
}
