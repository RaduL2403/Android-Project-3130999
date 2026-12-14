// Radu Lupu 3130999

package com.griffith.androidproject3130999.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.griffith.androidproject3130999.data.AppRepository
import com.griffith.androidproject3130999.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect


// Profile Screen

@Composable
fun ProfileScreen( onPickAvatar: () -> Unit = {}, modifier: Modifier = Modifier ) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isAuthLoading by remember { mutableStateOf(false) }
    val isLoggedIn = AppRepository.isLoggedIn
    val profile = AppRepository.userProfile
    val spots = AppRepository.spots

    // Local states synchronized with profile state
    var name by remember(profile.email) { mutableStateOf(profile.name) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var age by remember(profile.email) { mutableStateOf(profile.age) }
    var country by remember(profile.email) { mutableStateOf(profile.country) }
    var city by remember(profile.email) { mutableStateOf(profile.city) }
    var isSavedMessageVisible by remember { mutableStateOf(false) }
    var showEmailVerifyDialog by remember { mutableStateOf(false) }
    var emailVerifyCode by remember { mutableStateOf("") }
    var emailVerifyError by remember { mutableStateOf<String?>(null) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }


    // Favorite car dropdown state
    var isFavDropdownExpanded by remember { mutableStateOf(false) }
    var selectedFavName by remember(profile, spots) {
        val favSpot = spots.find { it.id == profile.favoriteCarSpotId }
        mutableStateOf(
            if (favSpot != null) "${favSpot.brand} ${favSpot.model}"
            else if (spots.isNotEmpty()) "${spots.first().brand} ${spots.first().model}"
            else "Choose your favourite catch"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)

    ) {
        if (!isLoggedIn){
            // Guest Mode / Logged out profile layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally

            ){
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(1.dp, AppGreen, CircleShape)
                        .background(AppCardDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "👤", fontSize = 36.sp)

                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Your hunter profile.",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Sign in to make this space yours, save your catches, and build a collection worth sharing.",
                    fontSize = 14.sp,
                    color = AppTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)

                )

                Spacer(modifier = Modifier.height(28.dp))

                var showAuthDialog by remember { mutableStateOf(false) }
                var showVerificationStep by remember { mutableStateOf(false) }
                var verificationCodeInput by remember { mutableStateOf("") }
                var authNameInput by remember { mutableStateOf("") }
                var authEmailInput by remember { mutableStateOf("") }
                var authErrorMsg by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(AppRepository.openAuthDialogOnProfile) {
                    if (AppRepository.openAuthDialogOnProfile){
                        authNameInput = ""
                        authEmailInput = ""
                        authErrorMsg = null
                        showVerificationStep = false
                        showAuthDialog = true
                        AppRepository.consumeOpenAuthDialog()

                    }
                }


                Button(
                    onClick = {
                        authNameInput = ""
                        authEmailInput = ""
                        authErrorMsg = null
                        showVerificationStep = false
                        showAuthDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "Sign in or create account",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppBackgroundDark
                    )
                }

                if (showAuthDialog) {
                    Dialog(onDismissRequest = { showAuthDialog = false; showVerificationStep = false }){
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(AppSurfaceDark)
                                .border(1.dp, AppBorderDark, RoundedCornerShape(20.dp))
                                .padding(20.dp)

                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("HUNTER AUTHENTICATION", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AppGreen)
                                Text(if (showVerificationStep) "Verify Email Code" else "Sign In or Register", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)

                                authErrorMsg?.let { err ->
                                    Text(text = err, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, color = AppRed)
                                }

                                if(!showVerificationStep){
                                    OutlinedTextField(
                                        value = authNameInput,
                                        onValueChange = { authNameInput = it; authErrorMsg = null },
                                        label = { Text("Name", color = AppTextMuted) },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AppGreen, unfocusedBorderColor = AppBorderDark)
                                    )

                                    OutlinedTextField(
                                        value = authEmailInput,
                                        onValueChange = { authEmailInput = it; authErrorMsg = null },
                                        label = { Text("Email", color = AppTextMuted) },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AppGreen, unfocusedBorderColor = AppBorderDark)
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            enabled = !isAuthLoading,
                                            onClick = {
                                                coroutineScope.launch {
                                                    isAuthLoading = true
                                                    val success = AppRepository.loginUser(authEmailInput, authNameInput, context = context)
                                                    isAuthLoading = false
                                                    if(success){
                                                        showAuthDialog = false
                                                    } else{
                                                        authErrorMsg = AppRepository.shakeFeedbackMessage ?: "❌ Sign in failed."
                                                    }
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = AppBlue)
                                        ) {
                                            Text("Sign In", fontSize = 12.sp, color = Color.White)

                                        }

                                        Button(
                                            enabled = !isAuthLoading,
                                            onClick = {
                                                if (authEmailInput.trim().endsWith("@exotichunt.com", ignoreCase = true)) {
                                                    coroutineScope.launch {
                                                        isAuthLoading = true
                                                        val success = AppRepository.registerUser(authNameInput, authEmailInput, 24, "Ireland", "Dublin", context = context)
                                                        isAuthLoading = false
                                                        if (success) showAuthDialog = false
                                                        else authErrorMsg = AppRepository.shakeFeedbackMessage ?: "❌ Registration failed."
                                                    }
                                                } else {
                                                    showVerificationStep = true
                                                    authErrorMsg = null
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = AppGreen)
                                        ) {
                                            Text("Register", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)
                                        }
                                    }
                                } else{
                                    Text(
                                        text = "Enter 4-digit code sent to $authEmailInput (Demo Code: 1234)",
                                        fontSize = 13.sp,
                                        color = AppTextMuted
                                    )

                                    OutlinedTextField(
                                        value = verificationCodeInput,
                                        onValueChange = { verificationCodeInput = it },
                                        label = { Text("Verification Code", color = AppTextMuted) },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AppGreen, unfocusedBorderColor = AppBorderDark)

                                    )

                                    Button(
                                        enabled = !isAuthLoading,
                                        onClick = {
                                            if (verificationCodeInput.trim() == "1234" || verificationCodeInput.length == 4){
                                                coroutineScope.launch {
                                                    isAuthLoading = true
                                                    val success = AppRepository.registerUser(authNameInput, authEmailInput, 24, "Ireland", "Dublin", context = context)
                                                    isAuthLoading = false
                                                    if (success) {
                                                        showAuthDialog = false
                                                        showVerificationStep = false
                                                    } else {
                                                        authErrorMsg = AppRepository.shakeFeedbackMessage ?: "❌ Registration failed."
                                                        showVerificationStep = false
                                                    }
                                                }
                                            } else {
                                                authErrorMsg = "❌ Invalid verification code. Try entering 1234"
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = AppGreen)
                                    ) {
                                        Text("Verify & Register", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)
                                    }

                                }
                            }
                        }
                    }
                }
            }
        } else{
            // Logged-In user profile
            Column {
                Text(
                    text = "BEHIND THE LENS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = AppGreen
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Your profile",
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
            }

            // Saved confirmation banner
            if (isSavedMessageVisible){
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppGreen.copy(alpha = 0.2f))
                        .border(1.dp, AppGreen, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓ Profile details updated successfully!",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppGreen
                    )
                }
            }

            //Editable profile card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(AppSurfaceDark)
                    .border(1.dp, AppBorderDark, RoundedCornerShape(24.dp))
                    .padding(20.dp)

            ) {
                Row(verticalAlignment = Alignment.CenterVertically){
                    //Avatar circle button
                    val context = LocalContext.current
                    val avatarBitmap = remember(profile.avatarUri) {
                        if (!profile.avatarUri.isNullOrEmpty()) {
                            try {
                                val uri = Uri.parse(profile.avatarUri)
                                val stream = context.contentResolver.openInputStream(uri)
                                val bm = BitmapFactory.decodeStream(stream)

                                stream?.close()
                                bm?.asImageBitmap()

                            } catch (_: Exception) { null  }
                        } else null

                    }

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .border(2.dp, AppGreen, CircleShape)
                            .background(AppCardDark)
                            .clickable { onPickAvatar() },
                        contentAlignment = Alignment.Center
                    ) {
                        if(avatarBitmap != null){
                            Image(
                                bitmap = avatarBitmap,
                                contentDescription = "Avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (name.length >= 2) name.substring(0, 2).uppercase() else "JO",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppGreen
                                )

                                Text(
                                    text = "📷 Edit",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                            }
                        }

                    }

                    Spacer(modifier = Modifier.width(16.dp) )

                    Column{
                        Text(
                            text = name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Street collector",
                            fontSize = 13.sp,
                            color = AppTextMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, AppGreen, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "📷 ${spots.size} CATCHES COLLECTED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppGreen
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Editable Fields Form
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your name", color = AppTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AppGreen,
                        unfocusedBorderColor = AppBorderDark
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email · only visible to you", color = AppTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AppGreen,
                        unfocusedBorderColor = AppBorderDark
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Age Stepper Control
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppBackgroundDark)
                        .border(1.dp, AppBorderDark, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(text = "Age", fontSize = 12.sp, color = AppTextMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AppCardDark)
                                .clickable { if (age > 18) age-- },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "−", fontSize = 20.sp, color = Color.White)
                        }

                        Text(
                            text = "$age",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AppCardDark)
                                .clickable { age++ },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "+", fontSize = 20.sp, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country", color = AppTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AppGreen,
                        unfocusedBorderColor = AppBorderDark
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City", color = AppTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AppGreen,
                        unfocusedBorderColor = AppBorderDark
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons: Discard & Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Discard",
                        fontSize = 14.sp,
                        color = AppTextMuted,
                        modifier = Modifier
                            .clickable {
                                name = profile.name
                                email = profile.email
                                age = profile.age
                                country = profile.country
                                city = profile.city
                                isSavedMessageVisible = false
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (email.trim().lowercase() != profile.email.trim().lowercase() && !email.trim().endsWith("@exotichunt.com", ignoreCase = true)) {
                                showEmailVerifyDialog = true
                            } else {
                                AppRepository.updateUserProfile(
                                    profile.copy(
                                        name = name,
                                        email = email,
                                        age = age,
                                        country = country,
                                        city = city
                                    ),
                                    context = context
                                )
                                isSavedMessageVisible = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Save profile",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppBackgroundDark
                        )

                    }
                }
            }

            // Stats Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cars spotted card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppSurfaceDark)
                        .border(1.dp, AppBorderDark, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text(text = "📷", fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${spots.size}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Cars spotted",
                        fontSize = 12.sp,
                        color = AppTextMuted
                    )
                }

                // Tasks completed card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppSurfaceDark)
                        .border(1.dp, AppBorderDark, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text(text = "✓", fontSize = 20.sp, color = AppGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text( text = "${profile.tasksCompleted}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Tasks completed",
                        fontSize = 12.sp,
                        color = AppTextMuted
                    )
                }
            }

            //Favorite Car Section
            Column(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(AppSurfaceDark)
                    .border(1.dp, AppBorderDark, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Text( text = "THE DREAM GARAGE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = AppGreen
                )
                Text(text = "Favourite car",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppBackgroundDark)
                            .border(1.dp, AppBorderDark, RoundedCornerShape(12.dp))
                            .clickable { isFavDropdownExpanded = true }
                            .padding(14.dp)
                    ){
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text( text = selectedFavName,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(text = "▾", fontSize = 14.sp, color = AppGreen)
                        }
                    }

                    DropdownMenu(
                        expanded = isFavDropdownExpanded,
                        onDismissRequest = { isFavDropdownExpanded = false },
                        modifier = Modifier.background(AppCardDark)
                    ) {
                        spots.forEach { carSpot ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${carSpot.brand} ${carSpot.model}",
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                },
                                onClick ={
                                    selectedFavName = "${carSpot.brand} ${carSpot.model}"
                                    AppRepository.updateUserProfile(
                                        profile.copy(favoriteCarSpotId = carSpot.id),
                                        context = context

                                    )
                                    isFavDropdownExpanded = false

                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Every hunter has one. Pick a catch that makes you look twice.",
                    fontSize = 12.sp,
                    color = AppTextMuted
                )
            }

            // Make the simulation for 14 Day inactivity test look nICe
            Box(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppCardDark)
                    .border(1.dp, AppDayOrange, RoundedCornerShape(14.dp))
                    .clickable { AppRepository.simulateInactivityTimeout(context) }
                    .padding(14.dp),
                contentAlignment = Alignment.Center

            ) {
                Text(
                    text = "⏱️ Test 14-Day Inactivity Session Expiration",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppDayOrange
                )
            }

            // Sign out link
            Text(
                text = "Sign out of Exotic Hunt",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AppBlue,
                modifier = Modifier
                    .clickable { AppRepository.logoutUser(context) }
                    .padding(vertical = 8.dp)
            )

            // Delete account link
            Text(
                text = "Delete account",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AppRed,
                modifier = Modifier
                    .clickable { showDeleteAccountDialog = true }
                    .padding(vertical = 8.dp)

            )

            if (showEmailVerifyDialog){
                Dialog(onDismissRequest = { showEmailVerifyDialog = false }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(AppSurfaceDark)
                            .border(1.dp, AppBorderDark, RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("VERIFY NEW EMAIL", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AppGreen)
                            Text("Email Change Verification", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)

                            emailVerifyError?.let { err ->
                                Text(text = err, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, color = AppRed)
                            }

                            Text(text = "Enter 4-digit code sent to $email (Demo Code: 1234)", fontSize = 13.sp, color = AppTextMuted)

                            OutlinedTextField(
                                value = emailVerifyCode,
                                onValueChange = { emailVerifyCode = it; emailVerifyError = null },
                                label = { Text("Verification Code", color = AppTextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AppGreen, unfocusedBorderColor = AppBorderDark)
                            )

                            Button(
                                onClick = {
                                    if (emailVerifyCode.trim() == "1234" || emailVerifyCode.length == 4) {
                                        AppRepository.updateUserProfile(
                                            profile.copy(
                                                name = name,
                                                email = email,
                                                age = age,
                                                country = country,
                                                city = city
                                            ),
                                            context = context
                                        )
                                        isSavedMessageVisible = true
                                        showEmailVerifyDialog = false
                                        emailVerifyCode = ""
                                    } else {
                                        emailVerifyError = "❌ Invalid code. Try entering 1234"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AppGreen)
                            ) {
                                Text("Verify & Save Email", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppBackgroundDark)
                            }
                        }
                    }
                }
            }

            if (showDeleteAccountDialog) {
                Dialog(onDismissRequest = { showDeleteAccountDialog = false }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(AppSurfaceDark)
                            .border(1.dp, AppBorderDark, RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("DELETE ACCOUNT", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AppRed)
                            Text("Are you sure?", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                text = "Are you sure you want to permanently delete your account? All your saved catches, tasks, and profile details will be erased.",
                                fontSize = 13.sp,
                                color = AppTextMuted
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showDeleteAccountDialog = false },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = AppCardDark),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Cancel", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        showDeleteAccountDialog = false
                                        AppRepository.deleteUserAccount(context)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = AppRed),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Delete", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
