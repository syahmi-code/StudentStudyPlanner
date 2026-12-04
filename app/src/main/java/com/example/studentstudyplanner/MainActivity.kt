package com.example.studentstudyplanner

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

class MainActivity : AppCompatActivity() {

    private var deadlineCalendar: Calendar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Connect XML components
        val etTaskName = findViewById<EditText>(R.id.etTaskName)
        val spSubject = findViewById<Spinner>(R.id.spSubject)
        val btnDeadline = findViewById<Button>(R.id.btnDeadline)
        val etStudyHours = findViewById<EditText>(R.id.etStudyHours)
        val rgImportance = findViewById<RadioGroup>(R.id.rgImportance)
        val btnCalculate = findViewById<Button>(R.id.btnCalculate)
        val tvResult = findViewById<TextView>(R.id.tvResult)

// History button
        val btnHistory = findViewById<Button>(R.id.btnHistory)

        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

// About button
        val btnAbout = findViewById<Button>(R.id.btnAbout)

        btnAbout.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }



        // Subject dropdown
        val subjects = arrayOf(
            "Select Subject",
            "ICT602",
            "Programming",
            "Mathematics",
            "English",
            "Other"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            subjects
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spSubject.adapter = adapter

        // Retrieve latest saved result
        val preferences = getSharedPreferences(
            "StudyPlannerPrefs",
            MODE_PRIVATE
        )

        val savedResult = preferences.getString("last_result", null)

        if (savedResult != null) {
            tvResult.text = "Last Saved Study Plan:\n\n$savedResult"
        }

        // Date Picker
        btnDeadline.setOnClickListener {

            val today = Calendar.getInstance()

            val initialDate = deadlineCalendar ?: today

            val dialog = DatePickerDialog(
                this,
                { _, year, month, day ->

                    val selectedDate = Calendar.getInstance()

                    selectedDate.set(year, month, day)
                    selectedDate.set(
                        Calendar.HOUR_OF_DAY, 0
                    )
                    selectedDate.set(Calendar.MINUTE, 0)
                    selectedDate.set(Calendar.SECOND, 0)
                    selectedDate.set(Calendar.MILLISECOND, 0)

                    deadlineCalendar = selectedDate

                    btnDeadline.text = String.format(
                        Locale.getDefault(),
                        "%02d/%02d/%04d",
                        day,
                        month + 1,
                        year
                    )
                },
                initialDate.get(Calendar.YEAR),
                initialDate.get(Calendar.MONTH),
                initialDate.get(Calendar.DAY_OF_MONTH)
            )

            val minimumDate = Calendar.getInstance()
            minimumDate.set(Calendar.HOUR_OF_DAY, 0)
            minimumDate.set(Calendar.MINUTE, 0)
            minimumDate.set(Calendar.SECOND, 0)
            minimumDate.set(Calendar.MILLISECOND, 0)

            dialog.datePicker.minDate = minimumDate.timeInMillis

            dialog.show()
        }

        // Calculate Study Plan
        btnCalculate.setOnClickListener {

            val taskName = etTaskName.text.toString().trim()

            val subject = spSubject.selectedItem.toString()

            val hoursText = etStudyHours.text.toString().trim()

            // Validation 1: Task name
            if (taskName.isEmpty()) {
                etTaskName.error = "Please enter task name"
                etTaskName.requestFocus()
                return@setOnClickListener
            }

            // Validation 2: Subject
            if (spSubject.selectedItemPosition == 0) {
                Toast.makeText(
                    this,
                    "Please select a subject",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Validation 3: Deadline
            val deadline = deadlineCalendar

            if (deadline == null) {
                Toast.makeText(
                    this,
                    "Please select a deadline",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Validation 4: Study hours
            if (hoursText.isEmpty()) {
                etStudyHours.error = "Enter study hours"
                etStudyHours.requestFocus()
                return@setOnClickListener
            }

            val studyHours = hoursText.toDoubleOrNull()

            if (studyHours == null ||
                studyHours <= 0 ||
                studyHours > 24 ||
                studyHours.isNaN() ||
                studyHours.isInfinite()
            ) {
                etStudyHours.error =
                    "Enter hours between 0 and 24"
                etStudyHours.requestFocus()
                return@setOnClickListener
            }

            // Validation 5: Importance
            val selectedImportance = rgImportance.checkedRadioButtonId

            if (selectedImportance == -1) {
                Toast.makeText(
                    this,
                    "Please select task importance",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val importance = when (selectedImportance) {
                R.id.rbHigh -> "High"
                R.id.rbMedium -> "Medium"
                R.id.rbLow -> "Low"
                else -> ""
            }

            // Calculate remaining days
            fun getUtcDate(calendar: Calendar): Long {
                val utcCalendar = GregorianCalendar(
                    TimeZone.getTimeZone("UTC")
                )

                utcCalendar.clear()

                utcCalendar.set(
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                return utcCalendar.timeInMillis
            }

            val today = Calendar.getInstance()

            val todayMillis = getUtcDate(today)
            val deadlineMillis = getUtcDate(deadline)

            val daysRemaining = (
                    (deadlineMillis - todayMillis) /
                            (24 * 60 * 60 * 1000L)
                    ).toInt()

            // Priority calculation
            val priority = when {
                daysRemaining <= 1 -> "High"

                daysRemaining <= 3 &&
                        importance == "High" -> "High"

                daysRemaining <= 3 -> "Medium"

                importance == "Low" -> "Low"

                else -> "Medium"
            }

            // Suggested action
            val suggestion = when (priority) {
                "High" ->
                    "Start this task immediately. Focus on completing it first."

                "Medium" ->
                    "Create a focused study session and follow your schedule."

                else ->
                    "Add this task to your weekly study schedule."
            }

            // Create result
            val result = """
                Task: $taskName

                Subject: $subject

                Days Remaining: $daysRemaining days

                Estimated Study Hours: $studyHours hours

                Importance: $importance

                Recommended Priority: $priority

                Suggested Action:
                $suggestion
            """.trimIndent()

            // Display result
            tvResult.text = result

            // Save latest valid record
            preferences.edit()
                .putString("last_result", result)
                .apply()

            Toast.makeText(
                this,
                "Study plan calculated and saved!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
