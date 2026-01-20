package se.waddlingabout.stamps.ui.util

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest

/**
 * Draws an image from a svg string.
 */
@Composable
fun SvgPainter(
    svg: String, description: String,  modifier: Modifier = Modifier, thumb: Boolean = false
) {
    val context = LocalContext.current

    // Else this thing recomposes all the time when we halve the size with thumbnail mode
    val imageRequest = remember(svg) {
        ImageRequest.Builder(context).decoderFactory(SvgDecoder.Factory()).data(svg.toByteArray())
            .build()
    }

    // Painter from Coil
    val painter = rememberAsyncImagePainter(model = imageRequest)
    val intrinsic = painter.intrinsicSize

    // Paint Small or Big
    if (thumb) {
        Image(
            painter = painter, contentDescription = description, modifier = modifier.then(
                if (intrinsic.isSpecified) {
                    Modifier.size(
                        (intrinsic.width / 2).dp, (intrinsic.height / 2).dp
                    )
                } else {
                    Modifier.size(86.dp) // fallback if intrisicSize is unspecified
                }
            )
        )
    } else {
        Image(
            painter = painter, contentDescription = description, modifier = modifier
        )
    }

}