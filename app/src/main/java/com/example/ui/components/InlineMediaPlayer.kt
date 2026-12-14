package com.example.ui.components

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.media.MediaStorageManager

@OptIn(UnstableApi::class)
@Composable
fun InlineMediaPlayer(
    urlOrPath: String,
    isVideo: Boolean,
    mediaStorage: MediaStorageManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mediaUri = remember(urlOrPath) {
        val localFile = mediaStorage.resolveStoredFile(urlOrPath)
        if (localFile != null) Uri.fromFile(localFile) else Uri.parse(urlOrPath)
    }

    val exoPlayer = remember(mediaUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(mediaUri))
            prepare()
            playWhenReady = false
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(if (isVideo) 220.dp else 88.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isVideo) Color(0xFF020617) else Color(0xFFF1F5F9))
    )
}
