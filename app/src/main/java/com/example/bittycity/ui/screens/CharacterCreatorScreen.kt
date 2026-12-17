package com.example.bittycity.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bittycity.R
import com.example.bittycity.assets.AssetManager
import com.example.bittycity.assets.UiAsset
import com.example.bittycity.model.AccessoryStyle
import com.example.bittycity.model.BodyShape
import com.example.bittycity.model.BottomStyle
import com.example.bittycity.model.CapeStyle
import com.example.bittycity.model.CharacterPalettes
import com.example.bittycity.model.ClothingCategory
import com.example.bittycity.model.EyeStyle
import com.example.bittycity.model.GenderPresentation
import com.example.bittycity.model.GloveStyle
import com.example.bittycity.model.HairStyle
import com.example.bittycity.model.HeadwearStyle
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.PreviewPose
import com.example.bittycity.model.ShoeStyle
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.model.TopStyle
import com.example.bittycity.ui.components.AnimatedHeroPreview
import com.example.bittycity.ui.components.KenneyButton
import com.example.bittycity.ui.theme.CapeCrimson
import com.example.bittycity.ui.theme.HeroCobalt
import com.example.bittycity.ui.theme.InkPlum
import com.example.bittycity.ui.theme.PaperCard
import com.example.bittycity.ui.theme.PaperCream
import com.example.bittycity.ui.theme.StarlightGold

