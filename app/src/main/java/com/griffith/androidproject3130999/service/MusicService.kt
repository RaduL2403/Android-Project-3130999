//Radu Lupu 3130999

package com.griffith.androidproject3130999.service

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import com.griffith.androidproject3130999.R

// Background music
class MusicService : Service(){

    private var mediaPlayer: MediaPlayer? = null
    private var playlist = mutableListOf<Int>()
    private var currentTrackIndex = 0

    override fun onCreate(){
        super.onCreate()
        try {
            // Find all MP3 audio resources inside res/raw/
            val rawFields = R.raw::class.java.fields
            for (field in rawFields) {
                val resId = field.getInt(null)
                if (resId != 0) {
                    playlist.add(resId)
                }
            }

            if(playlist.isNotEmpty()){
                playNextTrack()
            }

        } catch (_: Exception) {
            mediaPlayer = null
        }

    }

    private fun playNextTrack(){
        if (playlist.isEmpty()) return


        mediaPlayer?.release()
        val currentResId = playlist[currentTrackIndex]

        mediaPlayer = MediaPlayer.create(this, currentResId).apply {
            setVolume(0.2f, 0.2f)
            setOnCompletionListener {
                currentTrackIndex = (currentTrackIndex + 1) % playlist.size
                playNextTrack()
            }

            start()

        }


    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            "PAUSE" -> {
                mediaPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.pause()
                    }
                }
            }
            "STOP" -> {
                stopSelf()
            }
            else -> {
                mediaPlayer?.let { player ->
                    if (!player.isPlaying) {
                        player.start()
                    }
                }
            }
        }

        return START_NOT_STICKY

    }

    override fun onDestroy(){
        super.onDestroy()
        mediaPlayer?.let { player ->
            if (player.isPlaying){
                player.stop()
            }

            player.release()
        }

        mediaPlayer = null

    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }


}
