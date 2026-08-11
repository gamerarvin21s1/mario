package com.example.model

object LevelGenerator {

    fun generateLevel(levelNum: Int): LevelData {
        val clampedNum = levelNum.coerceIn(1, 25)
        return when (clampedNum) {
            1 -> createLevel1()
            2 -> createLevel2()
            3 -> createLevel3()
            4 -> createLevel4()
            5 -> createLevel5()
            6 -> createLevel6()
            7 -> createLevel7()
            8 -> createLevel8()
            9 -> createLevel9()
            10 -> createLevel10()
            11 -> createLevel11()
            12 -> createLevel12()
            13 -> createLevel13()
            14 -> createLevel14()
            15 -> createLevel15()
            16 -> createLevel16()
            17 -> createLevel17()
            18 -> createLevel18()
            19 -> createLevel19()
            20 -> createLevel20()
            21 -> createLevel21()
            22 -> createLevel22()
            23 -> createLevel23()
            24 -> createLevel24()
            else -> createLevel25Impossible()
        }
    }

    private fun createLevel1(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 800f, 100f, PlatformType.NORMAL),
            Platform(2, 900f, 500f, 600f, 100f, PlatformType.NORMAL),
            Platform(3, 1600f, 450f, 500f, 100f, PlatformType.NORMAL),
            Platform(4, 2200f, 500f, 800f, 100f, PlatformType.NORMAL),
            Platform(5, 400f, 380f, 200f, 30f, PlatformType.NORMAL),
            Platform(6, 1200f, 380f, 200f, 30f, PlatformType.NORMAL)
        )
        val collectibles = listOf(
            Collectible(1, 200f, 450f, CollectibleType.COIN),
            Collectible(2, 280f, 450f, CollectibleType.COIN),
            Collectible(3, 450f, 330f, CollectibleType.COIN),
            Collectible(4, 520f, 330f, CollectibleType.COIN),
            Collectible(5, 1100f, 450f, CollectibleType.COIN),
            Collectible(6, 1250f, 330f, CollectibleType.GEM),
            Collectible(7, 1800f, 400f, CollectibleType.COIN),
            Collectible(8, 2500f, 450f, CollectibleType.SPEED_BOOST)
        )
        val enemies = listOf(
            Enemy(1, 1000f, 460f, 40f, 40f, EnemyType.PATROL_BLOB, vx = 1.5f, minX = 900f, maxX = 1400f)
        )
        val checkpoints = listOf(
            Checkpoint(1, 1500f, 430f)
        )
        return LevelData(
            levelNumber = 1,
            nameEn = "Beginner's Meadow",
            nameFa = "چمنزار آغازین",
            difficultyEn = "Very Easy",
            difficultyFa = "بسیار آسان",
            theme = WorldTheme.GRASS,
            worldWidth = 3000f,
            platforms = platforms,
            enemies = enemies,
            collectibles = collectibles,
            hazards = emptyList(),
            checkpoints = checkpoints,
            finishPoint = FinishPoint(2800f, 420f)
        )
    }

    private fun createLevel2(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 600f, 100f, PlatformType.NORMAL),
            Platform(2, 700f, 500f, 200f, 30f, PlatformType.MOVING_HORIZ, minBound = 650f, maxBound = 1000f, speed = 2f),
            Platform(3, 1100f, 500f, 700f, 100f, PlatformType.NORMAL),
            Platform(4, 1900f, 420f, 200f, 30f, PlatformType.NORMAL),
            Platform(5, 2200f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 1200f, 460f, 40f, 40f, EnemyType.PATROL_BLOB, vx = 2f, minX = 1100f, maxX = 1700f),
            Enemy(2, 2300f, 460f, 40f, 40f, EnemyType.PATROL_BLOB, vx = 2.5f, minX = 2200f, maxX = 2800f)
        )
        val collectibles = listOf(
            Collectible(1, 800f, 420f, CollectibleType.COIN),
            Collectible(2, 1300f, 450f, CollectibleType.COIN),
            Collectible(3, 1400f, 450f, CollectibleType.JUMP_BOOST),
            Collectible(4, 1950f, 370f, CollectibleType.GEM)
        )
        val hazards = listOf(
            Hazard(1, 1450f, 480f, 80f, 20f, HazardType.SPIKES)
        )
        return LevelData(
            levelNumber = 2,
            nameEn = "Moving Horizons",
            nameFa = "افق‌های متحرک",
            difficultyEn = "Easy",
            difficultyFa = "آسان",
            theme = WorldTheme.GRASS,
            worldWidth = 3000f,
            platforms = platforms,
            enemies = enemies,
            collectibles = collectibles,
            hazards = hazards,
            checkpoints = listOf(Checkpoint(1, 1200f, 430f)),
            finishPoint = FinishPoint(2800f, 420f)
        )
    }

    private fun createLevel3(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 500f, 100f, PlatformType.NORMAL),
            Platform(2, 600f, 450f, 180f, 30f, PlatformType.NORMAL),
            Platform(3, 850f, 380f, 180f, 30f, PlatformType.NORMAL),
            Platform(4, 1100f, 500f, 800f, 100f, PlatformType.NORMAL),
            Platform(5, 2000f, 500f, 900f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 700f, 250f, 35f, 35f, EnemyType.SPEEDY_BAT, vx = 4f, minX = 600f, maxX = 1200f),
            Enemy(2, 1300f, 460f, 40f, 40f, EnemyType.PATROL_BLOB, vx = 2f, minX = 1100f, maxX = 1800f)
        )
        val collectibles = (0..5).map { Collectible(it, 1150f + it * 80f, 440f, CollectibleType.COIN) } +
                listOf(Collectible(99, 1500f, 420f, CollectibleType.MAGNET))
        return LevelData(
            levelNumber = 3,
            nameEn = "Bat Cavern Flight",
            nameFa = "پرواز خفاش‌ها",
            difficultyEn = "Easy",
            difficultyFa = "آسان",
            theme = WorldTheme.UNDERGROUND,
            worldWidth = 2900f,
            platforms = platforms,
            enemies = enemies,
            collectibles = collectibles,
            hazards = listOf(Hazard(1, 1400f, 480f, 100f, 20f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1150f, 430f)),
            finishPoint = FinishPoint(2700f, 420f)
        )
    }

    private fun createLevel4(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 500f, 100f, PlatformType.NORMAL),
            Platform(2, 600f, 500f, 150f, 30f, PlatformType.BOUNCY),
            Platform(3, 850f, 350f, 200f, 30f, PlatformType.NORMAL),
            Platform(4, 1150f, 500f, 700f, 100f, PlatformType.NORMAL),
            Platform(5, 1950f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 900f, 200f, 40f, 40f, EnemyType.FLOATING_DRONE, vx = 2f, vy = 2f, minX = 800f, maxX = 1200f),
            Enemy(2, 1400f, 460f, 40f, 40f, EnemyType.PATROL_BLOB, vx = 2f, minX = 1200f, maxX = 1700f)
        )
        val collectibles = listOf(
            Collectible(1, 650f, 300f, CollectibleType.GEM),
            Collectible(2, 900f, 290f, CollectibleType.SHIELD)
        )
        return LevelData(
            levelNumber = 4,
            nameEn = "Skyline Bounce",
            nameFa = "جهش آسمانی",
            difficultyEn = "Easy / Normal",
            difficultyFa = "آسان / معمولی",
            theme = WorldTheme.SKY,
            worldWidth = 2800f,
            platforms = platforms,
            enemies = enemies,
            collectibles = collectibles,
            hazards = listOf(Hazard(1, 1300f, 480f, 120f, 20f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1200f, 430f)),
            finishPoint = FinishPoint(2600f, 420f)
        )
    }

    private fun createLevel5(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 500f, 100f, PlatformType.NORMAL),
            Platform(2, 600f, 480f, 150f, 30f, PlatformType.CRUMBLING),
            Platform(3, 800f, 450f, 150f, 30f, PlatformType.CRUMBLING),
            Platform(4, 1000f, 420f, 150f, 30f, PlatformType.CRUMBLING),
            Platform(5, 1250f, 500f, 800f, 100f, PlatformType.NORMAL),
            Platform(6, 2150f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 1400f, 450f, 40f, 40f, EnemyType.BOUNCY_HOPPER, vx = 2f, minX = 1300f, maxX = 1800f)
        )
        val collectibles = listOf(
            Collectible(1, 800f, 390f, CollectibleType.COIN),
            Collectible(2, 1000f, 360f, CollectibleType.FREEZE)
        )
        return LevelData(
            levelNumber = 5,
            nameEn = "Crumbling Steps",
            nameFa = "پله‌های فروریخته",
            difficultyEn = "Normal",
            difficultyFa = "معمولی",
            theme = WorldTheme.DESERT,
            worldWidth = 2950f,
            platforms = platforms,
            enemies = enemies,
            collectibles = collectibles,
            hazards = listOf(Hazard(1, 600f, 700f, 600f, 50f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1300f, 430f)),
            finishPoint = FinishPoint(2800f, 420f)
        )
    }

    private fun createLevel6(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 500f, 100f, PlatformType.NORMAL),
            Platform(2, 600f, 480f, 200f, 30f, PlatformType.MOVING_VERT, minBound = 250f, maxBound = 500f, speed = 3f),
            Platform(3, 900f, 350f, 300f, 30f, PlatformType.NORMAL),
            Platform(4, 1300f, 500f, 700f, 100f, PlatformType.NORMAL),
            Platform(5, 2100f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 950f, 310f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 2f, minX = 850f, maxX = 1200f),
            Enemy(2, 1500f, 460f, 40f, 40f, EnemyType.SPEEDY_BAT, vx = 4.5f, minX = 1300f, maxX = 1900f)
        )
        val hazards = listOf(
            Hazard(1, 500f, 650f, 700f, 100f, HazardType.LAVA_POOL)
        )
        return LevelData(
            levelNumber = 6,
            nameEn = "Lava Valley Pass",
            nameFa = "گذرگاه دره گدازه",
            difficultyEn = "Normal",
            difficultyFa = "معمولی",
            theme = WorldTheme.LAVA,
            worldWidth = 2900f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 950f, 280f, CollectibleType.SHIELD)),
            hazards = hazards,
            checkpoints = listOf(Checkpoint(1, 1350f, 430f)),
            finishPoint = FinishPoint(2750f, 420f)
        )
    }

    private fun createLevel7(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 500f, 100f, PlatformType.NORMAL),
            Platform(2, 600f, 500f, 400f, 30f, PlatformType.ICE),
            Platform(3, 1100f, 450f, 400f, 30f, PlatformType.ICE),
            Platform(4, 1600f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 700f, 460f, 40f, 40f, EnemyType.PATROL_BLOB, vx = 3f, minX = 600f, maxX = 950f),
            Enemy(2, 1200f, 410f, 40f, 40f, EnemyType.BOUNCY_HOPPER, vx = 2.5f, minX = 1100f, maxX = 1450f)
        )
        return LevelData(
            levelNumber = 7,
            nameEn = "Frostbite Glacier",
            nameFa = "یخچال‌های قطبی",
            difficultyEn = "Normal",
            difficultyFa = "معمولی",
            theme = WorldTheme.SNOW,
            worldWidth = 2500f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 800f, 430f, CollectibleType.COIN)),
            hazards = listOf(Hazard(1, 1000f, 480f, 80f, 20f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1650f, 430f)),
            finishPoint = FinishPoint(2300f, 420f)
        )
    }

    private fun createLevel8(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 400f, 100f, PlatformType.NORMAL),
            Platform(2, 500f, 420f, 200f, 30f, PlatformType.NORMAL),
            Platform(3, 800f, 350f, 200f, 30f, PlatformType.NORMAL),
            Platform(4, 1100f, 500f, 800f, 100f, PlatformType.NORMAL),
            Platform(5, 2000f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 1200f, 450f, 40f, 40f, EnemyType.SPITTER, vx = 0f, minX = 1100f, maxX = 1800f),
            Enemy(2, 1500f, 450f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 2.5f, minX = 1200f, maxX = 1800f)
        )
        return LevelData(
            levelNumber = 8,
            nameEn = "Spitter Citadel",
            nameFa = "دژ پرتاب‌کننده‌ها",
            difficultyEn = "Normal / Hard",
            difficultyFa = "معمولی / سخت",
            theme = WorldTheme.DARK,
            worldWidth = 2800f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 850f, 290f, CollectibleType.SPEED_BOOST)),
            hazards = listOf(Hazard(1, 1300f, 480f, 100f, 20f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1150f, 430f)),
            finishPoint = FinishPoint(2600f, 420f)
        )
    }

    private fun createLevel9(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 400f, 100f, PlatformType.NORMAL),
            Platform(2, 500f, 480f, 180f, 30f, PlatformType.MOVING_HORIZ, minBound = 450f, maxBound = 850f, speed = 3f),
            Platform(3, 950f, 500f, 700f, 100f, PlatformType.NORMAL),
            Platform(4, 1750f, 450f, 200f, 30f, PlatformType.NORMAL),
            Platform(5, 2050f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 1100f, 440f, 50f, 50f, EnemyType.IRON_CRUSHER, vx = 1.5f, health = 3, maxHealth = 3, minX = 1000f, maxX = 1500f)
        )
        val hazards = listOf(
            Hazard(1, 1300f, 300f, 20f, 150f, HazardType.LASER_BEAM)
        )
        return LevelData(
            levelNumber = 9,
            nameEn = "Iron Crusher Vault",
            nameFa = "خزانه کوبنده‌های آهنی",
            difficultyEn = "Hard",
            difficultyFa = "سخت",
            theme = WorldTheme.INDUSTRIAL,
            worldWidth = 2850f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1200f, 380f, CollectibleType.GEM)),
            hazards = hazards,
            checkpoints = listOf(Checkpoint(1, 1000f, 430f)),
            finishPoint = FinishPoint(2700f, 420f)
        )
    }

    private fun createLevel10(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 400f, 100f, PlatformType.NORMAL),
            Platform(2, 500f, 450f, 150f, 30f, PlatformType.BOUNCY),
            Platform(3, 750f, 350f, 150f, 30f, PlatformType.BOUNCY),
            Platform(4, 1000f, 250f, 150f, 30f, PlatformType.NORMAL),
            Platform(5, 1250f, 350f, 150f, 30f, PlatformType.BOUNCY),
            Platform(6, 1500f, 500f, 900f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 800f, 180f, 40f, 40f, EnemyType.FLOATING_DRONE, vx = 3f, vy = 2f, minX = 600f, maxX = 1200f),
            Enemy(2, 1700f, 450f, 40f, 40f, EnemyType.SPEEDY_BAT, vx = 5f, minX = 1500f, maxX = 2200f)
        )
        return LevelData(
            levelNumber = 10,
            nameEn = "Cloud Realm Ascent",
            nameFa = "صعود به قلمرو ابرها",
            difficultyEn = "Hard",
            difficultyFa = "سخت",
            theme = WorldTheme.SKY,
            worldWidth = 2600f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1000f, 190f, CollectibleType.JUMP_BOOST)),
            hazards = emptyList(),
            checkpoints = listOf(Checkpoint(1, 1000f, 180f)),
            finishPoint = FinishPoint(2350f, 420f)
        )
    }

    private fun createLevel11(): LevelData {
        val platforms = (0..6).map {
            Platform(it, it * 350f, 500f - (it % 3) * 60f, 220f, 30f, if (it % 2 == 1) PlatformType.CRUMBLING else PlatformType.NORMAL)
        } + listOf(Platform(99, 2500f, 500f, 800f, 100f, PlatformType.NORMAL))

        val enemies = listOf(
            Enemy(1, 700f, 400f, 40f, 40f, EnemyType.SPITTER, vx = 0f, minX = 600f, maxX = 800f),
            Enemy(2, 1400f, 350f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 3f, minX = 1200f, maxX = 1600f)
        )
        val hazards = listOf(Hazard(1, 1000f, 200f, 40f, 40f, HazardType.FALLING_ROCK))
        return LevelData(
            levelNumber = 11,
            nameEn = "Hazardous Factory",
            nameFa = "کارخانه پرخطر",
            difficultyEn = "Hard",
            difficultyFa = "سخت",
            theme = WorldTheme.INDUSTRIAL,
            worldWidth = 3300f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1400f, 280f, CollectibleType.SHIELD)),
            hazards = hazards,
            checkpoints = listOf(Checkpoint(1, 1400f, 280f)),
            finishPoint = FinishPoint(3100f, 420f)
        )
    }

    private fun createLevel12(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 400f, 100f, PlatformType.NORMAL),
            Platform(2, 500f, 450f, 200f, 30f, PlatformType.LAVA),
            Platform(3, 800f, 400f, 300f, 30f, PlatformType.NORMAL),
            Platform(4, 1200f, 500f, 700f, 100f, PlatformType.NORMAL),
            Platform(5, 2000f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 900f, 340f, 50f, 50f, EnemyType.IRON_CRUSHER, vx = 2f, health = 3, maxHealth = 3, minX = 800f, maxX = 1100f),
            Enemy(2, 1400f, 450f, 40f, 40f, EnemyType.SPITTER, vx = 0f, minX = 1300f, maxX = 1700f)
        )
        val hazards = listOf(Hazard(1, 500f, 650f, 600f, 80f, HazardType.LAVA_POOL))
        return LevelData(
            levelNumber = 12,
            nameEn = "Magma Abyss",
            nameFa = "مغاک ماگما",
            difficultyEn = "Very Hard",
            difficultyFa = "بسیار سخت",
            theme = WorldTheme.LAVA,
            worldWidth = 2800f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 900f, 280f, CollectibleType.FREEZE)),
            hazards = hazards,
            checkpoints = listOf(Checkpoint(1, 1250f, 430f)),
            finishPoint = FinishPoint(2650f, 420f)
        )
    }

    private fun createLevel13(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 350f, 100f, PlatformType.NORMAL),
            Platform(2, 450f, 450f, 150f, 30f, PlatformType.MOVING_VERT, minBound = 200f, maxBound = 500f, speed = 4f),
            Platform(3, 700f, 300f, 150f, 30f, PlatformType.NORMAL),
            Platform(4, 950f, 450f, 150f, 30f, PlatformType.MOVING_VERT, minBound = 200f, maxBound = 500f, speed = 4f),
            Platform(5, 1200f, 500f, 900f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 750f, 250f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 3.5f, minX = 650f, maxX = 900f),
            Enemy(2, 1400f, 450f, 40f, 40f, EnemyType.SPEEDY_BAT, vx = 6f, minX = 1200f, maxX = 1900f)
        )
        val hazards = listOf(
            Hazard(1, 800f, 200f, 20f, 250f, HazardType.LASER_BEAM)
        )
        return LevelData(
            levelNumber = 13,
            nameEn = "Shadow Laser Corridor",
            nameFa = "راهروی لیزر سایه‌ها",
            difficultyEn = "Very Hard",
            difficultyFa = "بسیار سخت",
            theme = WorldTheme.DARK,
            worldWidth = 2100f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 700f, 230f, CollectibleType.SHIELD)),
            hazards = hazards,
            checkpoints = listOf(Checkpoint(1, 1250f, 430f)),
            finishPoint = FinishPoint(1950f, 420f)
        )
    }

    private fun createLevel14(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 300f, 100f, PlatformType.NORMAL),
            Platform(2, 400f, 480f, 160f, 30f, PlatformType.MOVING_HORIZ, minBound = 350f, maxBound = 750f, speed = 4f),
            Platform(3, 850f, 400f, 160f, 30f, PlatformType.BOUNCY),
            Platform(4, 1100f, 300f, 160f, 30f, PlatformType.MOVING_VERT, minBound = 150f, maxBound = 450f, speed = 3.5f),
            Platform(5, 1350f, 500f, 800f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 1500f, 450f, 40f, 40f, EnemyType.BOUNCY_HOPPER, vx = 3.5f, minX = 1350f, maxX = 1850f)
        )
        return LevelData(
            levelNumber = 14,
            nameEn = "Clockwork Precision",
            nameFa = "دقت ساعت‌شماری",
            difficultyEn = "Very Hard",
            difficultyFa = "بسیار سخت",
            theme = WorldTheme.MECHANICAL,
            worldWidth = 2200f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 850f, 330f, CollectibleType.GEM)),
            hazards = listOf(Hazard(1, 400f, 600f, 800f, 50f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1350f, 430f)),
            finishPoint = FinishPoint(2050f, 420f)
        )
    }

    private fun createLevel15(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 400f, 100f, PlatformType.NORMAL),
            Platform(2, 500f, 500f, 1200f, 100f, PlatformType.NORMAL),
            Platform(3, 1800f, 500f, 500f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 1000f, 400f, 90f, 90f, EnemyType.TITAN_BOSS, vx = 2f, health = 10, maxHealth = 10, minX = 600f, maxX = 1600f)
        )
        return LevelData(
            levelNumber = 15,
            nameEn = "Titan Boss Arena I",
            nameFa = "میدان غول تیتان ۱",
            difficultyEn = "Extreme",
            difficultyFa = "فوق‌العاده سخت",
            theme = WorldTheme.DARK,
            worldWidth = 2300f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 600f, 430f, CollectibleType.SHIELD)),
            hazards = emptyList(),
            checkpoints = listOf(Checkpoint(1, 450f, 430f)),
            finishPoint = FinishPoint(2100f, 420f)
        )
    }

    private fun createLevel16(): LevelData {
        val platforms = (0..5).map {
            Platform(it, 300f + it * 320f, 480f - (it % 2) * 80f, 160f, 30f, PlatformType.LAVA)
        } + listOf(Platform(99, 0f, 500f, 250f, 100f, PlatformType.NORMAL), Platform(100, 2300f, 500f, 600f, 100f, PlatformType.NORMAL))

        val enemies = (0..3).map {
            Enemy(it, 400f + it * 350f, 350f, 40f, 40f, EnemyType.SPITTER, vx = 0f, minX = 300f + it * 350f, maxX = 500f + it * 350f)
        }
        return LevelData(
            levelNumber = 16,
            nameEn = "Infernal Lava Run",
            nameFa = "دویدن بر دوزخ گدازه",
            difficultyEn = "Extreme",
            difficultyFa = "فوق‌العاده سخت",
            theme = WorldTheme.LAVA,
            worldWidth = 2900f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1000f, 300f, CollectibleType.FREEZE)),
            hazards = listOf(Hazard(1, 200f, 650f, 2100f, 100f, HazardType.LAVA_POOL)),
            checkpoints = listOf(Checkpoint(1, 1200f, 350f)),
            finishPoint = FinishPoint(2700f, 420f)
        )
    }

    private fun createLevel17(): LevelData {
        val platforms = (0..7).map {
            Platform(it, 300f + it * 280f, 450f - (it % 3) * 70f, 120f, 30f, if (it % 2 == 0) PlatformType.CRUMBLING else PlatformType.ICE)
        } + listOf(Platform(99, 0f, 500f, 250f, 100f, PlatformType.NORMAL), Platform(100, 2600f, 500f, 500f, 100f, PlatformType.NORMAL))

        val enemies = listOf(
            Enemy(1, 800f, 250f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 4f, minX = 500f, maxX = 1200f),
            Enemy(2, 1600f, 250f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 4f, minX = 1300f, maxX = 2000f)
        )
        return LevelData(
            levelNumber = 17,
            nameEn = "Precision Ice Leap",
            nameFa = "پرش‌های دقیق روی یخ",
            difficultyEn = "Extremely Difficult",
            difficultyFa = "بسیار بسیار سخت",
            theme = WorldTheme.SNOW,
            worldWidth = 3100f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1400f, 250f, CollectibleType.JUMP_BOOST)),
            hazards = listOf(Hazard(1, 200f, 650f, 2400f, 100f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1300f, 330f)),
            finishPoint = FinishPoint(2900f, 420f)
        )
    }

    private fun createLevel18(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 300f, 100f, PlatformType.NORMAL),
            Platform(2, 400f, 450f, 180f, 30f, PlatformType.NORMAL),
            Platform(3, 700f, 400f, 180f, 30f, PlatformType.NORMAL),
            Platform(4, 1000f, 350f, 180f, 30f, PlatformType.NORMAL),
            Platform(5, 1300f, 500f, 900f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 750f, 340f, 50f, 50f, EnemyType.IRON_CRUSHER, vx = 2.5f, health = 4, maxHealth = 4, minX = 700f, maxX = 900f),
            Enemy(2, 1500f, 450f, 40f, 40f, EnemyType.SPITTER, vx = 0f, minX = 1300f, maxX = 1800f)
        )
        val hazards = listOf(
            Hazard(1, 500f, 200f, 20f, 220f, HazardType.LASER_BEAM),
            Hazard(2, 1100f, 150f, 20f, 220f, HazardType.LASER_BEAM)
        )
        return LevelData(
            levelNumber = 18,
            nameEn = "Iron Citadel Siege",
            nameFa = "محاصره دژ آهنین",
            difficultyEn = "Extremely Difficult",
            difficultyFa = "بسیار بسیار سخت",
            theme = WorldTheme.INDUSTRIAL,
            worldWidth = 2200f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 700f, 280f, CollectibleType.SHIELD)),
            hazards = hazards,
            checkpoints = listOf(Checkpoint(1, 1300f, 430f)),
            finishPoint = FinishPoint(2050f, 420f)
        )
    }

    private fun createLevel19(): LevelData {
        val platforms = (0..8).map {
            Platform(it, 250f + it * 240f, 480f - (it % 2) * 90f, 110f, 30f, PlatformType.CRUMBLING)
        } + listOf(Platform(99, 0f, 500f, 200f, 100f, PlatformType.NORMAL), Platform(100, 2400f, 500f, 500f, 100f, PlatformType.NORMAL))

        val enemies = (0..2).map {
            Enemy(it, 500f + it * 500f, 200f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 4.5f, minX = 300f + it * 500f, maxX = 800f + it * 500f)
        }
        return LevelData(
            levelNumber = 19,
            nameEn = "Brutal Spike Gauntlet",
            nameFa = "تونل بی‌رحمانه تیغ‌ها",
            difficultyEn = "Brutal",
            difficultyFa = "بی‌رحمانه",
            theme = WorldTheme.DARK,
            worldWidth = 2900f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1200f, 250f, CollectibleType.SPEED_BOOST)),
            hazards = listOf(Hazard(1, 200f, 650f, 2200f, 100f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1200f, 350f)),
            finishPoint = FinishPoint(2700f, 420f)
        )
    }

    private fun createLevel20(): LevelData {
        val platforms = listOf(
            Platform(1, 0f, 500f, 300f, 100f, PlatformType.NORMAL),
            Platform(2, 400f, 500f, 1500f, 100f, PlatformType.NORMAL),
            Platform(3, 2000f, 500f, 500f, 100f, PlatformType.NORMAL)
        )
        val enemies = listOf(
            Enemy(1, 1200f, 380f, 110f, 110f, EnemyType.TITAN_BOSS, vx = 3f, health = 15, maxHealth = 15, minX = 500f, maxX = 1800f),
            Enemy(2, 600f, 450f, 40f, 40f, EnemyType.SPITTER, vx = 0f, minX = 500f, maxX = 700f),
            Enemy(3, 1700f, 450f, 40f, 40f, EnemyType.SPITTER, vx = 0f, minX = 1600f, maxX = 1800f)
        )
        return LevelData(
            levelNumber = 20,
            nameEn = "Titan Boss Arena II",
            nameFa = "میدان غول تیتان ۲",
            difficultyEn = "Brutal",
            difficultyFa = "بی‌رحمانه",
            theme = WorldTheme.DARK,
            worldWidth = 2500f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 450f, 430f, CollectibleType.SHIELD)),
            hazards = emptyList(),
            checkpoints = listOf(Checkpoint(1, 350f, 430f)),
            finishPoint = FinishPoint(2300f, 420f)
        )
    }

    private fun createLevel21(): LevelData {
        val platforms = (0..10).map {
            Platform(it, 250f + it * 220f, 460f - (it % 4) * 60f, 90f, 25f, PlatformType.NORMAL)
        } + listOf(Platform(99, 0f, 500f, 200f, 100f, PlatformType.NORMAL), Platform(100, 2600f, 500f, 500f, 100f, PlatformType.NORMAL))

        val enemies = (0..4).map {
            Enemy(it, 400f + it * 400f, 180f, 35f, 35f, EnemyType.SPEEDY_BAT, vx = 7f, minX = 250f + it * 400f, maxX = 600f + it * 400f)
        }
        return LevelData(
            levelNumber = 21,
            nameEn = "Micro Platform Frenzy",
            nameFa = "جنون سکوهای میکروسکوپی",
            difficultyEn = "Nearly Impossible",
            difficultyFa = "تقریباً غیرممکن",
            theme = WorldTheme.SKY,
            worldWidth = 3100f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1300f, 200f, CollectibleType.GEM)),
            hazards = listOf(Hazard(1, 200f, 650f, 2400f, 100f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1350f, 300f)),
            finishPoint = FinishPoint(2850f, 420f)
        )
    }

    private fun createLevel22(): LevelData {
        val platforms = (0..12).map {
            val type = when (it % 3) {
                0 -> PlatformType.CRUMBLING
                1 -> PlatformType.BOUNCY
                else -> PlatformType.ICE
            }
            Platform(it, 250f + it * 200f, 480f - (it % 3) * 80f, 85f, 25f, type)
        } + listOf(Platform(99, 0f, 500f, 200f, 100f, PlatformType.NORMAL), Platform(100, 2800f, 500f, 500f, 100f, PlatformType.NORMAL))

        val enemies = (0..3).map {
            Enemy(it, 600f + it * 500f, 300f, 40f, 40f, EnemyType.BOUNCY_HOPPER, vx = 4f, minX = 400f + it * 500f, maxX = 800f + it * 500f)
        }
        return LevelData(
            levelNumber = 22,
            nameEn = "Pixel Precision Void",
            nameFa = "خلأ دقت پیکسلی",
            difficultyEn = "Precision Platforming",
            difficultyFa = "پلتفرمینگ میلی‌متری",
            theme = WorldTheme.MECHANICAL,
            worldWidth = 3300f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1400f, 200f, CollectibleType.FREEZE)),
            hazards = listOf(Hazard(1, 200f, 650f, 2600f, 100f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1450f, 280f)),
            finishPoint = FinishPoint(3050f, 420f)
        )
    }

    private fun createLevel23(): LevelData {
        val platforms = (0..14).map {
            Platform(it, 250f + it * 210f, 450f - (it % 5) * 60f, 80f, 25f, PlatformType.LAVA)
        } + listOf(Platform(99, 0f, 500f, 200f, 100f, PlatformType.NORMAL), Platform(100, 3300f, 500f, 500f, 100f, PlatformType.NORMAL))

        val enemies = (0..5).map {
            Enemy(it, 500f + it * 450f, 250f, 40f, 40f, EnemyType.STALKER_CHASER, vx = 5f, minX = 300f + it * 450f, maxX = 700f + it * 450f)
        }
        return LevelData(
            levelNumber = 23,
            nameEn = "Insanity Magma Storm",
            nameFa = "طوفان جنون‌آمیز ماگما",
            difficultyEn = "Insanely Difficult",
            difficultyFa = "جنون‌آمیز",
            theme = WorldTheme.LAVA,
            worldWidth = 3800f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1600f, 200f, CollectibleType.SHIELD)),
            hazards = listOf(Hazard(1, 200f, 600f, 3100f, 150f, HazardType.LAVA_POOL)),
            checkpoints = listOf(Checkpoint(1, 1700f, 280f)),
            finishPoint = FinishPoint(3550f, 420f)
        )
    }

    private fun createLevel24(): LevelData {
        val platforms = (0..15).map {
            Platform(it, 250f + it * 200f, 460f - (it % 4) * 70f, 75f, 25f, PlatformType.CRUMBLING)
        } + listOf(Platform(99, 0f, 500f, 200f, 100f, PlatformType.NORMAL), Platform(100, 3400f, 500f, 500f, 100f, PlatformType.NORMAL))

        val enemies = (0..6).map {
            val type = if (it % 2 == 0) EnemyType.SPITTER else EnemyType.IRON_CRUSHER
            Enemy(it, 400f + it * 400f, 300f, 40f, 40f, type, vx = 3f, minX = 250f + it * 400f, maxX = 550f + it * 400f)
        }
        return LevelData(
            levelNumber = 24,
            nameEn = "Apex Nightmare",
            nameFa = "کابوس نهایی",
            difficultyEn = "Almost Impossible",
            difficultyFa = "تقریباً غیرممکن نهایی",
            theme = WorldTheme.DARK,
            worldWidth = 3900f,
            platforms = platforms,
            enemies = enemies,
            collectibles = listOf(Collectible(1, 1700f, 200f, CollectibleType.SHIELD)),
            hazards = listOf(Hazard(1, 200f, 650f, 3200f, 100f, HazardType.SPIKES)),
            checkpoints = listOf(Checkpoint(1, 1800f, 280f)),
            finishPoint = FinishPoint(3650f, 420f)
        )
    }

    private fun createLevel25Impossible(): LevelData {
        // Level 25: Intentionally designed as an endless / repeating challenge!
        // Generates repeating platform sections over a large world.
        val platforms = mutableListOf(
            Platform(0, 0f, 500f, 400f, 100f, PlatformType.NORMAL)
        )
        val enemies = mutableListOf<Enemy>()
        val hazards = mutableListOf<Hazard>()
        val collectibles = mutableListOf<Collectible>()

        val totalSections = 50
        for (i in 1..totalSections) {
            val baseX = i * 350f
            val pType = when (i % 6) {
                0 -> PlatformType.NORMAL
                1 -> PlatformType.BOUNCY
                2 -> PlatformType.MOVING_HORIZ
                3 -> PlatformType.CRUMBLING
                4 -> PlatformType.ICE
                else -> PlatformType.LAVA
            }
            platforms.add(
                Platform(
                    id = i,
                    x = baseX,
                    y = 480f - (i % 3) * 70f,
                    width = 120f,
                    height = 30f,
                    type = pType,
                    minBound = baseX - 50f,
                    maxBound = baseX + 100f,
                    speed = 3f
                )
            )

            if (i % 2 == 0) {
                val eType = EnemyType.entries[i % EnemyType.entries.size]
                enemies.add(
                    Enemy(
                        id = i,
                        x = baseX + 20f,
                        y = 350f,
                        width = 45f,
                        height = 45f,
                        type = eType,
                        vx = 3f,
                        minX = baseX - 100f,
                        maxX = baseX + 150f
                    )
                )
            }

            if (i % 3 == 0) {
                collectibles.add(
                    Collectible(i, baseX + 40f, 300f, CollectibleType.COIN)
                )
            }
        }

        hazards.add(Hazard(1, 200f, 680f, 20000f, 100f, HazardType.SPIKES))

        return LevelData(
            levelNumber = 25,
            nameEn = "THE IMPOSSIBLE LOOP",
            nameFa = "حلقه غیرممکن (بی‌نهایت)",
            difficultyEn = "IMPOSSIBLE / ENDLESS",
            difficultyFa = "غیرممکن / بی‌نهایت",
            theme = WorldTheme.IMPOSSIBLE,
            worldWidth = 20000f,
            playerStartX = 100f,
            playerStartY = 400f,
            platforms = platforms,
            enemies = enemies,
            collectibles = collectibles,
            hazards = hazards,
            checkpoints = listOf(
                Checkpoint(1, 1500f, 350f),
                Checkpoint(2, 3500f, 350f),
                Checkpoint(3, 5500f, 350f),
                Checkpoint(4, 7500f, 350f)
            ),
            finishPoint = FinishPoint(19800f, 420f), // Virtually unreachable / endlessly loops
            isImpossibleEndless = true
        )
    }
}
