package id.sekat.app.ui

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.LocalActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.sekat.app.browser.SiteRequests
import id.sekat.app.browser.SiteRequests.Action

@Composable
fun SiteDialogs(requests: SiteRequests, profile: String) {
    val request = requests.pending ?: return
    // Each picker has a unique ActivityResult key. Never forward a late result to a new tab.
    key(request.id) {
        val activity = LocalActivity.current
        val options = request.options
        val requiredLocation = if (request.needsFine) ACCESS_FINE_LOCATION else ACCESS_COARSE_LOCATION
        val upload = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) {
            requests.answer(request, it.isNotEmpty(), it)
        }
        val download = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/octet-stream")
        ) { requests.answer(request, it != null, listOfNotNull(it)) }
        val location = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            val granted = it[requiredLocation] == true
            if (!granted && requests.pending === request &&
                activity?.shouldShowRequestPermissionRationale(requiredLocation) == false) {
                requests.locationDenied()
            }
            requests.answer(request, granted)
        }
        if (!request.launched) {
            AlertDialog(
                onDismissRequest = { requests.answer(request, false) },
                title = { Text("$profile · ${request.site}") },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(request.message)
                        if (request.action == Action.LOCATION &&
                            activity?.shouldShowRequestPermissionRationale(requiredLocation) == true) {
                            Text("Android memerlukan izin lokasi untuk membagikannya ke situs ini. Anda tetap dapat menjelajah tanpa memberikan izin.")
                        }
                        if (options != null) ChoiceList(options)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { requests.answer(request, false) }) { Text("Batal") }
                },
                confirmButton = {
                    TextButton(enabled = options == null || options.multiple || options.selected.size == 1, onClick = {
                        request.launched = true
                        try {
                            when (request.action) {
                                Action.CONFIRM, Action.CHOICE -> requests.answer(request, true)
                                Action.UPLOAD -> upload.launch(arrayOf("*/*"))
                                Action.DOWNLOAD -> download.launch("unduhan")
                                Action.LOCATION -> {
                                    val permissions = if (request.needsFine) {
                                        arrayOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION)
                                    } else arrayOf(ACCESS_COARSE_LOCATION)
                                    if (requests.granted(permissions)) {
                                        requests.answer(request, true)
                                    } else location.launch(permissions)
                                }
                            }
                        } catch (_: android.content.ActivityNotFoundException) {
                            requests.answer(request, false)
                        }
                    }) { Text(if (request.action == Action.LOCATION) "Izinkan" else "Lanjutkan") }
                },
            )
        }
    }
}

@Composable
private fun ChoiceList(options: SiteRequests.Options) {
    for (item in options.choices) {
        val selected = item.id in options.selected
        val action = if (options.multiple) {
            Modifier.toggleable(selected, role = Role.Checkbox) { checked ->
                options.selected = if (checked) options.selected + item.id else options.selected - item.id
            }
        } else {
            Modifier.selectable(selected, role = Role.RadioButton) { options.selected = setOf(item.id) }
        }
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).then(action),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (options.multiple) Checkbox(selected, onCheckedChange = null)
            else RadioButton(selected, onClick = null)
            Spacer(Modifier.width(12.dp))
            Text(item.label)
        }
    }
}
