package de.urbalarm.guard

import de.urbalarm.guard.LockdownPolicy.Action
import de.urbalarm.guard.LockdownPolicy.Context
import de.urbalarm.guard.LockdownPolicy.Screen
import org.junit.Assert.assertEquals
import org.junit.Test

class LockdownPolicyTest {

    private val own = "de.urbalarm"
    private val ringing = Context(own, isRunActive = true, isLockWindow = true)
    private val locked = Context(own, isRunActive = false, isLockWindow = true)
    private val free = Context(own, isRunActive = false, isLockWindow = false)

    @Test
    fun `own app and permission dialog are always allowed`() {
        assertEquals(Action.None, LockdownPolicy.decide(ringing, Screen(own)))
        assertEquals(Action.None, LockdownPolicy.decide(ringing, Screen("com.google.android.permissioncontroller")))
    }

    @Test
    fun `during a run system ui is dismissed and other apps are pushed away`() {
        assertEquals(Action.DismissSystemUi, LockdownPolicy.decide(ringing, Screen("com.android.systemui")))
        assertEquals(Action.BringRingingToFront, LockdownPolicy.decide(ringing, Screen("com.whatsapp")))
        assertEquals(Action.BringRingingToFront, LockdownPolicy.decide(ringing, Screen("com.android.settings")))
    }

    @Test
    fun `during the lock window only urbalarm pages and date settings are blocked`() {
        assertEquals(Action.LeaveScreen, LockdownPolicy.decide(locked, Screen("com.android.settings", mentionsOwnApp = true)))
        assertEquals(Action.LeaveScreen, LockdownPolicy.decide(locked, Screen("com.android.settings", isDateTimeSettings = true)))
        assertEquals(Action.None, LockdownPolicy.decide(locked, Screen("com.android.settings")))
        assertEquals(Action.None, LockdownPolicy.decide(locked, Screen("com.android.systemui")))
        assertEquals(Action.None, LockdownPolicy.decide(locked, Screen("com.whatsapp")))
    }

    @Test
    fun `outside of runs and lock windows nothing is blocked`() {
        assertEquals(Action.None, LockdownPolicy.decide(free, Screen("com.android.settings", mentionsOwnApp = true)))
    }
}
