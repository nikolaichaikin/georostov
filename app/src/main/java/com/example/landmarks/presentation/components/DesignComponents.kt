package com.example.landmarks.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.landmarks.presentation.theme.AccentBlue
import com.example.landmarks.presentation.theme.Background
import com.example.landmarks.presentation.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandmarksResultTopBar(
    title: String,
    onBack: () -> Unit
) {
    val barShape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = barShape, clip = false)
            .background(color = Background, shape = barShape)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = AccentBlue
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = TextPrimary
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            )
        )
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AccentBlue
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.titleSmall,
        color = color,
        modifier = modifier.padding(horizontal = 4.dp)
    )
}


@Composable
fun CameraViewfinderCorners(
    modifier: Modifier = Modifier,
    frameSize: Dp = 240.dp,
    cornerLeg: Dp = 40.dp,
    strokeWidth: Dp = 3.dp,
    cornerRadius: Dp = 32.dp,
    color: Color = Color.White
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(frameSize)) {
            val sw = strokeWidth.toPx()
            val r = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.2f)
            val leg = cornerLeg.toPx().coerceAtLeast(r + 4f).coerceAtMost(size.minDimension * 0.28f)
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = sw, cap = StrokeCap.Round)

            drawLine(color, Offset(leg, 0f), Offset(r, 0f), sw, StrokeCap.Round)
            drawArc(
                color = color,
                startAngle = 180f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset.Zero,
                size = Size(r * 2, r * 2),
                style = stroke
            )
            drawLine(color, Offset(0f, r), Offset(0f, leg), sw, StrokeCap.Round)

            drawLine(color, Offset(w - leg, 0f), Offset(w - r, 0f), sw, StrokeCap.Round)
            drawArc(
                color = color,
                startAngle = 270f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w - 2 * r, 0f),
                size = Size(r * 2, r * 2),
                style = stroke
            )
            drawLine(color, Offset(w, r), Offset(w, leg), sw, StrokeCap.Round)

            drawLine(color, Offset(0f, h - leg), Offset(0f, h - r), sw, StrokeCap.Round)
            drawArc(
                color = color,
                startAngle = 180f,
                sweepAngle = -90f,
                useCenter = false,
                topLeft = Offset(0f, h - 2 * r),
                size = Size(r * 2, r * 2),
                style = stroke
            )
            drawLine(color, Offset(r, h), Offset(leg, h), sw, StrokeCap.Round)

            drawLine(color, Offset(w, h - leg), Offset(w, h - r), sw, StrokeCap.Round)
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w - 2 * r, h - 2 * r),
                size = Size(r * 2, r * 2),
                style = stroke
            )
            drawLine(color, Offset(w - r, h), Offset(w - leg, h), sw, StrokeCap.Round)
        }
    }
}
