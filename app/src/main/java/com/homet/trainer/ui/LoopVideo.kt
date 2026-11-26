package com.homet.trainer.ui

import android.content.Context
import android.media.MediaPlayer
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

/**
 * 영상을 SurfaceView 에 반복 재생한다.
 * 속도(0.75x / 1.0x / 1.25x)를 PlaybackParams 로 그대로 반영하므로 화면 속도와 카운트가 함께 움직인다.
 *
 * - [rawResId] : 앱에 들어 있는 res/raw 영상
 * - [file] : 폰에서 가져온 사용자 영상(filesDir/custom_videos)
 */
@Composable
fun LoopVideo(
    rawResId: Int,
    speed: Float,
    playing: Boolean,
    modifier: Modifier = Modifier
) {
    VideoSurface(
        sourceKey = "raw:$rawResId",
        speed = speed,
        playing = playing,
        modifier = modifier,
        attach = { ctx, mp ->
            ctx.resources.openRawResourceFd(rawResId).use { fd ->
                mp.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
        }
    )
}

@Composable
fun LoopVideo(
    file: File,
    speed: Float,
    playing: Boolean,
    modifier: Modifier = Modifier
) {
    VideoSurface(
        sourceKey = "file:${file.absolutePath}:${file.length()}",
        speed = speed,
        playing = playing,
        modifier = modifier,
        attach = { _, mp -> mp.setDataSource(file.absolutePath) }
    )
}

@Composable
private fun VideoSurface(
    sourceKey: String,
    speed: Float,
    playing: Boolean,
    modifier: Modifier = Modifier,
    attach: (Context, MediaPlayer) -> Unit
) {
    key(sourceKey) {
        var player by remember(sourceKey) { mutableStateOf<MediaPlayer?>(null) }

        DisposableEffect(sourceKey) {
            onDispose {
                player?.let { mp ->
                    runCatching { mp.stop() }
                    runCatching { mp.release() }
                }
                player = null
            }
        }

        AndroidView(
            modifier = modifier.fillMaxSize(),
            factory = { ctx: Context ->
                SurfaceView(ctx).apply {
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            runCatching {
                                val mp = MediaPlayer()
                                attach(ctx, mp)
                                mp.isLooping = true
                                mp.setVolume(0f, 0f)
                                mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                                mp.setDisplay(holder)
                                mp.prepare()
                                runCatching {
                                    mp.playbackParams = mp.playbackParams.setSpeed(speed)
                                }
                                if (playing) mp.start()
                                player = mp
                            }
                        }

                        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

                        override fun surfaceDestroyed(holder: SurfaceHolder) {
                            player?.let { mp ->
                                runCatching { mp.stop() }
                                runCatching { mp.release() }
                            }
                            player = null
                        }
                    })
                }
            }
        )

        LaunchedEffect(speed, playing, player) {
            val mp = player ?: return@LaunchedEffect
            runCatching { mp.playbackParams = mp.playbackParams.setSpeed(speed) }
            if (playing) {
                runCatching { if (!mp.isPlaying) mp.start() }
            } else {
                runCatching { if (mp.isPlaying) mp.pause() }
            }
        }
    }
}
