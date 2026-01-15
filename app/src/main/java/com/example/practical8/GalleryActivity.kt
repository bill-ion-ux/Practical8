package com.example.practical8 // Use your actual package name

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Size
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.IOException

class GalleryActivity : AppCompatActivity() {

    // Data class is the Kotlin equivalent of your inner Image class
    data class Image(val uri: Uri, val name: String, val dateTaken: String)

    // Companion object for static members and the Intent factory
    companion object {
        fun newIntent(context: Context) = Intent(context, GalleryActivity::class.java)
    }

    // Declare ImageView references at the class level if needed later,
    // or access them locally in loadThumbnails()
    private lateinit var ivThumb1: ImageView
    private lateinit var ivThumb2: ImageView
    private lateinit var ivThumb3: ImageView

    // Use Activity Result API for permission requests (modern replacement for onRequestPermissionsResult)
    private val requestReadImages =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // This callback is executed immediately when the user grants or denies permission
            if (granted) {
                loadThumbnails()
            } else {
                // Handle the permission denial case here
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery)

        // Initialize the ImageViews using findViewById
        ivThumb1 = findViewById(R.id.textview)
        ivThumb2 = findViewById(R.id.IVThumb1)
        ivThumb3 = findViewById(R.id.IVThumb2)

        // Handle Permission Check and Request
        // Determine the correct permission based on Android version
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES // Android 13+
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE // Android 12-
        }

        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            // Request permission using the Activity Result API launcher
            requestReadImages.launch(permission)
            return // Exit onCreate to wait for the user's response
        }

        // If permission is already granted, proceed immediately
        loadThumbnails()
    }

    // Function to load the thumbnails and set them to the ImageViews
    private fun loadThumbnails() {
        val imageList = getPhotos()

        // Ensure there are at least 3 images
        if (imageList.size >= 3) {

            // Define the target dimensions and the ImageView list
            val size = Size(640, 480)
            val imageViews = listOf(ivThumb1, ivThumb2, ivThumb3) // List of your pre-initialized ImageViews

            try {
                val resolver = applicationContext.contentResolver

                for (i in 0 until 3) {
                    val uri = imageList[i].uri
                    val imageView = imageViews[i]

                    // Determine which method to use based on the device's API Level
                    val thumbnail: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        // ✅ API 29 (Q) and newer: Use the modern, efficient loadThumbnail method
                        resolver.loadThumbnail(uri, size, null)
                    } else {
                        // ⚠️ API 24-28: Fallback to the deprecated but compatible getThumbnail method
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Thumbnails.getThumbnail(
                            resolver,
                            ContentUris.parseId(uri),
                            MediaStore.Images.Thumbnails.MINI_KIND, // Use MINI_KIND or MICRO_KIND
                            null
                        )
                    }

                    imageView.setImageBitmap(thumbnail)
                }
            } catch (e: IOException) {
                e.printStackTrace()
            } catch (e: IndexOutOfBoundsException) {
                // Handle the case where the list was modified concurrently or smaller than expected
                println("Not enough images found to display three thumbnails.")
            } catch (e: Exception) {
                // Catching general exceptions that might occur during thumbnail loading
                e.printStackTrace()
            }
        }
    }
    // Function to query the ContentResolver for a list of photos
    protected fun getPhotos(): List<Image> {
        val imageList = mutableListOf<Image>()

        // Determine the correct ContentUri based on Android version
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_TAKEN
        )
        val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} ASC"

        // Execute the query, using the 'use' block to ensure the Cursor is closed
        contentResolver.query(collection, projection, null, null, sortOrder)?.use { cursor ->

            // Get column indices
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dateTakenColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val name = cursor.getString(nameColumn)
                val dateTaken = cursor.getString(dateTakenColumn)

                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id
                )

                imageList.add(Image(contentUri, name, dateTaken))
            }
        }
        return imageList
    }

}