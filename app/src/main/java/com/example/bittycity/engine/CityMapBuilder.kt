package com.example.bittycity.engine

import com.example.bittycity.model.BuildingArchetype
import com.example.bittycity.model.BuildingInstance
import com.example.bittycity.model.CityMap
import com.example.bittycity.model.CritterEntity
import com.example.bittycity.model.District
import com.example.bittycity.model.PropInstance
import com.example.bittycity.model.PropType
import com.example.bittycity.model.TILE_SIZE
import com.example.bittycity.model.TileType
import kotlin.math.hypot

/**
 * Constructs the initial playable 56x48-tile Bitty City Downtown neighborhood.
 * Structured around 6 distinct landmarks/districts so additional maps can plug into CityMap later.
 */
object CityMapBuilder {
    private const val W = 56
    private const val H = 48

    fun buildDowntown(): CityMap {
        val tiles = Array(W * H) { idx ->
            val x = idx % W
            val y = idx / W
            when ((x * 31 + y * 17) % 19) {
                0, 7 -> TileType.GRASS_FLOWERS
                3, 11, 15 -> TileType.GRASS_CLOVER
                else -> TileType.GRASS
            }
        }

        fun setTile(x: Int, y: Int, t: TileType) {
            if (x in 0 until W && y in 0 until H) tiles[y * W + x] = t
        }

        fun fillRect(x1: Int, y1: Int, x2: Int, y2: Int, t: TileType) {
            for (y in y1..y2) for (x in x1..x2) setTile(x, y, t)
        }

        // Outer promenade sidewalk framing the city
        fillRect(2, 2, W - 3, H - 3, TileType.SIDEWALK)

        // Urban block plazas / sidewalks carved before laying park grass & roads
        // Emerald Park occupies the lush western side (x=4..21, y=14..32)
        for (y in 13..33) {
            for (x in 3..21) {
                val variant = when ((x * 13 + y * 29) % 11) {
                    0, 4 -> TileType.GRASS_FLOWERS
                    2, 7, 9 -> TileType.GRASS_CLOVER
                    else -> TileType.GRASS
                }
                setTile(x, y, variant)
            }
        }
        // Winding park footpaths
        fillRect(5, 22, 21, 24, TileType.PARK_PATH)
        fillRect(11, 14, 13, 32, TileType.PARK_PATH)
        fillRect(6, 17, 17, 18, TileType.PARK_PATH)
        fillRect(6, 28, 17, 29, TileType.PARK_PATH)

        // Sparkling duck pond in Emerald Park with a wooden bridge across it
        for (y in 20..26) {
            for (x in 5..9) {
                val d = hypot((x - 7.0) / 2.6, (y - 23.0) / 3.2)
                if (d <= 1.0) setTile(x, y, TileType.WATER)
            }
        }
        fillRect(5, 23, 9, 23, TileType.BRIDGE)

        // Soft north/south perimeter grass lawns
        fillRect(3, 3, 18, 9, TileType.GRASS_CLOVER)
        fillRect(38, 3, 52, 9, TileType.GRASS_FLOWERS)

        // Main horizontal boulevards (y=11..12, y=22..24, y=34..36, y=42..43)
        fun drawRoadH(yStart: Int, yEnd: Int, xStart: Int = 2, xEnd: Int = W - 3) {
            val mid = (yStart + yEnd) / 2
            for (y in yStart..yEnd) {
                for (x in xStart..xEnd) {
                    setTile(x, y, if (y == mid && x % 2 == 0) TileType.ROAD_H else TileType.ROAD)
                }
            }
        }

        fun drawRoadV(xStart: Int, xEnd: Int, yStart: Int = 2, yEnd: Int = H - 3) {
            val mid = (xStart + xEnd) / 2
            for (y in yStart..yEnd) {
                for (x in xStart..xEnd) {
                    setTile(x, y, if (x == mid && y % 2 == 0) TileType.ROAD_V else TileType.ROAD)
                }
            }
        }

        drawRoadH(10, 12)
        drawRoadH(22, 24, xStart = 22, xEnd = W - 3)
        drawRoadH(34, 36)
        drawRoadV(22, 24)
        drawRoadV(34, 36)
        drawRoadV(48, 49)

        // Clean plain asphalt intersections
        for (ix in listOf(22 to 24, 34 to 36, 48 to 49)) {
            for (iy in listOf(10 to 12, 22 to 24, 34 to 36)) {
                fillRect(ix.first, iy.first, ix.second, iy.second, TileType.ROAD)
            }
        }

        // Starlight Plaza — grand central brick plaza (x=25..33, y=14..32)
        fillRect(25, 13, 33, 33, TileType.PLAZA)
        // Curved-feel corner planters in Starlight Plaza
        for ((cx, cy) in listOf(25 to 13, 33 to 13, 25 to 33, 33 to 33)) {
            setTile(cx, cy, TileType.GRASS_FLOWERS)
        }
        // Hero HQ Courtyard brick apron north of Starlight Plaza
        fillRect(25, 3, 33, 9, TileType.PLAZA)
        // Civic Court brick terrace (south-east)
        fillRect(37, 37, 47, 45, TileType.PLAZA)
        // Sunset Market cozy brick plaza (south-west)
        fillRect(4, 37, 21, 45, TileType.PLAZA)
        // Pocket park in Beacon Heights (east)
        fillRect(37, 13, 47, 21, TileType.SIDEWALK)
        fillRect(41, 16, 44, 19, TileType.GRASS_FLOWERS)

        // Crisp crosswalks around Starlight Plaza & major boulevards
        fillRect(21, 22, 21, 24, TileType.CROSSWALK_H)
        fillRect(25, 22, 25, 24, TileType.CROSSWALK_H)
        fillRect(33, 22, 33, 24, TileType.CROSSWALK_H)
        fillRect(37, 22, 37, 24, TileType.CROSSWALK_H)
        fillRect(22, 13, 24, 13, TileType.CROSSWALK_V)
        fillRect(22, 33, 24, 33, TileType.CROSSWALK_V)
        fillRect(34, 13, 36, 13, TileType.CROSSWALK_V)
        fillRect(34, 33, 36, 33, TileType.CROSSWALK_V)
        fillRect(28, 10, 30, 12, TileType.CROSSWALK_V)
        fillRect(28, 34, 30, 36, TileType.CROSSWALK_V)

        // Modular 2.5D buildings placed strictly on non-road blocks with generous walking alleys
        val buildings = listOf(
            // North Hero HQ Landmark
            BuildingInstance("b_aegis_hq", BuildingArchetype.AEGIS_SPIRE_HQ, 26, 3, "Aegis Spire HQ", isLandmark = true),
            // North-west skyline fringe
            BuildingInstance("b_nw_lofts", BuildingArchetype.SUNNY_APARTMENTS, 16, 6),
            BuildingInstance("b_nw_brown", BuildingArchetype.CORAL_BROWNSTONE, 11, 6),
            // North-east skyline fringe
            BuildingInstance("b_ne_tower", BuildingArchetype.TEAL_GLASS_TOWER, 38, 5),
            BuildingInstance("b_ne_cafe", BuildingArchetype.MINT_CAFE, 43, 6),

            // Beacon Heights (East — iconic skyscrapers & Daily Beacon clock tower)
            BuildingInstance("b_beacon", BuildingArchetype.BEACON_CLOCK_TOWER, 42, 26, "Daily Beacon Tower", isLandmark = true),
            BuildingInstance("b_east_glass", BuildingArchetype.TEAL_GLASS_TOWER, 37, 13, "Beacon Tower"),
            BuildingInstance("b_east_cafe", BuildingArchetype.MINT_CAFE, 44, 14, "Mint Corner Cafe"),
            BuildingInstance("b_east_lofts", BuildingArchetype.CORAL_BROWNSTONE, 37, 29, "Sunny Lofts"),
            BuildingInstance("b_east_comic", BuildingArchetype.COMIC_SHOP, 37, 25, "POW! Comics", isLandmark = true),
            BuildingInstance("b_east_brown", BuildingArchetype.SUNNY_APARTMENTS, 50, 15),
            BuildingInstance("b_east_bakery", BuildingArchetype.CREAM_BAKERY, 50, 27),
            BuildingInstance("b_east_glass2", BuildingArchetype.TEAL_GLASS_TOWER, 50, 37),

            // Sunset Market (South-West — cozy shops & brownstones)
            BuildingInstance("b_sw_bakery", BuildingArchetype.CREAM_BAKERY, 5, 38, "Clover Bakery", isLandmark = true),
            BuildingInstance("b_sw_comic", BuildingArchetype.COMIC_SHOP, 10, 38),
            BuildingInstance("b_sw_brown", BuildingArchetype.CORAL_BROWNSTONE, 16, 38),
            BuildingInstance("b_sw_lofts", BuildingArchetype.SUNNY_APARTMENTS, 5, 42),
            BuildingInstance("b_sw_cafe", BuildingArchetype.MINT_CAFE, 17, 42),

            // South-center civic promenade
            BuildingInstance("b_city_hall", BuildingArchetype.CITY_HALL, 26, 40, "Bitty City Hall", isLandmark = true),

            // Civic Court / Observatory Hill (South-East)
            BuildingInstance("b_observatory", BuildingArchetype.OBSERVATORY, 39, 39, "Bitty Observatory", isLandmark = true)
        )

        // Independent environmental props
        val props = mutableListOf<PropInstance>()
        var pid = 0
        fun addProp(type: PropType, tx: Float, ty: Float) {
            props += PropInstance("p_${pid++}", type, tx * TILE_SIZE, ty * TILE_SIZE)
        }

        // Starlight Plaza centerpiece: Fountain & Founder Hero Statue
        addProp(PropType.FOUNTAIN, 29.5f, 22.5f)
        addProp(PropType.STATUE, 29.5f, 16.2f)
        addProp(PropType.NEWSSTAND, 26.2f, 29.5f)
        addProp(PropType.PLANTER, 26.0f, 14.2f)
        addProp(PropType.PLANTER, 33.0f, 14.2f)
        addProp(PropType.PLANTER, 26.0f, 32.0f)
        addProp(PropType.PLANTER, 33.0f, 32.0f)
        addProp(PropType.BENCH, 27.0f, 20.5f)
        addProp(PropType.BENCH, 32.0f, 20.5f)
        addProp(PropType.BENCH, 27.0f, 25.8f)
        addProp(PropType.BENCH, 32.0f, 25.8f)
        addProp(PropType.CHERRY_TREE, 26.2f, 17.5f)
        addProp(PropType.CHERRY_TREE, 32.8f, 17.5f)
        addProp(PropType.OAK_TREE, 26.2f, 27.6f)
        addProp(PropType.OAK_TREE, 32.8f, 27.6f)

        // Hero HQ courtyard planters & cherry trees
        addProp(PropType.CHERRY_TREE, 25.5f, 9.2f)
        addProp(PropType.CHERRY_TREE, 33.5f, 9.2f)
        addProp(PropType.PLANTER, 27.5f, 9.4f)
        addProp(PropType.PLANTER, 31.5f, 9.4f)

        // Emerald Park trees, benches, flowers & cozy charm
        val parkTrees = listOf(
            PropType.OAK_TREE to (5.0f to 15.2f),
            PropType.PINE_TREE to (8.2f to 15.0f),
            PropType.CHERRY_TREE to (15.5f to 15.4f),
            PropType.OAK_TREE to (18.8f to 15.8f),
            PropType.PINE_TREE to (19.6f to 19.6f),
            PropType.OAK_TREE to (16.0f to 20.2f),
            PropType.CHERRY_TREE to (15.2f to 26.4f),
            PropType.OAK_TREE to (18.8f to 26.5f),
            PropType.PINE_TREE to (19.2f to 31.2f),
            PropType.OAK_TREE to (15.4f to 31.6f),
            PropType.CHERRY_TREE to (8.8f to 31.4f),
            PropType.OAK_TREE to (5.2f to 30.8f),
            PropType.PINE_TREE to (4.5f to 26.8f),
            PropType.PINE_TREE to (4.5f to 19.2f)
        )
        parkTrees.forEach { (t, pos) -> addProp(t, pos.first, pos.second) }
        addProp(PropType.BENCH, 10.6f, 20.8f)
        addProp(PropType.BENCH, 14.5f, 21.4f)
        addProp(PropType.BENCH, 14.5f, 25.4f)
        addProp(PropType.BENCH, 10.5f, 27.4f)
        addProp(PropType.FOUNTAIN, 17.4f, 23.4f)

        // North-west & north-east perimeter parkland trees
        for ((tx, ty) in listOf(5f to 5f, 8f to 7f, 11f to 5f, 6f to 8.5f, 47f to 5f, 50f to 7.5f, 51f to 4.5f, 48f to 9f)) {
            addProp(if ((tx + ty).toInt() % 2 == 0) PropType.OAK_TREE else PropType.PINE_TREE, tx, ty)
        }

        // Sunset Market striped stalls & planters
        addProp(PropType.MARKET_STALL, 12.2f, 42.6f)
        addProp(PropType.MARKET_STALL, 14.8f, 42.6f)
        addProp(PropType.MARKET_STALL, 12.2f, 44.6f)
        addProp(PropType.PLANTER, 9.6f, 41.8f)
        addProp(PropType.NEWSSTAND, 15.0f, 44.6f)
        addProp(PropType.CHERRY_TREE, 4.4f, 44.8f)

        // Beacon Heights pocket park & streetscape
        addProp(PropType.CHERRY_TREE, 42.5f, 17.5f)
        addProp(PropType.BENCH, 42.5f, 19.6f)
        addProp(PropType.PLANTER, 41.2f, 20.6f)
        addProp(PropType.PLANTER, 44.0f, 20.6f)
        addProp(PropType.OAK_TREE, 46.8f, 32.0f)

        // Civic Court / Observatory trees & benches
        addProp(PropType.OAK_TREE, 38.2f, 39.2f)
        addProp(PropType.CHERRY_TREE, 46.6f, 39.4f)
        addProp(PropType.BENCH, 28.0f, 38.5f)
        addProp(PropType.BENCH, 31.2f, 38.5f)

        // Streetlamps, hydrants, mailboxes along avenues
        for (tx in listOf(8f, 16f, 26f, 32f, 40f, 46f)) {
            addProp(PropType.STREETLAMP, tx, 9.7f)
            addProp(PropType.STREETLAMP, tx, 33.7f)
        }
        for (ty in listOf(16f, 28f, 40f)) {
            addProp(PropType.STREETLAMP, 21.7f, ty)
            addProp(PropType.STREETLAMP, 37.3f, ty)
        }
        for ((tx, ty) in listOf(21.4f to 21.2f, 37.5f to 21.4f, 21.4f to 37.5f, 37.4f to 33.2f, 47.4f to 21.4f)) {
            addProp(PropType.HYDRANT, tx, ty)
        }
        for ((tx, ty) in listOf(25.2f to 21.2f, 37.4f to 28.8f, 14.2f to 37.4f, 33.5f to 37.4f)) {
            addProp(PropType.MAILBOX, tx, ty)
        }
        addProp(PropType.TRAFFIC_CONE, 47.6f, 30.8f)
        addProp(PropType.TRAFFIC_CONE, 47.6f, 31.8f)

        val districts = listOf(
            District("starlight_plaza", "Starlight Plaza", "Heart of Bitty City", 24, 13, 34, 33),
            District("hero_hq", "Hero HQ", "Aegis Spire & Helipad", 22, 2, 37, 11),
            District("emerald_park", "Emerald Park", "Gardens & Critter Trails", 2, 13, 22, 34),
            District("beacon_heights", "Beacon Heights", "Midtown Skyline & Comics", 35, 11, 54, 34),
            District("sunset_market", "Sunset Market", "Bakery & Open Stalls", 2, 35, 22, 46),
            District("civic_court", "Civic Court", "City Hall & Observatory", 24, 35, 52, 46)
        )

        // Roaming cute pixel-art critters powered by the real imported Kenney Enemies tilemap!
        val critters = listOf(
            CritterEntity("c_0", 0, 14f * TILE_SIZE, 19f * TILE_SIZE, 48f, 18f, animTime = 0.2f),
            CritterEntity("c_1", 1, 10f * TILE_SIZE, 23f * TILE_SIZE, 62f, 28f, animTime = 0.7f),
            CritterEntity("c_2", 2, 13f * TILE_SIZE, 30f * TILE_SIZE, 44f, 22f, animTime = 1.1f),
            CritterEntity("c_3", 3, 18f * TILE_SIZE, 28f * TILE_SIZE, 40f, 16f, animTime = 0.4f),
            CritterEntity("c_4", 0, 7f * TILE_SIZE, 16f * TILE_SIZE, 38f, 17f, animTime = 1.5f),
            CritterEntity("c_5", 1, 29.5f * TILE_SIZE, 19.5f * TILE_SIZE, 54f, 24f, animTime = 0.9f),
            CritterEntity("c_6", 2, 42.5f * TILE_SIZE, 18.2f * TILE_SIZE, 34f, 20f, animTime = 0.3f),
            CritterEntity("c_7", 0, 8f * TILE_SIZE, 6.5f * TILE_SIZE, 52f, 18f, animTime = 1.2f),
            CritterEntity("c_8", 1, 46f * TILE_SIZE, 40f * TILE_SIZE, 42f, 25f, animTime = 0.6f)
        )

        return CityMap(
            id = "downtown_bitty_city",
            name = "Bitty City Downtown",
            widthTiles = W,
            heightTiles = H,
            tiles = tiles,
            buildings = buildings,
            props = props,
            districts = districts,
            initialCritters = critters,
            spawnX = 29.5f * TILE_SIZE,
            spawnY = 26.8f * TILE_SIZE
        )
    }
}
