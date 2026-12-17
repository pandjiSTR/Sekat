package id.sekat.app.ui

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.material3.Typography
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.sekat.app.BrowserModel
import id.sekat.app.browser.Tab
import id.sekat.app.data.Profile
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay

private val light = lightColorScheme(
    primary = Color(0xFF4361EE), background = Color(0xFFF5F5F7),
    surface = Color.White, onBackground = Color(0xFF161618), onSurface = Color(0xFF161618),
)
private val dark = darkColorScheme(
    primary = Color(0xFF8296FF), background = Color(0xFF0D0D0F),
    surface = Color(0xFF19191C), onBackground = Color(0xFFF5F5F7), onSurface = Color(0xFFF5F5F7),
)
private const val EXPAND_MS = 280
private val cardShape = RoundedCornerShape(20.dp)
private val previewShape = RoundedCornerShape(12.dp)
private val typography = Typography().let { base ->
    Typography(
        headlineMedium = base.headlineMedium.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
        bodySmall = base.bodySmall.copy(fontSize = 13.sp),
    )
}

@Composable
fun SekatApp(model: BrowserModel) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) dark else light, typography = typography) {
        val rows by model.profiles.collectAsStateWithLifecycle()
        val scroll = rememberScrollState()
        val display = model.screen
        val profile = rows.find { it.id == display?.ticket?.tab?.profileId && !it.pending }
        val messages = remember { SnackbarHostState() }
        val message = model.message
        LaunchedEffect(message) {
            if (message != null) {
                messages.showSnackbar(message)
                if (model.message == message) model.message = null
            }
        }
        BackHandler(display != null || model.expanded != null) {
            if (display != null) model.back() else model.dashboard()
        }
        Scaffold(snackbarHost = { SnackbarHost(messages) }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
                if (display != null && display.fullscreen && profile != null) {
                    Browser(model, display, profile, rows)
                    SiteDialogs(model.requests, profile.name)
                } else {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(scroll).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SekatLogo(background = MaterialTheme.colorScheme.background)
                            Spacer(Modifier.width(8.dp))
                            Text("sekat", fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Profil", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                        Text("Ketuk profil untuk membuka situs. Gunakan panah untuk melihat pratinjau.",
                            style = MaterialTheme.typography.bodyMedium)
                        if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                        if (!model.busy && rows.isEmpty()) {
                            Button(onClick = model::start) { Text("Coba muat profil lagi") }
                        }
                        rows.forEach { row -> key(row.id) { ProfileCard(model, row) } }
                        if (model.retired > 0) {
                            Text("Pembersihan ${model.retired} konteks lama belum terkonfirmasi. Akses diblokir.",
                                style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = model::retryCleanup, enabled = !model.busy) {
                                Text("Kirim ulang permintaan hapus")
                            }
                        }
                    }
                }
                if (model.chooseTab) TabDialog(model, rows)
            }
        }
    }
}

