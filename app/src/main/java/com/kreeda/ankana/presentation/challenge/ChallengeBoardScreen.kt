package com.kreeda.ankana.presentation.challenge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.toFirestoreDate
import com.kreeda.ankana.core.toSportEmoji
import com.kreeda.ankana.domain.model.Challenge
import com.kreeda.ankana.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeBoardScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMatchDetails: (String) -> Unit,
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showPostDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("⚔️ Challenge Board", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface)
            )

            uiState.successMessage?.let {
                Card(colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(it, modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(color = SuccessGreen))
                }
            }
            uiState.error?.let {
                Card(colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(it, modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(color = ErrorRed))
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Green500)
                }
            } else if (uiState.challenges.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚔️", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No open challenges", style = MaterialTheme.typography.titleMedium.copy(color = TextSecondary))
                        Text("Be the first to post one!", style = MaterialTheme.typography.bodySmall.copy(color = TextHint))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.challenges, key = { it.id }) { challenge ->
                        ChallengeCard(
                            challenge = challenge,
                            myTeamId = uiState.myTeam?.id ?: "",
                            onViewDetails = { onNavigateToMatchDetails(challenge.id) },
                            onAccept = { viewModel.acceptChallenge(challenge.id, challenge.villageId) },
                            onDecline = { viewModel.declineChallenge(challenge.id, challenge.villageId) }
                        )
                    }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { showPostDialog = true },
            containerColor = Green700,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Post Challenge", tint = TextPrimary)
        }
    }

    if (showPostDialog) {
        PostChallengeDialog(
            onDismiss = { showPostDialog = false; viewModel.clearMessages() },
            onPost = { sport, date, time, desc ->
                viewModel.postChallenge(sport, date, time, desc)
                showPostDialog = false
            }
        )
    }
}

@Composable
private fun ChallengeCard(
    challenge: Challenge, myTeamId: String,
    onViewDetails: () -> Unit, onAccept: () -> Unit, onDecline: () -> Unit
) {
    val isMine = challenge.challengerTeamId == myTeamId
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(challenge.sport.toSportEmoji(), fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(challenge.challengerTeamName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                    Text("challenges all teams to ${challenge.sport}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                }
                SurfaceChip(if (isMine) "Your Post" else "Open", if (isMine) Blue500 else Green500)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InfoItem("📅", challenge.proposedDate)
                InfoItem("⏰", challenge.proposedTime)
                InfoItem("🏟️", challenge.sport)
            }

            if (challenge.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(challenge.description, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonColors(containerColor = Color.Transparent, contentColor = TextSecondary,
                        disabledContainerColor = Color.Transparent, disabledContentColor = TextHint)
                ) { Text("View Details", fontSize = 12.sp) }
                if (!isMine) {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Green700)
                    ) { Text("Accept ✅", fontSize = 12.sp) }
                    OutlinedButton(
                        onClick = onDecline,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Decline ❌", fontSize = 12.sp, color = ErrorRed) }
                }
            }
        }
    }
}

@Composable
private fun SurfaceChip(text: String, color: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = color.copy(alpha = 0.2f)) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun InfoItem(icon: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PostChallengeDialog(onDismiss: () -> Unit, onPost: (String, String, String, String) -> Unit) {
    var selectedSport by remember { mutableStateOf("Cricket") }
    var description by remember { mutableStateOf("") }
    var sportExpanded by remember { mutableStateOf(false) }

    // Date Picker State
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateText by remember { mutableStateOf("") }

    // Time Picker State
    val timePickerState = rememberTimePickerState()
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedTimeText by remember { mutableStateOf("") }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val date = Date(it)
                        selectedDateText = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
                    }
                    showDatePicker = false
                }) { Text("OK", color = Green500) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = TextSecondary) }
            },
            colors = DatePickerDefaults.colors(containerColor = DarkSurface)
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val calendar = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        set(Calendar.MINUTE, timePickerState.minute)
                    }
                    selectedTimeText = SimpleDateFormat("h:mm a", Locale.getDefault()).format(calendar.time)
                    showTimePicker = false
                }) { Text("OK", color = Green500) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel", color = TextSecondary) }
            },
            text = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    TimePicker(state = timePickerState)
                }
            },
            containerColor = DarkSurface
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = DarkCard)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Post a Challenge ⚔️", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(expanded = sportExpanded, onExpandedChange = { sportExpanded = it }) {
                    OutlinedTextField(value = selectedSport, onValueChange = {}, readOnly = true,
                        label = { Text("Sport") }, modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sportExpanded) },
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

                // Date Selector
                OutlinedTextField(
                    value = selectedDateText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Date") },
                    placeholder = { Text("Select Date", color = TextHint) },
                    leadingIcon = { Icon(Icons.Default.CalendarToday, null, tint = Green500) },
                    trailingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.DateRange, null, tint = Green500) } },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Time Selector
                OutlinedTextField(
                    value = selectedTimeText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Time") },
                    placeholder = { Text("Select Time", color = TextHint) },
                    leadingIcon = { Icon(Icons.Default.Schedule, null, tint = Green500) },
                    trailingIcon = { IconButton(onClick = { showTimePicker = true }) { Icon(Icons.Default.AccessTime, null, tint = Green500) } },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(), maxLines = 3, colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary))
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel", color = TextSecondary) }
                    Button(
                        onClick = { onPost(selectedSport, selectedDateText, selectedTimeText, description) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Green700),
                        enabled = selectedDateText.isNotBlank() && selectedTimeText.isNotBlank()
                    ) { Text("Post Challenge") }
                }
            }
        }
    }
}
