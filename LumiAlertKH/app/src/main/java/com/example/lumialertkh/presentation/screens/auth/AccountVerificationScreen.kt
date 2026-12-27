package com.example.lumialertkh.presentation.screens.auth

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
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
    var message by remember { mutableStateOf("Choose a verification method") }
    var loading by remember { mutableStateOf(false) }

    fun finishIfPossible() {
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Welcome.route) { inclusive = true }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Verify your account", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = emailCode,
            onValueChange = { if (it.length <= 6) emailCode = it.filter(Char::isDigit) },
            label = { Text("Email OTP code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                loading = true
                scope.launch {
                    authRepository.sendEmailOtp(email)
                        .onSuccess { message = "Email OTP sent to $email" }
                        .onFailure { message = it.message ?: "Could not send email OTP" }
                    loading = false
                }
            }, enabled = !loading) { Text("Send email OTP") }

            Button(onClick = {
                loading = true
                scope.launch {
                    authRepository.verifyEmailOtp(email, emailCode)
                        .onSuccess { message = "Email OTP verified" }
                        .onFailure { message = it.message ?: "Invalid email OTP" }
                    loading = false
                }
            }, enabled = !loading && emailCode.length == 6) { Text("Verify") }
        }

        Spacer(Modifier.height(24.dp))

        Button(onClick = {
            loading = true
            scope.launch {
                authRepository.sendEmailVerificationLink()
                    .onSuccess { message = "Firebase verification link sent to $email" }
                    .onFailure { message = it.message ?: "Could not send verification link" }
                loading = false
            }
        }, enabled = !loading) { Text("Send Firebase email link") }

        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            loading = true
            scope.launch {
                authRepository.reloadEmailVerification()
                    .onSuccess { verified ->
                        message = if (verified) "Email link verified" else "Email is not verified yet"
                    }
                    .onFailure { message = it.message ?: "Could not check email verification" }
                loading = false
            }
        }, enabled = !loading) { Text("Check email link") }

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = phoneCode,
            onValueChange = { if (it.length <= 6) phoneCode = it.filter(Char::isDigit) },
            label = { Text("Phone SMS code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (activity == null || phone.isBlank()) {
                    message = "Phone number and an Activity context are required"
                    return@Button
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
            }, enabled = !loading) { Text("Send SMS") }

            Button(onClick = {
                val id = verificationId
                if (id == null) {
                    message = "Send SMS first"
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
            }, enabled = !loading && phoneCode.length == 6) { Text("Verify") }
        }

        Spacer(Modifier.height(16.dp))
        if (loading) CircularProgressIndicator()
        Text(message)

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = ::finishIfPossible) { Text("Continue to app") }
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

