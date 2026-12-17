package id.sekat.app.browser

import id.sekat.app.data.Profile
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class SessionManagerTest {
    private val a = Tab(UUID(0, 1).toString())
    private val b = Tab(UUID(0, 2).toString())
    private var time = 0L
    private val closed = mutableListOf<Tab>()
    private fun owner(capacity: Int = 3) =
        SessionManager<Tab>({ time }, capacity) { closed.add(it) }

    @Test fun profileOwnsContextAcrossTabsAndEdits() {
        val profile = Profile(a.profileId, 0, "A", "glasses")
        val edited = profile.copy(name = "B", avatarKey = "astronaut")
        assertEquals(a.contextId, Tab(edited.id, "popup").contextId)
        assertNotEquals(a.contextId, b.contextId)
        assertThrows(IllegalArgumentException::class.java) { Tab("default") }
        assertThrows(IllegalArgumentException::class.java) { Tab("") }
    }

    @Test fun previewFullscreenAndBackReuseSameSessionButNotTickets() {
        val owner = owner()
        val first = owner.show(a, false) { a }
        val ticket = owner.current!!
        assertSame(first, owner.show(a, true) { error("recreated") })
        assertFalse(owner.accepts(ticket))
        assertSame(first, owner.show(a, false) { error("reloaded") })
        assertTrue(closed.isEmpty())
    }

    @Test fun capacityOneProtectsPinAndAllowsExplicitSwitchAfterUnpin() {
        val owner = owner(1)
        owner.show(a, true) { a }
        owner.pin(a, true)
        assertNull(owner.show(b, true) { error("ignored pin") })
        assertEquals(a, owner.current?.tab)
        owner.pin(a, false)
        assertEquals(b, owner.show(b, true) { b })
        assertEquals(listOf(a), closed)
    }

    @Test fun threeSlotsEvictLeastRecentlyUsedStandbyMain() {
        val owner = owner()
        val c = Tab(UUID(0, 3).toString())
        val d = Tab(UUID(0, 4).toString())
        owner.show(a, true) { a }
        time++
        owner.show(c, true) { c }
        time++
        owner.show(b, true) { b }
        time++
        owner.show(d, true) { d }
        assertEquals(listOf(a), closed)
        assertEquals(listOf(c, b, d), owner.tabs)
    }

    @Test fun popupProtectsOpenerUntilClosedAndNeverDisplacesAnotherTab() {
        val owner = owner()
        val popup = Tab(a.profileId, "popup")
        val nested = Tab(a.profileId, "nested")
        owner.show(b, true) { b }
        owner.show(a, true) { a }
        assertSame(popup, owner.show(popup, true, a) { popup })
        assertNull(owner.show(nested, true, popup) { error("full") })
        time += STANDBY_MS
        owner.trim()
        assertEquals(listOf(b), closed)
        owner.release(popup)
        owner.trim()
        assertSame(a, owner.show(a, true) { error("lost opener") })
    }

    @Test fun popupNeedsAnInteractiveOpenerOfTheSameProfile() {
        val owner = owner()
        val popup = Tab(a.profileId, "popup")
        owner.show(a, false) { a }
        assertNull(owner.show(popup, true, a) { error("preview") })
        owner.show(b, true) { b }
        assertNull(owner.show(popup, true, a) { error("background") })
        assertNull(owner.show(popup, true, b) { error("cross-profile") })
        assertNull(owner.show(popup, true) { error("missing opener") })
        assertEquals(b, owner.current?.tab)
    }

    @Test fun popupAuthorizationIsSingleUseAndBoundToOriginAndDestination() {
        val popup = PopupRequest()
        val source = "https://example.org"
        val target = "https://other.example.org/path"
        assertFalse(popup.allow(source, null, target, true))
        assertFalse(popup.allow(null, null, target, true))
        assertFalse(popup.allow(source, source, target, false))
        assertFalse(popup.allow(source, "$source:8443", target, true))
        assertFalse(popup.allow(source, source, "file:///tmp", true))
        assertTrue(popup.allow(source, "$source/page", target, true))
        assertFalse(popup.consume("$target/other"))
        assertFalse(popup.consume(target))
        assertTrue(popup.allow(source, source, target, true))
        popup.cancel()
        assertFalse(popup.consume(target))
        assertTrue(popup.allow(source, source, target, true))
        assertTrue(popup.consume(target))
        assertFalse(popup.consume(target))
    }

    @Test fun liveLabelExpiresByMonotonicAgeEvenAfterRecomposition() {
        val ticket = Ticket(a, 1)
        val frame = FrameCache.Frame(ticket, "A", 4, 999_999L, 100L)
        assertEquals(LIVE_MS, frame.liveFor(ticket, 100L))
        assertEquals(1L, frame.liveFor(ticket, 99L + LIVE_MS))
        assertEquals(0L, frame.liveFor(ticket, 100L + LIVE_MS))
        assertEquals(0L, frame.liveFor(ticket.copy(generation = 2), 101L))
        assertEquals(0L, frame.liveFor(null, 101L))
    }

    @Test fun timeoutStartsOnLeaveAndMemoryPressureCanDropPins() {
        val owner = owner()
        owner.show(a, true) { a }
        time = 900_000
        owner.trim()
        assertTrue(closed.isEmpty())
        owner.show(b, false) { b }
        time += STANDBY_MS - 1
        owner.trim()
        assertTrue(closed.isEmpty())
        time++
        owner.trim()
        assertEquals(listOf(a), closed)
        owner.pin(b, true)
        owner.leave()
        time += STANDBY_MS
        owner.trim()
        assertEquals(listOf(b), owner.tabs)
        owner.trim(pressure = true)
        assertTrue(owner.tabs.isEmpty())
    }

    @Test fun fiftyProfilesDoNotAllocateRenderersOnStartup() {
        val owner = owner()
        val tabs = (1L..50L).map { Tab(UUID(0, it).toString()) }
        assertTrue(owner.tabs.isEmpty())
        for (tab in tabs) {
            owner.show(tab, true) { tab }
            assertTrue(owner.tabs.size <= 3)
        }
        assertEquals(47, closed.size)
    }

    @Test fun callbackFromFirstVisitCannotPublishAfterABA() {
        val owner = owner()
        val cache = FrameCache<String>()
        owner.show(a, false) { a }
        val late = FrameCache.Frame(owner.current!!, "A", 4, 1, time)
        owner.show(b, false) { b }
        assertFalse(cache.publish(late, owner))
        owner.show(a, false) { a }
        assertFalse(cache.publish(late, owner))
        assertNull(cache[a])
        assertNull(cache[b])
        assertTrue(cache.publish(late.copy(ticket = owner.current!!), owner))
    }

    @Test fun blockDuringCaptureEvictsProfileOnlyAndDeniesReopening() {
        val owner = owner()
        val cache = FrameCache<String>()
        val popup = Tab(a.profileId, "popup")
        owner.show(b, false) { b }
        cache.publish(FrameCache.Frame(owner.current!!, "B", 8, 0, time), owner)
        owner.show(a, true) { a }
        owner.show(popup, true, a) { popup }
        owner.show(a, true) { a }
        val frame = FrameCache.Frame(owner.current!!, "A", 8, 1, time)
        cache.publish(frame, owner)
        owner.block(a.profileId)
        cache.forget(a.profileId)
        assertNull(cache[a])
        assertFalse(cache.publish(frame, owner))
        assertEquals("B", cache[b]?.pixels)
        assertEquals(listOf(b), owner.tabs)
        assertNull(owner.show(a, true) { error("blocked") })
        assertNull(owner.show(popup, false) { error("blocked") })
        assertEquals(setOf(a, popup), closed.toSet())
    }

    @Test fun lockAndReleaseInvalidateTickets() {
        val owner = owner()
        owner.show(a, false) { a }
        val beforeRelease = owner.current!!
        owner.release(a)
        owner.show(a, false) { a }
        assertFalse(owner.accepts(beforeRelease))
        val beforeLock = owner.current!!
        owner.block(a.profileId)
        assertFalse(owner.accepts(beforeLock))
    }

    @Test fun replacementCannotReuseDeletedContext() {
        val profile = Profile(a.profileId, 0, "A", "glasses")
        assertThrows(IllegalStateException::class.java) { profile.replacement() }
        val pending = profile.markPending()
        val fresh = pending.replacement()
        assertTrue(pending.pending)
        assertFalse(fresh.pending)
        assertEquals(profile.name, fresh.name)
        assertNotEquals(a.contextId, Tab(fresh.id).contextId)
        assertThrows(IllegalStateException::class.java) { pending.copy(slot = null).replacement() }
    }

    @Test fun byteLimitCountsReplacementsAndRejectsOversizeFrames() {
        val cache = FrameCache<String>(12)
        val owner = owner()
        owner.show(a, true) { a }
        val frame = FrameCache.Frame(owner.current!!, "A", 5, 0, time)
        assertTrue(cache.publish(frame, owner))
        assertTrue(cache.publish(frame.copy(bytes = 8), owner))
        owner.show(b, true) { b }
        assertFalse(cache.publish(FrameCache.Frame(owner.current!!, "B", 13, 1, time), owner))
        assertNotNull(cache[a])
        assertTrue(cache.publish(FrameCache.Frame(owner.current!!, "B", 5, 2, time), owner))
        assertNull(cache[a])
    }

    @Test fun onlyHttpsOriginsWithNoCredentialsCanBeDisplayed() {
        assertEquals("https://muse.ai", origin("https://Muse.AI:443/path?x=1#hash"))
        assertEquals("https://example.org:8443", origin("https://example.org:8443/"))
        listOf("http://muse.ai", "file:///tmp", "javascript:alert(1)", "intent://example",
            "https://muse.ai@example.org", "https://example.org:99999", "data:,test",
            "https:///example.org", "https://bad host", null).forEach { assertNull(origin(it)) }
    }
}
