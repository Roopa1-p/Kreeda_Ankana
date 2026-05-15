package com.kreeda.ankana.presentation.profile

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.toSportEmoji
import com.kreeda.ankana.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: TeamProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var teamName by remember(uiState.team) { mutableStateOf(uiState.team?.name ?: "") }
    var captainName by remember(uiState.team) { mutableStateOf(uiState.team?.captainName ?: "") }
    var captainContact by remember(uiState.team) { mutableStateOf(uiState.team?.captainContact ?: "") }
    var villageId by remember(uiState.team) { mutableStateOf(uiState.team?.villageId?.replace("_", " ")?.replaceFirstChar { it.uppercase() } ?: "") }
    var selectedSport by remember(uiState.team) { mutableStateOf(uiState.team?.sport ?: "Cricket") }
    var skillLevel by remember(uiState.team) { mutableIntStateOf(uiState.team?.skillLevel ?: 1) }
    var sportExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.successMessage, uiState.error) {
        if (uiState.successMessage != null || uiState.error != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearMessages()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(if (uiState.team == null && uiState.isEditing) "Create Team Profile" else "👥 Team Profile", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    if (!uiState.isEditing && uiState.team != null) {
                        IconButton(onClick = { viewModel.startEditing() }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Gold500)
                        }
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

                    // Avatar
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier.size(100.dp).clip(CircleShape)
                                .background(Brush.radialGradient(listOf(Green700, Blue900))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(selectedSport.toSportEmoji(), fontSize = 48.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats row
                    uiState.team?.let { team ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly) {
                                StatColumn("${team.wins}", "Wins", SuccessGreen)
                                StatColumn("${team.losses}", "Losses", ErrorRed)
                                StatColumn("${team.points}", "Points", Gold500)
                                StatColumn("${team.matchesPlayed}", "Played", InfoBlue)
                                StatColumn(if (team.matchesPlayed > 0) "${(team.wins * 100) / team.matchesPlayed}%" else "0%", "Win Rate", Gold500)
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    // Fields
                    if (uiState.isEditing) {
                        EditField("Team Name", teamName, { teamName = it }, Icons.Default.Groups)
                        Spacer(modifier = Modifier.height(12.dp))
                        EditField("Captain Name", captainName, { captainName = it }, Icons.Default.Person)
                        Spacer(modifier = Modifier.height(12.dp))
                        EditField("Captain Contact", captainContact, { captainContact = it }, Icons.Default.Phone)
                        Spacer(modifier = Modifier.height(12.dp))
                        EditField("Village Name", villageId, { villageId = it }, Icons.Default.LocationOn)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        ExposedDropdownMenuBox(expanded = sportExpanded, onExpandedChange = { sportExpanded = it }) {
                            OutlinedTextField(value = selectedSport, onValueChange = {}, readOnly = true,
                                label = { Text("Sport") }, leadingIcon = { Text(selectedSport.toSportEmoji(), fontSize = 18.sp) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sportExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
                                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary))
                            ExposedDropdownMenu(expanded = sportExpanded, onDismissRequest = { sportExpanded = false }, modifier = Modifier.background(DarkSurface)) {
                                Constants.SPORTS_LIST.forEach { sport ->
                                    DropdownMenuItem(text = { Text("${sport.toSportEmoji()} $sport", color = TextPrimary) },
                                        onClick = { selectedSport = sport; sportExpanded = false })
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Skill Level (1-5)", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        Slider(
                            value = skillLevel.toFloat(),
                            onValueChange = { skillLevel = it.toInt() },
                            valueRange = 1f..5f,
                            steps = 3,
                            colors = SliderDefaults.colors(thumbColor = Green500, activeTrackColor = Green700)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (uiState.team != null) {
                                OutlinedButton(onClick = { viewModel.cancelEditing() }, modifier = Modifier.weight(1f)) { Text("Cancel", color = TextSecondary) }
                            }
                            Button(onClick = { viewModel.saveProfile(teamName, captainName, captainContact, selectedSport, villageId, skillLevel) },
                                modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Green700),
                                enabled = !uiState.isSaving && teamName.isNotBlank() && captainName.isNotBlank() && villageId.isNotBlank()) {
                                if (uiState.isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TextPrimary, strokeWidth = 2.dp)
                                else Text(if (uiState.team == null) "Create Profile" else "Save Changes", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        uiState.team?.let { team ->
                            ProfileRow("🏆 Team", team.name)
                            ProfileRow("👤 Captain", team.captainName)
                            ProfileRow("📞 Contact", team.captainContact.ifBlank { "Not set" })
                            ProfileRow("🏅 Sport", "${team.sport.toSportEmoji()} ${team.sport}")
                            ProfileRow("📈 Skill Level", "${team.skillLevel}/5")
                            ProfileRow("📍 Village", team.villageId.replace("_", " ").replaceFirstChar { it.uppercase() })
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

@Composable
private fun StatColumn(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = color))
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary), modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditField(label: String, value: String, onValueChange: (String) -> Unit,
                     icon: androidx.compose.ui.graphics.vector.ImageVector) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Green500) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary))
}