@Composable
private fun ProfileCard(model: BrowserModel, profile: Profile) {
    val tab = remember(profile.id) { Tab(profile.id) }
    val expanded = model.expanded == profile.id
    val pinned = model.pinned(tab)
    val available = !model.busy && !profile.pending
    var menu by remember { mutableStateOf(false) }
    var erase by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    val angle by animateFloatAsState(if (expanded) 180f else 0f, tween(EXPAND_MS), label = "chevron")
    Surface(shape = cardShape, shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().animateContentSize(tween(EXPAND_MS)).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f).clickable(enabled = available, onClickLabel = "Buka profil") {
                        model.open(tab)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileAvatar(profile.avatarKey)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(profile.name, style = MaterialTheme.typography.titleMedium)
                        if (!profile.pending) Status(model, tab, pinned)
                    }
                }
                if (!profile.pending) {
                    IconButton(onClick = { model.togglePreview(profile.id) }, enabled = available) {
                        Icon(Icons.Default.KeyboardArrowDown,
                            if (expanded) "Tutup pratinjau ${profile.name}" else "Lihat pratinjau ${profile.name}",
                            Modifier.graphicsLayer { rotationZ = angle })
                    }
                    Box {
                        IconButton(onClick = { menu = true }, enabled = available) {
                            Icon(Icons.Default.MoreVert, "Menu ${profile.name}")
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Edit profil") }, onClick = {
                                menu = false
                                editing = true
                            })
                            DropdownMenuItem(text = { Text(if (pinned) "Lepas pin" else "Pin sesi") },
                                onClick = { model.pin(tab); menu = false })
                            if (tab in model.openTabs) {
                                DropdownMenuItem(text = { Text("Lepas sesi") },
                                    onClick = { menu = false; model.release(tab) })
                            }
                            DropdownMenuItem(text = { Text("Hapus data profil") },
                                onClick = { menu = false; erase = true })
                        }
                    }
                }
            }
            if (profile.pending) {
                val dispatched = profile.id in model.sent
                Text(if (dispatched) "Permintaan terkirim. Pembersihan belum terkonfirmasi. Profil ini diblokir."
                    else "Profil diblokir. Permintaan hapus belum berhasil dikirim.")
                TextButton(onClick = model::retryCleanup, enabled = !model.busy) { Text("Coba hapus lagi") }
                if (dispatched) {
                    OutlinedButton(onClick = { editing = true }, enabled = !model.busy) {
                        Text("Buat profil pengganti")
                    }
                }
            } else if (expanded) {
                Spacer(Modifier.height(12.dp))
                Preview(model, tab, Modifier.fillMaxWidth().height(300.dp).clip(previewShape))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (model.screen?.ticket?.tab == tab) {
                        TextButton(onClick = { model.release(tab) }) { Text("Lepas sesi") }
                    } else {
                        TextButton(onClick = { model.open(tab, false) }) { Text("Muat") }
                    }
                    TextButton(onClick = { model.open(tab) }) { Text("Layar penuh") }
                }
            }
        }
    }

    if (erase) AlertDialog(
        onDismissRequest = { erase = false },
        title = { Text("Hapus data ${profile.name}?") },
        text = { Text("Semua tab profil ini akan ditutup. Data situs akan diminta untuk dihapus dan profil lama tidak dapat dibuka lagi.") },
        confirmButton = {
            TextButton(onClick = { erase = false; model.erase(profile) }) { Text("Hapus data") }
        },
        dismissButton = { TextButton(onClick = { erase = false }) { Text("Batal") } },
    )
    if (editing) {
        var draft by remember(profile.name) { mutableStateOf(profile.name) }
        var draftKey by remember(profile.avatarKey) { mutableStateOf(profile.avatarKey) }
        var invalid by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(if (profile.pending) "Buat profil pengganti" else "Edit profil") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AvatarSelector(selectedKey = draftKey, onSelect = { draftKey = it })
                    if (profile.pending) Text("Profil baru akan memakai sesi terpisah. Profil lama tetap diblokir.")
                    OutlinedTextField(draft, { draft = it; invalid = false }, singleLine = true,
                        isError = invalid, label = { Text("Nama profil") })
                    if (invalid) Text("Pilih nama unik sepanjang 1–40 karakter.", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(enabled = !model.busy, onClick = {
                    if (model.saveIdentity(profile, draft, draftKey)) editing = false else invalid = true
                }) { Text(if (profile.pending) "Buat profil" else "Simpan") }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Batal") } },
        )
    }
}

@Composable
private fun Status(model: BrowserModel, tab: Tab, pinned: Boolean) {
    val frame = model.snapshot(tab)
    val selected = model.screen?.takeIf { it.ticket.tab == tab }
    var fresh by remember(frame, selected) {
        mutableStateOf(frame != null && frame.liveFor(selected?.ticket, SystemClock.elapsedRealtime()) > 0)
    }
    LaunchedEffect(frame, selected) {
        if (frame != null && selected != null) {
            delay(frame.liveFor(selected.ticket, SystemClock.elapsedRealtime()))
            fresh = false
        }
    }
    val text = when {
        selected?.page?.failed == true -> "Gagal memuat"
        frame != null && selected != null && frame.ticket == selected.ticket &&
            selected.page.painted && fresh -> "Live"
        frame != null -> "Snapshot · " + remember(frame.at) {
            DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(frame.at))
        }
        selected != null -> if (selected.page.loading) "Memuat…" else "Menunggu cuplikan"
        tab in model.openTabs -> "Siaga"
        else -> "muse.ai"
    }
    Text(if (pinned) "$text · Pin" else text, style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}
