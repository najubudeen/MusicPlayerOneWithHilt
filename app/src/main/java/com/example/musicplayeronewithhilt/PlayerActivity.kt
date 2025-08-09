package com.example.musicplayeronewithhilt

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.media.MediaPlayer
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.musicplayeronewithhilt.databinding.ActivityPlayerBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PlayerActivity : AppCompatActivity(),ServiceConnection {
    private var pressedTime: Long = 0

    @Inject
    lateinit var mainActivity: MainActivity

    companion object{
        lateinit var binding: ActivityPlayerBinding

        lateinit var musicListPA:ArrayList<Music>
        var songPosition:Int = 0
        var isPlaying:Boolean = false

        var musicService:MusicService? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //SeekBar...
        binding.seekBarPA.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser){
                    musicService!!.mediaPlayer!!.seekTo(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit

        })
        //SeekBar Ends...

        //For starting service...
        val musicintent = Intent(this,MusicService::class.java)
        bindService(musicintent,this, BIND_AUTO_CREATE)
        startService(musicintent)


        songPosition = intent.getIntExtra("index",0)

        when(intent.getStringExtra("class")){

            "MusicAdapter" -> {
                musicListPA = ArrayList()
                musicListPA.addAll(MainActivity.musicListMA)
//             initializePlayer(songPosition)
            }
        }
        binding.goBackPA.setOnClickListener {
            finish()
        }
        binding.playPauseBtnPA.setOnClickListener {
            if (isPlaying){
                pauseMusic()
            }else{
                playMusic()
            }
        }
        binding.previousBtnPA.setOnClickListener {
            if (isPlaying){
                if (0 == songPosition){
                    songPosition = musicListPA.size -1
                }else{
                    --songPosition
                }
                setPreviousSong(songPosition)
            }
        }
        binding.nextBtnPA.setOnClickListener {
            if (isPlaying){
                if (musicListPA.size -1 == songPosition){
                    songPosition = 0
                }else{
                    ++songPosition
                }
                setNextSong(songPosition)
            }
        }
        Log.i("ss",songPosition.toString())
    }
    private fun  initializePlayer(songpostion:Int){
        if (isPlaying){
            musicService!!.mediaPlayer!!.reset()
        }
        createMediaPlayer()
        setLayout(songpostion)
    }
    private fun createMediaPlayer(){

        musicService!!.mediaPlayer = MediaPlayer()
        musicService!!.mediaPlayer!!.setDataSource("http://192.168.210.85" + musicListPA[songPosition].song)
        musicService!!.mediaPlayer!!.prepare()
        musicService!!.mediaPlayer!!.start()
        isPlaying = true
        binding.playPauseBtnPA.setIconResource(R.drawable.baseline_pause_24)

        binding.seekBarStart.text = Global().formateDuration(musicService!!.mediaPlayer!!.currentPosition.toLong())
        binding.seekBarEnd.text = Global().formateDuration(musicService!!.mediaPlayer!!.duration.toLong())
        binding.seekBarPA.progress = 0
        binding.seekBarPA.max = musicService!!.mediaPlayer!!.duration

    }

    @SuppressLint("SuspiciousIndentation")
    private fun  setPreviousSong(songpostion:Int){

        musicService!!.mediaPlayer!!.reset()
        musicService!!.mediaPlayer!!.setDataSource("http://192.168.210.85"+musicListPA[songpostion].song)
        musicService!!.mediaPlayer!!.prepare()
        musicService!!.mediaPlayer!!.start()

        binding.seekBarStart.text = Global().formateDuration(musicService!!.mediaPlayer!!.currentPosition.toLong())
        binding.seekBarEnd.text = Global().formateDuration(musicService!!.mediaPlayer!!.duration.toLong())
        binding.seekBarPA.progress = 0
        binding.seekBarPA.max = musicService!!.mediaPlayer!!.duration

            setLayout(songpostion)
    }
    private fun  setNextSong(songpostion:Int){
        musicService!!.mediaPlayer!!.reset()
        musicService!!.mediaPlayer!!.setDataSource("http://192.168.210.85"+musicListPA[songpostion].song)
        musicService!!.mediaPlayer!!.prepare()
        musicService!!.mediaPlayer!!.start()

        binding.seekBarStart.text = Global().formateDuration(musicService!!.mediaPlayer!!.currentPosition.toLong())
        binding.seekBarEnd.text = Global().formateDuration(musicService!!.mediaPlayer!!.duration.toLong())
        binding.seekBarPA.progress = 0
        binding.seekBarPA.max = musicService!!.mediaPlayer!!.duration
        setLayout(songpostion)
    }
    private fun setLayout(songpostion: Int){
        Glide.with(this)
            .load("http://192.168.210.85"+ musicListPA[songpostion].song_image_path)
            .centerCrop()
            .placeholder(R.drawable.music)
            .into(binding.songImgPA)
        binding.songNamePA.text = musicListPA[songpostion].title
    }
    private fun playMusic(){
        binding.playPauseBtnPA.setIconResource(R.drawable.baseline_pause_24)
        musicService!!.showNotification(R.drawable.baseline_pause_24)
        isPlaying = true
        musicService!!.mediaPlayer!!.start()
    }
    private fun pauseMusic(){
        binding.playPauseBtnPA.setIconResource(R.drawable.baseline_play_arrow_24)
        musicService!!.showNotification(R.drawable.baseline_play_arrow_24)
        isPlaying = false
        musicService!!.mediaPlayer!!.pause()

    }
    private fun prevNextSong(increment:Boolean){
        if (increment){
            setSongPosition(increment = true)
            initializePlayer(songPosition)

        }else{
            setSongPosition(increment = false)
            initializePlayer(songPosition)
        }
    }
    private fun setSongPosition(increment:Boolean){
        if (increment){
            if (musicListPA.size -1 == songPosition){
                songPosition = 0
            }else{
                ++songPosition
            }
        }else{
            if (0 == songPosition){
                songPosition = musicListPA.size -1
            }else{
                --songPosition
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
//        musicService!!.mediaPlayer!!.reset()
        musicService!!.mediaPlayer!!.stop()
        isPlaying = false
    }

    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
        val binder = service as MusicService.MyBinder
        musicService = binder.currentService()

//        createMediaPlayer()
        musicService!!.showNotification(R.drawable.baseline_pause_24)
        initializePlayer(songPosition)
        musicService!!.seekBarSetup()
    }

    override fun onServiceDisconnected(name: ComponentName?) {
        musicService = null
    }
}