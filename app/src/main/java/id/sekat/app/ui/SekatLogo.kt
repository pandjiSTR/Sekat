package id.sekat.app.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import id.sekat.app.R

@Composable
fun SekatLogo(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    background: Color = MaterialTheme.colorScheme.surface
) {
    Icon(
        painter = painterResource(R.drawable.ic_sekat_glyph),
        contentDescription = contentDescription,
        modifier = modifier.size(40.dp),
        tint = if (background.luminance() > 0.179f) Color.Black else Color.White
    )
}
