package com.example.game

import com.example.model.Collectible
import com.example.model.CollectibleType
import com.example.model.Enemy
import com.example.model.EnemyType
import com.example.model.Hazard
import com.example.model.LevelData
import com.example.model.Platform
import com.example.model.PlatformType
import com.example.model.PlayerState
import com.example.model.PowerUpType
import com.example.model.Projectile
import kotlin.math.abs

object PhysicsEngine {

    const val GRAVITY = 0.65f
    const val MAX_FALL_SPEED = 14f
    const val JUMP_IMPULSE = -12.5f
    const val MOVE_ACCEL = 0.9f
    const val MOVE_SPEED = 6.0f
    const val FRICTION = 0.82f
    const val ICE_FRICTION = 0.96f

    fun updatePlayer(
        player: PlayerState,
        level: LevelData,
        moveDir: Float, // -1f, 0f, 1f
        jumpPressed: Boolean,
        attackPressed: Boolean,
        dt: Float,
        onSoundEvent: (String) -> Unit
    ) {
        if (player.isDead) return

        // Power-up timers
        if (player.activePowerUp != PowerUpType.NONE) {
            player.powerUpTimer -= dt
            if (player.powerUpTimer <= 0) {
                player.activePowerUp = PowerUpType.NONE
            }
        }

        // Invulnerability timer
        if (player.invulnerableTimer > 0) {
            player.invulnerableTimer -= dt
        }

        // Attack timer
        if (attackPressed && player.attackTimer <= 0) {
            player.isAttacking = true
            player.attackTimer = 0.35f
            onSoundEvent("attack")
        }
        if (player.attackTimer > 0) {
            player.attackTimer -= dt
            if (player.attackTimer <= 0) {
                player.isAttacking = false
            }
        }

        // Movement speeds
        val speedMult = if (player.activePowerUp == PowerUpType.SPEED_BOOST) 1.5f else 1.0f
        val maxSpeed = MOVE_SPEED * speedMult

        if (moveDir != 0f) {
            player.vx += moveDir * MOVE_ACCEL * speedMult
            player.isFacingRight = moveDir > 0
            player.animFrame += 0.25f
        } else {
            val f = if (isPlayerOnIce(player, level.platforms)) ICE_FRICTION else FRICTION
            player.vx *= f
            if (abs(player.vx) < 0.1f) player.vx = 0f
        }
        player.vx = player.vx.coerceIn(-maxSpeed, maxSpeed)

        // Gravity
        player.vy += GRAVITY
        if (player.vy > MAX_FALL_SPEED) player.vy = MAX_FALL_SPEED

        // Coyote time & Jump buffering
        if (player.isGrounded) {
            player.coyoteTimer = 0.12f
            player.doubleJumpAvailable = true
        } else {
            player.coyoteTimer -= dt
        }

        if (jumpPressed) {
            player.jumpBufferTimer = 0.12f
        } else {
            player.jumpBufferTimer -= dt
        }

        // Execute Jump
        val jumpImpulseMult = if (player.activePowerUp == PowerUpType.JUMP_BOOST) 1.35f else 1.0f
        val jumpPower = JUMP_IMPULSE * jumpImpulseMult

        if (player.jumpBufferTimer > 0) {
            if (player.coyoteTimer > 0) {
                player.vy = jumpPower
                player.isGrounded = false
                player.coyoteTimer = 0f
                player.jumpBufferTimer = 0f
                onSoundEvent("jump")
            } else if (player.doubleJumpAvailable) {
                player.vy = jumpPower * 0.9f
                player.doubleJumpAvailable = false
                player.jumpBufferTimer = 0f
                onSoundEvent("jump")
            }
        }

        // Apply Horizontal movement & check platform collision
        player.x += player.vx
        checkHorizontalPlatformCollisions(player, level.platforms)

        // Apply Vertical movement & check platform collision
        player.y += player.vy
        player.isGrounded = false
        checkVerticalPlatformCollisions(player, level.platforms, onSoundEvent)

        // Check world bounds
        if (player.x < 0) player.x = 0f

        // Fall out of world pit
        if (player.y > level.worldHeight + 200f) {
            damagePlayer(player, 999, onSoundEvent)
        }

        // Level 25 Endless Looping
        if (level.isImpossibleEndless && player.x > 12000f) {
            player.x -= 8000f
            player.respawnX -= 8000f
        }
    }

