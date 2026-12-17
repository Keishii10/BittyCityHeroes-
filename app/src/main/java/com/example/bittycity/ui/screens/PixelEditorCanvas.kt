package com.example.bittycity.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bittycity.R
import com.example.bittycity.character.HeroSpriteRenderer
import com.example.bittycity.model.CharacterPalettes
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.PixelEdits
import com.example.bittycity.model.PreviewPose
import com.example.bittycity.model.SPRITE_SIZE
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.model.TRANSPARENT_CUTOUT_ARGB
import com.example.bittycity.ui.components.PixelSpriteImage
import com.example.bittycity.ui.theme.CapeCrimson
import com.example.bittycity.ui.theme.HeroCobalt
import com.example.bittycity.ui.theme.InkPlum
import com.example.bittycity.ui.theme.PaperCard
import com.example.bittycity.ui.theme.StarlightGold
import kotlin.math.abs

enum class PixelTool(val labelRes: Int, val icon: ImageVector) {
    BRUSH(R.string.tool_brush, Icons.Default.Brush),
    ERASER(R.string.tool_eraser, Icons.Default.AutoFixHigh),
    FILL(R.string.tool_fill, Icons.Default.FormatColorFill),
    PICKER(R.string.tool_picker, Icons.Default.Colorize),
    PAN(R.string.tool_pan, Icons.Default.OpenWith)
}

