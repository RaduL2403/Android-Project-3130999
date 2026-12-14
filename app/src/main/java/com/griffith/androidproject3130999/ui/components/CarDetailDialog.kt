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
import com.griffith.androidproject3130999.ui.theme.*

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
                .border(1.dp, AppBorderDark, RoundedCornerShape(24.dp)),
            color = AppBackgroundDark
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
                            .background(AppCardDark)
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
                        .background(AppCardDark),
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

                // Title and model
                Text(
                    text = spot.brand.uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = AppGreen
                )
                Text(
                    text = "${spot.model} ${spot.trim}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location and weather metadata
                Text(
                    text = "📍 ${spot.location} · ${spot.timestamp}",
                    fontSize = 13.sp,
                    color = AppTextMuted
                )
                Text(
                    text = "🌤️ Weather: ${spot.weatherDescription}",
                    fontSize = 13.sp,
                    color = AppTextMuted
                )
                Text(
                    text = "👤 Spotted by: ${spot.spotterName}",
                    fontSize = 13.sp,
                    color = AppTextMuted
                )

                Spacer(modifier = Modifier.height(16.dp))

                //Specifications header
                val isLoggedIn = AppRepository.isLoggedIn
                val isAdmin = AppRepository.isAdmin
                val isOwnCatch = AppRepository.isUserOwnCatch(spot)
                val canEdit = isAdmin || isOwnCatch

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPECIFICATIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTextSubtle
                    )

                    if(canEdit) {
                        Text(
                            text = if (isEditing) "Done" else if (isAdmin) "✏️ Edit" else "✏️ Edit Catch",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppGreen,
                            modifier = Modifier.clickable {isEditing = !isEditing}

                        )
                    } else if (!isLoggedIn) {
                        Text(
                            text = "🔒 Sign in to edit",
                            fontSize = 11.sp,
                            color = AppTextSubtle

                        )
                    } else {
                        Text(
                            text = "🔒 Admin only",
                            fontSize = 11.sp,
                            color = AppTextSubtle

                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!isEditing) {
                    // Read only spec display
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppCardDark)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Engine", fontSize = 12.sp, color = AppTextMuted)
                            Text(engine, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Body", fontSize = 12.sp, color = AppTextMuted)
                            Text(body, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Power", fontSize = 12.sp, color = AppTextMuted)
                            Text(horsepower, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Spotter Note:", fontSize = 11.sp, color = AppTextMuted)
                        Text(note, fontSize = 12.sp, color = AppBorderMuted)
                    }
                } else {
                    if (isAdmin) {
                        //editable car specifications (Admin only)
                        OutlinedTextField(
                            value = engine,
                            onValueChange = { engine = it },
                            label = { Text("Engine Type", color = AppTextMuted) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = AppGreen,
                                unfocusedBorderColor = AppBorderDark
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = body,
                                onValueChange = { body = it },
                                label = { Text("Body Type", color = AppTextMuted) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = AppGreen,
                                    unfocusedBorderColor = AppBorderDark
                                )
                            )
                            OutlinedTextField(
                                value = horsepower,
                                onValueChange = { horsepower = it },
                                label = { Text("Power", color = AppTextMuted) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = AppGreen,
                                    unfocusedBorderColor = AppBorderDark
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    } else {
                        // Read only car specifications for normal users editing their catch
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppCardDark)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Engine", fontSize = 12.sp, color = AppTextMuted)
                                Text(engine, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Body", fontSize = 12.sp, color = AppTextMuted)
                                Text(body, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Power", fontSize = 12.sp, color = AppTextMuted)
                                Text(horsepower, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Spotter Note", color = AppTextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AppGreen,
                            unfocusedBorderColor = AppBorderDark
                        )
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                //Action buttons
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
                        colors = ButtonDefaults.buttonColors(containerColor = AppCardDark),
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
                        colors = ButtonDefaults.buttonColors(containerColor = AppCardDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("📤 Share", fontSize = 12.sp, color = Color.White)
                    }
                }

                if (isEditing && canEdit) {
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
                        colors = ButtonDefaults.buttonColors(containerColor = AppGreen),
                        shape = RoundedCornerShape(12.dp)

                    ) {
                        Text(
                            text = if (isAdmin) "Save Details" else "Save Catch",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppBackgroundDark

                        )
                    }
                }

                if (canEdit){
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🗑️ Delete Catch",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppRed,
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
