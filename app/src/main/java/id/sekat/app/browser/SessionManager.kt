package id.sekat.app.browser

import java.net.URI
import java.util.UUID

const val HOME = "https://muse.ai/"
const val STANDBY_MS = 180_000L
const val CACHE_BYTES = 24 * 1024 * 1024
const val LIVE_MS = 3_000L

data class Tab(val profileId: String, val id: String = "main") {
    val main get() = id == "main"
    val contextId = UUID.fromString(profileId).toString().also { require(it == profileId) }
}

data class Ticket(val tab: Tab, val generation: Long)

fun origin(address: String?): String? {
    if (address.isNullOrBlank()) return null
    val uri = runCatching { URI(address) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", true) || uri.rawUserInfo != null) return null
    val host = uri.host?.lowercase() ?: return null
    return when (uri.port) {
        -1, 443 -> "https://$host"
        in 1..65535 -> "https://$host:${uri.port}"
        else -> null
    }
}

/** A navigation and its new-window callback must be from the same foreground document. */
class PopupRequest {
    private var target: String? = null

    fun allow(site: String?, trigger: String?, uri: String, gesture: Boolean): Boolean {
        target = uri.takeIf {
            gesture && site != null && origin(trigger) == site && origin(it) != null
        }
        return target != null
    }

    fun cancel() { target = null }

    fun consume(uri: String): Boolean {
        val matches = target == uri
        cancel()
        return matches
    }
}

/** One owner on the UI thread. The clock measures elapsed time, never wall time. */
class SessionManager<T : Any>(
    private val now: () -> Long,
    private val capacity: Int = 3,
    private val dispose: (T) -> Unit,
) {
    private data class Slot<T>(val value: T, var lastUse: Long)
    private val slots = linkedMapOf<Tab, Slot<T>>()
    private val blocked = mutableSetOf<String>()
    private val pins = mutableSetOf<Tab>()
    private val parents = mutableMapOf<Tab, Tab>()
    private var sequence = 0L
    var current: Ticket? = null
        private set
    val full get() = slots.size >= capacity
    private var interactive = false

    val tabs get() = slots.keys.toList()
    operator fun get(tab: Tab) = slots[tab]?.value
    fun accepts(ticket: Ticket) = current == ticket && ticket.tab.profileId !in blocked
    fun isPinned(tab: Tab) = tab in pins
    fun pin(tab: Tab, enabled: Boolean) {
        if (enabled && tab.profileId !in blocked) pins.add(tab) else pins.remove(tab)
    }

    fun leave() {
        current?.let { slots[it.tab]?.lastUse = now() }
        current = null
    }

    fun show(tab: Tab, fullscreen: Boolean, opener: Tab? = null, create: () -> T): T? {
        if (tab.profileId in blocked) return null
        if (!tab.main && tab !in slots && opener == null) return null
        if (opener != null) {
            if (tab.main || opener.profileId != tab.profileId || opener != current?.tab ||
                !interactive || tab in slots || full) return null
        }
        if (tab !in slots && full) {
            val victim = slots.keys.filter {
                it.main && it !in pins && it != current?.tab && it !in parents.values
            }.minByOrNull { slots.getValue(it).lastUse }
                ?: current?.tab?.takeIf {
                    it.main && it !in pins && it !in parents.values && tab.main && (fullscreen || !interactive)
                }
                ?: return null
            release(victim)
        }
        val slot = slots.getOrPut(tab) { Slot(create(), now()) }
        if (opener != null) parents[tab] = opener
        leave()
        slot.lastUse = now()
        current = Ticket(tab, ++sequence)
        interactive = fullscreen
        return slot.value
    }

    fun release(tab: Tab) {
        if (current?.tab == tab) leave()
        parents.remove(tab)?.let { slots[it]?.lastUse = now() }
        slots.remove(tab)?.let { dispose(it.value) }
    }

    fun block(profileId: String) {
        blocked.add(profileId)
        pins.removeAll { it.profileId == profileId }
        tabs.filter { it.profileId == profileId }.forEach(::release)
    }

    fun trim(pressure: Boolean = false) {
        val time = now()
        tabs.filter { it != current?.tab && (pressure ||
            (it !in pins && it !in parents.values && time - slots.getValue(it).lastUse >= STANDBY_MS))
        }.forEach(::release)
    }
}

class FrameCache<T>(private val limit: Int = CACHE_BYTES) {
    data class Frame<T>(
        val ticket: Ticket, val pixels: T, val bytes: Int, val at: Long, val capturedAt: Long,
    ) {
        fun liveFor(current: Ticket?, now: Long): Long {
            val age = now - capturedAt
            return if (current == ticket && age in 0L until LIVE_MS) LIVE_MS - age else 0L
        }
    }
    private val frames = LinkedHashMap<Tab, Frame<T>>(4, 0.75f, true)
    operator fun get(tab: Tab) = frames[tab]
    fun remove(tab: Tab) { frames.remove(tab) }
    fun forget(profileId: String) { frames.keys.removeAll { it.profileId == profileId } }
    fun clear() = frames.clear()

    fun publish(frame: Frame<T>, owner: SessionManager<*>): Boolean {
        if (!owner.accepts(frame.ticket) || frame.bytes !in 1..limit) return false
        frames[frame.ticket.tab] = frame
        while (frames.values.sumOf { it.bytes.toLong() } > limit) frames.remove(frames.keys.first())
        return true
    }
}
