package com.example.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.audio.AudioManager
import com.example.model.Checkpoint
import com.example.model.LevelData
import com.example.model.LevelGenerator
import com.example.model.Particle
import com.example.model.PlayerState
import com.example.model.Projectile

enum class GameStatus {
    RUNNING,
    PAUSED,
    VICTORY,
    GAME_OVER
}

class GameEngine(
    val audioManager: AudioManager,
    var pvpEnabled: Boolean = true
) {
    var levelData by mutableStateOf<LevelData>(LevelGenerator.generateLevel(1))
        private set

    val mainPlayer = PlayerState()
    val otherPlayers = mutableStateListOf<PlayerState>()

    var status by mutableStateOf(GameStatus.RUNNING)
    var pvpStatusMessage by mutableStateOf<String?>(null)

    val projectiles = mutableStateListOf<Projectile>()
    val particles = mutableStateListOf<Particle>()

    fun loadLevel(levelNum: Int) {
        levelData = LevelGenerator.generateLevel(levelNum)
        mainPlayer.x = levelData.playerStartX
        mainPlayer.y = levelData.playerStartY
        mainPlayer.respawnX = levelData.playerStartX
        mainPlayer.respawnY = levelData.playerStartY
        mainPlayer.vx = 0f
        mainPlayer.vy = 0f
        mainPlayer.health = mainPlayer.maxHealth
        mainPlayer.isDead = false
        mainPlayer.score = 0
        mainPlayer.coinsCollected = 0

        projectiles.clear()
        particles.clear()
        pvpStatusMessage = null
        status = GameStatus.RUNNING
    }

    fun update(moveDir: Float, jumpPressed: Boolean, attackPressed: Boolean, dt: Float) {
        if (status != GameStatus.RUNNING) return

        // Update main player
        PhysicsEngine.updatePlayer(
            player = mainPlayer,
            level = levelData,
            moveDir = moveDir,
            jumpPressed = jumpPressed,
            attackPressed = attackPressed,
            dt = dt,
            onSoundEvent = { event -> handleSoundEvent(event) }
        )

        // Update platforms
        PhysicsEngine.updatePlatforms(levelData.platforms, dt)

        // Update enemies
        PhysicsEngine.updateEnemies(levelData.enemies, levelData.platforms, mainPlayer, projectiles, dt)

        // Update projectiles
        PhysicsEngine.updateProjectiles(projectiles, mainPlayer, dt) { handleSoundEvent(it) }

        // Check player enemy interactions
        PhysicsEngine.checkPlayerEnemyInteractions(mainPlayer, levelData.enemies) { handleSoundEvent(it) }

        // Check hazards
        PhysicsEngine.checkHazards(mainPlayer, levelData.hazards) { handleSoundEvent(it) }

        // Check collectibles
        PhysicsEngine.checkCollectibles(mainPlayer, levelData.collectibles) { handleSoundEvent(it) }

        // Check checkpoints
        checkCheckpoints(mainPlayer, levelData.checkpoints)

        // Check finish point
        checkFinishPoint(mainPlayer)

        // Check PVP if multiplayer and enabled
        if (pvpEnabled && otherPlayers.isNotEmpty()) {
            checkPvpInteractions()
        }

        // Update particles
        updateParticles(dt)

        // Check game over
        if (mainPlayer.isDead && status == GameStatus.RUNNING) {
            status = GameStatus.GAME_OVER
        }
    }

    private fun checkCheckpoints(player: PlayerState, checkpoints: List<Checkpoint>) {
        for (cp in checkpoints) {
            if (!cp.isActivated &&
                player.x + player.width > cp.x && player.x < cp.x + 40f &&
                player.y + player.height > cp.y && player.y < cp.y + 60f
            ) {
                cp.isActivated = true
                player.respawnX = cp.x
                player.respawnY = cp.y - 10f
                audioManager.playCheckpoint()
                spawnSparkles(cp.x + 20f, cp.y + 20f, 0xFF00FF00)
            }
        }
    }

    private fun checkFinishPoint(player: PlayerState) {
        val finish = levelData.finishPoint
        if (player.x + player.width > finish.x && player.x < finish.x + finish.width &&
            player.y + player.height > finish.y && player.y < finish.y + finish.height
        ) {
            if (!levelData.isImpossibleEndless) {
                status = GameStatus.VICTORY
                audioManager.playVictory()
            }
        }
    }

    private fun checkPvpInteractions() {
        val p1 = mainPlayer
        if (p1.isDead) return

        for (p2 in otherPlayers) {
            if (p2.isDead || p2.invulnerableTimer > 0) continue

            // Check p1 attacking p2
            if (p1.isAttacking &&
                Math.abs(p1.x - p2.x) < 60f && Math.abs(p1.y - p2.y) < 50f
            ) {
                PhysicsEngine.damagePlayer(p2, 1) { handleSoundEvent(it) }
                pvpStatusMessage = "${p1.nickname} hit ${p2.nickname}!"
                spawnSparkles(p2.x, p2.y, 0xFFFF0000)
            }

            // Check p1 stomping p2 from above
            if (p1.vy > 0 && p1.x + p1.width > p2.x && p1.x < p2.x + p2.width &&
                p1.y + p1.height >= p2.y && p1.y + p1.height - p1.vy <= p2.y + 15f
            ) {
                p1.vy = PhysicsEngine.JUMP_IMPULSE * 0.8f
                PhysicsEngine.damagePlayer(p2, 1) { handleSoundEvent(it) }
                pvpStatusMessage = "${p1.nickname} stomped ${p2.nickname}!"
                spawnSparkles(p2.x, p2.y, 0xFFFFFF00)
            }
        }
    }

    fun restartCheckpoint() {
        PhysicsEngine.respawnPlayer(mainPlayer)
        status = GameStatus.RUNNING
    }

    fun restartLevel() {
        loadLevel(levelData.levelNumber)
    }

    private fun handleSoundEvent(event: String) {
        when (event) {
            "jump" -> audioManager.playJump()
            "coin" -> audioManager.playCoin()
            "hit" -> audioManager.playHit()
            "defeat_enemy" -> audioManager.playDefeatEnemy()
            "powerup" -> audioManager.playPowerUp()
            "attack" -> audioManager.playTone(600.0, 900.0, 80, 0.4f, "square")
        }
    }

    private fun spawnSparkles(x: Float, y: Float, colorHex: Long) {
        for (i in 0..12) {
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = (-4..4).random().toFloat(),
                    vy = (-6..0).random().toFloat(),
                    radius = (3..7).random().toFloat(),
                    colorHex = colorHex
                )
            )
        }
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx
            p.y += p.vy
            p.currentLifetime += dt
            p.alpha = 1.0f - (p.currentLifetime / p.maxLifetime)
            if (p.currentLifetime >= p.maxLifetime) {
                iter.remove()
            }
        }
    }
}
