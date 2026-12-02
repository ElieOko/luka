package elieoko.mobile.luka.presentation.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import elieoko.mobile.luka.domain.model.ChainTimeline
import elieoko.mobile.luka.presentation.theme.LukaRed
import elieoko.mobile.luka.presentation.theme.LukaWine
import kotlinx.coroutines.delay

@Composable
fun ChainTimelineRow(modifier: Modifier = Modifier) {
    val events = ChainTimeline.infiniteFeed()
    val scroll = rememberScrollState()
    val shimmer by rememberInfiniteTransition(label = "timeline-shimmer").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "shimmer",
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(48)
            val next = (scroll.value + 4).coerceAtMost(scroll.maxValue)
            scroll.scrollTo(next)
            if (next >= scroll.maxValue - 8) scroll.scrollTo(0)
        }
    }

    Column(modifier.fillMaxWidth()) {
        Text(
            "Timeline chaîne",
            color = Color.White.copy(0.92f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(scroll, enabled = false)
                .graphicsLayer { rotationZ = -1.5f },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            events.forEach { event ->
                Column(
                    Modifier
                        .width(156.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    LukaRed.copy(alpha = 0.22f + shimmer * 0.2f),
                                    LukaWine.copy(alpha = 0.55f),
                                ),
                            ),
                        )
                        .padding(12.dp),
                ) {
                    Text(event.title, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(event.detail, color = Color.White.copy(0.78f), style = MaterialTheme.typography.bodySmall)
                    Text(event.role.title, color = LukaRed.copy(0.85f), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}