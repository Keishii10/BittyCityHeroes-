package com.example.bittycity.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.North
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.bittycity.R
import com.example.bittycity.assets.AssetManager
import com.example.bittycity.assets.UiAsset
import com.example.bittycity.character.HeroSpriteRenderer
import com.example.bittycity.model.CityMap
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.HudSnapshot
import com.example.bittycity.model.PreviewPose
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.model.TileType
import com.example.bittycity.ui.components.PixelSpriteImage
import com.example.bittycity.ui.theme.HeroCobalt
import com.example.bittycity.ui.theme.HeroSky
import com.example.bittycity.ui.theme.HudBorderLight
import com.example.bittycity.ui.theme.HudGlassDark
import com.example.bittycity.ui.theme.InkPlum
import com.example.bittycity.ui.theme.ParkEmerald
import com.example.bittycity.ui.theme.StarlightGold
import com.example.bittycity.ui.theme.SunsetOrange
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GameHudOverlay(
    assetManager: AssetManager,
    map: CityMap,
    hero: HeroProfile,
    hud: HudSnapshot,
    onJoystickChange: (Float, Float) -> Unit,
    onJump: () -> Unit,
    onToggleFlight: () -> Unit,
    onToggleSuperSpeed: () -> Unit,
    onAscendChange: (Boolean) -> Unit,
    onDescendChange: (Boolean) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenHelp: () -> Unit
) {
    var showMinimap by remember { mutableStateOf(true) }
    val portrait = remember(hero.id, hero.revision) {
        HeroSpriteRenderer.getSprite(hero, SpriteFacing.FRONT, PreviewPose.IDLE, 0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp)
    ) {
        // TOP-LEFT: Hero badge + Menu trigger
        Surface(
            onClick = onOpenMenu,
            shape = RoundedCornerShape(18.dp),
            color = HudGlassDark,
            border = BorderStroke(2.dp, HudBorderLight),
            modifier = Modifier
                .align(Alignment.TopStart)
                .testTag("hud_menu_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(HeroSky.copy(alpha = 0.25f))
                        .border(1.5.dp, StarlightGold, RoundedCornerShape(10.dp))
                ) {
                    PixelSpriteImage(bitmap = portrait, contentDescription = hero.name, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.width(106.dp)) {
                    Text(
                        text = hero.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = hud.districtName,
                        style = MaterialTheme.typography.labelSmall,
                        color = StarlightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.cd_hero_roster), tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        // TOP-CENTER: District discovery toast banner
        if (hud.districtBannerAlpha > 0.02f) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HeroCobalt.copy(alpha = 0.92f),
                border = BorderStroke(2.dp, StarlightGold),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 58.dp)
                    .alpha(hud.districtBannerAlpha)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(hud.districtName, style = MaterialTheme.typography.titleMedium, color = StarlightGold)
                    Text(hud.districtSubtitle, style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }

        // TOP-RIGHT: Altitude bar + minimap toggle + help button
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AltitudeBadge(assetManager, hud)
                Surface(
                    shape = CircleShape,
                    color = HudGlassDark,
                    border = BorderStroke(1.5.dp, HudBorderLight)
                ) {
                    IconButton(onClick = { showMinimap = !showMinimap }, modifier = Modifier.testTag("hud_minimap_toggle")) {
                        Icon(Icons.Default.Map, contentDescription = stringResource(R.string.cd_minimap), tint = if (showMinimap) StarlightGold else Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = HudGlassDark,
                    border = BorderStroke(1.5.dp, HudBorderLight)
                ) {
                    IconButton(onClick = onOpenHelp, modifier = Modifier.testTag("hud_help_button")) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = stringResource(R.string.cd_controls_help), tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            AnimatedVisibility(visible = showMinimap, enter = fadeIn(), exit = fadeOut()) {
                CityMinimap(map = map, playerNormX = hud.playerNormX, playerNormY = hud.playerNormY)
            }
        }

        // BOTTOM-LEFT: Analog Virtual Joystick
        VirtualJoystick(
            assetManager = assetManager,
            onMove = onJoystickChange,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 4.dp, bottom = 4.dp)
                .testTag("virtual_joystick")
        )

        // BOTTOM-RIGHT: Ergonomic Action Cluster (Ascend, Descend, Speed, Fly, Jump)
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 4.dp)
        ) {
            // Elevation controls row (active during Free Flight)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HoldActionButton(
                    assetManager = assetManager,
                    asset = if (hud.isFlying) UiAsset.BLUE_BTN_ROUND_GLOSS else UiAsset.GREY_BTN_ROUND_FLAT,
                    icon = Icons.Default.KeyboardArrowUp,
                    label = stringResource(R.string.btn_up),
                    enabled = hud.isFlying,
                    ringColor = HeroSky,
                    size = 58.dp,
                    onHoldChange = onAscendChange,
                    modifier = Modifier.testTag("btn_ascend")
                )
                HoldActionButton(
                    assetManager = assetManager,
                    asset = if (hud.isFlying) UiAsset.BLUE_BTN_ROUND_GLOSS else UiAsset.GREY_BTN_ROUND_FLAT,
                    icon = Icons.Default.KeyboardArrowDown,
                    label = stringResource(R.string.btn_down),
                    enabled = hud.isFlying,
                    ringColor = HeroSky,
                    size = 58.dp,
                    onHoldChange = onDescendChange,
                    modifier = Modifier.testTag("btn_descend")
                )
            }
            // Primary movement ability buttons
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TapActionButton(
                    assetManager = assetManager,
                    asset = if (hud.isSuperSpeedActive) UiAsset.GREEN_BTN_ROUND_GLOSS else UiAsset.GREY_BTN_ROUND_FLAT,
                    icon = Icons.Default.Bolt,
                    label = stringResource(R.string.btn_speed),
                    active = hud.isSuperSpeedActive,
                    ringColor = StarlightGold,
                    size = 58.dp,
                    onClick = onToggleSuperSpeed,
                    modifier = Modifier.testTag("btn_super_speed")
                )
                TapActionButton(
                    assetManager = assetManager,
                    asset = if (hud.isFlying) UiAsset.BLUE_BTN_ROUND_GLOSS else UiAsset.GREY_BTN_ROUND_FLAT,
                    icon = Icons.Default.FlightTakeoff,
                    label = stringResource(if (hud.isFlying) R.string.btn_land else R.string.btn_fly),
                    active = hud.isFlying,
                    ringColor = if (hud.isFlying) HeroSky else Color.Transparent,
                    size = 66.dp,
                    onClick = onToggleFlight,
                    modifier = Modifier.testTag("btn_toggle_flight")
                )
                TapActionButton(
                    assetManager = assetManager,
                    asset = if (hud.isFlying) UiAsset.GREY_BTN_ROUND_FLAT else UiAsset.GREEN_BTN_ROUND_GLOSS,
                    icon = Icons.Default.North,
                    label = stringResource(R.string.btn_jump),
                    active = false,
                    enabled = !hud.isFlying,
                    ringColor = ParkEmerald,
                    size = 70.dp,
                    onClick = onJump,
                    modifier = Modifier.testTag("btn_jump")
                )
            }
        }
    }
}

