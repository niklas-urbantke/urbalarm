package de.urbalarm.scanner

import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// CameraX liefert ListenableFutures, so lassen sie sich in Coroutinen abwarten.
internal suspend fun <T> ListenableFuture<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addListener({
        runCatching { get() }
            .onSuccess { cont.resume(it) }
            .onFailure { cont.resumeWithException(it.cause ?: it) }
    }, DirectExecutor)
    cont.invokeOnCancellation { cancel(false) }
}

private object DirectExecutor : Executor {
    override fun execute(command: Runnable) = command.run()
}
