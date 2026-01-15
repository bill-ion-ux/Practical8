package com.example.practical8 // Use your actual package name

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    // Define keys and constants in a Companion Object (Kotlin's replacement for 'public static final')
    companion object {
        const val PREFS_FILE = "AppPreferences"
        const val KEY_BG_COLOR = "BgColorCode"
        const val KEY_IMAGE_NUMBER = "ImageNumber"

        // Helper to create an Intent to start this Activity
        fun newIntent(context: Context) = Intent(context, SettingsActivity::class.java)
    }

    private lateinit var etBgColorCode: EditText
    private lateinit var etImageNumber: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings) // Set the layout file [cite: 49]

        // 1. Initialize views using findViewById (as per user request)
        etBgColorCode = findViewById(R.id.ETBgColorCode)
        etImageNumber = findViewById(R.id.ETImageNumber)
        val btnSubmitSettings = findViewById<Button>(R.id.BtnSubmitSettings)

        // Use getSharedPreferences() to access the file
        // Note: Java uses this.getPreferences(Context.MODE_PRIVATE) which defaults to the Activity name.
        // We use getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE) for clarity.
        val sharedPref = getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)

        // 2. Read existing data and display it in EditTexts
        val savedBgColor = sharedPref.getString(KEY_BG_COLOR, "") // Default is empty string
        val savedImageNumber = sharedPref.getInt(KEY_IMAGE_NUMBER, 3) // Default is 3

        etBgColorCode.setText(savedBgColor)
        etImageNumber.setText(savedImageNumber.toString()) // Convert Int to String for EditText

        // 3. Set up the click listener for the submit button
        btnSubmitSettings.setOnClickListener {
            handleSubmitSettings()
        }
    }

    // Kotlin method to handle the button click (replacing the Java XML onClick method)
    private fun handleSubmitSettings() {
        val sharedPref = getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)

        // 1. Get user input
        val bgColorCode = etBgColorCode.text.toString().trim() // Use trim() to remove whitespace

        // Safely parse the image number, defaulting to 3 if input is invalid or empty
        val imageNumber = etImageNumber.text.toString().toIntOrNull() ?: 3

        // 2. Write data to SharedPreferences using the Edit block
        sharedPref.edit().apply {
            putString(KEY_BG_COLOR, bgColorCode) // Save the color code
            putInt(KEY_IMAGE_NUMBER, imageNumber) // Save the number of images

            // Use apply() for asynchronous saving (recommended for UI threads)
            apply()
            // The original Java used commit(), which is synchronous.
            // apply() is generally preferred for performance unless immediate write success is critical.
        }

        // Optional: Finish the activity to return to the previous screen (MainActivity/GalleryActivity)
        // This is a common way to trigger an update in the calling activity's onResume()
        finish()
    }
}