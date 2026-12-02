package elieoko.mobile.luka.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import elieoko.mobile.luka.domain.model.EggTone
import elieoko.mobile.luka.domain.model.NetworkNode
import elieoko.mobile.luka.presentation.theme.LukaGold
import elieoko.mobile.luka.presentation.theme.LukaRed
import kotlin.math.PI
import kotlin.math.sin

private data class EggPalette(
    val light: Color,
    val mid: Color,
    val deep: Color,
    val speckle: Color,
    val shine: Color,
)

private fun EggTone.palette(): EggPalette = when (this) {
    EggTone.CREAM -> EggPalette(Color(0xFFFFF6EA), Color(0xFFF3D5B5), Color(0xFFD9A06A), Color(0xFFB56A3C), Color.White)
    EggTone.BLUSH -> EggPalette(Color(0xFFFFE4E0), Color(0xFFF4B7B0), Color(0xFFC45C5A), Color(0xFF8E2F36), Color.White)
    EggTone.GOLD -> EggPalette(Color(0xFFFFF1C9), Color(0xFFE8B86D), Color(0xFFB57A2A), Color(0xFF7A4A12), Color(0xFFFFF8E6))
    EggTone.WINE -> EggPalette(Color(0xFFF6D5D8), Color(0xFFC45C68), Color(0xFF7A1020), Color(0xFF3D0710), Color(0xFFFFE8EA))
    EggTone.IVORY -> EggPalette(Color(0xFFFFFBF3), Color(0xFFE8DCC8), Color(0xFFC4B496), Color(0xFF8A7760), Color.White)
    EggTone.SPECKLED -> EggPalette(Color(0xFFF8E6D4), Color(0xFFDDB892), Color(0xFFA56B48), Color(0xFF5C3317), Color(0xFFFFF4E8))
}

@Composable
fun HatchingEgg(
    node: NetworkNode,
    hatched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = remember(node.eggTone) { node.eggTone.palette() }
    val crack = remember { Animatable(if (hatched) 1f else 0f) }
    val split = remember { Animatable(if (hatched) 1f else 0f) }
    val pulse by rememberInfiniteTransition(label = "egg-pulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "egg-float",
    )

    LaunchedEffect(hatched) {
        if (hatched) {
            crack.snapTo(0f)
            split.snapTo(0f)
            crack.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
            split.animateTo(1f, tween(640, easing = FastOutSlowInEasing))
        } else {
            crack.snapTo(0f)
            split.snapTo(0f)
        }
    }

    val lift = if (hatched) 0f else sin(pulse * PI.toFloat()) * 5f
    val glow = if (node.hatchable && !hatched) 0.22f + pulse * 0.18f else 0.08f
    val scale = if (hatched) 1f else 0.96f + pulse * 0.04f

    Box(
        modifier
            .offset(y = lift.dp)
            .scale(scale)
            .semantics {
                role = Role.Button
                contentDescription = if (node.hatchable) {
                    "Œuf de ${node.displayName}, prêt à éclore"
                } else {
                    "Œuf de ${node.displayName}, profil à ${node.completenessPercent} pour cent"
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawEgg(
                palette = palette,
                hatchable = node.hatchable,
                hatched = hatched,
                crack = crack.value,
                split = split.value,
                glow = glow,
            )
        }
    }
}

private fun DrawScope.eggPath(): Path {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    return Path().apply {
        moveTo(cx, h * 0.09f)
        cubicTo(w * 0.72f, h * 0.11f, w * 0.90f, h * 0.28f, w * 0.91f, h * 0.52f)
        cubicTo(w * 0.92f, h * 0.76f, w * 0.72f, h * 0.94f, cx, h * 0.94f)
        cubicTo(w * 0.28f, h * 0.94f, w * 0.08f, h * 0.76f, w * 0.09f, h * 0.52f)
        cubicTo(w * 0.10f, h * 0.28f, w * 0.28f, h * 0.11f, cx, h * 0.09f)
        close()
    }
}

private fun DrawScope.drawEgg(
    palette: EggPalette,
    hatchable: Boolean,
    hatched: Boolean,
    crack: Float,
    split: Float,
    glow: Float,
) {
    val path = eggPath()
    val cx = size.width / 2f
    val cy = size.height * 0.56f

    drawCircle(
        color = (if (hatchable) LukaRed else palette.deep).copy(alpha = glow),
        radius = size.minDimension * (0.42f + glow * 0.35f),
        center = Offset(cx, cy + 8f),
    )
    drawOval(
        color = Color(0x33000000),
        topLeft = Offset(size.width * 0.22f, size.height * 0.86f),
        size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.10f),
    )

    val open = split
    val topLift = -size.height * 0.16f * open
    val bottomDrop = size.height * 0.10f * open
    val topRot = -16f * open
    val bottomRot = 11f * open

    if (open > 0.35f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF1E4), Color(0xFFE8B86D), LukaRed),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.28f,
            ),
            radius = size.minDimension * 0.22f * open,
            center = Offset(cx, cy),
        )
    }

    withTransform({
        translate(left = -6f * open, top = topLift)
        rotate(topRot, Offset(cx, size.height * 0.38f))
    }) {
        clipPath(Path().apply {
            addRect(
                androidx.compose.ui.geometry.Rect(
                    0f,
                    0f,
                    size.width,
                    size.height * 0.52f,
                ),
            )
        }) {
            paintShell(path, palette, hatchable)
        }
    }

    withTransform({
        translate(left = 5f * open, top = bottomDrop)
        rotate(bottomRot, Offset(cx, size.height * 0.72f))
    }) {
        clipPath(Path().apply {
            addRect(
                androidx.compose.ui.geometry.Rect(
                    0f,
                    size.height * 0.50f,
                    size.width,
                    size.height,
                ),
            )
        }) {
            paintShell(path, palette, hatchable)
        }
    }

    if (!hatched && crack > 0.02f) {
        drawCrack(crack, palette.deep)
    }

    if (!hatchable && open < 0.2f) {
        drawPath(
            path,
            color = Color(0x66FFF8F4),
            style = Fill,
        )
    }
}

