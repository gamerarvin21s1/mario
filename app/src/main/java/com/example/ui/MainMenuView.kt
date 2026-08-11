package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

@Composable
fun MainMenuView(
    language: AppLanguage,
    onPlayClicked: () -> Unit,
    onLevelsClicked: () -> Unit,
    onMultiplayerClicked: () -> Unit,
    onSkinsClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onCreditsClicked: () -> Unit,
    onExitClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1B4B),
                        Color(0xFF311B92),
                        Color(0xFF4A148C)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Title Banner
            Text(
                text = Strings.get("app_title", language),
                color = Color(0xFFFFD700),
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Buttons Card Grid
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
                modifier = Modifier.width(420.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MenuGridButton(
                            text = Strings.get("play", language),
                            color = Color(0xFF00E676),
                            modifier = Modifier.weight(1f),
                            onClick = onPlayClicked
                        )
                        MenuGridButton(
                            text = Strings.get("levels", language),
                            color = Color(0xFF29B6F6),
                            modifier = Modifier.weight(1f),
                            onClick = onLevelsClicked
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MenuGridButton(
                            text = Strings.get("multiplayer", language),
                            color = Color(0xFFFFD600),
                            modifier = Modifier.weight(1f),
                            onClick = onMultiplayerClicked
                        )
                        MenuGridButton(
                            text = Strings.get("skins", language),
                            color = Color(0xFFFF4081),
                            modifier = Modifier.weight(1f),
                            onClick = onSkinsClicked
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MenuGridButton(
                            text = Strings.get("settings", language),
                            color = Color(0xFFAB47BC),
                            modifier = Modifier.weight(1f),
                            onClick = onSettingsClicked
                        )
                        MenuGridButton(
                            text = Strings.get("credits", language),
                            color = Color(0xFF8D6E63),
                            modifier = Modifier.weight(1f),
                            onClick = onCreditsClicked
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    MenuGridButton(
                        text = Strings.get("exit", language),
                        color = Color(0xFFFF1744),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onExitClicked
                    )
                }
            }
        }
    }
}

@Composable
fun MenuGridButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(48.dp)
    ) {
        Text(
            text = text,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
