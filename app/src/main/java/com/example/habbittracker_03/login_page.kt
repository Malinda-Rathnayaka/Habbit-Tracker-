package com.example.habbittracker_03

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText // ⬅️ Recommended to import this for clarity

class login_page : AppCompatActivity() {

    private lateinit var userPrefsHelper: UserPrefsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_page)

        userPrefsHelper = UserPrefsHelper(this)

        // The IDs now correctly map to the TextInputEditText views
        // We can safely cast them to EditText as TextInputEditText inherits from it
        val etEmail = findViewById<EditText>(R.id.etLoginEmail)
        val etPassword = findViewById<EditText>(R.id.etLoginPassword)

        val btnLogIn = findViewById<Button>(R.id.btnLogIn)
        val btnGoogle = findViewById<Button>(R.id.btnGoogle)
        val btnSignUp = findViewById<Button>(R.id.buttonSignUp)
        val rememberMeCheckbox = findViewById<CheckBox>(R.id.rememberMeCheckbox)

        btnGoogle.setOnClickListener {
            openGoogleWebsite()
        }

        // Log In Validation Logic
        btnLogIn.setOnClickListener {
            handleLogin(etEmail.text.toString(), etPassword.text.toString())
        }

        // Navigate to Sign Up page
        btnSignUp.setOnClickListener {
            startActivity(Intent(this, signup_page::class.java))
            finish()
        }
    }

    private fun handleLogin(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Please enter both email and password.", Toast.LENGTH_LONG).show()
            return
        }

        val storedPassword = userPrefsHelper.getPasswordHash(email)

        // 1. Check if the user (email) exists AND 2. Check if the passwords match
        if (storedPassword != null && storedPassword == password) {
            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()

            // Navigate to the main application page
            startActivity(Intent(this, feeling_page::class.java))
            finish()
        } else {
            // Show the error message for incorrect credentials
            Toast.makeText(this, "Error: Incorrect email or password.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openGoogleWebsite() {
        val uri = Uri.parse("https://www.google.com")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        startActivity(intent)
    }
}