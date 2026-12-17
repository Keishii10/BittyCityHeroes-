package com.example.bittycity.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

const val SPRITE_SIZE = 24
const val HERO_SCHEMA_VERSION = 1
const val TRANSPARENT_CUTOUT_ARGB = 0

enum class GenderPresentation(val label: String) {
    FEMININE("Feminine"),
    MASCULINE("Masculine"),
    ANDROGYNOUS("Neutral")
}

enum class BodyShape(val label: String, val tagline: String) {
    AVERAGE("Average", "Balanced"),
    SLIM("Slim", "Lean & agile"),
    ATHLETIC("Athletic", "Broad V-taper"),
    BROAD("Broad", "Powerhouse"),
    CURVY("Curvy", "Sculpted"),
    STOCKY("Stocky", "Compact")
}

enum class EyeStyle(val label: String) {
    BRIGHT("Bright"),
    DETERMINED("Bold"),
    CHEERFUL("Happy"),
    GLOW("Glowing"),
    WINK("Wink")
}

enum class SpriteFacing(val key: String, val label: String) {
    FRONT("front", "Front"),
    SIDE("side", "Side"),
    BACK("back", "Back")
}

enum class PreviewPose(val label: String) {
    IDLE("Idle"),
    WALK("Walk"),
    FLY("Fly")
}

enum class ClothingCategory(val label: String, val hasAccent: Boolean = false) {
    HAIR("Hair", false),
    HEADWEAR("Head", true),
    TOP("Top", true),
    BOTTOM("Bottom", false),
    SHOES("Shoes", false),
    GLOVES("Gloves", false),
    CAPE("Cape", true),
    ACCESSORY("Extras", false)
}

enum class HairStyle(val label: String) {
    NONE("Bald"),
    SHORT("Short"),
    SPIKY("Spiky"),
    BOB("Bob"),
    LONG("Long"),
    PONYTAIL("Ponytail"),
    AFRO("Curly"),
    TWIN_PUFFS("Puffs")
}

enum class HeadwearStyle(val label: String) {
    NONE("None"),
    DOMINO_MASK("Mask"),
    FULL_COWL("Cowl"),
    VISOR("Visor"),
    CAP("Cap"),
    BEANIE("Beanie"),
    TIARA("Crown")
}

enum class TopStyle(val label: String) {
    TEE("Tee"),
    BODYSUIT("Hero Suit"),
    ARMOR("Armor"),
    JACKET("Jacket"),
    HOODIE("Hoodie"),
    VEST("Vest"),
    TANK("Tank")
}

enum class BottomStyle(val label: String) {
    JEANS("Pants"),
    TIGHTS("Tights"),
    SHORTS("Shorts"),
    SKIRT("Skirt"),
    GREAVES("Armored"),
    CARGO("Cargo")
}

enum class ShoeStyle(val label: String) {
    SNEAKERS("Sneakers"),
    TALL_BOOTS("Hero Boots"),
    ANKLE_BOOTS("Boots"),
    SABATONS("Armored"),
    LOAFERS("Loafers"),
    WRAPS("Wraps")
}

enum class GloveStyle(val label: String) {
    NONE("None"),
    FINGERLESS("Fingerless"),
    BRACERS("Bracers"),
    SHORT("Short"),
    GAUNTLETS("Gauntlets"),
    TECH_CUFFS("Tech Cuffs")
}

enum class CapeStyle(val label: String) {
    NONE("None"),
    CLASSIC("Classic"),
    SHORT("Shoulder"),
    HIGH_COLLAR("Dramatic"),
    SCARF("Scarf"),
    JET_WINGS("Jet Wings")
}

enum class AccessoryStyle(val label: String) {
    NONE("None"),
    UTILITY_BELT("Belt"),
    STAR_EMBLEM("Star Crest"),
    BOLT_EMBLEM("Bolt Crest"),
    GLASSES("Glasses"),
    PAULDRONS("Pauldrons"),
    BACKPACK("Backpack")
}

data class BodyConfig(
    val presentation: GenderPresentation = GenderPresentation.ANDROGYNOUS,
    val shape: BodyShape = BodyShape.AVERAGE,
    val heightScale: Float = 1.0f,
    val overallScale: Float = 1.0f,
    val headScale: Float = 1.0f,
    val skinColor: Int = 0xFFF2C29B.toInt(),
    val eyeStyle: EyeStyle = EyeStyle.BRIGHT,
    val eyeColor: Int = 0xFF1D3557.toInt()
)

