package com.example.bittycity.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bittycity.R
import com.example.bittycity.assets.AssetManager
import com.example.bittycity.assets.UiAsset
import com.example.bittycity.engine.GameEngine
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.HudSnapshot
import com.example.bittycity.model.MovementInput
import com.example.bittycity.ui.components.KenneyButton
import com.example.bittycity.ui.theme.HeroCobalt

private class InputHolder {
    var joyX: Float = 0f
    var joyY: Float = 0f
    var touchAscend: Boolean = false
    var touchDescend: Boolean = false
    val keysDown: MutableSet<Key> = mutableSetOf()

    fun build(): MovementInput {
        var kx = 0f
        var ky = 0f
        if (Key.A in keysDown || Key.DirectionLeft in keysDown) kx -= 1f
        if (Key.D in keysDown || Key.DirectionRight in keysDown) kx += 1f
        if (Key.W in keysDown || Key.DirectionUp in keysDown) ky -= 1f
        if (Key.S in keysDown || Key.DirectionDown in keysDown) ky += 1f
        val mx = if (kx != 0f || ky != 0f) kx else joyX
        val my = if (kx != 0f || ky != 0f) ky else joyY
        val ascend = touchAscend || Key.E in keysDown || Key.PageUp in keysDown
        val descend = touchDescend || Key.Q in keysDown || Key.C in keysDown || Key.PageDown in keysDown
        val shift = Key.ShiftLeft in keysDown || Key.ShiftRight in keysDown
        return MovementInput(mx, my, ascend, descend, shift)
    }

    fun clearAll() {
        joyX = 0f
        joyY = 0f
        touchAscend = false
        touchDescend = false
        keysDown.clear()
    }
}

@Composable
fun GameScreen(
    assetManager: AssetManager,
    engine: GameEngine,
    hero: HeroProfile,
    onEditHero: () -> Unit,
    onBackToRoster: () -> Unit
) {
    val renderer = remember(engine, assetManager) { CityWorldRenderer(engine, assetManager) }
    val inputHolder = remember { InputHolder() }
    val focusRequester = remember { FocusRequester() }
    val latestHero by rememberUpdatedState(hero)

    var showMenu by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var hud by remember { mutableStateOf(HudSnapshot()) }

    BackHandler {
        when {
            showHelp -> showHelp = false
            showMenu -> showMenu = false
            else -> {
                inputHolder.clearAll()
                showMenu = true
            }
        }
    }

    LaunchedEffect(showMenu, showHelp) {
        if (!showMenu && !showHelp) {
            runCatching { focusRequester.requestFocus() }
        } else {
            inputHolder.clearAll()
        }
    }

    // Real-time 60fps simulation loop using Compose frame clock
    LaunchedEffect(engine, showMenu, showHelp) {
        var lastNanos = withFrameNanos { it }
        var lastHudUpdateNanos = 0L
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            if (!showMenu && !showHelp) {
                val snap = engine.step(dt, inputHolder.build(), latestHero.outfit.topAccent)
                frameTick = now
                // Throttle HUD text recompositions to ~20Hz while canvas renders at full 60Hz
                if (now - lastHudUpdateNanos > 45_000_000L || snap.isFlying != hud.isFlying || snap.isSuperSpeedActive != hud.isSuperSpeedActive) {
                    hud = snap
                    lastHudUpdateNanos = now
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (showMenu || showHelp) return@onPreviewKeyEvent false
                val k = event.key
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        val wasDown = k in inputHolder.keysDown
                        inputHolder.keysDown.add(k)
                        if (!wasDown) {
                            when (k) {
                                Key.Spacebar -> { engine.triggerJump(); return@onPreviewKeyEvent true }
                                Key.F -> { engine.toggleFlight(); return@onPreviewKeyEvent true }
                                Key.Escape -> { showMenu = true; return@onPreviewKeyEvent true }
                                else -> Unit
                            }
                        }
                        k in MOVEMENT_KEYS
                    }
                    KeyEventType.KeyUp -> {
                        inputHolder.keysDown.remove(k)
                        k in MOVEMENT_KEYS || k == Key.Spacebar || k == Key.F
                    }
                    else -> false
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_world_canvas")
        ) {
            // Read frameTick so Compose invalidates the draw phase on every simulated frame
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTick
            renderer.draw(this, latestHero)
        }

        GameHudOverlay(
            assetManager = assetManager,
            map = engine.map,
            hero = hero,
            hud = hud,
            onJoystickChange = { x, y -> inputHolder.joyX = x; inputHolder.joyY = y },
            onJump = { engine.triggerJump() },
            onToggleFlight = { engine.toggleFlight() },
            onToggleSuperSpeed = { engine.toggleSuperSpeed() },
            onAscendChange = { inputHolder.touchAscend = it },
            onDescendChange = { inputHolder.touchDescend = it },
            onOpenMenu = { showMenu = true },
            onOpenHelp = { showHelp = true }
        )
    }

    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = { Text(stringResource(R.string.menu_title), style = MaterialTheme.typography.headlineMedium, color = HeroCobalt) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KenneyButton(
                        assetManager = assetManager,
                        asset = UiAsset.GREEN_BTN_RECT_GLOSS,
                        onClick = { showMenu = false },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("menu_resume_button")
                    ) {
                        Text(stringResource(R.string.menu_resume), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                    KenneyButton(
                        assetManager = assetManager,
                        asset = UiAsset.BLUE_BTN_RECT_GLOSS,
                        onClick = { showMenu = false; onEditHero() },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("menu_edit_hero_button")
                    ) {
                        Text(stringResource(R.string.menu_edit_hero), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                    KenneyButton(
                        assetManager = assetManager,
                        asset = UiAsset.BLUE_BTN_RECT_FLAT,
                        onClick = { engine.resetToPlaza(); showMenu = false },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("menu_reset_plaza_button")
                    ) {
                        Text(stringResource(R.string.menu_return_plaza), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                    KenneyButton(
                        assetManager = assetManager,
                        asset = UiAsset.GREY_BTN_RECT_FLAT,
                        onClick = { showMenu = false; onBackToRoster() },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("menu_switch_hero_button")
                    ) {
                        Text(stringResource(R.string.menu_switch_hero), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text(stringResource(R.string.controls_title), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    Text(stringResource(R.string.controls_touch_header), style = MaterialTheme.typography.titleMedium, color = HeroCobalt)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.controls_touch_body), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.controls_keyboard_header), style = MaterialTheme.typography.titleMedium, color = HeroCobalt)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.controls_keyboard_body), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.controls_assets_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) {
                    Text(stringResource(R.string.close), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private val MOVEMENT_KEYS = setOf(
    Key.W, Key.A, Key.S, Key.D,
    Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight,
    Key.E, Key.Q, Key.C, Key.PageUp, Key.PageDown,
    Key.ShiftLeft, Key.ShiftRight
)
