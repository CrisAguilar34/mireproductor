package com.example.mireproductor

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class PlayerActivity : AppCompatActivity() {

    private lateinit var titleTv: TextView
    private lateinit var iconView: ImageView
    private lateinit var btnPlay: Button
    private lateinit var btnPause: Button
    private lateinit var btnStop: Button

    private var title: String = ""
    private var uriString: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        titleTv = findViewById(R.id.playerTitle)
        iconView = findViewById(R.id.playerIcon) // Asignación de la ImageView
        btnPlay = findViewById(R.id.btnPlay)
        btnPause = findViewById(R.id.btnPause)
        btnStop = findViewById(R.id.btnStop)


        title = intent.getStringExtra("title") ?: "Sin título"
        uriString = intent.getStringExtra("uri") ?: ""

        titleTv.text = title

        val titleLower = title.lowercase()
        val coverRes = when {
            titleLower.contains("sky fortress") -> R.drawable.cover1
            titleLower.contains("arrival to earth") -> R.drawable.cover2
            else -> R.drawable.ic_music_note2
        }
        iconView.setImageResource(coverRes)


        btnPlay.setOnClickListener {
            val intent = Intent(this, PlayerService::class.java).apply {
                putExtra("title", title)
                putExtra("uri", uriString)
            }
            startService(intent)
        }

        btnPause.setOnClickListener {
            val intent = Intent(this, PlayerService::class.java).apply {
                putExtra("command", "toggle")
            }
            startService(intent)
        }

        btnStop.setOnClickListener {
            val intent = Intent(this, PlayerService::class.java).apply {
                putExtra("command", "stop")
            }
            startService(intent)
            titleTv.text = "Sin reproducción"
        }
    }
}