data class OutfitConfig(
    val hairStyle: HairStyle = HairStyle.SPIKY,
    val hairColor: Int = 0xFF3A2618.toInt(),
    val headwearStyle: HeadwearStyle = HeadwearStyle.NONE,
    val headwearColor: Int = 0xFFE63946.toInt(),
    val headwearAccent: Int = 0xFFFFD23F.toInt(),
    val topStyle: TopStyle = TopStyle.BODYSUIT,
    val topColor: Int = 0xFF1E88E5.toInt(),
    val topAccent: Int = 0xFFFFD23F.toInt(),
    val bottomStyle: BottomStyle = BottomStyle.TIGHTS,
    val bottomColor: Int = 0xFF1B3B6F.toInt(),
    val shoeStyle: ShoeStyle = ShoeStyle.TALL_BOOTS,
    val shoeColor: Int = 0xFFE63946.toInt(),
    val gloveStyle: GloveStyle = GloveStyle.BRACERS,
    val gloveColor: Int = 0xFFFFD23F.toInt(),
    val capeStyle: CapeStyle = CapeStyle.CLASSIC,
    val capeColor: Int = 0xFFE63946.toInt(),
    val capeAccent: Int = 0xFFFFD23F.toInt(),
    val accessoryStyle: AccessoryStyle = AccessoryStyle.STAR_EMBLEM,
    val accessoryColor: Int = 0xFFFFD23F.toInt()
)

/**
 * Sparse pixel override stored per-facing on top of the modular 24x24 character sprite.
 * [argb] == [TRANSPARENT_CUTOUT_ARGB] (0) explicitly clears the base pixel to transparent.
 * Absence from the map means the underlying modular sprite pixel shows through.
 */
data class PixelEdits(
    val front: Map<Int, Int> = emptyMap(),
    val side: Map<Int, Int> = emptyMap(),
    val back: Map<Int, Int> = emptyMap()
) {
    fun forFacing(facing: SpriteFacing): Map<Int, Int> = when (facing) {
        SpriteFacing.FRONT -> front
        SpriteFacing.SIDE -> side
        SpriteFacing.BACK -> back
    }

    fun withFacing(facing: SpriteFacing, pixels: Map<Int, Int>): PixelEdits = when (facing) {
        SpriteFacing.FRONT -> copy(front = pixels)
        SpriteFacing.SIDE -> copy(side = pixels)
        SpriteFacing.BACK -> copy(back = pixels)
    }

    val totalCount: Int get() = front.size + side.size + back.size

    companion object {
        fun key(x: Int, y: Int): Int = y * SPRITE_SIZE + x
        fun xOf(key: Int): Int = key % SPRITE_SIZE
        fun yOf(key: Int): Int = key / SPRITE_SIZE
    }
}

data class HeroProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Nova Bolt",
    val body: BodyConfig = BodyConfig(),
    val outfit: OutfitConfig = OutfitConfig(),
    val pixelEdits: PixelEdits = PixelEdits(),
    val revision: Long = 1L,
    val schemaVersion: Int = HERO_SCHEMA_VERSION
) {
    fun bump(): HeroProfile = copy(revision = revision + 1L)
}

object CharacterPalettes {
    val skinTones: List<Int> = listOf(
        0xFFFFE5D0.toInt(),
        0xFFF6C9A6.toInt(),
        0xFFE8B084.toInt(),
        0xFFD59363.toInt(),
        0xFFB57245.toInt(),
        0xFF8C5230.toInt(),
        0xFF5D3420.toInt(),
        0xFF9BE7FF.toInt(),
        0xFF90E0A8.toInt(),
        0xFFD7B2FF.toInt()
    )

    val hairColors: List<Int> = listOf(
        0xFF231826.toInt(),
        0xFF4A2E1B.toInt(),
        0xFF8B4F24.toInt(),
        0xFFD49A3A.toInt(),
        0xFFF9DC5C.toInt(),
        0xFFC94A29.toInt(),
        0xFFE63946.toInt(),
        0xFF2563EB.toInt(),
        0xFF14B8A6.toInt(),
        0xFF9333EA.toInt(),
        0xFFEC4899.toInt(),
        0xFFEFF4FA.toInt()
    )

