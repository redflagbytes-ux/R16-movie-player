package com.r16movie

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.media3.common.Tracks

class MainActivity : AppCompatActivity() {
    private lateinit var playerView: PlayerView
    private lateinit var fileName: TextView
    private lateinit var videoInfo: TextView
    private var player: ExoPlayer? = null
    private var audioOnly = false
    private var speedIndex = 0
    private val speeds = floatArrayOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    private var sleepMinutes = 0
    private var sleepTimer: CountDownTimer? = null

    private val mediaPicker =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let { openMedia(it, uri.lastPathSegment ?: "Selected media") }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)
        fileName = findViewById(R.id.fileName)
        videoInfo = findViewById(R.id.videoInfo)

        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.addListener(object : Player.Listener {
                override fun onTracksChanged(tracks: Tracks) {
                    updateVideoInfo(tracks)
                }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    Toast.makeText(this@MainActivity, "Playback error: ${error.errorCodeName}", Toast.LENGTH_LONG).show()
                }
            })
        }

        findViewById<Button>(R.id.openButton).setOnClickListener {
            mediaPicker.launch(arrayOf("video/*", "audio/*"))
        }
        findViewById<Button>(R.id.urlButton).setOnClickListener { showUrlDialog() }
        findViewById<Button>(R.id.audioOnlyButton).setOnClickListener { setAudioOnly(true) }
        findViewById<Button>(R.id.videoButton).setOnClickListener { setAudioOnly(false) }
        findViewById<Button>(R.id.speedButton).setOnClickListener { cycleSpeed() }
        findViewById<Button>(R.id.fitButton).setOnClickListener { cycleResizeMode() }
        findViewById<Button>(R.id.sleepButton).setOnClickListener { cycleSleepTimer() }
    }

    private fun openMedia(uri: Uri, label: String) {
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: Exception) { }
        player?.setMediaItem(MediaItem.fromUri(uri))
        player?.prepare()
        player?.play()
        fileName.text = label
        videoInfo.text = "Reading media tracks…"
        setAudioOnly(false)
    }

    private fun showUrlDialog() {
        val input = EditText(this).apply {
            hint = "https://example.com/video.mp4"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setTextColor(0xFFFFFFFF.toInt())
        }
        AlertDialog.Builder(this)
            .setTitle("Play network URL")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Play") { _, _ ->
                val value = input.text.toString().trim()
                if (value.startsWith("https://")) {
                    openMedia(Uri.parse(value), value)
                } else {
                    Toast.makeText(this, "Enter a valid HTTPS URL", Toast.LENGTH_SHORT).show()
                }
            }.show()
    }

    private fun setAudioOnly(enabled: Boolean) {
        audioOnly = enabled
        player?.trackSelectionParameters = player?.trackSelectionParameters
            ?.buildUpon()
            ?.setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, enabled)
            ?.build() ?: return
        playerView.videoSurfaceView?.visibility = if (enabled) View.GONE else View.VISIBLE
        Toast.makeText(this, if (enabled) "Audio-only playback enabled" else "Video playback enabled", Toast.LENGTH_SHORT).show()
    }

    private fun cycleSpeed() {
        speedIndex = (speedIndex + 1) % speeds.size
        val speed = speeds[speedIndex]
        player?.playbackParameters = PlaybackParameters(speed)
        findViewById<Button>(R.id.speedButton).text = "SPEED ${speed}x"
    }

    private fun cycleResizeMode() {
        val next = when (playerView.resizeMode) {
            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        }
        playerView.resizeMode = next
        findViewById<Button>(R.id.fitButton).text = when (next) {
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "CROP MODE"
            AspectRatioFrameLayout.RESIZE_MODE_FILL -> "STRETCH MODE"
            else -> "FIT MODE"
        }
    }

    private fun cycleSleepTimer() {
        sleepTimer?.cancel()
        sleepMinutes = when (sleepMinutes) { 0 -> 15; 15 -> 30; 30 -> 60; else -> 0 }
        findViewById<Button>(R.id.sleepButton).text =
            if (sleepMinutes == 0) "SLEEP TIMER: OFF" else "SLEEP TIMER: ${sleepMinutes} MIN"
        if (sleepMinutes > 0) {
            sleepTimer = object : CountDownTimer(sleepMinutes * 60_000L, 1_000L) {
                override fun onTick(millisUntilFinished: Long) = Unit
                override fun onFinish() {
                    player?.pause()
                    sleepMinutes = 0
                    findViewById<Button>(R.id.sleepButton).text = "SLEEP TIMER: OFF"
                }
            }.start()
        }
    }

    private fun updateVideoInfo(tracks: Tracks) {
        val lines = mutableListOf<String>()
        for (group in tracks.groups) {
            for (i in 0 until group.length) {
                val format = group.getTrackFormat(i)
                if (format.sampleMimeType?.startsWith("video/") == true) {
                    val resolution = if (format.width > 0 && format.height > 0)
                        "${format.width} × ${format.height}" else "Unknown resolution"
                    val label = when {
                        format.height >= 4320 -> "8K source"
                        format.height >= 2160 -> "4K source"
                        else -> "Video"
                    }
                    val fps = if (format.frameRate > 0) "${format.frameRate} fps" else "Frame rate unknown"
                    val bitrate = if (format.bitrate > 0) "${format.bitrate / 1000} kbps" else "Bitrate unknown"
                    lines += "$label\n$resolution • ${format.sampleMimeType}\n$fps • $bitrate"
                }
            }
        }
        videoInfo.text = if (lines.isEmpty()) {
            "No video track detected, or track details are not yet available. 4K/8K decoding depends on device hardware and codec support."
        } else {
            lines.distinct().joinToString("\n\n") +
                "\n\nPlayback uses Android/Media3 platform decoders. Actual 4K/8K support depends on your device."
        }
    }

    override fun onDestroy() {
        sleepTimer?.cancel()
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
