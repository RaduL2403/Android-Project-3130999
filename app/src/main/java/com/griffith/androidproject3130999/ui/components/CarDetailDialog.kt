// Radu Lupu 3130999
package com.griffith.androidproject3130999.ui.components

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.griffith.androidproject3130999.data.AppRepository
import com.griffith.androidproject3130999.data.CarSpot
import com.griffith.androidproject3130999.data.Screen

// Modal detail popup dialog displaying full car spot metadata and editable specs
@Composable
fun CarDetailDialog(
    spot: CarSpot,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    // Toggle between View Mode (default) and Edit Mode
    var isEditing by remember(spot) { mutableStateOf(false) }

    // Local editable fields
    var engine by remember(spot) { mutableStateOf(spot.engineType) }
    var body by remember(spot) { mutableStateOf(spot.bodyType) }
    var horsepower by remember(spot) { mutableStateOf(spot.horsepower) }
    var note by remember(spot) { mutableStateOf(spot.note) }

    // Clear focus on launch
    LaunchedEffect(spot.id) {
        focusManager.clearFocus()
    }

    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp)),
            color = Color(0xFF0F172A)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header row with close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RarityBadge(rarity = spot.rarity)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .clickable { onDismiss() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = "✕", fontSize = 16.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val detailBitmap = remember(spot.imageUri){
                    if (!spot.imageUri.isNullOrEmpty() ){
                        try {
                            val uri = Uri.parse(spot.imageUri)
                            val stream = context.contentResolver.openInputStream(uri)
                            val bm = BitmapFactory.decodeStream(stream)
                            stream?.close()
                            bm?.asImageBitmap()
                        } catch (_: Exception) {null }

                    } else null

                }

                // Car Image Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    if(detailBitmap != null){
                        Image(
                            bitmap = detailBitmap,
                            contentDescription = spot.model,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if (spot.imageResId != null) {
                        Image(
                            painter = painterResource(id = spot.imageResId),
                            contentDescription = spot.model,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else{
                        Column(horizontalAlignment = Alignment.CenterHorizontally){
                            Text(text = "🏎️", fontSize = 60.sp)
                            Text(
                                text = "${spot.brand} ${spot.model}",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )

                        }

                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title & Model
                Text(
                    text = spot.brand.uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF00E676)
                )
                Text(
                    text = "${spot.model} ${spot.trim}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location & Weather metadata
                Text(
                    text = "📍 ${spot.location} · ${spot.timestamp}",
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = "🌤️ Weather: ${spot.weatherDescription}",
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = "👤 Spotted by: ${spot.spotterName}",
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(16.dp))

                //Specifications header
                val isLoggedIn = AppRepository.isLoggedIn

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPECIFICATIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )

                    if(isLoggedIn) {
                        Text(
                            text = if (isEditing) "Done" else "✏️ Edit",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676),
                            modifier = Modifier.clickable {isEditing = !isEditing}

                        )
                    } else{
                        Text(
                            text = "🔒 Sign in to edit",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)

                        )

                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!isEditing) {
                    // Clean Read-Only Spec Display (No Keyboard Auto-Pop)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1E293B))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Engine", fontSize = 12.sp, color = Color(0xFF94A3B8))
                            Text(engine, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Body", fontSize = 12.sp, color = Color(0xFF94A3B8))
                            Text(body, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Power", fontSize = 12.sp, color = Color(0xFF94A3B8))
                            Text(horsepower, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Spotter Note:", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        Text(note, fontSize = 12.sp, color = Color(0xFFCBD5E1))
                    }
                } else {
                    // Editable Text Fields (Appears ONLY when user taps '✏️ Edit')
                    OutlinedTextField(
                        value = engine,
                        onValueChange = { engine = it },
                        label = { Text("Engine Type", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00E676),
                            unfocusedBorderColor = Color(0xFF334155)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            label = { Text("Body Type", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00E676),
                                unfocusedBorderColor = Color(0xFF334155)
                            )
                        )
                        OutlinedTextField(
                            value = horsepower,
                            onValueChange = { horsepower = it },
                            label = { Text("Power", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00E676),
                                unfocusedBorderColor = Color(0xFF334155)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Spotter Note", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00E676),
                            unfocusedBorderColor = Color(0xFF334155)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons (Implicit Intents: Google Maps & Share)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Show on map button
                    Button(
                        onClick = {
                            AppRepository.selectMapSpot(spot)
                            AppRepository.navigateTo(Screen.MAP)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("🗺️ Show on Map", fontSize = 12.sp, color = Color.White)
                    }

                    //Share button
                    Button(
                        onClick = {
                            try {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Check out this ${spot.brand} ${spot.model} spotted at ${spot.location} on Exotic Hunt!"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Car Spot"))
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("📤 Share", fontSize = 12.sp, color = Color.White)
                    }
                }

                if (isEditing) {
                    Spacer(modifier = Modifier.height(12.dp))

                    //Save Changes button
                    Button(
                        onClick = {
                            AppRepository.updateSpotDetails(
                                spotId = spot.id,
                                newEngine = engine,
                                newBody = body,
                                newHp = horsepower,
                                newNote = note,
                                context = context
                            )
                            isEditing = false

                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                        shape = RoundedCornerShape(12.dp)

                    ) {
                        Text(
                            text = "Save Details",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)

                        )
                    }
                }

                if (isLoggedIn){
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🗑️ Delete Catch",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444),
                            modifier = Modifier
                                .clickable {
                                    AppRepository.deleteSpot(spot.id, context = context)
                                    onDismiss() }
                                .padding(vertical = 6.dp)

                        )

                    }
                }


            }
        }
    }



}
