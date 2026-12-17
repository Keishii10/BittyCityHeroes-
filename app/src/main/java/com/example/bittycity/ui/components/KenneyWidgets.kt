package com.example.bittycity.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.bittycity.assets.AssetManager
import com.example.bittycity.assets.UiAsset
import kotlin.math.roundToInt

/**
 * Draws a bundled Kenney UI bitmap with crisp 9-slice border preservation so glossy bevels
 * never distort when stretched to any button or panel aspect ratio.
 */
fun DrawScope.drawNineSlice(
    image: ImageBitmap,
    slicePx: Int = 22,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null
) {
    val sw = image.width
    val sh = image.height
    val dw = size.width.roundToInt().coerceAtLeast(1)
    val dh = size.height.roundToInt().coerceAtLeast(1)
    val s = slicePx.coerceAtMost(minOf(sw / 3, sh / 3)).coerceAtLeast(1)
    val ds = (s * 0.6f).roundToInt().coerceAtMost(minOf(dw / 3, dh / 3)).coerceAtLeast(1)

    val sx = intArrayOf(0, s, sw - s, sw)
    val sy = intArrayOf(0, s, sh - s, sh)
    val dx = intArrayOf(0, ds, dw - ds, dw)
    val dy = intArrayOf(0, ds, dh - ds, dh)

    for (row in 0 until 3) {
        val srcH = sy[row + 1] - sy[row]
        val dstH = dy[row + 1] - dy[row]
        if (srcH <= 0 || dstH <= 0) continue
        for (col in 0 until 3) {
            val srcW = sx[col + 1] - sx[col]
            val dstW = dx[col + 1] - dx[col]
            if (srcW <= 0 || dstW <= 0) continue
            drawImage(
                image = image,
                srcOffset = IntOffset(sx[col], sy[row]),
                srcSize = IntSize(srcW, srcH),
                dstOffset = IntOffset(dx[col], dy[row]),
                dstSize = IntSize(dstW, dstH),
                alpha = alpha,
                colorFilter = colorFilter,
                filterQuality = FilterQuality.Medium
            )
        }
    }
}

@Composable
fun KenneyButton(
    assetManager: AssetManager,
    asset: UiAsset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    slicePx: Int = 24,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val img = remember(asset) { assetManager.ui(asset) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .alpha(if (enabled) 1f else 0.52f)
            .then(
                if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
                else Modifier
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = if (pressed) 2.dp else 0.dp)
        ) {
            drawNineSlice(img, slicePx = slicePx)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(y = if (pressed) 1.dp else (-2).dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            content = content
        )
    }
}

@Composable
fun KenneyPanel(
    assetManager: AssetManager,
    asset: UiAsset = UiAsset.PANEL_GLASS,
    modifier: Modifier = Modifier,
    alpha: Float = 0.96f,
    slicePx: Int = 26,
    content: @Composable BoxScope.() -> Unit
) {
    val img = remember(asset) { assetManager.ui(asset) }
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawNineSlice(img, slicePx = slicePx, alpha = alpha)
        }
        content()
    }
}

@Composable
fun PixelSpriteImage(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    flipX: Boolean = false
) {
    Canvas(
        modifier = modifier.then(
            if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
            else Modifier
        )
    ) {
        val dw = size.width.roundToInt().coerceAtLeast(1)
        val dh = size.height.roundToInt().coerceAtLeast(1)
        if (flipX) {
            drawContext.transform.scale(scaleX = -1f, scaleY = 1f, pivot = center)
        }
        drawImage(
            image = bitmap,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(dw, dh),
            filterQuality = FilterQuality.None
        )
    }
}
