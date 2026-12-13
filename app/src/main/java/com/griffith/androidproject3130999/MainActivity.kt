//Radu Lupu 3130999


package com.griffith.androidproject3130999

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.SurfaceView
import android.widget.Button
import android.widget.Space
import android.widget.Switch
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.magnifier
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3. Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.griffith.androidproject3130999.data.Screen
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.griffith.androidproject3130999.data.AppRepository
import com.griffith.androidproject3130999.data.CarRarity
import com.griffith.androidproject3130999.ui.theme.*
import com.griffith.androidproject3130999.data.CarSpot
import com.griffith.androidproject3130999.sensors.SensorHelper
import com.griffith.androidproject3130999.service.MusicService
import com.griffith.androidproject3130999.ui.components.BottomNavBar
import com.griffith.androidproject3130999.ui.components.CarDetailDialog
import com.griffith.androidproject3130999.ui.components.HeaderBar
import com.griffith.androidproject3130999.ui.screens.ActivityScreen
import com.griffith.androidproject3130999.ui.screens.AlbumScreen
import com.griffith.androidproject3130999.ui.screens.CameraScreen
import com.griffith.androidproject3130999.ui.screens.MapScreen
import com.griffith.androidproject3130999.ui.screens.ProfileScreen
import com.griffith.androidproject3130999.ui.theme.AndroidProject3130999Theme
import java.io.File
import java.io.FileOutputStream
import android.Manifest
import android.widget.Toast


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppRepository.loadPersistedData(this)

        //Start background music
        try {
            val musicIntent = Intent(this, MusicService::class.java).apply { action = "PLAY" }
            startService(musicIntent)
        } catch (_: Exception) {

        }

        enableEdgeToEdge()
        setContent {
            AndroidProject3130999Theme{
                MainScaffold()

            }
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            val musicIntent = Intent(this, MusicService::class.java).apply { action = "PLAY" }
            startService(musicIntent)
        } catch (_: Exception) {

        }

    }

    override fun onPause(){
        super.onPause()
        try {
            val musicIntent = Intent(this, MusicService::class.java).apply { action = "PAUSE" }
            startService(musicIntent)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            val musicIntent = Intent(this, MusicService::class.java)
            stopService(musicIntent)
        } catch (_: Exception) {
        }
    }
}

//Scaffold hosting header, bottom navigation bar, and active screen content
@Composable
fun MainScaffold(){

    val context = LocalContext.current
    val currentScreen = AppRepository.currentScreen

    //manage hardware sensor
    DisposableEffect(context){
        val sensorHelper = SensorHelper(context)

        sensorHelper.startListening()
        onDispose {
            sensorHelper.stopListening()
        }

    }

    //function to save images from camera to file
    fun saveBitmapToUri(context: Context, bitmap: Bitmap): String? {
        return try {
            val filesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val imageFile = File(filesDir, "camera_spot_${System.currentTimeMillis()}.png")
            val fos = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.flush()
            fos.close()
            Uri.fromFile(imageFile).toString()

        } catch (_: Exception) {
            null
        }

    }

    // Photo Gallery Launcher
    val pickGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null){
            AppRepository.updatePickedGalleryUri(uri.toString())
            AppRepository.navigateTo(Screen.CAMERA)
        }
    }

    // System Camera launcher
    val takePictureLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
        result ->
        if (result.resultCode == Activity.RESULT_OK){

            val bitmap = result.data?.extras?.get("data") as? Bitmap
            if (bitmap != null){

                val savedUriStr = saveBitmapToUri(context, bitmap)
                val newSpot = CarSpot(
                    id = "photo_${System.currentTimeMillis()}",
                    brand = "Lamborghini",
                    model = "Huracán EVO",
                    trim = "LP 640-4",
                    rarity = CarRarity.SUPERCAR,
                    location = "Grafton Street, Dublin",
                    timestamp = "Just now",
                    weatherDescription = "${AppRepository.weather.condition} · ${AppRepository.weather.tempC}°C",
                    spotterName = AppRepository.userProfile.name,
                    spotterInitials = if (AppRepository.userProfile.name.length >= 2) AppRepository.userProfile.name.substring(0,2).uppercase() else "AC",
                    note = "Captured via device camera.",
                    imageUri = savedUriStr

                )

                AppRepository.addNewSpot(newSpot, context = context)
                AppRepository.navigateTo(Screen.ALBUM)


            }
        }

    }

    //Profile avatar launcher
    val pickProfileAvatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null){
            AppRepository.setProfileAvatar(uri.toString(), context = context)
        }

    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted){
            try {
                val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                takePictureLauncher.launch(cameraIntent)

            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "No camera app found. Check emulator camera settings.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(context, "Camera permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchSystemCamera(){
        try {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(cameraIntent)
        } catch (_: SecurityException) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No camera app found. Check emulator camera settings.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    Scaffold( topBar = {HeaderBar() },
        bottomBar ={
            BottomNavBar(
                activeScreen = currentScreen,
                onScreenSelected = { AppRepository.navigateTo(it) }
            )
        }) {innerPadding ->
        Box(modifier = Modifier.fillMaxSize().background(AppBgLight).padding(innerPadding),
            contentAlignment = Alignment.Center){

            when ( currentScreen) {
                Screen.ACTIVITY -> ActivityScreen()
                Screen.MAP -> MapScreen()
                Screen.CAMERA -> CameraScreen(
                    onTriggerCameraIntent = {
                        launchSystemCamera()
                    },
                    onTriggerGalleryIntent = {
                        try {
                            pickGalleryLauncher.launch("image/*")
                        } catch (_: Exception) {
                        }
                    }
                )
                Screen.ALBUM -> AlbumScreen()
                Screen.PROFILE -> ProfileScreen(
                    onPickAvatar = { pickProfileAvatarLauncher.launch("image/*") }
                )
            }


            // Global Car Detail Popup Modal
            AppRepository.activeDetailSpot?.let { activeSpot ->
                CarDetailDialog(
                    spot = activeSpot,
                    onDismiss = { AppRepository.closeSpotDetail()}

                )
            }
        }


    }


}
