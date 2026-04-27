package com.example.tiktok.presentation.screen

import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.tiktok.R
import com.example.tiktok.presentation.viewmodel.FeedViewModel

@Composable
fun TikTokFeedScreen(viewModel: FeedViewModel = viewModel()) {
    val pagerState = rememberPagerState { viewModel.videoUrls.size }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        VideoPlayer(
            url = viewModel.videoUrls[page],
            isPlaying = pagerState.currentPage == page,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun VideoPlayer(url: String, isPlaying: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }

    LaunchedEffect(isPlaying) {
        exoPlayer.playWhenReady = isPlaying
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    AndroidView(
        factory = { ctx ->
            (LayoutInflater.from(ctx)
                .inflate(R.layout.player_view, FrameLayout(ctx), false) as PlayerView)
                .apply { player = exoPlayer }
        },
        modifier = modifier,
    )
}
