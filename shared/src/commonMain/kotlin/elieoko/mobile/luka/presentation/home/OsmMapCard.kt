package elieoko.mobile.luka.presentation.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import elieoko.mobile.luka.domain.model.ChainGeo
import elieoko.mobile.luka.domain.model.NetworkMatch
import elieoko.mobile.luka.domain.model.NetworkNode
import elieoko.mobile.luka.presentation.theme.LukaRed
import elieoko.mobile.luka.presentation.theme.LukaWine

@Composable
fun OsmMapCard(
    matches: List<NetworkMatch>,
    hatchedIds: Set<String>,
    selectedId: String?,
    onSelect: (NetworkNode) -> Unit,
    onHatch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var fullscreen by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationZ = -1.8f
                cameraDistance = 14f * density
            },
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(0.08f),
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Carte OpenStreetMap · RDC",
                    color = Color.White.copy(0.9f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                )
                IconButton(onClick = { fullscreen = true }) {
                    Icon(Icons.Outlined.Fullscreen, contentDescription = "Plein écran", tint = Color.White)
                }
            }
            MapBody(
                matches = matches,
                hatchedIds = hatchedIds,
                selectedId = selectedId,
                onSelect = onSelect,
                onHatch = onHatch,
                height = 400.dp,
            )
            ChainTimelineRow(Modifier.padding(top = 10.dp))
            Text(
                "© OpenStreetMap",
                color = Color.White.copy(0.45f),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
            )
        }
    }

    if (fullscreen) {
        Dialog(
            onDismissRequest = { fullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(LukaWine, Color(0xFF14080A))))
                    .padding(16.dp),
            ) {
                MapBody(
                    matches = matches,
                    hatchedIds = hatchedIds,
                    selectedId = selectedId,
                    onSelect = onSelect,
                    onHatch = onHatch,
                    height = null,
                    modifier = Modifier.fillMaxSize().padding(bottom = 48.dp),
                )
                Text(
                    "Projection plein écran — maillons & ponts diaspora",
                    color = Color.White.copy(0.85f),
                    modifier = Modifier.align(Alignment.BottomStart),
                )
                IconButton(onClick = { fullscreen = false }, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(Icons.Outlined.Fullscreen, contentDescription = "Fermer", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun MapBody(
    matches: List<NetworkMatch>,
    hatchedIds: Set<String>,
    selectedId: String?,
    onSelect: (NetworkNode) -> Unit,
    onHatch: (String) -> Unit,
    height: androidx.compose.ui.unit.Dp?,
    modifier: Modifier = Modifier,
) {
    val tiles = remember { ChainGeo.osmTileUrls() }
    Box(
        modifier
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height) else Modifier)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, Color.White.copy(0.14f), RoundedCornerShape(22.dp)),
    ) {
        Column(Modifier.fillMaxSize()) {
            tiles.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    row.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            modifier = Modifier.weight(1f).fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    if (row.size < 3) repeat(3 - row.size) { Box(Modifier.weight(1f)) }
                }
            }
        }
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x8814080A), Color(0xCC14080A)),
                    ),
                ),
        )
        Canvas(Modifier.matchParentSize()) {
            val link = matches.filter { it.node.hatchable || it.node.id in hatchedIds }
            link.take(6).forEachIndexed { i, a ->
                val b = link.getOrNull((i + 2) % link.size) ?: return@forEachIndexed
                val (ax, ay) = ChainGeo.projectNorm(a.node.latitude, a.node.longitude)
                val (bx, by) = ChainGeo.projectNorm(b.node.latitude, b.node.longitude)
                val start = androidx.compose.ui.geometry.Offset(ax * size.width, ay * size.height)
                val end = androidx.compose.ui.geometry.Offset(bx * size.width, by * size.height)
                val path = Path().apply {
                    moveTo(start.x, start.y)
                    quadraticBezierTo(
                        (start.x + end.x) / 2f,
                        (start.y + end.y) / 2f - 24f,
                        end.x,
                        end.y,
                    )
                }
                drawPath(path, Color.White.copy(0.18f), style = Stroke(2f, cap = StrokeCap.Round))
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            matches.forEach { match ->
                val node = match.node
                val (nx, ny) = ChainGeo.projectNorm(node.latitude, node.longitude)
                val eggW = 64.dp
                val eggH = 84.dp
                val glow = node.id == selectedId
                HatchingEgg(
                    node = node,
                    hatched = node.id in hatchedIds,
                    onClick = {
                        onSelect(node)
                        if (node.hatchable) onHatch(node.id)
                    },
                    modifier = Modifier
                        .offset(x = maxWidth * nx - eggW / 2, y = maxHeight * ny - eggH / 2)
                        .size(eggW, eggH)
                        .then(
                            if (glow) Modifier.border(2.dp, LukaRed, RoundedCornerShape(20.dp)) else Modifier,
                        ),
                )
            }
        }
    }
}