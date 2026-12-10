package com.softwarica.fridgefairy.view

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.softwarica.fridgefairy.MainActivity
import com.softwarica.fridgefairy.model.UserModel
import com.softwarica.fridgefairy.repo.ProfileRepoImpl
import com.softwarica.fridgefairy.viewmodel.ProfileViewModel
import com.softwarica.fridgefairy.viewmodel.ProfileViewModelFactory

private val Orange = Color(0xFFFFA500)
private val Brown = Color(0xFF5C3A00)
private val LightOrange = Color(0xFFFFEEDD)
private val BorderGray = Color(0xFFE0E0E0)
private val FieldGray = Color(0xFFF1F1F1)
private val TextDark = Color(0xFF1F1F1F)
private val TextGray = Color(0xFF6B6B6B)
private val Red = Color(0xFF9B1C1C)

class ProfileActivity : ComponentActivity() {

    companion object {
        const val EXTRA_EMAIL = "extra_email"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val email = intent.getStringExtra(EXTRA_EMAIL).orEmpty()
        val prefs = getSharedPreferences("profile", Context.MODE_PRIVATE)
        val repo = ProfileRepoImpl()

        setContent {
            val viewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(repo))
            val context = LocalContext.current

            val user by viewModel.profile.observeAsState()
            val isLoading by viewModel.loading.observeAsState(false)
            val newImage by viewModel.newImage.observeAsState()

            var pantry by remember { mutableStateOf(prefs.getBoolean("$email.pantry", true)) }
            var tips by remember { mutableStateOf(prefs.getBoolean("$email.tips", true)) }

            fun toast(message: String) {
                Toast.makeText(context.applicationContext, message, Toast.LENGTH_SHORT).show()
            }

            LaunchedEffect(Unit) {
                if (viewModel.profile.value == null) viewModel.loadProfile { toast(it) }
            }

            val picker = rememberLauncherForActivityResult(
                ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    viewModel.selectImage(context.contentResolver, uri) { toast(it) }
                }
            }

            ProfileBody(
                user = user ?: UserModel(email = email),
                image = newImage ?: user?.profileImage.orEmpty(),
                canSave = user != null && !isLoading,
                pantryReminders = pantry,
                wasteTips = tips,
                onPickImage = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onSave = { name, age, gender ->
                    viewModel.updateProfile(name, age, gender) { _, message -> toast(message) }
                },
                onPantryChange = {
                    pantry = it
                    prefs.edit().putBoolean("$email.pantry", it).apply()
                },
                onTipsChange = {
                    tips = it
                    prefs.edit().putBoolean("$email.tips", it).apply()
                },
                onBack = {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                },
                onLogout = {
                    viewModel.logout()
                    val loginIntent = Intent(this, LoginActivity::class.java)
                    loginIntent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(loginIntent)
                }
            )
        }
    }
}

