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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ControlSize
import com.example.data.SaveManager

@Composable
fun SettingsView(
    saveManager: SaveManager,
    language: AppLanguage,
    onLanguageChanged: (AppLanguage) -> Unit,
    onBackClicked: () -> Unit
) {
    var soundEnabled by remember { mutableStateOf(saveManager.isSoundEnabled()) }
    var musicEnabled by remember { mutableStateOf(saveManager.isMusicEnabled()) }
    var vibrationEnabled by remember { mutableStateOf(saveManager.isVibrationEnabled()) }
    var pvpEnabled by remember { mutableStateOf(saveManager.isPvpEnabled()) }
    var controlSize by remember { mutableStateOf(saveManager.getControlSize()) }
    var currentLang by remember { mutableStateOf(language) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF4A148C), Color(0xFF1A237E), Color(0xFF0D47A1))
                )
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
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

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = Strings.get("settings", language),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sound Effects
                    SettingRowSwitch(
                        label = Strings.get("sound_effects", currentLang),
                        checked = soundEnabled,
                        onCheckedChange = {
                            soundEnabled = it
                            saveManager.setSoundEnabled(it)
                        }
                    )

                    // Music
                    SettingRowSwitch(
                        label = Strings.get("music", currentLang),
                        checked = musicEnabled,
                        onCheckedChange = {
                            musicEnabled = it
                            saveManager.setMusicEnabled(it)
                        }
                    )

                    // Vibration
                    SettingRowSwitch(
                        label = Strings.get("vibration", currentLang),
                        checked = vibrationEnabled,
                        onCheckedChange = {
                            vibrationEnabled = it
                            saveManager.setVibrationEnabled(it)
                        }
                    )

                    // PVP Mode
                    SettingRowSwitch(
                        label = Strings.get("pvp_mode", currentLang),
                        checked = pvpEnabled,
                        onCheckedChange = {
                            pvpEnabled = it
                            saveManager.setPvpEnabled(it)
                        }
                    )

                    // Control Size Selector
                    Column {
                        Text(
                            text = Strings.get("control_size", currentLang),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ControlSize.entries.forEach { size ->
                                val isSelected = size == controlSize
                                Button(
                                    onClick = {
                                        controlSize = size
                                        saveManager.setControlSize(size)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) Color(0xFF00E676) else Color.DarkGray
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = Strings.get(size.name.lowercase(), currentLang),
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Language Selector
                    Column {
                        Text(
                            text = Strings.get("language", currentLang),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    currentLang = AppLanguage.ENGLISH
                                    saveManager.setLanguage(AppLanguage.ENGLISH)
                                    onLanguageChanged(AppLanguage.ENGLISH)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currentLang == AppLanguage.ENGLISH) Color(0xFF29B6F6) else Color.DarkGray
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("English", color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    currentLang = AppLanguage.PERSIAN
                                    saveManager.setLanguage(AppLanguage.PERSIAN)
                                    onLanguageChanged(AppLanguage.PERSIAN)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currentLang == AppLanguage.PERSIAN) Color(0xFF29B6F6) else Color.DarkGray
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("فارسی (Persian)", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingRowSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E676))
        )
    }
}
