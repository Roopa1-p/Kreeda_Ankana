package com.kreeda.ankana.presentation.match

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreeda.ankana.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailsScreen(
    challengeId: String,
    onNavigateBack: () -> Unit,
    viewModel: MatchDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(challengeId) { viewModel.loadChallenge(challengeId) }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Match Details", fontWeight = FontWeight.Bold, color = TextPrimary) },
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
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                    val challenge = uiState.challenge

                    // VS Banner
                    challenge?.let {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(Green900, Blue900)), RoundedCornerShape(20.dp))
                                    .padding(20.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text(it.sport.toSportEmoji(), fontSize = 48.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(it.challengerTeamName, style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold, color = Green300, textAlign = TextAlign.Center))
                                            Text("Challenger", style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
                                        }
                                        Text("VS", style = MaterialTheme.typography.headlineLarge.copy(
                                            fontWeight = FontWeight.ExtraBold, color = Gold500))
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(if (it.challengeeTeamName.isBlank()) "Open" else it.challengeeTeamName,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold, color = Blue300, textAlign = TextAlign.Center))
                                            Text("Challenger", style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                        Text("📅 ${it.proposedDate}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                        Text("⏰ ${it.proposedTime}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // AI Description
                        uiState.aiDescription?.let { desc ->
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkCard)) {
                                Row(modifier = Modifier.padding(12.dp)) {
                                    Text("🤖", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("AI Match Preview", style = MaterialTheme.typography.labelMedium.copy(color = Gold500, fontWeight = FontWeight.Bold))
                                        Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Score entry (if captain of either team)
                        val isCaptain = challenge.challengerUid == uiState.myTeam?.uid || 
                                       challenge.challengeeUid == uiState.myTeam?.uid
                        
                        if (it.status == "ACCEPTED" && isCaptain) {
                            Text("Enter Match Result", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = uiState.score1, onValueChange = viewModel::updateScore1,
                                    label = { Text(it.challengerTeamName.take(10)) },
                                    modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary)
                                )
                                Text(":", modifier = Modifier.align(Alignment.CenterVertically),
                                    style = MaterialTheme.typography.headlineLarge.copy(color = Gold500, fontWeight = FontWeight.Bold))
                                OutlinedTextField(
                                    value = uiState.score2, onValueChange = viewModel::updateScore2,
                                    label = { Text(if (it.challengeeTeamName.isBlank()) "Opponent" else it.challengeeTeamName.take(10)) },
                                    modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { viewModel.submitScore() }, modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Green700),
                                enabled = uiState.score1.isNotBlank() && uiState.score2.isNotBlank() && !uiState.isSubmitting) {
                                if (uiState.isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                                else Text("🏆 Submit Result", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Status badge
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Status: ", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            Surface(shape = RoundedCornerShape(20.dp), color = statusColor(it.status).copy(alpha = 0.2f)) {
                                Text(it.status, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(color = statusColor(it.status), fontWeight = FontWeight.Bold))
                            }
                        }
                    }

                    uiState.successMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.2f)), modifier = Modifier.fillMaxWidth()) {
                            Text(it, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium.copy(color = SuccessGreen))
                        }
                    }
                    uiState.error?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.2f)), modifier = Modifier.fillMaxWidth()) {
                            Text(it, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium.copy(color = ErrorRed))
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

private fun statusColor(status: String) = when (status) {
    "PENDING" -> WarningAmber
    "ACCEPTED" -> SuccessGreen
    "DECLINED" -> ErrorRed
    "COMPLETED" -> InfoBlue
    else -> TextSecondary
}

private fun String.toSportEmoji() = when (this) {
    "Cricket" -> "🏏"; "Football" -> "⚽"; "Kabaddi" -> "🤼"
    "Volleyball" -> "🏐"; "Kho-Kho" -> "🏃"; "Basketball" -> "🏀"
    "Badminton" -> "🏸"; "Hockey" -> "🏑"; else -> "🎯"
}
