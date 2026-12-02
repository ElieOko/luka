package elieoko.mobile.luka.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import elieoko.mobile.luka.domain.model.City
import elieoko.mobile.luka.domain.model.CongoCatalog
import elieoko.mobile.luka.domain.model.HomeFeed
import elieoko.mobile.luka.domain.model.JobOffer
import elieoko.mobile.luka.domain.model.NetworkMatch
import elieoko.mobile.luka.domain.model.TradeChip
import elieoko.mobile.luka.domain.model.UserProfile
import elieoko.mobile.luka.domain.model.ValueChain
import elieoko.mobile.luka.domain.repository.CatalogRepository
import elieoko.mobile.luka.domain.repository.SessionRepository
import elieoko.mobile.luka.domain.usecase.OfferFilters
import elieoko.mobile.luka.domain.usecase.applyFilters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val profile: UserProfile? = null,
    val feed: HomeFeed? = null,
    val liveOffer: JobOffer? = null,
    val query: String = "",
    val filters: OfferFilters = OfferFilters(),
    val previewOffers: List<JobOffer> = emptyList(),
    val allOffers: List<JobOffer> = emptyList(),
    val cities: List<City> = CongoCatalog.cities,
    val trades: List<TradeChip> = TradeChip.fromLocal(),
    val refreshing: Boolean = false,
    val network: List<NetworkMatch> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val sessions: SessionRepository,
    private val catalog: CatalogRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val live = MutableStateFlow<JobOffer?>(null)
    private val filters = MutableStateFlow(OfferFilters())
    private val cities = MutableStateFlow(CongoCatalog.cities)
    private val trades = MutableStateFlow(TradeChip.fromLocal())
    private val refreshing = MutableStateFlow(false)

    val state: StateFlow<HomeUiState> = combine(
        sessions.session.filterNotNull(),
        query,
        live,
        filters,
        combine(cities, trades, refreshing) { c, t, r -> Triple(c, t, r) },
    ) { session, q, liveOffer, currentFilters, catalogUi ->
        arrayOf(session, q, liveOffer, currentFilters, catalogUi)
    }
        .flatMapLatest { args ->
            val session = args[0] as elieoko.mobile.luka.domain.model.UserSession
            val q = args[1] as String
            val liveOffer = args[2] as JobOffer?
            val currentFilters = args[3] as OfferFilters
            @Suppress("UNCHECKED_CAST")
            val catalogUi = args[4] as Triple<List<City>, List<TradeChip>, Boolean>
            catalog.observeFeed(session.profile).map { feed ->
                val needle = q.trim()
                var offers = feed.offers.applyFilters(currentFilters)
                if (needle.isNotBlank()) {
                    offers = offers.filter {
                        it.title.contains(needle, true) || it.company.contains(needle, true) || it.city.contains(needle, true)
                    }
                }
                HomeUiState(
                    profile = session.profile,
                    feed = feed.copy(offers = offers),
                    liveOffer = liveOffer,
                    query = q,
                    filters = currentFilters,
                    previewOffers = offers.take(
                        minOf(5, elieoko.mobile.luka.domain.model.LukaEntitlements.offerPreviewLimit(session.profile).coerceAtMost(5)),
                    ),
                    allOffers = offers.take(elieoko.mobile.luka.domain.model.LukaEntitlements.offerPreviewLimit(session.profile)),
                    cities = catalogUi.first,
                    trades = catalogUi.second,
                    refreshing = catalogUi.third,
                    network = ValueChain.matchesFor(session.profile),
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            catalog.observeLiveOffers().collect { live.value = it }
        }
        viewModelScope.launch { loadFromBackend() }
    }

    fun onQuery(value: String) {
        query.value = value
    }

    fun onRegion(id: String?) = filters.update { it.copy(regionId = id, city = null) }
    fun onCity(name: String?) = filters.update { it.copy(city = name) }
    fun onProfession(chip: TradeChip?) = filters.update {
        if (chip == null) it.copy(professionId = null, tradeKey = null)
        else it.copy(professionId = chip.profession.id, tradeKey = chip.key())
    }

    fun resetFilters() {
        filters.value = OfferFilters()
        query.value = ""
    }

    fun refresh() {
        if (refreshing.value) return
        viewModelScope.launch {
            refreshing.value = true
            loadFromBackend()
            refreshing.value = false
        }
    }

    private suspend fun loadFromBackend() {
        runCatching {
            catalog.seedIfNeeded()
            val public = catalog.loadPublicCatalog()
            cities.value = public.cities
            trades.value = public.trades
            catalog.refreshOffers(sessions.current()?.profile)
        }
    }
}
