package com.example.landmarks.presentation.result

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.landmarks.presentation.components.LandmarksResultTopBar
import com.example.landmarks.presentation.components.SectionLabel
import com.example.landmarks.presentation.theme.AccentBlue
import com.example.landmarks.presentation.theme.Background
import com.example.landmarks.presentation.theme.ChipBorder
import com.example.landmarks.presentation.theme.DividerLight
import com.example.landmarks.presentation.theme.LightBlueBg
import com.example.landmarks.presentation.theme.MutedText
import com.example.landmarks.presentation.theme.Primary
import com.example.landmarks.presentation.theme.ProgressTrack
import com.example.landmarks.presentation.theme.TextPrimary
import com.example.landmarks.presentation.theme.TextSecondary

@OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class
)
@Composable
fun ResultScreen(
    navController: NavController,
    entryModeStr: String,
    viewModel: ResultViewModel = hiltViewModel()
) {
    LaunchedEffect(entryModeStr) {
        viewModel.initialize(entryModeStr)
    }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        containerColor = Background,
        topBar = {
            LandmarksResultTopBar(
                title = "Результат распознавания",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Background)
        ) {
            when (val state = uiState) {
                is ResultUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Primary
                    )
                }
                is ResultUiState.NotRecognized -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (state.photoUri != null) {
                            AsyncImage(
                                model = state.photoUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(Color(0xFFEEEEEE))
                            )
                        }
                        Text(
                            "Местоположение не определено",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            "Попробуйте сфотографировать под другим углом или при лучшем освещении.",
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                is ResultUiState.Error -> {
                    Text(
                        "Ошибка: ${state.message}",
                        modifier = Modifier.align(Alignment.Center),
                        color = TextSecondary
                    )
                }
                is ResultUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 32.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(23.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(Color(0xFFEEEEEE))
                            ) {
                                AsyncImage(
                                    model = state.photoUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    Color.Black.copy(alpha = 0.4f)
                                                )
                                            )
                                        )
                                )
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 21.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(LightBlueBg, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = AccentBlue,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Text(
                                            state.topResult.displayName,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Уверенность",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                "${(state.topResult.confidence * 100).toInt()}%",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { state.topResult.confidence },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                            color = Primary,
                                            trackColor = ProgressTrack
                                        )
                                    }
                                }
                            }
                            if (state.topResult.confidence < 0.10f) {
                                Text(
                                    "Низкая уверенность. Попробуйте переснять.",
                                    modifier = Modifier.padding(top = 8.dp),
                                    color = Color(0xFFBA1A1A),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        if (state.alternatives.isNotEmpty()) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionLabel(
                                        "Другие варианты",
                                        color = TextSecondary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        state.alternatives.forEach { alt ->
                                            ResultAlternativeChip(
                                                name = alt.displayName,
                                                percent = (alt.confidence * 100).toInt(),
                                                onClick = { viewModel.selectAlternative(alt) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        state.landmarkMeta?.let { meta ->
                            item {
                                HorizontalDivider(color = DividerLight, thickness = 1.dp)
                            }
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(com.example.landmarks.presentation.theme.AddressBarBg)
                                        .padding(horizontal = 16.dp, vertical = 17.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = AccentBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        meta.street,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(240.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(0xFFE8E8E8))
                                    ) {
                                        OpenStreetMapView(
                                            latitude = meta.latitude,
                                            longitude = meta.longitude,
                                            markerTitle = meta.street,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val geoUri =
                                                "geo:${meta.latitude},${meta.longitude}?q=${meta.latitude},${meta.longitude}(${meta.street})"
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Primary)
                                    ) {
                                        Icon(
                                            Icons.Default.OpenInNew,
                                            null,
                                            tint = Primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.size(8.dp))
                                        Text(
                                            "Открыть в картах",
                                            color = Primary,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                    Text(
                                        "© OpenStreetMap contributors",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedText
                                    )
                                }
                            }
                        }

                        if (state.canSaveToHistory) {
                            item {
                                Button(
                                    onClick = { viewModel.saveToHistory() },
                                    enabled = !state.isSaved,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Primary,
                                        contentColor = Color.White,
                                        disabledContainerColor = Color(0xFFE8E8E8),
                                        disabledContentColor = MutedText
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 6.dp,
                                        pressedElevation = 4.dp,
                                        disabledElevation = 0.dp
                                    )
                                ) {
                                    Text(
                                        "Сохранить в историю",
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultAlternativeChip(
    name: String,
    percent: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .border(BorderStroke(1.dp, ChipBorder), RoundedCornerShape(12.dp))
            .background(com.example.landmarks.presentation.theme.ChipBackground, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = Primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}
