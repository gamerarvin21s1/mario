package com.example.model

enum class WorldTheme(
    val displayNameEn: String,
    val displayNameFa: String,
    val skyTopHex: Long,
    val skyBottomHex: Long,
    val platformTopHex: Long,
    val platformBodyHex: Long
) {
    GRASS("Grassland", "دشت سرسبز", 0xFF81D4FA, 0xFFE0F7FA, 0xFF4CAF50, 0xFF388E3C),
    UNDERGROUND("Underground Cavern", "غار زیرزمینی", 0xFF263238, 0xFF102027, 0xFF78909C, 0xFF455A64),
    SNOW("Frosty Summit", "قله برفی", 0xFFE0F7FA, 0xFFB2EBF2, 0xFFE0E0E0, 0xFF9E9E9E),
    DESERT("Sunny Dunes", "تپه‌های صحرا", 0xFFFFF8E1, 0xFFFFE082, 0xFFFFB74D, 0xFFF57C00),
    SKY("Cloud Realm", "قلمرو ابرها", 0xFFBBDEFB, 0xFFE3F2FD, 0xFF81D4FA, 0xFF29B6F6),
    INDUSTRIAL("Steam Factory", "کارخانه صنعتی", 0xFF3E2723, 0xFF212121, 0xFF8D6E63, 0xFF4E342E),
    DARK("Shadow Fortress", "قلعه تاریک", 0xFF1A237E, 0xFF0D47A1, 0xFF5C6BC0, 0xFF3F51B5),
    LAVA("Inferno Core", "هسته گدازه", 0xFF3E2723, 0xFFBF360C, 0xFFFF5722, 0xFFD84315),
    MECHANICAL("Clockwork Tower", "برج مکانیکی", 0xFF263238, 0xFF37474F, 0xFFFFB300, 0xFFFF8F00),
    IMPOSSIBLE("Void Infinite", "بی‌نهایت ناممکن", 0xFF000000, 0xFF311B92, 0xFFD500F9, 0xFFAA00FF)
}

data class LevelData(
    val levelNumber: Int,
    val nameEn: String,
    val nameFa: String,
    val difficultyEn: String,
    val difficultyFa: String,
    val theme: WorldTheme,
    val worldWidth: Float,
    val worldHeight: Float = 1000f,
    val playerStartX: Float = 100f,
    val playerStartY: Float = 400f,
    val platforms: List<Platform>,
    val enemies: List<Enemy>,
    val collectibles: List<Collectible>,
    val hazards: List<Hazard>,
    val checkpoints: List<Checkpoint>,
    val finishPoint: FinishPoint,
    val isImpossibleEndless: Boolean = false
)
