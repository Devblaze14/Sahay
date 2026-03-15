package com.example.healthpro.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthpro.ui.theme.*

/**
 * Full-screen onboarding / blocking screen shown when Genie requires
 * Accessibility permission but it is not enabled.
 *
 * Primary CTA: Open Accessibility Settings
 * Secondary: Opt into Limited Mode (search only)
 */
@Composable
fun AutomationOnboardingScreen(
    onEnableAutomation: () -> Unit,
    onUseLimitedMode: () -> Unit
) {
    val context = LocalContext.current

    // Floating shield animation
    val infiniteTransition = rememberInfiniteTransition(label = "onboarding")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f, targetValue = 6f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ), label = "float"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ), label = "glow"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1628), Color(0xFF0D1F3C), Color(0xFF0A1628))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Animated shield icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .offset(y = floatOffset.dp)
        ) {
            // Glow ring
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                TealAccent.copy(alpha = glowAlpha * 0.4f),
                                BlueAccent.copy(alpha = glowAlpha * 0.2f),
                                Color.Transparent
                            )
                        )
                    )
            )
            // Inner circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(TealAccent.copy(alpha = 0.15f), BlueAccent.copy(alpha = 0.1f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Security,
                    contentDescription = "Permission Required",
                    tint = TealAccent,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Title
        Text(
            "Genie needs Accessibility\nPermission",
            style = MaterialTheme.typography.headlineSmall,
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 30.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Genie uses Android Accessibility to control other apps\nand add items to cart on your behalf.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextGray,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // What Genie does card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "What Genie will do",
                    style = MaterialTheme.typography.labelLarge,
                    color = TealAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                OnboardingBullet(Icons.Default.Search, "Search for items in apps")
                OnboardingBullet(Icons.Default.AddShoppingCart, "Add items to your cart")
                OnboardingBullet(Icons.Default.ShoppingCartCheckout, "Navigate to checkout page")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Safety guarantees card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D2818))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Safety Guarantees",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF4ADE80),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                SafetyBullet("Never completes payment — you make the final tap")
                SafetyBullet("No personal data, addresses, or payment info stored")
                SafetyBullet("Permission can be revoked anytime from Settings")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Primary CTA — Enable Automation
        Button(
            onClick = {
                onEnableAutomation()
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TealAccent
            )
        ) {
            Icon(
                Icons.Default.Security,
                null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                "Enable Automation",
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Secondary — Limited Mode
        Text(
            "Use Limited Mode — Search Only",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clickable { onUseLimitedMode() }
                .padding(vertical = 8.dp)
        )

        Text(
            "(No cart, no checkout)",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun OnboardingBullet(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon, null,
            tint = TealAccent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextWhite
        )
    }
}

@Composable
private fun SafetyBullet(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Default.CheckCircle, null,
            tint = Color(0xFF4ADE80),
            modifier = Modifier.size(16.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFB0D9C0),
            lineHeight = 18.sp
        )
    }
}
