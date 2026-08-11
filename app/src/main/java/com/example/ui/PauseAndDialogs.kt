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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PauseDialog(
    language: AppLanguage,
    onResume: () -> Unit,
    onRestartCheckpoint: () -> Unit,
    onRestartLevel: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2C)),
            modifier = Modifier
                .width(360.dp)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = Strings.get("resume", language),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                MenuButton(
                    text = Strings.get("resume", language),
                    color = Color(0xFF00E676),
                    onClick = onResume
                )

                Spacer(modifier = Modifier.height(10.dp))

                MenuButton(
                    text = Strings.get("restart_checkpoint", language),
                    color = Color(0xFF29B6F6),
                    onClick = onRestartCheckpoint
                )

                Spacer(modifier = Modifier.height(10.dp))

                MenuButton(
                    text = Strings.get("restart_level", language),
                    color = Color(0xFFFFB300),
                    onClick = onRestartLevel
                )

                Spacer(modifier = Modifier.height(10.dp))

                MenuButton(
                    text = Strings.get("exit_to_menu", language),
                    color = Color(0xFFFF1744),
                    onClick = onExit
                )
            }
        }
    }
}

@Composable
fun GameOverDialog(
    language: AppLanguage,
    onRestartCheckpoint: () -> Unit,
    onRestartLevel: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1010)),
            modifier = Modifier
                .width(360.dp)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = Strings.get("defeated", language),
                    color = Color(0xFFFF1744),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                MenuButton(
                    text = Strings.get("restart_checkpoint", language),
                    color = Color(0xFF29B6F6),
                    onClick = onRestartCheckpoint
                )

                Spacer(modifier = Modifier.height(10.dp))

                MenuButton(
                    text = Strings.get("restart_level", language),
                    color = Color(0xFFFFB300),
                    onClick = onRestartLevel
                )

                Spacer(modifier = Modifier.height(10.dp))

                MenuButton(
                    text = Strings.get("exit_to_menu", language),
                    color = Color(0xFFFF1744),
                    onClick = onExit
                )
            }
        }
    }
}

@Composable
fun VictoryDialog(
    language: AppLanguage,
    onNextLevel: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2C1A)),
            modifier = Modifier
                .width(360.dp)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = Strings.get("victory", language),
                    color = Color(0xFF00E676),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                MenuButton(
                    text = Strings.get("next_level", language),
                    color = Color(0xFF00E676),
                    onClick = onNextLevel
                )

                Spacer(modifier = Modifier.height(10.dp))

                MenuButton(
                    text = Strings.get("exit_to_menu", language),
                    color = Color(0xFFFF1744),
                    onClick = onExit
                )
            }
        }
    }
}

@Composable
fun MenuButton(
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(
            text = text,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}