@Composable
private fun AltitudeBadge(assetManager: AssetManager, hud: HudSnapshot) {
    val barBg = remember { assetManager.ui(UiAsset.BAR_SHADOW_ROUND) }
    val barFill = remember(hud.isFlying) {
        assetManager.ui(if (hud.isFlying) UiAsset.BLUE_BAR_ROUND else UiAsset.GREEN_BAR_ROUND)
    }
    val label = when {
        hud.isFlying -> stringResource(R.string.alt_meters, hud.elevationMeters)
        hud.isOnRoof -> "${stringResource(R.string.alt_roof)} ${hud.elevationMeters}m"
        else -> stringResource(R.string.alt_ground)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = HudGlassDark,
        border = BorderStroke(1.5.dp, if (hud.isFlying) HeroSky else HudBorderLight),
        modifier = Modifier.testTag("hud_altitude_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (hud.isFlying) HeroSky else StarlightGold
            )
            Canvas(modifier = Modifier.size(width = 48.dp, height = 14.dp)) {
                val w = size.width.roundToInt().coerceAtLeast(1)
                val h = size.height.roundToInt().coerceAtLeast(1)
                drawImage(barBg, dstSize = IntSize(w, h))
                val fw = (w * hud.elevationFraction).roundToInt().coerceIn(0, w)
                if (fw > 2) {
                    val srcW = (barFill.width * hud.elevationFraction).roundToInt().coerceIn(1, barFill.width)
                    drawImage(barFill, srcSize = IntSize(srcW, barFill.height), dstSize = IntSize(fw, h))
                }
            }
        }
    }
}

