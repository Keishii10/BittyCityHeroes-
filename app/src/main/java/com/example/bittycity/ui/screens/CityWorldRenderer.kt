package com.example.bittycity.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.bittycity.assets.AssetManager
import com.example.bittycity.character.HeroSpriteRenderer
import com.example.bittycity.engine.GameEngine
import com.example.bittycity.model.BuildingInstance
import com.example.bittycity.model.CritterEntity
import com.example.bittycity.model.HeroProfile
import com.example.bittycity.model.MAX_FLIGHT_ELEVATION
import com.example.bittycity.model.MoveState
import com.example.bittycity.model.Particle
import com.example.bittycity.model.ParticleKind
import com.example.bittycity.model.PlayerState
import com.example.bittycity.model.PreviewPose
import com.example.bittycity.model.PropInstance
import com.example.bittycity.model.SPRITE_SIZE
import com.example.bittycity.model.TILE_SIZE
import com.example.bittycity.model.TileType
import com.example.bittycity.ui.theme.InkPlum
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

private sealed interface DepthItem {
    val sortY: Float
    val roofHeight: Float
    fun isNearFootprint(x: Float, y: Float): Boolean

    data class Building(val b: BuildingInstance) : DepthItem {
        override val sortY: Float get() = b.bottom
        override val roofHeight: Float get() = b.roofHeight
        override fun isNearFootprint(x: Float, y: Float): Boolean =
            x >= b.left - 18f && x <= b.right + 18f && y >= b.top - 16f && y <= b.bottom + 14f
    }

    data class Prop(val p: PropInstance) : DepthItem {
        override val sortY: Float get() = p.y
        override val roofHeight: Float get() = p.type.visualHeight
        override fun isNearFootprint(x: Float, y: Float): Boolean =
            kotlin.math.abs(x - p.x) < p.type.spriteW * 0.65f && kotlin.math.abs(y - p.y) < 18f
    }

    data class Critter(val c: CritterEntity) : DepthItem {
        override val sortY: Float get() = c.y
        override val roofHeight: Float get() = if (c.isFlyer) 26f else 18f
        override fun isNearFootprint(x: Float, y: Float): Boolean =
            kotlin.math.abs(x - c.x) < 18f && kotlin.math.abs(y - c.y) < 14f
    }
}

/**
 * Renders the 2.5D diorama world of Bitty City with nearest-neighbor pixel clarity,
 * angled building drop shadows, animated Kenney critters, elevation-aware depth sorting,
 * rooftop & ground hero shadows, and subtle high-altitude atmosphere.
 */
