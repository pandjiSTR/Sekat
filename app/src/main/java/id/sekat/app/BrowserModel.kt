package id.sekat.app

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import id.sekat.app.browser.*
import id.sekat.app.data.Profile
import id.sekat.app.data.ProfileDatabase
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

data class Display(val ticket: Ticket, val page: GeckoPage, val fullscreen: Boolean)

class BrowserModel(private val app: Application) : AndroidViewModel(app), ComponentCallbacks2 {
    private val database = Room.databaseBuilder(app, ProfileDatabase::class.java, "profiles.db").build()
    private val dao = database.profiles()
    private val engine = BrowserEngine(app)
    private val sessions = SessionManager<GeckoPage>(SystemClock::elapsedRealtime, dispose = GeckoPage::close)
    private val frames = FrameCache<Bitmap>()
    private var revision by mutableIntStateOf(0)
    private val rows = MutableStateFlow<List<Profile>>(emptyList())
    val profiles = rows.asStateFlow()
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
    var screen by mutableStateOf<Display?>(null)
        private set
    var expanded by mutableStateOf<String?>(null)
        private set
    var openTabs by mutableStateOf<List<Tab>>(emptyList())
        private set
    var chooseTab by mutableStateOf(false)
    var retired by mutableIntStateOf(0)
        private set
    var sent by mutableStateOf(emptySet<String>())
        private set
    private var visible = false
    val requests = SiteRequests(app, viewModelScope, ::interactive, ::report)

    init {
        app.registerComponentCallbacks(this)
        start()
        viewModelScope.launch {
            while (isActive) {
                delay(5000)
                sessions.trim()
                refreshTabs()
            }
        }
    }

    private fun report(text: String) { message = text }
    private fun interactive(page: GeckoPage): Boolean {
        val shown = screen ?: return false
        return visible && shown.fullscreen && shown.page === page && sessions.accepts(shown.ticket)
    }

