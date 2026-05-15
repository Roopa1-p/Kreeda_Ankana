package com.kreeda.ankana.domain.usecase.ai

import com.kreeda.ankana.data.remote.GeminiService
import javax.inject.Inject

class GenerateMatchDescriptionUseCase @Inject constructor(
    private val geminiService: GeminiService
) {
    suspend operator fun invoke(
        team1: String,
        team2: String,
        sport: String,
        date: String,
        time: String
    ): String = geminiService.generateMatchDescription(team1, team2, sport, date, time)
}

class GetSlotSuggestionsUseCase @Inject constructor(
    private val geminiService: GeminiService
) {
    suspend operator fun invoke(
        teamName: String,
        sport: String,
        recentBookingHours: List<Int>
    ): String = geminiService.suggestOptimalSlot(teamName, sport, recentBookingHours)
}

class GenerateMotivationalMessageUseCase @Inject constructor(
    private val geminiService: GeminiService
) {
    suspend operator fun invoke(teamName: String, sport: String): String =
        geminiService.generateMotivationalMessage(teamName, sport)
}
