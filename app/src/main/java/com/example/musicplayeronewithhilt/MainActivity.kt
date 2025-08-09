package com.example.musicplayeronewithhilt

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayeronewithhilt.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.system.exitProcess
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    @Inject
    lateinit var songInterface: SongInterface
    lateinit var musicAdapter: MusicAdapter
    companion object{
       lateinit var musicListMA: List<Music>
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        /*val service = SongFactory.makeSongLists()
        val response = service.getAllSongs()*/
        CoroutineScope(Dispatchers.IO).launch {
            withContext(Dispatchers.Main){
                val response = songInterface.getAllSongs()

                if (response.isSuccessful){
                    binding.recyclr.setHasFixedSize(true)
                    binding.recyclr.setItemViewCacheSize(13)
                    binding.recyclr.layoutManager = LinearLayoutManager(this@MainActivity)

                    response.body()?.let {
                        musicListMA = it

                        musicAdapter = MusicAdapter(this@MainActivity, musicListMA)
                        binding.recyclr.adapter = musicAdapter
                        Log.i("yy", musicListMA.toString())
                    }

                }

            }
        }

        /*response.enqueue(object :Callback<ArrayList<Music>>{
            override fun onResponse(
                call: Call<ArrayList<Music>>,
                response: Response<ArrayList<Music>>
            ) {
                response.body()?.let {

                binding.recyclr.setHasFixedSize(true)
                binding.recyclr.setItemViewCacheSize(13)
                binding.recyclr.layoutManager = LinearLayoutManager(this@MainActivity)

                musicListMA = it

                musicAdapter = MusicAdapter(this@MainActivity, musicListMA)
                binding.recyclr.adapter = musicAdapter
                    Log.i("yy", musicListMA.toString())

                }
            }
            override fun onFailure(call: Call<ArrayList<Music>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Error ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })*/

    }

    override fun onDestroy() {
        super.onDestroy()
        if (PlayerActivity.isPlaying){
            PlayerActivity.musicService!!.mediaPlayer!!.stop()
            PlayerActivity.musicService!!.mediaPlayer!!.release()
            PlayerActivity.musicService!!.mediaPlayer = null
            exitProcess(1)
        }
    }

}
/*interface SongInterface{
    @GET("/kicker-music/wordpress/wp-json/kicker-api/get-all-music")
   fun getAllSongs():Call<ArrayList<Music>>
}*/

/*object SongFactory{
    const val BASE_URL = "http://192.168.210.85"
    fun makeSongLists():SongInterface{
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(SongInterface::class.java)
    }
}*/
