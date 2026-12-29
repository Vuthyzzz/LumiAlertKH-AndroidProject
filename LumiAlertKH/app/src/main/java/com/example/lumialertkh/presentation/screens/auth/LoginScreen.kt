package com.example.lumialertkh.presentation.screens.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.R
import com.example.lumialertkh.core.network.NetworkStatus
import com.example.lumialertkh.core.network.UiError
import com.example.lumialertkh.data.auth.GoogleAuthConfig
import com.example.lumialertkh.data.auth.FacebookSignInConfig
import com.example.lumialertkh.data.mock.MockAuthRepository
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.facebook.FacebookException
import com.facebook.FacebookSdk
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.facebook.FacebookCallback
import kotlinx.coroutines.launch

enum class AuthTab { LOGIN, REGISTER }

@Composable
fun LoginScreen(
    navController: NavController,
    authRepository: AuthRepository
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorDialog by remember { mutableStateOf<UiError?>(null) }
    var retryAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var googleLoading by remember { mutableStateOf(false) }
    var facebookLoading by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    DisposableEffect(authRepository) {
        if (!FacebookSignInConfig.isConfigured()) {
            return@DisposableEffect onDispose {}
        }

        val callback = object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) {
                facebookLoading = true
                scope.launch {
                    authRepository.signInWithFacebook(result.accessToken.token)
                        .onSuccess {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                        .onFailure { throwable ->
                            Log.e("FacebookSignIn", "Firebase sign-in failed", throwable)
                            retryAction = null
                            errorDialog = authUiError(throwable, NetworkStatus.isOnline(appContext))
                        }
                    facebookLoading = false
                }
            }

            override fun onCancel() {
                facebookLoading = false
            }

            override fun onError(error: FacebookException) {
                facebookLoading = false
                Log.e("FacebookSignIn", "Facebook login failed", error)
                errorDialog = UiError(
                    R.string.auth_error_title,
                    R.string.facebook_sign_in_failed
                )
            }
        }

        runCatching {
            if (!FacebookSdk.isInitialized()) {
                FacebookSdk.sdkInitialize(appContext)
            }
            LoginManager.getInstance().registerCallback(
                FacebookSignInConfig.callbackManager,
                callback
            )
        }.onFailure { e ->
            Log.e("FacebookSignIn", "Failed to register Facebook callback", e)
        }

        onDispose {
            runCatching {
                if (FacebookSignInConfig.isConfigured() && FacebookSdk.isInitialized()) {
                    LoginManager.getInstance().unregisterCallback(FacebookSignInConfig.callbackManager)
                }
            }
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (idToken != null) {
                googleLoading = true
                scope.launch {
                    authRepository.signInWithGoogle(idToken)
                        .onSuccess {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                        .onFailure { throwable ->
                            Log.e("GoogleSignIn", "Firebase sign-in failed", throwable)
                            retryAction = null
                            errorDialog = authUiError(throwable, NetworkStatus.isOnline(appContext))
                        }
                    googleLoading = false
                }
            } else {
                googleLoading = false
                Log.e("GoogleSignIn", "GoogleIdToken is null! Account: ${account?.email}")
                errorDialog = UiError(R.string.auth_error_title, R.string.google_sign_in_failed)
            }
        } catch (e: ApiException) {
            googleLoading = false
            Log.e("GoogleSignIn", "GoogleSignInClient failed with statusCode: ${e.statusCode} (${e.message})", e)
            if (e.statusCode != CommonStatusCodes.CANCELED) {
                if (e.statusCode == 10) {
                    errorMessage = "Developer Error (10): Missing SHA-1 fingerprint in Firebase Console."
                }
                errorDialog = UiError(R.string.auth_error_title, R.string.google_sign_in_failed)
            }
        }
    }

    val launchLegacyGoogleSignIn = {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(GoogleAuthConfig.WEB_CLIENT_ID)
            .requestEmail()
            .build()
        val googleSignInClient = GoogleSignIn.getClient(context, gso)
        googleSignInLauncher.launch(googleSignInClient.signInIntent)
    }

    val welcomeBackText = stringResource(R.string.welcome_back)
    val signinAccountSubtitle = stringResource(R.string.signin_account_subtitle)
    val emailOrPhoneHint = stringResource(R.string.email_or_phone_hint)
    val passwordHint = stringResource(R.string.password_hint)
    val rememberMeText = stringResource(R.string.remember_me)
    val forgotPasswordText = stringResource(R.string.forgot_password)
    val signInText = stringResource(R.string.sign_in)
    val fillFieldsError = stringResource(R.string.error_fill_fields)
    val orText = stringResource(R.string.or_divider)
    val googleText = stringResource(R.string.continue_with_google)
    val facebookText = stringResource(R.string.continue_with_facebook)

    var attemptLogin: () -> Unit = {}
    attemptLogin = {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = fillFieldsError
        } else if (!loading) {
            focusManager.clearFocus()
            scope.launch {
                loading = true
                errorMessage = null
                authRepository.login(email, password, remember = rememberMe)
                    .onSuccess {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
                    .onFailure { error ->
                        errorDialog = authUiError(error, NetworkStatus.isOnline(appContext))
                        retryAction = attemptLogin
                    }
                loading = false
            }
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
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Segmented Tabs [Login | Register]
                AuthSegmentedTabs(
                    selectedTab = AuthTab.LOGIN,
                    onTabSelected = { tab ->
                        if (tab == AuthTab.REGISTER) {
                            navController.navigate(Screen.Register.route)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Welcome Back Header
                Text(
                    text = welcomeBackText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = signinAccountSubtitle,
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Error banner
                errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                // Email or Phone input
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = { Text(emailOrPhoneHint) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Email, contentDescription = "Email Icon", tint = PrimaryBlue)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Password input
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text(passwordHint) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = "Password Icon", tint = PrimaryBlue)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { attemptLogin() }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Remember Me & Forgot Password
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { rememberMe = !rememberMe }
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
                        )
                        Text(
                            text = rememberMeText,
                            fontSize = 13.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    TextButton(onClick = { navController.navigate(Screen.ForgotPassword.route) }) {
                        Text(
                            text = forgotPasswordText,
                            fontSize = 13.sp,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Login Button
                Button(
                    onClick = attemptLogin,
                    enabled = !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Login,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = signInText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // "or" divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFCBD5E1)
                    )
                    Text(
                        text = orText,
                        modifier = Modifier.padding(horizontal = 12.dp),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFCBD5E1)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Continue with Google
                OutlinedButton(
                    onClick = {
                        if (googleLoading) return@OutlinedButton
                        scope.launch {
                            googleLoading = true
                            errorMessage = null
                            try {
                                val credentialManager = CredentialManager.create(context)
                                val request = GetCredentialRequest.Builder()
                                    .addCredentialOption(
                                        GetGoogleIdOption.Builder()
                                            .setServerClientId(GoogleAuthConfig.WEB_CLIENT_ID)
                                            .setFilterByAuthorizedAccounts(false)
                                            .setAutoSelectEnabled(false)
                                            .build()
                                    )
                                    .build()

                                val response = credentialManager.getCredential(
                                    context = context,
                                    request = request
                                )
                                val credential = response.credential

                                if (credential is CustomCredential &&
                                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                ) {
                                    val idToken = GoogleIdTokenCredential
                                        .createFrom(credential.data)
                                        .idToken

                                    authRepository.signInWithGoogle(idToken)
                                        .onSuccess {
                                            navController.navigate(Screen.Home.route) {
                                                popUpTo(Screen.Welcome.route) { inclusive = true }
                                            }
                                        }
                                        .onFailure { throwable ->
                                            Log.e("GoogleSignIn", "Firebase sign-in failed", throwable)
                                            retryAction = null
                                            errorDialog = authUiError(throwable, NetworkStatus.isOnline(appContext))
                                        }
                                    googleLoading = false
                                } else {
                                    Log.w("GoogleSignIn", "Credential is not GoogleIdToken, using fallback")
                                    launchLegacyGoogleSignIn()
                                }
                            } catch (_: GetCredentialCancellationException) {
                                googleLoading = false
                            } catch (e: NoCredentialException) {
                                Log.w("GoogleSignIn", "CredentialManager returned NoCredentialException, launching legacy Google Sign-In intent...")
                                launchLegacyGoogleSignIn()
                            } catch (exception: GetCredentialException) {
                                Log.w("GoogleSignIn", "CredentialManager failed: ${exception.type} - ${exception.message}, launching legacy Google Sign-In intent...")
                                launchLegacyGoogleSignIn()
                            }
                        }
                    },
                    enabled = !googleLoading && !facebookLoading && !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                ) {
                    if (googleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = PrimaryBlue
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_google),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = googleText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        if (facebookLoading || googleLoading || loading) return@OutlinedButton
                        errorMessage = null
                        if (!FacebookSignInConfig.isConfigured()) {
                            errorDialog = UiError(
                                R.string.auth_error_title,
                                R.string.facebook_not_configured
                            )
                            return@OutlinedButton
                        }
                        val activity = context.findActivity()
                        if (activity == null) {
                            errorDialog = UiError(
                                R.string.auth_error_title,
                                R.string.facebook_sign_in_failed
                            )
                            return@OutlinedButton
                        }
                        facebookLoading = true
                        try {
                            LoginManager.getInstance().logInWithReadPermissions(
                                activity,
                                listOf("email", "public_profile")
                            )
                        } catch (exception: Exception) {
                            facebookLoading = false
                            Log.e("FacebookSignIn", "Could not start Facebook login", exception)
                            errorDialog = UiError(
                                R.string.auth_error_title,
                                R.string.facebook_sign_in_failed
                            )
                        }
                    },
                    enabled = !facebookLoading && !googleLoading && !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                ) {
                    if (facebookLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = PrimaryBlue
                        )
                    } else {
                        Text(
                            text = "f",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1877F2)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = facebookText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Register Promo Banner Card
                AuthRegisterPromoCard(
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route)
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Footer Action Bar
                //AuthFooterActionBar()
            }
        }

        // Network / server / sign-in error dialog
        errorDialog?.let { error ->
            AlertDialog(
                onDismissRequest = { errorDialog = null },
                title = { Text(stringResource(error.titleRes), fontWeight = FontWeight.Bold) },
                text = { Text(stringResource(error.messageRes)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (error.messageRes == R.string.google_no_account) {
                                try {
                                    val intent = Intent(Settings.ACTION_ADD_ACCOUNT).apply {
                                        putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
                                    }
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    try {
                                        val intent = Intent(Settings.ACTION_SETTINGS)
                                        context.startActivity(intent)
                                    } catch (_: Exception) {}
                                }
                            }
                            errorDialog = null
                        }
                    ) {
                        Text(
                            text = if (error.messageRes == R.string.google_no_account) {
                                stringResource(R.string.add_account)
                            } else {
                                stringResource(R.string.dialog_close)
                            },
                            color = PrimaryBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                dismissButton = if (error.messageRes == R.string.google_no_account) {
                    {
                        TextButton(onClick = { errorDialog = null }) {
                            Text(
                                text = stringResource(R.string.cancel),
                                color = TextSecondary,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                } else if (error.retryable && retryAction != null) {
                    {
                        TextButton(onClick = {
                            val retry = retryAction
                            errorDialog = null
                            retry?.invoke()
                        }) {
                            Text(
                                text = stringResource(R.string.retry),
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun AuthHeader(
    modifier: Modifier = Modifier,
    selectedLanguage: String = "KH",
    onLanguageClick: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF004494), // Deep Navy
                        Color(0xFF005DC7), // Dark Blue
                        Color(0xFF0075FF)  // Vibrant Primary Blue
                    )
                )
            )
            .padding(top = 16.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
//                if (onBack != null) {
//                    IconButton(
//                        onClick = onBack,
//                        modifier = Modifier
//                            .size(40.dp)
//                            .clip(CircleShape)
//                            .background(Color.White.copy(alpha = 0.18f))
//                    ) {
//                        Icon(
//                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                            contentDescription = stringResource(R.string.go_back),
//                            tint = Color.White
//                        )
//                    }
//                } else {
//                    Spacer(modifier = Modifier.size(40.dp))
//                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        //.background(Color.White.copy(alpha = 0.9f))
                        .clickable { onLanguageClick() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically,
//                        horizontalArrangement = Arrangement.spacedBy(4.dp)
//                    )
//                    {
//                        Text(text = "🇰🇭", fontSize = 14.sp)
//                        Text(
//                            text = selectedLanguage,
//                            fontSize = 13.sp,
//                            fontWeight = FontWeight.Bold,
//                            color = DarkBlue
//                        )
//                        Icon(
//                            imageVector = Icons.Default.KeyboardArrowDown,
//                            contentDescription = "Select Language",
//                            tint = DarkBlue,
//                            modifier = Modifier.size(16.dp)
//                        )
//                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Shield Logo Badge
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    //.background(Color.White.copy(alpha = 0.15f))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
//                Image(
//                    painter = painterResource(id = R.drawable.logo),
//                    contentDescription = "LumiAlert KH Logo",
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .clip(CircleShape)
//                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // LumiAlert KH Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "LumiAlert ",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "KH",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFEF4444) // Bright Red
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Tagline
            Text(
                text = stringResource(R.string.tagline_hero),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
fun AuthSegmentedTabs(
    selectedTab: AuthTab,
    onTabSelected: (AuthTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(25.dp),
        color = Color(0xFFEEF2FF)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Login Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(21.dp))
                    .background(if (selectedTab == AuthTab.LOGIN) PrimaryBlue else Color.Transparent)
                    .clickable { onTabSelected(AuthTab.LOGIN) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (selectedTab == AuthTab.LOGIN) Color.White else PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.login_tab),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == AuthTab.LOGIN) Color.White else PrimaryBlue
                    )
                }
            }

            // Register Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(21.dp))
                    .background(if (selectedTab == AuthTab.REGISTER) PrimaryBlue else Color.Transparent)
                    .clickable { onTabSelected(AuthTab.REGISTER) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = if (selectedTab == AuthTab.REGISTER) Color.White else PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.register_tab),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == AuthTab.REGISTER) Color.White else PrimaryBlue
                    )
                }
            }
        }
    }
}

@Composable
fun AuthRegisterPromoCard(
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.new_to_lumialert),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlue
                        )
                        Text(
                            text = stringResource(R.string.create_account_started),
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, PrimaryBlue),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
            ) {
                Text(
                    text = stringResource(R.string.register_now),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }
        }
    }
}

//@Composable
//fun AuthFooterActionBar(
//    onSecurityClick: () -> Unit = {},
//    onFaqClick: () -> Unit = {},
//    onContactClick: () -> Unit = {},
//    onInfoClick: () -> Unit = {},
//    modifier: Modifier = Modifier
//) {
//    Card(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(16.dp),
//        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
//        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 12.dp, horizontal = 4.dp),
//            horizontalArrangement = Arrangement.SpaceEvenly,
//            verticalAlignment = Alignment.CenterVertically
//        )
////        {
//            FooterItem(
//                icon = Icons.Default.Verified,
//                label = stringResource(R.string.security_tips),
//                onClick = onSecurityClick,
//                modifier = Modifier.weight(1f)
//            )
//            HorizontalDivider(
//                modifier = Modifier
//                    .height(24.dp)
//                    .width(1.dp),
//                color = Color(0xFFE2E8F0)
//            )
//            FooterItem(
//                icon = Icons.Default.Help,
//                label = stringResource(R.string.help_faq),
//                onClick = onFaqClick,
//                modifier = Modifier.weight(1f)
//            )
//            HorizontalDivider(
//                modifier = Modifier
//                    .height(24.dp)
//                    .width(1.dp),
//                color = Color(0xFFE2E8F0)
//            )
//            FooterItem(
//                icon = Icons.Default.HeadsetMic,
//                label = stringResource(R.string.contact_us),
//                onClick = onContactClick,
//                modifier = Modifier.weight(1f)
//            )
//            HorizontalDivider(
//                modifier = Modifier
//                    .height(24.dp)
//                    .width(1.dp),
//                color = Color(0xFFE2E8F0)
//            )
//            FooterItem(
//                icon = Icons.Default.Language,
//                label = stringResource(R.string.app_info),
//                onClick = onInfoClick,
//                modifier = Modifier.weight(1f)
//            )
//        }
//    }
//}
//
//@Composable
//private fun FooterItem(
//    icon: ImageVector,
//    label: String,
//    onClick: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Column(
//        modifier = modifier
//            .clip(RoundedCornerShape(8.dp))
//            .clickable { onClick() }
//            .padding(vertical = 4.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Box(
//            modifier = Modifier
//                .size(32.dp)
//                .clip(CircleShape)
//                .background(PrimaryBlue.copy(alpha = 0.1f)),
//            contentAlignment = Alignment.Center
//        ) {
//            Icon(
//                imageVector = icon,
//                contentDescription = label,
//                tint = PrimaryBlue,
//                modifier = Modifier.size(16.dp)
//            )
//        }
//        Spacer(modifier = Modifier.height(4.dp))
//        Text(
//            text = label,
//            fontSize = 10.sp,
//            fontWeight = FontWeight.Medium,
//            color = TextSecondary
//        )
//    }
//}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    RoadPulseKHTheme {
        LoginScreen(
            navController = rememberNavController(),
            authRepository = MockAuthRepository()
        )
    }
}
