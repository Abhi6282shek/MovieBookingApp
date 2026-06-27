package com.moviebooking.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.moviebooking.app.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Read SharedPreferences credentials
        val sharedPrefs = getSharedPreferences("CinePassPrefs", Context.MODE_PRIVATE)
        val savedEmail = sharedPrefs.getString("saved_email", null)
        val rememberMe = sharedPrefs.getBoolean("remember_me", false)

        if (rememberMe && savedEmail != null) {
            binding.etEmail.setText(savedEmail)
            binding.cbRememberMe.isChecked = true
        }

        binding.btnLogin.setOnClickListener {
            handleLogin()
        }

        binding.txtRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.txtForgotPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email address to reset password.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Password reset link sent to $email (Simulation)", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun handleLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = getString(R.string.err_invalid_email)
            binding.etEmail.requestFocus()
            return
        }

        if (password.isEmpty() || password.length < 6) {
            binding.etPassword.error = getString(R.string.err_password_short)
            binding.etPassword.requestFocus()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        FirebaseHelper.loginUser(email, password) { success, errorMessage ->
            binding.progressBar.visibility = View.GONE
            binding.btnLogin.isEnabled = true

            if (success) {
                val sharedPrefs = getSharedPreferences("CinePassPrefs", Context.MODE_PRIVATE)
                val editor = sharedPrefs.edit()
                if (binding.cbRememberMe.isChecked) {
                    editor.putString("saved_email", email)
                    editor.putBoolean("remember_me", true)
                } else {
                    editor.remove("saved_email")
                    editor.putBoolean("remember_me", false)
                }
                editor.apply()

                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, errorMessage ?: getString(R.string.err_login_failed), Toast.LENGTH_LONG).show()
            }
        }
    }
}