@Composable
fun CharacterCreatorScreen(
    assetManager: AssetManager,
    draft: HeroProfile,
    hasUnsavedChanges: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onUpdateDraft: ((HeroProfile) -> HeroProfile) -> Unit,
    onRandomize: () -> Unit,
    onBeginStroke: () -> Unit,
    onApplyPixels: (SpriteFacing, Map<Int, Int>) -> Unit,
    onCommitStroke: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClearFacing: (SpriteFacing) -> Unit,
    onSave: () -> Unit,
    onSaveAndPlay: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var facing by remember { mutableStateOf(SpriteFacing.FRONT) }
    var pose by remember { mutableStateOf(PreviewPose.IDLE) }
    var selectedCategory by remember { mutableStateOf(ClothingCategory.TOP) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    fun handleBack() {
        if (hasUnsavedChanges) showDiscardDialog = true else onBack()
    }

    BackHandler(onBack = ::handleBack)

    val tabs = listOf(
        stringResource(R.string.tab_body),
        stringResource(R.string.tab_outfit),
        stringResource(R.string.tab_paint)
    )

    Scaffold(
        containerColor = PaperCream,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(color = HeroCobalt, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets(0))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = ::handleBack, modifier = Modifier.testTag("creator_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                        }
                        Text(
                            text = draft.name.ifBlank { stringResource(R.string.new_hero) },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = onRandomize, modifier = Modifier.testTag("creator_randomize_button")) {
                            Icon(Icons.Default.Casino, contentDescription = stringResource(R.string.randomize), tint = StarlightGold)
                        }
                        TextButton(onClick = onSave, modifier = Modifier.testTag("creator_save_button")) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.save), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = PaperCard,
                border = BorderStroke(1.5.dp, InkPlum.copy(alpha = 0.2f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KenneyButton(
                        assetManager = assetManager,
                        asset = UiAsset.BLUE_BTN_RECT_GLOSS,
                        onClick = onSave,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("creator_bottom_save_button")
                    ) {
                        Text(stringResource(R.string.save), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                    KenneyButton(
                        assetManager = assetManager,
                        asset = UiAsset.GREEN_BTN_RECT_GLOSS,
                        onClick = onSaveAndPlay,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .testTag("creator_save_play_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Text(stringResource(R.string.save_and_play), style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isWide = maxWidth >= 700.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CreatorPreviewColumn(
                        hero = draft,
                        facing = facing,
                        pose = pose,
                        onCycleFacing = { facing = cycleFacing(facing) },
                        onPoseChange = { pose = it },
                        modifier = Modifier
                            .width(260.dp)
                            .fillMaxHeight()
                    )
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        CreatorTabBar(tabs, selectedTab) { selectedTab = it }
                        CreatorTabContent(
                            selectedTab = selectedTab,
                            draft = draft,
                            facing = facing,
                            selectedCategory = selectedCategory,
                            canUndo = canUndo,
                            canRedo = canRedo,
                            onFacingChange = { facing = it },
                            onCategoryChange = { selectedCategory = it },
                            onUpdateDraft = onUpdateDraft,
                            onBeginStroke = onBeginStroke,
                            onApplyPixels = { onApplyPixels(facing, it) },
                            onCommitStroke = onCommitStroke,
                            onUndo = onUndo,
                            onRedo = onRedo,
                            onClearFacing = { onClearFacing(facing) },
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(top = 12.dp, bottom = 16.dp)
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    CreatorTabBar(tabs, selectedTab) { selectedTab = it }
                    // Hide redundant large preview banner while zoomed in on Pixel Paint tab
                    if (selectedTab != 2) {
                        CompactPreviewStrip(
                            hero = draft,
                            facing = facing,
                            pose = pose,
                            onCycleFacing = { facing = cycleFacing(facing) },
                            onPoseChange = { pose = it }
                        )
                    }
                    CreatorTabContent(
                        selectedTab = selectedTab,
                        draft = draft,
                        facing = facing,
                        selectedCategory = selectedCategory,
                        canUndo = canUndo,
                        canRedo = canRedo,
                        onFacingChange = { facing = it },
                        onCategoryChange = { selectedCategory = it },
                        onUpdateDraft = onUpdateDraft,
                        onBeginStroke = onBeginStroke,
                        onApplyPixels = { onApplyPixels(facing, it) },
                        onCommitStroke = onCommitStroke,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        onClearFacing = { onClearFacing(facing) },
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.discard_title)) },
            text = { Text(stringResource(R.string.discard_message)) },
            confirmButton = {
                TextButton(onClick = { showDiscardDialog = false; onBack() }) {
                    Text(stringResource(R.string.discard), color = CapeCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.keep_editing))
                }
            }
        )
    }
}

@Composable
private fun CreatorTabBar(tabs: List<String>, selectedTab: Int, onSelect: (Int) -> Unit) {
    TabRow(selectedTabIndex = selectedTab, containerColor = PaperCard) {
        tabs.forEachIndexed { idx, title ->
            Tab(
                selected = selectedTab == idx,
                onClick = { onSelect(idx) },
                text = { Text(title, style = MaterialTheme.typography.titleMedium) },
                modifier = Modifier.testTag("creator_tab_$idx")
            )
        }
    }
}

@Composable
private fun CompactPreviewStrip(
    hero: HeroProfile,
    facing: SpriteFacing,
    pose: PreviewPose,
    onCycleFacing: () -> Unit,
    onPoseChange: (PreviewPose) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Color(0xFFDBEAFE), Color(0xFFE0F2FE), Color(0xFFFEF3C7))))
            .border(1.dp, InkPlum.copy(alpha = 0.15f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        AnimatedHeroPreview(
            hero = hero,
            facing = facing,
            pose = pose,
            baseSize = 76.dp,
            modifier = Modifier.clickable(onClick = onCycleFacing)
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "${hero.body.shape.label} • ${facing.label}",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPlum
                )
                IconButton(onClick = onCycleFacing) {
                    Icon(Icons.Default.RotateRight, contentDescription = facing.label, tint = HeroCobalt)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PreviewPose.entries.forEach { p ->
                    FilterChip(
                        selected = pose == p,
                        onClick = { onPoseChange(p) },
                        label = { Text(p.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatorPreviewColumn(
    hero: HeroProfile,
    facing: SpriteFacing,
    pose: PreviewPose,
    onCycleFacing: () -> Unit,
    onPoseChange: (PreviewPose) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PaperCard,
        border = BorderStroke(2.5.dp, InkPlum),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            AnimatedHeroPreview(
                hero = hero,
                facing = facing,
                pose = pose,
                baseSize = 112.dp,
                modifier = Modifier.clickable(onClick = onCycleFacing)
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onCycleFacing) {
                Icon(Icons.Default.RotateRight, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(facing.label)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PreviewPose.entries.forEach { p ->
                    FilterChip(
                        selected = pose == p,
                        onClick = { onPoseChange(p) },
                        label = { Text(p.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatorTabContent(
    selectedTab: Int,
    draft: HeroProfile,
    facing: SpriteFacing,
    selectedCategory: ClothingCategory,
    canUndo: Boolean,
    canRedo: Boolean,
    onFacingChange: (SpriteFacing) -> Unit,
    onCategoryChange: (ClothingCategory) -> Unit,
    onUpdateDraft: ((HeroProfile) -> HeroProfile) -> Unit,
    onBeginStroke: () -> Unit,
    onApplyPixels: (Map<Int, Int>) -> Unit,
    onCommitStroke: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClearFacing: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        when (selectedTab) {
            0 -> BodyEditorTab(draft, onUpdateDraft)
            1 -> OutfitEditorTab(draft, selectedCategory, onCategoryChange, onUpdateDraft)
            2 -> PixelEditorStudio(
                hero = draft,
                facing = facing,
                canUndo = canUndo,
                canRedo = canRedo,
                onFacingChange = onFacingChange,
                onBeginStroke = onBeginStroke,
                onApplyPixels = onApplyPixels,
                onCommitStroke = onCommitStroke,
                onUndo = onUndo,
                onRedo = onRedo,
                onClearFacing = onClearFacing
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyEditorTab(
    draft: HeroProfile,
    onUpdateDraft: ((HeroProfile) -> HeroProfile) -> Unit
) {
    val body = draft.body
    OutlinedTextField(
        value = draft.name,
        onValueChange = { raw -> onUpdateDraft { it.copy(name = raw.take(24)) } },
        label = { Text(stringResource(R.string.hero_name_label)) },
        placeholder = { Text(stringResource(R.string.hero_name_placeholder)) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_name_input")
    )

    SectionTitle(stringResource(R.string.presentation_label))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GenderPresentation.entries.forEach { pres ->
            FilterChip(
                selected = body.presentation == pres,
                onClick = { onUpdateDraft { it.copy(body = it.body.copy(presentation = pres)) } },
                label = { Text(pres.label) },
                modifier = Modifier.testTag("pres_${pres.name.lowercase()}")
            )
        }
    }

    SectionTitle(stringResource(R.string.body_shape_label))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BodyShape.entries.forEach { shape ->
            val selected = body.shape == shape
            Surface(
                onClick = { onUpdateDraft { it.copy(body = it.body.copy(shape = shape)) } },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) HeroCobalt else PaperCard,
                border = BorderStroke(2.dp, if (selected) InkPlum else InkPlum.copy(alpha = 0.22f)),
                modifier = Modifier.testTag("shape_${shape.name.lowercase()}")
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(shape.label, style = MaterialTheme.typography.titleMedium, color = if (selected) Color.White else InkPlum)
                    Text(shape.tagline, style = MaterialTheme.typography.labelSmall, color = if (selected) StarlightGold else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    SectionTitle(stringResource(R.string.proportions_label))
    ProportionSlider(
        label = stringResource(R.string.height_label),
        value = body.heightScale,
        range = 0.80f..1.28f,
        onChange = { v -> onUpdateDraft { it.copy(body = it.body.copy(heightScale = v)) } }
    )
    ProportionSlider(
        label = stringResource(R.string.size_label),
        value = body.overallScale,
        range = 0.82f..1.28f,
        onChange = { v -> onUpdateDraft { it.copy(body = it.body.copy(overallScale = v)) } }
    )
    ProportionSlider(
        label = stringResource(R.string.head_ratio_label),
        value = body.headScale,
        range = 0.85f..1.20f,
        onChange = { v -> onUpdateDraft { it.copy(body = it.body.copy(headScale = v)) } }
    )

    SectionTitle(stringResource(R.string.skin_tone_label))
    ColorSwatchRow(
        colors = CharacterPalettes.skinTones,
        selected = body.skinColor,
        onSelect = { c -> onUpdateDraft { it.copy(body = it.body.copy(skinColor = c)) } }
    )

    SectionTitle(stringResource(R.string.eye_style_label))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EyeStyle.entries.forEach { st ->
            FilterChip(
                selected = body.eyeStyle == st,
                onClick = { onUpdateDraft { it.copy(body = it.body.copy(eyeStyle = st)) } },
                label = { Text(st.label) }
            )
        }
    }

    SectionTitle(stringResource(R.string.eye_color_label))
    ColorSwatchRow(
        colors = CharacterPalettes.costumeColors,
        selected = body.eyeColor,
        onSelect = { c -> onUpdateDraft { it.copy(body = it.body.copy(eyeColor = c)) } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutfitEditorTab(
    draft: HeroProfile,
    selectedCategory: ClothingCategory,
    onCategoryChange: (ClothingCategory) -> Unit,
    onUpdateDraft: ((HeroProfile) -> HeroProfile) -> Unit
) {
    val o = draft.outfit
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        items(ClothingCategory.entries) { cat ->
            FilterChip(
                selected = selectedCategory == cat,
                onClick = { onCategoryChange(cat) },
                label = { Text(cat.label) },
                modifier = Modifier.testTag("outfit_cat_${cat.name.lowercase()}")
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    val options: List<Pair<String, Boolean>>
    val onPickIndex: (Int) -> Unit
    val primaryColor: Int
    val onPrimary: (Int) -> Unit
    val accentColor: Int?
    val onAccent: ((Int) -> Unit)?
    val palette: List<Int>

    when (selectedCategory) {
        ClothingCategory.HAIR -> {
            options = HairStyle.entries.map { it.label to (o.hairStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(hairStyle = HairStyle.entries[i])) } }
            primaryColor = o.hairColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(hairColor = c)) } }
            accentColor = null; onAccent = null; palette = CharacterPalettes.hairColors
        }
        ClothingCategory.HEADWEAR -> {
            options = HeadwearStyle.entries.map { it.label to (o.headwearStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(headwearStyle = HeadwearStyle.entries[i])) } }
            primaryColor = o.headwearColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(headwearColor = c)) } }
            accentColor = o.headwearAccent
            onAccent = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(headwearAccent = c)) } }
            palette = CharacterPalettes.costumeColors
        }
        ClothingCategory.TOP -> {
            options = TopStyle.entries.map { it.label to (o.topStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(topStyle = TopStyle.entries[i])) } }
            primaryColor = o.topColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(topColor = c)) } }
            accentColor = o.topAccent
            onAccent = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(topAccent = c)) } }
            palette = CharacterPalettes.costumeColors
        }
        ClothingCategory.BOTTOM -> {
            options = BottomStyle.entries.map { it.label to (o.bottomStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(bottomStyle = BottomStyle.entries[i])) } }
            primaryColor = o.bottomColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(bottomColor = c)) } }
            accentColor = null; onAccent = null; palette = CharacterPalettes.costumeColors
        }
        ClothingCategory.SHOES -> {
            options = ShoeStyle.entries.map { it.label to (o.shoeStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(shoeStyle = ShoeStyle.entries[i])) } }
            primaryColor = o.shoeColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(shoeColor = c)) } }
            accentColor = null; onAccent = null; palette = CharacterPalettes.costumeColors
        }
        ClothingCategory.GLOVES -> {
            options = GloveStyle.entries.map { it.label to (o.gloveStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(gloveStyle = GloveStyle.entries[i])) } }
            primaryColor = o.gloveColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(gloveColor = c)) } }
            accentColor = null; onAccent = null; palette = CharacterPalettes.costumeColors
        }
        ClothingCategory.CAPE -> {
            options = CapeStyle.entries.map { it.label to (o.capeStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(capeStyle = CapeStyle.entries[i])) } }
            primaryColor = o.capeColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(capeColor = c)) } }
            accentColor = o.capeAccent
            onAccent = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(capeAccent = c)) } }
            palette = CharacterPalettes.costumeColors
        }
        ClothingCategory.ACCESSORY -> {
            options = AccessoryStyle.entries.map { it.label to (o.accessoryStyle == it) }
            onPickIndex = { i -> onUpdateDraft { it.copy(outfit = it.outfit.copy(accessoryStyle = AccessoryStyle.entries[i])) } }
            primaryColor = o.accessoryColor
            onPrimary = { c -> onUpdateDraft { it.copy(outfit = it.outfit.copy(accessoryColor = c)) } }
            accentColor = null; onAccent = null; palette = CharacterPalettes.costumeColors
        }
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { idx, (label, isSelected) ->
            Surface(
                onClick = { onPickIndex(idx) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) HeroCobalt else PaperCard,
                border = BorderStroke(2.dp, if (isSelected) InkPlum else InkPlum.copy(alpha = 0.2f))
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) Color.White else InkPlum,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }

    SectionTitle(stringResource(R.string.primary_color_label))
    ColorSwatchRow(colors = palette, selected = primaryColor, onSelect = onPrimary)

    if (accentColor != null && onAccent != null) {
        SectionTitle(stringResource(R.string.accent_color_label))
        ColorSwatchRow(colors = CharacterPalettes.costumeColors, selected = accentColor, onSelect = onAccent)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Spacer(Modifier.height(14.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, color = InkPlum)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun ProportionSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkPlum, modifier = Modifier.width(96.dp))
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.weight(1f)
        )
        Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = HeroCobalt, modifier = Modifier.width(42.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatchRow(colors: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        colors.forEach { argb ->
            val isSelected = selected == argb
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
                    .clickable { onSelect(argb) }
            )
        }
    }
}

private fun cycleFacing(f: SpriteFacing): SpriteFacing = when (f) {
    SpriteFacing.FRONT -> SpriteFacing.SIDE
    SpriteFacing.SIDE -> SpriteFacing.BACK
    SpriteFacing.BACK -> SpriteFacing.FRONT
}
