package com.example.healthpro.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.healthpro.genie.GenieAccessibilityService
import com.example.healthpro.ui.theme.*

@Composable
fun SettingsScreen() {
    val context = LocalContext.current

    // Live accessibility status — refreshes on resume
    var isAccessibilityEnabled by remember { mutableStateOf(GenieAccessibilityService.isRunning()) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isAccessibilityEnabled = GenieAccessibilityService.isRunning()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkNavy)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        // ── Genie Automation Section (TOP — real control surface) ──
        Text(
            "GENIE AUTOMATION",
            style = MaterialTheme.typography.labelMedium,
            color = TealAccent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isAccessibilityEnabled) Color(0xFF0D2818) else CardDark
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Status row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAccessibilityEnabled)
                                        Color(0xFF4ADE80).copy(alpha = 0.15f)
                                    else
                                        HelpRed.copy(alpha = 0.12f)
                                )
                        ) {
                            Icon(
                                if (isAccessibilityEnabled) Icons.Default.CheckCircle
                                else Icons.Default.Cancel,
                                null,
                                tint = if (isAccessibilityEnabled) Color(0xFF4ADE80) else HelpRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                "Accessibility Service",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (isAccessibilityEnabled) "✅ Enabled" else "❌ Disabled",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isAccessibilityEnabled) Color(0xFF4ADE80) else HelpRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Explanation
                Text(
                    "Genie uses Android Accessibility to operate other apps on your behalf — " +
                            "searching items, adding to cart, and navigating to checkout.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Action button — opens system Accessibility Settings
                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAccessibilityEnabled) CardDark else TealAccent
                    )
                ) {
                    Icon(
                        Icons.Default.Settings,
                        null,
                        tint = if (isAccessibilityEnabled) TextWhite else Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isAccessibilityEnabled) "Manage in System Settings"
                        else "Enable Automation",
                        fontWeight = FontWeight.Bold,
                        color = if (isAccessibilityEnabled) TextWhite else Color.Black
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── General Settings ──
        Text(
            "GENERAL",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        SettingsItem(Icons.Default.Person, "Profile", "Manage your profile")
        SettingsItem(Icons.Default.Notifications, "Notifications", "Alert preferences")
        SettingsItem(Icons.Default.ContactPhone, "Emergency Contacts", "Manage contacts")
        SettingsItem(Icons.Default.AccessTime, "Inactivity Timer", "Set check-in interval")
        SettingsItem(Icons.Default.VolumeUp, "Accessibility", "Font size, voice settings")
        SettingsItem(Icons.Default.Info, "About SAHAY", "Version 1.0")
    }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp).clip(CircleShape)
                    .background(TealAccent.copy(alpha = 0.1f))
            ) {
                Icon(icon, null, tint = TealAccent, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextWhite,
                    fontWeight = FontWeight.SemiBold
                )
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Icon(Icons.Default.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(24.dp))
        }
    }
}
