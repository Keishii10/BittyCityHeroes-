package com.example.bittycity.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bittycity.assets.AssetManager
import com.example.bittycity.data.CharacterRepository
import com.example.bittycity.engine.GameEngine
import com.example.bittycity.model.AccessoryStyle
import com.example.bittycity.model.BodyConfig
import com.example.bittycity.model.BodyShape
import com.example.bittycity.model.BottomStyle
import com.example.bittycity.model.CapeStyle
import com.example.bittycity.model.CharacterPalettes
import com.example.bittycity.model.EyeStyle
import com.example.bittycity.model.GenderPresentation
import com.example.bittycity.model.GloveStyle
import com.example.bittycity.model.HairStyle
import com.example.bittycity.model.HeadwearStyle
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.OutfitConfig
import com.example.bittycity.model.PixelEdits
import com.example.bittycity.model.ShoeStyle
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.model.StarterHeroes
import com.example.bittycity.model.TopStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class BittyCityViewModel(application: Application) : AndroidViewModel(application) {
    val assetManager = AssetManager(application)
    val repository = CharacterRepository(application)
    val gameEngine = GameEngine()

    val heroes: StateFlow<List<HeroProfile>> = repository.heroes
    val selectedHeroId: StateFlow<String?> = repository.selectedHeroId

    val selectedHero: StateFlow<HeroProfile> = combine(heroes, selectedHeroId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull() ?: StarterHeroes.defaults().first()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.getSelectedHero())

    private val _draft = MutableStateFlow(HeroProfile())
    val draft: StateFlow<HeroProfile> = _draft.asStateFlow()

    private val _hasUnsavedChanges = MutableStateFlow(false)
    val hasUnsavedChanges: StateFlow<Boolean> = _hasUnsavedChanges.asStateFlow()

    private val _undoStack = MutableStateFlow<List<PixelEdits>>(emptyList())
    private val _redoStack = MutableStateFlow<List<PixelEdits>>(emptyList())
    val canUndo: StateFlow<Boolean> = _undoStack
        .combine(_redoStack) { u, _ -> u.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    val canRedo: StateFlow<Boolean> = _redoStack
        .combine(_undoStack) { r, _ -> r.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private var strokeBaseline: PixelEdits? = null

    fun selectHero(id: String) {
        viewModelScope.launch { repository.selectHero(id) }
    }

    fun duplicateHero(hero: HeroProfile) {
        viewModelScope.launch { repository.duplicateHero(hero) }
    }

    fun deleteHero(id: String) {
        viewModelScope.launch { repository.deleteHero(id) }
    }

    fun startNewHero() {
        _draft.value = randomHero(name = randomHeroName())
        _undoStack.value = emptyList()
        _redoStack.value = emptyList()
        strokeBaseline = null
        _hasUnsavedChanges.value = true
    }

    fun startEditing(hero: HeroProfile) {
        _draft.value = hero.copy()
        _undoStack.value = emptyList()
        _redoStack.value = emptyList()
        strokeBaseline = null
        _hasUnsavedChanges.value = false
    }

    fun updateDraft(transform: (HeroProfile) -> HeroProfile) {
        _draft.value = transform(_draft.value).bump()
        _hasUnsavedChanges.value = true
    }

    fun randomizeDraft() {
        val current = _draft.value
        val fresh = randomHero(name = current.name.ifBlank { randomHeroName() })
        _draft.value = fresh.copy(id = current.id, revision = current.revision + 1L)
        _undoStack.value = emptyList()
        _redoStack.value = emptyList()
        _hasUnsavedChanges.value = true
    }

    fun beginPixelStroke() {
        strokeBaseline = _draft.value.pixelEdits
    }

    fun applyPixelMap(facing: SpriteFacing, nextMap: Map<Int, Int>) {
        val cur = _draft.value
        if (cur.pixelEdits.forFacing(facing) == nextMap) return
        _draft.value = cur.copy(pixelEdits = cur.pixelEdits.withFacing(facing, nextMap)).bump()
        _hasUnsavedChanges.value = true
    }

    fun commitPixelStroke() {
        val base = strokeBaseline ?: return
        strokeBaseline = null
        if (base != _draft.value.pixelEdits) {
            _undoStack.value = (_undoStack.value + base).takeLast(40)
            _redoStack.value = emptyList()
        }
    }

    fun undoPixelEdit() {
        val stack = _undoStack.value
        if (stack.isEmpty()) return
        val prev = stack.last()
        _undoStack.value = stack.dropLast(1)
        _redoStack.value = (_redoStack.value + _draft.value.pixelEdits).takeLast(40)
        _draft.value = _draft.value.copy(pixelEdits = prev).bump()
        _hasUnsavedChanges.value = true
    }

    fun redoPixelEdit() {
        val stack = _redoStack.value
        if (stack.isEmpty()) return
        val next = stack.last()
        _redoStack.value = stack.dropLast(1)
        _undoStack.value = (_undoStack.value + _draft.value.pixelEdits).takeLast(40)
        _draft.value = _draft.value.copy(pixelEdits = next).bump()
        _hasUnsavedChanges.value = true
    }

    fun clearFacingPixels(facing: SpriteFacing) {
        if (_draft.value.pixelEdits.forFacing(facing).isEmpty()) return
        beginPixelStroke()
        applyPixelMap(facing, emptyMap())
        commitPixelStroke()
    }

    fun saveDraft(onSaved: () -> Unit = {}) {
        val toSave = _draft.value
        viewModelScope.launch {
            repository.saveHero(toSave, selectAfterSave = true)
            _hasUnsavedChanges.value = false
            onSaved()
        }
    }

    private fun randomHero(name: String): HeroProfile {
        val r = Random.Default
        fun <T> List<T>.pick(): T = this[r.nextInt(size)]
        val primary = CharacterPalettes.costumeColors.pick()
        val accent = CharacterPalettes.costumeColors.filter { it != primary }.pick()
        val secondary = CharacterPalettes.costumeColors.pick()
        return HeroProfile(
            id = UUID.randomUUID().toString(),
            name = name,
            body = BodyConfig(
                presentation = GenderPresentation.entries.pick(),
                shape = BodyShape.entries.pick(),
                heightScale = 0.88f + r.nextFloat() * 0.28f,
                overallScale = 0.90f + r.nextFloat() * 0.24f,
                headScale = 0.90f + r.nextFloat() * 0.22f,
                skinColor = CharacterPalettes.skinTones.pick(),
                eyeStyle = EyeStyle.entries.pick(),
                eyeColor = CharacterPalettes.costumeColors.pick()
            ),
            outfit = OutfitConfig(
                hairStyle = HairStyle.entries.pick(),
                hairColor = CharacterPalettes.hairColors.pick(),
                headwearStyle = HeadwearStyle.entries.pick(),
                headwearColor = accent,
                headwearAccent = primary,
                topStyle = TopStyle.entries.pick(),
                topColor = primary,
                topAccent = accent,
                bottomStyle = BottomStyle.entries.pick(),
                bottomColor = secondary,
                shoeStyle = ShoeStyle.entries.pick(),
                shoeColor = accent,
                gloveStyle = GloveStyle.entries.pick(),
                gloveColor = accent,
                capeStyle = CapeStyle.entries.pick(),
                capeColor = accent,
                capeAccent = primary,
                accessoryStyle = AccessoryStyle.entries.pick(),
                accessoryColor = accent
            ),
            pixelEdits = PixelEdits()
        )
    }

    private fun randomHeroName(): String {
        val first = listOf("Captain", "Astro", "Mighty", "Pixel", "Turbo", "Star", "Spark", "Cobalt", "Clover", "Comet", "Bitty", "Hyper")
        val second = listOf("Wing", "Flash", "Shield", "Beacon", "Hop", "Nova", "Stride", "Dash", "Pulse", "Blaze", "Stride", "Scout")
        return "${first.random()} ${second.random()}"
    }
}