@Composable
private fun CityMinimap(map: CityMap, playerNormX: Float, playerNormY: Float) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = HudGlassDark,
        border = BorderStroke(2.dp, InkPlum),
        modifier = Modifier.size(width = 96.dp, height = 82.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val cw = size.width / map.widthTiles
            val ch = size.height / map.heightTiles
            for (ty in 0 until map.heightTiles step 2) {
                for (tx in 0 until map.widthTiles step 2) {
                    val col = when (map.tileAt(tx, ty)) {
                        TileType.ROAD, TileType.ROAD_H, TileType.ROAD_V, TileType.CROSSWALK_H, TileType.CROSSWALK_V -> Color(0xFF475569)
                        TileType.WATER -> Color(0xFF38BDF8)
                        TileType.PLAZA -> Color(0xFFF3D5B5)
                        TileType.SIDEWALK -> Color(0xFFCBD5E1)
                        TileType.PARK_PATH, TileType.BRIDGE -> Color(0xFFE8C99B)
                        else -> Color(0xFF5AB054)
                    }
                    drawRect(col, Offset(tx * cw, ty * ch), Size(cw * 2f + 0.5f, ch * 2f + 0.5f))
                }
            }
            for (b in map.buildings) {
                drawRect(
                    color = if (b.isLandmark) StarlightGold else Color(0xFF1E3A6E),
                    topLeft = Offset(b.tileX * cw, b.tileY * ch),
                    size = Size(b.archetype.widthTiles * cw, b.archetype.depthTiles * ch)
                )
            }
            val px = playerNormX * size.width
            val py = playerNormY * size.height
            drawCircle(InkPlum, radius = 5f, center = Offset(px, py))
            drawCircle(SunsetOrange, radius = 3.5f, center = Offset(px, py))
        }
    }
}

@Composable
private fun VirtualJoystick(
    assetManager: AssetManager,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val baseImg = remember { assetManager.ui(UiAsset.PANEL_GLASS) }
    val knobImg = remember { assetManager.ui(UiAsset.BLUE_BTN_ROUND_GLOSS) }
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    val cd = stringResource(R.string.cd_joystick)

    Box(
        modifier = modifier
            .size(132.dp)
            .semantics { contentDescription = cd }
            .pointerInput(Unit) {
                val maxR = size.width * 0.34f
                val centerX = size.width * 0.5f
                val centerY = size.height * 0.5f
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    fun update(pos: Offset) {
                        val dx = pos.x - centerX
                        val dy = pos.y - centerY
                        val dist = hypot(dx, dy)
                        val clamped = dist.coerceAtMost(maxR)
                        val nx = if (dist > 0.01f) (dx / dist) * clamped else 0f
                        val ny = if (dist > 0.01f) (dy / dist) * clamped else 0f
                        knobX = nx
                        knobY = ny
                        onMove((nx / maxR).coerceIn(-1f, 1f), (ny / maxR).coerceIn(-1f, 1f))
                    }
                    update(down.position)
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                        update(change.position)
                    }
                    knobX = 0f
                    knobY = 0f
                    onMove(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = HudGlassDark.copy(alpha = 0.62f),
                radius = size.minDimension * 0.46f
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = size.minDimension * 0.46f,
                style = Stroke(width = 3f)
            )
            val pad = (size.width * 0.12f).roundToInt()
            drawImage(
                image = baseImg,
                dstOffset = IntOffset(pad, pad),
                dstSize = IntSize(size.width.roundToInt() - pad * 2, size.height.roundToInt() - pad * 2),
                alpha = 0.22f
            )
            val ks = (size.minDimension * 0.40f).roundToInt()
            val kx = (size.width * 0.5f + knobX - ks * 0.5f).roundToInt()
            val ky = (size.height * 0.5f + knobY - ks * 0.5f).roundToInt()
            drawImage(
                image = knobImg,
                dstOffset = IntOffset(kx, ky),
                dstSize = IntSize(ks, ks),
                alpha = 0.94f
            )
        }
    }
}

@Composable
private fun TapActionButton(
    assetManager: AssetManager,
    asset: UiAsset,
    icon: ImageVector,
    label: String,
    active: Boolean,
    ringColor: Color,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val img = remember(asset) { assetManager.ui(asset) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .size(size)
            .alpha(if (enabled) 1f else 0.48f)
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    onClick()
                    waitForUpOrCancellation()?.consume()
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawImage(img, dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt()))
            if (active) {
                drawRoundRect(
                    color = ringColor,
                    cornerRadius = CornerRadius(this.size.width * 0.35f),
                    style = Stroke(width = 4.5f)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

@Composable
private fun HoldActionButton(
    assetManager: AssetManager,
    asset: UiAsset,
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    ringColor: Color,
    size: Dp,
    onHoldChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val img = remember(asset) { assetManager.ui(asset) }
    var held by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .size(size)
            .alpha(if (enabled) 1f else 0.42f)
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .pointerInput(enabled) {
                if (!enabled) {
                    held = false
                    onHoldChange(false)
                    return@pointerInput
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    held = true
                    onHoldChange(true)
                    waitForUpOrCancellation()?.consume()
                    held = false
                    onHoldChange(false)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawImage(img, dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt()))
            if (held) {
                drawRoundRect(
                    color = ringColor,
                    cornerRadius = CornerRadius(this.size.width * 0.35f),
                    style = Stroke(width = 4.5f)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}
