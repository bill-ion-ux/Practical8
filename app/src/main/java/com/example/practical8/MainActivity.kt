package com.example.practical8

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

private const val USER_FILE_NAME = "user_file"


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)



        val btnViewGallery = findViewById<Button>(R.id.btnViewGallery)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        btnViewGallery.setOnClickListener {
            startActivity(GalleryActivity.newIntent(this))
        }
        btnSettings.setOnClickListener {
            startActivity(SettingsActivity.newIntent(this))
        }
        val context: Context = applicationContext
        val userFile: File = File(context.filesDir, USER_FILE_NAME)
        if (userFile.exists()) {
            val FCVCreateUser = supportFragmentManager.findFragmentById(R.id.FCVCreateUser)
            if (FCVCreateUser != null) {
                supportFragmentManager.beginTransaction()
                    .hide(FCVCreateUser)
                    .commit()
            }
        }
        val username:String = readUserName()
        val tvWelcome = findViewById<TextView>(R.id.TVWelcome)
        tvWelcome.text = "Welcome Mr $username"

    }

    protected fun readUserName(): String {
        return try {
            applicationContext
                .openFileInput(USER_FILE_NAME)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}

