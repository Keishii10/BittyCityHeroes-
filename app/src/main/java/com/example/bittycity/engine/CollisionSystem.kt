package com.example.bittycity.engine

import com.example.bittycity.model.CityMap
import com.example.bittycity.model.TILE_SIZE
import com.example.bittycity.model.TileType
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Elevation-aware 2.5D collision & surface support queries.
 * Entities fly freely above any building once z >= roofHeight - ROOF_CLEARANCE.
 */
object CollisionSystem {
    private const val ROOF_CLEARANCE = 2.5f
    private const val PROP_CLEARANCE = 2.0f
    private const val WORLD_MARGIN = 18f

    data class ResolveResult(val x: Float, val y: Float, val collided: Boolean)

    fun getSupportElevation(map: CityMap, x: Float, y: Float, currentZ: Float, radius: Float): Float {
        var best = 0f
        for (b in map.buildings) {
            val inside = x + radius * 0.4f >= b.left &&
                x - radius * 0.4f <= b.right &&
                y + radius * 0.4f >= b.top &&
                y - radius * 0.4f <= b.bottom
            if (inside && currentZ >= b.roofHeight - ROOF_CLEARANCE) {
                if (b.roofHeight > best) best = b.roofHeight
            }
        }
        return best
    }

    fun resolveHorizontal(map: CityMap, rawX: Float, rawY: Float, radius: Float, z: Float): ResolveResult {
        var x = rawX.coerceIn(WORLD_MARGIN, map.worldWidth - WORLD_MARGIN)
        var y = rawY.coerceIn(WORLD_MARGIN, map.worldHeight - WORLD_MARGIN)
        var hit = false

        // 1. Buildings (skip if flying/jumping above roof height)
        for (b in map.buildings) {
            if (z >= b.roofHeight - ROOF_CLEARANCE) continue
            val (nx, ny, h) = pushCircleOutOfRect(x, y, radius, b.left, b.top, b.right, b.bottom)
            if (h) {
                x = nx
                y = ny
                hit = true
            }
        }

        // 2. Solid props (skip when flying above prop height)
        for (p in map.props) {
            val pr = p.type.colliderRadius
            if (pr <= 0f || z >= p.type.visualHeight - PROP_CLEARANCE) continue
            val dx = x - p.x
            val dy = y - p.y
            val dist = hypot(dx, dy)
            val minDist = radius + pr
            if (dist < minDist) {
                if (dist > 0.001f) {
                    val push = minDist - dist
                    x += (dx / dist) * push
                    y += (dy / dist) * push
                } else {
                    y += minDist
                }
                hit = true
            }
        }

        // 3. Water tiles block walking/running at ground level (bridge & flight cross freely)
        if (z < 6f) {
            val minTx = ((x - radius) / TILE_SIZE).toInt()
            val maxTx = ((x + radius) / TILE_SIZE).toInt()
            val minTy = ((y - radius) / TILE_SIZE).toInt()
            val maxTy = ((y + radius) / TILE_SIZE).toInt()
            for (ty in minTy..maxTy) {
                for (tx in minTx..maxTx) {
                    if (map.tileAt(tx, ty) == TileType.WATER) {
                        val (nx, ny, h) = pushCircleOutOfRect(
                            x, y, radius,
                            tx * TILE_SIZE, ty * TILE_SIZE,
                            (tx + 1) * TILE_SIZE, (ty + 1) * TILE_SIZE
                        )
                        if (h) {
                            x = nx
                            y = ny
                            hit = true
                        }
                    }
                }
            }
        }

        x = x.coerceIn(WORLD_MARGIN, map.worldWidth - WORLD_MARGIN)
        y = y.coerceIn(WORLD_MARGIN, map.worldHeight - WORLD_MARGIN)
        return ResolveResult(x, y, hit)
    }

    /**
     * If a player drops out of flight right over a shallow pond edge, nudge cleanly back to shore.
     */
    fun isOverWater(map: CityMap, x: Float, y: Float): Boolean {
        val tx = (x / TILE_SIZE).toInt()
        val ty = (y / TILE_SIZE).toInt()
        return map.tileAt(tx, ty) == TileType.WATER
    }

    private fun pushCircleOutOfRect(
        cx: Float,
        cy: Float,
        r: Float,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ): ResolveResult {
        val closestX = max(left, min(cx, right))
        val closestY = max(top, min(cy, bottom))
        val dx = cx - closestX
        val dy = cy - closestY
        val distSq = dx * dx + dy * dy
        if (distSq >= r * r) return ResolveResult(cx, cy, false)

        if (distSq > 0.0001f) {
            val dist = hypot(dx, dy)
            val push = r - dist
            return ResolveResult(cx + (dx / dist) * push, cy + (dy / dist) * push, true)
        }

        // Circle center is inside the rectangle — eject along shallowest axis
        val dLeft = abs(cx - left)
        val dRight = abs(right - cx)
        val dTop = abs(cy - top)
        val dBottom = abs(bottom - cy)
        val m = min(min(dLeft, dRight), min(dTop, dBottom))
        return when (m) {
            dLeft -> ResolveResult(left - r, cy, true)
            dRight -> ResolveResult(right + r, cy, true)
            dTop -> ResolveResult(cx, top - r, true)
            else -> ResolveResult(cx, bottom + r, true)
        }
    }
}
