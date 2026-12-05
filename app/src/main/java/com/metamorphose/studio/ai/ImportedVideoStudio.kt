package com.metamorphose.studio.ai

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@Composable
fun ImportedVideoStudio() {
    val context = LocalContext.current
    var selectedVideo by remember { mutableStateOf<android.net.Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedVideo = uri
    }
    val player = remember(context) { ExoPlayer.Builder(context).build() }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(selectedVideo) {
        selectedVideo?.let {
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
            player.playWhenReady = false
        }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("IMPORTER UNE VIDÉO", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { picker.launch("video/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(if (selectedVideo == null) "Choisir une vidéo" else "Changer la vidéo")
        }
        selectedVideo?.let {
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(230.dp),
                factory = { ctx -> PlayerView(ctx).apply { this.player = player } },
                update = { it.player = player }
            )
            Text("Vidéo chargée. L'aperçu fonctionne; le rendu facial IA image par image et l'export transformé restent à connecter.", style = MaterialTheme.typography.bodySmall)
        } ?: Text("Sélectionnez un fichier vidéo depuis votre appareil.", style = MaterialTheme.typography.bodySmall)
    }
}
