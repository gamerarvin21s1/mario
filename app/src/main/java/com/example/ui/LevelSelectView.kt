package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SaveManager
import com.example.model.LevelGenerator

@Composable
fun LevelSelectView(
    saveManager: SaveManager,
    language: AppLanguage,
    onLevelSelected: (Int) -> Unit,
    onBackClicked: () -> Unit
) {
    val maxUnlocked = saveManager.getUnlockedLevel()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D47A1), Color(0xFF1A237E), Color(0xFF000000))
                )
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClicked,
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.padding(8.dp))

                Text(
                    text = Strings.get("select_level", language),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid of 25 Levels
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(25) { index ->
                    val levelNum = index + 1
                    val isUnlocked = levelNum <= maxUnlocked
                    val isCompleted = saveManager.isLevelCompleted(levelNum)
                    val sampleLevel = LevelGenerator.generateLevel(levelNum)

                    LevelCardItem(
                        levelNum = levelNum,
                        name = if (language == AppLanguage.PERSIAN) sampleLevel.nameFa else sampleLevel.nameEn,
                        difficulty = if (language == AppLanguage.PERSIAN) sampleLevel.difficultyFa else sampleLevel.difficultyEn,
                        isUnlocked = isUnlocked,
                        isCompleted = isCompleted,
                        isImpossible = sampleLevel.isImpossibleEndless,
                        onClick = {
                            if (isUnlocked) {
                                onLevelSelected(levelNum)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LevelCardItem(
    levelNum: Int,
    name: String,
    difficulty: String,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isImpossible: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        isImpossible -> Color(0xFFD500F9)
        !isUnlocked -> Color(0xFF37474F)
        isCompleted -> Color(0xFF00C853)
        else -> Color(0xFF0288D1)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier
            .height(110.dp)
            .clickable(enabled = isUnlocked, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$levelNum",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.LightGray,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (isCompleted) {
                    Text(text = "⭐", fontSize = 14.sp)
                }
            }

            Text(
                text = name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.4f)
            ) {
                Text(
                    text = if (isImpossible) "IMPOSSIBLE" else difficulty,
                    color = if (isImpossible) Color(0xFFFFD700) else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
