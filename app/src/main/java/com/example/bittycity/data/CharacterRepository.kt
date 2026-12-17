package com.example.bittycity.data

import android.content.Context
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.StarterHeroes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Local offline repository storing saved HeroProfiles as structured JSON inside app filesDir.
 * Atomic temp-file + rename writes prevent corruption on abrupt shutdown.
 * Ready to be wrapped with a cloud sync adapter when multiplayer is added later.
 */
class CharacterRepository(context: Context) {
    private val storeDir = File(context.applicationContext.filesDir, "bitty_city").apply { mkdirs() }
    private val storeFile = File(storeDir, "heroes_v1.json")
    private val writeLock = Any()

    private val _heroes = MutableStateFlow<List<HeroProfile>>(emptyList())
    val heroes: StateFlow<List<HeroProfile>> = _heroes.asStateFlow()

    private val _selectedHeroId = MutableStateFlow<String?>(null)
    val selectedHeroId: StateFlow<String?> = _selectedHeroId.asStateFlow()

    init {
        loadFromDisk()
    }

    private fun loadFromDisk() {
        val (loaded, selected) = if (storeFile.exists()) {
            runCatching { CharacterSerializer.decodeStore(storeFile.readText(Charsets.UTF_8)) }
                .getOrElse { emptyList<HeroProfile>() to null }
        } else {
            emptyList<HeroProfile>() to null
        }

        val initialList = loaded.ifEmpty { StarterHeroes.defaults() }
        val initialSelected = selected?.takeIf { id -> initialList.any { it.id == id } }
            ?: initialList.first().id
        _heroes.value = initialList
        _selectedHeroId.value = initialSelected
        if (!storeFile.exists() || loaded.isEmpty()) {
            persistSync(initialList, initialSelected)
        }
    }

    fun getSelectedHero(): HeroProfile {
        val list = _heroes.value
        val id = _selectedHeroId.value
        return list.firstOrNull { it.id == id } ?: list.firstOrNull() ?: StarterHeroes.defaults().first()
    }

    fun getHeroById(id: String?): HeroProfile? = _heroes.value.firstOrNull { it.id == id }

    suspend fun selectHero(id: String) {
        val list = _heroes.value
        if (list.none { it.id == id }) return
        _selectedHeroId.value = id
        persist(list, id)
    }

    suspend fun saveHero(hero: HeroProfile, selectAfterSave: Boolean = true) {
        val cleaned = hero.copy(name = hero.name.trim().ifBlank { "Hero" }.take(24)).bump()
        val current = _heroes.value.toMutableList()
        val idx = current.indexOfFirst { it.id == cleaned.id }
        if (idx >= 0) {
            current[idx] = cleaned
        } else {
            current.add(0, cleaned)
        }
        val nextSelected = if (selectAfterSave) cleaned.id else (_selectedHeroId.value ?: cleaned.id)
        _heroes.value = current
        _selectedHeroId.value = nextSelected
        persist(current, nextSelected)
    }

    suspend fun duplicateHero(source: HeroProfile): HeroProfile {
        val copyName = "${source.name.take(20)} II".trim()
        val copy = source.copy(
            id = UUID.randomUUID().toString(),
            name = copyName,
            revision = 1L
        )
        saveHero(copy, selectAfterSave = true)
        return copy
    }

    suspend fun deleteHero(id: String) {
        val current = _heroes.value.toMutableList()
        if (current.size <= 1) return
        current.removeAll { it.id == id }
        val nextSelected = if (_selectedHeroId.value == id) current.first().id else _selectedHeroId.value
        _heroes.value = current
        _selectedHeroId.value = nextSelected
        persist(current, nextSelected)
    }

    private suspend fun persist(list: List<HeroProfile>, selectedId: String?) {
        withContext(Dispatchers.IO) {
            persistSync(list, selectedId)
        }
    }

    private fun persistSync(list: List<HeroProfile>, selectedId: String?) {
        synchronized(writeLock) {
            runCatching {
                storeDir.mkdirs()
                val tmp = File(storeDir, "heroes_v1.json.tmp")
                tmp.writeText(CharacterSerializer.encodeStore(list, selectedId), Charsets.UTF_8)
                if (storeFile.exists()) storeFile.delete()
                tmp.renameTo(storeFile)
            }
        }
    }
}
