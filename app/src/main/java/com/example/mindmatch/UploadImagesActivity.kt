package com.example.mindmatch

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class UploadImagesActivity : AppCompatActivity() {

    private lateinit var progressBar: LottieAnimationView
    private lateinit var textViewStatus: TextView
    private val client = OkHttpClient()

    // This is the new, modern way to handle the image picker result
    private val pickImages = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            // ✅ Show the "Uploading..." message before starting the upload
            progressBar.visibility = View.VISIBLE
            textViewStatus.visibility = View.VISIBLE
            uploadMultipleImages(uris)
        } else {
            Toast.makeText(this, "Image selection cancelled", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_images)

        progressBar = findViewById(R.id.lottieAnimationView)
        textViewStatus = findViewById(R.id.textViewStatus)

        // ✅ Hide the views initially
        progressBar.visibility = View.GONE
        textViewStatus.visibility = View.GONE

        // Launch the modern image picker
        pickImages.launch("image/*")
    }

    @SuppressLint("SetTextI18n")
    private fun uploadMultipleImages(imageUris: List<Uri>) {
        val multipartBuilder = MultipartBody.Builder().setType(MultipartBody.FORM)

        for ((index, uri) in imageUris.withIndex()) {
            try {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    val imageBytes = inputStream.readBytes()
                    val requestBody = imageBytes.toRequestBody("image/*".toMediaTypeOrNull())
                    val filename = "image_$index.jpg"
                    multipartBuilder.addFormDataPart("files", filename, requestBody)
                }
            } catch (e: IOException) {
                Log.e("UploadError", "Failed to process image URI: $uri. Error: ${e.message}", e)
                runOnUiThread {
                    Toast.makeText(this, "Error processing image: ${uri.lastPathSegment}. Upload cancelled.", Toast.LENGTH_LONG).show()
                    // Optionally, hide the loading UI immediately
                    progressBar.visibility = View.GONE
                    textViewStatus.text = "Failed to Generate Result" // Or some other error message
                    // Consider if you want to call finish() here or let the user see the error
                    // and then they manually go back. If you call finish(), they might miss the Toast.
                    // A delay before finish() or a specific error screen might be better.
                }
                return // Exit the upload function
            }
        }

        val requestBody = multipartBuilder.build()
        val request = Request.Builder()
            .url("https://firesquad-image-preference-backend.hf.space/upload-images")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@UploadImagesActivity, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                    finish()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@UploadImagesActivity, "Images uploaded successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@UploadImagesActivity, "Upload failed with code: ${response.code}", Toast.LENGTH_LONG).show()
                    }
                    finish()
                }
            }
        })
    }
}