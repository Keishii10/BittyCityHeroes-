package com.example.bittycity.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.bittycity.R
import com.example.bittycity.character.HeroSpriteRenderer
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.PreviewPose
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.ui.theme.HeroSky
import com.example.bittycity.ui.theme.InkPlum
import kotlinx.coroutines.delay

@Composable
fun AnimatedHeroPreview(
    hero: HeroProfile,
    facing: SpriteFacing = SpriteFacing.FRONT,
    pose: PreviewPose = PreviewPose.IDLE,
    baseSize: Dp = 112.dp,
    animate: Boolean = true,
    reflectProportions: Boolean = true,
    modifier: Modifier = Modifier
) {
    var frame by remember { mutableIntStateOf(0) }
    LaunchedEffect(animate, pose) {
        if (!animate) {
            frame = 0
            return@LaunchedEffect
        }
        val periodMs = when (pose) {
            PreviewPose.IDLE -> 380L
            PreviewPose.WALK -> 150L
            PreviewPose.FLY -> 160L
        }
        while (true) {
            delay(periodMs)
            frame = (frame + 1) and 3
        }
    }

    val sprite = remember(hero.id, hero.revision, facing, pose, frame) {
        HeroSpriteRenderer.getSprite(hero, facing, pose, frame)
    }

    val scaleW = if (reflectProportions) hero.body.overallScale else 1f
    val scaleH = if (reflectProportions) hero.body.overallScale * hero.body.heightScale else 1f
    val spriteW = (baseSize * scaleW).coerceIn(36.dp, baseSize * 1.32f)
    val spriteH = (baseSize * scaleH).coerceIn(36.dp, baseSize * 1.38f)
    val flyLift = if (pose == PreviewPose.FLY) {
        val bob = if (frame % 2 == 0) 0.dp else (-3).dp
        (-10).dp + bob
    } else 0.dp

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier.size(width = baseSize * 1.3f, height = baseSize * 1.45f)
    ) {
        // Ground shadow reflecting elevation when flying
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shadowFrac = if (pose == PreviewPose.FLY) 0.36f else 0.54f
            val sw = size.width * shadowFrac * scaleW.coerceIn(0.8f, 1.2f)
            val sh = sw * 0.28f
            drawOval(
                color = InkPlum.copy(alpha = if (pose == PreviewPose.FLY) 0.20f else 0.32f),
                topLeft = Offset((size.width - sw) * 0.5f, size.height - sh - 6f),
                size = Size(sw, sh)
            )
            if (pose == PreviewPose.FLY) {
                drawOval(
                    color = HeroSky.copy(alpha = 0.25f),
                    topLeft = Offset((size.width - sw * 1.35f) * 0.5f, size.height - sh * 1.1f - 6f),
                    size = Size(sw * 1.35f, sh * 1.1f)
                )
            }
        }
        PixelSpriteImage(
            bitmap = sprite,
            contentDescription = stringResource(R.string.cd_hero_sprite),
            modifier = Modifier
                .offset(y = (-8).dp + flyLift)
                .size(width = spriteW, height = spriteH)
        )
    }
}
