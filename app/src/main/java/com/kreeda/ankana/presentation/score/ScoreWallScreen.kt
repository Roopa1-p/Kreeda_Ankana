package com.kreeda.ankana.presentation.score

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreeda.ankana.domain.model.MatchResult
import com.kreeda.ankana.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreWallScreen(
    onNavigateBack: () -> Unit,
    viewModel: ScoreWallViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.successMessage, uiState.error) {
        if (uiState.successMessage != null || uiState.error != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearMessages()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("🏆 Score Wall", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface)
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Green500)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // My Team Stats
                    item {
                        uiState.myTeam?.let { team ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(Green900, Blue900)), RoundedCornerShape(16.dp))
                                    .padding(16.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(team.name, style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold, color = TextPrimary))
                                            Text("My Team", style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("${team.wins}", style = MaterialTheme.typography.headlineLarge.copy(
                                                color = SuccessGreen, fontWeight = FontWeight.ExtraBold))
                                            Text("W", style = MaterialTheme.typography.bodySmall.copy(color = SuccessGreen))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("${team.losses}", style = MaterialTheme.typography.headlineLarge.copy(
                                                color = ErrorRed, fontWeight = FontWeight.ExtraBold))
                                            Text("L", style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("${team.matchesPlayed}", style = MaterialTheme.typography.headlineLarge.copy(
                                                color = InfoBlue, fontWeight = FontWeight.ExtraBold))
                                            Text("P", style = MaterialTheme.typography.bodySmall.copy(color = InfoBlue))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Success/Error messages
                    item {
                        uiState.successMessage?.let {
                            Card(colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()) {
                                Text(it, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium.copy(color = SuccessGreen))
                            }
                        }
                        uiState.error?.let {
                            Card(colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()) {
                                Text(it, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium.copy(color = ErrorRed))
                            }
                        }
                    }

                    // Pending Confirmations
                    if (uiState.pendingMatches.isNotEmpty()) {
                        item {
                            Text("Waiting for Confirmation", style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold, color = WarningAmber))
                        }
                        items(uiState.pendingMatches) { match ->
                            val canConfirm = match.postedByUid != uiState.myTeam?.uid
                            PendingScoreCard(match = match, canConfirm = canConfirm, 
                                onConfirm = { viewModel.confirmScore(match.id) })
                        }
                    }

                    if (uiState.matches.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🏅", fontSize = 64.sp)
                                    Text("No matches yet!", style = MaterialTheme.typography.titleMedium.copy(color = TextSecondary))
                                    Text("Complete a challenge to see scores here", style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
                                }
                            }
                        }
                    } else {
                        item {
                            Text("Recent Matches",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                        }
                        items(uiState.matches, key = { it.id }) { match ->
                            ScoreCard(match = match, myTeamId = uiState.myTeam?.id ?: "")
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun PendingScoreCard(match: MatchResult, canConfirm: Boolean, onConfirm: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(match.sport.toSportEmoji(), fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (canConfirm) "Verify Result" else "Waiting for Opponent", 
                    style = MaterialTheme.typography.labelMedium.copy(color = WarningAmber, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.weight(1f))
                Text(match.date, style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Text(match.team1Name, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary))
                Text("${match.score1} — ${match.score2}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = TextPrimary))
                Text(match.team2Name, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary))
            }
            if (canConfirm) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth(), 
                    colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                    shape = RoundedCornerShape(8.dp)) {
                    Text("Confirm Score ✅", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Waiting for opponent team to confirm this score.", 
                    style = MaterialTheme.typography.bodySmall.copy(color = TextHint, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun ScoreCard(match: MatchResult, myTeamId: String) {
    val isMyTeamWinner = match.winnerId == myTeamId
    val isInvolved = match.team1Id == myTeamId || match.team2Id == myTeamId

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(match.sport.toSportEmoji(), fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(match.sport, style = MaterialTheme.typography.labelMedium.copy(color = TextHint))
                Spacer(modifier = Modifier.weight(1f))
                Text(match.date, style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(match.team1Name, style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold, color = if (match.winnerId == match.team1Id) SuccessGreen else TextSecondary,
                        textAlign = TextAlign.Center))
                    if (match.winnerId == match.team1Id) Text("🏆 Winner",
                        style = MaterialTheme.typography.bodySmall.copy(color = Gold500))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${match.score1} — ${match.score2}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = TextPrimary))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(match.team2Name, style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold, color = if (match.winnerId == match.team2Id) SuccessGreen else TextSecondary,
                        textAlign = TextAlign.Center))
                    if (match.winnerId == match.team2Id) Text("🏆 Winner",
                        style = MaterialTheme.typography.bodySmall.copy(color = Gold500))
                }
            }
            if (match.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(match.description, style = MaterialTheme.typography.bodySmall.copy(color = TextHint),
                    maxLines = 2)
            }
        }
    }
}

private fun String.toSportEmoji() = when (this) {
    "Cricket" -> "🏏"; "Football" -> "⚽"; "Kabaddi" -> "🤼"
    "Volleyball" -> "🏐"; "Kho-Kho" -> "🏃"; "Basketball" -> "🏀"
    "Badminton" -> "🏸"; "Hockey" -> "🏑"; else -> "🎯"
}