    private fun isPlayerOnIce(player: PlayerState, platforms: List<Platform>): Boolean {
        val footY = player.y + player.height
        for (p in platforms) {
            if (p.type == PlatformType.ICE &&
                player.x + player.width > p.x && player.x < p.x + p.width &&
                abs(footY - p.y) < 6f
            ) {
                return true
            }
        }
        return false
    }

    private fun checkHorizontalPlatformCollisions(player: PlayerState, platforms: List<Platform>) {
        val pRectX = player.x
        val pRectY = player.y + 4f
        val pRectW = player.width
        val pRectH = player.height - 8f

        for (p in platforms) {
            if (p.isBroken) continue
            if (pRectX < p.x + p.width && pRectX + pRectW > p.x &&
                pRectY < p.y + p.height && pRectY + pRectH > p.y
            ) {
                if (player.vx > 0) {
                    player.x = p.x - player.width
                    player.vx = 0f
                } else if (player.vx < 0) {
                    player.x = p.x + p.width
                    player.vx = 0f
                }
            }
        }
    }

    private fun checkVerticalPlatformCollisions(
        player: PlayerState,
        platforms: List<Platform>,
        onSoundEvent: (String) -> Unit
    ) {
        val pRectX = player.x + 4f
        val pRectY = player.y
        val pRectW = player.width - 8f
        val pRectH = player.height

        for (p in platforms) {
            if (p.isBroken) continue
            if (pRectX < p.x + p.width && pRectX + pRectW > p.x &&
                pRectY < p.y + p.height && pRectY + pRectH > p.y
            ) {
                if (player.vy > 0 && (player.y + player.height - player.vy) <= p.y + 12f) {
                    // Landing on top
                    player.y = p.y - player.height
                    player.vy = 0f
                    player.isGrounded = true

                    if (p.type == PlatformType.BOUNCY) {
                        player.vy = JUMP_IMPULSE * 1.5f
                        player.isGrounded = false
                        onSoundEvent("jump")
                    } else if (p.type == PlatformType.CRUMBLING) {
                        if (p.crumbleTimer < 0) p.crumbleTimer = 0.5f
                    } else if (p.type == PlatformType.LAVA) {
                        damagePlayer(player, 1, onSoundEvent)
                    }

                    // Carry player on moving platforms
                    if (p.type == PlatformType.MOVING_HORIZ) {
                        player.x += p.speed * p.dir
                    }
                } else if (player.vy < 0 && (player.y - player.vy) >= p.y + p.height - 12f) {
                    // Head hit ceiling
                    player.y = p.y + p.height
                    player.vy = 0f
                }
            }
        }
    }

    fun updatePlatforms(platforms: List<Platform>, dt: Float) {
        for (p in platforms) {
            if (p.type == PlatformType.MOVING_HORIZ) {
                p.x += p.speed * p.dir
                if (p.x <= p.minBound) {
                    p.x = p.minBound
                    p.dir = 1
                } else if (p.x >= p.maxBound) {
                    p.x = p.maxBound
                    p.dir = -1
                }
            } else if (p.type == PlatformType.MOVING_VERT) {
                p.y += p.speed * p.dir
                if (p.y <= p.minBound) {
                    p.y = p.minBound
                    p.dir = 1
                } else if (p.y >= p.maxBound) {
                    p.y = p.maxBound
                    p.dir = -1
                }
            } else if (p.type == PlatformType.CRUMBLING && p.crumbleTimer > 0) {
                p.crumbleTimer -= dt
                if (p.crumbleTimer <= 0) {
                    p.isBroken = true
                }
            }
        }
    }

