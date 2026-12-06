package de.urbalarm.domain.usecase

import de.urbalarm.domain.location.HomeLocation
import de.urbalarm.domain.lock.LockWindowPolicy
import de.urbalarm.domain.repository.AlarmRepository
import de.urbalarm.domain.repository.HomeLocationRepository
import de.urbalarm.domain.time.TimeSource
import javax.inject.Inject

// Zuhause ändern geht nur außerhalb der Sperrfrist. Sonst könnte man abends ein weit
// entferntes Zuhause eintragen und der Alarm fiele morgens aus.
class HomeLocationEditor @Inject constructor(
    private val home: HomeLocationRepository,
    private val alarms: AlarmRepository,
    private val time: TimeSource,
) {

    suspend fun canChange(): Boolean = !LockWindowPolicy.anyLocked(alarms.getAlarms(), time.now())

    suspend fun set(location: HomeLocation): Boolean {
        if (!canChange()) return false
        home.set(location)
        return true
    }

    suspend fun clear(): Boolean {
        if (!canChange()) return false
        home.clear()
        return true
    }
}