@Composable
fun PixelEditorStudio(
    hero: HeroProfile,
    facing: SpriteFacing,
    canUndo: Boolean,
    canRedo: Boolean,
    onFacingChange: (SpriteFacing) -> Unit,
    onBeginStroke: () -> Unit,
    onApplyPixels: (Map<Int, Int>) -> Unit,
    onCommitStroke: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClearFacing: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tool by remember { mutableStateOf(PixelTool.BRUSH) }
    var brushSize by remember { mutableIntStateOf(1) }
    var selectedColor by remember { mutableIntStateOf(0xFFE63946.toInt()) }
    var mirrorX by remember { mutableStateOf(true) }
    var showGrid by remember { mutableStateOf(true) }
    var eraserCutout by remember { mutableStateOf(false) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var showClearDialog by remember { mutableStateOf(false) }

    val basePixels = remember(hero.id, hero.body, hero.outfit, facing) {
        HeroSpriteRenderer.renderBasePixels(hero, facing)
    }
    val compositePixels = remember(hero.id, hero.revision, facing) {
        HeroSpriteRenderer.renderCompositePixels(hero, facing)
    }
    val miniSprite = remember(hero.id, hero.revision, facing) {
        HeroSpriteRenderer.getSprite(hero, facing, PreviewPose.IDLE, 0)
    }

    // Keep fresh references inside pointerInput lambdas
    val latestEdits by rememberUpdatedState(hero.pixelEdits.forFacing(facing))
    val latestComposite by rememberUpdatedState(compositePixels)
    val latestBase by rememberUpdatedState(basePixels)
    val latestTool by rememberUpdatedState(tool)
    val latestBrush by rememberUpdatedState(brushSize)
    val latestColor by rememberUpdatedState(selectedColor)
    val latestMirror by rememberUpdatedState(mirrorX)
    val latestCutout by rememberUpdatedState(eraserCutout)
    val latestZoom by rememberUpdatedState(zoom)
    val latestPanX by rememberUpdatedState(panX)
    val latestPanY by rememberUpdatedState(panY)

    fun screenToPixel(pos: Offset, canvasW: Float, canvasH: Float): Pair<Int, Int>? {
        val side = minOf(canvasW, canvasH)
        val z = latestZoom
        val scaledSide = side * z
        val originX = (canvasW - scaledSide) * 0.5f + latestPanX
        val originY = (canvasH - scaledSide) * 0.5f + latestPanY
        val px = ((pos.x - originX) / (scaledSide / SPRITE_SIZE)).toInt()
        val py = ((pos.y - originY) / (scaledSide / SPRITE_SIZE)).toInt()
        return if (px in 0 until SPRITE_SIZE && py in 0 until SPRITE_SIZE) px to py else null
    }

    fun paintPoint(map: MutableMap<Int, Int>, x: Int, y: Int, erasing: Boolean) {
        val size = latestBrush
        fun putOne(tx: Int, ty: Int) {
            if (tx !in 0 until SPRITE_SIZE || ty !in 0 until SPRITE_SIZE) return
            val key = PixelEdits.key(tx, ty)
            if (erasing) {
                if (latestCutout) {
                    map[key] = TRANSPARENT_CUTOUT_ARGB
                } else {
                    map.remove(key)
                }
            } else {
                map[key] = latestColor
            }
        }
        for (dy in 0 until size) {
            for (dx in 0 until size) {
                putOne(x + dx, y + dy)
                if (latestMirror && facing != SpriteFacing.SIDE) {
                    putOne(SPRITE_SIZE - 1 - (x + dx), y + dy)
                }
            }
        }
    }

    fun paintLine(x0: Int, y0: Int, x1: Int, y1: Int, erasing: Boolean) {
        val next = latestEdits.toMutableMap()
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        while (true) {
            paintPoint(next, cx, cy, erasing)
            if (cx == x1 && cy == y1) break
            val e2 = 2 * err
            if (e2 >= dy) { err += dy; cx += sx }
            if (e2 <= dx) { err += dx; cy += sy }
        }
        onApplyPixels(next)
    }

    fun floodFill(startX: Int, startY: Int) {
        val targetColor = latestComposite[startY * SPRITE_SIZE + startX]
        val fillColor = latestColor
        if (targetColor == fillColor) return
        val visited = BooleanArray(SPRITE_SIZE * SPRITE_SIZE)
        val queue = ArrayDeque<Int>()
        queue.add(PixelEdits.key(startX, startY))
        val next = latestEdits.toMutableMap()
        while (queue.isNotEmpty()) {
            val k = queue.removeFirst()
            if (visited[k]) continue
            if (latestComposite[k] != targetColor) continue
            visited[k] = true
            next[k] = fillColor
            val x = PixelEdits.xOf(k)
            val y = PixelEdits.yOf(k)
            if (x > 0) queue.add(PixelEdits.key(x - 1, y))
            if (x < SPRITE_SIZE - 1) queue.add(PixelEdits.key(x + 1, y))
            if (y > 0) queue.add(PixelEdits.key(x, y - 1))
            if (y < SPRITE_SIZE - 1) queue.add(PixelEdits.key(x, y + 1))
        }
        onBeginStroke()
        onApplyPixels(next)
        onCommitStroke()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        // Top row: Facing chips + live 1:1 thumbnail + Undo / Redo / Clear
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE0F2FE))
                        .border(2.dp, InkPlum, RoundedCornerShape(10.dp))
                ) {
                    PixelSpriteImage(bitmap = miniSprite, contentDescription = null, modifier = Modifier.size(34.dp))
                }
                SpriteFacing.entries.forEach { f ->
                    FilterChip(
                        selected = facing == f,
                        onClick = { onFacingChange(f) },
                        label = { Text(f.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("paint_facing_${f.key}")
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier.testTag("pixel_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = stringResource(R.string.undo))
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier.testTag("pixel_redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = stringResource(R.string.redo))
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Enlarged interactive 24x24 pixel canvas
        var lastPaintedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(3.dp, InkPlum),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .clipToBounds()
                .testTag("pixel_editor_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(facing) {
                        detectTapGestures { offset ->
                            val cell = screenToPixel(offset, size.width.toFloat(), size.height.toFloat()) ?: return@detectTapGestures
                            when (latestTool) {
                                PixelTool.BRUSH -> {
                                    onBeginStroke()
                                    paintLine(cell.first, cell.second, cell.first, cell.second, erasing = false)
                                    onCommitStroke()
                                }
                                PixelTool.ERASER -> {
                                    onBeginStroke()
                                    paintLine(cell.first, cell.second, cell.first, cell.second, erasing = true)
                                    onCommitStroke()
                                }
                                PixelTool.FILL -> floodFill(cell.first, cell.second)
                                PixelTool.PICKER -> {
                                    val sampled = latestComposite[cell.second * SPRITE_SIZE + cell.first]
                                    val fallback = latestBase[cell.second * SPRITE_SIZE + cell.first]
                                    val chosen = if ((sampled ushr 24) > 0) sampled else fallback
                                    if ((chosen ushr 24) > 0) {
                                        selectedColor = chosen or (0xFF shl 24)
                                        tool = PixelTool.BRUSH
                                    }
                                }
                                PixelTool.PAN -> Unit
                            }
                        }
                    }
                    .pointerInput(facing) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (latestTool == PixelTool.BRUSH || latestTool == PixelTool.ERASER) {
                                    onBeginStroke()
                                    val cell = screenToPixel(offset, size.width.toFloat(), size.height.toFloat())
                                    lastPaintedCell = cell
                                    if (cell != null) {
                                        paintLine(cell.first, cell.second, cell.first, cell.second, latestTool == PixelTool.ERASER)
                                    }
                                }
                            },
                            onDragEnd = {
                                if (latestTool == PixelTool.BRUSH || latestTool == PixelTool.ERASER) {
                                    onCommitStroke()
                                }
                                lastPaintedCell = null
                            },
                            onDragCancel = {
                                if (latestTool == PixelTool.BRUSH || latestTool == PixelTool.ERASER) {
                                    onCommitStroke()
                                }
                                lastPaintedCell = null
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (latestTool == PixelTool.PAN) {
                                    val maxPan = (size.width * (latestZoom - 1f) * 0.55f).coerceAtLeast(0f)
                                    panX = (panX + dragAmount.x).coerceIn(-maxPan, maxPan)
                                    panY = (panY + dragAmount.y).coerceIn(-maxPan, maxPan)
                                } else if (latestTool == PixelTool.BRUSH || latestTool == PixelTool.ERASER) {
                                    val cell = screenToPixel(change.position, size.width.toFloat(), size.height.toFloat())
                                    if (cell != null) {
                                        val prev = lastPaintedCell ?: cell
                                        paintLine(prev.first, prev.second, cell.first, cell.second, latestTool == PixelTool.ERASER)
                                        lastPaintedCell = cell
                                    }
                                }
                            }
                        )
                    }
            ) {
                val side = minOf(size.width, size.height)
                val scaledSide = side * zoom
                val cellSize = scaledSide / SPRITE_SIZE
                val originX = (size.width - scaledSide) * 0.5f + panX
                val originY = (size.height - scaledSide) * 0.5f + panY

                // Checkerboard transparency backdrop
                val cA = Color(0xFFF1F5F9)
                val cB = Color(0xFFE2E8F0)
                for (y in 0 until SPRITE_SIZE) {
                    for (x in 0 until SPRITE_SIZE) {
                        val left = originX + x * cellSize
                        val top = originY + y * cellSize
                        drawRect(
                            color = if ((x + y) % 2 == 0) cA else cB,
                            topLeft = Offset(left, top),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f)
                        )
                        val argb = compositePixels[y * SPRITE_SIZE + x]
                        if ((argb ushr 24) > 0) {
                            drawRect(
                                color = Color(argb),
                                topLeft = Offset(left, top),
                                size = Size(cellSize + 0.5f, cellSize + 0.5f)
                            )
                        }
                    }
                }

                // Crisp pixel grid lines
                if (showGrid) {
                    val gridColor = InkPlum.copy(alpha = 0.14f)
                    for (i in 0..SPRITE_SIZE) {
                        val gx = originX + i * cellSize
                        val gy = originY + i * cellSize
                        drawLine(gridColor, Offset(gx, originY), Offset(gx, originY + scaledSide), strokeWidth = 1f)
                        drawLine(gridColor, Offset(originX, gy), Offset(originX + scaledSide, gy), strokeWidth = 1f)
                    }
                }

                // Vertical mirror guide line
                if (mirrorX && facing != SpriteFacing.SIDE) {
                    val midX = originX + scaledSide * 0.5f
                    drawLine(HeroCobalt.copy(alpha = 0.5f), Offset(midX, originY), Offset(midX, originY + scaledSide), strokeWidth = 2f)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Tool bar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            items(PixelTool.entries) { item ->
                val active = tool == item
                Surface(
                    onClick = { tool = item },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) HeroCobalt else PaperCard,
                    border = BorderStroke(2.dp, if (active) InkPlum else InkPlum.copy(alpha = 0.25f)),
                    modifier = Modifier.testTag("pixel_tool_${item.name.lowercase()}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = stringResource(item.labelRes),
                            tint = if (active) Color.White else InkPlum,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            stringResource(item.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else InkPlum
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Options row: Brush size / Eraser mode / Mirror / Grid / Zoom / Clear
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (tool == PixelTool.BRUSH || tool == PixelTool.ERASER) {
                item {
                    FilterChip(
                        selected = brushSize == 2,
                        onClick = { brushSize = if (brushSize == 1) 2 else 1 },
                        label = { Text("${brushSize}px", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            if (tool == PixelTool.ERASER) {
                item {
                    FilterChip(
                        selected = eraserCutout,
                        onClick = { eraserCutout = !eraserCutout },
                        label = {
                            Text(
                                stringResource(if (eraserCutout) R.string.eraser_cutout else R.string.eraser_restore),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
            item {
                FilterChip(
                    selected = mirrorX && facing != SpriteFacing.SIDE,
                    enabled = facing != SpriteFacing.SIDE,
                    onClick = { mirrorX = !mirrorX },
                    leadingIcon = { Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(stringResource(R.string.mirror_x), style = MaterialTheme.typography.labelSmall) }
                )
            }
            item {
                FilterChip(
                    selected = showGrid,
                    onClick = { showGrid = !showGrid },
                    leadingIcon = { Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(stringResource(R.string.grid_toggle), style = MaterialTheme.typography.labelSmall) }
                )
            }
            item {
                IconButton(
                    onClick = {
                        zoom = (zoom - 0.5f).coerceAtLeast(1f)
                        if (zoom <= 1f) { panX = 0f; panY = 0f }
                    },
                    enabled = zoom > 1f,
                    modifier = Modifier.testTag("pixel_zoom_out")
                ) {
                    Icon(Icons.Default.ZoomOut, contentDescription = stringResource(R.string.zoom_out))
                }
            }
            item {
                Text(
                    "${(zoom * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkPlum,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { zoom = 1f; panX = 0f; panY = 0f }
                        .padding(horizontal = 4.dp)
                )
            }
            item {
                IconButton(
                    onClick = { zoom = (zoom + 0.5f).coerceAtMost(3.0f) },
                    enabled = zoom < 3.0f,
                    modifier = Modifier.testTag("pixel_zoom_in")
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = stringResource(R.string.zoom_in))
                }
            }
            item {
                IconButton(
                    onClick = { showClearDialog = true },
                    enabled = hero.pixelEdits.forFacing(facing).isNotEmpty(),
                    modifier = Modifier.testTag("pixel_clear_button")
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = stringResource(R.string.clear_pixels), tint = CapeCrimson)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // 28-color comic pixel-art swatch strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(CharacterPalettes.paintPalette) { argb ->
                val isSelected = selectedColor == argb
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(if (isSelected) 38.dp else 32.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (isSelected) 3.dp else 1.5.dp,
                            color = if (isSelected) StarlightGold else InkPlum,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedColor = argb
                            if (tool == PixelTool.ERASER || tool == PixelTool.PAN) tool = PixelTool.BRUSH
                        }
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.pixel_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.clear_pixels_title)) },
            text = { Text(stringResource(R.string.clear_pixels_message, facing.label)) },
            confirmButton = {
                TextButton(onClick = {
                    onClearFacing()
                    showClearDialog = false
                }) {
                    Text(stringResource(R.string.clear_pixels), color = CapeCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
