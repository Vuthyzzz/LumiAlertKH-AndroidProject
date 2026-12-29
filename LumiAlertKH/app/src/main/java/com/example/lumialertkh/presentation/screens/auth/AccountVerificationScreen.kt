package com.example.lumialertkh.presentation.screens.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.data.mock.MockAuthRepository
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextSecondary
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@Composable
fun AccountVerificationScreen(
    navController: NavController,
    authRepository: AuthRepository,
    email: String,
    phone: String
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var emailCode by remember { mutableStateOf("") }
    var phoneCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("Choose a verification method to complete setup.") }
    var loading by remember { mutableStateOf(false) }

    fun finishIfPossible() {
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Welcome.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Hero Header
            AuthHeader(
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Welcome.route)
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Main Title Box
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Verify Your Account",
                        style = MaterialTheme.typography.titleLarge,
                        color = DarkBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }

                Text(
                    text = "Verify your email or phone number to secure your account and unlock full safety features.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Account Contact Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Registered Contacts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = DarkBlue.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (email.isNotBlank()) email else "No email provided",
                                fontSize = 14.sp,
                                color = DarkBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = DarkBlue.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (phone.isNotBlank()) phone else "No phone number provided",
                                fontSize = 14.sp,
                                color = DarkBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Status Message Box
                if (message.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.contains("verified", ignoreCase = true) || message.contains("sent", ignoreCase = true))
                                SafetyGreen.copy(alpha = 0.1f)
                            else
                                PrimaryBlue.copy(alpha = 0.08f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (message.contains("verified", ignoreCase = true))
                                    Icons.Default.CheckCircle
                                else
                                    Icons.Default.Info,
                                contentDescription = null,
                                tint = if (message.contains("verified", ignoreCase = true)) SafetyGreen else PrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = message,
                                fontSize = 13.sp,
                                color = DarkBlue,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // --- SECTION 1: EMAIL VERIFICATION ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MarkEmailRead,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Email Verification",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkBlue
                                )
                                Text(
                                    text = "Verify using OTP code or direct link",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = emailCode,
                            onValueChange = { if (it.length <= 6) emailCode = it.filter(Char::isDigit) },
                            label = { Text("Email OTP Code") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    loading = true
                                    scope.launch {
                                        authRepository.sendEmailOtp(email)
                                            .onSuccess { message = "Email OTP sent to $email" }
                                            .onFailure { message = it.message ?: "Could not send email OTP" }
                                        loading = false
                                    }
                                },
                                enabled = !loading && email.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Text("Send OTP", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = {
                                    loading = true
                                    scope.launch {
                                        authRepository.verifyEmailOtp(email, emailCode)
                                            .onSuccess { message = "Email OTP verified successfully!" }
                                            .onFailure { message = it.message ?: "Invalid email OTP" }
                                        loading = false
                                    }
                                },
                                enabled = !loading && emailCode.length == 6,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Verify OTP", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Alternative: Link Verification",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    loading = true
                                    scope.launch {
                                        authRepository.sendEmailVerificationLink()
                                            .onSuccess { message = "Firebase verification link sent to $email" }
                                            .onFailure { message = it.message ?: "Could not send verification link" }
                                        loading = false
                                    }
                                },
                                enabled = !loading,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                shape = RoundedCornerShape(21.dp)
                            ) {
                                Text("Send Link", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }

                            OutlinedButton(
                                onClick = {
                                    loading = true
                                    scope.launch {
                                        authRepository.reloadEmailVerification()
                                            .onSuccess { verified ->
                                                message = if (verified) "Email link verified successfully!" else "Email is not verified yet"
                                            }
                                            .onFailure { message = it.message ?: "Could not check email verification" }
                                        loading = false
                                    }
                                },
                                enabled = !loading,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                shape = RoundedCornerShape(21.dp)
                            ) {
                                Text("Check Link", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- SECTION 2: PHONE SMS VERIFICATION ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(SafetyGreen.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sms,
                                    contentDescription = null,
                                    tint = SafetyGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Phone SMS Verification",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkBlue
                                )
                                Text(
                                    text = "Send SMS code to your registered mobile",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = phoneCode,
                            onValueChange = { if (it.length <= 6) phoneCode = it.filter(Char::isDigit) },
                            label = { Text("Phone SMS Code") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafetyGreen,
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (activity == null || phone.isBlank()) {
                                        message = "Phone number and Activity context are required"
                                        return@OutlinedButton
                                    }

                                    loading = true
                                    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                            scope.launch {
                                                val user = FirebaseAuth.getInstance().currentUser
                                                val result = if (user != null) {
                                                    TasksResult.link(user, credential)
                                                } else {
                                                    TasksResult.signIn(credential)
                                                }
                                                loading = false
                                                message = if (result) "Phone number verified" else "Phone verification failed"
                                                if (result) finishIfPossible()
                                            }
                                        }

                                        override fun onVerificationFailed(exception: FirebaseException) {
                                            loading = false
                                            message = exception.localizedMessage ?: "Phone verification failed"
                                        }

                                        override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                                            verificationId = id
                                            loading = false
                                            message = "SMS code sent to $phone"
                                        }
                                    }

                                    val normalizedPhone = if (phone.startsWith("+")) phone else "+855${phone.trimStart('0')}"
                                    val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                                        .setPhoneNumber(normalizedPhone)
                                        .setTimeout(60L, TimeUnit.SECONDS)
                                        .setActivity(activity)
                                        .setCallbacks(callbacks)
                                        .build()
                                    PhoneAuthProvider.verifyPhoneNumber(options)
                                },
                                enabled = !loading && phone.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Text("Send SMS", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = {
                                    val id = verificationId
                                    if (id == null) {
                                        message = "Please send SMS first to receive a code"
                                        return@Button
                                    }
                                    loading = true
                                    val credential = PhoneAuthProvider.getCredential(id, phoneCode)
                                    val user = FirebaseAuth.getInstance().currentUser
                                    val task = if (user != null) user.linkWithCredential(credential) else
                                        FirebaseAuth.getInstance().signInWithCredential(credential)
                                    task.addOnSuccessListener {
                                        loading = false
                                        message = "Phone number verified"
                                        finishIfPossible()
                                    }.addOnFailureListener {
                                        loading = false
                                        message = it.localizedMessage ?: "Phone verification failed"
                                    }
                                },
                                enabled = !loading && phoneCode.length == 6,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen)
                            ) {
                                Text("Verify SMS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Loading Indicator if active
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(bottom = 12.dp)
                            .size(24.dp),
                        strokeWidth = 2.dp,
                        color = PrimaryBlue
                    )
                }

                // Continue to App Button
                Button(
                    onClick = ::finishIfPossible,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Continue to App",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private object TasksResult {
    suspend fun link(user: FirebaseUser, credential: PhoneAuthCredential): Boolean =
        try {
            com.google.android.gms.tasks.Tasks.await(user.linkWithCredential(credential))
            true
        } catch (_: Exception) { false }

    suspend fun signIn(credential: PhoneAuthCredential): Boolean =
        try {
            com.google.android.gms.tasks.Tasks.await(FirebaseAuth.getInstance().signInWithCredential(credential))
            true
        } catch (_: Exception) { false }
}

@Preview(showBackground = true)
@Composable
private fun AccountVerificationScreenPreview() {
    RoadPulseKHTheme {
        AccountVerificationScreen(
            navController = rememberNavController(),
            authRepository = MockAuthRepository(),
            email = "user@example.com",
            phone = "+85512345678"
        )
    }
}
