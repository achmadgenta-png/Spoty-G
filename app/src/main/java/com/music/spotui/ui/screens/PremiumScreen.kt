package com.music.spotui.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.music.spotui.ui.navigation.Routes
import com.music.spotui.ui.theme.AppBackground

/**
 * Premium tab — honest on purpose: Spoty G is free and has no Premium tier,
 * no subscription and no payment at all. Everything Spotify locks behind
 * Premium is already free here, so this page lists what is included and
 * links to the real places that control it (Settings, GitHub). No buy
 * button, no fake price, every button on this page really works.
 */
@Composable
fun PremiumScreen(navController: NavController) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            "Premium",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 4.dp),
        )
        Text(
            "Spoty G is free — there is no Premium plan, no subscription and no payment. Everything below is already yours.",
            color = Color(0xFFB3B3B3),
            fontSize = 15.sp,
            lineHeight = 21.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(20.dp))

        // Features that are already free in Spoty G.
        val freeFeatures = listOf(
            "Lossless / FLAC audio" to "High-quality sound without a paid tier — pick it in Settings.",
            "Deezer as a backup source" to "If YouTube Music can't find a track, Deezer steps in.",
            "DNS-over-HTTPS fallback" to "Keeps playback working even with Private DNS on your phone.",
            "Downloads" to "Save tracks for offline listening.",
            "Lyrics & translation" to "Synced lyrics with translation, right in the player.",
            "Wrapped, Charts & stats" to "Your year in music, charts and listening history included.",
        )
        freeFeatures.forEach { (title, subtitle) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFF1ED760),
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = Color(0xFFB3B3B3), fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        PremiumButton("Audio quality settings") {
            navController.navigate(Routes.Settings.route)
        }
        PremiumButton("Spoty G on GitHub") {
            runCatching {
                context.startActivity(
                    android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://github.com/achmadgenta-png/Spoty-G/releases/latest"),
                    )
                )
            }
        }
        PremiumButton("Back to Home", filled = false) {
            navController.navigate(Routes.Home.route) {
                popUpTo(Routes.Home.route) { inclusive = false }
                launchSingleTop = true
            }
        }
        Spacer(Modifier.height(32.dp))
        Text(
            "Spoty G is a free community project. If you paid anyone for it, that wasn't us.",
            color = Color(0xFF888888),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
        )
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun PremiumButton(label: String, filled: Boolean = true, onClick: () -> Unit) {
    Text(
        label,
        color = if (filled) Color.Black else Color.White,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(50))
            .background(if (filled) Color(0xFF1ED760) else Color(0xFF2A2A2A))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(vertical = 13.dp),
    )
}