class CityWorldRenderer(
    private val engine: GameEngine,
    private val assets: AssetManager
) {
    private val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
    private val staticItems: List<DepthItem> = buildList {
        engine.map.buildings.forEach { add(DepthItem.Building(it)) }
        engine.map.props.forEach { add(DepthItem.Prop(it)) }
    }
    private val sortBuffer = ArrayList<DepthItem>(staticItems.size + 16)

    fun draw(scope: DrawScope, hero: HeroProfile) = with(scope) {
        val map = engine.map
        val cam = engine.camera
        val player = engine.player

        // Outer lush meadow / sky border outside the diorama edge
        drawRect(Color(0xFF4F9E4A))

        // Responsive base pixel scale so the world feels rich and chunky on both phones & tablets
        val baseScale = (minOf(size.width, size.height) / 310f).coerceIn(1.6f, 3.8f)
        val worldScale = baseScale * cam.zoom
        val halfW = size.width * 0.5f / worldScale
        val halfH = size.height * 0.5f / worldScale
        val minVisX = cam.x - halfW - 60f
        val maxVisX = cam.x + halfW + 60f
        val minVisY = cam.y - halfH - 60f
        val maxVisY = cam.y + halfH + 220f

        withTransform({
            translate(left = size.width * 0.5f, top = size.height * 0.5f)
            scale(scaleX = worldScale, scaleY = worldScale, pivot = Offset.Zero)
            translate(left = -cam.x, top = -cam.y)
        }) {
            // 1. Visible ground tiles
            val startTx = floor(minVisX / TILE_SIZE).toInt().coerceIn(0, map.widthTiles - 1)
            val endTx = ceil(maxVisX / TILE_SIZE).toInt().coerceIn(0, map.widthTiles - 1)
            val startTy = floor(minVisY / TILE_SIZE).toInt().coerceIn(0, map.heightTiles - 1)
            val endTy = ceil(maxVisY / TILE_SIZE).toInt().coerceIn(0, map.heightTiles - 1)
            val tilePx = TILE_SIZE.toInt()
            val shimmer = assets.waterShimmerFrames[(engine.worldTime * 3.5f).toInt() and 3]

            for (ty in startTy..endTy) {
                for (tx in startTx..endTx) {
                    val t = map.tileAt(tx, ty)
                    val bmp = assets.tiles[t] ?: continue
                    val ox = tx * tilePx
                    val oy = ty * tilePx
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset(ox, oy),
                        dstSize = IntSize(tilePx + 1, tilePx + 1),
                        filterQuality = FilterQuality.None
                    )
                    if (t == TileType.WATER) {
                        drawImage(
                            image = shimmer,
                            dstOffset = IntOffset(ox, oy),
                            dstSize = IntSize(tilePx, tilePx),
                            filterQuality = FilterQuality.None
                        )
                    }
                }
            }

            // Crisp diorama outer border line
            drawRect(
                color = InkPlum.copy(alpha = 0.45f),
                topLeft = Offset(0f, 0f),
                size = Size(map.worldWidth, map.worldHeight),
                style = Stroke(width = 4f)
            )

            // 2. Angled ground contact shadows for buildings
            for (b in map.buildings) {
                if (b.right < minVisX - 60f || b.left > maxVisX + 60f || b.bottom < minVisY || b.top > maxVisY) continue
                val shiftX = (b.roofHeight * 0.16f).coerceIn(8f, 24f)
                val shiftY = (b.roofHeight * 0.08f).coerceIn(5f, 12f)
                drawRect(
                    color = InkPlum.copy(alpha = 0.22f),
                    topLeft = Offset(b.left + shiftX, b.bottom - 6f),
                    size = Size(b.right - b.left, shiftY + 8f)
                )
                drawRect(
                    color = InkPlum.copy(alpha = 0.18f),
                    topLeft = Offset(b.right - 2f, b.top + shiftY),
                    size = Size(shiftX + 2f, b.bottom - b.top)
                )
            }

            // 3. Soft contact shadows for props
            for (p in map.props) {
                if (p.x < minVisX || p.x > maxVisX || p.y < minVisY || p.y > maxVisY) continue
                val sw = p.type.spriteW * 0.62f
                val sh = (sw * 0.34f).coerceIn(4f, 14f)
                drawOval(
                    color = InkPlum.copy(alpha = 0.24f),
                    topLeft = Offset(p.x - sw * 0.5f, p.y - sh * 0.55f),
                    size = Size(sw, sh)
                )
            }

            // 4. Player ground shadow when shadow rests on street/park (z = 0)
            if (player.shadowSurfaceZ <= 0.5f) {
                drawHeroShadow(player, hero)
            }

            // 5. Depth-sorted world objects + critters + elevation-aware player insertion
            sortBuffer.clear()
            sortBuffer.addAll(staticItems)
            for (c in engine.critters) sortBuffer.add(DepthItem.Critter(c))
            sortBuffer.sortBy { it.sortY }

            // Compute where the player belongs so they fly cleanly over shorter roofs
            // and tuck behind taller south-side towers.
            var playerInsertIdx = 0
            for (i in sortBuffer.indices) {
                val item = sortBuffer[i]
                val behindByY = item.sortY <= player.y
                val behindByAltitude = player.z >= item.roofHeight - 1.5f && item.isNearFootprint(player.x, player.y)
                if (behindByY || behindByAltitude) {
                    playerInsertIdx = i + 1
                }
            }

            // Draw particles located below the player
            var playerDrawn = false
            for (i in sortBuffer.indices) {
                if (i == playerInsertIdx && !playerDrawn) {
                    drawPlayerAndParticles(player, hero, engine.particles)
                    playerDrawn = true
                }
                val item = sortBuffer[i]
                when (item) {
                    is DepthItem.Building -> drawBuilding(item.b, minVisX, maxVisX, minVisY, maxVisY)
                    is DepthItem.Prop -> drawProp(item.p, minVisX, maxVisX, minVisY, maxVisY)
                    is DepthItem.Critter -> drawCritter(item.c, minVisX, maxVisX, minVisY, maxVisY)
                }
            }
            if (!playerDrawn) {
                drawPlayerAndParticles(player, hero, engine.particles)
            }

            // 6. Subtle translucent locator silhouette if hero is tucked behind a tall building
            if (isHeroOccludedByBuilding(player, map.buildings)) {
                drawHeroSprite(player, hero, alpha = 0.28f)
            }

            // 7. Gentle high-altitude drifting cloud wisps as the hero soars above the skyline
            if (player.z > 95f) {
                val cloudAlpha = ((player.z - 95f) / (MAX_FLIGHT_ELEVATION - 95f)).coerceIn(0f, 1f) * 0.26f
                val drift = (engine.worldTime * 11f) % map.worldWidth
                val cloudColor = Color.White.copy(alpha = cloudAlpha)
                for (i in 0 until 8) {
                    val cx = ((i * 210f + drift) % (map.worldWidth + 200f)) - 100f
                    val cy = (i * 147f + 80f) % map.worldHeight
                    if (cx < minVisX - 100f || cx > maxVisX + 100f || cy < minVisY - 80f || cy > maxVisY + 80f) continue
                    drawOval(cloudColor, Offset(cx, cy), Size(86f, 28f))
                    drawOval(cloudColor, Offset(cx + 20f, cy - 10f), Size(54f, 24f))
                }
            }
        }
    }

    private fun DrawScope.drawBuilding(
        b: BuildingInstance,
        minVisX: Float,
        maxVisX: Float,
        minVisY: Float,
        maxVisY: Float
    ) {
        if (b.right < minVisX || b.left > maxVisX || b.bottom < minVisY || b.top - b.roofHeight - 36f > maxVisY) return
        val bmp = assets.buildings[b.archetype] ?: return
        val drawTop = b.bottom - bmp.height
        drawImage(
            image = bmp,
            dstOffset = IntOffset(b.left.roundToInt(), drawTop.roundToInt()),
            dstSize = IntSize(bmp.width, bmp.height),
            filterQuality = FilterQuality.None
        )
    }

    private fun DrawScope.drawProp(
        p: PropInstance,
        minVisX: Float,
        maxVisX: Float,
        minVisY: Float,
        maxVisY: Float
    ) {
        if (p.x < minVisX || p.x > maxVisX || p.y < minVisY || p.y - p.type.spriteH > maxVisY) return
        val bmp = assets.props[p.type] ?: return
        val left = (p.x - bmp.width * 0.5f).roundToInt()
        val top = (p.y - bmp.height + p.type.anchorYOffset).roundToInt()
        drawImage(
            image = bmp,
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(bmp.width, bmp.height),
            filterQuality = FilterQuality.None
        )
    }

    private fun DrawScope.drawCritter(
        c: CritterEntity,
        minVisX: Float,
        maxVisX: Float,
        minVisY: Float,
        maxVisY: Float
    ) {
        if (c.x < minVisX || c.x > maxVisX || c.y < minVisY || c.y > maxVisY) return
        val row = c.speciesRow.coerceIn(0, 3)
        // Frames 0..2 are active walk/hop/flap cycle (frame 3 is squished/KO in Kenney sheet)
        val col = if (c.pauseTimer > 0f && !c.isFlyer) 0 else (c.animTime.toInt() % 3)
        val frame = assets.enemyFrames[row][col]
        val lift = if (c.isFlyer) 8f + sin(c.animTime * 1.4f) * 2.5f else 0f
        drawOval(
            color = InkPlum.copy(alpha = if (c.isFlyer) 0.18f else 0.26f),
            topLeft = Offset(c.x - 6.5f, c.y - 2.5f),
            size = Size(13f, 5f)
        )
        val drawW = 19f
        val drawH = 19f
        val left = c.x - drawW * 0.5f
        val top = c.y - drawH - lift + 2f
        if (c.facingLeft) {
            withTransform({
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset(c.x, top + drawH * 0.5f))
            }) {
                drawImage(
                    image = frame,
                    dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                    dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                    filterQuality = FilterQuality.None
                )
            }
        } else {
            drawImage(
                image = frame,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                filterQuality = FilterQuality.None
            )
        }
    }

    private fun DrawScope.drawPlayerAndParticles(
        player: PlayerState,
        hero: HeroProfile,
        particles: List<Particle>
    ) {
        // Rooftop shadow sits directly on top of the building roof once the building has drawn
        if (player.shadowSurfaceZ > 0.5f) {
            drawHeroShadow(player, hero)
        }

        // Subtle dashed vertical altitude tether so landing spot is unmistakable in 2.5D flight
        val heightAbove = (player.z + player.hoverBob - player.shadowSurfaceZ).coerceAtLeast(0f)
        if (heightAbove > 18f) {
            val tetherAlpha = ((heightAbove - 18f) / 80f).coerceIn(0.12f, 0.36f)
            drawLine(
                color = Color.White.copy(alpha = tetherAlpha),
                start = Offset(player.x, player.y - player.shadowSurfaceZ),
                end = Offset(player.x, player.y - player.z - player.hoverBob + 1f),
                strokeWidth = 1.2f,
                pathEffect = dashEffect
            )
        }

        // Draw particles (wind rings, afterimages, sparkles, dust)
        for (pt in particles) {
            val t = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            val sy = pt.y - pt.z
            when (pt.kind) {
                ParticleKind.WIND_RING -> {
                    val radius = pt.size * (1.65f - t * 0.9f)
                    drawOval(
                        color = Color(pt.color).copy(alpha = t * 0.72f),
                        topLeft = Offset(pt.x - radius, sy - radius * 0.42f),
                        size = Size(radius * 2f, radius * 0.84f),
                        style = Stroke(width = 2.2f * t + 0.5f)
                    )
                }
                ParticleKind.AFTERIMAGE -> {
                    val pose = if (pt.isFlying) PreviewPose.FLY else PreviewPose.WALK
                    val bmp = HeroSpriteRenderer.getSprite(hero, pt.facing.toSpriteFacing(), pose, pt.animFrame)
                    val altScale = 1f + (pt.z / MAX_FLIGHT_ELEVATION) * 0.24f
                    val dw = SPRITE_SIZE * hero.body.overallScale * altScale
                    val dh = SPRITE_SIZE * hero.body.overallScale * hero.body.heightScale * altScale
                    val left = pt.x - dw * 0.5f
                    val top = sy - dh + 2f
                    withTransform({
                        if (pt.facing.flipHorizontal()) scale(-1f, 1f, Offset(pt.x, top + dh * 0.5f))
                    }) {
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                            dstSize = IntSize(dw.roundToInt(), dh.roundToInt()),
                            alpha = t * 0.42f,
                            colorFilter = ColorFilter.tint(Color(pt.color).copy(alpha = 0.7f)),
                            filterQuality = FilterQuality.None
                        )
                    }
                }
                ParticleKind.DUST, ParticleKind.SPARKLE -> {
                    drawCircle(
                        color = Color(pt.color).copy(alpha = t * 0.85f),
                        radius = pt.size * (0.4f + t * 0.6f),
                        center = Offset(pt.x, sy)
                    )
                }
                ParticleKind.SPEED_STREAK -> {
                    drawLine(
                        color = Color(pt.color).copy(alpha = t * 0.85f),
                        start = Offset(pt.x, sy),
                        end = Offset(pt.x + pt.vx * 0.08f, sy + pt.vy * 0.08f),
                        strokeWidth = 2f
                    )
                }
            }
        }

        // Subtle glowing hover aura ring right under feet while flying
        if (player.isFlying) {
            val auraY = player.y - player.z - player.hoverBob
            val pulse = 1f + sin(engine.worldTime * 8f) * 0.1f
            drawOval(
                color = (if (player.isSuperSpeedActive) Color(0xFFFFD23F) else Color(0xFF7DD3FC)).copy(alpha = 0.34f),
                topLeft = Offset(player.x - 9f * pulse, auraY - 3f),
                size = Size(18f * pulse, 6f)
            )
        }

        drawHeroSprite(player, hero, alpha = 1f)
    }

    private fun DrawScope.drawHeroShadow(player: PlayerState, hero: HeroProfile) {
        val heightAbove = (player.z + player.hoverBob - player.shadowSurfaceZ).coerceAtLeast(0f)
        val shrink = (1f - (heightAbove / MAX_FLIGHT_ELEVATION) * 0.62f).coerceIn(0.32f, 1f)
        val alpha = (0.36f - (heightAbove / MAX_FLIGHT_ELEVATION) * 0.2f).coerceIn(0.14f, 0.38f)
        val sw = 16f * hero.body.overallScale * shrink
        val sh = 6.2f * hero.body.overallScale * shrink
        val sy = player.y - player.shadowSurfaceZ
        drawOval(
            color = InkPlum.copy(alpha = alpha),
            topLeft = Offset(player.x - sw * 0.5f, sy - sh * 0.5f),
            size = Size(sw, sh)
        )
    }

    private fun DrawScope.drawHeroSprite(player: PlayerState, hero: HeroProfile, alpha: Float) {
        val pose = when (player.moveState) {
            MoveState.HOVER, MoveState.FLY, MoveState.SUPER_FLY, MoveState.JUMP, MoveState.FALL -> PreviewPose.FLY
            MoveState.WALK, MoveState.RUN, MoveState.SUPER_SPEED -> PreviewPose.WALK
            MoveState.IDLE -> PreviewPose.IDLE
        }
        val frame = player.animTime.toInt() and 3
        val bmp = HeroSpriteRenderer.getSprite(hero, player.facing.toSpriteFacing(), pose, frame)
        val altScale = 1f + (player.z / MAX_FLIGHT_ELEVATION) * 0.24f
        val dw = SPRITE_SIZE * hero.body.overallScale * player.squashX * altScale
        val dh = SPRITE_SIZE * hero.body.overallScale * hero.body.heightScale * player.squashY * altScale
        val left = player.x - dw * 0.5f
        val top = player.y - player.z - player.hoverBob - dh + 2f
        val leanDeg = when (player.moveState) {
            MoveState.FLY, MoveState.SUPER_FLY -> (player.vx / 260f).coerceIn(-1f, 1f) * 14f
            MoveState.SUPER_SPEED -> (player.vx / 260f).coerceIn(-1f, 1f) * 9f
            else -> 0f
        }

        withTransform({
            if (leanDeg != 0f) rotate(leanDeg, pivot = Offset(player.x, top + dh * 0.7f))
            if (player.facing.flipHorizontal()) scale(-1f, 1f, pivot = Offset(player.x, top + dh * 0.5f))
        }) {
            drawImage(
                image = bmp,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(dw.roundToInt(), dh.roundToInt()),
                alpha = alpha,
                filterQuality = FilterQuality.None
            )
        }
    }

    private fun isHeroOccludedByBuilding(player: PlayerState, buildings: List<BuildingInstance>): Boolean {
        val heroScreenY = player.y - player.z
        for (b in buildings) {
            if (player.z >= b.roofHeight - 1f) continue
            if (player.y < b.bottom && player.x in (b.left + 2f)..(b.right - 2f)) {
                val roofTopScreenY = b.top - b.roofHeight
                if (heroScreenY in (roofTopScreenY - 4f)..(b.bottom + 2f)) {
                    return true
                }
            }
        }
        return false
    }
}