    val costumeColors: List<Int> = listOf(
        0xFFE63946.toInt(),
        0xFFFF6B35.toInt(),
        0xFFFFB703.toInt(),
        0xFFFFD23F.toInt(),
        0xFF38B000.toInt(),
        0xFF2EC4B6.toInt(),
        0xFF00B4D8.toInt(),
        0xFF1E88E5.toInt(),
        0xFF1B3B6F.toInt(),
        0xFF6D28D9.toInt(),
        0xFFEC4899.toInt(),
        0xFFFF99C8.toInt(),
        0xFFF8FAFC.toInt(),
        0xFFCBD5E1.toInt(),
        0xFF475569.toInt(),
        0xFF2C1E31.toInt()
    )

    val paintPalette: List<Int> = listOf(
        0xFF2C1E31.toInt(),
        0xFF4A3B52.toInt(),
        0xFF94A3B8.toInt(),
        0xFFF8FAFC.toInt(),
        0xFFFFE5D0.toInt(),
        0xFFE8B084.toInt(),
        0xFFB57245.toInt(),
        0xFF5D3420.toInt(),
        0xFF991B1B.toInt(),
        0xFFE63946.toInt(),
        0xFFFF6B35.toInt(),
        0xFFFF9F1C.toInt(),
        0xFFFFD23F.toInt(),
        0xFFFEF08A.toInt(),
        0xFF15803D.toInt(),
        0xFF38B000.toInt(),
        0xFF84CC16.toInt(),
        0xFF0F766E.toInt(),
        0xFF2EC4B6.toInt(),
        0xFF38BDF8.toInt(),
        0xFF1E88E5.toInt(),
        0xFF1B3B6F.toInt(),
        0xFF4338CA.toInt(),
        0xFF7C3AED.toInt(),
        0xFFC084FC.toInt(),
        0xFFBE185D.toInt(),
        0xFFEC4899.toInt(),
        0xFFFBCFE8.toInt()
    )

    fun Int.toComposeColor(): Color = Color(this)
}

