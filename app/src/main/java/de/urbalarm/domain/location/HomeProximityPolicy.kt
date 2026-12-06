package de.urbalarm.domain.location

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// Fällt der Alarm aus, weil man nicht zu Hause ist? Nur wenn das sicher feststeht. Jeder Zweifel,
// ob fehlender Standort, zu ungenau oder vorgetäuscht, führt zum normalen Klingeln.
object HomeProximityPolicy {

    enum class Decision { Ring, SkipAway }

    // Ungenauere Messungen taugen nicht als Beweis für "weit weg"
    const val MAX_ACCURACY_METERS = 500.0

    private const val EARTH_RADIUS_METERS = 6_371_000.0

    fun decide(home: HomeLocation?, fix: LocationFix?): Decision {
        if (home == null || fix == null || fix.isMock || fix.accuracyMeters > MAX_ACCURACY_METERS) return Decision.Ring
        // Auch mit der Messungenauigkeit zugunsten von "zu Hause" muss man draußen sein
        val surelyOutside = distanceMeters(home.point, fix.point) - fix.accuracyMeters > home.radiusMeters
        return if (surelyOutside) Decision.SkipAway else Decision.Ring
    }

    // Haversine-Formel, genau genug für Entfernungen in der Größenordnung von Kilometern
    fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return 2 * EARTH_RADIUS_METERS * asin(sqrt(h))
    }
}
