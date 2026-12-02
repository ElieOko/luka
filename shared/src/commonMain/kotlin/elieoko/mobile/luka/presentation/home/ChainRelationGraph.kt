package elieoko.mobile.luka.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import elieoko.mobile.luka.domain.model.ChainCohesion
import elieoko.mobile.luka.domain.model.NetworkMatch
import elieoko.mobile.luka.domain.model.NetworkNode
import elieoko.mobile.luka.presentation.theme.LukaGold
import elieoko.mobile.luka.presentation.theme.LukaRed

@Composable
fun ChainRelationGraph(
    center: NetworkNode,
    links: List<NetworkMatch>,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(center.id) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    Text("Schéma de cohésion", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
    Canvas(modifier.height(220.dp).fillMaxWidth()) {
        val hub = Offset(size.width / 2f, size.height * 0.54f)
        val radius = size.minDimension * 0.34f
        links.forEachIndexed { index, match ->
            val angle = (-90f + index * (360f / links.size.coerceAtLeast(1))) * (kotlin.math.PI.toFloat() / 180f)
            val target = Offset(
                hub.x + kotlin.math.cos(angle) * radius,
                hub.y + kotlin.math.sin(angle) * radius,
            )
            val cohesion = ChainCohesion.level(match.score)
            val color = when (cohesion) {
                elieoko.mobile.luka.domain.model.CohesionLevel.STRONG -> Color(0xFF2E7D32)
                elieoko.mobile.luka.domain.model.CohesionLevel.GROWING -> LukaGold
                elieoko.mobile.luka.domain.model.CohesionLevel.WEAK -> Color(0xFF9E9E9E)
            }
            val path = Path().apply {
                moveTo(hub.x, hub.y)
                val cx = (hub.x + target.x) / 2f + (target.y - hub.y) * 0.12f
                val cy = (hub.y + target.y) / 2f - (target.x - hub.x) * 0.12f
                quadraticBezierTo(cx, cy, target.x, target.y)
            }
            drawPath(
                path,
                color = color.copy(alpha = 0.35f),
                style = Stroke(width = 10f, cap = StrokeCap.Round),
            )
            drawPath(
                path,
                color = color,
                style = Stroke(width = 3f * progress.value, cap = StrokeCap.Round),
            )
            drawCircle(LukaRed, radius = 14f, center = hub)
            drawCircle(color, radius = 11f, center = target)
        }
    }
    links.forEach { match ->
        val cohesion = ChainCohesion.level(match.score)
        Text(
            "${match.node.firstName} · ${cohesion.label} (${match.score} %) — ${cohesion.opportunity}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}