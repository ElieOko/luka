package elieoko.mobile.luka.domain.model

object ChainGeo {
    const val MIN_LAT = -14.0
    const val MAX_LAT = 6.0
    const val MIN_LNG = 12.0
    const val MAX_LNG = 32.0
    const val OSM_ZOOM = 6

    private val cityCoords = mapOf(
        "Kolwezi" to (-10.7167 to 25.4667),
        "Kinshasa" to (-4.3217 to 15.3125),
        "Lubumbashi" to (-11.6647 to 27.4794),
        "Goma" to (-1.678 to 29.221),
        "Kisangani" to (0.5153 to 25.191),
        "Matadi" to (-5.8167 to 13.45),
        "Bruxelles" to (50.8503 to 4.3517),
        "Paris" to (48.8566 to 2.3522),
        "Johannesburg" to (-26.2041 to 28.0473),
    )

    fun coordinates(city: String, diaspora: Boolean): Pair<Double, Double> {
        val hit = cityCoords[city]
        if (hit != null) return hit
        return if (diaspora) 50.0 to 5.0 else -4.32 to 15.31
    }

    fun projectNorm(latitude: Double, longitude: Double): Pair<Float, Float> {
        val clampedLat = latitude.coerceIn(MIN_LAT, MAX_LAT)
        val clampedLng = longitude.coerceIn(MIN_LNG, MAX_LNG)
        val nx = ((clampedLng - MIN_LNG) / (MAX_LNG - MIN_LNG)).toFloat()
        val ny = (1f - ((clampedLat - MIN_LAT) / (MAX_LAT - MIN_LAT)).toFloat())
        return nx to ny
    }

    /** Tuiles OSM (z/x/y) couvrant la RDC — attribution © OpenStreetMap. */
    fun osmTileUrls(): List<String> = listOf(
        tileUrl(6, 33, 30),
        tileUrl(6, 34, 30),
        tileUrl(6, 35, 30),
        tileUrl(6, 33, 31),
        tileUrl(6, 34, 31),
        tileUrl(6, 35, 31),
        tileUrl(6, 33, 32),
        tileUrl(6, 34, 32),
        tileUrl(6, 35, 32),
    )

    fun tileUrl(z: Int, x: Int, y: Int): String =
        "https://tile.openstreetmap.org/$z/$x/$y.png"
}