package com.vynloop.gallery

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : ComponentActivity() {
    private var selectedVideos by mutableStateOf<List<Uri>>(emptyList())
    private val picker = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        selectedVideos = uris
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val bg = Color(0xFF0B0713)
            val purple = Color(0xFF9B5CFF)
            var current by remember { mutableIntStateOf(0) }
            var looping by remember { mutableStateOf(true) }
            var playing by remember { mutableStateOf(true) }
            val player = remember {
                ExoPlayer.Builder(this).build().apply {
                    repeatMode = Player.REPEAT_MODE_ALL
                    playWhenReady = true
                }
            }
            DisposableEffect(Unit) { onDispose { player.release() } }
            LaunchedEffect(selectedVideos) {
                if (selectedVideos.isNotEmpty()) {
                    player.setMediaItems(selectedVideos.map { MediaItem.fromUri(it) })
                    player.prepare()
                    player.seekTo(0, 0)
                    player.play()
                    current = 0
                }
            }
            LaunchedEffect(looping) { player.repeatMode = if (looping) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF }
            LaunchedEffect(playing) { if (playing) player.play() else player.pause() }
            MaterialTheme(colorScheme = darkColorScheme(primary = purple, background = bg, surface = Color(0xFF171022))) {
                Surface(Modifier.fillMaxSize(), color = bg) {
                    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("VynLoop", color = Color.White, fontSize = 28.sp, style = MaterialTheme.typography.headlineLarge)
                                Text("Videoların kesintisiz döngüsü", color = Color(0xFFB9A8D3), fontSize = 13.sp)
                            }
                            Icon(Icons.Default.Loop, null, tint = purple, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.height(22.dp))
                        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFF171022), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                            if (selectedVideos.isNotEmpty()) {
                                AndroidView(factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } }, modifier = Modifier.fillMaxSize())
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.PlayArrow, null, tint = purple, modifier = Modifier.size(70.dp))
                                    Text("Henüz video seçilmedi", color = Color.White)
                                    Text("Galerinden videolar ekle", color = Color(0xFFB9A8D3), fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = { picker.launch("video/*") }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Galeriden video seç")
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { playing = !playing }, modifier = Modifier.weight(1f).height(50.dp)) {
                                Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null); Spacer(Modifier.width(5.dp)); Text(if (playing) "Duraklat" else "Oynat")
                            }
                            OutlinedButton(onClick = { looping = !looping }, modifier = Modifier.weight(1f).height(50.dp)) {
                                Icon(Icons.Default.Loop, null); Spacer(Modifier.width(5.dp)); Text(if (looping) "Döngü açık" else "Döngü kapalı")
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(if (selectedVideos.isEmpty()) "Video listesi boş" else "${selectedVideos.size} video • Otomatik sırayla oynatılır", color = Color(0xFFB9A8D3), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
