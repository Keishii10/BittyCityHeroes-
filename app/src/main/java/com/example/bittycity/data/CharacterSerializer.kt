package com.example.bittycity.data

import com.example.bittycity.model.AccessoryStyle
import com.example.bittycity.model.BodyConfig
import com.example.bittycity.model.BodyShape
import com.example.bittycity.model.BottomStyle
import com.example.bittycity.model.CapeStyle
import com.example.bittycity.model.EyeStyle
import com.example.bittycity.model.GenderPresentation
import com.example.bittycity.model.GloveStyle
import com.example.bittycity.model.HERO_SCHEMA_VERSION
import com.example.bittycity.model.HairStyle
import com.example.bittycity.model.HeadwearStyle
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.OutfitConfig
import com.example.bittycity.model.PixelEdits
import com.example.bittycity.model.SPRITE_SIZE
import com.example.bittycity.model.ShoeStyle
import com.example.bittycity.model.SpriteFacing
import com.example.bittycity.model.TopStyle
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object CharacterSerializer {
    fun encodeStore(heroes: List<HeroProfile>, selectedId: String?): String {
        val root = JSONObject()
        root.put("schemaVersion", HERO_SCHEMA_VERSION)
        root.put("selectedHeroId", selectedId ?: JSONObject.NULL)
        val arr = JSONArray()
        heroes.forEach { arr.put(encodeHero(it)) }
        root.put("heroes", arr)
        return root.toString()
    }

    fun decodeStore(raw: String): Pair<List<HeroProfile>, String?> {
        val root = JSONObject(raw)
        val selected = root.optString("selectedHeroId", "").takeIf { it.isNotBlank() }
        val arr = root.optJSONArray("heroes") ?: JSONArray()
        val list = mutableListOf<HeroProfile>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            runCatching { decodeHero(obj) }.getOrNull()?.let(list::add)
        }
        return list to selected
    }

    fun encodeHero(hero: HeroProfile): JSONObject = JSONObject().apply {
        put("id", hero.id)
        put("name", hero.name)
        put("revision", hero.revision)
        put("schemaVersion", hero.schemaVersion)
        put("body", JSONObject().apply {
            put("presentation", hero.body.presentation.name)
            put("shape", hero.body.shape.name)
            put("heightScale", hero.body.heightScale.toDouble())
            put("overallScale", hero.body.overallScale.toDouble())
            put("headScale", hero.body.headScale.toDouble())
            put("skinColor", hero.body.skinColor)
            put("eyeStyle", hero.body.eyeStyle.name)
            put("eyeColor", hero.body.eyeColor)
        })
        put("outfit", JSONObject().apply {
            put("hairStyle", hero.outfit.hairStyle.name)
            put("hairColor", hero.outfit.hairColor)
            put("headwearStyle", hero.outfit.headwearStyle.name)
            put("headwearColor", hero.outfit.headwearColor)
            put("headwearAccent", hero.outfit.headwearAccent)
            put("topStyle", hero.outfit.topStyle.name)
            put("topColor", hero.outfit.topColor)
            put("topAccent", hero.outfit.topAccent)
            put("bottomStyle", hero.outfit.bottomStyle.name)
            put("bottomColor", hero.outfit.bottomColor)
            put("shoeStyle", hero.outfit.shoeStyle.name)
            put("shoeColor", hero.outfit.shoeColor)
            put("gloveStyle", hero.outfit.gloveStyle.name)
            put("gloveColor", hero.outfit.gloveColor)
            put("capeStyle", hero.outfit.capeStyle.name)
            put("capeColor", hero.outfit.capeColor)
            put("capeAccent", hero.outfit.capeAccent)
            put("accessoryStyle", hero.outfit.accessoryStyle.name)
            put("accessoryColor", hero.outfit.accessoryColor)
        })
        put("pixelEdits", JSONObject().apply {
            put(SpriteFacing.FRONT.key, encodePixelMap(hero.pixelEdits.front))
            put(SpriteFacing.SIDE.key, encodePixelMap(hero.pixelEdits.side))
            put(SpriteFacing.BACK.key, encodePixelMap(hero.pixelEdits.back))
        })
    }

    private fun decodeHero(obj: JSONObject): HeroProfile {
        val defaultBody = BodyConfig()
        val b = obj.optJSONObject("body") ?: JSONObject()
        val body = BodyConfig(
            presentation = enumOrDefault(b.optString("presentation"), defaultBody.presentation),
            shape = enumOrDefault(b.optString("shape"), defaultBody.shape),
            heightScale = b.optDouble("heightScale", defaultBody.heightScale.toDouble()).toFloat().coerceIn(0.8f, 1.28f),
            overallScale = b.optDouble("overallScale", defaultBody.overallScale.toDouble()).toFloat().coerceIn(0.82f, 1.28f),
            headScale = b.optDouble("headScale", defaultBody.headScale.toDouble()).toFloat().coerceIn(0.85f, 1.2f),
            skinColor = b.optInt("skinColor", defaultBody.skinColor),
            eyeStyle = enumOrDefault(b.optString("eyeStyle"), defaultBody.eyeStyle),
            eyeColor = b.optInt("eyeColor", defaultBody.eyeColor)
        )

        val d = OutfitConfig()
        val o = obj.optJSONObject("outfit") ?: JSONObject()
        val outfit = OutfitConfig(
            hairStyle = enumOrDefault(o.optString("hairStyle"), d.hairStyle),
            hairColor = o.optInt("hairColor", d.hairColor),
            headwearStyle = enumOrDefault(o.optString("headwearStyle"), d.headwearStyle),
            headwearColor = o.optInt("headwearColor", d.headwearColor),
            headwearAccent = o.optInt("headwearAccent", d.headwearAccent),
            topStyle = enumOrDefault(o.optString("topStyle"), d.topStyle),
            topColor = o.optInt("topColor", d.topColor),
            topAccent = o.optInt("topAccent", d.topAccent),
            bottomStyle = enumOrDefault(o.optString("bottomStyle"), d.bottomStyle),
            bottomColor = o.optInt("bottomColor", d.bottomColor),
            shoeStyle = enumOrDefault(o.optString("shoeStyle"), d.shoeStyle),
            shoeColor = o.optInt("shoeColor", d.shoeColor),
            gloveStyle = enumOrDefault(o.optString("gloveStyle"), d.gloveStyle),
            gloveColor = o.optInt("gloveColor", d.gloveColor),
            capeStyle = enumOrDefault(o.optString("capeStyle"), d.capeStyle),
            capeColor = o.optInt("capeColor", d.capeColor),
            capeAccent = o.optInt("capeAccent", d.capeAccent),
            accessoryStyle = enumOrDefault(o.optString("accessoryStyle"), d.accessoryStyle),
            accessoryColor = o.optInt("accessoryColor", d.accessoryColor)
        )

        val pe = obj.optJSONObject("pixelEdits") ?: JSONObject()
        val pixelEdits = PixelEdits(
            front = decodePixelMap(pe.optJSONArray(SpriteFacing.FRONT.key)),
            side = decodePixelMap(pe.optJSONArray(SpriteFacing.SIDE.key)),
            back = decodePixelMap(pe.optJSONArray(SpriteFacing.BACK.key))
        )

        return HeroProfile(
            id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
            name = obj.optString("name", "Hero").ifBlank { "Hero" }.take(24),
            body = body,
            outfit = outfit,
            pixelEdits = pixelEdits,
            revision = obj.optLong("revision", 1L).coerceAtLeast(1L),
            schemaVersion = obj.optInt("schemaVersion", HERO_SCHEMA_VERSION)
        )
    }

    private fun encodePixelMap(map: Map<Int, Int>): JSONArray {
        val arr = JSONArray()
        for ((key, argb) in map) {
            arr.put(key)
            arr.put(argb)
        }
        return arr
    }

    private fun decodePixelMap(arr: JSONArray?): Map<Int, Int> {
        if (arr == null || arr.length() < 2) return emptyMap()
        val maxKey = SPRITE_SIZE * SPRITE_SIZE
        val result = LinkedHashMap<Int, Int>(arr.length() / 2)
        var i = 0
        while (i + 1 < arr.length()) {
            val key = arr.optInt(i, -1)
            val argb = arr.optInt(i + 1, 0)
            if (key in 0 until maxKey) {
                result[key] = argb
            }
            i += 2
        }
        return result
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback
}
