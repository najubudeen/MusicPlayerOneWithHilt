package com.example.musicplayeronewithhilt

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.musicplayeronewithhilt.databinding.MusicViewBinding


class MusicAdapter(val context:Context,val musicList:List<Music>):RecyclerView.Adapter<MusicAdapter.MyViewHolder>() {
    class MyViewHolder(binding: MusicViewBinding):RecyclerView.ViewHolder(binding.root){
        val title = binding.songTitle
        val song_path = binding.songPath
        val image = binding.imageMV
        val duration = binding.songduration
        val root = binding.root
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(MusicViewBinding.inflate(LayoutInflater.from(context),parent,false))
    }

    override fun getItemCount(): Int {
        return musicList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.title.text = musicList[position].title
        holder.song_path.text = "http://192.168.210.85"+musicList[position].song
        holder.duration.text = musicList[position].duration

        Glide.with(context)
            .load("http://192.168.210.85"+musicList[position].song_image_path)
            .centerCrop()
            .placeholder(R.drawable.music)
            .into(holder.image)
        holder.itemView.setOnClickListener {
            val intent = Intent(context,PlayerActivity::class.java)
            intent.putExtra("index",position)
            intent.putExtra("class","MusicAdapter")
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
            ContextCompat.startActivity(context,intent,null)
//            Toast.makeText(context, "${position}", Toast.LENGTH_SHORT).show()
        }
    }
}