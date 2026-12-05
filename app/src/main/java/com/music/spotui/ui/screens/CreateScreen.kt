package com.music.spotui.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.music.spotui.data.api.Api
import com.music.spotui.data.api.SpotifySync
import com.music.spotui.ui.navigation.Routes
import com.music.spotui.ui.theme.AppBackground

/**
 * Create tab — everything here really works: a new playlist is created on
 * Spotify through the same SpotifySync path the Library uses, and every
 * shortcut below opens a real screen. No decorative actions.
 */
@Composable
fun CreateScreen(navController: NavController) {
    val context = LocalContext.current
    var playlistName by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }

    fun createPlaylist() {
        val name = playlistName.trim()
        if (name.isBlank() || creating) return
        creating = true
        // A real Spotify playlist (empty), via the same SpotifySync path
        // the Library's "New playlist" dialog uses.
        SpotifySync.createPlaylistWithTrack(context, name, "") { ok ->
            // onDone runs on an IO thread — UI work goes to main.
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                creating = false
                if (ok) {
                    Api.HomeCache.clear()
                    playlistName = ""
                    Toast.makeText(context, "Playlist \"$name\" created", Toast.LENGTH_SHORT).show()
                    navController.navigate(Routes.Library.route) {
                        popUpTo(Routes.Library.route) { inclusive = false }
                        launchSingleTop = true
                    }
                } else {
                    Toast.makeText(context, "Couldn't create playlist — check your connection", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            "Create",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 4.dp),
        )
        Text(
            "Make something new — a playlist, or jump to your year in music and your files.",
            color = Color(0xFFB3B3B3),
            fontSize = 15.sp,
            lineHeight = 21.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(20.dp))

        Text(
            "New playlist",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = playlistName,
            onValueChange = { playlistName = it },
            singleLine = true,
            label = { Text("Playlist name") },
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedLabelColor = Color(0xFFB3B3B3),
                unfocusedLabelColor = Color(0xFFB3B3B3),
                focusedIndicatorColor = Color(0xFF1ED760),
                unfocusedIndicatorColor = Color(0xFF555555),
                cursorColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (creating) "Creating…" else "Create playlist",
            color = if (playlistName.isBlank() || creating) Color(0xFF888888) else Color.Black,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(50))
                .background(if (playlistName.isBlank() || creating) Color(0xFF2A2A2A) else Color(0xFF1ED760))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { createPlaylist() }
                .padding(vertical = 13.dp),
        )

        Spacer(Modifier.height(28.dp))
        Text(
            "More to create from",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(6.dp))
        CreateShortcutRow(
            icon = { Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)) },
            title = "Your Wrapped",
            subtitle = "Replay your year in music as a story",
        ) { navController.navigate(Routes.Wrapped.route) }
        CreateShortcutRow(
            icon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)) },
            title = "Listening history",
            subtitle = "Your plays and stats",
        ) { navController.navigate(Routes.History.route) }
        CreateShortcutRow(
            icon = { Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)) },
            title = "Charts",
            subtitle = "What's trending right now",
        ) { navController.navigate(Routes.Charts.route) }
        CreateShortcutRow(
            icon = {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(com.music.spotui.R.drawable.ic_library_big),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            },
            title = "Local files",
            subtitle = "Music stored on this device",
        ) { navController.navigate(Routes.LocalFiles.route) }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun CreateShortcutRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2A2A2A)),
        ) { icon() }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color(0xFFB3B3B3), fontSize = 13.sp)
        }
    }
}
