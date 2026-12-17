package id.sekat.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.sekat.app.BrowserModel
import id.sekat.app.Display
import id.sekat.app.browser.HOME
import id.sekat.app.browser.Tab
import id.sekat.app.data.Profile

@Composable
fun Browser(model: BrowserModel, display: Display, profile: Profile, rows: List<Profile>) {
    val page = display.page
    var switch by remember(display.ticket) { mutableStateOf(false) }
    var address by remember(display.ticket) { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            Renderer(model, display, Modifier.fillMaxSize())
            if (page.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (page.failed) Surface(Modifier.fillMaxSize()) {
                Column(
                    Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    Text("Halaman tidak dapat dibuka", style = MaterialTheme.typography.titleLarge)
                    Text(if (page.securityError) "Koneksi aman gagal. Periksa alamat situs dan waktu perangkat."
                        else "Periksa koneksi dan alamat HTTPS. Jika login dibatasi, coba metode email resmi yang tersedia di situs.")
                    Button(onClick = { page.session.reload() }) { Text("Coba lagi") }
                    TextButton(onClick = { model.navigate(HOME) }) { Text("Buka Muse.ai") }
                }
            }
        }
        Surface(tonalElevation = 2.dp) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.weight(1f).heightIn(min = 56.dp)
                            .clickable(onClickLabel = "Pindah profil") { switch = true },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileAvatar(profile.avatarKey, Modifier.size(40.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(profile.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    TextButton(onClick = { model.chooseTab = true }) {
                        Text("Tab (${model.openTabs.count { it.profileId == profile.id }})")
                    }
                    IconButton(onClick = model::dashboard) { Icon(Icons.Default.Close, "Kembali ke profil") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = model::back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                    IconButton(onClick = { page.session.goForward() }, enabled = page.forward) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "Maju")
                    }
                    Text(
                        page.site?.removePrefix("https://") ?: "Alamat HTTPS",
                        Modifier.weight(1f).clickable(onClickLabel = "Buka alamat") { address = true }
                            .padding(vertical = 14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    IconButton(onClick = { page.session.reload() }) {
                        Icon(Icons.Default.Refresh, "Muat ulang")
                    }
                }
            }
        }
    }
    if (address) {
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { address = false },
            title = { Text("Buka alamat") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    page.site?.let { Text(it) }
                    OutlinedTextField(
                        value = url, onValueChange = { url = it }, singleLine = true,
                        label = { Text("Alamat HTTPS") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    )
                    TextButton(onClick = { address = false; model.navigate(HOME) }) { Text("Buka Muse.ai") }
                    Text("Masuk langsung di muse.ai dengan email atau nomor ponsel jika ditawarkan. Jika penyedia memblokir login di browser ini, gunakan metode lain yang tersedia di situs.",
                        style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { address = false; model.navigate(url) }, enabled = url.isNotBlank()) {
                    Text("Buka")
                }
            },
            dismissButton = { TextButton(onClick = { address = false }) { Text("Batal") } },
        )
    }
    if (switch) AlertDialog(
        onDismissRequest = { switch = false },
        title = { Text("Pindah profil") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Simpan draf penting. Halaman dapat dimuat ulang jika memori menipis.")
                rows.filterNot { it.pending }.forEach { target ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            switch = false
                            model.open(Tab(target.id))
                        }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileAvatar(target.avatarKey)
                        Spacer(Modifier.width(12.dp))
                        Text(target.name)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { switch = false }) { Text("Tutup") } },
    )
}

@Composable
fun TabDialog(model: BrowserModel, profiles: List<Profile>) {
    AlertDialog(
        onDismissRequest = { model.chooseTab = false },
        title = { Text("Sesi dan tab aktif") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Menutup tab atau melepas sesi dapat menghilangkan draf. Jika penuh, tutup satu tab lalu coba lagi.")
                model.openTabs.forEachIndexed { index, tab ->
                    val profile = profiles.find { it.id == tab.profileId && !it.pending } ?: return@forEachIndexed
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatar(profile.avatarKey, Modifier.size(36.dp))
                        TextButton(onClick = { model.chooseTab = false; model.open(tab) }, modifier = Modifier.weight(1f)) {
                            Text(profile.name + if (tab.main) " · Utama" else " · Tab ${index + 1}")
                        }
                        TextButton(onClick = { model.chooseTab = false; model.release(tab) }) {
                            Text(if (tab.main) "Lepas" else "Tutup")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { model.chooseTab = false }) { Text("Selesai") } },
    )
}
