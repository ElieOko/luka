package elieoko.mobile.luka.valuechain

enum class Field(val label: String) { TIKTOK("TikTok"), WHATSAPP("WhatsApp"), EMAIL("E-mail") }

enum class ViewerMode(val label: String) {
    OWNER("Mon profil"),
    SAME_ZONE("Membre de ma zone"),
    OTHER_ZONE("Membre d'une autre zone"),
}

enum class LinkStatus { SUGGESTED, REQUESTED, CONFIRMED }

data class VcPerson(
    val id: String,
    val name: String,
    val zone: String,
    val contacts: Map<Field, String> = emptyMap(),
    val shared: Set<Field> = emptySet(),
    val roleHint: String = "",
    val knowsHow: String = "",
) {
    val initials: String get() = name.take(2).uppercase()
}

data class ChainLink(
    val id: String,
    val label: String,
    val personId: String? = null,
    val status: LinkStatus = LinkStatus.SUGGESTED,
) {
    val covered: Boolean get() = personId != null && status == LinkStatus.CONFIRMED
}

data class StackedChain(val id: String, val name: String, val links: List<ChainLink>)

class Relation private constructor(val a: String, val b: String) {
    override fun equals(other: Any?) = other is Relation && other.a == a && other.b == b
    override fun hashCode() = 31 * a.hashCode() + b.hashCode()

    companion object {
        fun of(x: String, y: String) = if (x < y) Relation(x, y) else Relation(y, x)
    }
}

interface ValueChainCatalog {
    suspend fun discover(alreadyStacked: List<String>): StackedChain?
}

fun List<StackedChain>.coverage(): Float {
    val all = flatMap { it.links }
    return if (all.isEmpty()) 0f else all.count { it.covered } / all.size.toFloat()
}

fun List<StackedChain>.join(chainId: String, linkId: String, personId: String) = map { c ->
    if (c.id != chainId) c
    else c.copy(links = c.links.map {
        if (it.id == linkId) it.copy(personId = personId, status = LinkStatus.CONFIRMED) else it
    })
}

fun List<StackedChain>.leave(chainId: String, linkId: String) = map { c ->
    if (c.id != chainId) c
    else c.copy(links = c.links.map {
        if (it.id == linkId) it.copy(personId = null, status = LinkStatus.SUGGESTED) else it
    })
}

fun List<StackedChain>.members(): List<Pair<String, String>> =
    flatMap { c -> c.links.filter { it.covered }.map { it.personId!! to it.label } }
        .distinctBy { it.first }

fun VcPerson.visibleTo(viewer: ViewerMode): Map<Field, String> = when (viewer) {
    ViewerMode.OWNER -> contacts
    ViewerMode.SAME_ZONE -> contacts.filterKeys { it in shared }
    ViewerMode.OTHER_ZONE -> emptyMap()
}