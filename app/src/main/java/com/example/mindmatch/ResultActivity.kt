package com.example.mindmatch

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.mindmatch.databinding.ActivityResultBinding
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private val client = OkHttpClient()
    private val baseUrl = "https://firesquad-image-preference-backend.hf.space"

    // Flags to track when both network calls are complete
    private var isScoreLoaded = false
    private var isPlotLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionId = intent.getStringExtra("sessionId")
        if (sessionId != null) {
            // Start both network requests
            fetchResult(sessionId)
            fetchKDEPlot(sessionId)
        } else {
            Toast.makeText(this, "Error: Session ID not found.", Toast.LENGTH_LONG).show()
            showContent()
        }

        binding.btnPlayAgain.setOnClickListener {
            val intent = Intent(this, WelcomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }

    private fun fetchResult(sessionId: String) {
        val request = Request.Builder().url("$baseUrl/get-result/$sessionId").build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@ResultActivity, "Failed to load score", Toast.LENGTH_SHORT).show()
                    isScoreLoaded = true
                    checkIfAllDataLoaded()
                }
            }

            @SuppressLint("SetTextI18n")
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    response.body?.string()?.let {
                        try {
                            val json = JSONObject(it)
                            val matchCount = json.getInt("matchCount")
                            val total = json.getInt("total")
                            runOnUiThread {
                                binding.finalScoreTextView.text = "✅ Agreement with Model: $matchCount / $total"
                                isScoreLoaded = true
                                checkIfAllDataLoaded()
                            }
                        } catch (e: Exception) {
                            // Log the detailed exception for debugging
                            Log.e("ResultParsingError", "Failed to parse JSON results: ${e.message}", e)
                            runOnUiThread {
                                Toast.makeText(this@ResultActivity, "Failed to parse results. Please try again later.", Toast.LENGTH_LONG).show()
                            }
                        }

                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(this@ResultActivity, "Error fetching score", Toast.LENGTH_SHORT).show()
                        isScoreLoaded = true
                        checkIfAllDataLoaded()
                    }
                }
            }
        })
    }

    private fun fetchKDEPlot(sessionId: String) {
        val request = Request.Builder().url("$baseUrl/preference-distribution/$sessionId").build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@ResultActivity, "Failed to load plot", Toast.LENGTH_SHORT).show()
                    isPlotLoaded = true
                    checkIfAllDataLoaded()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    response.body?.byteStream()?.let {
                        val bitmap = BitmapFactory.decodeStream(it)
                        runOnUiThread {
                            Glide.with(this@ResultActivity)
                                .load(bitmap)
                                .into(binding.kdeImageView)
                            isPlotLoaded = true
                            checkIfAllDataLoaded()
                        }
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(this@ResultActivity, "Error fetching plot", Toast.LENGTH_SHORT).show()
                        isPlotLoaded = true
                        checkIfAllDataLoaded()
                    }
                }
            }
        })
    }

    private fun checkIfAllDataLoaded() {
        // If both the score AND the plot have finished loading, show the content
        if (isScoreLoaded && isPlotLoaded) {
            showContent()
        }
    }

    private fun showContent() {
        // Hide the loading animation and show the results
        binding.loadingGroup.visibility = View.GONE
        binding.contentGroup.visibility = View.VISIBLE
    }
}