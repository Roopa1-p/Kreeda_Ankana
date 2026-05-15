package com.kreeda.ankana.presentation.auth

import androidx.compose.animation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isLoginTab by remember { mutableStateOf(true) }

    // Form fields
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var teamName by remember { mutableStateOf("") }
    var captainName by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var selectedSport by remember { mutableStateOf("Cricket") }
    var passwordVisible by remember { mutableStateOf(false) }
    var sportExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onAuthSuccess()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Header
            Text("🏟️", fontSize = 56.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Kreeda Ankana",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold, color = Green500
                )
            )
            Text(
                "Village Sports Platform",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Tab Row
            Card(
                shape = RoundedCornerShape(50),
                colors = CardDefaults.cardColors(containerColor = DarkCard)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    listOf("Login" to true, "Register" to false).forEach { (label, isLogin) ->
                        Button(
                            onClick = { isLoginTab = isLogin },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLoginTab == isLogin) Green700 else DarkCard,
                                contentColor = TextPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) { Text(label, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Common fields
                    KreedaTextField(value = email, onValueChange = { email = it },
                        label = "Email", leadingIcon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email)
                    Spacer(modifier = Modifier.height(12.dp))
                    KreedaTextField(value = password, onValueChange = { password = it },
                        label = "Password", leadingIcon = Icons.Default.Lock,
                        keyboardType = KeyboardType.Password,
                        isPassword = true, passwordVisible = passwordVisible,
                        onPasswordToggle = { passwordVisible = !passwordVisible })

                    AnimatedVisibility(!isLoginTab) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            KreedaTextField(value = confirmPassword, onValueChange = { confirmPassword = it },
                                label = "Confirm Password", leadingIcon = Icons.Default.Lock,
                                keyboardType = KeyboardType.Password, isPassword = true,
                                passwordVisible = passwordVisible, onPasswordToggle = { passwordVisible = !passwordVisible })
                            Spacer(modifier = Modifier.height(12.dp))
                            KreedaTextField(value = teamName, onValueChange = { teamName = it },
                                label = "Team Name", leadingIcon = Icons.Default.Groups)
                            Spacer(modifier = Modifier.height(12.dp))
                            KreedaTextField(value = captainName, onValueChange = { captainName = it },
                                label = "Captain Name", leadingIcon = Icons.Default.Person)
                            Spacer(modifier = Modifier.height(12.dp))
                            KreedaTextField(value = village, onValueChange = { village = it },
                                label = "Village Name", leadingIcon = Icons.Default.LocationOn)
                            Spacer(modifier = Modifier.height(12.dp))
                            // Sport dropdown
                            ExposedDropdownMenuBox(expanded = sportExpanded, onExpandedChange = { sportExpanded = it }) {
                                OutlinedTextField(
                                    value = selectedSport,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Sport") },
                                    leadingIcon = { Text(selectedSport.toSportEmoji(), fontSize = 18.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sportExpanded) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
                                        focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary,
                                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                                    )
                                )
                                ExposedDropdownMenu(expanded = sportExpanded, onDismissRequest = { sportExpanded = false }) {
                                    Constants.SPORTS_LIST.forEach { sport ->
                                        DropdownMenuItem(
                                            text = { Text("${sport.toSportEmoji()} $sport") },
                                            onClick = { selectedSport = sport; sportExpanded = false }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Error
                    uiState.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp))
                    }

                    // Submit Button
                    Button(
                        onClick = {
                            viewModel.clearError()
                            if (isLoginTab) viewModel.login(email, password)
                            else viewModel.register(email, password, confirmPassword, teamName, captainName, selectedSport, village)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Green700),
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                        } else {
                            Text(if (isLoginTab) "Login" else "Create Account & Team",
                                fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun KreedaTextField(
    value: String, onValueChange: (String) -> Unit,
    label: String, leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false, passwordVisible: Boolean = false,
    onPasswordToggle: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = Green500) },
        trailingIcon = if (isPassword && onPasswordToggle != null) {{
            IconButton(onClick = onPasswordToggle) {
                Icon(
                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null, tint = TextSecondary
                )
            }
        }} else null,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Green500, unfocusedBorderColor = GlassBorder,
            focusedLabelColor = Green500, unfocusedLabelColor = TextSecondary,
            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
        )
    )
}

private fun String.toSportEmoji(): String = when (this) {
    "Cricket" -> "🏏"; "Football" -> "⚽"; "Kabaddi" -> "🤼"
    "Volleyball" -> "🏐"; "Kho-Kho" -> "🏃"; "Basketball" -> "🏀"
    "Badminton" -> "🏸"; "Hockey" -> "🏑"; else -> "🎯"
}
