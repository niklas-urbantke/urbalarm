package de.urbalarm.data.time

import de.urbalarm.domain.time.TimeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.ZonedDateTime
import javax.inject.Inject

class SystemTimeSource @Inject constructor(private val clock: Clock) : TimeSource {

    override fun now(): ZonedDateTime = ZonedDateTime.now(clock)

    override fun ticks(): Flow<ZonedDateTime> = flow {
        while (true) {
            emit(now())
            delay(TICK_INTERVAL_MS)
        }
    }

    private companion object {
        const val TICK_INTERVAL_MS = 15_000L
    }
}
