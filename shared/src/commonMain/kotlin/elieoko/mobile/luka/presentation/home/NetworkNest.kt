package elieoko.mobile.luka.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import elieoko.mobile.luka.domain.model.NetworkMatch
import elieoko.mobile.luka.domain.model.NetworkNode
import elieoko.mobile.luka.domain.model.ProfileCompleteness
import elieoko.mobile.luka.domain.model.UserProfile
import elieoko.mobile.luka.domain.model.ValueChain
import elieoko.mobile.luka.presentation.theme.LukaCream
import elieoko.mobile.luka.presentation.theme.LukaGold
import elieoko.mobile.luka.presentation.theme.LukaMist
import elieoko.mobile.luka.presentation.theme.LukaRed
import elieoko.mobile.luka.presentation.theme.LukaWine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkNest(
    profile: UserProfile?,
    matches: List<NetworkMatch>,
    onOpenProfile: () -> Unit = {},
) {
    val ownPercent = ProfileCompleteness.percent(profile)
    val ownReady = ProfileCompleteness.canHatch(ownPercent)
    var selected by remember { mutableStateOf<NetworkNode?>(null) }
    var hatchedIds by remember { mutableStateOf(setOf<String>()) }
    val sheetNode = selected
    val related = remember(sheetNode) { sheetNode?.let { ValueChain.relatedTo(it) }.orEmpty() }

    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = 0.96f)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Chaîne de valeur humaine", color = LukaRed, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                Text(
                    if (ownReady) "Ton œuf peut éclore — les profils prêts montrent ce qu’ils savent faire."
                    else "À ${ProfileCompleteness.HATCH_THRESHOLD} % de profil, un œuf éclot. Le tien est à $ownPercent %.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { ownPercent / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = LukaRed,
                    trackColor = LukaMist,
                )
                Text(
                    if (ownReady) "Prêt à être mis en relation."
                    else "Complète nom, ville, métier, e-mail${if (profile?.isLearner == true) "" else ", CV"} pour entrer dans la chaîne.",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (ownReady) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(440.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF5A1420), LukaWine, Color(0xFF14080A)),
                        radius = 900f,
                    ),
                )
                .border(1.dp, Color.White.copy(0.12f), RoundedCornerShape(28.dp)),
        ) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
                    .size(220.dp, 70.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x33210A0C)),
            )
            Text(
                "Touche un œuf pour l’éclore",
                color = Color.White.copy(0.72f),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp),
            )
            BoxWithConstraints(Modifier.fillMaxSize().padding(top = 28.dp, start = 8.dp, end = 8.dp, bottom = 8.dp)) {
                matches.forEach { match ->
                    val node = match.node
                    val eggW = 72.dp
                    val eggH = 92.dp
                    HatchingEgg(
                        node = node,
                        hatched = node.id in hatchedIds,
                        onClick = {
                            selected = node
                            if (node.hatchable) {
                                hatchedIds = hatchedIds + node.id
                            }
                        },
                        modifier = Modifier
                            .offset(
                                x = (maxWidth * node.x) - eggW / 2,
                                y = (maxHeight * node.y) - eggH / 2,
                            )
                            .size(eggW, eggH),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            LegendDot(LukaGold, "Prêt à éclore")
            LegendDot(Color.White.copy(0.55f), "Encore incubé")
        }
    }

    if (sheetNode != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selected = null },
            sheetState = sheetState,
            containerColor = LukaCream,
            tonalElevation = 0.dp,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (sheetNode.hatchable) {
                    HatchedProfile(sheetNode, related)
                } else {
                    IncubatingProfile(sheetNode, ownPercent, onOpenProfile)
                }
            }
        }
    }
}

@Composable
private fun HatchedProfile(node: NetworkNode, related: List<NetworkMatch>) {
    Text("Éclosion", color = LukaRed, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
    Text(node.displayName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
    Text(node.placeLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Surface(shape = RoundedCornerShape(16.dp), color = LukaMist) {
        Text(
            "${node.profession.emoji}  ${node.profession.title} · ${node.chainRole.title}",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            fontWeight = FontWeight.SemiBold,
        )
    }
    Text("Ce que ${node.firstName} sait faire", fontWeight = FontWeight.Bold)
    Text(node.knowsHow, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        node.skills.forEach { skill ->
            Surface(shape = RoundedCornerShape(99.dp), color = Color.White) {
                Text(skill, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Text("Mise en relation", fontWeight = FontWeight.Bold)
    Text(
        "Des profils qui complètent la chaîne — pas un clone, un maillon.",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
    related.forEach { match ->
        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(match.node.displayName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${match.score} %", color = LukaRed, fontWeight = FontWeight.Bold)
                }
                Text(
                    "${match.node.profession.title} · ${match.node.placeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(match.reason, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun IncubatingProfile(node: NetworkNode, ownPercent: Int, onOpenProfile: () -> Unit) {
    Text("Encore incubé", color = LukaRed, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
    Text(node.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
    Text(
        "Ce profil est à ${node.completenessPercent} %. L’œuf n’éclot qu’à partir de ${ProfileCompleteness.HATCH_THRESHOLD} %.",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    LinearProgressIndicator(
        progress = { node.completenessPercent / 100f },
        modifier = Modifier.fillMaxWidth(),
        color = LukaRed,
        trackColor = LukaMist,
    )
    Text(
        "On ne voit pas encore le savoir-faire. La chaîne se construit quand les comptes sont assez complets.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (!ProfileCompleteness.canHatch(ownPercent)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = LukaRed,
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenProfile),
        ) {
            Text(
                "Compléter mon profil ($ownPercent %)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, color = Color.White.copy(0.85f), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun HomeViewSwitch(
    nest: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SwitchChip("Radar", selected = !nest, modifier = Modifier.weight(1f)) { onChange(false) }
        SwitchChip("Chaîne", selected = nest, modifier = Modifier.weight(1f)) { onChange(true) }
    }
}

@Composable
private fun SwitchChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (selected) Color.White else Color.Transparent,
        modifier = modifier.height(36.dp).clickable(onClick = onClick),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                label,
                fontWeight = FontWeight.Bold,
                color = if (selected) LukaRed else Color.White.copy(0.88f),
            )
        }
    }
}

