package de.urbalarm.domain.location

data class GeoPoint(val latitude: Double, val longitude: Double)

// Zuhause für die Standortprüfung. label ist die eingegebene Adresse oder leer.
data class HomeLocation(
    val point: GeoPoint,
    val label: String = "",
    val radiusMeters: Double = DEFAULT_RADIUS_METERS,
) {
    companion object {
        const val DEFAULT_RADIUS_METERS = 1_000.0
    }
}

// Eine Standortmessung zur Weckzeit
data class LocationFix(
    val point: GeoPoint,
    val accuracyMeters: Double,
    val isMock: Boolean,
)
