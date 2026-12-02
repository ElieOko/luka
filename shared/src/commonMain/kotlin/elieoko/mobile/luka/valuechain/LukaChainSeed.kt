package elieoko.mobile.luka.valuechain

import elieoko.mobile.luka.domain.model.ChainRole
import elieoko.mobile.luka.domain.model.NetworkNode
import elieoko.mobile.luka.domain.model.ProfileCompleteness
import elieoko.mobile.luka.domain.model.UserProfile
import elieoko.mobile.luka.domain.model.ValueChain

private val LINK_LABELS = listOf(
    ChainRole.SOURCE to "Matières & ressources",
    ChainRole.CRAFT to "Savoir-faire",
    ChainRole.FLOW to "Flux & logistique",
    ChainRole.MARKET to "Marché & demande",
    ChainRole.STEWARD to "Gouvernance",
    ChainRole.CRAFT to "Outils numériques",
)

fun bootstrapStackedChains(nodes: List<NetworkNode> = ValueChain.seed()): List<StackedChain> {
    val byRole = nodes.groupBy { it.chainRole }
    val craftPool = byRole[ChainRole.CRAFT].orEmpty().filter { it.hatchable }
    val links = LINK_LABELS.mapIndexed { i, (role, label) ->
        val holder = when (role) {
            ChainRole.CRAFT -> if (label.contains("numérique")) craftPool.getOrNull(1) else craftPool.firstOrNull()
            else -> byRole[role]?.firstOrNull { it.hatchable }
        }
        ChainLink(
            id = "l$i",
            label = label,
            personId = holder?.id,
            status = if (holder != null) LinkStatus.CONFIRMED else LinkStatus.SUGGESTED,
        )
    }
    return listOf(StackedChain("rdc", "Chaîne de valeur RDC", links))
}

fun nodesToPeople(nodes: List<NetworkNode>): Map<String, VcPerson> =
    nodes.associate { node ->
        node.id to VcPerson(
            id = node.id,
            name = node.displayName,
            zone = node.city,
            contacts = mapOf(Field.EMAIL to "${node.firstName.lowercase()}@luka.cd"),
            shared = if (node.hatchable) setOf(Field.EMAIL) else emptySet(),
            roleHint = node.chainRole.title,
            knowsHow = node.knowsHow,
        )
    }

fun meFromProfile(profile: UserProfile?): VcPerson {
    val name = profile?.displayName?.ifBlank { null } ?: "Moi"
    val zone = profile?.cityName?.ifBlank { null } ?: "RDC"
    val email = profile?.email?.takeIf { it.isNotBlank() }
    return VcPerson(
        id = "me",
        name = name,
        zone = zone,
        contacts = buildMap { email?.let { put(Field.EMAIL, it) } },
        shared = if (email != null) setOf(Field.EMAIL) else emptySet(),
        roleHint = profile?.profession?.title ?: "Profil",
        knowsHow = "Complète ton profil pour rejoindre un maillon de la chaîne.",
    )
}

fun viewerModeFor(profile: UserProfile?, person: VcPerson): ViewerMode {
    if (person.id == "me") return ViewerMode.OWNER
  val myCity = profile?.cityName?.trim()?.lowercase()
    val theirCity = person.zone.trim().lowercase()
    return if (!myCity.isNullOrBlank() && myCity == theirCity) ViewerMode.SAME_ZONE else ViewerMode.OTHER_ZONE
}

fun hatchThresholdForProfile(profile: UserProfile?): Float =
    if (ProfileCompleteness.canHatch(profile)) 0.6f else 0.8f

object LukaExtraChainCatalog : ValueChainCatalog {
  private val diasporaLabels = listOf(
        "Repérage diaspora",
        "Mentorat",
        "Contrat",
        "Transfert de compétence",
        "Suivi terrain",
        "Impact",
    )

    override suspend fun discover(alreadyStacked: List<String>): StackedChain? {
        if ("diaspora" in alreadyStacked) return null
        val diaspora = ValueChain.seed().filter { it.diaspora && it.hatchable }
        val links = diasporaLabels.mapIndexed { i, label ->
            val holder = diaspora.getOrNull(i)
            ChainLink(
                id = "d$i",
                label = label,
                personId = holder?.id,
                status = if (holder != null) LinkStatus.CONFIRMED else LinkStatus.SUGGESTED,
            )
        }
        return StackedChain("diaspora", "Pont diaspora ↔ RDC", links)
    }
}