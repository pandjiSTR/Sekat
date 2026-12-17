package id.sekat.app.browser

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.compose.runtime.*
import java.io.File
import java.io.InputStream
import java.util.UUID
import kotlinx.coroutines.*
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession.PermissionDelegate
import org.mozilla.geckoview.GeckoSession.PermissionDelegate.ContentPermission
import org.mozilla.geckoview.GeckoSession.PromptDelegate.ChoicePrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.FilePrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.PromptResponse

/** One user-mediated operation at a time. Results belong to one foreground document. */
class SiteRequests(
    private val app: Context,
    private val scope: CoroutineScope,
    private val foreground: (GeckoPage) -> Boolean,
    private val notify: (String) -> Unit,
) {
    enum class Action { CONFIRM, LOCATION, UPLOAD, DOWNLOAD, CHOICE }
    class Options(prompt: ChoicePrompt) {
        val multiple = prompt.type == ChoicePrompt.Type.MULTIPLE
        val choices = buildList<ChoicePrompt.Choice> {
            fun appendItems(items: Array<ChoicePrompt.Choice>) {
                for (item in items) {
                    if (item.separator || item.disabled) continue
                    val children = item.items
                    if (children == null) add(item) else appendItems(children)
                }
            }
            appendItems(prompt.choices)
        }
        var selected by mutableStateOf(choices.filter { it.selected }.map { it.id }.toSet())
    }
    class Request(
        val page: GeckoPage,
        val action: Action,
        val message: String,
        val options: Options? = null,
        val needsFine: Boolean = false,
        val finish: (Boolean, List<Uri>) -> Unit,
    ) {
        val id = UUID.randomUUID().toString()
        val document = page.document
        val site = page.site
        var launched by mutableStateOf(false)
    }

    var pending by mutableStateOf<Request?>(null)
        private set
    private class Transfer(val page: GeckoPage, val job: Job)
    private var transfer: Transfer? = null
    private val uploads = File(app.cacheDir, "web-uploads")

    private fun valid(request: Request) = request.site != null && foreground(request.page) &&
        request.page.site == request.site && request.page.document == request.document

    private fun offer(request: Request) {
        if (pending == null && transfer?.job?.isCompleted != false && valid(request)) pending = request
        else request.finish(false, emptyList())
    }

    fun answer(request: Request, yes: Boolean, files: List<Uri> = emptyList()) {
        if (pending !== request) return
        pending = null
        request.finish(yes && valid(request), files)
    }

    fun cancel(page: GeckoPage? = null) {
        pending?.takeIf { page == null || it.page === page }?.let { answer(it, false) }
        transfer?.takeIf { page == null || it.page === page }?.job?.cancel()
    }

    private fun transfer(page: GeckoPage, work: suspend CoroutineScope.() -> Unit) {
        val running = Transfer(page, scope.launch(start = CoroutineStart.LAZY, block = work))
        transfer = running
        running.job.invokeOnCompletion { scope.launch { if (transfer === running) transfer = null } }
        running.job.start()
    }

    fun granted(permissions: Array<out String>) = permissions.all {
        (it == ACCESS_COARSE_LOCATION || it == ACCESS_FINE_LOCATION) &&
            app.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
    }

    // Gecko may ask for the OS permission separately from the origin's content permission.
    fun androidLocation(page: GeckoPage, permissions: Array<out String>, callback: PermissionDelegate.Callback) {
        if (permissions.isEmpty() || permissions.any { it != ACCESS_COARSE_LOCATION && it != ACCESS_FINE_LOCATION }) {
            callback.reject()
        } else if (granted(permissions)) {
            callback.grant()
        } else {
            offer(Request(page, Action.LOCATION,
                "Izinkan Sekat mengakses lokasi di Android? Izin situs diperiksa terpisah.",
                needsFine = permissions.any { it == ACCESS_FINE_LOCATION },
            ) { yes, _ ->
                if (yes && granted(permissions)) callback.grant() else callback.reject()
            })
        }
    }

    fun locationDenied() {
        notify("Lokasi tidak dibagikan. Untuk mengaktifkannya, buka Pengaturan Android → Sekat → Izin.")
    }

    fun location(page: GeckoPage): GeckoResult<Int> {
        val result = GeckoResult<Int>()
        offer(Request(page, Action.LOCATION, "Izinkan situs ini menggunakan lokasi di profil aktif?") { yes, _ ->
            result.complete(if (yes && granted(arrayOf(ACCESS_COARSE_LOCATION))) {
                ContentPermission.VALUE_ALLOW
            } else ContentPermission.VALUE_DENY)
        })
        return result
    }

    fun confirm(page: GeckoPage, message: String, response: (Boolean) -> PromptResponse): GeckoResult<PromptResponse> {
        val result = GeckoResult<PromptResponse>()
        offer(Request(page, Action.CONFIRM, message.take(500)) { yes, _ ->
            runCatching { result.complete(response(yes)) }
                .onFailure { result.completeExceptionally(it) }
        })
        return result
    }

    fun choose(page: GeckoPage, prompt: ChoicePrompt): GeckoResult<PromptResponse> {
        val result = GeckoResult<PromptResponse>()
        val options = Options(prompt)
        offer(Request(page, Action.CHOICE, prompt.message ?: "Pilih opsi", options) { yes, _ ->
            if (!prompt.isComplete) {
                val ids = options.selected.toTypedArray()
                val valid = options.multiple || ids.size == 1
                result.complete(if (yes && valid) prompt.confirm(ids) else prompt.dismiss())
            }
        })
        return result
    }

    fun upload(page: GeckoPage, prompt: FilePrompt): GeckoResult<PromptResponse> {
        val result = GeckoResult<PromptResponse>()
        val multiple = prompt.type == FilePrompt.Type.MULTIPLE
        fun dismiss() {
            if (!prompt.isComplete) result.complete(prompt.dismiss())
        }
        val request = Request(page, Action.UPLOAD, "Pilih berkas untuk dikirim ke situs ini?") { yes, files ->
            if (!yes || files.isEmpty() || prompt.isComplete) {
                dismiss()
            } else {
                val document = page.document
                transfer(page) {
                    try {
                        val copied = withContext(Dispatchers.IO) {
                            val folder = File(uploads, page.tab.profileId)
                            folder.mkdirs()
                            files.take(if (multiple) files.size else 1).map { uri ->
                                require(uri.scheme == "content")
                                val mime = app.contentResolver.getType(uri)
                                val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
                                    ?.takeIf { it.matches(Regex("[a-zA-Z0-9]{1,12}")) } ?: "bin"
                                val target = File.createTempFile("upload-", ".$ext", folder)
                                requireNotNull(app.contentResolver.openInputStream(uri)).use { input ->
                                    target.outputStream().use { output -> input.copyCancellable(output) }
                                }
                                Uri.fromFile(target)
                            }
                        }
                        if (!prompt.isComplete && foreground(page) && page.document == document) {
                            result.complete(prompt.confirm(app, copied.toTypedArray()))
                        } else dismiss()
                    } catch (e: Exception) {
                        dismiss()
                        if (e !is CancellationException) notify("Berkas tidak dapat dibaca.")
                    }
                }
            }
        }
        offer(request)
        return result
    }

    fun download(page: GeckoPage, stream: InputStream, source: String?, active: Boolean) {
        fun discard() { scope.launch(NonCancellable + Dispatchers.IO) { runCatching { stream.close() } } }
        if (!active || source == null) return discard()
        offer(Request(page, Action.DOWNLOAD, "Simpan unduhan dari $source?") { yes, files ->
            val uri = files.singleOrNull()
            if (!yes || uri == null || uri.scheme != "content") discard()
            else {
                transfer(page) {
                    try {
                        withContext(Dispatchers.IO) {
                            stream.use { input ->
                                requireNotNull(app.contentResolver.openOutputStream(uri, "w")).use { output ->
                                    input.copyCancellable(output)
                                }
                            }
                        }
                        notify("Unduhan tersimpan.")
                    } catch (e: Exception) {
                        if (e !is CancellationException) notify("Unduhan gagal. Periksa berkas tujuan.")
                    } finally {
                        withContext(NonCancellable + Dispatchers.IO) { runCatching { stream.close() } }
                    }
                }
            }
        })
    }

    private suspend fun InputStream.copyCancellable(output: java.io.OutputStream) {
        val buffer = ByteArray(32768)
        while (true) {
            currentCoroutineContext().ensureActive()
            val read = read(buffer)
            if (read < 0) break
            output.write(buffer, 0, read)
        }
    }

    suspend fun purge(profileId: String? = null) {
        // A cancelled IO copy can still be writing until it reaches the next suspension point.
        transfer?.takeIf { profileId == null || it.page.tab.profileId == profileId }?.job?.cancelAndJoin()
        withContext(Dispatchers.IO) {
            val folder = if (profileId == null) uploads else File(uploads, UUID.fromString(profileId).toString())
            check(folder.deleteRecursively())
        }
    }
}
