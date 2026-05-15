package com.kreeda.ankana.presentation.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.core.dayOfMonth
import com.kreeda.ankana.core.dayOfWeekShort
import com.kreeda.ankana.core.isSameDay
import com.kreeda.ankana.domain.model.TimeSlot
import com.kreeda.ankana.presentation.theme.*
import kotlinx.coroutines.delay
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    onNavigateBack: () -> Unit,
    viewModel: BookingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var sportExpanded by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successMessage, uiState.error) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Book Ground Slot", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 18.sp)
                        Text("Village Main Stadium", style = MaterialTheme.typography.labelSmall, color = Green500)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    Surface(
                        color = Green900.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).background(Green500, RoundedCornerShape(50)))
                            Spacer(Modifier.width(6.dp))
                            Text("Ground: Dry", color = Green500, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface)
            )
        },
        bottomBar = {
            // Confirm Button in BottomBar ensures it's always visible and clickable
            Surface(
                color = DarkSurface,
                shadowElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { viewModel.confirmBooking() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green700,
                            disabledContainerColor = DarkSurface.copy(alpha = 0.5f)
                        ),
                        // Button becomes active ONLY when a slot is chosen
                        enabled = uiState.selectedHour != null && !uiState.isBooking
                    ) {
                        if (uiState.isBooking) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = TextPrimary, strokeWidth = 2.dp)
                        } else {
                            val hourText = uiState.selectedHour?.let { formatHour(it) } ?: ""
                            Text(
                                if (uiState.selectedHour != null) "Confirm Booking for $hourText" else "Select a Slot to Continue",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        // MAIN FIX: Using LazyVerticalGrid as the main scrolling container
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Content (takes 2 columns width)
            item(span = { GridItemSpan(2) }) {
                Column {
                    uiState.aiSuggestion?.let { suggestion ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Box(modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(Blue900.copy(alpha = 0.4f), Green900.copy(alpha = 0.4f))), RoundedCornerShape(12.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = Gold500, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("AI SCHEDULER TIP", style = MaterialTheme.typography.labelMedium.copy(color = Gold500, fontWeight = FontWeight.Black))
                                        Text(suggestion, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }

                    Text("Select Sport", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextHint))
                    Spacer(Modifier.height(8.dp))

                    ExposedDropdownMenuBox(expanded = sportExpanded, onExpandedChange = { sportExpanded = it }) {
                        OutlinedTextField(
                            value = uiState.selectedSport,
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = { Text(uiState.selectedSport.toSportEmoji(), fontSize = 18.sp) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sportExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Green500,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface,
                                focusedLabelColor = Green500,
                                unfocusedLabelColor = TextHint
                            )
                        )
                        ExposedDropdownMenu(expanded = sportExpanded, onDismissRequest = { sportExpanded = false }, modifier = Modifier.background(DarkSurface)) {
                            Constants.SPORTS_LIST.forEach { sport ->
                                DropdownMenuItem(
                                    text = { Text("${sport.toSportEmoji()} $sport", color = TextPrimary) },
                                    onClick = { viewModel.selectSport(sport); sportExpanded = false }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))

                    Text("Select Date", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextHint))
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.availableDates) { date ->
                            DateChip(date = date, isSelected = date.isSameDay(uiState.selectedDate)) {
                                viewModel.selectDate(date)
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Time Slots", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LegendItem(Green500, "Free")
                            LegendItem(ErrorRed, "Booked")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Actual Time Slots (2 columns)
            if (uiState.isLoading) {
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Green500)
                    }
                }
            } else if (uiState.timeSlots.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        Text("No slots found. Check team profile.", color = TextHint)
                    }
                }
            } else {
                items(uiState.timeSlots) { slot ->
                    SlotCell(slot = slot, isSelected = slot.hour == uiState.selectedHour) {
                        // Click logic: only select if not booked/past
                        if (!slot.isBooked && !slot.isPast) viewModel.selectSlot(slot.hour)
                    }
                }
            }

            // Bottom Spacing and Error Message
            item(span = { GridItemSpan(2) }) {
                uiState.error?.let {
                    Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp))
                }
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun DateChip(date: Date, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) Green700 else DarkSurface
    val borderColor = if (isSelected) Green500 else GlassBorder

    Card(
        modifier = Modifier.width(65.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(date.dayOfWeekShort().uppercase(), color = if (isSelected) TextPrimary else TextHint, style = MaterialTheme.typography.labelSmall)
            Text(date.dayOfMonth(), color = TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun SlotCell(slot: TimeSlot, isSelected: Boolean, onClick: () -> Unit) {
    val containerColor = when {
        slot.isPast -> Color(0xFF1A1A1A)
        slot.isMine -> Blue900.copy(alpha = 0.6f)
        slot.isBooked -> ErrorRed.copy(alpha = 0.15f)
        isSelected -> Green700
        else -> DarkSurface
    }
    val borderColor = if (isSelected) Green500 else GlassBorder

    Card(
        modifier = Modifier.fillMaxWidth().height(80.dp).clickable(enabled = !slot.isBooked && !slot.isPast, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Column(modifier = Modifier.align(Alignment.TopStart)) {
                Text(formatHour(slot.hour), fontWeight = FontWeight.Bold, color = TextPrimary)
                val statusText = when {
                    slot.isPast -> "Closed"
                    slot.isMine -> "Your Slot"
                    slot.isBooked -> "Occupied"
                    else -> "Available"
                }
                Text(statusText, color = if (slot.isBooked) ErrorRed else Green500, fontSize = 11.sp)
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, null, tint = TextPrimary, modifier = Modifier.size(20.dp).align(Alignment.BottomEnd))
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, RoundedCornerShape(50)))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = TextSecondary, fontSize = 12.sp)
    }
}

private fun formatHour(hour: Int): String = when {
    hour == 0 -> "12:00 AM"
    hour < 12 -> "$hour:00 AM"
    hour == 12 -> "12:00 PM"
    else -> "${hour - 12}:00 PM"
}

private fun String.toSportEmoji(): String = when (this) {
    "Cricket" -> "🏏"; "Football" -> "⚽"; "Kabaddi" -> "🤼"
    "Volleyball" -> "🏐"; "Kho-Kho" -> "🏃"; "Basketball" -> "🏀"
    "Badminton" -> "🏸"; "Hockey" -> "🏑"; else -> "🎯"
}