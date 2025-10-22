package com.example.habbittracker_03



import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.time.LocalDate

class feeling_page : AppCompatActivity() {

    // Define the fixed list of moods
    private val moodOptions = mapOf(
        "Stressed 😩" to "Feeling pressured by exams, deadlines, or too much work.",
        "Motivated 💪" to "Feeling driven and ready to achieve goals.",
        "Anxious 😰" to "Feeling nervous or worried about performance or the future.",
        "Confident 😎" to "Feeling sure of your abilities and prepared for challenges.",
        "Overwhelmed 😵‍💫" to "Feeling like there’s too much to handle at once.",
        "Curious 🤔" to "Wanting to learn and explore new ideas.",
        "Discouraged 😞" to "Feeling like giving up after facing difficulties.",
        "Proud 🥰" to "Feeling happy about personal effort or success.",
        "Bored 😐" to "Feeling uninterested or disengaged during class or study.",
        "Relieved 😌" to "Feeling calm again after stress or exams are over."
    )

    // Variables
    private lateinit var prefsHelper: SharedPreferencesHelper
    private var selectedMood: String? = null // Holds the currently selected mood
    private var selectedButton: Button? = null // Holds the currently selected button for visual feedback

    // IMPORTANT: Replace this with your actual Home Page Activity class reference
    private val HomeNewActivity = Class.forName("com.example.habbittracker_03.HomeNewActivity")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feeling_page)

        prefsHelper = SharedPreferencesHelper(this)

        val startButton: Button = findViewById(R.id.startButton)
        val viewHistoryButton: Button = findViewById(R.id.viewHistoryButton)
        val moodContainer: LinearLayout = findViewById(R.id.moodButtonsContainer)

        // 1. Dynamically Create Mood Buttons
        createMoodButtons(moodContainer)

        // 2. Logic for "Start Your Day" (Navigate to Home Page)
        startButton.setOnClickListener {
            if (selectedMood != null) {
                // Mood is already saved upon clicking the mood button, now just navigate.
                Toast.makeText(this, "Starting your day with a $selectedMood mood!", Toast.LENGTH_LONG).show()

                // Navigate to the Home Page
                try {
                    val intent = Intent(this, HomeNewActivity)
                    startActivity(intent)
                    finish()
                } catch (e: Exception) {
                    // Handle case where HomeActivity is not yet created
                    Toast.makeText(this, "ERROR: Home page not found. Check HOME_ACTIVITY_CLASS.", Toast.LENGTH_LONG).show()
                }

            } else {
                Toast.makeText(this, "Please select your current mood first.", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Logic to navigate to the Mood History page
        viewHistoryButton.setOnClickListener {
            // IMPORTANT: Ensure you have a HistoryActivity.kt file!
            // The Intent needs the correct class name for your history screen.
            val intent = Intent(this, feeling_history::class.java)
            startActivity(intent)
        }
    }

    /**
     * Creates a button for each mood option and adds it to the container.
     */
    private fun createMoodButtons(container: LinearLayout) {
        for ((moodText, _) in moodOptions) {
            val moodButton = Button(this).apply {
                text = moodText
                // Set layout parameters for margin and width
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 10, 0, 10) // 10dp vertical margin
                }

                // Set default style
                setBackgroundColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                setTextColor(ContextCompat.getColor(context, android.R.color.white))
                setOnClickListener {
                    handleMoodSelection(this, moodText)
                }
            }
            container.addView(moodButton)
        }
    }

    /**
     * Handles the visual feedback and saving logic when a mood button is clicked.
     */
    private fun handleMoodSelection(button: Button, mood: String) {
        // 1. Reset the previously selected button's appearance
        selectedButton?.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray))

        // 2. Set the new button's appearance
        button.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))

        // 3. Update tracking variables
        selectedButton = button
        selectedMood = mood

        // 4. Save the mood immediately
        saveCurrentMood(mood)

        Toast.makeText(this, "Mood selected: $mood", Toast.LENGTH_SHORT).show()
    }

    /**
     * Saves the selected mood to SharedPreferences.
     */
    private fun saveCurrentMood(feeling: String) {
        val newMood = Mood(LocalDate.now(), feeling)
        val currentMoods = prefsHelper.getMoods()

        // Add the new mood to the list (no replacement, store all moods)
        currentMoods.add(0, newMood) // Add to the start (most recent)
        prefsHelper.saveMoods(currentMoods)
    }
}