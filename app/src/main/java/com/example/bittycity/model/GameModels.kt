package com.example.bittycity.model

const val MAX_FLIGHT_ELEVATION = 210f
const val FLIGHT_TAKEOFF_ELEVATION = 28f
const val PLAYER_COLLIDER_RADIUS = 7.5f

enum class Facing4 {
    SOUTH, NORTH, EAST, WEST;

    fun toSpriteFacing(): SpriteFacing = when (this) {
        SOUTH -> SpriteFacing.FRONT
        NORTH -> SpriteFacing.BACK
        EAST, WEST -> SpriteFacing.SIDE
    }

    fun flipHorizontal(): Boolean = this == WEST
}

enum class MoveState {
    IDLE,
    WALK,
    RUN,
    SUPER_SPEED,
    JUMP,
    FALL,
    HOVER,
    FLY,
    SUPER_FLY
}

enum class AbilityId {
    JUMP,
    SUPER_SPEED,
    FREE_FLIGHT
}

data class MovementInput(
    val moveX: Float = 0f,
    val moveY: Float = 0f,
    val ascendHeld: Boolean = false,
    val descendHeld: Boolean = false,
    val superSpeedHeld: Boolean = false
)

data class PlayerState(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val vz: Float = 0f,
    val facing: Facing4 = Facing4.SOUTH,
    val moveState: MoveState = MoveState.IDLE,
    val isFlying: Boolean = false,
    val isSuperSpeedToggled: Boolean = false,
    val isSuperSpeedActive: Boolean = false,
    val isGrounded: Boolean = true,
    val groundElevation: Float = 0f,
    val shadowSurfaceZ: Float = 0f,
    val animTime: Float = 0f,
    val squashX: Float = 1f,
    val squashY: Float = 1f,
    val hoverBob: Float = 0f,
    val coyoteTimer: Float = 0f,
    val afterimageTimer: Float = 0f,
    val particleTimer: Float = 0f
)

data class CameraState(
    val x: Float = 0f,
    val y: Float = 0f,
    val zoom: Float = 1.0f
)

enum class ParticleKind {
    DUST,
    WIND_RING,
    SPARKLE,
    SPEED_STREAK,
    AFTERIMAGE
}

data class Particle(
    val x: Float,
    val y: Float,
    val z: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val vz: Float = 0f,
    val life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Int,
    val kind: ParticleKind,
    val facing: Facing4 = Facing4.SOUTH,
    val isFlying: Boolean = false,
    val animFrame: Int = 0
)

data class HudSnapshot(
    val elevationMeters: Int = 0,
    val elevationFraction: Float = 0f,
    val isFlying: Boolean = false,
    val isOnRoof: Boolean = false,
    val isSuperSpeedActive: Boolean = false,
    val isSuperSpeedToggled: Boolean = false,
    val moveState: MoveState = MoveState.IDLE,
    val districtName: String = "Starlight Plaza",
    val districtSubtitle: String = "Civic Center",
    val districtBannerAlpha: Float = 0f,
    val playerNormX: Float = 0.5f,
    val playerNormY: Float = 0.5f
)
