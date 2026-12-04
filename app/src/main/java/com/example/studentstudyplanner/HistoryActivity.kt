
package com.example.studentstudyplanner

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_history)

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
        val tvHistory = findViewById<TextView>(R.id.tvHistory)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnShare = findViewById<Button>(R.id.btnShare)

        // Access SharedPreferences
        val preferences = getSharedPreferences(
            "StudyPlannerPrefs",
            MODE_PRIVATE
        )

        // Retrieve latest saved result
        val savedResult = preferences.getString(
            "last_result",
            null
        )

        // Display saved result
        if (savedResult != null) {
            tvHistory.text =
                "Last Saved Study Plan:\n\n$savedResult"
        } else {
            tvHistory.text =
                "No saved study plan yet."
        }

        // Share Study Plan
        btnShare.setOnClickListener {

            if (savedResult.isNullOrBlank()) {

                Toast.makeText(
                    this,
                    "No study plan available to share.",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                // Include all study plan information
                val shareText =
                    "STUDENT STUDY PLANNER\n\n" +
                            savedResult.trim()

                val shareIntent = Intent(Intent.ACTION_SEND)

                shareIntent.type = "text/plain"

                shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    shareText
                )

                startActivity(
                    Intent.createChooser(
                        shareIntent,
                        "Share Study Plan"
                    )
                )
            }
        }

        // Return to main page
        btnBack.setOnClickListener {
            finish()
        }
    }
}
