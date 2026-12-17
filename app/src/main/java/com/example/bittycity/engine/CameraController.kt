package com.example.bittycity.engine

import com.example.bittycity.model.CameraState
import com.example.bittycity.model.CityMap
import com.example.bittycity.model.MAX_FLIGHT_ELEVATION
import com.example.bittycity.model.PlayerState
import kotlin.math.exp

/**
 * Smooth follow camera with subtle velocity look-ahead and dynamic altitude zoom-out
 * so players keep both their ground shadow and the surrounding skyline comfortably framed.
 */
object CameraController {
    fun snapTo(player: PlayerState): CameraState = CameraState(
        x = player.x,
        y = player.y - player.z * 0.55f,
        zoom = targetZoomFor(player)
    )

    fun step(current: CameraState, player: PlayerState, map: CityMap, dt: Float): CameraState {
        val lookAheadScale = if (player.isSuperSpeedActive) 0.22f else 0.14f
        val targetX = (player.x + player.vx * lookAheadScale)
            .coerceIn(60f, map.worldWidth - 60f)
        // Frame comfortably between the elevated hero sprite and their ground/roof shadow
        val verticalFocus = player.z * 0.62f + player.shadowSurfaceZ * 0.15f
        val targetY = (player.y - verticalFocus + player.vy * lookAheadScale)
            .coerceIn(-40f, map.worldHeight - 40f)

        val followRate = if (player.isSuperSpeedActive) 9.5f else 7.2f
        val alpha = 1f - exp(-followRate * dt)
        val zoomAlpha = 1f - exp(-4.2f * dt)
        val targetZoom = targetZoomFor(player)

        return CameraState(
            x = current.x + (targetX - current.x) * alpha,
            y = current.y + (targetY - current.y) * alpha,
            zoom = current.zoom + (targetZoom - current.zoom) * zoomAlpha
        )
    }

    private fun targetZoomFor(player: PlayerState): Float {
        val altFrac = (player.z / MAX_FLIGHT_ELEVATION).coerceIn(0f, 1f)
        val speedZoomOut = if (player.isSuperSpeedActive) 0.08f else 0f
        return (1.0f - altFrac * 0.28f - speedZoomOut).coerceIn(0.64f, 1.04f)
    }
}
