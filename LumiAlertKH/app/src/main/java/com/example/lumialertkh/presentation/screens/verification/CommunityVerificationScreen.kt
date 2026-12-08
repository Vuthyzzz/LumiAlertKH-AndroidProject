package com.example.lumialertkh.presentation.screens.verification

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lumialertkh.R
import com.example.lumialertkh.core.network.NetworkStatus
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityVerificationScreen(
    reportId: String,
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val currentUser by authRepository.currentUser.collectAsState()
    var stillPresent by remember { mutableStateOf<Boolean?>(null) }
    var comment by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val actionFailedText = stringResource(R.string.action_failed)
    val noInternetText = stringResource(R.string.error_no_internet)

    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.community_verification), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBlue)
            )
        }
    ) { innerPadding ->
        if (submitted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SafetyGreen, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(stringResource(R.string.thanks_response), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
                    Text(stringResource(R.string.verification_help_desc), fontSize = 13.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { navController.popBackStack() }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                        Text(stringResource(R.string.done), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.is_hazard_present), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (stillPresent == true) SafetyGreen else Color(0xFFF1F5F9))
                            .clickable { stillPresent = true }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (stillPresent == true) Color.White else SafetyGreen)
                            Text(stringResource(R.string.yes_still_present), fontWeight = FontWeight.Bold, color = if (stillPresent == true) Color.White else TextPrimary, fontSize = 13.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (stillPresent == false) DangerRed else Color(0xFFF1F5F9))
                            .clickable { stillPresent = false }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Cancel, contentDescription = null, tint = if (stillPresent == false) Color.White else DangerRed)
                            Text(stringResource(R.string.no_cleared_gone), fontWeight = FontWeight.Bold, color = if (stillPresent == false) Color.White else TextPrimary, fontSize = 13.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it; errorMessage = null },
                    label = { Text(stringResource(R.string.optional_comments)) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                )

                errorMessage?.let { error ->
                    Text(text = error, color = DangerRed, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        stillPresent?.let { isPresent ->
                            scope.launch {
                                val ok = hazardRepository.submitVerification(
                                    reportId = reportId,
                                    userId = currentUser?.id ?: "user_01",
                                    stillPresent = isPresent,
                                    comment = comment
                                )
                                if (ok) {
                                    submitted = true
                                } else {
                                    errorMessage = if (NetworkStatus.isOnline(appContext)) {
                                        actionFailedText
                                    } else {
                                        noInternetText
                                    }
                                }
                            }
                        }
                    },
                    enabled = stillPresent != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text(stringResource(R.string.submit_verification), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
