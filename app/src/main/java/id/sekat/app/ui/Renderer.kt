package id.sekat.app.ui

import android.content.Context
import android.graphics.Rect
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import id.sekat.app.BrowserModel
import id.sekat.app.Display
import id.sekat.app.browser.Tab
import kotlinx.coroutines.delay
import org.mozilla.geckoview.GeckoView

private class PageHost(context: Context, private val interactive: Boolean) : FrameLayout(context) {
    val browser = GeckoView(context).apply {
        setViewBackend(GeckoView.BACKEND_TEXTURE_VIEW)
        isSaveEnabled = false
    }

    init {
        isSaveFromParentEnabled = false
        if (!interactive) {
            descendantFocusability = FOCUS_BLOCK_DESCENDANTS
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        }
        addView(browser, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    override fun dispatchTouchEvent(event: MotionEvent) = interactive && super.dispatchTouchEvent(event)
    override fun dispatchGenericMotionEvent(event: MotionEvent) =
        interactive && super.dispatchGenericMotionEvent(event)
}

@Composable
fun Renderer(model: BrowserModel, display: Display, modifier: Modifier = Modifier) {
    key(display.ticket) {
        var target by remember { mutableStateOf<GeckoView?>(null) }
        AndroidView(
            modifier = modifier,
            factory = { context ->
                PageHost(context, display.fullscreen).also {
                    display.page.attach(it.browser)
                    target = it.browser
                }
            },
            onReset = null,
            onRelease = { host ->
                target = null
                display.page.detach(host.browser)
            },
        )
        val owner = LocalLifecycleOwner.current
        LaunchedEffect(target, owner, model, display) {
            if (!display.ticket.tab.main) return@LaunchedEffect
            val view = target ?: return@LaunchedEffect
            val bounds = Rect()
            var waiting = false
            owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    if (!waiting && view.getGlobalVisibleRect(bounds)) {
                        waiting = true
                        model.capture(display, view) { waiting = false }
                    }
                    delay(if (display.fullscreen) 2200L else 900L)
                }
            }
        }
    }
}

@Composable
fun Preview(model: BrowserModel, tab: Tab, modifier: Modifier = Modifier) {
    val display = model.screen?.takeIf { it.ticket.tab == tab && !it.fullscreen }
    val frame = model.snapshot(tab)
    Box(modifier) {
        if (display != null) Renderer(model, display, Modifier.matchParentSize())
        // This opaque sibling owns touch and accessibility. Only validated pixels are exposed.
        Box(
            Modifier.matchParentSize().background(MaterialTheme.colorScheme.surface)
                .clickable(onClickLabel = "Buka layar penuh") { model.open(tab) },
            contentAlignment = Alignment.Center,
        ) {
            when {
                frame != null -> Image(
                    frame.pixels.asImageBitmap(), "Pratinjau hanya-baca",
                    Modifier.fillMaxSize(), contentScale = ContentScale.Fit
                )
                display?.page?.failed == true -> Text("Halaman gagal dimuat")
                display == null -> Text("Belum ada cuplikan")
                !display.page.loading -> Text("Cuplikan belum tersedia. Ketuk untuk membuka situs.")
                else -> Text("Menunggu tampilan situs…")
            }
        }
    }
}