@Composable
fun ProfileBody(
    user: UserModel,
    image: String,
    canSave: Boolean,
    pantryReminders: Boolean,
    wasteTips: Boolean,
    onPickImage: () -> Unit,
    onSave: (name: String, age: String, gender: String) -> Unit,
    onPantryChange: (Boolean) -> Unit,
    onTipsChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    var name by rememberSaveable(user.name) { mutableStateOf(user.name) }
    var age by rememberSaveable(user.age) { mutableStateOf(user.age) }
    var gender by rememberSaveable(user.gender) { mutableStateOf(user.gender) }

    val displayName = user.name.ifBlank { user.email.substringBefore("@") }
    val photo = remember(image) { decodeImage(image)?.asImageBitmap() }

    fun save() {
        val ageNumber = age.toIntOrNull()
        when {
            name.isBlank() ->
                Toast.makeText(context, "Enter your name", Toast.LENGTH_SHORT).show()
            ageNumber == null || ageNumber !in 1..120 ->
                Toast.makeText(context, "Enter a valid age", Toast.LENGTH_SHORT).show()
            gender.isBlank() ->
                Toast.makeText(context, "Select your gender", Toast.LENGTH_SHORT).show()
            else -> onSave(name.trim(), age, gender)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextDark)
            }
            Text(
                "Profile & Settings",
                style = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold, color = TextDark),
                modifier = Modifier.align(Alignment.Center)
            )
        }
        HorizontalDivider(color = BorderGray)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FieldGray)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 32.dp)
        ) {
            ProfileCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(LightOrange)
                                .clickable(onClick = onPickImage),
                            contentAlignment = Alignment.Center
                        ) {
                            if (photo != null) {
                                Image(
                                    bitmap = photo,
                                    contentDescription = "Change profile picture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    initials(displayName),
                                    style = TextStyle(
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Brown
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                displayName,
                                style = TextStyle(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(user.email, style = TextStyle(fontSize = 12.sp, color = TextGray))
                        }
                        Text(
                            "USER",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Brown
                            ),
                            modifier = Modifier
                                .background(LightOrange, RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        "Change photo",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Brown
                        ),
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clickable(onClick = onPickImage)
                    )

                    FieldLabel("Display Name")
                    ProfileField(value = name, onValueChange = { name = it })

                    FieldLabel("Age")
                    ProfileField(
                        value = age,
                        onValueChange = { input ->
                            if (input.length <= 3 && input.all { it.isDigit() }) age = input
                        },
                        keyboardType = KeyboardType.Number
                    )

                    FieldLabel("Gender")
                    GenderDropdown(selected = gender, onSelect = { gender = it })

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { save() },
                        enabled = canSave,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Orange,
                            contentColor = TextDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                    ) {
                        Text("Save Profile", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                "Notification Preferences",
                style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextDark),
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp)
            )

            PreferenceCard(
                title = "Pantry Check-In Reminders",
                description = "Scheduled local notifications (WorkManager) at 5 days and " +
                        "10 days after listing if the item is still in the pantry, plus " +
                        "approaching expiry alerts. No reminders are sent for used-up or " +
                        "spoiled items.",
                checked = pantryReminders,
                onCheckedChange = onPantryChange,
                icon = {
                    Icon(
                        Icons.Filled.Notifications,
                        null,
                        tint = Brown,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            PreferenceCard(
                title = "Waste Awareness Tips",
                description = "Educational notification shown when recording spoiled food:",
                checked = wasteTips,
                onCheckedChange = onTipsChange,
                icon = { LeafIcon() }
            ) {
                Text(
                    "\"FridgeFairy – Waste less, care more: You lost Rs. 100 worth of " +
                            "tomatoes. Try storing fresh tomatoes stem-side down away from " +
                            "direct sunlight.\"",
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        fontStyle = FontStyle.Italic,
                        color = TextDark
                    ),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .background(FieldGray)
                        .border(1.dp, BorderGray)
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFFF5A3A3)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFFFFF1F1),
                    contentColor = Red
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun decodeImage(text: String): Bitmap? = runCatching {
    val bytes = Base64.decode(text, Base64.NO_WRAP)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}.getOrNull()

private fun initials(name: String): String =
    name.trim()
        .split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

@Composable
private fun ProfileCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark),
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
    )
}

private val FieldModifier = Modifier
    .fillMaxWidth()
    .height(38.dp)
    .background(FieldGray)
    .border(1.dp, BorderGray)

@Composable
private fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 14.sp, color = TextDark),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = FieldModifier,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                innerTextField()
            }
        }
    )
}

@Composable
private fun GenderDropdown(selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = FieldModifier
                .clickable { expanded = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                selected.ifBlank { "Select gender" },
                style = TextStyle(
                    fontSize = 14.sp,
                    color = if (selected.isBlank()) TextGray else TextDark
                ),
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Filled.ArrowDropDown, null, tint = TextGray)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Female", "Male", "Other", "Prefer not to say").forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PreferenceCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: @Composable () -> Unit,
    extra: @Composable () -> Unit = {}
) {
    ProfileCard {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                icon()
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    title,
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (checked) Orange else Color.White)
                        .border(1.5.dp, if (checked) Orange else BorderGray, CircleShape)
                        .clickable { onCheckedChange(!checked) },
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Icon(
                            Icons.Filled.Check,
                            "Enabled",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            Text(
                description,
                style = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp, color = TextGray),
                modifier = Modifier.padding(top = 8.dp)
            )
            extra()
        }
    }
}

@Composable
private fun LeafIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val leaf = Path().apply {
            moveTo(w * 0.15f, h * 0.85f)
            cubicTo(w * 0.05f, h * 0.35f, w * 0.4f, h * 0.15f, w * 0.9f, h * 0.15f)
            cubicTo(w * 0.9f, h * 0.65f, w * 0.65f, h * 0.95f, w * 0.15f, h * 0.85f)
            moveTo(w * 0.15f, h * 0.85f)
            lineTo(w * 0.55f, h * 0.5f)
        }
        drawPath(leaf, color = Brown, style = Stroke(width = 1.5.dp.toPx()))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfilePreview() {
    ProfileBody(
        user = UserModel(
            name = "Ananya Sharma",
            age = "22",
            gender = "Female",
            email = "ananya.sharma@email.com"
        ),
        image = "",
        canSave = true,
        pantryReminders = true,
        wasteTips = true,
        onPickImage = {},
        onSave = { _, _, _ -> },
        onPantryChange = {},
        onTipsChange = {},
        onBack = {},
        onLogout = {}
    )
}