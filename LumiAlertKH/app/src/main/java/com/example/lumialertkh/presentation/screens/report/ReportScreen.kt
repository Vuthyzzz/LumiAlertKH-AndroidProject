package com.example.lumialertkh.presentation.screens.report

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Nature
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.lumialertkh.R
import com.example.lumialertkh.core.network.NetworkStatus
import com.example.lumialertkh.core.network.networkErrorMessageRes
import com.example.lumialertkh.data.mock.MockAuthRepository
import com.example.lumialertkh.data.mock.MockHazardRepository
import com.example.lumialertkh.data.model.HazardCategoryEnum
import com.example.lumialertkh.data.model.Severity
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.presentation.screens.home.getCategoryDisplayName
import com.example.lumialertkh.ui.theme.AppBackground
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ReportScreen(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val currentUser by authRepository.currentUser.collectAsState()
    val defaultAddress = stringResource(R.string.default_address)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(HazardCategoryEnum.ACCIDENT_OBSTRUCTION) }
    var address by remember { mutableStateOf(defaultAddress) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successSubmitted by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> selectedImageUri = uri }

    val reportBrand = stringResource(R.string.report_brand)
    val reportSubtitle = stringResource(R.string.report_emergency_subtitle)
    val introTitle = stringResource(R.string.report_intro_title)
    val introSubtitle = stringResource(R.string.report_intro_subtitle)
    val chooseCategoryText = stringResource(R.string.report_choose_category)
    val selectedCategoryTitle = getCategoryDisplayName(selectedCategory)
    val locationTitle = stringResource(R.string.report_location_title)
    val currentLocationText = stringResource(R.string.report_current_location)
    val descriptionHint = stringResource(R.string.report_description_hint)
    val photoPrompt = stringResource(R.string.report_photo_prompt)
    val submitText = stringResource(R.string.submit_report)
    val successTitle = stringResource(R.string.success_report_title)
    val successDescription = stringResource(R.string.success_report_desc)
    val backHomeText = stringResource(R.string.back_to_home)
    val anonymousReporter = stringResource(R.string.anonymous_reporter)
    val fillFieldsError = stringResource(R.string.error_fill_fields)

    if (successSubmitted) {
        Box(
            modifier = Modifier.fillMaxSize().background(AppBackground).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SafetyGreen, modifier = Modifier.size(76.dp))
                Spacer(Modifier.height(16.dp))
                Text(successTitle, color = DarkBlue, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(successDescription, color = TextSecondary, fontSize = 15.sp)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        successSubmitted = false
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text(backHomeText, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF70AEFC), Color(0xFF0075FF))))
                .statusBarsPadding()
                .padding(start = 12.dp, end = 20.dp, top = 5.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (!navController.popBackStack()) navController.navigate(Screen.Home.route)
                },
                modifier = Modifier.size(34.dp).background(Color.White, CircleShape)

            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.padding(start = 14.dp)) {
                Text(reportBrand, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text(reportSubtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(54.dp).background(Color(0xFFFFF1F2), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed, modifier = Modifier.size(32.dp))
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(introTitle, color = DarkBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(introSubtitle, color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }

            errorMessage?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(vertical = 12.dp)) {
                    SectionTitle(icon = Icons.Default.Warning, title = chooseCategoryText, modifier = Modifier.padding(horizontal = 16.dp))
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            HazardCategoryEnum.ACCIDENT_OBSTRUCTION,
                            HazardCategoryEnum.POTHOLE,
                            HazardCategoryEnum.FLOOD,
                            HazardCategoryEnum.CONSTRUCTION,
                            HazardCategoryEnum.OBSTACLE,
                            HazardCategoryEnum.OTHER
                        ).forEach { category ->
                            val selected = selectedCategory == category
                            val categoryName = getCategoryDisplayName(category)
                            CategoryTile(
                                title = categoryName,
                                icon = categoryIcon(category),
                                selected = selected,
                                modifier = Modifier.width(86.dp),
                                onClick = { selectedCategory = category }
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    SectionTitle(icon = Icons.Default.LocationOn, title = locationTitle)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(146.dp).clip(RoundedCornerShape(18.dp))
                    ) {
                        MapPreview(modifier = Modifier.fillMaxSize())
                        Text(
                            text = stringResource(R.string.report_map_preview),
                            color = DarkBlue,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                                .background(Color.White.copy(alpha = 0.88f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.align(Alignment.Center).size(52.dp)
                        )
                        Box(
                            modifier = Modifier.align(Alignment.Center).padding(top = 54.dp).size(18.dp)
                                .background(PrimaryBlue, CircleShape).border(3.dp, Color.White, CircleShape)
                        )
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                                .clip(CircleShape).background(Color.White).clickable { address = defaultAddress }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                            Text(currentLocationText, color = DarkBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        placeholder = { Text(stringResource(R.string.address_landmark)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color(0xFFD5DFF3),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    SectionTitle(icon = Icons.Default.CameraAlt, title = stringResource(R.string.attach_photo))
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.weight(1f).height(96.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF9FBFF))
                                .border(BorderStroke(1.5.dp, Color(0xFFB8C9EA)), RoundedCornerShape(16.dp))
                                .clickable {
                                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(38.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(photoPrompt, color = DarkBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.tap_select_photo), color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        selectedImageUri?.let { uri ->
                            Box(Modifier.size(96.dp)) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = stringResource(R.string.photo_selected),
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp)
                                        .background(DangerRed, CircleShape).clickable { selectedImageUri = null },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("×", color = Color.White, fontSize = 20.sp, lineHeight = 20.sp)
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    SectionTitle(icon = Icons.Default.Description, title = stringResource(R.string.detailed_desc))
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { value ->
                            if (value.length <= 500) description = value
                            errorMessage = null
                        },
                        placeholder = { Text(descriptionHint, color = TextSecondary) },
                        minLines = 3,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        supportingText = {
                            Text("${description.length} / 500", modifier = Modifier.fillMaxWidth(), color = TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.End)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color(0xFFD5DFF3),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }
        }

        Button(
            onClick = {
                if (description.isBlank() || address.isBlank()) {
                    errorMessage = fillFieldsError
                } else {
                    isSubmitting = true
                    scope.launch {
                        try {
                            val uploadedImageUrls = selectedImageUri?.let { uri ->
                                val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
                                if (mimeType !in setOf("image/jpeg", "image/png", "image/webp")) {
                                    throw IllegalArgumentException(context.getString(R.string.photo_upload_unsupported))
                                }
                                val imageBytes = withContext(Dispatchers.IO) {
                                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                        ?: throw IllegalStateException("Could not read the selected photo")
                                }
                                if (imageBytes.size > 10 * 1024 * 1024) {
                                    throw IllegalArgumentException(context.getString(R.string.photo_too_large))
                                }
                                listOf(hazardRepository.uploadImage("report-photo", mimeType, imageBytes))
                            } ?: emptyList()
                            hazardRepository.createHazard(
                                title = selectedCategoryTitle,
                                description = description.trim(),
                                category = selectedCategory,
                                severity = Severity.MEDIUM,
                                latitude = 11.5732,
                                longitude = 104.8984,
                                address = address.trim(),
                                imageUrls = uploadedImageUrls,
                                reporterId = currentUser?.id ?: "anon",
                                reporterName = currentUser?.fullName ?: anonymousReporter
                            )
                            successSubmitted = true
                        } catch (e: Exception) {
                            errorMessage = e.message?.takeIf { e is IllegalArgumentException }
                                ?: context.getString(networkErrorMessageRes(e, NetworkStatus.isOnline(context)))
                        } finally {
                            isSubmitting = false
                        }
                    }
                }
            },
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp).height(58.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
            } else {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
            }
            Text(submitText, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(25.dp))
        Text(title, color = DarkBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
private fun CategoryTile(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Color(0xFFE2F1FF) else Color.White)
            .border(1.5.dp, if (selected) PrimaryBlue else Color(0xFFE2E9F7), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) DangerRed else PrimaryBlue, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            color = DarkBlue,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun categoryIcon(category: HazardCategoryEnum): ImageVector = when (category) {
    HazardCategoryEnum.FLOOD -> Icons.Default.Waves
    HazardCategoryEnum.POTHOLE -> Icons.Default.Warning
    HazardCategoryEnum.OBSTACLE -> Icons.Default.Nature
    HazardCategoryEnum.CONSTRUCTION -> Icons.Default.Construction
    HazardCategoryEnum.ACCIDENT_OBSTRUCTION -> Icons.Default.DirectionsCar
    HazardCategoryEnum.OTHER -> Icons.Default.MoreHoriz
}

@Composable
private fun MapPreview(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(Color(0xFFE7EFE6))
        drawRect(Color(0xFFCDE8C7), topLeft = Offset(size.width * 0.08f, size.height * 0.12f), size = androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height * 0.24f))
        drawRect(Color(0xFFD3EBCB), topLeft = Offset(size.width * 0.68f, size.height * 0.58f), size = androidx.compose.ui.geometry.Size(size.width * 0.24f, size.height * 0.24f))
        for (i in 0..10) {
            val x = size.width * i / 10f
            drawLine(Color.White.copy(alpha = 0.9f), Offset(x, 0f), Offset(x + size.height * 0.18f, size.height), strokeWidth = 8f)
            drawLine(Color(0xFFD7DEE0), Offset(x + 4f, 0f), Offset(x + size.height * 0.18f + 4f, size.height), strokeWidth = 1.5f)
        }
        for (i in 0..5) {
            val y = size.height * i / 5f
            drawLine(Color.White.copy(alpha = 0.9f), Offset(0f, y), Offset(size.width, y + size.height * 0.08f), strokeWidth = 7f)
            drawLine(Color(0xFFD7DEE0), Offset(0f, y + 3f), Offset(size.width, y + size.height * 0.08f + 3f), strokeWidth = 1.5f)
        }
        val river = Path().apply {
            moveTo(size.width * 0.78f, -10f)
            cubicTo(size.width * 0.67f, size.height * 0.30f, size.width * 0.95f, size.height * 0.48f, size.width * 0.80f, size.height + 10f)
            lineTo(size.width * 0.96f, size.height + 10f)
            cubicTo(size.width * 1.05f, size.height * 0.55f, size.width * 0.78f, size.height * 0.32f, size.width * 0.91f, -10f)
            close()
        }
        drawPath(river, Color(0xFF8FD0F4))
        drawLine(Color(0xFFFFD65A), Offset(size.width * 0.11f, 0f), Offset(size.width * 0.32f, size.height), strokeWidth = 5f)
        drawLine(Color(0xFFFFD65A), Offset(0f, size.height * 0.78f), Offset(size.width, size.height * 0.48f), strokeWidth = 5f)
        drawLine(Color(0xFFFFD65A), Offset(size.width * 0.37f, size.height), Offset(size.width * 0.53f, 0f), strokeWidth = 4f)
    }
}

@Preview(showBackground = true)
@Composable
fun ReportScreenPreview() {
    RoadPulseKHTheme {
        ReportScreen(
            navController = rememberNavController(),
            authRepository = MockAuthRepository(),
            hazardRepository = MockHazardRepository()
        )
    }
}
