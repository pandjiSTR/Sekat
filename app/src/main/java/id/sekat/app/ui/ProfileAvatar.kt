package id.sekat.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import id.sekat.app.R

enum class CatAvatar(val key: String, val image: Int, val label: Int) {
    GLASSES("glasses", R.drawable.cat_glasses, R.string.cat_glasses),
    ASTRONAUT("astronaut", R.drawable.cat_astronaut, R.string.cat_astronaut),
    SCARF("scarf", R.drawable.cat_scarf, R.string.cat_scarf),
    PIRATE("pirate", R.drawable.cat_pirate, R.string.cat_pirate),
    HEADPHONES("headphones", R.drawable.cat_headphones, R.string.cat_headphones),
    CROWN("crown", R.drawable.cat_crown, R.string.cat_crown),
    CHEF("chef", R.drawable.cat_chef, R.string.cat_chef),
    COWBOY("cowboy", R.drawable.cat_cowboy, R.string.cat_cowboy),
    BANDANA("bandana", R.drawable.cat_bandana, R.string.cat_bandana),
    WIZARD("wizard", R.drawable.cat_wizard, R.string.cat_wizard);
    companion object {
        fun resolve(key: String?) = entries.firstOrNull { it.key == key } ?: entries.first()
    }
}

@Composable
fun ProfileAvatar(avatarKey: String?, modifier: Modifier = Modifier, description: String? = null) {
    AsyncImage(
        model = CatAvatar.resolve(avatarKey).image,
        contentDescription = description,
        modifier = modifier.size(48.dp).clip(CircleShape)
    )
}

@Composable
fun AvatarSelector(selectedKey: String?, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val current = CatAvatar.resolve(selectedKey)
    Column(modifier.fillMaxWidth(), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        ProfileAvatar(current.key, Modifier.size(96.dp))
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CatAvatar.entries.forEach { avatar ->
                val selected = avatar == current
                val scale by animateFloatAsState(if (selected) 1f else 0.88f, label = "avatarScale")
                ProfileAvatar(
                    avatar.key,
                    Modifier.size(64.dp).clip(CircleShape)
                        .selectable(selected, role = Role.RadioButton, onClick = { onSelect(avatar.key) })
                        .border(3.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                        .padding(5.dp).scale(scale),
                    stringResource(avatar.label)
                )
            }
        }
    }
}
