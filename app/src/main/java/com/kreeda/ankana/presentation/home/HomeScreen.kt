package com.kreeda.ankana.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreeda.ankana.core.toSportEmoji
import com.kreeda.ankana.presentation.theme.*

@Composable
fun HomeScreen(
    onNavigateToBooking: () -> Unit,
    onNavigateToChallengeBoard: () -> Unit,
    onNavigateToScoreWall: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Kreeda Ankana 🏟️", style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
                    Text(
                        "Welcome, ${uiState.team?.captainName ?: "Champion"}!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold, color = TextPrimary
                        )
                    )
                }
                Row {
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Gold500)
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = TextSecondary)
                    }
                }
            }

            // Hero Card - Team Info
            uiState.team?.let { team ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(Green900, Blue900)),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(team.sport.toSportEmoji(), fontSize = 40.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(team.name,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold, color = TextPrimary))
                                    Text(team.sport,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Green300))
                                    Text("📍 ${team.villageId.replace("_", " ").replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                StatChip("${team.wins}", "Wins", SuccessGreen)
                                StatChip("${team.losses}", "Losses", ErrorRed)
                                StatChip("${team.points}", "Points", Gold500)
                                StatChip("${team.matchesPlayed}", "Played", InfoBlue)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Actions
            Text("Quick Actions",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CalendarMonth,
                    label = "Book Ground",
                    subtitle = "Reserve a slot",
                    gradient = listOf(Green900, Green700),
                    onClick = onNavigateToBooking
                )
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.SportsScore,
                    label = "Challenge",
                    subtitle = "${uiState.pendingChallenges} open",
                    gradient = listOf(Blue900, Blue700),
                    badge = if (uiState.pendingChallenges > 0) uiState.pendingChallenges else null,
                    onClick = onNavigateToChallengeBoard
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Leaderboard,
                    label = "Score Wall",
                    subtitle = "Match results",
                    gradient = listOf(DarkSurfaceVariant, DarkCard),
                    onClick = onNavigateToScoreWall
                )
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Groups,
                    label = "My Team",
                    subtitle = "Edit profile",
                    gradient = listOf(DarkSurfaceVariant, DarkCard),
                    onClick = onNavigateToProfile
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tips Section
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("💡 Ground Booking Tips",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold, color = Gold500))
                    Spacer(modifier = Modifier.height(8.dp))
                    listOf(
                        "Book your slot at least 1 day in advance",
                        "Each team can book up to 2 hours per day",
                        "Cancel unused bookings to help other teams"
                    ).forEach { tip ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("• ", color = Green500, fontWeight = FontWeight.Bold)
                            Text(tip, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = color))
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
    }
}

@Composable
private fun ActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector, label: String, subtitle: String,
    gradient: List<Color>, badge: Int? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(gradient), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Box {
                    Icon(icon, contentDescription = null, tint = TextPrimary,
                        modifier = Modifier.size(32.dp))
                    badge?.let {
                        Box(
                            modifier = Modifier.offset(x = 20.dp, y = (-4).dp)
                                .size(18.dp).clip(CircleShape).background(ErrorRed),
                            contentAlignment = Alignment.Center
                        ) { Text("$it", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(label, style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold, color = TextPrimary))
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }
        }
    }
}
