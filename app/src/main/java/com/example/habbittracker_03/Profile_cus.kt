package com.example.habbittracker_03

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import java.text.SimpleDateFormat
import java.util.*

class Profile_cus : AppCompatActivity() {

    private lateinit var userPrefsHelper: UserPrefsHelper
    private lateinit var currentProfile: UserProfile
    private val currentUserEmail = "test@example.com" // 🚨 IMPORTANT: Replace with actual logged-in user email!

    // UI elements
    private lateinit var toolbar: Toolbar
    private lateinit var rgGender: RadioGroup
    private lateinit var rbMale: RadioButton
    private lateinit var rbFemale: RadioButton
    private lateinit var rbOther: RadioButton
    private lateinit var etBirthday: EditText
    private lateinit var etHeight: EditText
    private lateinit var etWeight: EditText
    private lateinit var etActivityLevel: EditText
    private lateinit var tvBMIResult: TextView
    private lateinit var btnSaveProfile: Button
    private lateinit var btnGoBack: Button // The identical styled back button
    private lateinit var ivProfilePicture: ImageView
    private lateinit var btnUploadPicture: Button

    private var selectedImageUri: Uri? = null
    private val calendar = Calendar.getInstance()

    // Activity Result Launcher for picking images
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                ivProfilePicture.setImageURI(uri)
                // Persist read permission for the URI (crucial for long-term access)
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_cus)

        // 1. Initialize Toolbar
        toolbar = findViewById(R.id.toolbarProfile)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.title = null

        userPrefsHelper = UserPrefsHelper(this)

        // 2. Initialize Views
        rgGender = findViewById(R.id.rgGender)
        rbMale = findViewById(R.id.rbMale)
        rbFemale = findViewById(R.id.rbFemale)
        rbOther = findViewById(R.id.rbOther)
        etBirthday = findViewById(R.id.etBirthday)
        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)
        etActivityLevel = findViewById(R.id.etActivityLevel)
        tvBMIResult = findViewById(R.id.tvBMIResult)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)
        btnGoBack = findViewById(R.id.btnGoBack) // Initialize the new button
        ivProfilePicture = findViewById(R.id.ivProfilePicture)
        btnUploadPicture = findViewById(R.id.btnUploadPicture)

        // 3. Load Data
        loadProfileData()

        // 4. Set Listeners
        btnSaveProfile.setOnClickListener {
            saveProfileData()
        }

        btnUploadPicture.setOnClickListener {
            openImagePicker()
        }

        // Date Picker Listener
        etBirthday.setOnClickListener {
            showDatePickerDialog()
        }

        // Back Button Listener
        btnGoBack.setOnClickListener {
            onBackPressed()
        }
    }

    private fun showDatePickerDialog() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, monthOfYear)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateInView()
        }

        val dialog = DatePickerDialog(
            this,
            dateSetListener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Prevent selection of future dates
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    private fun updateDateInView() {
        // Display format: 2023-10-19
        val displayFormat = "yyyy-MM-dd"
        val sdf = SimpleDateFormat(displayFormat, Locale.US)
        etBirthday.setText(sdf.format(calendar.time))
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            flags = (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        imagePickerLauncher.launch(intent)
    }

    private fun loadProfileData() {
        currentProfile = userPrefsHelper.getUserProfile(currentUserEmail)

        // Load Gender (Radio Buttons)
        when (currentProfile.gender) {
            rbMale.text.toString() -> rbMale.isChecked = true
            rbFemale.text.toString() -> rbFemale.isChecked = true
            rbOther.text.toString() -> rbOther.isChecked = true
            else -> rgGender.clearCheck()
        }

        // Load Birthday
        currentProfile.birthday?.let { storedDate ->
            try {
                // Storage format: YYYYMMDD
                val storageFormat = SimpleDateFormat("yyyyMMdd", Locale.US)
                val date = storageFormat.parse(storedDate)

                date?.let {
                    calendar.time = it
                    updateDateInView() // Update the EditText field
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Load numerical/text fields
        etHeight.setText(currentProfile.heightCm.takeIf { it > 0 }?.toString())
        etWeight.setText(currentProfile.weightKg.takeIf { it > 0 }?.toString())
        etActivityLevel.setText(currentProfile.activityLevel.takeIf { it != "Sedentary" })

        // Load Profile Picture
        currentProfile.profilePictureUri?.let { uriString ->
            try {
                val uri = Uri.parse(uriString)
                ivProfilePicture.setImageURI(uri)
                selectedImageUri = uri
            } catch (e: Exception) {
                // Image may have been deleted by the user outside the app
                e.printStackTrace()
            }
        }

        // Display BMI if available
        if (currentProfile.bmi > 0) {
            tvBMIResult.text = getString(R.string.bmi_result, currentProfile.bmi)
        }
    }

    private fun saveProfileData() {
        // 1. Get Gender
        val selectedId = rgGender.checkedRadioButtonId
        val gender = if (selectedId != -1) {
            findViewById<RadioButton>(selectedId).text.toString()
        } else {
            "Not set"
        }

        // 2. Get Birthday
        val birthday = if (etBirthday.text.isNotBlank()) {
            val storageFormat = SimpleDateFormat("yyyyMMdd", Locale.US)
            storageFormat.format(calendar.time)
        } else {
            null
        }

        val heightStr = etHeight.text.toString().trim()
        val weightStr = etWeight.text.toString().trim()
        val activityLevel = etActivityLevel.text.toString().trim()

        // Input Validation
        if (heightStr.isBlank() || weightStr.isBlank()) {
            Toast.makeText(this, "Height and Weight are required.", Toast.LENGTH_SHORT).show()
            return
        }

        val height = heightStr.toFloatOrNull()
        val weight = weightStr.toFloatOrNull()

        if (height == null || weight == null || height <= 0 || weight <= 0) {
            Toast.makeText(this, "Please enter valid numerical values for Height and Weight.", Toast.LENGTH_SHORT).show()
            return
        }

        // 3. Calculate BMI
        val bmiValue = calculateBMI(height, weight)

        // 4. Create and Save Profile
        val newProfile = currentProfile.copy(
            gender = gender,
            birthday = birthday,
            heightCm = height,
            weightKg = weight,
            activityLevel = activityLevel.ifBlank { "Sedentary" },
            bmi = bmiValue,
            profilePictureUri = selectedImageUri?.toString() ?: currentProfile.profilePictureUri
        )

        userPrefsHelper.saveUserProfile(newProfile)

        // 5. Update UI and Notify
        tvBMIResult.text = getString(R.string.bmi_result, bmiValue)
        Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
    }

    private fun calculateBMI(heightCm: Float, weightKg: Float): Float {
        if (heightCm <= 0 || weightKg <= 0) return 0f
        // BMI = weight (kg) / [height (m)]^2
        val heightM = heightCm / 100
        val bmi = weightKg / (heightM * heightM)
        return "%.2f".format(bmi).toFloat()
    }
}