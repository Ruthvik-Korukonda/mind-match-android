package com.example.mindmatch

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.mindmatch.databinding.ActivityMainBinding
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.util.*
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    private val baseUrl = "https://firesquad-image-preference-backend.hf.space"

    private val imagePairQueue = LinkedList<Pair<JSONObject, JSONObject>>()
    private var isProcessingClick = true
    private val sessionId: String = UUID.randomUUID().toString()
    private var pairCount = 0
    private val maxPairs = 10
    private var isFetching = false

    // A flag to track if this is the first time images are being displayed.
    private var isFirstLoad = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // CORRECTED: Access views directly from the binding object
        binding.image1.setOnClickListener { handleImageClick("image1") }
        binding.image2.setOnClickListener { handleImageClick("image2") }

        startGame()
    }

    private fun startGame() {
        fetchNextPair()
    }

    private fun handleImageClick(userChoice: String) {
        if (isProcessingClick || imagePairQueue.isEmpty()) return
        isProcessingClick = true

        // CORRECTED: Access views directly
        val selectedFrame = if (userChoice == "image1") binding.cardImage1 else binding.cardImage2
        selectedFrame.background = ContextCompat.getDrawable(this, R.drawable.card_selected_glow)

        val shownPair = imagePairQueue.removeFirst()
        val image1Filename = shownPair.first.getString("filename")
        val image2Filename = shownPair.second.getString("filename")

        pairCount++
        submitPreference(image1Filename, image2Filename, userChoice)

        Handler(Looper.getMainLooper()).postDelayed({
            displayNextPair()
        }, 400)
    }

    private fun displayNextPair() {
        if (isFirstLoad) {
            binding.loadingGroup.visibility = View.GONE
            binding.contentGroup.visibility = View.VISIBLE
            isFirstLoad = false
        }

        // CORRECTED: Access views directly
        binding.cardImage1.background = null
        binding.cardImage2.background = null

        if (imagePairQueue.isEmpty()) {
            if (pairCount >= maxPairs) {
                showFinalSummary()
            }
            // CORRECTED: Access views directly
            binding.image1.setImageDrawable(null)
            binding.image2.setImageDrawable(null)
            return
        }else if (imagePairQueue.size < 2 && pairCount + imagePairQueue.size < maxPairs) {
                fetchNextPair()
        }

        val nextPair = imagePairQueue.first
        val image1Url = nextPair.first.getString("url")
        val image2Url = nextPair.second.getString("url")

        // CORRECTED: Access views directly
        Glide.with(this).load(image1Url).placeholder(R.drawable.loading) // Show robot pic while loading
            .error(R.drawable.robo_error).into(binding.image1)
        Glide.with(this).load(image2Url).placeholder(R.drawable.loading) // Show robot pic while loading
            .error(R.drawable.robo_error).into(binding.image2)

        isProcessingClick = false
    }

    private fun showFinalSummary() {
        if (!isFinishing) {
            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra("sessionId", sessionId)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun fetchNextPair() {
        if (isFetching ||pairCount + imagePairQueue.size >= maxPairs) return
        isFetching = true

        val request = Request.Builder().url("$baseUrl/get-image-pair/$sessionId").build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Network Error", Toast.LENGTH_SHORT).show()
                }
                isFetching = false
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                if (response.isSuccessful && responseBody != null) {
                    synchronized(imagePairQueue) {
                        val wasQueueEmpty = imagePairQueue.isEmpty()
                        try {
                            val json = JSONObject(responseBody)
                            val image1 = json.getJSONObject("image1")
                            val image2 = json.getJSONObject("image2")
                            imagePairQueue.add(Pair(image1, image2))

                            if (wasQueueEmpty) {
                                runOnUiThread {
                                    displayNextPair()
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("JSON_ERROR", "Failed to parse image pair: $responseBody", e)
                            runOnUiThread {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Error fetching images.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }else {
                    Log.e("API_ERROR", "Server returned an error: ${response.code}")
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Could not connect to server.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                isFetching = false
            }
        })
    }

    private fun submitPreference(image1Filename: String, image2Filename: String, userChoice: String) {
        val formBody = FormBody.Builder()
            .add("category", "default")
            .add("step", (pairCount - 1).toString())
            .add("image1_filename", image1Filename)
            .add("image2_filename", image2Filename)
            .add("user_choice_image", userChoice)
            .add("session_id", sessionId)
            .build()
        val request = Request.Builder().url("$baseUrl/log-choice").post(formBody).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("API_LOG", "Failed to log preference: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                Log.i("API_LOG", "Preference logged for step: ${pairCount - 1}")
                fetchNextPair()
            }
        })
    }
}