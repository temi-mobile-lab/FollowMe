package kr.ac.kw.followme.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp

@Composable
internal fun QrImage(@DrawableRes image: Int, title: String, modifier: Modifier) {
    Image(
        bitmap = ImageBitmap.imageResource(image),
        contentDescription = "$title QR 코드",
        modifier = modifier.background(Color.White).padding(12.dp),
        filterQuality = FilterQuality.None,
    )
}
