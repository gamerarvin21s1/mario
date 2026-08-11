package com.example.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomHeadManager
import com.example.data.SaveManager
import com.example.model.HeroColor

@Composable
fun SkinsView(
    saveManager: SaveManager,
    customHeadManager: CustomHeadManager,
    language: AppLanguage,
    onBackClicked: () -> Unit
) {
    var selectedColor by remember { mutableStateOf(saveManager.getHeroColor()) }
    var customHeadBmp by remember { mutableStateOf<Bitmap?>(customHeadManager.loadCustomHead()) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val bmp = customHeadManager.processAndSaveImage(uri)
            if (bmp != null) {
                customHeadBmp = bmp
                saveManager.saveCustomHeadPath("custom_head.png")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF311B92), Color(0xFF006064), Color(0xFF004D40))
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
                    text = Strings.get("skins", language),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Character Preview Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(280.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = selectedColor.displayName.uppercase(),
                            color = Color(selectedColor.bodyColorHex),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Live Hero Canvas Preview
                        Canvas(modifier = Modifier.size(120.dp, 140.dp)) {
                            drawHeroPreview(selectedColor, customHeadBmp)
                        }
                    }
                }

                // Controls & Options Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(280.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = Strings.get("character_color", language),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Color Palette List
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(HeroColor.entries) { color ->
                                val isSelected = color == selectedColor
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(color.bodyColorHex))
                                        .border(
                                            width = if (isSelected) 3.dp else 0.dp,
                                            color = if (isSelected) Color.White else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            selectedColor = color
                                            saveManager.saveHeroColor(color)
                                        }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = Strings.get("custom_head", language),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = Strings.get("custom_head_desc", language),
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { imagePickerLauncher.launch("image/*") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = Strings.get("choose_image", language),
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = {
                                    customHeadManager.removeCustomHead()
                                    saveManager.saveCustomHeadPath(null)
                                    customHeadBmp = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = Strings.get("remove_head", language),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHeroPreview(
    color: HeroColor,
    customHeadBmp: Bitmap?
) {
    val width = 100f
    val height = 120f
    val px = (size.width - width) / 2
    val py = (size.height - height) / 2

    // Body
    drawRoundRect(
        color = Color(color.bodyColorHex),
        topLeft = Offset(px + 15f, py + 45f),
        size = Size(width - 30f, height - 50f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
    )

    // Head
    val headRadius = 30f
    val headCenterX = px + width / 2
    val headCenterY = py + 35f

    if (customHeadBmp != null) {
        drawContext.canvas.nativeCanvas.drawBitmap(
            customHeadBmp,
            null,
            android.graphics.Rect(
                (headCenterX - headRadius * 1.1f).toInt(),
                (headCenterY - headRadius * 1.1f).toInt(),
                (headCenterX + headRadius * 1.1f).toInt(),
                (headCenterY + headRadius * 1.1f).toInt()
            ),
            android.graphics.Paint()
        )
    } else {
        drawCircle(
            color = Color(0xFFFFD180),
            radius = headRadius,
            center = Offset(headCenterX, headCenterY)
        )
        drawCircle(color = Color.Black, radius = 4f, center = Offset(headCenterX - 8f, headCenterY - 4f))
        drawCircle(color = Color.Black, radius = 4f, center = Offset(headCenterX + 8f, headCenterY - 4f))
    }

    // Helmet
    val capPath = Path().apply {
        moveTo(headCenterX - headRadius - 4f, headCenterY - 6f)
        quadraticTo(headCenterX, headCenterY - headRadius - 16f, headCenterX + headRadius + 4f, headCenterY - 6f)
        close()
    }
    drawPath(capPath, color = Color(color.hatColorHex))
}
