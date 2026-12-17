package com.example.bittycity.engine

import com.example.bittycity.model.AbilityId

/**
 * Modular superhero movement ability descriptors so new powers (Super Leap, Dash, Hoverboard, etc.)
 * can be registered without rewriting the movement loop.
 */
interface MovementAbility {
    val id: AbilityId
    val displayName: String
    val speedMultiplier: Float get() = 1f
    val accelerationMultiplier: Float get() = 1f
}

object JumpAbility : MovementAbility {
    override val id = AbilityId.JUMP
    override val displayName = "Jump"
    const val JUMP_IMPULSE = 195f
    const val GRAVITY = 520f
    const val COYOTE_SECONDS = 0.11f
}

object SuperSpeedAbility : MovementAbility {
    override val id = AbilityId.SUPER_SPEED
    override val displayName = "Super Speed"
    override val speedMultiplier = 2.05f
    override val accelerationMultiplier = 1.65f
    const val AFTERIMAGE_INTERVAL = 0.048f
}

object FreeFlightAbility : MovementAbility {
    override val id = AbilityId.FREE_FLIGHT
    override val displayName = "Free Flight"
    override val speedMultiplier = 1.38f
    override val accelerationMultiplier = 0.92f
    const val VERTICAL_SPEED = 118f
    const val VERTICAL_ACCEL = 540f
    const val VERTICAL_DAMPING = 460f
    const val HOVER_BOB_FREQ = 3.6f
    const val HOVER_BOB_AMP = 2.4f
}