    fun updateEnemies(
        enemies: List<Enemy>,
        platforms: List<Platform>,
        player: PlayerState,
        projectiles: MutableList<Projectile>,
        dt: Float
    ) {
        val playerX = player.x
        val playerY = player.y

        for (e in enemies) {
            if (e.isDead) continue

            e.animFrame += 0.2f

            when (e.type) {
                EnemyType.PATROL_BLOB, EnemyType.SPEEDY_BAT, EnemyType.IRON_CRUSHER -> {
                    e.x += e.vx
                    if (e.x <= e.minX) {
                        e.x = e.minX
                        e.vx = abs(e.vx)
                    } else if (e.x >= e.maxX) {
                        e.x = e.maxX
                        e.vx = -abs(e.vx)
                    }
                }
                EnemyType.FLOATING_DRONE -> {
                    e.x += e.vx
                    e.y += e.vy
                    if (e.x <= e.minX || e.x >= e.maxX) e.vx = -e.vx
                    if (e.y <= 200f || e.y >= 450f) e.vy = -e.vy
                }
                EnemyType.BOUNCY_HOPPER -> {
                    e.x += e.vx
                    if (e.x <= e.minX || e.x >= e.maxX) e.vx = -e.vx
                    e.vy += GRAVITY * 0.8f
                    e.y += e.vy
                    for (p in platforms) {
                        if (e.x + e.width > p.x && e.x < p.x + p.width &&
                            e.y + e.height >= p.y && e.y + e.height - e.vy <= p.y + 10f
                        ) {
                            e.y = p.y - e.height
                            e.vy = -9f // bounce
                        }
                    }
                }
                EnemyType.STALKER_CHASER -> {
                    val dist = abs(playerX - e.x)
                    if (dist < 450f && abs(playerY - e.y) < 200f) {
                        val dir = if (playerX > e.x) 1f else -1f
                        e.x += dir * abs(e.vx)
                    } else {
                        e.x += e.vx
                        if (e.x <= e.minX || e.x >= e.maxX) e.vx = -e.vx
                    }
                }
                EnemyType.SPITTER -> {
                    e.attackCooldown += dt
                    if (e.attackCooldown >= 2.0f) {
                        e.attackCooldown = 0f
                        val dir = if (playerX < e.x) -1f else 1f
                        projectiles.add(
                            Projectile(
                                id = (1..99999).random(),
                                x = e.x + e.width / 2,
                                y = e.y + e.height / 2,
                                vx = dir * 6f,
                                vy = -1f,
                                isFromEnemy = true
                            )
                        )
                    }
                }
                EnemyType.TITAN_BOSS -> {
                    e.attackCooldown += dt
                    val dir = if (playerX > e.x) 1f else -1f
                    e.x += dir * e.vx * 0.6f
                    if (e.attackCooldown >= 2.5f) {
                        e.attackCooldown = 0f
                        // Shoot 3 projectiles
                        for (angle in listOf(-3f, 0f, 3f)) {
                            projectiles.add(
                                Projectile(
                                    id = (1..99999).random(),
                                    x = e.x + e.width / 2,
                                    y = e.y + 20f,
                                    vx = dir * 6f,
                                    vy = angle,
                                    radius = 12f,
                                    isFromEnemy = true
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun updateProjectiles(
        projectiles: MutableList<Projectile>,
        player: PlayerState,
        dt: Float,
        onSoundEvent: (String) -> Unit
    ) {
        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val proj = iterator.next()
            proj.x += proj.vx
            proj.y += proj.vy
            proj.lifetime -= dt

            if (proj.lifetime <= 0) {
                iterator.remove()
                continue
            }

            // Check hit player
            if (proj.isFromEnemy && !player.isDead && player.invulnerableTimer <= 0) {
                if (abs(proj.x - (player.x + player.width / 2)) < player.width / 2 + proj.radius &&
                    abs(proj.y - (player.y + player.height / 2)) < player.height / 2 + proj.radius
                ) {
                    damagePlayer(player, proj.damage, onSoundEvent)
                    iterator.remove()
                }
            }
        }
    }

    fun checkPlayerEnemyInteractions(
        player: PlayerState,
        enemies: List<Enemy>,
        onSoundEvent: (String) -> Unit
    ) {
        if (player.isDead) return

        val pX = player.x
        val pY = player.y
        val pW = player.width
        val pH = player.height

        for (e in enemies) {
            if (e.isDead) continue

            if (pX < e.x + e.width && pX + pW > e.x &&
                pY < e.y + e.height && pY + pH > e.y
            ) {
                // Stomp on top
                if (player.vy > 0 && (player.y + player.height - player.vy) <= e.y + 15f) {
                    player.vy = JUMP_IMPULSE * 0.8f
                    e.health--
                    if (e.health <= 0) {
                        e.isDead = true
                        player.score += 100
                        onSoundEvent("defeat_enemy")
                    } else {
                        onSoundEvent("hit")
                    }
                } else if (player.isAttacking) {
                    // Attack slash hit
                    e.health -= 2
                    if (e.health <= 0) {
                        e.isDead = true
                        player.score += 150
                        onSoundEvent("defeat_enemy")
                    }
                } else if (player.invulnerableTimer <= 0) {
                    damagePlayer(player, 1, onSoundEvent)
                }
            }
        }
    }

    fun checkHazards(
        player: PlayerState,
        hazards: List<Hazard>,
        onSoundEvent: (String) -> Unit
    ) {
        if (player.isDead || player.invulnerableTimer > 0) return

        val pX = player.x + 6f
        val pY = player.y + 6f
        val pW = player.width - 12f
        val pH = player.height - 12f

        for (h in hazards) {
            if (pX < h.x + h.width && pX + pW > h.x &&
                pY < h.y + h.height && pY + pH > h.y
            ) {
                damagePlayer(player, 1, onSoundEvent)
            }
        }
    }

    fun checkCollectibles(
        player: PlayerState,
        collectibles: List<Collectible>,
        onSoundEvent: (String) -> Unit
    ) {
        if (player.isDead) return

        val pCenterX = player.x + player.width / 2
        val pCenterY = player.y + player.height / 2

        val isMagnetActive = player.activePowerUp == PowerUpType.MAGNET

        for (c in collectibles) {
            if (c.isCollected) continue

            c.animOffset += 0.1f

            val dist = abs(pCenterX - c.x) + abs(pCenterY - c.y)

            // Magnet effect pulls coins
            if (isMagnetActive && c.type == CollectibleType.COIN && dist < 250f) {
                c.x += (pCenterX - c.x) * 0.1f
                c.y += (pCenterY - c.y) * 0.1f
            }

            if (dist < 40f) {
                c.isCollected = true
                when (c.type) {
                    CollectibleType.COIN -> {
                        player.coinsCollected++
                        player.score += 50
                        onSoundEvent("coin")
                    }
                    CollectibleType.GEM -> {
                        player.coinsCollected += 5
                        player.score += 250
                        onSoundEvent("coin")
                    }
                    CollectibleType.SPEED_BOOST -> {
                        player.activePowerUp = PowerUpType.SPEED_BOOST
                        player.powerUpTimer = 8f
                        onSoundEvent("powerup")
                    }
                    CollectibleType.JUMP_BOOST -> {
                        player.activePowerUp = PowerUpType.JUMP_BOOST
                        player.powerUpTimer = 8f
                        onSoundEvent("powerup")
                    }
                    CollectibleType.SHIELD -> {
                        player.activePowerUp = PowerUpType.SHIELD
                        player.powerUpTimer = 10f
                        onSoundEvent("powerup")
                    }
                    CollectibleType.MAGNET -> {
                        player.activePowerUp = PowerUpType.MAGNET
                        player.powerUpTimer = 10f
                        onSoundEvent("powerup")
                    }
                    CollectibleType.FREEZE -> {
                        player.activePowerUp = PowerUpType.FREEZE
                        player.powerUpTimer = 6f
                        onSoundEvent("powerup")
                    }
                }
            }
        }
    }

    fun damagePlayer(player: PlayerState, amount: Int, onSoundEvent: (String) -> Unit) {
        if (player.activePowerUp == PowerUpType.SHIELD && amount < 99) {
            player.activePowerUp = PowerUpType.NONE
            player.invulnerableTimer = 1.0f
            onSoundEvent("hit")
            return
        }

        player.health -= amount
        player.invulnerableTimer = 1.5f
        onSoundEvent("hit")

        if (player.health <= 0) {
            player.health = 0
            player.isDead = true
            onSoundEvent("defeat_enemy")
        }
    }

    fun respawnPlayer(player: PlayerState) {
        player.x = player.respawnX
        player.y = player.respawnY
        player.vx = 0f
        player.vy = 0f
        player.health = player.maxHealth
        player.isDead = false
        player.invulnerableTimer = 1.5f
    }
}
