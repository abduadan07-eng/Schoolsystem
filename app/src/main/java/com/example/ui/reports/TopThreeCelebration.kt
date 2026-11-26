package com.example.ui.reports

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BronzeBurnished
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldImperial
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SilverPlatinum
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val phase: Float,
    val rotationSpeed: Float
)

@Composable
fun TopThreeConfettiOverlay(
    visible: Boolean,
    position: Long,
    studentName: String,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    LaunchedEffect(visible, position) {
        if (visible) {
            delay(4000L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.88f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f)
    ) {
        var progress by remember { mutableFloatStateOf(0f) }
        LaunchedEffect(Unit) {
            val start = System.currentTimeMillis()
            while (true) {
                progress = ((System.currentTimeMillis() - start) / 1000f)
                delay(16L)
            }
        }

        val palette = listOf(
            GoldBright,
            GoldImperial,
            Color(0xFFEF4444),
            Color(0xFF38BDF8),
            GreenAccent,
            Color(0xFFA855F7),
            Color.White
        )
        val particles = remember {
            List(75) {
                ConfettiParticle(
                    xFraction = Random.nextFloat(),
                    startY = -Random.nextFloat() * 0.6f,
                    speed = 0.28f + Random.nextFloat() * 0.42f,
                    sizeDp = 6f + Random.nextFloat() * 8f,
                    color = palette[Random.nextInt(palette.size)],
                    phase = Random.nextFloat() * 6.28f,
                    rotationSpeed = 90f + Random.nextFloat() * 240f
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyDark.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                particles.forEach { p ->
                    val yFrac = (p.startY + progress * p.speed) % 1.25f
                    val sway = sin(progress * 3.5f + p.phase) * 28f
                    val px = p.xFraction * w + sway
                    val py = yFrac * h
                    val s = p.sizeDp.dp.toPx()
                    rotate(degrees = progress * p.rotationSpeed, pivot = Offset(px, py)) {
                        drawRect(
                            color = p.color,
                            topLeft = Offset(px - s / 2f, py - s / 2f),
                            size = Size(s, s * 0.65f)
                        )
                    }
                }
            }

            TopThreeCelebrationCard(
                position = position,
                studentName = studentName,
                strings = strings,
                modifier = Modifier.padding(24.dp)
            )
        }
    }
}

@Composable
fun TopThreeCelebrationCard(
    position: Long,
    studentName: String,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val (accent, borderCol, rankEmoji) = when (position) {
        1L -> Triple(GoldImperial, GoldBright, "1")
        2L -> Triple(SilverPlatinum, Color(0xFFCBD5E1), "2")
        else -> Triple(BronzeBurnished, AmberWarning, "3")
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(3.dp, borderCol),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            borderCol.copy(alpha = 0.18f),
                            Color.White,
                            Color.White
                        )
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(GoldBright, accent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = strings.celebrationHeadline(position),
                    tint = Color.White,
                    modifier = Modifier.size(46.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.celebrationHeadline(position),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = NavyPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = studentName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "#$rankEmoji • ${strings.positionLabelText(position)}",
                style = MaterialTheme.typography.labelLarge,
                color = NavyDark
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.celebrationDismissHint,
                style = MaterialTheme.typography.bodySmall,
                color = SilverPlatinum
            )
        }
    }
}
