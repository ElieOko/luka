package elieoko.mobile.luka.valuechain

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val ChipW = 132.dp
private val ChipH = 34.dp

@Composable
fun ValueChainEgg(
    chains: List<StackedChain>,
    people: Map<String, VcPerson>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onLinkClick: (chainId: String, linkId: String) -> Unit,
    modifier: Modifier = Modifier,
    onAddChain: (() -> Unit)? = null,
    threshold: Float = 0.8f,
) {
    val coverage = chains.coverage()
    val selected = chains.firstOrNull { it.id == selectedId } ?: chains.firstOrNull()

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.35f)) {
            if (selected != null) {
                Canvas(Modifier.fillMaxSize()) {
                    selected.links.forEachIndexed { i, link ->
                        val p = ringPoint(i, selected.links.size, size.width, size.height, ChipW.toPx(), ChipH.toPx())
                        drawLine(
                            color = if (link.covered) KRed.Bright else KRed.Rose,
                            start = center, end = p,
                            strokeWidth = (if (link.covered) 2f + coverage * 4f else 1.5f).dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = if (link.covered) null else PathEffect.dashPathEffect(floatArrayOf(10f, 12f)),
                        )
                    }
                }
            }
            VcHatchingEgg(coverage, threshold, Modifier.align(Alignment.Center).fillMaxHeight(0.6f).aspectRatio(0.82f))
            if (selected != null) {
                EllipseRing(Modifier.fillMaxSize()) {
                    selected.links.forEach { link ->
                        LinkChip(link, link.personId?.let { people[it] }) { onLinkClick(selected.id, link.id) }
                    }
                }
            }
        }
        Text(
            "Chaîne de valeur couverte : ${(coverage * 100).roundToInt()} %",
            color = KRed.Ink, fontWeight = FontWeight.Medium,
        )
        StackedChainPicker(chains, selectedId, onSelect, onAddChain)
    }
}

// ───────── Œuf qui éclot ─────────
@Composable
fun VcHatchingEgg(coverage: Float, threshold: Float, modifier: Modifier = Modifier) {
    val hatched = coverage >= threshold
    val hatch by animateFloatAsState(
        if (hatched) 1f else 0f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow), label = "hatch",
    )
    val phase by rememberInfiniteTransition(label = "wobble").animateFloat(
        0f, (2 * PI).toFloat(), infiniteRepeatable(tween(350, easing = LinearEasing)), label = "phase",
    )
    val amp = if (coverage > 0.3f && !hatched) coverage * coverage * 7f else 0f
    val crack = ((coverage - 0.45f) / 0.35f).coerceIn(0f, 1f) * (1f - hatch)

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val edge = Stroke(w * .02f, join = StrokeJoin.Round)
        rotate(degrees = sin(phase) * amp, pivot = Offset(w / 2, h * .96f)) {
            drawCircle(KRed.Blush, w * (.09f + .11f * hatch), Offset(w / 2, h * (.68f - .30f * hatch)))
            drawPath(bottomShell(w, h), KRed.Bright)
            drawPath(bottomShell(w, h), KRed.Deep, style = edge)
            withTransform({
                translate(-w * .25f * hatch, -h * .2f * hatch)
                rotate(-40f * hatch, Offset(w / 2, h * .55f))
            }) {
                drawPath(topShell(w, h), KRed.Bright)
                drawPath(topShell(w, h), KRed.Deep, style = edge)
            }
            drawPath(crackPath(w, h), Color.White, alpha = crack, style = Stroke(w * .015f, cap = StrokeCap.Round))
        }
    }
}

private fun topShell(w: Float, h: Float) = Path().apply {
    moveTo(w * .05f, h * .55f)
    cubicTo(w * .05f, h * .28f, w * .25f, h * .04f, w * .5f, h * .04f)
    cubicTo(w * .75f, h * .04f, w * .95f, h * .28f, w * .95f, h * .55f)
    lineTo(w * .80f, h * .62f); lineTo(w * .68f, h * .53f); lineTo(w * .52f, h * .64f)
    lineTo(w * .36f, h * .53f); lineTo(w * .22f, h * .62f)
    close()
}

