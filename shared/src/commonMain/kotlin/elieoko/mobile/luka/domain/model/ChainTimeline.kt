package elieoko.mobile.luka.domain.model

data class ChainTimelineEvent(
    val id: String,
    val title: String,
    val detail: String,
    val role: ChainRole,
)

object ChainTimeline {
  private val core = listOf(
      ChainTimelineEvent("e1", "Profil prêt", "Un œuf éclot à 60 %", ChainRole.STEWARD),
      ChainTimelineEvent("e2", "Source · Kolwezi", "Géologie & HSE sur site", ChainRole.SOURCE),
      ChainTimelineEvent("e3", "Flux · Kinshasa", "Douane & last-mile", ChainRole.FLOW),
      ChainTimelineEvent("e4", "Savoir-faire", "Atelier & SNEL", ChainRole.CRAFT),
      ChainTimelineEvent("e5", "Marché diaspora", "Export & marque", ChainRole.MARKET),
      ChainTimelineEvent("e6", "Garde juridique", "Contrats OHADA", ChainRole.STEWARD),
      ChainTimelineEvent("e7", "Orientation MIT", "Filière & premier emploi", ChainRole.STEWARD),
      ChainTimelineEvent("e8", "Pont Matadi", "Corridor portuaire", ChainRole.FLOW),
  )

    fun infiniteFeed(repeat: Int = 5): List<ChainTimelineEvent> =
        buildList {
            repeat(repeat) { round ->
                addAll(core.map { it.copy(id = "${it.id}-$round") })
            }
        }
}