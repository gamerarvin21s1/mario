package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.HeroColor
import com.example.ui.AppLanguage

enum class ControlSize(val scale: Float) {
    SMALL(0.85f),
    MEDIUM(1.0f),
    LARGE(1.25f)
}

class SaveManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("jump_hero_prefs", Context.MODE_PRIVATE)

    fun getUnlockedLevel(): Int = prefs.getInt("unlocked_level", 1)

    fun saveUnlockedLevel(level: Int) {
        val current = getUnlockedLevel()
        if (level > current && level <= 25) {
            prefs.edit().putInt("unlocked_level", level).apply()
        }
    }

    fun isLevelCompleted(level: Int): Boolean {
        return prefs.getBoolean("level_completed_$level", false)
    }

    fun markLevelCompleted(level: Int) {
        prefs.edit().putBoolean("level_completed_$level", true).apply()
        saveUnlockedLevel(level + 1)
    }

    fun getHeroColor(): HeroColor {
        val name = prefs.getString("hero_color", HeroColor.RED.name) ?: HeroColor.RED.name
        return HeroColor.fromName(name)
    }

    fun saveHeroColor(color: HeroColor) {
        prefs.edit().putString("hero_color", color.name).apply()
    }

    fun getCustomHeadPath(): String? {
        return prefs.getString("custom_head_path", null)
    }

    fun saveCustomHeadPath(path: String?) {
        if (path == null) {
            prefs.edit().remove("custom_head_path").apply()
        } else {
            prefs.edit().putString("custom_head_path", path).apply()
        }
    }

    fun isMusicEnabled(): Boolean = prefs.getBoolean("setting_music", true)
    fun setMusicEnabled(enabled: Boolean) = prefs.edit().putBoolean("setting_music", enabled).apply()

    fun isSoundEnabled(): Boolean = prefs.getBoolean("setting_sound", true)
    fun setSoundEnabled(enabled: Boolean) = prefs.edit().putBoolean("setting_sound", enabled).apply()

    fun isVibrationEnabled(): Boolean = prefs.getBoolean("setting_vibration", true)
    fun setVibrationEnabled(enabled: Boolean) = prefs.edit().putBoolean("setting_vibration", enabled).apply()

    fun isPvpEnabled(): Boolean = prefs.getBoolean("setting_pvp", true)
    fun setPvpEnabled(enabled: Boolean) = prefs.edit().putBoolean("setting_pvp", enabled).apply()

    fun getControlSize(): ControlSize {
        val name = prefs.getString("setting_control_size", ControlSize.MEDIUM.name) ?: ControlSize.MEDIUM.name
        return try {
            ControlSize.valueOf(name)
        } catch (e: Exception) {
            ControlSize.MEDIUM
        }
    }

    fun setControlSize(size: ControlSize) {
        prefs.edit().putString("setting_control_size", size.name).apply()
    }

    fun getLanguage(): AppLanguage {
        val langStr = prefs.getString("setting_language", AppLanguage.ENGLISH.name) ?: AppLanguage.ENGLISH.name
        return try {
            AppLanguage.valueOf(langStr)
        } catch (e: Exception) {
            AppLanguage.ENGLISH
        }
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString("setting_language", language.name).apply()
    }
}
