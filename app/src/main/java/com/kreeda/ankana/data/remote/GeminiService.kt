package com.kreeda.ankana.data.remote

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import com.kreeda.ankana.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor() {

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig {
            temperature = 0.8f
            maxOutputTokens = 256
        }
    )

    suspend fun generateMatchDescription(
        team1: String,
        team2: String,
        sport: String,
        date: String,
        time: String
    ): String = try {
        val prompt = """
            Generate an exciting and short sports match announcement (2-3 sentences) for a rural village match.
            Sport: $sport
            Team 1: $team1
            Team 2: $team2
            Date: $date at $time
            
            Make it enthusiastic and suitable for a village community. Keep it under 60 words.
            Write in simple English that rural users can understand.
        """.trimIndent()
        model.generateContent(prompt).text ?: defaultMatchDescription(team1, team2, sport)
    } catch (e: Exception) {
        defaultMatchDescription(team1, team2, sport)
    }

    suspend fun suggestOptimalSlot(
        teamName: String,
        sport: String,
        recentBookingHours: List<Int>
    ): String = try {
        val hoursStr = if (recentBookingHours.isEmpty()) "no recent bookings"
                       else recentBookingHours.joinToString(", ") { "${it}:00" }
        val prompt = """
            Based on recent activity, suggest the best time slot for a village sports team to book a ground.
            Team: $teamName | Sport: $sport | Recent booking hours: $hoursStr
            
            Suggest 2-3 optimal time slots with brief reasoning. Keep it practical and short (under 50 words).
        """.trimIndent()
        model.generateContent(prompt).text ?: "Morning slots (6-9 AM) or Evening slots (5-8 PM) are typically best."
    } catch (e: Exception) {
        "Morning slots (6-9 AM) or Evening slots (5-8 PM) are typically best for outdoor sports."
    }

    suspend fun generateMotivationalMessage(teamName: String, sport: String): String = try {
        val prompt = """
            Write a short motivational message (1-2 sentences) for a rural village sports team about to play.
            Team: $teamName | Sport: $sport
            Make it energetic, positive, and suitable for a village community setting. Under 30 words.
        """.trimIndent()
        model.generateContent(prompt).text ?: "Champions are made in practice! Give your best today, $teamName! 🏆"
    } catch (e: Exception) {
        "Play with heart, play with spirit! Go $teamName! 🌟"
    }

    suspend fun generateAnnouncement(
        teamName: String,
        sport: String,
        date: String,
        venue: String
    ): String = try {
        val prompt = """
            Write a village community sports announcement (2 sentences max).
            Team: $teamName | Sport: $sport | Date: $date | Venue: $venue
            Keep it simple and festive. Under 40 words.
        """.trimIndent()
        model.generateContent(prompt).text ?: "$teamName is playing $sport at $venue on $date. Come and cheer for your team!"
    } catch (e: Exception) {
        "$teamName is scheduled to play $sport on $date. All villagers are welcome to watch!"
    }

    private fun defaultMatchDescription(team1: String, team2: String, sport: String) =
        "🏆 Exciting $sport match between $team1 and $team2! Two village teams ready to battle it out on the ground. May the best team win!"
}
