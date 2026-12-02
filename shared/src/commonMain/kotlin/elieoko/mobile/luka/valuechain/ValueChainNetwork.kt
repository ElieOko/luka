package elieoko.mobile.luka.valuechain

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun ValueChainNetwork(
    people: List<VcPerson>,
    roles: Map<String, String>,
    relations: Set<Relation>,
    recommended: Set<Relation>,
    shape: NetworkShape,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onToggleRelation: (Relation) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
) {
    val measurer = rememberTextMeasurer()
    var canvasSize by remember { mutableStateOf(Size.Zero) }
    val time by produceState(0f) { while (true) withFrameNanos { value = it / 1_000_000_000f } }
    val n = people.size

    // Une position animée par profil : le passage d'une forme à l'autre est fluide.
    val anims = remember(people.map { it.id }) { people.map { Animatable(Offset.Zero, Offset.VectorConverter) } }
    LaunchedEffect(shape, canvasSize, anims) {
        if (canvasSize == Size.Zero) return@LaunchedEffect
        anims.forEachIndexed { i, a ->
            val target = shape.layout.position(i, n, canvasSize, 0f)
            launch {
                if (a.value == Offset.Zero) a.snapTo(target)
                else a.animateTo(target, tween(600, easing = FastOutSlowInEasing))
            }
        }
    }

    // Dérive douce (utile pour la grappe) = position(t) - position(0).
    val pts = people.indices.map { i ->
        val drift = shape.layout.position(i, n, canvasSize, time) - shape.layout.position(i, n, canvasSize, 0f)
        anims[i].value + drift
    }
    val ptsNow by rememberUpdatedState(pts)
    val pairs = remember(n) { (0 until n).flatMap { i -> (i + 1 until n).map { j -> i to j } } }

    val sizeModifier = if (expanded) {
        Modifier.fillMaxWidth().aspectRatio(1.35f)
    } else {
        Modifier.fillMaxWidth().height(200.dp)
    }

    Canvas(
        modifier.then(sizeModifier)
            .onSizeChanged { canvasSize = Size(it.width.toFloat(), it.height.toFloat()) }
            .pointerInput(people, relations, recommended) {
                detectTapGestures { tap ->
                    val hit = ptsNow.indexOfFirst { (it - tap).getDistance() < 28.dp.toPx() }
                    if (hit >= 0) {
                        onSelect(people[hit].id)
                        return@detectTapGestures
                    }
                    pairs.firstOrNull { (i, j) ->
                        val rel = Relation.of(people[i].id, people[j].id)
                        (rel in relations || rel in recommended) &&
                            distToSegment(tap, ptsNow[i], ptsNow[j]) < 14.dp.toPx()
                    }?.let { (i, j) -> onToggleRelation(Relation.of(people[i].id, people[j].id)) }
                }
            },
    ) {
        val center = Offset(size.width / 2, size.height * .47f)

        if (shape.hub) {
            pts.forEach {
                drawLine(
                    KRed.Bright, center, it, strokeWidth = 1.5.dp.toPx(), alpha = .4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 12f)),
                )
            }
        }

        pairs.forEach { (i, j) ->
            val rel = Relation.of(people[i].id, people[j].id)
            when {
                rel in relations -> drawLine(KRed.Bright, pts[i], pts[j], 3.dp.toPx(), StrokeCap.Round)
                rel in recommended -> drawLine(
                    KRed.Bright, pts[i], pts[j], 2.dp.toPx(), StrokeCap.Round,
                    PathEffect.dashPathEffect(floatArrayOf(14f, 16f)), alpha = .55f,
                )
            }
        }

        if (shape.hub) {
            drawCircle(KRed.Bright, 24.dp.toPx(), center)
            drawCircle(KRed.Deep, 24.dp.toPx(), center, style = Stroke(2.dp.toPx()))
            label(measurer, "Activité", center.x, center.y - 7.dp.toPx(),
                TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium))
        }

        people.forEachIndexed { i, p ->
            val c = pts[i]
            val sel = p.id == selectedId
            drawCircle(if (sel) KRed.Deep else KRed.Blush, 26.dp.toPx(), c)
            drawCircle(KRed.Deep, 26.dp.toPx(), c, style = Stroke((if (sel) 3 else 2).dp.toPx()))
            label(
                measurer,
                p.initials,
                c.x,
                c.y - 6.dp.toPx(),
                TextStyle(
                    color = if (sel) Color.White else KRed.Ink,
                    fontSize = if (sel) 14.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            if (sel) {
                roles[p.id]?.let {
                    label(
                        measurer,
                        it,
                        c.x,
                        c.y + 34.dp.toPx(),
                        TextStyle(color = KRed.Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium),
                    )
                }
            }
        }
    }
}

private fun DrawScope.label(measurer: TextMeasurer, text: String, x: Float, y: Float, style: TextStyle) {
    val r = measurer.measure(text, style)
    drawText(r, topLeft = Offset(x - r.size.width / 2f, y))
}

private fun distToSegment(p: Offset, a: Offset, b: Offset): Float {
    val abx = b.x - a.x
    val aby = b.y - a.y
    val len2 = abx * abx + aby * aby
    val t = if (len2 == 0f) 0f else (((p.x - a.x) * abx + (p.y - a.y) * aby) / len2).coerceIn(0f, 1f)
    return (p - Offset(a.x + t * abx, a.y + t * aby)).getDistance()
}
