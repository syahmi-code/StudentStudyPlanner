package com.example.studentstudyplanner

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AboutActivity : AppCompatActivity() {

    // Replace with actual GitHub URL in Step 11
    private val githubUrl = "https://github.com/syahmi-code/StudentStudyPlanner"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_about)

        // Prevent overlap with system bars
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Connect XML components
        val btnGithub = findViewById<Button>(R.id.btnGithub)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val tvGithubUrl = findViewById<TextView>(R.id.tvGithubUrl)

        // Display GitHub URL
        tvGithubUrl.text = if (githubUrl.isBlank()) {
            "Repository not available yet"
        } else {
            githubUrl
        }

        // Open GitHub repository
        btnGithub.setOnClickListener {
            openGithub()
        }

        // Make GitHub URL clickable
        tvGithubUrl.setOnClickListener {
            openGithub()
        }

        // Return to main page
        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun openGithub() {

        if (githubUrl.isBlank()) {

            Toast.makeText(
                this,
                "GitHub repository will be added soon.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(githubUrl)
            )

            startActivity(intent)

        } catch (e: ActivityNotFoundException) {

            Toast.makeText(
                this,
                "No browser available.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
