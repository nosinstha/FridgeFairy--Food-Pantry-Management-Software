package com.softwarica.fridgefairy.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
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
import com.softwarica.fridgefairy.MainActivity
import com.softwarica.fridgefairy.repo.UserRepoImpl
import com.softwarica.fridgefairy.viewmodel.UserViewModel
import com.softwarica.fridgefairy.viewmodel.UserViewModelFactory

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = UserRepoImpl()
        setContent {
            val viewModel: UserViewModel = viewModel(factory = UserViewModelFactory(repo))
            LoginBody(viewModel)
        }
    }
}

@Composable
fun LoginBody(viewModel: UserViewModel) {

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

    fun login() {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.login(email.trim(), password) { success, message ->
            if (success) {
                Toast.makeText(context, "Login successful", Toast.LENGTH_SHORT).show()
                context.startActivity(
                    Intent(context, ProfileActivity::class.java)
                        .putExtra(ProfileActivity.EXTRA_EMAIL, email.trim())
                )
            } else {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun resetPassword() {
        if (email.isBlank()) {
            Toast.makeText(context, "Enter your email first", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.forgetPassword(email.trim()) { _, message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFFFE9CF)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(20.dp)
                        .border(1.5.dp, brown, RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(brown)
                            .align(Alignment.Center)
                            .padding(bottom = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                "FridgeFairy",
                style = TextStyle(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = textDark
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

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
                    "Welcome",
                    style = TextStyle(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )
                )

                Text(
                    "Log in to your FridgeFairy account",
                    style = TextStyle(fontSize = 15.sp, color = Color.Gray),
                    modifier = Modifier.padding(top = 2.dp, bottom = 26.dp)
                )

                Text(
                    "Email",
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )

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

                Spacer(modifier = Modifier.height(19.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Password",
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "Forgot password?",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = brown
                        ),
                        modifier = Modifier.clickable {
                            context.startActivity(
                                Intent(context, ForgetPasswordActivity::class.java)
                            )
                        }
                    )
                }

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

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { login() },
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
                        if (isLoading) "Logging in..." else "Log in",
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
                        "New here?",
                        style = TextStyle(fontSize = 15.sp, color = Color.DarkGray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Create an account",
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = brown
                        ),
                        modifier = Modifier.clickable {
                            context.startActivity(Intent(context, RegisterActivity::class.java))
                        }
                    )
                }
            }
        }

        Text(
            "Track your pantry, cut food waste, and save money.",
            style = TextStyle(fontSize = 12.sp, color = Color.Gray),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginPreview() {
    val previewViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(FakeUserRepo())
    )

    LoginBody(viewModel = previewViewModel)
}