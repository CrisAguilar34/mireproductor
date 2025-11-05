package com.example.mireproductor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


class MainActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)


        val songs = listOf(
            Song("Sky Fortress - Waterflame", "04:33", Uri.parse("android.resource://$packageName/${R.raw.audio1}")),
            Song("Arrival To Earth - Steve Jablonsky", "05:25", Uri.parse("android.resource://$packageName/${R.raw.audio2}"))
        )


        val adapter = MusicAdapter(songs) { song ->
            val intent = Intent(this, PlayerActivity::class.java).apply {
                putExtra("title", song.title)
                putExtra("uri", song.uri.toString())
            }
            startActivity(intent)
        }
        recyclerView.adapter = adapter
    }
}