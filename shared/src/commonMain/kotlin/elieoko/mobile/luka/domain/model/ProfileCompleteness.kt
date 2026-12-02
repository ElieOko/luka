package elieoko.mobile.luka.domain.model

object ProfileCompleteness {
    const val HATCH_THRESHOLD = 60

    fun checks(profile: UserProfile?): List<Pair<String, Boolean>> {
        val learner = profile?.isLearner == true
        return buildList {
            add("Nom" to !profile?.displayName.isNullOrBlank())
            add("Ville" to !profile?.cityName.isNullOrBlank())
            add("Métier" to (profile?.profession != null || profile?.tradeTitle?.isNotBlank() == true))
            add("E-mail" to (profile?.email?.contains("@") == true))
            if (!learner) add("CV" to (profile?.cvFileName?.isNotBlank() == true))
        }
    }

    fun filledCount(profile: UserProfile?): Int = checks(profile).count { it.second }

    fun totalCount(profile: UserProfile?): Int = checks(profile).size

    fun percent(profile: UserProfile?): Int {
        val raw = rawPercent(profile)
        return if (profile?.profileCompleted == true) 100 else raw
    }

    fun canHatch(percent: Int): Boolean = percent >= HATCH_THRESHOLD

    fun canHatch(profile: UserProfile?): Boolean = canHatch(percent(profile))

    private fun rawPercent(profile: UserProfile?): Int {
        val items = checks(profile)
        if (items.isEmpty()) return 0
        return ((items.count { it.second }.toFloat() / items.size) * 100f).toInt()
    }
}