private fun DrawScope.paintShell(path: Path, palette: EggPalette, hatchable: Boolean) {
    drawPath(
        path,
        brush = Brush.radialGradient(
            colors = listOf(palette.light, palette.mid, palette.deep),
            center = Offset(size.width * 0.38f, size.height * 0.28f),
            radius = size.maxDimension * 0.72f,
        ),
    )
    drawPath(
        path,
        brush = Brush.verticalGradient(
            colors = listOf(palette.shine.copy(alpha = 0.55f), Color.Transparent),
            startY = size.height * 0.08f,
            endY = size.height * 0.42f,
        ),
    )
    val speckleCount = 14
    for (i in 0 until speckleCount) {
        val px = size.width * (0.28f + ((i * 37) % 40) / 100f)
        val py = size.height * (0.28f + ((i * 53) % 48) / 100f)
        val nx = (px - size.width / 2f) / (size.width * 0.34f)
        val ny = (py - size.height * 0.52f) / (size.height * 0.36f)
        if (nx * nx + ny * ny < 1f) {
            drawCircle(
                color = palette.speckle.copy(alpha = 0.28f + (i % 3) * 0.08f),
                radius = 1.6f + (i % 3),
                center = Offset(px, py),
            )
        }
    }
    drawPath(
        path,
        color = palette.deep.copy(alpha = if (hatchable) 0.35f else 0.22f),
        style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    if (hatchable) {
        drawPath(
            path,
            color = LukaGold.copy(alpha = 0.35f),
            style = Stroke(width = 2.4f),
        )
    }
}

private fun DrawScope.drawCrack(progress: Float, color: Color) {
    val cx = size.width / 2f
    val startY = size.height * 0.16f
    val endY = size.height * (0.16f + 0.48f * progress)
    val crack = Path().apply {
        moveTo(cx, startY)
        var y = startY
        var sign = 1f
        while (y < endY) {
            y += size.height * 0.07f
            lineTo(cx + sign * size.width * 0.08f, y.coerceAtMost(endY))
            sign *= -1f
        }
    }
    drawPath(
        crack,
        color = color.copy(alpha = 0.85f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        crack,
        color = Color.White.copy(alpha = 0.55f),
        style = Stroke(width = 1.1f, cap = StrokeCap.Round),
    )
}
