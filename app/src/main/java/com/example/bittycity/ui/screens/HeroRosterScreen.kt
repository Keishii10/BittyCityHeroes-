package com.example.bittycity.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bittycity.R
import com.example.bittycity.assets.AssetManager
import com.example.bittycity.assets.UiAsset
import com.example.bittycity.character.HeroSpriteRenderer
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.PreviewPose
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.ui.components.AnimatedHeroPreview
import com.example.bittycity.ui.components.KenneyButton
import com.example.bittycity.ui.components.PixelSpriteImage
import com.example.bittycity.ui.theme.CapeCrimson
import com.example.bittycity.ui.theme.CivicTeal
import com.example.bittycity.ui.theme.HeroCobalt
import com.example.bittycity.ui.theme.HeroSky
import com.example.bittycity.ui.theme.InkPlum
import com.example.bittycity.ui.theme.PaperCream
import com.example.bittycity.ui.theme.StarlightGold
import com.example.bittycity.ui.theme.SunsetOrange

@Composable
fun HeroRosterScreen(
    assetManager: AssetManager,
    heroes: List<HeroProfile>,
    selectedHero: HeroProfile,
    onSelectHero: (String) -> Unit,
    onPlay: () -> Unit,
    onNewHero: () -> Unit,
    onEditHero: (HeroProfile) -> Unit,
    onDuplicateHero: (HeroProfile) -> Unit,
    onDeleteHero: (String) -> Unit
) {
    var pose by remember { mutableStateOf(PreviewPose.IDLE) }
    var facing by remember { mutableStateOf(SpriteFacing.FRONT) }
    var pendingDelete by remember { mutableStateOf<HeroProfile?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Stylized sunlit comic-book skyline diorama backdrop
        ComicSkylineBackdrop(modifier = Modifier.fillMaxSize())

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val isWide = maxWidth >= 700.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        TitleBanner(assetManager)
                        Spacer(Modifier.height(14.dp))
                        HeroShowcasePanel(
                            assetManager = assetManager,
                            hero = selectedHero,
                            pose = pose,
                            facing = facing,
                            canDelete = heroes.size > 1,
                            onPoseChange = { pose = it },
                            onCycleFacing = { facing = nextFacing(facing) },
                            onEdit = { onEditHero(selectedHero) },
                            onDuplicate = { onDuplicateHero(selectedHero) },
                            onDelete = { pendingDelete = selectedHero },
                            onPlay = onPlay
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        RosterHeader(heroCount = heroes.size, onNewHero = onNewHero)
                        Spacer(Modifier.height(10.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 132.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(heroes, key = { it.id }) { hero ->
                                RosterHeroCard(
                                    hero = hero,
                                    selected = hero.id == selectedHero.id,
                                    onClick = { onSelectHero(hero.id) }
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TitleBanner(assetManager)
                    Spacer(Modifier.height(12.dp))
                    HeroShowcasePanel(
                        assetManager = assetManager,
                        hero = selectedHero,
                        pose = pose,
                        facing = facing,
                        canDelete = heroes.size > 1,
                        onPoseChange = { pose = it },
                        onCycleFacing = { facing = nextFacing(facing) },
                        onEdit = { onEditHero(selectedHero) },
                        onDuplicate = { onDuplicateHero(selectedHero) },
                        onDelete = { pendingDelete = selectedHero },
                        onPlay = onPlay
                    )
                    Spacer(Modifier.height(16.dp))
                    RosterHeader(heroCount = heroes.size, onNewHero = onNewHero)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(heroes, key = { it.id }) { hero ->
                            RosterHeroCard(
                                hero = hero,
                                selected = hero.id == selectedHero.id,
                                onClick = { onSelectHero(hero.id) },
                                modifier = Modifier.width(116.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_hero_title, target.name)) },
            text = { Text(stringResource(R.string.delete_hero_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteHero(target.id)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_hero_button")
                ) {
                    Text(stringResource(R.string.delete_hero), color = CapeCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun TitleBanner(assetManager: AssetManager) {
    val starImg = remember { assetManager.ui(UiAsset.BLUE_STAR) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelSpriteImage(bitmap = starImg, contentDescription = null, modifier = Modifier.size(22.dp))
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = StarlightGold
            )
            PixelSpriteImage(bitmap = starImg, contentDescription = null, modifier = Modifier.size(22.dp))
        }
        Surface(
            color = InkPlum.copy(alpha = 0.72f),
            shape = CircleShape,
            border = BorderStroke(1.5.dp, StarlightGold.copy(alpha = 0.8f))
        ) {
            Text(
                text = stringResource(R.string.tagline).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun HeroShowcasePanel(
    assetManager: AssetManager,
    hero: HeroProfile,
    pose: PreviewPose,
    facing: SpriteFacing,
    canDelete: Boolean,
    onPoseChange: (PreviewPose) -> Unit,
    onCycleFacing: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onPlay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PaperCream.copy(alpha = 0.96f),
        border = BorderStroke(3.dp, InkPlum),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hero.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPlum,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${hero.body.shape.label} • ${hero.outfit.capeStyle.label}" +
                            if (hero.pixelEdits.totalCount > 0) " • ${hero.pixelEdits.totalCount}px" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onCycleFacing,
                    modifier = Modifier.testTag("rotate_hero_button")
                ) {
                    Icon(Icons.Default.RotateRight, contentDescription = facing.label, tint = HeroCobalt)
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFDBEAFE), Color(0xFFE0F2FE), Color(0xFFFEF3C7))
                        )
                    )
                    .border(2.dp, InkPlum.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onCycleFacing)
            ) {
                AnimatedHeroPreview(
                    hero = hero,
                    facing = facing,
                    pose = pose,
                    baseSize = 104.dp
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PreviewPose.entries.forEach { option ->
                    FilterChip(
                        selected = pose == option,
                        onClick = { onPoseChange(option) },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("pose_${option.name.lowercase()}_chip")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            KenneyButton(
                assetManager = assetManager,
                asset = UiAsset.GREEN_BTN_RECT_GLOSS,
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("play_hero_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    Text(
                        text = stringResource(R.string.play_as_hero, hero.name.uppercase()),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KenneyButton(
                    assetManager = assetManager,
                    asset = UiAsset.BLUE_BTN_RECT_GLOSS,
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_hero_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.edit_hero), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, InkPlum.copy(alpha = 0.25f))
                ) {
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier.testTag("duplicate_hero_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.duplicate_hero), tint = HeroCobalt)
                    }
                }
                if (canDelete) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, CapeCrimson.copy(alpha = 0.35f))
                    ) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_hero_button")
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.delete_hero), tint = CapeCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RosterHeader(heroCount: Int, onNewHero: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "${stringResource(R.string.your_heroes)} ($heroCount)",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Surface(
            onClick = onNewHero,
            shape = RoundedCornerShape(14.dp),
            color = StarlightGold,
            border = BorderStroke(2.5.dp, InkPlum),
            modifier = Modifier.testTag("new_hero_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = InkPlum, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.new_hero), style = MaterialTheme.typography.labelLarge, color = InkPlum)
            }
        }
    }
}

@Composable
private fun RosterHeroCard(
    hero: HeroProfile,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sprite = remember(hero.id, hero.revision) {
        HeroSpriteRenderer.getSprite(hero, SpriteFacing.FRONT, PreviewPose.IDLE, 0)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) Color(0xFFFFFBEB) else PaperCream.copy(alpha = 0.92f),
        border = BorderStroke(if (selected) 3.dp else 2.dp, if (selected) StarlightGold else InkPlum),
        shadowElevation = if (selected) 6.dp else 2.dp,
        modifier = modifier.testTag("roster_hero_${hero.id}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) HeroSky.copy(alpha = 0.25f) else Color(0xFFE2E8F0))
            ) {
                PixelSpriteImage(
                    bitmap = sprite,
                    contentDescription = hero.name,
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = hero.name,
                style = MaterialTheme.typography.titleMedium,
                color = InkPlum,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = hero.body.shape.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ComicSkylineBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(HeroCobalt, Color(0xFF2563A8), Color(0xFF38BDF8), Color(0xFFFDE68A))
            )
        )
        // Soft sunlit clouds
        val cloudColor = Color.White.copy(alpha = 0.22f)
        drawOval(cloudColor, Offset(size.width * 0.08f, size.height * 0.12f), Size(180f, 52f))
        drawOval(cloudColor, Offset(size.width * 0.62f, size.height * 0.18f), Size(220f, 60f))
        drawOval(cloudColor, Offset(size.width * 0.32f, size.height * 0.28f), Size(160f, 44f))

        // Stylized colorful skyline silhouette at bottom
        val baseY = size.height
        val colors = listOf(Color(0xFF142A50), CivicTeal.copy(alpha = 0.55f), SunsetOrange.copy(alpha = 0.55f), Color(0xFF1E3A6E))
        val bars = listOf(0.24f, 0.34f, 0.19f, 0.42f, 0.28f, 0.38f, 0.22f, 0.32f, 0.26f)
        val bw = size.width / bars.size
        bars.forEachIndexed { i, hf ->
            val bh = size.height * hf
            val x = i * bw
            drawRect(
                color = colors[i % colors.size],
                topLeft = Offset(x, baseY - bh),
                size = Size(bw + 2f, bh)
            )
            // Tiny lit windows
            val winCol = StarlightGold.copy(alpha = 0.35f)
            var wy = baseY - bh + 22f
            while (wy < baseY - 24f) {
                drawRect(winCol, Offset(x + bw * 0.24f, wy), Size(bw * 0.18f, 12f))
                drawRect(winCol, Offset(x + bw * 0.58f, wy), Size(bw * 0.18f, 12f))
                wy += 28f
            }
        }
    }
}

private fun nextFacing(current: SpriteFacing): SpriteFacing = when (current) {
    SpriteFacing.FRONT -> SpriteFacing.SIDE
    SpriteFacing.SIDE -> SpriteFacing.BACK
    SpriteFacing.BACK -> SpriteFacing.FRONT
}
