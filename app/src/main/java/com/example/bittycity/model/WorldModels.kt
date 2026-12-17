package com.example.bittycity.model

const val TILE_SIZE = 24f

enum class TileType {
    GRASS,
    GRASS_FLOWERS,
    GRASS_CLOVER,
    SIDEWALK,
    ROAD,
    ROAD_H,
    ROAD_V,
    CROSSWALK_H,
    CROSSWALK_V,
    PLAZA,
    PARK_PATH,
    WATER,
    BRIDGE
}

enum class BuildingArchetype(
    val widthTiles: Int,
    val depthTiles: Int,
    val roofHeight: Float,
    val defaultName: String
) {
    AEGIS_SPIRE_HQ(7, 5, 148f, "Aegis Spire HQ"),
    BEACON_CLOCK_TOWER(5, 4, 136f, "Daily Beacon Tower"),
    OBSERVATORY(5, 5, 92f, "Bitty Observatory"),
    CITY_HALL(7, 4, 88f, "City Hall"),
    TEAL_GLASS_TOWER(4, 4, 118f, "Skyline Tower"),
    SUNNY_APARTMENTS(5, 3, 86f, "Sunny Lofts"),
    CORAL_BROWNSTONE(4, 3, 72f, "Brownstone"),
    CREAM_BAKERY(4, 3, 52f, "Clover Bakery"),
    COMIC_SHOP(4, 3, 54f, "POW! Comics"),
    MINT_CAFE(3, 3, 48f, "Mint Corner Cafe")
}

data class BuildingInstance(
    val id: String,
    val archetype: BuildingArchetype,
    val tileX: Int,
    val tileY: Int,
    val label: String = archetype.defaultName,
    val isLandmark: Boolean = false
) {
    val left: Float get() = tileX * TILE_SIZE
    val top: Float get() = tileY * TILE_SIZE
    val right: Float get() = (tileX + archetype.widthTiles) * TILE_SIZE
    val bottom: Float get() = (tileY + archetype.depthTiles) * TILE_SIZE
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f
    val roofHeight: Float get() = archetype.roofHeight
}

enum class PropType(
    val spriteW: Int,
    val spriteH: Int,
    val colliderRadius: Float,
    val visualHeight: Float,
    val anchorYOffset: Float = 0f
) {
    OAK_TREE(32, 40, 7f, 34f, 4f),
    PINE_TREE(26, 40, 6f, 36f, 4f),
    CHERRY_TREE(32, 40, 7f, 34f, 4f),
    STREETLAMP(12, 32, 3f, 28f, 2f),
    BENCH(24, 14, 7f, 8f, 2f),
    HYDRANT(12, 16, 3.5f, 10f, 2f),
    MAILBOX(12, 18, 3.5f, 12f, 2f),
    MARKET_STALL(32, 26, 11f, 20f, 3f),
    PLANTER(18, 16, 6f, 10f, 2f),
    FOUNTAIN(48, 36, 16f, 16f, 6f),
    STATUE(24, 38, 8f, 34f, 3f),
    NEWSSTAND(28, 24, 10f, 18f, 3f),
    TRAFFIC_CONE(10, 12, 0f, 8f, 1f)
}

data class PropInstance(
    val id: String,
    val type: PropType,
    val x: Float,
    val y: Float,
    val variant: Int = 0
)

data class District(
    val id: String,
    val name: String,
    val subtitle: String,
    val leftTile: Int,
    val topTile: Int,
    val rightTile: Int,
    val bottomTile: Int
) {
    fun containsWorld(wx: Float, wy: Float): Boolean {
        val tx = wx / TILE_SIZE
        val ty = wy / TILE_SIZE
        return tx >= leftTile && tx <= rightTile && ty >= topTile && ty <= bottomTile
    }
}

/**
 * Animated roaming critter rendered directly from the imported Kenney Enemies tilemap
 * (rows 0..3 correspond to crawler, wasp, hopper, and chomper).
 */
data class CritterEntity(
    val id: String,
    val speciesRow: Int,
    val homeX: Float,
    val homeY: Float,
    val patrolRadius: Float,
    val speed: Float,
    val x: Float = homeX,
    val y: Float = homeY,
    val targetX: Float = homeX,
    val targetY: Float = homeY,
    val facingLeft: Boolean = false,
    val animTime: Float = 0f,
    val pauseTimer: Float = 0f,
    val isFlyer: Boolean = speciesRow == 1
)

data class CityMap(
    val id: String,
    val name: String,
    val widthTiles: Int,
    val heightTiles: Int,
    val tiles: Array<TileType>,
    val buildings: List<BuildingInstance>,
    val props: List<PropInstance>,
    val districts: List<District>,
    val initialCritters: List<CritterEntity>,
    val spawnX: Float,
    val spawnY: Float
) {
    val worldWidth: Float get() = widthTiles * TILE_SIZE
    val worldHeight: Float get() = heightTiles * TILE_SIZE

    fun tileAt(tx: Int, ty: Int): TileType {
        if (tx < 0 || ty < 0 || tx >= widthTiles || ty >= heightTiles) return TileType.GRASS
        return tiles[ty * widthTiles + tx]
    }
}
