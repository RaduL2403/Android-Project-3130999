// Radu Lupu 3130999

package com.griffith.androidproject3130999.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.griffith.androidproject3130999.data.AppRepository
import com.griffith.androidproject3130999.data.CarSpot
import com.griffith.androidproject3130999.data.Screen
import com.griffith.androidproject3130999.ui.components.RarityBadge
import com.griffith.androidproject3130999.ui.components.rarityBorder
import com.griffith.androidproject3130999.ui.theme.*

enum class AlbumFilterMode {
    BY_MAKE, NEWEST_FIRST
}

//Album screen
@Composable
fun AlbumScreen(
    modifier: Modifier = Modifier
) {
    val isLoggedIn = AppRepository.isLoggedIn
    val spots = AppRepository.spots

    // Interactive filter states
    var filterMode by remember { mutableStateOf(AlbumFilterMode.BY_MAKE) }
    var selectedBrandFilter by remember { mutableStateOf("All") }
    var isBrandDropdownExpanded by remember { mutableStateOf(false) }

    // Available brand options for filter dropdown
    val brandOptions = listOf("All") + spots.map { it.brand }.distinct()

    // Filter spots by brand if selected
    val filteredSpots = if (selectedBrandFilter == "All") {
        spots
    } else {
        spots.filter { it.brand.equals(selectedBrandFilter, ignoreCase = true) }
    }

    val manufacturersCount = filteredSpots.map { it.brand.lowercase() }.distinct().size
    val groupedSpots = filteredSpots.groupBy { it.brand }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "EVERY CATCH HAS A STORY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = AppGreen
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Your collection",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = ".",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppGreen
                    )
                }
                Text(
                    text = "${if (isLoggedIn) filteredSpots.size else 0} captures · ${if (isLoggedIn) manufacturersCount else 0} manufacturers · one evolving album",
                    fontSize = 13.sp,
                    color = AppTextMuted
                )
            }

            // Camera shortcut button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppGreen)
                    .clickable { AppRepository.navigateTo(Screen.CAMERA) },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "📷", fontSize = 22.sp)
            }
        }

        // Guest Banner prompt when not logged in
        if (!isLoggedIn) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppCardDark)
                    .border(1.dp, AppBorderDark, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Preview the community collection. Start your own story.",
                    fontSize = 13.sp,
                    color = AppTextMuted,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign in",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppGreen,
                    modifier = Modifier.clickable { AppRepository.navigateTo(Screen.PROFILE) }
                )
            }
        }

        // Interactive Filter Bar Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "By make" mode button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (filterMode == AlbumFilterMode.BY_MAKE) Color.White else AppCardDark)
                    .clickable { filterMode = AlbumFilterMode.BY_MAKE }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "By make",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (filterMode == AlbumFilterMode.BY_MAKE) AppBackgroundDark else AppTextMuted
                )
            }

            // "Newest first" mode button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (filterMode == AlbumFilterMode.NEWEST_FIRST) Color.White else AppCardDark)
                    .clickable { filterMode = AlbumFilterMode.NEWEST_FIRST }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Newest first",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (filterMode == AlbumFilterMode.NEWEST_FIRST) AppBackgroundDark else AppTextMuted
                )
            }

            // Brand filter dropdown button
            Box {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppCardDark)
                        .clickable { isBrandDropdownExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (selectedBrandFilter == "All") "All makes ▾" else "$selectedBrandFilter ▾",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppGreen
                    )
                }

                DropdownMenu(
                    expanded = isBrandDropdownExpanded,
                    onDismissRequest = { isBrandDropdownExpanded = false },
                    modifier = Modifier.background(AppCardDark)
                ) {
                    brandOptions.forEach { brand ->
                        DropdownMenuItem(
                            text = { Text(brand, color = Color.White, fontSize = 13.sp) },
                            onClick = {
                                selectedBrandFilter = brand
                                isBrandDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Book / Field Notes Container Frame
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(AppSurfaceDark)
                .border(1.dp, AppBorderDark, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            // Book Header Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EXOTIC HUNT / FIELD NOTES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTextSubtle
                )
                Text(text = "🖼️", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredSpots.isEmpty() || !isLoggedIn) {
                // Empty Album State Layout
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🖼️", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your first page is waiting.",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add your first car photo. Its manufacturer gets a chapter of its own, automatically.",
                        fontSize = 13.sp,
                        color = AppTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    var showLoginRequiredDialog by remember { mutableStateOf(false) }

                    Button(
                        onClick = {
                            if (!isLoggedIn) {
                                showLoginRequiredDialog = true
                            } else {
                                AppRepository.navigateTo(Screen.CAMERA)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Add your first catch",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppBackgroundDark
                        )
                    }

                    if (showLoginRequiredDialog){
                        Dialog(onDismissRequest = { showLoginRequiredDialog = false }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(AppSurfaceDark)
                                    .border(1.dp, AppBorderDark, RoundedCornerShape(20.dp))
                                    .padding(20.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🔒", fontSize = 36.sp)
                                    Text("SIGN IN REQUIRED", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AppGreen)
                                    Text("You need first to log in before adding a new catch.", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            showLoginRequiredDialog = false
                                            AppRepository.navigateTo(Screen.PROFILE)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = AppGreen),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Go to Profile & Sign In", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (filterMode == AlbumFilterMode.NEWEST_FIRST) {
                // Chronological / Newest First Layout
                val chunks = filteredSpots.chunked(3)
                chunks.forEach { rowSpots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSpots.forEach { spot ->
                            AlbumGridCard(
                                spot = spot,
                                modifier = Modifier.weight(1f),
                                onClick = { AppRepository.openSpotDetail(spot) }
                            )
                        }
                        repeat(3 - rowSpots.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            } else {
                // Grouped By Make Section Layout
                var makeIndex = 1
                groupedSpots.forEach { (makeName, makeSpots) ->
                    val formattedIndex = String.format("%02d", makeIndex++)

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formattedIndex,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = AppGreen
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = makeName,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${makeSpots.size} catch${if (makeSpots.size > 1) "es" else ""}",
                                fontSize = 13.sp,
                                color = AppTextSubtle
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // $n \times 3$ Grid Layout for Make Section
                        val chunks = makeSpots.chunked(3)
                        chunks.forEach { rowSpots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowSpots.forEach { spot ->
                                    AlbumGridCard(
                                        spot = spot,
                                        modifier = Modifier.weight(1f),
                                        onClick = { AppRepository.openSpotDetail(spot) }
                                    )
                                }
                                repeat(3 - rowSpots.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Book Footer Note
            Text(
                text = "COLLECTED ON THE STREET. KEPT FOR THE STORY.",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = AppTextSubtle,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }
    }
}

// Individual 3-column album grid card for a spotted vehicle
@Composable
private fun AlbumGridCard(
    spot: CarSpot,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val bitmap = remember(spot.imageUri) {
        if (!spot.imageUri.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(spot.imageUri)
                val stream = context.contentResolver.openInputStream(uri)
                val bm = BitmapFactory.decodeStream(stream)
                stream?.close()
                bm?.asImageBitmap()
            } catch (_: Exception) { null }
        } else null
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AppBackgroundDark)
            .rarityBorder(spot.rarity)
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppCardDark),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null){
                Image(
                    bitmap = bitmap,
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
                Text(text ="🏎️", fontSize = 28.sp)

            }


        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = spot.brand.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            color = AppTextMuted
        )
        Text(
            text = spot.model,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White

        )

        Spacer(modifier = Modifier.height(6.dp))

        RarityBadge(rarity = spot.rarity)
    }
}