    private fun write(operation: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                operation()
                val records = dao.all()
                rows.value = records.filter { it.slot != null }
                retired = records.count { it.slot == null }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                report("Penyimpanan profil gagal. Coba lagi.")
            } finally {
                busy = false
            }
        }
    }

    fun start() = write {
        requests.purge()
        dao.initialize().filter { it.pending }.forEach { clearContext(it) }
    }

    private fun available(id: String) = rows.value.any { it.id == id && !it.pending }
    fun saveIdentity(profile: Profile, name: String, avatarKey: String): Boolean {
        if (busy || profile !in rows.value || (profile.pending && profile.id !in sent)) return false
        val clean = name.trim()
        if (clean.isEmpty() || clean.length > 40 ||
            rows.value.any { it.id != profile.id && it.name.equals(clean, true) }) {
            return false
        }
        val draft = profile.copy(name = clean, avatarKey = avatarKey)
        write {
            if (draft.pending) dao.replace(draft) else dao.update(draft)
        }
        return true
    }

    fun erase(profile: Profile) {
        if (!available(profile.id)) return
        write {
            val pending = profile.markPending()
            dao.update(pending)
            rows.value = rows.value.map { if (it.id == profile.id) pending else it }
            if (screen?.ticket?.tab?.profileId == profile.id) dashboard()
            if (expanded == profile.id) expanded = null
            clearContext(pending)
        }
    }

    private suspend fun clearContext(profile: Profile) {
        check(profile.pending)
        sessions.block(profile.id)
        frames.forget(profile.id)
        revision++
        refreshTabs()
        sent = sent - profile.id
        try {
            requests.purge(profile.id)
            // This API only dispatches the command. Keep the journal and never reopen this UUID.
            engine.requestClear(Tab(profile.id))
            sent = sent + profile.id
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            report("Permintaan hapus gagal. Profil tetap diblokir.")
        }
    }

    fun retryCleanup() = write {
        dao.all().filter { it.pending }.forEach { clearContext(it) }
    }

    private fun create(tab: Tab, opener: Tab?) = GeckoPage(
        tab, opener, requests, ::interactive, ::popup, ::closed,
        { frames.remove(it); revision++ }, ::report,
    )

    private fun refreshTabs() {
        openTabs = sessions.tabs
    }

    private fun select(tab: Tab, full: Boolean, opener: Tab? = null): GeckoPage? {
        if (busy || !available(tab.profileId)) return null
        val old = screen
        val page = try {
            sessions.show(tab, full, opener) {
                create(tab, opener).also { fresh ->
                    if (opener == null) engine.open(fresh)
                }
            }
        } catch (_: Exception) {
            if (sessions.current == null) dashboard()
            refreshTabs()
            report("Mesin browser tidak dapat dibuka.")
            return null
        }
        if (page == null) {
            chooseTab = true
            report("Kapasitas penuh. Lepas pin atau tutup tab, lalu coba lagi.")
            return null
        }
        requests.cancel()
        if (old != null && old.page !== page) old.page.deactivate()
        if (page.session.isOpen) page.session.setActive(visible)
        screen = Display(requireNotNull(sessions.current), page, full)
        refreshTabs()
        return page
    }

    fun open(tab: Tab, full: Boolean = true) {
        if (!tab.main && sessions[tab] == null) return
        if (select(tab, full) != null && !full) expanded = tab.profileId
    }

    private fun popup(parent: GeckoPage): GeckoSession? {
        if (!interactive(parent)) return null
        val id = parent.tab.profileId
        if (sessions.tabs.count { it.profileId == id && !it.main } >= 2 || sessions.full) {
            chooseTab = true
            report("Tutup satu tab dan buka kembali tautannya.")
            return null
        }
        return select(Tab(id, UUID.randomUUID().toString()), true, parent.tab)?.session
    }

    fun dashboard() {
        requests.cancel()
        screen?.page?.deactivate()
        sessions.leave()
        screen = null
        expanded = null
    }

    fun togglePreview(id: String) {
        if (expanded == id) dashboard() else open(Tab(id), false)
    }

    fun back() {
        val shown = screen ?: return
        when {
            !shown.fullscreen -> dashboard()
            shown.page.back -> shown.page.session.goBack()
            !shown.ticket.tab.main -> release(shown.ticket.tab)
            expanded == shown.ticket.tab.profileId -> open(shown.ticket.tab, false)
            else -> dashboard()
        }
    }

    private fun closed(page: GeckoPage, crash: Boolean) {
        if (sessions[page.tab] !== page) return
        if (crash) {
            frames.remove(page.tab)
            revision++
            report("Sesi dihentikan oleh mesin browser. Buka kembali profil.")
        }
        release(page.tab)
    }

    fun release(tab: Tab) {
        val wasShown = screen?.ticket?.tab == tab
        val parent = sessions[tab]?.opener
        if (wasShown) {
            requests.cancel()
            screen = null
        }
        sessions.pin(tab, false)
        sessions.release(tab)
        if (!tab.main) frames.remove(tab)
        revision++
        refreshTabs()
        if (wasShown && parent != null) {
            val target = if (sessions[parent] != null) parent else Tab(tab.profileId)
            if (sessions[target] != null) open(target)
        }
    }

    fun pinned(tab: Tab): Boolean {
        revision
        return sessions.isPinned(tab)
    }

    fun pin(tab: Tab) {
        sessions.pin(tab, !sessions.isPinned(tab))
        revision++
    }

    fun snapshot(tab: Tab): FrameCache.Frame<Bitmap>? {
        revision
        return frames[tab]
    }

    fun navigate(address: String) {
        val url = address.trim().let { if ("://" in it) it else "https://$it" }
        if (origin(url) == null) report("Masukkan alamat HTTPS yang valid.")
        else screen?.page?.session?.loadUri(url)
    }

    // Called by one lifecycle-bound capture loop. Only one outstanding request per view.
    fun capture(display: Display, view: GeckoView, done: () -> Unit) {
        val page = display.page
        val document = page.document
        val paintEpoch = page.paintEpoch
        fun valid() = visible && sessions.accepts(display.ticket) && page.document == document &&
            page.paintEpoch == paintEpoch && page.painted && page.site != null &&
            view.isAttachedToWindow && view.session === page.session
        if (!valid() || view.width == 0 || view.height == 0) return done()
        try {
            view.capturePixels().accept({ bitmap ->
                try {
                    if (bitmap != null && valid()) {
                        val width = minOf(bitmap.width, 640)
                        val height = (bitmap.height.toLong() * width / bitmap.width).toInt().coerceAtLeast(1)
                        val scaled = Bitmap.createScaledBitmap(bitmap, width, height, true)
                        val frame = FrameCache.Frame(
                            display.ticket, scaled, scaled.allocationByteCount,
                            System.currentTimeMillis(), SystemClock.elapsedRealtime(),
                        )
                        if (valid() && frames.publish(frame, sessions)) revision++
                    }
                } finally {
                    done()
                }
            }, { done() })
        } catch (_: IllegalStateException) {
            done()
        }
    }

    fun visibility(started: Boolean) {
        visible = started
        val page = screen?.page ?: return
        if (!started) page.deactivate()
        else if (page.session.isOpen) page.session.setActive(true)
    }

    override fun onTrimMemory(level: Int) {
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW &&
            level != ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            sessions.trim(pressure = true)
            frames.clear()
            revision++
            refreshTabs()
        }
    }
    override fun onLowMemory() = onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
    override fun onConfigurationChanged(newConfig: Configuration) = Unit

    override fun onCleared() {
        app.unregisterComponentCallbacks(this)
        requests.cancel()
        sessions.tabs.forEach(sessions::release)
        frames.clear()
        database.close()
    }
}
