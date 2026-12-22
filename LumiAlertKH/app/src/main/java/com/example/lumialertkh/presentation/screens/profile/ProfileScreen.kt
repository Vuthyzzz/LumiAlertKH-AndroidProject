package com.example.lumialertkh.presentation.screens.profile

import android.app.Activity
import android.widget.Toast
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.R
import com.example.lumialertkh.core.settings.AppLanguage
import com.example.lumialertkh.data.mock.MockAuthRepository
import com.example.lumialertkh.data.mock.MockHazardRepository
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.data.model.HazardReport
import com.example.lumialertkh.data.model.ReportStatus
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.presentation.screens.savedlocations.clearSavedLocationsForUser
import com.example.lumialertkh.presentation.components.BadgedIcon
import com.example.lumialertkh.presentation.components.rememberUnreadNotificationCount
import com.example.lumialertkh.notifications.NotificationPreferences
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.AppBackground
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import com.example.lumialertkh.ui.theme.WarningOrange
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository
) {
    val context = LocalContext.current
    val user by authRepository.currentUser.collectAsState()
    val reports by hazardRepository.getHazards().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val notificationAlertsEnabled = NotificationPreferences.rememberAlertsEnabled()
    var currentLanguage by remember { mutableStateOf(AppLanguage.currentLanguage(context)) }
    val unreadCount = rememberUnreadNotificationCount()
    val userReports = remember(reports, user?.id) { reports.filter { it.reporterId == user?.id } }
    val verifiedCount = userReports.count { it.status == ReportStatus.VERIFIED }
    val confirmationCount = userReports.sumOf { it.confirmationCount }
    val resolvedCount = userReports.count { it.status == ReportStatus.RESOLVED }

    var showEditDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var isClearingData by remember { mutableStateOf(false) }

    val myProfileText = stringResource(R.string.my_profile)
    val editProfileText = stringResource(R.string.edit_profile)
    val updateSuccessText = stringResource(R.string.profile_updated_success)
    val updateFailedText = stringResource(R.string.profile_update_failed)
    val rolePrefix = stringResource(R.string.role_prefix)
    val roleUserText = stringResource(R.string.role_user)
    val roleModText = stringResource(R.string.role_mod)
    val roleAdminText = stringResource(R.string.role_admin)
    val savedLocationsText = stringResource(R.string.saved_locations)
    val notificationsAlertsText = stringResource(R.string.notification_alerts_setting)
    val notificationsAlertsDescription = stringResource(R.string.notification_alerts_setting_description)
    val moderatorDashboardText = stringResource(R.string.moderator_dashboard)
    val adminDashboardText = stringResource(R.string.admin_dashboard)
    val logOutText = stringResource(R.string.log_out)
    val userName = user?.fullName.orEmpty().ifBlank { myProfileText }
    val roleColor = when (user?.role) {
        UserRole.ADMIN -> DangerRed
        UserRole.MODERATOR -> WarningOrange
        else -> PrimaryBlue
    }
    val roleName = when (user?.role) {
        UserRole.ADMIN -> roleAdminText
        UserRole.MODERATOR -> roleModText
        else -> roleUserText
    }
    val helpTitle = stringResource(R.string.help_faq)
    val languageLabel = stringResource(
        if (currentLanguage == AppLanguage.ENGLISH) R.string.profile_language_english else R.string.profile_language_khmer
    )

    Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF005DC7), Color(0xFF0075FF))))
                .statusBarsPadding().padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(stringResource(R.string.app_name), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.profile_safety_together), color = Color.White.copy(alpha = 0.92f), fontSize = 15.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).clickable {
                        navController.navigate(Screen.Notifications.route)
                    },
                    contentAlignment = Alignment.Center
                ) {
                    BadgedIcon(Icons.Default.Notifications, unreadCount, tint = Color.White, iconSize = 28.dp)
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(102.dp)) {
                        Box(
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                .background(Color(0xFFEAF3FF)).border(2.dp, Color(0xFFB7D2FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val profileImage = user?.profileImageUrl
                            if (!profileImage.isNullOrBlank()) {
                                AsyncImage(
                                    model = profileImage,
                                    contentDescription = userName,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(58.dp))
                            }
                        }
                        Box(
                            modifier = Modifier.align(Alignment.BottomEnd).size(34.dp).clip(CircleShape)
                                .background(PrimaryBlue).border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = editProfileText, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(userName, color = DarkBlue, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        if (!user?.phoneNumber.isNullOrBlank()) {
                            ProfileContactRow(Icons.Default.Phone, user?.phoneNumber.orEmpty())
                        }
                        if (!user?.email.isNullOrBlank()) {
                            ProfileContactRow(Icons.Default.Email, user?.email.orEmpty())
                        }
                        Box(
                            modifier = Modifier.padding(top = 2.dp).clip(CircleShape)
                                .background(roleColor.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("$rolePrefix$roleName", color = roleColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Icon(
                        Icons.Default.ChevronRight, contentDescription = editProfileText, tint = DarkBlue,
                        modifier = Modifier.size(26.dp).clickable { showEditDialog = true }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F8FF)),
                border = BorderStroke(1.dp, Color(0xFFD8E5FF))
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProfileStatItem(Icons.Default.Shield, userReports.size.toString(), stringResource(R.string.profile_reports_stat), PrimaryBlue, Modifier.weight(1f))
                    Box(Modifier.height(52.dp).width(1.dp).background(Color(0xFFC9D8FA)))
                    ProfileStatItem(Icons.Default.Favorite, verifiedCount.toString(), stringResource(R.string.profile_verified_stat), DangerRed, Modifier.weight(1f))
                    Box(Modifier.height(52.dp).width(1.dp).background(Color(0xFFC9D8FA)))
                    ProfileStatItem(Icons.Default.Groups, confirmationCount.toString(), stringResource(R.string.profile_community_stat), PrimaryBlue, Modifier.weight(1f))
                    Box(Modifier.height(52.dp).width(1.dp).background(Color(0xFFC9D8FA)))
                    ProfileStatItem(Icons.Default.Star, resolvedCount.toString(), stringResource(R.string.profile_resolved_stat), WarningOrange, Modifier.weight(1f))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0075FF), Color(0xFF005DC7))))
                    .clickable { navController.navigate(Screen.Activity.route) }
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(48.dp))
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(stringResource(R.string.profile_contribution_title), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.profile_contribution_subtitle), color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.clip(CircleShape).border(1.5.dp, Color.White, CircleShape).padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                    Text(" ${userReports.size}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                    ProfileMenuItem(Icons.Default.Edit, editProfileText, PrimaryBlue) { showEditDialog = true }
                    ProfileMenuItem(Icons.Default.Shield, stringResource(R.string.security_tips), PrimaryBlue) { showHelpDialog = true }
                    ProfileMenuItem(Icons.Default.Notifications, stringResource(R.string.profile_notifications), PrimaryBlue, unreadCount) {
                        navController.navigate(Screen.Notifications.route)
                    }
                    ProfileMenuItem(Icons.Default.LocationOn, savedLocationsText, PrimaryBlue) {
                        navController.navigate(Screen.SavedLocations.route)
                    }
                    ProfileMenuItem(
                        Icons.Default.DeleteForever,
                        stringResource(R.string.clear_my_data),
                        DangerRed
                    ) {
                        showClearDataDialog = true
                    }
                    ProfileMenuItem(Icons.Default.Description, stringResource(R.string.profile_reports), PrimaryBlue) {
                        navController.navigate(Screen.Activity.route)
                    }
                    if (user?.role == UserRole.MODERATOR || user?.role == UserRole.ADMIN) {
                        ProfileMenuItem(Icons.Default.Shield, moderatorDashboardText, WarningOrange) {
                            navController.navigate(Screen.ModeratorDashboard.route)
                        }
                    }
                    if (user?.role == UserRole.ADMIN) {
                        ProfileMenuItem(Icons.Default.AdminPanelSettings, adminDashboardText, DangerRed) {
                            navController.navigate(Screen.AdminDashboard.route)
                        }
                    }
                    HorizontalDivider(color = Color(0xFFE8EEF8), modifier = Modifier.padding(horizontal = 10.dp))
                    NotificationSettingItem(
                        icon = Icons.Default.Notifications,
                        title = notificationsAlertsText,
                        description = notificationsAlertsDescription,
                        enabled = notificationAlertsEnabled.value,
                        onEnabledChange = { enabled -> NotificationPreferences.setAlertsEnabled(context, enabled) }
                    )
                }
            }

            ProfileMenuItem(
                icon = Icons.AutoMirrored.Filled.Help,
                title = helpTitle,
                accentColor = PrimaryBlue,
                onClick = { showHelpDialog = true }
            )
            ProfileMenuItem(
                icon = Icons.Default.Language,
                title = stringResource(R.string.profile_choose_language),
                accentColor = PrimaryBlue,
                trailingLabel = languageLabel,
                onClick = { showLanguageDialog = true }
            )

            OutlinedButton(
                onClick = {
                    scope.launch {
                        authRepository.logout()
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(54.dp),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, Color(0xFF7AA8FF))
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = PrimaryBlue)
                Text(logOutText, color = PrimaryBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 9.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = user?.fullName.orEmpty(),
            initialPhone = user?.phoneNumber.orEmpty(),
            isSaving = isSaving,
            onDismiss = { if (!isSaving) showEditDialog = false },
            onSave = { name, phone ->
                scope.launch {
                    isSaving = true
                    val result = authRepository.updateProfile(name, phone)
                    isSaving = false
                    if (result.isSuccess) {
                        Toast.makeText(context, updateSuccessText, Toast.LENGTH_SHORT).show()
                        showEditDialog = false
                    } else {
                        Toast.makeText(context, updateFailedText, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    if (showHelpDialog) {
        ProfileInfoDialog(helpTitle, stringResource(R.string.profile_help_message)) { showHelpDialog = false }
    }
    if (showLanguageDialog) {
        LanguageChooserDialog(
            selectedLanguage = currentLanguage,
            onDismiss = { showLanguageDialog = false },
            onSelect = { languageTag ->
                AppLanguage.setLanguage(context, languageTag)
                currentLanguage = languageTag
                showLanguageDialog = false
                (context as? Activity)?.recreate()
            }
        )
    }
    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { if (!isClearingData) showClearDataDialog = false },
            title = {
                Text(stringResource(R.string.clear_my_data), color = DangerRed, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(stringResource(R.string.clear_my_data_confirmation), color = TextSecondary)
            },
            confirmButton = {
                Button(
                    enabled = !isClearingData,
                    onClick = {
                        scope.launch {
                            isClearingData = true
                            try {
                                ApiClient.userApi.clearMyData()
                                user?.id?.let { clearSavedLocationsForUser(context, it) }
                                hazardRepository.refresh()
                                showClearDataDialog = false
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.clear_my_data_success),
                                    Toast.LENGTH_LONG
                                ).show()
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.clear_my_data_failed),
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isClearingData = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    if (isClearingData) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                    } else {
                        Text(stringResource(R.string.clear_my_data), color = Color.White)
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    enabled = !isClearingData,
                    onClick = { showClearDataDialog = false }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun ProfileContactRow(icon: ImageVector, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(17.dp))
        Text(value, color = TextPrimary, fontSize = 13.sp, maxLines = 1, modifier = Modifier.padding(start = 7.dp))
    }
}

@Composable
private fun ProfileStatItem(icon: ImageVector, value: String, label: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
        Text(value, color = DarkBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(label, color = DarkBlue, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun ProfileInfoDialog(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = DarkBlue, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = TextSecondary) },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                Text(stringResource(R.string.profile_done), color = Color.White)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
private fun LanguageChooserDialog(
    selectedLanguage: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_language_dialog_title), color = DarkBlue, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                LanguageOption(
                    title = stringResource(R.string.profile_language_khmer),
                    selected = selectedLanguage == AppLanguage.KHMER,
                    onClick = { onSelect(AppLanguage.KHMER) }
                )
                LanguageOption(
                    title = stringResource(R.string.profile_language_english),
                    selected = selectedLanguage == AppLanguage.ENGLISH,
                    onClick = { onSelect(AppLanguage.ENGLISH) }
                )
            }
        },
        confirmButton = {},
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
private fun LanguageOption(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(title, color = DarkBlue, fontSize = 15.sp, modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialPhone: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }

    val dialogTitle = stringResource(R.string.edit_profile_dialog_title)
    val fullNameLabel = stringResource(R.string.full_name)
    val phoneLabel = stringResource(R.string.phone_number)
    val saveText = stringResource(R.string.save)
    val cancelText = stringResource(R.string.cancel)

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                text = dialogTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(fullNameLabel) },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(phoneLabel) },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone) },
                enabled = !isSaving && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(saveText, color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSaving,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(cancelText, color = TextSecondary)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun NotificationSettingItem(
    icon: ImageVector,
    title: String,
    description: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                Text(text = description, fontSize = 12.sp, color = TextSecondary)
            }
        }
        Switch(
            checked = enabled,
            onCheckedChange = onEnabledChange
        )
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    accentColor: Color = TextPrimary,
    badgeCount: Int = 0,
    trailingLabel: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(vertical = 3.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(PrimaryBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    BadgedIcon(icon = icon, count = badgeCount, tint = accentColor, iconSize = 23.dp)
                }
            } else {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(23.dp))
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = DarkBlue)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            trailingLabel?.let { Text(it, color = TextSecondary, fontSize = 12.sp) }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = DarkBlue, modifier = Modifier.size(24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    RoadPulseKHTheme {
        ProfileScreen(
            navController = rememberNavController(),
            authRepository = MockAuthRepository(),
            hazardRepository = MockHazardRepository()
        )
    }
}
