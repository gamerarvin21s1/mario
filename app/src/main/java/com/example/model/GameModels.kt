package com.example.model

import android.graphics.Bitmap

enum class HeroColor(val displayName: String, val bodyColorHex: Long, val hatColorHex: Long) {
    RED("Red", 0xFFE53935, 0xFFB71C1C),
    GREEN("Green", 0xFF43A047, 0xFF1B5E20),
    BLUE("Blue", 0xFF1E88E5, 0xFF0D47A1),
    YELLOW("Yellow", 0xFFFDD835, 0xFFF57F17),
    PURPLE("Purple", 0xFF8E24AA, 0xFF4A148C),
    ORANGE("Orange", 0xFFFB8C00, 0xFFE65100),
    PINK("Pink", 0xFFD81B60, 0xFF880E4F),
    CYAN("Cyan", 0xFF00ACC1, 0xFF006064),
    BLACK("Black", 0xFF37474F, 0xFF212121),
    WHITE("White", 0xFFECEFF1, 0xFFB0BEC5);

    companion object {
        fun fromName(name: String): HeroColor {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: RED
        }
    }
}

enum class PowerUpType {
    NONE,
    SPEED_BOOST,
    JUMP_BOOST,
    SHIELD,
    MAGNET,
    FREEZE
}

enum class PlatformType {
    NORMAL,
    MOVING_HORIZ,
    MOVING_VERT,
    CRUMBLING,
    LAVA,
    ICE,
    BOUNCY,
    SLIME
}

enum class EnemyType {
    PATROL_BLOB,      // 1. Simple walking
    SPEEDY_BAT,       // 2. Fast enemy
    FLOATING_DRONE,   // 3. Flying enemy
    BOUNCY_HOPPER,    // 4. Jumping enemy
    STALKER_CHASER,   // 5. Follows player
    IRON_CRUSHER,     // 6. Heavy armored
    SPITTER,          // 7. Projectile enemy
    TITAN_BOSS        // 8. Boss enemy
}

enum class CollectibleType {
    COIN,
    GEM,
    SPEED_BOOST,
    JUMP_BOOST,
    SHIELD,
    MAGNET,
    FREEZE
}

enum class HazardType {
    SPIKES,
    LAVA_POOL,
    LASER_BEAM,
    FALLING_ROCK
}

data class PlayerState(
    val id: String = "P1",
    val nickname: String = "PLAYER 1",
    var x: Float = 100f,
    var y: Float = 300f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val width: Float = 44f,
    val height: Float = 58f,
    var isGrounded: Boolean = false,
    var isFacingRight: Boolean = true,
    var health: Int = 3,
    var maxHealth: Int = 3,
    var score: Int = 0,
    var coinsCollected: Int = 0,
    var activePowerUp: PowerUpType = PowerUpType.NONE,
    var powerUpTimer: Float = 0f,
    var isAttacking: Boolean = false,
    var attackTimer: Float = 0f,
    var invulnerableTimer: Float = 0f,
    var color: HeroColor = HeroColor.RED,
    var customHeadBitmap: Bitmap? = null,
    var customHeadPath: String? = null,
    var isDead: Boolean = false,
    var respawnX: Float = 100f,
    var respawnY: Float = 300f,
    var animFrame: Float = 0f,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var doubleJumpAvailable: Boolean = true
)

data class Platform(
    val id: Int,
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val type: PlatformType = PlatformType.NORMAL,
    val minBound: Float = 0f,
    val maxBound: Float = 0f,
    val speed: Float = 2f,
    var dir: Int = 1,
    var crumbleTimer: Float = -1f, // -1 means intact
    var isBroken: Boolean = false
)

data class Enemy(
    val id: Int,
    var x: Float,
    var y: Float,
    val width: Float = 40f,
    val height: Float = 40f,
    val type: EnemyType,
    var vx: Float = 2f,
    var vy: Float = 0f,
    var health: Int = 1,
    val maxHealth: Int = 1,
    val minX: Float = 0f,
    val maxX: Float = 0f,
    var isDead: Boolean = false,
    var attackCooldown: Float = 0f,
    var animFrame: Float = 0f,
    var isGrounded: Boolean = false
)

data class Collectible(
    val id: Int,
    var x: Float,
    var y: Float,
    val type: CollectibleType,
    var isCollected: Boolean = false,
    var animOffset: Float = 0f
)

data class Hazard(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: HazardType
)

data class Checkpoint(
    val id: Int,
    val x: Float,
    val y: Float,
    var isActivated: Boolean = false
)

data class FinishPoint(
    val x: Float,
    val y: Float,
    val width: Float = 60f,
    val height: Float = 80f
)

data class Projectile(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float = 8f,
    val isFromEnemy: Boolean = true,
    val damage: Int = 1,
    var lifetime: Float = 3f
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val colorHex: Long,
    var alpha: Float = 1f,
    val maxLifetime: Float = 0.5f,
    var currentLifetime: Float = 0f
)
