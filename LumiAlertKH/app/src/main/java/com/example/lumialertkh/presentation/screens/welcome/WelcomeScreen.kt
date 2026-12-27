package com.example.lumialertkh.presentation.screens.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.R
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.example.lumialertkh.ui.theme.SafetyGreen

@Composable
fun WelcomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE9F6FF), Color.White, Color(0xFFF4F9FF))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(100.dp))
//        Image(
//            painter = painterResource(R.drawable.logo),
//            contentDescription = stringResource(R.string.app_name),
//            modifier = Modifier.size(82.dp).clip(CircleShape)
//        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = PrimaryBlue, fontWeight = FontWeight.ExtraBold)) { append("LumiAlert ") }
                withStyle(SpanStyle(color = Color(0xFFE52338), fontWeight = FontWeight.ExtraBold)) { append("KH") }
            },
            fontSize = 31.sp,
            letterSpacing = (-0.5).sp
        )
        Text(
            stringResource(R.string.tagline_hero),
            color = DarkBlue,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))

        // Placeholder vector scene; replace this area with the welcome illustration once supplied.
        WelcomeIllustration(modifier = Modifier.fillMaxWidth().height(278.dp))

        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.welcome_heading),
            color = DarkBlue,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(5.dp))
        Text(
            stringResource(R.string.welcome_description),
            color = DarkBlue.copy(alpha = 0.82f),
            fontSize = 14.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        FeatureStrip()

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = { navController.navigate(Screen.Register.route) },
            modifier = Modifier.fillMaxWidth().height(60.dp)
                .shadow(8.dp, CircleShape, ambientColor = PrimaryBlue.copy(alpha = 0.2f)),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(stringResource(R.string.welcome_get_started), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(10.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { navController.navigate(Screen.Login.route) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = CircleShape
        ) {
            Text(stringResource(R.string.welcome_login), color = PrimaryBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(10.dp))
            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Box(Modifier.width(46.dp).height(1.dp).background(Color(0xFFB7D7FF)))
            Icon(Icons.Default.Favorite, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.padding(horizontal = 10.dp).size(20.dp))
            Text(stringResource(R.string.welcome_footer), color = PrimaryBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.padding(start = 10.dp).width(46.dp).height(1.dp).background(Color(0xFFB7D7FF)))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WelcomeIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(34.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF78C9FF), Color(0xFFD8F1FF), Color(0xFFB9E6FF))))
        ) {
        Box(Modifier.align(Alignment.TopStart).padding(start = 28.dp, top = 36.dp).size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.48f)))
        Box(Modifier.align(Alignment.TopEnd).padding(end = 34.dp, top = 54.dp).size(72.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.42f)))

        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(115.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            listOf(70.dp, 98.dp, 76.dp, 112.dp, 82.dp, 102.dp, 66.dp).forEachIndexed { index, buildingHeight ->
                Box(
                    modifier = Modifier.width(34.dp).height(buildingHeight)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(if (index % 2 == 0) Color(0xFF75B8E9) else Color(0xFF569EDC))
                ) {
                    Column(Modifier.align(Alignment.Center), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        repeat(3) {
                            Box(Modifier.size(7.dp, 9.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.72f)))
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier.align(Alignment.Center).padding(bottom = 7.dp).size(118.dp)
                .clip(CircleShape).background(Color.White.copy(alpha = 0.88f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFF1A65C7), modifier = Modifier.size(76.dp))
        }
        Box(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp).size(58.dp)
                .clip(RoundedCornerShape(18.dp)).background(Color(0xFFE52635)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Campaign, contentDescription = null, tint = Color.White, modifier = Modifier.size(37.dp))
        }
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).size(74.dp)
                .clip(CircleShape).background(PrimaryBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = SafetyGreen, modifier = Modifier.size(49.dp))
        }
        Row(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp, top = 106.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFE74B55), modifier = Modifier.size(22.dp))
            Text("  Safe", color = DarkBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp, top = 106.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Campaign, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(22.dp))
            Text("  Alert", color = DarkBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun FeatureStrip() {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.92f)).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WelcomeFeature(Icons.Default.Map, stringResource(R.string.welcome_feature_map), PrimaryBlue, Modifier.weight(1f))
        FeatureDivider()
        WelcomeFeature(Icons.Default.Campaign, stringResource(R.string.welcome_feature_alerts), Color(0xFFE52537), Modifier.weight(1f))
        FeatureDivider()
        WelcomeFeature(Icons.Default.ChatBubbleOutline, stringResource(R.string.welcome_feature_chat), PrimaryBlue, Modifier.weight(1f))
        FeatureDivider()
        WelcomeFeature(Icons.Default.Shield, stringResource(R.string.welcome_feature_safety), SafetyGreen, Modifier.weight(1f))
    }
}

@Composable
private fun WelcomeFeature(icon: ImageVector, label: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(27.dp))
        Spacer(Modifier.height(5.dp))
        Text(label, color = DarkBlue, fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FeatureDivider() {
    Box(Modifier.width(1.dp).height(50.dp).background(Color(0xFFB7D7FF)))
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    RoadPulseKHTheme {
        WelcomeScreen(rememberNavController())
    }
}

