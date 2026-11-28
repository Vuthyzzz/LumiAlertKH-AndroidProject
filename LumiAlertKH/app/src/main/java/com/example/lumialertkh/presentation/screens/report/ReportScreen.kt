package com.example.lumialertkh.presentation.screens.report

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.lumialertkh.core.network.networkErrorMessageRes
import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.Severity
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.presentation.screens.home.getCategoryDisplayName
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import com.example.lumialertkh.ui.theme.WarningOrange
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val currentUser by authRepository.currentUser.collectAsState()

    val defaultAddressText = stringResource(R.string.default_address)

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(HazardCategoryEnum.FLOOD) }
    var selectedSeverity by remember { mutableStateOf(Severity.MEDIUM) }
    var address by remember { mutableStateOf(defaultAddressText) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successSubmitted by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    val scope = rememberCoroutineScope()
    val appContext = LocalContext.current

    val reportHazardTitle = stringResource(R.string.report_hazard_title)
    val successReportTitle = stringResource(R.string.success_report_title)
    val successReportDesc = stringResource(R.string.success_report_desc)
    val backToHomeText = stringResource(R.string.back_to_home)
    val hazardCategoryText = stringResource(R.string.hazard_category)
    val hazardTitleHint = stringResource(R.string.hazard_title_hint)
    val detailedDescText = stringResource(R.string.detailed_desc)
    val severityLevelText = stringResource(R.string.severity_level)
    val locationGpsText = stringResource(R.string.location_gps)
    val addressLandmarkText = stringResource(R.string.address_landmark)
    val attachPhotoText = stringResource(R.string.attach_photo)
    val photoSelectedText = stringResource(R.string.photo_selected)
    val tapSelectPhotoText = stringResource(R.string.tap_select_photo)
    val submitReportText = stringResource(R.string.submit_report)
    val fillFieldsError = stringResource(R.string.error_fill_fields)
    val submitFailedText = stringResource(R.string.report_submit_failed)
    val anonymousReporterText = stringResource(R.string.anonymous_reporter)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = reportHazardTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBlue)
            )
        }
    ) { innerPadding ->
        if (successSubmitted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = SafetyGreen,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = successReportTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = successReportDesc,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            successSubmitted = false
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text(backToHomeText, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                errorMessage?.let { error ->
                    Text(text = error, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }

                // Title
                Text(text = hazardCategoryText, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)

                // Category Grid Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HazardCategoryEnum.entries.chunked(2).forEach { rowCategories ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowCategories.forEach { cat ->
                                val isSelected = selectedCategory == cat
                                val catDisplayName = getCategoryDisplayName(cat)
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedCategory = cat },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) PrimaryBlue.copy(alpha = 0.15f) else Color.White
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) PrimaryBlue else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Text(
                                        text = catDisplayName,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) PrimaryBlue else TextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMessage = null },
                    label = { Text(hazardTitleHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMessage = null },
                    label = { Text(detailedDescText) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                // Severity Selection
                Text(text = severityLevelText, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Severity.entries.forEach { sev ->
                        val isSelected = selectedSeverity == sev
                        val color = when (sev) {
                            Severity.LOW -> SafetyGreen
                            Severity.MEDIUM -> WarningOrange
                            Severity.HIGH -> DangerRed
                        }
                        val sevLabel = when(sev) {
                            Severity.LOW -> stringResource(R.string.severity_low)
                            Severity.MEDIUM -> stringResource(R.string.severity_medium)
                            Severity.HIGH -> stringResource(R.string.severity_high)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) color else Color.White)
                                .border(1.dp, if (isSelected) color else Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                                .clickable { selectedSeverity = sev }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sevLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextPrimary
                            )
                        }
                    }
                }

                // Location Picker
                Text(text = locationGpsText, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(addressLandmarkText) },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                // Photo Selection Box with Native Photo Picker
                Text(text = attachPhotoText, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, if (selectedImageUri != null) SafetyGreen else Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SafetyGreen, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(photoSelectedText, color = SafetyGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(selectedImageUri?.lastPathSegment ?: "image_evidence.jpg", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(tapSelectPhotoText, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submit Button
                Button(
                    onClick = {
                        if (title.isBlank() || description.isBlank() || address.isBlank()) {
                            errorMessage = fillFieldsError
                        } else {
                            scope.launch {
                                try {
                                    hazardRepository.createHazard(
                                        title = title,
                                        description = description,
                                        category = selectedCategory,
                                        severity = selectedSeverity,
                                        latitude = 11.5732,
                                        longitude = 104.8984,
                                        address = address,
                                        imageUrls = if (selectedImageUri != null) listOf(selectedImageUri.toString()) else emptyList(),
                                        reporterId = currentUser?.id ?: "anon",
                                        reporterName = currentUser?.fullName ?: anonymousReporterText
                                    )
                                    successSubmitted = true
                                } catch (e: Exception) {
                                    errorMessage = appContext.getString(
                                        networkErrorMessageRes(e, NetworkStatus.isOnline(appContext))
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text(submitReportText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
