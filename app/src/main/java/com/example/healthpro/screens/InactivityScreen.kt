package com.example.healthpro.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.healthpro.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun InactivityScreen(navController: NavController) {
    var countdown by remember { mutableIntStateOf(60) }
    LaunchedEffect(Unit) { while (countdown > 0) { delay(1000); countdown-- } }

    Box(
        modifier = Modifier.fillMaxSize().background(
            brush = Brush.verticalGradient(listOf(Color(0xFF1A0A2E), Color(0xFF0D1B2A), Color(0xFF0A1628)))
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(32.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = PurpleAccent.copy(alpha = 0.2f)) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AccessTime, null, tint = PurpleAccent, modifier = Modifier.size(16.dp))
                    Text("INACTIVITY DETECTED", style = MaterialTheme.typography.labelMedium, color = PurpleAccent, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
            Spacer(Modifier.height(32.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Grandpa,", style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.8f))
                Text("Are you okay?", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("No activity detected for 6 hours", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
            Spacer(Modifier.weight(0.3f))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                Box(Modifier.size(160.dp).clip(CircleShape).background(PurpleAccent.copy(alpha = 0.1f)))
                Box(Modifier.size(120.dp).clip(CircleShape).background(PurpleAccent.copy(alpha = 0.2f)))
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp).clip(CircleShape).background(brush = Brush.radialGradient(listOf(PurpleAccent, PurpleGlow)))) {
                    Text("${countdown}s", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.weight(0.3f))
            Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = CardDark)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("I AM OKAY", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("Dismiss alert", style = MaterialTheme.typography.labelSmall, color = TextMuted) }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp).clip(CircleShape).background(TealAccent.copy(alpha = 0.2f))) { Icon(Icons.Default.Check, null, tint = TealAccent, modifier = Modifier.size(20.dp)) }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = SosRed)) {
                Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(8.dp))
                Text("SEND HELP NOW", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Mic, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                Text("Or say \"I'm okay\"", style = MaterialTheme.typography.labelMedium, color = TextMuted)
            }
        }
    }
}
