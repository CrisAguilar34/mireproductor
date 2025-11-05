package com.example.mireproductor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class MusicAdapter(private val items: List<Song>, private val onClick: (Song) -> Unit) : RecyclerView.Adapter<MusicAdapter.VH>() {


    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.songTitle)
        val duration: TextView = view.findViewById(R.id.songDuration)
        val icon: ImageView = view.findViewById(R.id.songIcon)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_song, parent, false)
        return VH(view)
    }


    override fun onBindViewHolder(holder: VH, position: Int) {
        val song = items[position]
        holder.title.text = song.title
        holder.duration.text = song.duration
        holder.icon.setImageResource(R.drawable.ic_music_note2)
        holder.itemView.setOnClickListener { onClick(song) }
    }


    override fun getItemCount(): Int = items.size
}