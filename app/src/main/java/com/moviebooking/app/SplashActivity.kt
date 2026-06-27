package com.moviebooking.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import androidx.appcompat.app.AppCompatActivity
import com.moviebooking.app.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Define entrance animation tokens
        val fadeAnim = AlphaAnimation(0.0f, 1.0f).apply { duration = 1500 }
        val scaleAnim = ScaleAnimation(
            0.8f, 1.0f, 0.8f, 1.0f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        ).apply { duration = 1500 }

        val animSet = AnimationSet(true).apply {
            addAnimation(fadeAnim)
            addAnimation(scaleAnim)
        }

        binding.imgLogo.startAnimation(animSet)
        binding.txtAppName.startAnimation(animSet)

        // Route after timer delay
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = if (FirebaseHelper.getCurrentUserEmail() != null) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }
            startActivity(intent)
            finish()
        }, 2500)
    }
}
