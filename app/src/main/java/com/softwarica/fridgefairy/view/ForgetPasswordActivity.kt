package com.softwarica.fridgefairy.view


import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.softwarica.fridgefairy.repo.UserRepoImpl
import com.softwarica.fridgefairy.viewmodel.ForgetPasswordViewModel
import com.softwarica.fridgefairy.viewmodel.ForgetPasswordViewModelFactory
// FridgeFairy Colors
private val Orange = Color(0xFFFFA500)
private val Brown = Color(0xFF5C3A00)
private val BackgroundGray = Color(0xFFF1F1F1)
private val BorderGray = Color(0xFFE0E0E0)
private val TextDark = Color(0xFF1F1F1F)

class ForgetPasswordActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val repo = UserRepoImpl()

        setContent {

            val forgetPasswordViewModel: ForgetPasswordViewModel =
                viewModel(
                    factory = ForgetPasswordViewModelFactory(repo)
                )

            ForgotPasswordBody(
                viewModel = forgetPasswordViewModel,
                onBackClick = {
                    finish()
                }
            )
        }
    }
}

@Composable
fun ForgotPasswordBody(
    viewModel: ForgetPasswordViewModel,
    onBackClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    val isLoading by viewModel.loading.observeAsState(false)
    val context = LocalContext.current

    fun resetPassword() {
        if (email.isBlank()) {
            Toast.makeText(
                context,
                "Please enter your email address",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email.trim()).matches()
        ) {
            Toast.makeText(
                context,
                "Please enter a valid email address",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        viewModel.forgetPassword(email.trim()) { success, message ->

            Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
            ).show()

            if (success) {
                onBackClick()
            }
        }
    }

    ForgotPasswordContent(
        email = email,
        onEmailChange = { email = it },
        isLoading = isLoading,
        onResetClick = { resetPassword() },
        onBackClick = onBackClick
    )
}

@Composable
fun ForgotPasswordContent(
    email: String,
    onEmailChange: (String) -> Unit,
    isLoading: Boolean = false,
    onResetClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = Orange,
        unfocusedBorderColor = BorderGray,
        cursorColor = Orange,
        focusedLabelColor = Brown,
        unfocusedLabelColor = Color.Gray
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Back Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Brown
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // App Logo and Name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Color(0xFFFFE9CF),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LockReset,
                    contentDescription = "Reset password",
                    tint = Brown,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "FridgeFairy",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Main Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                BorderGray
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    text = "Forgot Password?",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Don't worry! It happens. Enter your registered email address and we'll send you a password reset link.",
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Email Label
                Text(
                    text = "Email Address",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Email Field
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "you@example.com",
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = null,
                            tint = Brown
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onResetClick() }
                    )
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Reset Button
                Button(
                    onClick = onResetClick,
                    enabled = email.isNotBlank() && !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Orange,
                        contentColor = Color.Black,
                        disabledContainerColor = Orange.copy(alpha = 0.5f)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Send Reset Link",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Back to Login
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Remember your password?",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.width(5.dp))

                    Text(
                        text = "Log in",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Brown,
                        modifier = Modifier.clickable {
                            onBackClick()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Track your pantry, cut food waste, and save money.",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

// Android Studio Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Forgot Password"
)
@Composable
fun ForgotPasswordPreview() {
    ForgotPasswordContent(
        email = "alex@example.com",
        onEmailChange = {}
    )
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Forgot Password - Empty"
)
@Composable
fun ForgotPasswordEmptyPreview() {
    ForgotPasswordContent(
        email = "",
        onEmailChange = {}
    )
}
