package com.example.drugdose

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class IntroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_intro)

        val introScreen = findViewById<android.view.View>(R.id.introScreen)

        Handler(Looper.getMainLooper()).postDelayed({

            introScreen.animate()
                .alpha(0f)
                .setDuration(700)
                .withEndAction {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                .start()

        }, 2000)
    }
}