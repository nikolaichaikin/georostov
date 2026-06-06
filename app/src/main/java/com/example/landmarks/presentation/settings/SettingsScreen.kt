package com.example.landmarks.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.landmarks.presentation.components.LandmarksResultTopBar
import com.example.landmarks.presentation.components.SectionLabel
import com.example.landmarks.presentation.theme.AccentBlue
import com.example.landmarks.presentation.theme.Background
import com.example.landmarks.presentation.theme.DividerLight
import com.example.landmarks.presentation.theme.ErrorRed
import com.example.landmarks.presentation.theme.MutedText
import com.example.landmarks.presentation.theme.Primary
import com.example.landmarks.presentation.theme.SurfaceVariant
import com.example.landmarks.presentation.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Background,
        topBar = {
            LandmarksResultTopBar(
                title = "Настройки",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        val scroll = rememberScrollState()
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scroll)
                .background(Background)
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            SectionLabel("Распознавание", color = Primary)
            Spacer(Modifier.height(16.dp))

            var expanded by remember { mutableStateOf(false) }
            val options = listOf(
                0.05f to "5% — максимум вариантов",
                0.10f to "10% — по умолчанию",
                0.20f to "20% — уверенные результаты",
                0.30f to "30% — строгий режим"
            )
            val currentOptionText = options.find { it.first == state.confidenceThreshold }?.second
                ?: "10% — по умолчанию"

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Порог уверенности",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "Минимальная уверенность для показа результата",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = currentOptionText,
                        onValueChange = { },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        shape = RoundedCornerShape(999.dp),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Primary
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Primary)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        options.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption.second) },
                                onClick = {
                                    viewModel.setThreshold(selectionOption.first)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(31.dp))

            SectionLabel("История", color = Primary)
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Автосохранение в историю",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Автоматически сохранять каждое распознавание",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Switch(
                    checked = state.autoSaveHistory,
                    onCheckedChange = { viewModel.setAutoSave(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Primary,
                        uncheckedThumbColor = MutedText,
                        uncheckedTrackColor = SurfaceVariant
                    )
                )
            }

            HorizontalDivider(color = DividerLight, modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Управление историей",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Удалить сохранённые распознавания",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Button(
                    onClick = { showClearDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    shape = RoundedCornerShape(999.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                ) {
                    Icon(Icons.Filled.Delete, null, tint = Color.White, modifier = Modifier.padding(end = 8.dp))
                    Text("Очистить", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(31.dp))

            SectionLabel("О приложении", color = Primary)
            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    AboutRow("Версия", "1.0.0")
                    HorizontalDivider(color = DividerLight, modifier = Modifier.padding(vertical = 4.dp))
                    AboutRow("Модель", "geo_rostov.tflite", mono = true)
                    HorizontalDivider(color = DividerLight, modifier = Modifier.padding(vertical = 4.dp))
                    AboutRow("Классов", "285", valueAccent = true)
                }
            }
        }

        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = { Text("Очистить историю?") },
                text = { Text("Все сохранённые распознавания и фото будут удалены.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.clearHistory()
                        showClearDialog = false
                    }) {
                        Text("Удалить", color = ErrorRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}

@Composable
private fun AboutRow(
    label: String,
    value: String,
    mono: Boolean = false,
    valueAccent: Boolean = false
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            modifier = Modifier.padding(end = 8.dp)
        )
        if (mono) {
            Text(
                value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontSize = MaterialTheme.typography.labelLarge.fontSize
                ),
                color = MutedText,
                modifier = Modifier
                    .background(SurfaceVariant, RoundedCornerShape(16.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                textAlign = TextAlign.End
            )
        } else {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = if (valueAccent) AccentBlue else MutedText,
                fontWeight = if (valueAccent) FontWeight.Medium else FontWeight.Normal,
                textAlign = TextAlign.End
            )
        }
    }
}
