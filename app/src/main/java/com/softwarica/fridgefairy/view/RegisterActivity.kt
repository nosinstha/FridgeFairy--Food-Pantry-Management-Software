package com.softwarica.fridgefairy.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.softwarica.fridgefairy.model.UserModel
import com.softwarica.fridgefairy.repo.UserRepoImpl
import com.softwarica.fridgefairy.viewmodel.UserViewModel
import com.softwarica.fridgefairy.viewmodel.UserViewModelFactory

class RegisterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repo = UserRepoImpl()

        setContent {
            val viewModel: UserViewModel = viewModel(
                factory = UserViewModelFactory(repo)
            )

            RegistrationBody(viewModel)
        }
    }
}

@Composable
fun RegistrationBody(viewModel: UserViewModel) {

    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val isLoading by viewModel.loading.observeAsState(false)
    val context = LocalContext.current

    val orange = Color(0xFFFFA500)
    val brown = Color(0xFF5C3A00)
    val borderGray = Color(0xFFE0E0E0)
    val textDark = Color(0xFF1F1F1F)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = orange,
        unfocusedBorderColor = borderGray,
        cursorColor = orange
    )

    val labelStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold)

    fun goToLogin() {
        context.startActivity(Intent(context, LoginActivity::class.java))
        (context as? ComponentActivity)?.finish()
    }

    fun register() {
        when {
            name.isBlank() || gender.isBlank() || age.isBlank() ||
                    email.isBlank() || password.isBlank() -> {
                Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }

            age.toIntOrNull() == null || age.toInt() <= 0 -> {
                Toast.makeText(context, "Enter a valid age", Toast.LENGTH_SHORT).show()
            }

            password.length < 6 -> {
                Toast.makeText(
                    context,
                    "Password must be at least 6 characters",
                    Toast.LENGTH_SHORT
                ).show()
            }

            else -> {
                viewModel.register(email.trim(), password) { success, message, userId ->
                    if (success) {
                        val model = UserModel(
                            name = name.trim(),
                            gender = gender,
                            age = age,
                            email = email.trim()
                        )
                        viewModel.addUserToDatabase(userId, model) { saved, dbMessage ->
                            if (saved) {
                                Toast.makeText(
                                    context,
                                    "Registered successfully",
                                    Toast.LENGTH_SHORT
                                ).show()
                                goToLogin()
                            } else {
                                Toast.makeText(context, dbMessage, Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F1F1))
            .verticalScroll(rememberScrollState())
            .padding(vertical = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, borderGray),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                Text(
                    "Create account",
                    style = TextStyle(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )
                )

                Text(
                    "Join FridgeFairy in a few steps",
                    style = TextStyle(fontSize = 15.sp, color = Color.Gray),
                    modifier = Modifier.padding(top = 3.dp, bottom = 26.dp)
                )

                Text("Full name", style = labelStyle)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    shape = RoundedCornerShape(4.dp),
                    colors = fieldColors,
                    singleLine = true,
                    placeholder = { Text("Your name", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Gender", style = labelStyle)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Male", "Female", "Other").forEach { option ->
                        val selected = gender == option
                        Card(
                            shape = RoundedCornerShape(50),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) orange else Color.White
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) orange else borderGray
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { gender = option }
                        ) {
                            Text(
                                option,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) Color.Black else Color.DarkGray
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Age", style = labelStyle)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = age,
                    onValueChange = { input ->
                        if (input.length <= 3 && input.all { it.isDigit() }) age = input
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = fieldColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("25", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Email", style = labelStyle)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    shape = RoundedCornerShape(4.dp),
                    colors = fieldColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    placeholder = { Text("you@example.com", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Password", style = labelStyle)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    shape = RoundedCornerShape(4.dp),
                    colors = fieldColors,
                    singleLine = true,
                    visualTransformation = if (showPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    placeholder = { Text("••••••••", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Checkbox(
                        checked = showPassword,
                        onCheckedChange = { showPassword = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = orange,
                            uncheckedColor = borderGray
                        )
                    )
                    Text(
                        "Show password",
                        style = TextStyle(fontSize = 13.sp, color = Color.DarkGray)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { register() },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = orange,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        if (isLoading) "Creating account..." else "Create account",
                        style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Already have an account?",
                        style = TextStyle(fontSize = 15.sp, color = Color.DarkGray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Log in",
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = brown
                        ),
                        modifier = Modifier.clickable { goToLogin() }
                    )
                }
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistrationPreview() {
    val previewViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(FakeUserRepo())
    )

    RegistrationBody(viewModel = previewViewModel)
}