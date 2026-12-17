package com.example.bittycity.engine

import com.example.bittycity.model.CameraState
import com.example.bittycity.model.CityMap
import com.example.bittycity.model.CritterEntity
import com.example.bittycity.model.FLIGHT_TAKEOFF_ELEVATION
import com.example.bittycity.model.Facing4
import com.example.bittycity.model.HudSnapshot
import com.example.bittycity.model.MAX_FLIGHT_ELEVATION
import com.example.bittycity.model.MoveState
import com.example.bittycity.model.MovementInput
import com.example.bittycity.model.PLAYER_COLLIDER_RADIUS
import com.example.bittycity.model.Particle
import com.example.bittycity.model.ParticleKind
import com.example.bittycity.model.PlayerState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Decoupled real-time simulation loop for Bitty City.
 * Coordinates ground movement, jumping, super speed, free flight, elevation, collisions,
 * roaming critters, particle feedback, district transitions, and camera follow.
 */
class GameEngine(
    val map: CityMap = CityMapBuilder.buildDowntown()
) {
    private val rng = Random(42)

    var player: PlayerState = PlayerState(x = map.spawnX, y = map.spawnY)
        private set
    var camera: CameraState = CameraController.snapTo(player)
        private set
    val particles: MutableList<Particle> = mutableListOf()
    val critters: MutableList<CritterEntity> = map.initialCritters.toMutableList()
    var worldTime: Float = 0f
        private set

    private var currentDistrictId: String = "starlight_plaza"
    private var currentDistrictName: String = "Starlight Plaza"
    private var currentDistrictSubtitle: String = "Heart of Bitty City"
    private var districtBannerTimer: Float = 2.6f

    private companion object {
        const val BASE_RUN_SPEED = 112f
        const val GROUND_ACCEL = 860f
        const val GROUND_FRICTION = 920f
        const val AIR_ACCEL = 520f
        const val AIR_FRICTION = 240f
        const val FLIGHT_ACCEL = 640f
        const val FLIGHT_FRICTION = 360f
        const val MAX_DT = 0.05f
        const val MAX_PARTICLES = 120
    }

    fun resetToPlaza() {
        player = PlayerState(x = map.spawnX, y = map.spawnY)
        camera = CameraController.snapTo(player)
        particles.clear()
        spawnWindRing(player.x, player.y, 2f, 0xFFFFD23F.toInt())
    }

    fun triggerJump() {
        val p = player
        if (p.isFlying) return
        if (p.isGrounded || p.coyoteTimer > 0f) {
            player = p.copy(
                vz = JumpAbility.JUMP_IMPULSE,
                isGrounded = false,
                coyoteTimer = 0f,
                squashX = 0.84f,
                squashY = 1.22f
            )
            spawnDustBurst(p.x, p.y, p.groundElevation, 5)
        }
    }

    fun toggleFlight() {
        val p = player
        if (!p.isFlying) {
            val targetZ = maxOf(p.z, p.groundElevation + FLIGHT_TAKEOFF_ELEVATION)
                .coerceAtMost(MAX_FLIGHT_ELEVATION)
            player = p.copy(
                isFlying = true,
                isGrounded = false,
                z = maxOf(p.z + 4f, p.groundElevation + 4f),
                vz = if (p.z < targetZ) 135f else 0f,
                squashX = 0.88f,
                squashY = 1.16f
            )
            spawnWindRing(p.x, p.y, p.z + 2f, 0xFF38BDF8.toInt())
            spawnDustBurst(p.x, p.y, p.groundElevation, 7)
        } else {
            player = p.copy(
                isFlying = false,
                vz = min(p.vz, 15f)
            )
            spawnWindRing(p.x, p.y, p.z, 0xFFE0F2FE.toInt())
        }
    }

    fun toggleSuperSpeed() {
        val p = player
        val next = !p.isSuperSpeedToggled
        player = p.copy(isSuperSpeedToggled = next)
        if (next) {
            spawnWindRing(p.x, p.y, p.z + 4f, 0xFFFFD23F.toInt())
        }
    }

    fun step(rawDt: Float, input: MovementInput, heroAccentColor: Int): HudSnapshot {
        val dt = rawDt.coerceIn(0.001f, MAX_DT)
        worldTime += dt
        stepPlayer(dt, input, heroAccentColor)
        stepCritters(dt)
        stepParticles(dt)
        camera = CameraController.step(camera, player, map, dt)
        updateDistrict(dt)
        return buildHudSnapshot()
    }

    private fun stepPlayer(dt: Float, input: MovementInput, accentColor: Int) {
        var p = player
        val rawMag = hypot(input.moveX, input.moveY)
        val inputMag = rawMag.coerceIn(0f, 1f)
        val dirX = if (rawMag > 0.05f) input.moveX / maxOf(rawMag, 1f) else 0f
        val dirY = if (rawMag > 0.05f) input.moveY / maxOf(rawMag, 1f) else 0f
        val hasMove = rawMag > 0.08f

        val superSpeed = p.isSuperSpeedToggled || input.superSpeedHeld
        var speedMult = 1f
        if (p.isFlying) speedMult *= FreeFlightAbility.speedMultiplier
        if (superSpeed) speedMult *= SuperSpeedAbility.speedMultiplier

        val targetSpeed = BASE_RUN_SPEED * speedMult * inputMag
        val targetVx = dirX * BASE_RUN_SPEED * speedMult
        val targetVy = dirY * BASE_RUN_SPEED * speedMult

        val accel = when {
            p.isFlying -> FLIGHT_ACCEL * (if (superSpeed) SuperSpeedAbility.accelerationMultiplier else 1f)
            p.isGrounded -> GROUND_ACCEL * (if (superSpeed) SuperSpeedAbility.accelerationMultiplier else 1f)
            else -> AIR_ACCEL
        }
        val friction = when {
            p.isFlying -> FLIGHT_FRICTION
            p.isGrounded -> GROUND_FRICTION
            else -> AIR_FRICTION
        }

        var vx = if (hasMove) moveToward(p.vx, targetVx, accel * dt) else moveToward(p.vx, 0f, friction * dt)
        var vy = if (hasMove) moveToward(p.vy, targetVy, accel * dt) else moveToward(p.vy, 0f, friction * dt)

        // Clamp horizontal speed smoothly
        val curSpeed = hypot(vx, vy)
        val maxSpeed = BASE_RUN_SPEED * speedMult
        if (curSpeed > maxSpeed && targetSpeed <= maxSpeed) {
            val s = maxSpeed / curSpeed
            vx *= s
            vy *= s
        }

        // Update vertical elevation (z)
        var z = p.z
        var vz = p.vz
        var isFlying = p.isFlying
        var isGrounded = p.isGrounded
        var squashX = p.squashX + (1f - p.squashX) * (1f - exp(-14f * dt))
        var squashY = p.squashY + (1f - p.squashY) * (1f - exp(-14f * dt))

        val supportBefore = CollisionSystem.getSupportElevation(map, p.x, p.y, z, PLAYER_COLLIDER_RADIUS)

        if (isFlying) {
            val vertDir = (if (input.ascendHeld) 1f else 0f) - (if (input.descendHeld) 1f else 0f)
            val vSpeed = FreeFlightAbility.VERTICAL_SPEED * (if (superSpeed) 1.35f else 1f)
            vz = if (vertDir != 0f) {
                moveToward(vz, vertDir * vSpeed, FreeFlightAbility.VERTICAL_ACCEL * dt)
            } else {
                // Gentle hover brake, smoothly settling around takeoff height on first toggle
                moveToward(vz, 0f, FreeFlightAbility.VERTICAL_DAMPING * dt)
            }
            z += vz * dt
            if (z > MAX_FLIGHT_ELEVATION) {
                z = MAX_FLIGHT_ELEVATION
                vz = 0f
            }
            // Allow descending all the way down to touch down cleanly when holding Descend
            if (z <= supportBefore && input.descendHeld) {
                z = supportBefore
                vz = 0f
                if (!CollisionSystem.isOverWater(map, p.x, p.y) || supportBefore > 0f) {
                    isFlying = false
                    isGrounded = true
                    squashX = 1.18f
                    squashY = 0.84f
                    spawnDustBurst(p.x, p.y, supportBefore, 5)
                }
            } else if (z < supportBefore + 2f) {
                z = supportBefore + 2f
                if (vz < 0f) vz = 0f
            }
            isGrounded = !isFlying && isGrounded
        } else {
            vz -= JumpAbility.GRAVITY * dt
            z += vz * dt
            val support = CollisionSystem.getSupportElevation(map, p.x, p.y, maxOf(p.z, z), PLAYER_COLLIDER_RADIUS)
            if (z <= support) {
                if (!isGrounded && vz < -80f) {
                    squashX = 1.2f
                    squashY = 0.82f
                    spawnDustBurst(p.x, p.y, support, 5)
                }
                z = support
                vz = 0f
                isGrounded = true
            } else {
                isGrounded = false
            }
        }

        // Resolve horizontal movement against buildings (below roof height), props, and water
        val resolved = CollisionSystem.resolveHorizontal(map, p.x + vx * dt, p.y + vy * dt, PLAYER_COLLIDER_RADIUS, z)
        var nx = resolved.x
        var ny = resolved.y

        // Re-evaluate support surface at resolved position (handles walking off rooftops cleanly!)
        val supportAfter = CollisionSystem.getSupportElevation(map, nx, ny, z, PLAYER_COLLIDER_RADIUS)
        if (!isFlying) {
            if (z > supportAfter + 0.5f) {
                isGrounded = false
            } else {
                z = supportAfter
                if (vz < 0f) vz = 0f
                isGrounded = true
            }
        } else if (z < supportAfter + 2f) {
            z = supportAfter + 2f
        }

        // Keep feet dry if descending straight onto the park pond
        if (z < 4f && CollisionSystem.isOverWater(map, nx, ny)) {
            val dry = CollisionSystem.resolveHorizontal(map, nx, ny, PLAYER_COLLIDER_RADIUS + 4f, 0f)
            nx = dry.x
            ny = dry.y
        }

        val facing = if (hasMove) {
            if (abs(dirX) > abs(dirY) * 1.05f) {
                if (dirX < 0f) Facing4.WEST else Facing4.EAST
            } else {
                if (dirY < 0f) Facing4.NORTH else Facing4.SOUTH
            }
        } else {
            p.facing
        }

        val moveState = when {
            isFlying && superSpeed && curSpeed > 25f -> MoveState.SUPER_FLY
            isFlying && (curSpeed > 18f || abs(vz) > 20f) -> MoveState.FLY
            isFlying -> MoveState.HOVER
            !isGrounded && vz > 0f -> MoveState.JUMP
            !isGrounded -> MoveState.FALL
            superSpeed && curSpeed > 25f -> MoveState.SUPER_SPEED
            curSpeed > 64f -> MoveState.RUN
            curSpeed > 10f -> MoveState.WALK
            else -> MoveState.IDLE
        }

        val animRate = when (moveState) {
            MoveState.SUPER_SPEED -> 15f
            MoveState.RUN -> 9.5f
            MoveState.WALK -> 6.5f
            MoveState.SUPER_FLY -> 12f
            MoveState.FLY -> 8f
            else -> 3.2f
        }
        val animTime = p.animTime + dt * animRate
        val hoverBob = if (isFlying) {
            sin(worldTime * FreeFlightAbility.HOVER_BOB_FREQ) * FreeFlightAbility.HOVER_BOB_AMP
        } else 0f

        var afterimageTimer = p.afterimageTimer - dt
        if (superSpeed && curSpeed > 95f && afterimageTimer <= 0f) {
            afterimageTimer = SuperSpeedAbility.AFTERIMAGE_INTERVAL
            addParticle(
                Particle(
                    x = nx, y = ny, z = z + hoverBob,
                    life = 0.22f, maxLife = 0.22f, size = 1f,
                    color = accentColor, kind = ParticleKind.AFTERIMAGE,
                    facing = facing, isFlying = isFlying,
                    animFrame = animTime.toInt() and 3
                )
            )
            addParticle(
                Particle(
                    x = nx + rng.nextFloat() * 10f - 5f,
                    y = ny + rng.nextFloat() * 6f - 3f,
                    z = z + 4f + rng.nextFloat() * 8f,
                    vx = -vx * 0.25f, vy = -vy * 0.25f,
                    life = 0.18f, maxLife = 0.18f, size = 2.6f,
                    color = 0xFFFFD23F.toInt(), kind = ParticleKind.SPEED_STREAK
                )
            )
        }

        var particleTimer = p.particleTimer - dt
        if (isFlying && particleTimer <= 0f) {
            particleTimer = if (curSpeed > 30f || input.ascendHeld) 0.08f else 0.18f
            addParticle(
                Particle(
                    x = nx + rng.nextFloat() * 10f - 5f,
                    y = ny + rng.nextFloat() * 4f - 2f,
                    z = z + hoverBob,
                    vz = -18f - rng.nextFloat() * 14f,
                    life = 0.34f, maxLife = 0.34f, size = 2.4f,
                    color = if (superSpeed) 0xFFFFD23F.toInt() else 0xFF7DD3FC.toInt(),
                    kind = ParticleKind.SPARKLE
                )
            )
        } else if (isGrounded && curSpeed > 70f && particleTimer <= 0f) {
            particleTimer = 0.14f
            addParticle(
                Particle(
                    x = nx + rng.nextFloat() * 6f - 3f,
                    y = ny,
                    z = supportAfter + 1f,
                    vx = -vx * 0.15f, vy = -vy * 0.15f, vz = 10f,
                    life = 0.28f, maxLife = 0.28f, size = 2.8f,
                    color = 0xFFF8FAFC.toInt(), kind = ParticleKind.DUST
                )
            )
        }

        p = p.copy(
            x = nx, y = ny, z = z,
            vx = vx, vy = vy, vz = vz,
            facing = facing, moveState = moveState,
            isFlying = isFlying, isSuperSpeedActive = superSpeed,
            isGrounded = isGrounded, groundElevation = supportAfter,
            shadowSurfaceZ = supportAfter,
            animTime = animTime, hoverBob = hoverBob,
            squashX = squashX, squashY = squashY,
            coyoteTimer = if (isGrounded) JumpAbility.COYOTE_SECONDS else (p.coyoteTimer - dt).coerceAtLeast(0f),
            afterimageTimer = afterimageTimer, particleTimer = particleTimer
        )
        player = p
    }

    private fun stepCritters(dt: Float) {
        for (i in critters.indices) {
            val c = critters[i]
            val dx = c.targetX - c.x
            val dy = c.targetY - c.y
            val dist = hypot(dx, dy)
            if (c.pauseTimer > 0f) {
                critters[i] = c.copy(
                    pauseTimer = c.pauseTimer - dt,
                    animTime = c.animTime + dt * (if (c.isFlyer) 7f else 2.5f)
                )
            } else if (dist < 4f) {
                val angle = rng.nextFloat() * (Math.PI.toFloat() * 2f)
                val r = rng.nextFloat() * c.patrolRadius
                val tx = c.homeX + cos(angle) * r
                val ty = c.homeY + sin(angle) * r
                val blocked = !c.isFlyer && CollisionSystem.isOverWater(map, tx, ty)
                critters[i] = c.copy(
                    targetX = if (blocked) c.homeX else tx,
                    targetY = if (blocked) c.homeY else ty,
                    pauseTimer = 0.6f + rng.nextFloat() * 1.4f,
                    animTime = c.animTime + dt * 3f
                )
            } else {
                val step = min(dist, c.speed * dt)
                val nx = c.x + (dx / dist) * step
                val ny = c.y + (dy / dist) * step
                critters[i] = c.copy(
                    x = nx, y = ny,
                    facingLeft = dx < -0.5f,
                    animTime = c.animTime + dt * (if (c.isFlyer) 9f else 6f)
                )
            }
        }
    }

    private fun stepParticles(dt: Float) {
        val it = particles.listIterator()
        while (it.hasNext()) {
            val pt = it.next()
            val nl = pt.life - dt
            if (nl <= 0f) {
                it.remove()
            } else {
                it.set(
                    pt.copy(
                        x = pt.x + pt.vx * dt,
                        y = pt.y + pt.vy * dt,
                        z = (pt.z + pt.vz * dt).coerceAtLeast(0f),
                        life = nl
                    )
                )
            }
        }
    }

    private fun updateDistrict(dt: Float) {
        val found = map.districts.firstOrNull { it.containsWorld(player.x, player.y) }
        if (found != null && found.id != currentDistrictId) {
            currentDistrictId = found.id
            currentDistrictName = found.name
            currentDistrictSubtitle = found.subtitle
            districtBannerTimer = 2.6f
        } else if (districtBannerTimer > 0f) {
            districtBannerTimer = (districtBannerTimer - dt).coerceAtLeast(0f)
        }
    }

    private fun buildHudSnapshot(): HudSnapshot {
        val p = player
        val bannerAlpha = when {
            districtBannerTimer <= 0f -> 0f
            districtBannerTimer > 2.2f -> (2.6f - districtBannerTimer) / 0.4f
            districtBannerTimer < 0.5f -> districtBannerTimer / 0.5f
            else -> 1f
        }.coerceIn(0f, 1f)
        return HudSnapshot(
            elevationMeters = (p.z / 3.5f).toInt().coerceAtLeast(0),
            elevationFraction = (p.z / MAX_FLIGHT_ELEVATION).coerceIn(0f, 1f),
            isFlying = p.isFlying,
            isOnRoof = p.isGrounded && p.groundElevation > 4f,
            isSuperSpeedActive = p.isSuperSpeedActive,
            isSuperSpeedToggled = p.isSuperSpeedToggled,
            moveState = p.moveState,
            districtName = currentDistrictName,
            districtSubtitle = currentDistrictSubtitle,
            districtBannerAlpha = bannerAlpha,
            playerNormX = (p.x / map.worldWidth).coerceIn(0f, 1f),
            playerNormY = (p.y / map.worldHeight).coerceIn(0f, 1f)
        )
    }

    private fun spawnDustBurst(x: Float, y: Float, z: Float, count: Int) {
        repeat(count) { i ->
            val a = (i.toFloat() / count) * Math.PI.toFloat() * 2f + rng.nextFloat() * 0.4f
            val spd = 18f + rng.nextFloat() * 24f
            addParticle(
                Particle(
                    x = x, y = y, z = z + 1f,
                    vx = cos(a) * spd, vy = sin(a) * spd * 0.6f, vz = 16f + rng.nextFloat() * 14f,
                    life = 0.3f, maxLife = 0.3f, size = 3.2f,
                    color = 0xFFF8FAFC.toInt(), kind = ParticleKind.DUST
                )
            )
        }
    }

    private fun spawnWindRing(x: Float, y: Float, z: Float, color: Int) {
        addParticle(
            Particle(
                x = x, y = y, z = z,
                life = 0.32f, maxLife = 0.32f, size = 18f,
                color = color, kind = ParticleKind.WIND_RING
            )
        )
    }

    private fun addParticle(pt: Particle) {
        if (particles.size >= MAX_PARTICLES) particles.removeAt(0)
        particles.add(pt)
    }

    private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
        val diff = target - current
        return when {
            diff > maxDelta -> current + maxDelta
            diff < -maxDelta -> current - maxDelta
            else -> target
        }
    }
}
