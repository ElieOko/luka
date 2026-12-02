package elieoko.mobile.luka.domain.model

enum class ChainRole(val title: String, val verb: String) {
    SOURCE("Source", "produit la matière"),
    CRAFT("Savoir-faire", "transforme"),
    FLOW("Flux", "fait circuler"),
    MARKET("Marché", "ouvre la demande"),
    STEWARD("Garde", "sécurise la chaîne"),
}

enum class EggTone {
    CREAM, BLUSH, GOLD, WINE, IVORY, SPECKLED
}

data class NetworkNode(
    val id: String,
    val displayName: String,
    val city: String,
    val placeLabel: String,
    val diaspora: Boolean,
    val profession: Profession,
    val skills: List<String>,
    val knowsHow: String,
    val completenessPercent: Int,
    val chainRole: ChainRole,
    val eggTone: EggTone,
    val x: Float,
    val y: Float,
    val latitude: Double,
    val longitude: Double,
) {
    val hatchable: Boolean get() = ProfileCompleteness.canHatch(completenessPercent)
    val firstName: String get() = displayName.substringBefore(" ").ifBlank { displayName }
}

data class NetworkMatch(
    val node: NetworkNode,
    val score: Int,
    val reason: String,
)

object ValueChain {
    fun roleFor(profession: Profession): ChainRole = when (profession) {
        Profession.MINING, Profession.AGRICULTURE, Profession.ENERGY, Profession.ENVIRONMENT ->
            ChainRole.SOURCE
        Profession.MECHANICS, Profession.ELECTRICITY, Profession.SOFTWARE_ENGINEERING,
        Profession.CIVIL_ENGINEERING, Profession.PLUMBING, Profession.DESIGN,
        Profession.CYBER_SECURITY, Profession.DATA_AI,
        -> ChainRole.CRAFT
        Profession.LOGISTICS, Profession.TRANSPORT, Profession.TELECOM -> ChainRole.FLOW
        Profession.SALES, Profession.MARKETING, Profession.HOSPITALITY,
        Profession.FASHION, Profession.JOURNALISM,
        -> ChainRole.MARKET
        else -> ChainRole.STEWARD
    }

    fun complementary(a: ChainRole, b: ChainRole): Boolean {
        if (a == b) return false
        val order = ChainRole.entries
        val delta = kotlin.math.abs(order.indexOf(a) - order.indexOf(b))
        return delta == 1 || delta == order.lastIndex
    }

    fun similarity(
        node: NetworkNode,
        viewerProfession: Profession?,
        viewerCity: String?,
        viewerDiaspora: Boolean = false,
    ): Pair<Int, String> {
        val viewerRole = viewerProfession?.let(::roleFor)
        var score = 12
        val reasons = mutableListOf<String>()

        if (viewerProfession != null && node.profession == viewerProfession) {
            score += 40
            reasons += "Même métier — vous pouvez vous entraider."
        } else if (viewerProfession != null && node.profession.family == viewerProfession.family) {
            score += 24
            reasons += "Même famille professionnelle (${node.profession.family})."
        }

        if (viewerRole != null && complementary(viewerRole, node.chainRole)) {
            score += 32
            reasons += "Chaîne de valeur : ${viewerRole.title.lowercase()} → ${node.chainRole.title.lowercase()}."
        }

        val sameCity = !viewerCity.isNullOrBlank() && node.city.equals(viewerCity, ignoreCase = true)
        if (sameCity) {
            score += 16
            reasons += "Même ville : ${node.city}."
        }

        if (node.diaspora && !viewerDiaspora) {
            score += 14
            reasons += "Pont diaspora ↔ RDC."
        } else if (!node.diaspora && viewerDiaspora) {
            score += 14
            reasons += "Ancrage local pour un profil diaspora."
        }

        if (reasons.isEmpty()) {
            reasons += "Profil proche dans la chaîne humaine Luka."
        }
        return score.coerceAtMost(100) to reasons.first()
    }

    fun matchesFor(
        viewer: UserProfile?,
        nodes: List<NetworkNode> = seed(),
    ): List<NetworkMatch> {
        val profession = viewer?.profession
        val city = viewer?.cityName
        val diaspora = viewer?.countryCode != null && viewer.countryCode != "CD"
        return nodes
            .map { node ->
                val (score, reason) = similarity(node, profession, city, diaspora)
                NetworkMatch(node, score, reason)
            }
            .sortedWith(compareByDescending<NetworkMatch> { it.node.hatchable }.thenByDescending { it.score })
    }

    fun relatedTo(node: NetworkNode, others: List<NetworkNode> = seed()): List<NetworkMatch> =
        others
            .filter { it.id != node.id }
            .map { other ->
                val (score, reason) = similarity(
                    other,
                    node.profession,
                    node.city,
                    node.diaspora,
                )
                NetworkMatch(other, score, reason)
            }
            .sortedByDescending { it.score }
            .take(3)

