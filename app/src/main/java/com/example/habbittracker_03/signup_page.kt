package com.example.habbittracker_03

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView // ⬅️ For the "Log In" TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// File: signup_page.kt
class signup_page : AppCompatActivity() {

    private lateinit var userPrefsHelper: UserPrefsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup_page)

        userPrefsHelper = UserPrefsHelper(this)

        // Find views using the CORRECTED IDs:
        val etEmail = findViewById<EditText>(R.id.etSignUpEmail)
        val etPassword = findViewById<EditText>(R.id.etSignUpPassword)

        val btnSignUp = findViewById<Button>(R.id.btnLoginSignUp) // Main Sign Up button
        val btnGoogle = findViewById<Button>(R.id.btnGoogle)
        val btnBackToLogin = findViewById<Button>(R.id.btnBackToLogin)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin) // The clickable "Log In" text

        // Sign Up Logic
        btnSignUp.setOnClickListener {
            handleSignUp(etEmail.text.toString(), etPassword.text.toString())
        }

        // Navigate to Login Page
        tvGoToLogin.setOnClickListener {
            startActivity(Intent(this, login_page::class.java))
            finish()
        }

        btnGoogle.setOnClickListener {
            openGoogleWebsite()
        }

        // Back button to navigate to Login page (same appearance as Sign Up button)
        btnBackToLogin.setOnClickListener {
            startActivity(Intent(this, login_page::class.java))
            finish()
        }
    }

    private fun handleSignUp(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Please enter both email and password.", Toast.LENGTH_LONG).show()
            return
        }

        // Basic Email Validation
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_LONG).show()
            return
        }

        // Basic Password Length Validation
        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters long.", Toast.LENGTH_LONG).show()
            return
        }

        // Check if user already exists
        if (userPrefsHelper.getPasswordHash(email) != null) {
            Toast.makeText(this, "Account with this email already exists. Please Log In.", Toast.LENGTH_LONG).show()
            return
        }

        // Save User (Password saved directly for simplicity)
        userPrefsHelper.saveUser(email, password)

        Toast.makeText(this, "Account created successfully! Please log in.", Toast.LENGTH_LONG).show()

        // After successful sign-up, navigate to the Login page
        startActivity(Intent(this, login_page::class.java))
        finish()
    }

    private fun openGoogleWebsite() {
        val uri = Uri.parse("https://www.google.com")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        startActivity(intent)
    }
}