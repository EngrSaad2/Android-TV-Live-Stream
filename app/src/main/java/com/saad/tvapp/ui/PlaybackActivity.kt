package com.saad.tvapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.saad.tvapp.R

class PlaybackActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playback)

        val videoUrl = intent.getStringExtra(EXTRA_URL)
        if (videoUrl.isNullOrBlank()) {
            Toast.makeText(this, "Invalid stream", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val playerView = findViewById<PlayerView>(R.id.player_view)
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
            exo.setMediaItem(MediaItem.fromUri(videoUrl))
            exo.prepare()
            exo.playWhenReady = true
        }
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }

    companion object {
        const val EXTRA_URL = "extra_url"
    }
}