private fun bottomShell(w: Float, h: Float) = Path().apply {
    moveTo(w * .05f, h * .55f)
    lineTo(w * .22f, h * .62f); lineTo(w * .36f, h * .53f); lineTo(w * .52f, h * .64f)
    lineTo(w * .68f, h * .53f); lineTo(w * .80f, h * .62f); lineTo(w * .95f, h * .55f)
    cubicTo(w * .95f, h * .80f, w * .75f, h * .96f, w * .5f, h * .96f)
    cubicTo(w * .25f, h * .96f, w * .05f, h * .80f, w * .05f, h * .55f)
    close()
}

private fun crackPath(w: Float, h: Float) = Path().apply {
    moveTo(w * .22f, h * .62f); relativeLineTo(-w * .05f, h * .07f); relativeLineTo(w * .04f, h * .08f)
    moveTo(w * .80f, h * .62f); relativeLineTo(w * .06f, h * .08f)
    moveTo(w * .36f, h * .53f); relativeLineTo(-w * .05f, -h * .15f); relativeLineTo(w * .07f, -h * .08f)
    moveTo(w * .68f, h * .53f); relativeLineTo(w * .06f, -h * .17f); relativeLineTo(-w * .05f, -h * .08f)
}

// ───────── Anneau elliptique : fonctionne pour N maillons ─────────
private fun ringPoint(i: Int, n: Int, w: Float, h: Float, cw: Float, ch: Float): Offset {
    val a = -PI / 2 + 2 * PI * i / n
    return Offset((w / 2f + (w - cw) / 2f * cos(a)).toFloat(), (h / 2f + (h - ch) / 2f * sin(a)).toFloat())
}

@Composable
private fun EllipseRing(modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, c ->
        val cw = ChipW.toPx()
        val ch = ChipH.toPx()
        val placeables = measurables.map { it.measure(Constraints.fixed(cw.roundToInt(), ch.roundToInt())) }
        layout(c.maxWidth, c.maxHeight) {
            placeables.forEachIndexed { i, p ->
                val pt = ringPoint(i, placeables.size, c.maxWidth.toFloat(), c.maxHeight.toFloat(), cw, ch)
                p.place((pt.x - p.width / 2f).roundToInt(), (pt.y - p.height / 2f).roundToInt())
            }
        }
    }
}

@Composable
private fun LinkChip(link: ChainLink, person: VcPerson?, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val look = if (link.covered) Modifier.background(KRed.Deep, shape)
    else Modifier.drawBehind {
        drawRoundRect(
            KRed.Rose, cornerRadius = CornerRadius(size.height / 2),
            style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))),
        )
    }
    Box(Modifier.size(ChipW, ChipH)) {
        Box(Modifier.matchParentSize().clip(shape).then(look).clickable(onClick = onClick), Alignment.Center) {
            Text(
                (if (link.covered) "" else "+ ") + link.label,
                color = if (link.covered) Color.White else KRed.Deep,
                fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1,
            )
        }
        if (link.covered && person != null) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(6.dp, (-8).dp).size(22.dp)
                    .clip(CircleShape).background(KRed.Blush).border(1.5.dp, KRed.Deep, CircleShape),
                Alignment.Center,
            ) { Text(person.initials, color = KRed.Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium) }
        }
    }
}

// ───────── Pile de chaînes ─────────
@Composable
private fun StackedChainPicker(chains: List<StackedChain>, selectedId: String, onSelect: (String) -> Unit, onAdd: (() -> Unit)?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chains.forEach { c ->
            val done = c.links.count { it.covered }
            val sel = c.id == selectedId
            val shape = RoundedCornerShape(12.dp)
            Row(
                Modifier.fillMaxWidth().clip(shape)
                    .background(if (sel) KRed.Blush else Color.Transparent)
                    .border(if (sel) 2.dp else 1.dp, if (sel) KRed.Bright else KRed.Rose, shape)
                    .clickable { onSelect(c.id) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(c.name, Modifier.weight(1f), color = KRed.Ink, fontWeight = FontWeight.Medium)
                LinearProgressIndicator(
                    progress = { done / c.links.size.toFloat() },
                    modifier = Modifier.width(80.dp), color = KRed.Bright, trackColor = KRed.Rose,
                )
                Text("$done/${c.links.size}", color = KRed.Ink, fontSize = 12.sp)
            }
        }
        onAdd?.let { OutlinedButton(onClick = it) { Text("Ajouter une chaîne", color = KRed.Deep) } }
    }
}
