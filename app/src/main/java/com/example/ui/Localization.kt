package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage {
    ENGLISH,
    PERSIAN
}

object Strings {
    fun get(key: String, language: AppLanguage): String {
        return when (language) {
            AppLanguage.PERSIAN -> persianStrings[key] ?: englishStrings[key] ?: key
            AppLanguage.ENGLISH -> englishStrings[key] ?: key
        }
    }

    private val englishStrings = mapOf(
        "app_title" to "JUMP HERO 2D",
        "play" to "PLAY",
        "levels" to "LEVELS",
        "multiplayer" to "LOCAL MULTIPLAYER",
        "skins" to "SKINS & HEAD",
        "settings" to "SETTINGS",
        "credits" to "CREDITS",
        "exit" to "EXIT",
        "select_level" to "SELECT LEVEL",
        "level" to "Level",
        "impossible" to "IMPOSSIBLE",
        "completed" to "Completed",
        "locked" to "Locked",
        "very_easy" to "Very Easy",
        "easy" to "Easy",
        "normal" to "Normal",
        "hard" to "Hard",
        "very_hard" to "Very Hard",
        "extreme" to "Extreme",
        "brutal" to "Brutal",
        "nearly_impossible" to "Nearly Impossible",
        "insanely_difficult" to "Insanely Difficult",
        "character_color" to "CHARACTER COLOR",
        "custom_head" to "CUSTOM HEAD PHOTO",
        "choose_image" to "CHOOSE IMAGE",
        "remove_head" to "REMOVE HEAD",
        "reset_head" to "RESET HEAD",
        "custom_head_desc" to "Select a photo from device gallery to replace character face!",
        "host_game" to "HOST GAME",
        "join_game" to "JOIN GAME",
        "room_name" to "Room Name",
        "max_players" to "Max Players",
        "pvp_mode" to "PVP Damage",
        "pvp_on" to "ON",
        "pvp_off" to "OFF",
        "start_game" to "START GAME",
        "refresh" to "SEARCH ROOMS",
        "searching_hosts" to "Searching for nearby hosts on Wi-Fi...",
        "no_rooms_found" to "No local rooms found. Make sure host is on same Wi-Fi/Hotspot.",
        "connected" to "CONNECTED",
        "waiting_for_host" to "Waiting for host to start...",
        "sound_effects" to "Sound Effects",
        "music" to "Music",
        "vibration" to "Vibration",
        "control_size" to "Touch Control Size",
        "small" to "Small",
        "medium" to "Medium",
        "large" to "Large",
        "language" to "Language",
        "english" to "English",
        "persian" to "فارسی (Persian)",
        "resume" to "RESUME",
        "restart_checkpoint" to "RESTART CHECKPOINT",
        "restart_level" to "RESTART LEVEL",
        "exit_to_menu" to "EXIT TO MENU",
        "next_level" to "NEXT LEVEL",
        "victory" to "LEVEL COMPLETE!",
        "defeated" to "YOU DIED!",
        "pvp_defeat_msg" to "%s defeated %s!",
        "credits_text" to "Jump Hero 2D\n\nOriginal 2D Platformer Engine\nBuilt for Android & Offline Play\n\nCreated with Jetpack Compose & Kotlin",
        "back" to "BACK"
    )

    private val persianStrings = mapOf(
        "app_title" to "قهرمان پرش دوبعدی",
        "play" to "شروع بازی",
        "levels" to "مراحل",
        "multiplayer" to "چندنفره محلی",
        "skins" to "شخصی‌سازی و چهره",
        "settings" to "تنظیمات",
        "credits" to "سازندگان",
        "exit" to "خروج",
        "select_level" to "انتخاب مرحله",
        "level" to "مرحله",
        "impossible" to "غیرممکن",
        "completed" to "تمام شده",
        "locked" to "قفل",
        "very_easy" to "بسیار آسان",
        "easy" to "آسان",
        "normal" to "معمولی",
        "hard" to "سخت",
        "very_hard" to "بسیار سخت",
        "extreme" to "فوق‌العاده سخت",
        "brutal" to "بی‌رحمانه",
        "nearly_impossible" to "تقریباً غیرممکن",
        "insanely_difficult" to "جنون‌آمیز",
        "character_color" to "رنگ شخصیت",
        "custom_head" to "عکس سر سفارشی",
        "choose_image" to "انتخاب تصویر",
        "remove_head" to "حذف تصویر",
        "reset_head" to "بازنشانی چهره",
        "custom_head_desc" to "یک عکس از گالری انتخاب کنید تا جایگزین صورت شخصیت شود!",
        "host_game" to "میزبانی بازی",
        "join_game" to "ورود به بازی",
        "room_name" to "نام اتاق",
        "max_players" to "حداکثر بازیکنان",
        "pvp_mode" to "آسیب به یکدیگر (PVP)",
        "pvp_on" to "فعال",
        "pvp_off" to "غیرفعال",
        "start_game" to "شروع بازی",
        "refresh" to "جستجوی اتاق‌ها",
        "searching_hosts" to "در حال جستجوی میزبان‌های شبکه محلی...",
        "no_rooms_found" to "هیچ اتاقی یافت نشد. از اتصال به یک شبکه وای‌فای مطمئن شوید.",
        "connected" to "متصل شد",
        "waiting_for_host" to "منتظر شروع بازی توسط میزبان...",
        "sound_effects" to "جلوه‌های صوتی",
        "music" to "موسیقی",
        "vibration" to "لرزش (ویبره)",
        "control_size" to "اندازه دکمه‌های لمسی",
        "small" to "کوچک",
        "medium" to "متوسط",
        "large" to "بزرگ",
        "language" to "زبان",
        "english" to "English",
        "persian" to "فارسی",
        "resume" to "ادامه بازی",
        "restart_checkpoint" to "شروع از چک‌پوینت",
        "restart_level" to "شروع مجدد مرحله",
        "exit_to_menu" to "خروج به منو",
        "next_level" to "مرحله بعدی",
        "victory" to "مرحله با موفقیت تمام شد!",
        "defeated" to "شما باختید!",
        "pvp_defeat_msg" to "%s بازیکن %s را شکست داد!",
        "credits_text" to "بازی قهرمان پرش دوبعدی\n\nموتور اختصاصی بازی پلتفرمر\nطراحی شده برای اندروید و بازی آفلاین\n\nپیاده‌سازی شده با Jetpack Compose و Kotlin",
        "back" to "بازگشت"
    )
}

@Composable
fun ProvideAppLanguage(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (language == AppLanguage.PERSIAN) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        content()
    }
}
