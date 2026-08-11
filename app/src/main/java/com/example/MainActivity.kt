package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.audio.AudioManager
import com.example.data.CustomHeadManager
import com.example.data.SaveManager
import com.example.game.GameEngine
import com.example.game.GameStatus
import com.example.network.MultiplayerManager
import com.example.ui.AppLanguage
import com.example.ui.CreditsView
import com.example.ui.GameCanvasScreen
import com.example.ui.GameOverDialog
import com.example.ui.LevelSelectView
import com.example.ui.MainMenuView
import com.example.ui.MultiplayerView
import com.example.ui.PauseDialog
import com.example.ui.ProvideAppLanguage
import com.example.ui.SettingsView
import com.example.ui.SkinsView
import com.example.ui.VictoryDialog
import com.example.ui.theme.MyApplicationTheme

enum class ScreenState {
    MAIN_MENU,
    LEVEL_SELECT,
    SKINS,
    MULTIPLAYER,
    SETTINGS,
    CREDITS,
    GAME_PLAYING
}

class MainActivity : ComponentActivity() {

    private lateinit var saveManager: SaveManager
    private lateinit var customHeadManager: CustomHeadManager
    private lateinit var audioManager: AudioManager
    private lateinit var multiplayerManager: MultiplayerManager
    private lateinit var gameEngine: GameEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        saveManager = SaveManager(this)
        customHeadManager = CustomHeadManager(this)
        audioManager = AudioManager(this, saveManager)
        multiplayerManager = MultiplayerManager()
        gameEngine = GameEngine(audioManager, pvpEnabled = saveManager.isPvpEnabled())

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    JumpHeroApp(
                        saveManager = saveManager,
                        customHeadManager = customHeadManager,
                        multiplayerManager = multiplayerManager,
                        gameEngine = gameEngine,
                        onExitApp = { finish() }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        multiplayerManager.stop()
    }
}

@Composable
fun JumpHeroApp(
    saveManager: SaveManager,
    customHeadManager: CustomHeadManager,
    multiplayerManager: MultiplayerManager,
    gameEngine: GameEngine,
    onExitApp: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(ScreenState.MAIN_MENU) }
    var language by remember { mutableStateOf(saveManager.getLanguage()) }

    ProvideAppLanguage(language = language) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                ScreenState.MAIN_MENU -> {
                    MainMenuView(
                        language = language,
                        onPlayClicked = {
                            val lvl = saveManager.getUnlockedLevel()
                            setupGamePlayer(gameEngine, saveManager, customHeadManager)
                            gameEngine.loadLevel(lvl)
                            currentScreen = ScreenState.GAME_PLAYING
                        },
                        onLevelsClicked = { currentScreen = ScreenState.LEVEL_SELECT },
                        onMultiplayerClicked = { currentScreen = ScreenState.MULTIPLAYER },
                        onSkinsClicked = { currentScreen = ScreenState.SKINS },
                        onSettingsClicked = { currentScreen = ScreenState.SETTINGS },
                        onCreditsClicked = { currentScreen = ScreenState.CREDITS },
                        onExitClicked = onExitApp
                    )
                }

                ScreenState.LEVEL_SELECT -> {
                    LevelSelectView(
                        saveManager = saveManager,
                        language = language,
                        onLevelSelected = { levelNum ->
                            setupGamePlayer(gameEngine, saveManager, customHeadManager)
                            gameEngine.loadLevel(levelNum)
                            currentScreen = ScreenState.GAME_PLAYING
                        },
                        onBackClicked = { currentScreen = ScreenState.MAIN_MENU }
                    )
                }

                ScreenState.SKINS -> {
                    SkinsView(
                        saveManager = saveManager,
                        customHeadManager = customHeadManager,
                        language = language,
                        onBackClicked = { currentScreen = ScreenState.MAIN_MENU }
                    )
                }

                ScreenState.MULTIPLAYER -> {
                    MultiplayerView(
                        multiplayerManager = multiplayerManager,
                        language = language,
                        onStartMultiplayerGame = { levelNum, pvp ->
                            setupGamePlayer(gameEngine, saveManager, customHeadManager)
                            gameEngine.pvpEnabled = pvp
                            gameEngine.loadLevel(levelNum)
                            currentScreen = ScreenState.GAME_PLAYING
                        },
                        onBackClicked = { currentScreen = ScreenState.MAIN_MENU }
                    )
                }

                ScreenState.SETTINGS -> {
                    SettingsView(
                        saveManager = saveManager,
                        language = language,
                        onLanguageChanged = { newLang -> language = newLang },
                        onBackClicked = { currentScreen = ScreenState.MAIN_MENU }
                    )
                }

                ScreenState.CREDITS -> {
                    CreditsView(
                        language = language,
                        onBackClicked = { currentScreen = ScreenState.MAIN_MENU }
                    )
                }

                ScreenState.GAME_PLAYING -> {
                    // Update current player customization state
                    setupGamePlayer(gameEngine, saveManager, customHeadManager)

                    GameCanvasScreen(
                        gameEngine = gameEngine,
                        controlSize = saveManager.getControlSize(),
                        onPauseClicked = {
                            gameEngine.status = GameStatus.PAUSED
                        }
                    )

                    // Modals
                    when (gameEngine.status) {
                        GameStatus.PAUSED -> {
                            PauseDialog(
                                language = language,
                                onResume = { gameEngine.status = GameStatus.RUNNING },
                                onRestartCheckpoint = { gameEngine.restartCheckpoint() },
                                onRestartLevel = { gameEngine.restartLevel() },
                                onExit = { currentScreen = ScreenState.MAIN_MENU }
                            )
                        }

                        GameStatus.GAME_OVER -> {
                            GameOverDialog(
                                language = language,
                                onRestartCheckpoint = { gameEngine.restartCheckpoint() },
                                onRestartLevel = { gameEngine.restartLevel() },
                                onExit = { currentScreen = ScreenState.MAIN_MENU }
                            )
                        }

                        GameStatus.VICTORY -> {
                            // Mark completed and unlock next
                            saveManager.markLevelCompleted(gameEngine.levelData.levelNumber)

                            VictoryDialog(
                                language = language,
                                onNextLevel = {
                                    val nextLvl = (gameEngine.levelData.levelNumber + 1).coerceAtMost(25)
                                    gameEngine.loadLevel(nextLvl)
                                },
                                onExit = { currentScreen = ScreenState.MAIN_MENU }
                            )
                        }

                        else -> {}
                    }
                }
            }
        }
    }
}

private fun setupGamePlayer(
    gameEngine: GameEngine,
    saveManager: SaveManager,
    customHeadManager: CustomHeadManager
) {
    gameEngine.mainPlayer.color = saveManager.getHeroColor()
    gameEngine.mainPlayer.customHeadBitmap = customHeadManager.loadCustomHead()
}
