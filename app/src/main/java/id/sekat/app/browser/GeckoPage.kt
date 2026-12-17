package id.sekat.app.browser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSession.NavigationDelegate
import org.mozilla.geckoview.GeckoSession.PermissionDelegate
import org.mozilla.geckoview.GeckoSession.PermissionDelegate.ContentPermission
import org.mozilla.geckoview.GeckoSession.PromptDelegate
import org.mozilla.geckoview.GeckoSession.PromptDelegate.PromptResponse
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.WebRequestError
import org.mozilla.geckoview.WebResponse

/** One GeckoSession per tab. Only the Activity owns the current GeckoView. */
class GeckoPage(
    val tab: Tab,
    val opener: Tab?,
    private val requests: SiteRequests,
    private val foreground: (GeckoPage) -> Boolean,
    private val openWindow: (GeckoPage) -> GeckoSession?,
    private val closeWindow: (GeckoPage, Boolean) -> Unit,
    private val invalidateFrame: (Tab) -> Unit,
    private val notify: (String) -> Unit,
) {
    val session = GeckoSession(
        GeckoSessionSettings.Builder()
            .contextId(tab.contextId)
            .usePrivateMode(false)
            .allowJavascript(true)
            .build()
    )
    var site by mutableStateOf<String?>(null)
        private set
    var back by mutableStateOf(false)
        private set
    var forward by mutableStateOf(false)
        private set
    var loading by mutableStateOf(true)
        private set
    var failed by mutableStateOf(false)
        private set
    var securityError by mutableStateOf(false)
        private set
    var painted by mutableStateOf(false)
        private set
    var document = 0L
        private set
    var paintEpoch = 0L
        private set
    private val popup = PopupRequest()
    private var closed = false
    private var view: GeckoView? = null

    fun attach(target: GeckoView) {
        if (closed) return
        view?.releaseSession()
        view = target
        target.setSession(session)
    }

    fun detach(target: GeckoView) {
        if (target === view) {
            target.releaseSession()
            view = null
        }
    }

    fun close() {
        closed = true
        popup.cancel()
        requests.cancel(this)
        view?.let { detach(it) }
        if (session.isOpen) session.close()
    }

    fun deactivate() {
        popup.cancel()
        paintEpoch++
        if (session.isOpen) session.setActive(false)
    }

    private fun active() = !closed && foreground(this) && site != null
    private fun newDocument() {
        document++
        popup.cancel()
        painted = false
        requests.cancel(this)
        invalidateFrame(tab)
    }

    init {
        session.navigationDelegate = object : NavigationDelegate {
            override fun onLocationChange(
                session: GeckoSession, url: String?, perms: List<ContentPermission>,
                hasUserGesture: Boolean,
            ) {
                if (closed) return
                val next = origin(url)
                if (site != next) {
                    popup.cancel()
                    requests.cancel(this@GeckoPage)
                }
                site = next
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                back = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                forward = canGoForward
            }

            override fun onLoadRequest(
                session: GeckoSession, request: NavigationDelegate.LoadRequest,
            ): GeckoResult<AllowOrDeny> {
                popup.cancel()
                val allowed = !closed && if (request.target == NavigationDelegate.TARGET_WINDOW_NEW) {
                    active() && popup.allow(site, request.triggerUri, request.uri, request.hasUserGesture)
                } else origin(request.uri) != null
                if (!allowed && foreground(this@GeckoPage)) {
                    notify("Navigasi diblokir. Gunakan HTTPS dan buka tautan langsung dari situs.")
                }
                return GeckoResult.fromValue(if (allowed) AllowOrDeny.ALLOW else AllowOrDeny.DENY)
            }

            override fun onNewSession(session: GeckoSession, uri: String): GeckoResult<GeckoSession>? {
                if (!popup.consume(uri) || !active()) return null
                // Gecko opens the new session itself and retains the original window relationship.
                return GeckoResult.fromValue(openWindow(this@GeckoPage) ?: return null)
            }

            override fun onLoadError(
                session: GeckoSession, uri: String?, error: WebRequestError,
            ): GeckoResult<String>? {
                if (!closed) {
                    loading = false
                    failed = true
                    securityError = error.category == WebRequestError.ERROR_CATEGORY_SECURITY
                    site = null
                    newDocument()
                }
                return null
            }
        }

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                if (closed) return
                newDocument()
                site = null
                loading = true
                failed = false
                securityError = false
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                if (closed) return
                loading = false
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onFirstContentfulPaint(session: GeckoSession) {
                if (!closed && !failed) painted = true
            }
            override fun onPaintStatusReset(session: GeckoSession) {
                if (closed) return
                painted = false
                paintEpoch++
            }
            override fun onCloseRequest(session: GeckoSession) {
                if (!closed && !tab.main) closeWindow(this@GeckoPage, false)
            }
            override fun onCrash(session: GeckoSession) {
                if (!closed) closeWindow(this@GeckoPage, true)
            }
            override fun onKill(session: GeckoSession) {
                if (!closed) closeWindow(this@GeckoPage, true)
            }
            override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
                val stream = response.body ?: return
                requests.download(this@GeckoPage, stream, origin(response.uri), active())
            }
        }

        session.promptDelegate = object : PromptDelegate {
            override fun onChoicePrompt(
                session: GeckoSession, prompt: PromptDelegate.ChoicePrompt,
            ) = requests.choose(this@GeckoPage, prompt)

            override fun onFilePrompt(
                session: GeckoSession, prompt: PromptDelegate.FilePrompt,
            ): GeckoResult<PromptResponse> {
                if (!active() || prompt.type == PromptDelegate.FilePrompt.Type.FOLDER) {
                    return GeckoResult.fromValue(prompt.dismiss())
                }
                return requests.upload(this@GeckoPage, prompt)
            }

            override fun onRepostConfirmPrompt(
                session: GeckoSession, prompt: PromptDelegate.RepostConfirmPrompt,
            ): GeckoResult<PromptResponse> = GeckoResult.fromValue(prompt.confirm(AllowOrDeny.DENY))

            override fun onAlertPrompt(
                session: GeckoSession, prompt: PromptDelegate.AlertPrompt,
            ) = requests.confirm(this@GeckoPage, prompt.message.orEmpty()) { prompt.dismiss() }

            override fun onButtonPrompt(
                session: GeckoSession, prompt: PromptDelegate.ButtonPrompt,
            ) = requests.confirm(this@GeckoPage, prompt.message.orEmpty()) { accepted ->
                prompt.confirm(if (accepted) PromptDelegate.ButtonPrompt.Type.POSITIVE
                               else PromptDelegate.ButtonPrompt.Type.NEGATIVE)
            }
        }

        session.permissionDelegate = object : PermissionDelegate {
            override fun onContentPermissionRequest(
                session: GeckoSession, perm: ContentPermission,
            ): GeckoResult<Int> {
                if (active() && perm.permission == PermissionDelegate.PERMISSION_GEOLOCATION &&
                    perm.contextId == tab.contextId && origin(perm.uri) == site) {
                    return requests.location(this@GeckoPage)
                }
                // A background preview must not persist a denial on the user's behalf.
                return GeckoResult.fromValue(ContentPermission.VALUE_PROMPT)
            }

            override fun onAndroidPermissionsRequest(
                session: GeckoSession, permissions: Array<out String>?, callback: PermissionDelegate.Callback,
            ) {
                if (active() && permissions != null) {
                    requests.androidLocation(this@GeckoPage, permissions, callback)
                } else callback.reject()
            }
        }
    }
}