object StarterHeroes {
    fun defaults(): List<HeroProfile> = listOf(
        HeroProfile(
            id = "starter_nova_bolt",
            name = "Nova Bolt",
            body = BodyConfig(
                presentation = GenderPresentation.FEMININE,
                shape = BodyShape.ATHLETIC,
                heightScale = 1.04f,
                overallScale = 1.0f,
                headScale = 1.0f,
                skinColor = 0xFFD59363.toInt(),
                eyeStyle = EyeStyle.DETERMINED,
                eyeColor = 0xFFFFD23F.toInt()
            ),
            outfit = OutfitConfig(
                hairStyle = HairStyle.PONYTAIL,
                hairColor = 0xFF231826.toInt(),
                headwearStyle = HeadwearStyle.VISOR,
                headwearColor = 0xFFFFD23F.toInt(),
                headwearAccent = 0xFFFF6B35.toInt(),
                topStyle = TopStyle.BODYSUIT,
                topColor = 0xFF1E88E5.toInt(),
                topAccent = 0xFFFFD23F.toInt(),
                bottomStyle = BottomStyle.TIGHTS,
                bottomColor = 0xFF1B3B6F.toInt(),
                shoeStyle = ShoeStyle.TALL_BOOTS,
                shoeColor = 0xFFE63946.toInt(),
                gloveStyle = GloveStyle.GAUNTLETS,
                gloveColor = 0xFFE63946.toInt(),
                capeStyle = CapeStyle.CLASSIC,
                capeColor = 0xFFE63946.toInt(),
                capeAccent = 0xFFFFD23F.toInt(),
                accessoryStyle = AccessoryStyle.BOLT_EMBLEM,
                accessoryColor = 0xFFFFD23F.toInt()
            )
        ),
        HeroProfile(
            id = "starter_bramble_kid",
            name = "Sprout Dash",
            body = BodyConfig(
                presentation = GenderPresentation.ANDROGYNOUS,
                shape = BodyShape.SLIM,
                heightScale = 0.90f,
                overallScale = 0.94f,
                headScale = 1.08f,
                skinColor = 0xFFF6C9A6.toInt(),
                eyeStyle = EyeStyle.CHEERFUL,
                eyeColor = 0xFF15803D.toInt()
            ),
            outfit = OutfitConfig(
                hairStyle = HairStyle.TWIN_PUFFS,
                hairColor = 0xFFC94A29.toInt(),
                headwearStyle = HeadwearStyle.DOMINO_MASK,
                headwearColor = 0xFF15803D.toInt(),
                headwearAccent = 0xFFFFD23F.toInt(),
                topStyle = TopStyle.HOODIE,
                topColor = 0xFF38B000.toInt(),
                topAccent = 0xFFFEF08A.toInt(),
                bottomStyle = BottomStyle.SHORTS,
                bottomColor = 0xFF475569.toInt(),
                shoeStyle = ShoeStyle.SNEAKERS,
                shoeColor = 0xFFFF6B35.toInt(),
                gloveStyle = GloveStyle.FINGERLESS,
                gloveColor = 0xFF15803D.toInt(),
                capeStyle = CapeStyle.SCARF,
                capeColor = 0xFFFFD23F.toInt(),
                capeAccent = 0xFFFF6B35.toInt(),
                accessoryStyle = AccessoryStyle.BACKPACK,
                accessoryColor = 0xFFFF9F1C.toInt()
            )
        ),
        HeroProfile(
            id = "starter_titan_brick",
            name = "Titan Brick",
            body = BodyConfig(
                presentation = GenderPresentation.MASCULINE,
                shape = BodyShape.BROAD,
                heightScale = 1.12f,
                overallScale = 1.14f,
                headScale = 0.92f,
                skinColor = 0xFF8C5230.toInt(),
                eyeStyle = EyeStyle.DETERMINED,
                eyeColor = 0xFF38BDF8.toInt()
            ),
            outfit = OutfitConfig(
                hairStyle = HairStyle.SHORT,
                hairColor = 0xFF231826.toInt(),
                headwearStyle = HeadwearStyle.FULL_COWL,
                headwearColor = 0xFF1B3B6F.toInt(),
                headwearAccent = 0xFF38BDF8.toInt(),
                topStyle = TopStyle.ARMOR,
                topColor = 0xFF1E88E5.toInt(),
                topAccent = 0xFFCBD5E1.toInt(),
                bottomStyle = BottomStyle.GREAVES,
                bottomColor = 0xFF1B3B6F.toInt(),
                shoeStyle = ShoeStyle.SABATONS,
                shoeColor = 0xFFCBD5E1.toInt(),
                gloveStyle = GloveStyle.GAUNTLETS,
                gloveColor = 0xFF38BDF8.toInt(),
                capeStyle = CapeStyle.SHORT,
                capeColor = 0xFF6D28D9.toInt(),
                capeAccent = 0xFFCBD5E1.toInt(),
                accessoryStyle = AccessoryStyle.PAULDRONS,
                accessoryColor = 0xFF38BDF8.toInt()
            )
        ),
        HeroProfile(
            id = "starter_sunny_comet",
            name = "Sunny Comet",
            body = BodyConfig(
                presentation = GenderPresentation.FEMININE,
                shape = BodyShape.CURVY,
                heightScale = 1.0f,
                overallScale = 1.02f,
                headScale = 1.0f,
                skinColor = 0xFF9BE7FF.toInt(),
                eyeStyle = EyeStyle.GLOW,
                eyeColor = 0xFFFFFFFF.toInt()
            ),
            outfit = OutfitConfig(
                hairStyle = HairStyle.AFRO,
                hairColor = 0xFFEC4899.toInt(),
                headwearStyle = HeadwearStyle.TIARA,
                headwearColor = 0xFFFFD23F.toInt(),
                headwearAccent = 0xFF2EC4B6.toInt(),
                topStyle = TopStyle.JACKET,
                topColor = 0xFF2EC4B6.toInt(),
                topAccent = 0xFFF8FAFC.toInt(),
                bottomStyle = BottomStyle.SKIRT,
                bottomColor = 0xFF6D28D9.toInt(),
                shoeStyle = ShoeStyle.TALL_BOOTS,
                shoeColor = 0xFFF8FAFC.toInt(),
                gloveStyle = GloveStyle.TECH_CUFFS,
                gloveColor = 0xFFFFD23F.toInt(),
                capeStyle = CapeStyle.JET_WINGS,
                capeColor = 0xFFF8FAFC.toInt(),
                capeAccent = 0xFFFFD23F.toInt(),
                accessoryStyle = AccessoryStyle.STAR_EMBLEM,
                accessoryColor = 0xFFFFD23F.toInt()
            )
        )
    )
}
