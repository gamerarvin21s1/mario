package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.network.LocalRoomInfo
import com.example.network.MultiplayerManager

@Composable
fun MultiplayerView(
    multiplayerManager: MultiplayerManager,
    language: AppLanguage,
    onStartMultiplayerGame: (Int, Boolean) -> Unit,
    onBackClicked: () -> Unit
) {
    var isHostTab by remember { mutableStateOf(true) }

    var roomName by remember { mutableStateOf("Hero Room") }
    var maxPlayers by remember { mutableIntStateOf(4) }
    var pvpEnabled by remember { mutableStateOf(true) }
    var selectedLevel by remember { mutableIntStateOf(1) }

    val discoveredRooms = remember { mutableStateListOf<LocalRoomInfo>() }

    LaunchedEffect(isHostTab) {
        if (!isHostTab) {
            multiplayerManager.startSearchingHosts { rooms ->
                discoveredRooms.clear()
                discoveredRooms.addAll(rooms)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1B5E20), Color(0xFF004D40), Color(0xFF002171))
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
                    text = Strings.get("multiplayer", language),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tabs Host / Join
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { isHostTab = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isHostTab) Color(0xFF00E676) else Color.White.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = Strings.get("host_game", language),
                        color = if (isHostTab) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { isHostTab = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isHostTab) Color(0xFF00E676) else Color.White.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = Strings.get("join_game", language),
                        color = if (!isHostTab) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isHostTab) {
                // Host Settings Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = roomName,
                            onValueChange = { roomName = it },
                            label = { Text(Strings.get("room_name", language), color = Color.LightGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00E676)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${Strings.get("max_players", language)}: $maxPlayers",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(2, 3, 4).forEach { count ->
                                    Button(
                                        onClick = { maxPlayers = count },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (maxPlayers == count) Color(0xFF29B6F6) else Color.DarkGray
                                        ),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Text("$count", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = Strings.get("pvp_mode", language),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Switch(
                                checked = pvpEnabled,
                                onCheckedChange = { pvpEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E676))
                            )
                        }

                        Button(
                            onClick = { onStartMultiplayerGame(selectedLevel, pvpEnabled) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = Strings.get("start_game", language),
                                color = Color.Black,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            } else {
                // Join Rooms Search Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = Strings.get("searching_hosts", language),
                                color = Color.LightGray,
                                fontSize = 13.sp
                            )

                            IconButton(
                                onClick = {
                                    multiplayerManager.startSearchingHosts { rooms ->
                                        discoveredRooms.clear()
                                        discoveredRooms.addAll(rooms)
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (discoveredRooms.isEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = Strings.get("no_rooms_found", language),
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(discoveredRooms) { room ->
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D47A1)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onStartMultiplayerGame(room.levelNumber, room.pvpEnabled)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = room.roomName,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                                Text(
                                                    text = "${room.hostIp} | Level ${room.levelNumber} | PVP: ${if (room.pvpEnabled) "ON" else "OFF"}",
                                                    color = Color.LightGray,
                                                    fontSize = 12.sp
                                                )
                                            }

                                            Button(
                                                onClick = {
                                                    onStartMultiplayerGame(room.levelNumber, room.pvpEnabled)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                                            ) {
                                                Text(
                                                    text = Strings.get("join_game", language),
                                                    color = Color.Black,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