    fun seed(): List<NetworkNode> = listOf(
        networkNode(
            id = "amina",
            displayName = "Amina Kalala",
            city = "Kolwezi",
            placeLabel = "Kolwezi · Lualaba",
            diaspora = false,
            profession = Profession.MINING,
            skills = listOf("Géologie", "HSE", "Process minerai"),
            knowsHow = "Lit un gisement, sécurise un site et relie l’extraction aux acheteurs.",
            completenessPercent = 92,
            chainRole = ChainRole.SOURCE,
            eggTone = EggTone.GOLD,
            x = 0.16f,
            y = 0.22f,
        ),
        networkNode(
            id = "patrick",
            displayName = "Patrick Mwamba",
            city = "Kinshasa",
            placeLabel = "Kinshasa · Gombe",
            diaspora = false,
            profession = Profession.LOGISTICS,
            skills = listOf("Last-mile", "Entrepôts", "Douane"),
            knowsHow = "Fait circuler les lots entre mines, ports et villes, sans rupture.",
            completenessPercent = 78,
            chainRole = ChainRole.FLOW,
            eggTone = EggTone.CREAM,
            x = 0.48f,
            y = 0.14f,
        ),
        networkNode(
            id = "grace",
            displayName = "Grace Tshibanda",
            city = "Kinshasa",
            placeLabel = "Kinshasa · Limete",
            diaspora = false,
            profession = Profession.FINANCE,
            skills = listOf("Trésorerie", "Audit", "Fintech"),
            knowsHow = "Structure les paiements et rend une chaîne de valeur bancable.",
            completenessPercent = 88,
            chainRole = ChainRole.STEWARD,
            eggTone = EggTone.BLUSH,
            x = 0.78f,
            y = 0.26f,
        ),
        networkNode(
            id = "jeanluc",
            displayName = "Jean-Luc Nsimba",
            city = "Bruxelles",
            placeLabel = "Diaspora · Bruxelles",
            diaspora = true,
            profession = Profession.SOFTWARE_ENGINEERING,
            skills = listOf("APIs", "Mobile", "Paiements"),
            knowsHow = "Construit les outils numériques qui relient un métier local au marché.",
            completenessPercent = 95,
            chainRole = ChainRole.CRAFT,
            eggTone = EggTone.WINE,
            x = 0.28f,
            y = 0.52f,
        ),
        networkNode(
            id = "sarah",
            displayName = "Sarah Ilunga",
            city = "Lubumbashi",
            placeLabel = "Lubumbashi · Haut-Katanga",
            diaspora = false,
            profession = Profession.HUMAN_RESOURCES,
            skills = listOf("Recrutement", "Formation", "Paie"),
            knowsHow = "Place les bons profils sur les chantiers et dans les bureaux.",
            completenessPercent = 48,
            chainRole = ChainRole.STEWARD,
            eggTone = EggTone.IVORY,
            x = 0.62f,
            y = 0.48f,
        ),
        networkNode(
            id = "david",
            displayName = "David Kasongo",
            city = "Goma",
            placeLabel = "Goma · Nord-Kivu",
            diaspora = false,
            profession = Profession.ELECTRICITY,
            skills = listOf("SNEL", "Solaire", "Bâtiments"),
            knowsHow = "Alimente un site, un atelier ou un entrepôt — le courant de la chaîne.",
            completenessPercent = 71,
            chainRole = ChainRole.CRAFT,
            eggTone = EggTone.SPECKLED,
            x = 0.12f,
            y = 0.78f,
        ),
        networkNode(
            id = "mireille",
            displayName = "Mireille Banza",
            city = "Paris",
            placeLabel = "Diaspora · Paris",
            diaspora = true,
            profession = Profession.MARKETING,
            skills = listOf("Marque", "Export", "Contenu"),
            knowsHow = "Rend un savoir-faire congolais lisible pour un acheteur à l’étranger.",
            completenessPercent = 83,
            chainRole = ChainRole.MARKET,
            eggTone = EggTone.GOLD,
            x = 0.46f,
            y = 0.74f,
        ),
        networkNode(
            id = "olivier",
            displayName = "Olivier Katanga",
            city = "Kisangani",
            placeLabel = "Kisangani · Tshopo",
            diaspora = false,
            profession = Profession.AGRICULTURE,
            skills = listOf("Cacao", "Coopérative", "Qualité"),
            knowsHow = "Organise la production agricole pour qu’elle tienne le marché.",
            completenessPercent = 36,
            chainRole = ChainRole.SOURCE,
            eggTone = EggTone.CREAM,
            x = 0.82f,
            y = 0.68f,
        ),
        networkNode(
            id = "nadia",
            displayName = "Nadia Mbuyi",
            city = "Johannesburg",
            placeLabel = "Diaspora · Johannesburg",
            diaspora = true,
            profession = Profession.LEGAL,
            skills = listOf("Contrats", "OHADA", "Compliance"),
            knowsHow = "Sécurise les accords entre opérateurs, bailleurs et État.",
            completenessPercent = 90,
            chainRole = ChainRole.STEWARD,
            eggTone = EggTone.WINE,
            x = 0.70f,
            y = 0.88f,
        ),
        networkNode(
            id = "herve",
            displayName = "Hervé Lumbala",
            city = "Matadi",
            placeLabel = "Matadi · Kongo-Central",
            diaspora = false,
            profession = Profession.TRANSPORT,
            skills = listOf("Port", "Transit", "Flotte"),
            knowsHow = "Ouvre le corridor Matadi–Kinshasa : le geste qui fait sortir la valeur.",
            completenessPercent = 66,
            chainRole = ChainRole.FLOW,
            eggTone = EggTone.BLUSH,
            x = 0.34f,
            y = 0.92f,
        ),
    )

    private fun networkNode(
        id: String,
        displayName: String,
        city: String,
        placeLabel: String,
        diaspora: Boolean,
        profession: Profession,
        skills: List<String>,
        knowsHow: String,
        completenessPercent: Int,
        chainRole: ChainRole,
        eggTone: EggTone,
        x: Float,
        y: Float,
    ): NetworkNode {
        val (lat, lng) = ChainGeo.coordinates(city, diaspora)
        return NetworkNode(
            id = id,
            displayName = displayName,
            city = city,
            placeLabel = placeLabel,
            diaspora = diaspora,
            profession = profession,
            skills = skills,
            knowsHow = knowsHow,
            completenessPercent = completenessPercent,
            chainRole = chainRole,
            eggTone = eggTone,
            x = x,
            y = y,
            latitude = lat,
            longitude = lng,
        )
    }
}
