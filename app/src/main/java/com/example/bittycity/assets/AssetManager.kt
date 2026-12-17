package com.example.bittycity.assets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.bittycity.model.BuildingArchetype
import com.example.bittycity.model.PropType
import com.example.bittycity.model.TileType

/**
 * Loads verified bundled repository PNGs without density scaling (preserving pixel-art clarity)
 * and builds the cached procedural tile, building, and prop bitmaps once per app session.
 */
class AssetManager(context: Context) {
    private val appAssets = context.applicationContext.assets
    private val uiCache = mutableMapOf<UiAsset, ImageBitmap>()

    val enemyFrames: Array<Array<ImageBitmap>> by lazy { loadEnemyFrames() }
    val tiles: Map<TileType, ImageBitmap> by lazy {
        CityTileArt.buildAll().mapValues { it.value.asImageBitmap() }
    }
    val waterShimmerFrames: List<ImageBitmap> by lazy {
        (0 until 4).map { CityTileArt.buildWaterShimmerFrame(it).asImageBitmap() }
    }
    val buildings: Map<BuildingArchetype, ImageBitmap> by lazy {
        CityStructureArt.buildAll().mapValues { it.value.asImageBitmap() }
    }
    val props: Map<PropType, ImageBitmap> by lazy {
        CityPropArt.buildAll().mapValues { it.value.asImageBitmap() }
    }

    fun ui(asset: UiAsset): ImageBitmap = uiCache.getOrPut(asset) {
        decodeUnscaled(asset.assetPath).asImageBitmap()
    }

    private fun decodeUnscaled(path: String): Bitmap {
        val opts = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return appAssets.open(path).use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream, null, opts)) {
                "Failed to decode bundled asset: $path"
            }
        }
    }

    private fun loadEnemyFrames(): Array<Array<ImageBitmap>> {
        val sheet = decodeUnscaled(AssetRegistry.ENEMIES_TILEMAP_PATH)
        val tile = AssetRegistry.ENEMY_TILE_PX
        return Array(AssetRegistry.ENEMY_ROWS) { row ->
            Array(AssetRegistry.ENEMY_COLS) { col ->
                Bitmap.createBitmap(sheet, col * tile, row * tile, tile, tile).asImageBitmap()
            }
        }
    }
}
