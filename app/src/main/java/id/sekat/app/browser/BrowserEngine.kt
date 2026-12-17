package id.sekat.app.browser

import android.app.Application
import androidx.annotation.MainThread
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings

/** Runtime is lazy and process-wide. Each GeckoPage owns exactly one session and its display binding. */
class BrowserEngine(private val app: Application) {
    private companion object {
        var instance: GeckoRuntime? = null
    }

    @MainThread
    private fun runtime() = instance ?: GeckoRuntime.create(
        app,
        GeckoRuntimeSettings.Builder()
            .allowInsecureConnections(GeckoRuntimeSettings.HTTPS_ONLY)
            .remoteDebuggingEnabled(false)
            .consoleOutput(false)
            .debugLogging(false)
            .build(),
    ).also { instance = it }

    @MainThread
    fun open(page: GeckoPage) {
        require(page.tab.main && page.opener == null)
        try {
            page.session.open(runtime())
            page.session.loadUri(HOME)
        } catch (failure: Exception) {
            page.close()
            throw failure
        }
    }

    @MainThread
    fun requestClear(tab: Tab) {
        runtime().storageController.clearDataForSessionContext(tab.contextId)
    }
}
