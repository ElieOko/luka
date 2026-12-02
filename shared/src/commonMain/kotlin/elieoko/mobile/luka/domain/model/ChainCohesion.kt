package elieoko.mobile.luka.domain.model

enum class CohesionLevel(
    val label: String,
    val opportunity: String,
) {
    STRONG("Bonne cohésion", "Opportunité : lancer un binôme ou un projet pilote cette semaine."),
    GROWING("Relation à renforcer", "Complétez un maillon (ville, métier, preuve) puis reconnectez."),
    WEAK("À structurer", "Un échange de 15 minutes avant de formaliser une collaboration."),
}

object ChainCohesion {
    fun level(score: Int): CohesionLevel = when {
        score >= 72 -> CohesionLevel.STRONG
        score >= 48 -> CohesionLevel.GROWING
        else -> CohesionLevel.WEAK
    }
}