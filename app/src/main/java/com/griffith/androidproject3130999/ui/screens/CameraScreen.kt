//Radu Lupu 3130999


package com.griffith.androidproject3130999.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.androidproject3130999.data.AppRepository
import com.griffith.androidproject3130999.data.CarRarity
import com.griffith.androidproject3130999.data.CarSpot
import com.griffith.androidproject3130999.data.Screen


// Camera Screen
@Composable
fun CameraScreen(onTriggerCameraIntent: () -> Unit, onTriggerGalleryIntent: () -> Unit, modifier: Modifier = Modifier ){
    val context = LocalContext.current
    val pickedUri = AppRepository.pickedGalleryUri

    // Review mode (false = live camera viewfinder, true = post capture review screen)
    var isReviewingCapture by remember { mutableStateOf(false)}

    val isReviewing = isReviewingCapture || pickedUri != null

    var brandInput by remember(pickedUri) { mutableStateOf(if (pickedUri != null) "Aston Martin" else "Lamborghini") }
    var modelInput by remember(pickedUri) { mutableStateOf(if (pickedUri != null) "DBS Superleggera" else "Huracan EVO") }
    var selectedRarity by remember(pickedUri) { mutableStateOf(if (pickedUri != null) CarRarity.EXOTIC else CarRarity.SUPERCAR) }

    val galleryBitmap = remember(pickedUri){
        if (!pickedUri.isNullOrEmpty()){
            try {
                val uri = Uri.parse(pickedUri)
                val stream = context.contentResolver.openInputStream(uri)
                val bm = BitmapFactory.decodeStream(stream)

                stream?.close()
                bm?.asImageBitmap()

            } catch (_: Exception){
                null
            }
        } else null

    }

    if (!isReviewing) {
        // Live Camera
        Box(modifier = modifier.fillMaxSize().background(Color(0xFF0F172A) )) {
            // Viewfinder Preview Canvas
            Box(
                modifier = Modifier.fillMaxSize().padding(bottom = 90.dp).background(Color(0xFF1E293B)),
                contentAlignment = Alignment.Center

            ){

                //Car preview
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text( text = "🏎️", fontSize = 96.sp)
                    Text( text = "Align car inside reticle frame",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f))

                }



                //Viewfinder target
                Box(
                    modifier = Modifier.size(260.dp, 180.dp).border(2.dp, Color(0xFF00E676), RoundedCornerShape(16.dp))
                )

                //Camera preview (a tag)
                Box(
                    modifier = Modifier.align(Alignment.TopStart)
                        .padding(20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)

                ){
                    Text( text = if (AppRepository.isNightMode) "🌙 Night Spotting Mode · Live" else "Camera preview · Live",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (AppRepository.isNightMode) Color(0xFF90CAF9) else Color.White
                    )


                }

                //Close Button (✕)
                Box(
                    modifier = Modifier.align(Alignment.TopEnd)
                        .padding(20.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { AppRepository.navigateTo(Screen.ACTIVITY) },
                    contentAlignment = Alignment.Center
                ) {

                    Text(text = "✕", fontSize = 16.sp, color = Color.White)

                }
            }

            // Bottom shutter controls Bar
            Box(
                modifier = Modifier.fillMaxWidth()
                    .height(90.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color(0xFF0B0F17))
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center

            ){
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // System Camera Launcher button
                    Box(
                        modifier = Modifier.size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .clickable { onTriggerCameraIntent() },
                        contentAlignment = Alignment.Center

                    ) {

                        Text(text = "📱", fontSize = 20.sp)

                    }

                    //Large shutter button
                    Box(
                        modifier = Modifier.size(68.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(4.dp, Color(0xFF00E676), CircleShape)
                            .clickable { isReviewingCapture = true },
                        contentAlignment = Alignment.Center

                    ) {
                        Box(
                            modifier = Modifier.size(54.dp).clip(CircleShape).background(Color.White)
                        )

                    }

                    // Gallery Picker Button
                    Box(
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .clickable { onTriggerGalleryIntent() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🖼️", fontSize = 20.sp)

                    }
                }

            }
        }

    } else{

        // post-capture review screen
        var isBrandDropdownExpanded by remember { mutableStateOf(false) }
        val brandOptions = listOf("Aston Martin", "Bugatti","Lexus","Audi","Mercedes-AMG","Porsche", "Lamborghini", "Ferrari", "McLaren", "BMW")

        Column(
            modifier = modifier.fillMaxSize()
                .background(Color(0xFF0B0F17))
                .verticalScroll(rememberScrollState())
        ) {
            //Captured image header
            Box(
                modifier = Modifier.fillMaxWidth().height(320.dp).background(Color(0xFF1E293B)),
                contentAlignment = Alignment.Center
            ) {
                if (galleryBitmap != null) {
                    Image(
                        bitmap = galleryBitmap,
                        contentDescription = "Captured car",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(text = "🏎️", fontSize = 100.sp)
                }

                //AI review capture
                Box(
                    modifier = Modifier.align(Alignment.TopStart)
                        .padding(20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🤖 AI SCANNING PHOTO · Review capture",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676)
                    )
                }

                // Close Button
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).padding(20.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable {
                            AppRepository.updatePickedGalleryUri(null)
                            isReviewingCapture = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "✕", fontSize = 16.sp, color = Color.White)
                }

            }

            // AI Identification (kind of))
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp)
            ) {
                Text(
                    text = "CAPTURE DETAILS · AI IDENTIFICATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Dropdown for brand selector
                Box {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color(0xFF00E676), RoundedCornerShape(12.dp))
                            .clickable { isBrandDropdownExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Brand: $brandInput ▾",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676)

                        )


                    }

                    DropdownMenu(
                        expanded = isBrandDropdownExpanded,
                        onDismissRequest = { isBrandDropdownExpanded = false },
                        modifier = Modifier.background(Color(0xFF1E293B))

                    ) {
                        brandOptions.forEach { brandName ->
                            DropdownMenuItem(
                                text = { Text(brandName,color = Color.White, fontSize = 13.sp) },
                                onClick = {
                                    brandInput = brandName
                                    when (brandName){
                                        "Aston Martin" -> {
                                            modelInput = "DBS Superleggera"
                                            selectedRarity = CarRarity.EXOTIC
                                        }
                                        "Bugatti" -> {
                                            modelInput = "Chiron"
                                            selectedRarity = CarRarity.HYPERCAR
                                        }

                                        "Lexus" -> {
                                            modelInput = "LFA"
                                            selectedRarity = CarRarity.EXOTIC
                                        }
                                        "Audi" -> {
                                            modelInput = "RS6 Avant"
                                            selectedRarity = CarRarity.TRACK_EDITION
                                        }
                                        "Mercedes-AMG" -> {
                                            modelInput = "GT Black Series"
                                            selectedRarity = CarRarity.TRACK_EDITION
                                        }
                                        "Porsche" -> {
                                            modelInput = "911 GT3"
                                            selectedRarity = CarRarity.TRACK_EDITION
                                        }
                                        "Lamborghini" -> {
                                            modelInput = "Huracán EVO"
                                            selectedRarity = CarRarity.SUPERCAR
                                        }
                                        "Ferrari" ->{
                                            modelInput = "F8 Tributo"
                                            selectedRarity = CarRarity.EXOTIC

                                        }
                                        "McLaren" -> {
                                            modelInput = "720S Spider"
                                            selectedRarity = CarRarity.HYPERCAR

                                        }
                                        "BMW" ->{
                                            modelInput = "M3 Competition"
                                            selectedRarity = CarRarity.COMMON

                                        }

                                    }
                                    isBrandDropdownExpanded = false

                                }

                            )

                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$brandInput $modelInput",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White

                )

                Spacer(modifier = Modifier.height(18.dp) )

                //Meta data grid
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Location", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            text = "Grafton Street, Dublin",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White

                        )

                    }

                    Column(modifier = Modifier.weight(1f)){
                        Text(text = "Weather", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            text = "${AppRepository.weather.condition} · ${AppRepository.weather.tempC}°C",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White

                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                //Buttons for Delete and Retake - Save with details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    //Delete and retake button
                    Button(
                        onClick = {
                            AppRepository.updatePickedGalleryUri(null)
                            isReviewingCapture = false
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Delete & retake",
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }

                    // Save details button
                    Button(
                        onClick = {
                            val engine = when (brandInput) {
                                "Aston Martin" -> "5.2L Twin-Turbo V12"
                                "Bugatti" -> "8.0L Quad-Turbo W16"
                                "Lexus" -> "4.8L Naturally Aspirated V10"
                                "Audi" -> "4.0L Twin-Turbo V8"
                                "Mercedes-AMG" -> "4.0L Flat-Plane V8"
                                "Ferrari" -> "3.9L Twin-Turbo V8"
                                "McLaren" -> "4.0L Twin-Turbo V8"
                                "Porsche" -> "4.0L Flat-6"
                                "BMW" -> "3.0L Twin-Turbo Inline-6"
                                else -> "5.2L V10"
                            }

                            val body = when (brandInput) {
                                "Audi" -> "Estate / Wagon"
                                "McLaren" -> "Convertible"
                                "BMW" -> "Sedan"
                                else -> "Coupe"
                            }

                            val hp = when (brandInput) {
                                "Aston Martin" -> "715 HP"
                                "Bugatti" -> "1500 HP"
                                "Lexus" -> "553 HP"
                                "Audi" -> "591 HP"
                                "Mercedes-AMG" -> "720 HP"
                                "Ferrari" -> "710 HP"
                                "McLaren" -> "710 HP"
                                "Porsche" -> "502 HP"
                                "BMW" -> "503 HP"
                                else -> "640 HP"
                            }

                            val speed = when (brandInput) {
                                "Aston Martin" -> "340 km/h"
                                "Bugatti" -> "420 km/h"
                                "Lexus" -> "325 km/h"
                                "Audi" -> "305 km/h"
                                "Mercedes-AMG" -> "325 km/h"
                                "Ferrari" -> "340 km/h"
                                "McLaren" -> "341 km/h"
                                "Porsche" -> "318 km/h"
                                "BMW" -> "290 km/h"
                                else -> "325 km/h"
                            }

                            val noteText = when (brandInput) {
                                "Aston Martin" -> "Carbon black Aston Martin DBS Superleggera spotted in Dublin."
                                "Bugatti" -> "French blue Bugatti Chiron hypercar parked near Docklands."
                                "Lexus" -> "Whitest White Lexus LFA with high-revving V10 engine sound."
                                "Audi" -> "Nardo Grey Audi RS6 Avant super-wagon."
                                "Mercedes-AMG" -> "Solarbeam Yellow AMG GT Black Series with carbon aero wing."
                                else -> "Captured live on Grafton Street, Dublin."
                            }

                            val newSpot = CarSpot(
                                id = "capture_${System.currentTimeMillis()}",
                                brand = brandInput,
                                model = modelInput,
                                trim = "Performance",
                                rarity = selectedRarity,
                                location = "Grafton Street, Dublin",
                                timestamp = "Just now",
                                weatherDescription = "${AppRepository.weather.condition} · ${AppRepository.weather.tempC}°C",
                                spotterName = AppRepository.userProfile.name,
                                spotterInitials = if (AppRepository.userProfile.name.length >= 2) AppRepository.userProfile.name.substring(0, 2).uppercase() else "AC",
                                note = noteText,
                                engineType = engine,
                                bodyType = body,
                                horsepower = hp,
                                topSpeed = speed,
                                imageUri = pickedUri

                            )

                            AppRepository.addNewSpot(newSpot, context = context)
                            AppRepository.updatePickedGalleryUri(null)
                            isReviewingCapture = false
                            AppRepository.navigateTo(Screen.ALBUM)

                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2962FF)),
                        shape = RoundedCornerShape(12.dp)

                    ) {
                        Text(
                            text = "Save with details",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White

                        )

                    }


                }
            }

        }
    }
}
