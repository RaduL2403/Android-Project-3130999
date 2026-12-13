// Radu Lupu 3130999


package com.griffith.androidproject3130999.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.androidproject3130999.data.AppRepository
import com.griffith.androidproject3130999.data.CarSpot
import com.griffith.androidproject3130999.data.SampleData
import com.griffith.androidproject3130999.sensors.LocationHelper
import com.griffith.androidproject3130999.ui.theme.*


//interactive Map Screen
@Composable
fun MapScreen( modifier: Modifier = Modifier) {

    val spots = remember(AppRepository.spots) {
        (AppRepository.spots + SampleData.latestCaptures).distinctBy { it.id }
    }

    //Active selected spot on the map
    var selectedMapSpot by remember(AppRepository.selectedMapSpot){
        mutableStateOf(AppRepository.selectedMapSpot ?: spots.firstOrNull())
    }

    //Filter states
    var selectedCategoryFilter by remember { mutableStateOf("All categories") }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }

    var selectedRadiusFilter by remember { mutableStateOf("All distances") }
    var isRadiusDropdownExpanded by remember { mutableStateOf(false) }

    // Map zoom
    var zoomLevel by remember { mutableStateOf(1.0f) }

    val categoryOptions = listOf(
        "All categories" to spots.size,
        "Supercar" to spots.count { it.rarity.label.contains("SUPERCAR", ignoreCase = true) },
        "Hypercar" to spots.count { it.rarity.label.contains("HYPERCAR", ignoreCase = true) },
        "Track Edition" to spots.count { it.rarity.label.contains("TRACK", ignoreCase = true) },
        "Exotic" to spots.count { it.rarity.label.contains("EXOTIC", ignoreCase = true) },
        "Common" to spots.count { it.rarity.label.contains("COMMON", ignoreCase = true) }

    )
    val radiusOptions = listOf("Within 1 km", "Within 2 km", "Within 5 km", "All distances")

    val categoryFiltered = if (selectedCategoryFilter == "All categories") {
        spots
    } else{
        spots.filter { spot ->
            spot.rarity.label.contains(selectedCategoryFilter, ignoreCase = true) || spot.rarity.name.contains(selectedCategoryFilter, ignoreCase = true)

        }
    }

    val maxRadiusMeters = when(selectedRadiusFilter){
        "Within 1 km" -> 1000
        "Within 2 km" -> 2000
        "Within 5 km" -> 5000
        else -> Int.MAX_VALUE

    }

    val filteredSpots = categoryFiltered.filter { spot ->
        val distMeters = LocationHelper.calculateDistanceMeters(
            LocationHelper.DUBLIN_CENTER_LAT,
            LocationHelper.DUBLIN_CENTER_LNG,
            spot.latitude,
            spot.longitude
        )
        distMeters <= maxRadiusMeters

    }

    Column(modifier = modifier.fillMaxSize()
            .background(AppMapBg)
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // Header Title Section
        Column {
            Text(
                text = "THE STREETS ARE YOUR SHOWROOM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = AppTextSubtle)
            Text(text = "Explore the map",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AppBackgroundDark)
            Text( text = "Street sightings · Dublin, Ireland",
                fontSize = 13.sp,
                color = AppTextSubtle)

        }

        // Filter Bar Controls
        Row( modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically){

            Box {
                Box(modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        .background(AppCardBg)
                        .border(1.dp, AppBorderLight, RoundedCornerShape(12.dp))
                        .clickable { isCategoryDropdownExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)) {

                    Text(text = "Show $selectedCategoryFilter ▾",fontSize = 12.sp,fontWeight = FontWeight.Bold, color = AppBackgroundDark)

                }

                DropdownMenu(
                    expanded = isCategoryDropdownExpanded,
                    onDismissRequest = {isCategoryDropdownExpanded = false },
                    modifier = Modifier.background(AppCardBg)

                ) {
                    categoryOptions.forEach { (catName,count) ->
                        DropdownMenuItem(
                            text = { Text("$catName ($count)", fontSize = 12.sp, color = AppBackgroundDark) },
                            onClick = {
                                selectedCategoryFilter = catName
                                isCategoryDropdownExpanded = false

                            }
                        )
                    }
                }
            }

            Box {
                Box(modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        .background(AppCardBg)
                        .border(1.dp, AppBorderLight, RoundedCornerShape(12.dp))
                        .clickable { isRadiusDropdownExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)){

                    Text(text = "$selectedRadiusFilter ▾", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)

                }

                DropdownMenu(
                    expanded = isRadiusDropdownExpanded,
                    onDismissRequest = { isRadiusDropdownExpanded = false },
                    modifier = Modifier.background(AppCardBg)
                ) {
                    radiusOptions.forEach { rad ->
                        DropdownMenuItem(
                            text = { Text(rad, fontSize = 12.sp, color = AppBackgroundDark) },
                            onClick = {
                                selectedRadiusFilter = rad
                                isRadiusDropdownExpanded = false

                            }
                        )
                    }

                }


            }

        }

        //Catches in area status
        Row( verticalAlignment = Alignment.CenterVertically) {
            Box( modifier = Modifier.size(8.dp)
                    .clip(CircleShape)
                    .background(AppGreen))

            Spacer(modifier = Modifier.width(6.dp))

            Text(text = "${filteredSpots.size} catches in this area",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AppTextSubtle)


        }

        //Map View Container
        Box( modifier = Modifier.fillMaxWidth().height(440.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(AppBorderLight)
                .border(2.dp, AppBlue, RoundedCornerShape(24.dp))) {

            //Map Grid Background
            Column( modifier = Modifier.fillMaxSize()) {repeat(8) {

                    Row(modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround){repeat(4) {

                            Box( modifier = Modifier.weight(1f)
                                    .fillMaxSize()
                                    .border(0.5.dp, AppBorderMuted)

                            )
                        }

                    }
                }


            }

            //Top-left Radius Tag
            Box( modifier = Modifier.align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(AppCardBg)
                    .padding(horizontal = 12.dp, vertical = 6.dp)){

                Text(text = "Grafton Street, Dublin · $selectedRadiusFilter",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppBackgroundDark)


            }

            //Right Map Controls
            Column( modifier = Modifier.align(Alignment.TopEnd).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {

                MapControlButton(
                    symbol = "+",
                    onClick = { if (zoomLevel <2.0f) zoomLevel += 0.25f }
                )
                MapControlButton(
                    symbol = "−",
                    onClick = { if (zoomLevel >0.5f) zoomLevel -= 0.25f }
                )

                MapControlButton(
                    symbol = "🎯",
                    onClick = { zoomLevel = 1.0f; selectedMapSpot = spots.firstOrNull() }
                )

            }

            //User s Current Location Blue Dot
            Box( modifier = Modifier.size(( 16 * zoomLevel ).dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(AppBlue)
                    .border(2.dp, AppCardBg, CircleShape)

            )

            //Water-Drop Pin Markers for Cars on Map
            filteredSpots.forEach{ spot ->
                val originalIndex = spots.indexOfFirst { it.id == spot.id }.coerceAtLeast(0)

                val alignment = when (originalIndex % 4){
                    0 -> Alignment.TopStart
                    1 -> Alignment.TopEnd
                    2 -> Alignment.BottomStart
                    else -> Alignment.CenterEnd

                }

                val pinStart = (originalIndex * 30 * zoomLevel + 30).dp
                val pinTop = (originalIndex * 40 * zoomLevel + 60).dp

                MapWaterDropPin(
                    spot = spot,
                    isSelected = selectedMapSpot?.id == spot.id,
                    onClick = { selectedMapSpot = spot },
                    modifier = Modifier.align(alignment).padding(

                            start = pinStart,
                            top = pinTop,
                            end = 30.dp,
                            bottom = 60.dp

                        )
                )

            }

            //bottom Scale Indicator and Instructions
            Row(modifier = Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {

                Box( modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        .background(AppCardBg.copy(alpha = 0.9f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)) {

                    Text( text = "Drag to explore · Use + / - to zoom",
                        fontSize = 10.sp,
                        color = AppTextSubtle)

                }

                Text(text = "${(235 / zoomLevel).toInt()} m —",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTextSubtle)

            }


        }

        //Pin "Community Catch" detail card
        selectedMapSpot?.let {spot ->
            val distMeters = LocationHelper.calculateDistanceMeters(
                LocationHelper.DUBLIN_CENTER_LAT,
                LocationHelper.DUBLIN_CENTER_LNG,
                spot.latitude,
                spot.longitude
            )
            val formattedDistance = LocationHelper.formatDistance(distMeters)

            Column( modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(AppCardBg)
                    .border(1.dp, AppBorderLight, RoundedCornerShape(24.dp))
                    .padding(18.dp) ){

                Row( modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically){

                    Text( text = "COMMUNITY CATCH",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = AppTextSubtle)

                    Box( modifier = Modifier.size(28.dp).clip(CircleShape)
                            .background(AppBorderLight)
                            .clickable { selectedMapSpot = null },
                        contentAlignment = Alignment.Center) {

                        Text(text = "✕", fontSize = 12.sp, color = AppTextSubtle)

                    }

                }

                Spacer(modifier = Modifier.height( 10.dp ))

                val context = LocalContext.current
                val cardBitmap = remember(spot.imageUri){
                    if(!spot.imageUri.isNullOrEmpty() ){
                        try{
                            val uri = Uri.parse(spot.imageUri)
                            val stream = context.contentResolver.openInputStream(uri)
                            val bm = BitmapFactory.decodeStream(stream)
                            stream?.close()
                            bm?.asImageBitmap()

                        } catch (_: Exception) {
                            null
                        }

                    } else null

                }

                Box( modifier = Modifier.fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppCardDark),
                    contentAlignment = Alignment.Center){

                    if(cardBitmap != null) {
                        Image(
                            bitmap = cardBitmap,
                            contentDescription = spot.model,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if(spot.imageResId != null){
                        Image(
                            painter = painterResource(id = spot.imageResId),
                            contentDescription = spot.model,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop

                        )
                    } else{
                        Text(text ="🏎️", fontSize= 56.sp)

                    }

                }

                Spacer(modifier = Modifier.height(12.dp))

                Text( text = "${spot.brand} ${spot.model}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppBackgroundDark)

                Text( text = "${spot.location} · $formattedDistance · ${spot.timestamp}",
                    fontSize = 13.sp,
                    color = AppTextSubtle )

                Spacer(modifier = Modifier.height(12.dp))

                Row( verticalAlignment =Alignment.CenterVertically){

                    Box( modifier = Modifier.size(32.dp)
                            .clip(CircleShape)
                            .background(AppGreen),
                        contentAlignment = Alignment.Center){

                        Text(text = spot.spotterInitials, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)

                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    Column{

                        Text(text = "Spotted by", fontSize = 11.sp, color = AppTextMuted)
                        Text(text = spot.spotterName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)

                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text( text = spot.note,
                    fontSize = 13.sp,
                    color = AppTextSubtle

                )
            }
        }

    }

}

//component for zoom control for maap
@Composable
private fun MapControlButton(symbol: String, onClick: () -> Unit = {}) {
    Box( modifier = Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AppCardBg)
            .border(1.dp, AppBorderLight, RoundedCornerShape(10.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center){

        Text(text = symbol, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)

    }

}

// component for drop shape car pin on map
@Composable
private fun MapWaterDropPin( spot: CarSpot, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier){
    val context = LocalContext.current
    val pinBitmap = remember(spot.imageUri) {
        if(!spot.imageUri.isNullOrEmpty()){
            try {
                val uri = Uri.parse(spot.imageUri)
                val stream = context.contentResolver.openInputStream(uri)
                val bm = BitmapFactory.decodeStream(stream)
                stream?.close()
                bm?.asImageBitmap()
            } catch (_: Exception) { null}
        } else null

    }

    Box( modifier = modifier.size(52.dp)
            .clip(CircleShape)
            .background(if (isSelected) AppGreen else AppBlue)
            .border(3.dp, if (isSelected) AppGreen else AppCardBg, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center){

        if (pinBitmap != null){
            Image(
                bitmap = pinBitmap,
                contentDescription = spot.model,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop

            )
        } else if(spot.imageResId != null){
            Image(
                painter = painterResource(id = spot.imageResId),
                contentDescription = spot.model,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop

            )
        } else{
            Text(text = "🏎️", fontSize = 24.sp)

        }

    }


}
