package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.ui.theme.NkBlush
import com.example.ui.theme.NkMagenta
import java.text.NumberFormat
import java.util.Locale

private val inrFormatter: NumberFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))

fun formatInr(amount: Long): String = "₹${inrFormatter.format(amount)}"

fun drawableResForToken(token: String): Int? = when (token.removePrefix("drawable:")) {
    "img_prod_smartphone" -> R.drawable.img_prod_smartphone
    "img_prod_earbuds" -> R.drawable.img_prod_earbuds
    "img_hero_smartphones" -> R.drawable.img_hero_smartphones
    "img_hero_accessories" -> R.drawable.img_hero_accessories
    else -> null
}

/**
 * Renders either a bundled studio drawable (`drawable:...`) or a remote HTTPS image URL via Coil,
 * with a clean blush fallback icon when absent or failing to load.
 */
@Composable
fun ProductImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val clean = imageUrl?.trim().orEmpty()
    if (clean.isEmpty()) {
        ImagePlaceholder(modifier)
        return
    }
    if (clean.startsWith("drawable:")) {
        val resId = drawableResForToken(clean)
        if (resId != null) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        } else {
            ImagePlaceholder(modifier)
        }
    } else {
        SubcomposeAsyncImage(
            model = clean,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            loading = { ImagePlaceholder(Modifier.fillMaxSize()) },
            error = { ImagePlaceholder(Modifier.fillMaxSize()) }
        )
    }
}

@Composable
private fun ImagePlaceholder(modifier: Modifier) {
    Box(
        modifier = modifier.background(NkBlush),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.DevicesOther,
            contentDescription = null,
            tint = NkMagenta.copy(alpha = 0.45f),
            modifier = Modifier.size(36.dp)
        )
    }
}
