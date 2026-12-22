package com.example.lumialertkh.presentation.screens.hotlines

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.FireTruck
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.R
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.AppBackground
import com.example.lumialertkh.ui.theme.DangerRed
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.TextPrimary
import com.example.lumialertkh.ui.theme.TextSecondary
import com.example.lumialertkh.ui.theme.WarningOrange

data class HotlineItem(
    val name: String,
    val number: String,
    val description: String
)

data class HotlineCategory(
    val titleRes: Int,
    val icon: ImageVector,
    val accentColor: Color,
    val items: List<HotlineItem>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyHotlinesScreen(navController: NavController) {
    val context = LocalContext.current

    val hotlinesTitle = stringResource(R.string.hotlines_title)
    val callNowText = stringResource(R.string.call_now)

    val categories = listOf(
        HotlineCategory(
            titleRes = R.string.cat_police,
            icon = Icons.Default.LocalPolice,
            accentColor = PrimaryBlue,
            items = listOf(
                HotlineItem("National Police Hotline (នគរបាលជាតិ)", "117", "24/7 Police emergency response across Cambodia"),
                HotlineItem("Phnom Penh Traffic Police (នគរបាលចរាចរណ៍)", "012 999 999", "Traffic accidents & road obstructions in Phnom Penh"),
                HotlineItem("Gendarmerie / Military Police (កងរាជអាវុធហត្ថ)", "1286", "Public safety & emergency order")
            )
        ),
        HotlineCategory(
            titleRes = R.string.cat_ambulance,
            icon = Icons.Default.MedicalServices,
            accentColor = DangerRed,
            items = listOf(
                HotlineItem("Emergency Ambulance Service (សង្គ្រោះបន្ទាន់)", "119", "National free emergency ambulance line"),
                HotlineItem("Calmette Hospital Emergency (មន្ទីរពេទ្យកាល់ម៉ែត)", "023 426 948", "24/7 Trauma & intensive care emergency"),
                HotlineItem("Khmer-Soviet Friendship Hospital (មន្ទីរពេទ្យរុស្ស៊ី)", "023 217 764", "Emergency ward & medical transport"),
                HotlineItem("Kantha Bopha Children's Hospital (កន្ថាបុប្ផា)", "023 722 038", "Pediatric emergency medical response")
            )
        ),
        HotlineCategory(
            titleRes = R.string.cat_fire_rescue,
            icon = Icons.Default.FireTruck,
            accentColor = WarningOrange,
            items = listOf(
                HotlineItem("Fire Brigade Emergency (ពន្លត់អគ្គិភ័យ)", "118", "National fire emergency hotline"),
                HotlineItem("Phnom Penh Fire Station (ស្នងការដ្ឋានអគ្គិភ័យ)", "023 723 555", "Firefighting & hazardous rescue"),
                HotlineItem("National Disaster Rescue (សង្គ្រោះគ្រោះមហន្តរាយ)", "012 888 112", "Flood & storm rescue team")
            )
        ),
        HotlineCategory(
            titleRes = R.string.cat_towing,
            icon = Icons.Default.Build,
            accentColor = Color(0xFF10B981),
            items = listOf(
                HotlineItem("Road Maintenance Helpline (ថែទាំផ្លូវ)", "023 888 888", "Deep potholes & road infrastructure emergencies"),
                HotlineItem("Breakdown & Towing Service (ស្ទូចរថយន្ត)", "012 333 444", "24/7 Vehicle towing & roadside assistance")
            )
        )
    )

    fun makeCall(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        context.startActivity(intent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF005DC7), Color(0xFF0075FF))))
                .statusBarsPadding()
                .padding(start = 12.dp, end = 20.dp, top = 5.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (!navController.popBackStack()) navController.navigate(Screen.Home.route)
                },
                modifier = Modifier
                    .size(52.dp)
                    .background(Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(Modifier.padding(start = 14.dp).weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = hotlinesTitle,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .clickable { }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🇰🇭", fontSize = 12.sp)
                    Text(
                        text = "KH",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlue
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Language",
                        tint = DarkBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 24/7 Helpline Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hotlines_banner_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBlue
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.hotlines_banner_desc),
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Categories list
            items(categories) { category ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(category.accentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = category.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(category.titleRes),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlue
                        )
                    }

                    category.items.forEach { hotline ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hotline.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "☎ ${hotline.number}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = category.accentColor
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = hotline.description,
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Button(
                                    onClick = { makeCall(hotline.number) },
                                    colors = ButtonDefaults.buttonColors(containerColor = category.accentColor),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Call",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = callNowText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmergencyHotlinesScreenPreview() {
    RoadPulseKHTheme {
        EmergencyHotlinesScreen(rememberNavController())
    }
}
