package elieoko.mobile.luka.valuechain

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import elieoko.mobile.luka.domain.model.ProfileCompleteness
import elieoko.mobile.luka.domain.model.UserProfile
import elieoko.mobile.luka.domain.model.ValueChain
import elieoko.mobile.luka.presentation.theme.LukaRed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun LukaValueChainScreen(
    profile: UserProfile?,
    modifier: Modifier = Modifier,
    scope: CoroutineScope,
    onOpenProfile: () -> Unit = {},
) {
    val nodes = remember { ValueChain.seed() }
    val initialChains = remember { bootstrapStackedChains(nodes) }
    val initialPeople = remember(nodes) { nodesToPeople(nodes) }
    val me = remember(profile) { meFromProfile(profile) }
    val canJoin = ProfileCompleteness.canHatch(profile)

    var chains by remember { mutableStateOf(initialChains) }
    var people by remember { mutableStateOf((initialPeople.values + me).associateBy { it.id }) }
    var selectedChain by remember { mutableStateOf(initialChains.first().id) }
    var relations by remember { mutableStateOf(emptySet<Relation>()) }
    var shape by remember { mutableStateOf(NetworkShape.CIRCLE) }
    var selectedPerson by remember { mutableStateOf<String?>(null) }
    var requested by remember { mutableStateOf(emptySet<String>()) }

    val threshold = 0.6f
    val hatched = chains.coverage() >= threshold
    val members = chains.members()
    val netPeople = members.mapNotNull { (id, _) -> people[id] }
    val roles = members.toMap()
    val recommended = netPeople.zipWithNext { a, b -> Relation.of(a.id, b.id) }.toSet()
    val shown = selectedPerson?.let { people[it] } ?: netPeople.firstOrNull()
    val ownPercent = ProfileCompleteness.percent(profile)

    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            color = Color.White.copy(alpha = 0.96f),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Chaîne de valeur humaine", color = LukaRed, fontWeight = FontWeight.Bold)
                Text(
                    if (canJoin) "Tu peux tenir un maillon — profil à $ownPercent %."
                    else "À ${ProfileCompleteness.HATCH_THRESHOLD} % de profil, tu rejoins la chaîne ($ownPercent %).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!canJoin) {
                    Text(
                        "Compléter mon profil →",
                        color = LukaRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clickable(onClick = onOpenProfile),
                    )
                }
            }
        }

        ValueChainEgg(
            chains = chains,
            people = people,
            selectedId = selectedChain,
            onSelect = { selectedChain = it },
            onLinkClick = { cid, lid ->
                if (!canJoin) {
                    onOpenProfile()
                    return@ValueChainEgg
                }
                val link = chains.first { it.id == cid }.links.first { it.id == lid }
                when (link.personId) {
                    null -> chains = chains.join(cid, lid, me.id)
                    me.id -> chains = chains.leave(cid, lid)
                    else -> selectedPerson = link.personId
                }
            },
            onAddChain = {
                scope.launch {
                    LukaExtraChainCatalog.discover(chains.map { it.id })?.let {
                        chains = chains + it
                        selectedChain = it.id
                    }
                }
            },
            threshold = threshold,
        )

        AnimatedVisibility(hatched) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Réseau de la chaîne", color = KRed.Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NetworkShape.entries.forEach { s ->
                        FilterChip(selected = s == shape, onClick = { shape = s }, label = { Text(s.label) })
                    }
                }
                Text(shape.caption, color = KRed.Ink.copy(alpha = .7f), fontSize = 13.sp)

                ValueChainNetwork(
                    people = netPeople,
                    roles = roles,
                    relations = relations,
                    recommended = recommended,
                    shape = shape,
                    selectedId = shown?.id,
                    onSelect = { selectedPerson = it },
                    onToggleRelation = { r -> relations = if (r in relations) relations - r else relations + r },
                )
                Text(
                    "Touche un trait pour établir ou retirer une relation, un profil pour ouvrir sa fiche.",
                    color = KRed.Ink.copy(alpha = .7f),
                    fontSize = 13.sp,
                )

                shown?.let { p ->
                    val viewer = viewerModeFor(profile, p)
                    ProfileCard(
                        person = p,
                        roleLabel = roles[p.id] ?: p.roleHint,
                        viewer = viewer,
                        onToggleShare = { f ->
                            if (p.id != "me") return@ProfileCard
                            val shared = if (f in p.shared) p.shared - f else p.shared + f
                            people = people + (p.id to p.copy(shared = shared))
                        },
                        onContactRequest = { requested = requested + p.id },
                        requestSent = p.id in requested,
                    )
                }
            }
        }
    }
}