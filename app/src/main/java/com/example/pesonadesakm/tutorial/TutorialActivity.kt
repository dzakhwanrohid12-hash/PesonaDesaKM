package com.example.pesonadesakm.tutorial

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pesonadesakm.auth.LoginActivity
import com.example.pesonadesakm.databinding.ActivityTutorialBinding
import com.example.pesonadesakm.util.Prefs

class TutorialActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragments = listOf(
            Tutorial1Fragment(),
            Tutorial2Fragment(),
            Tutorial3Fragment()
        )

        val adapter = TutorialFragmentAdapter(this, fragments)
        binding.tutorialViewPager.adapter = adapter

        // Attach DotsIndicator AFTER adapter is set
        binding.dotIndicator.attachTo(binding.tutorialViewPager)
    }

    override fun finish() {
        super.finish()
        // If we came from Splash and just finished tutorial, go to Login
        // Note: In a real app we might want to check the intent flags or have a specific extra
        // to know if we came from Splash vs Home, but checking if we're not logged in
        // and tutorial is seen is a good proxy for "just finished onboarding".
        val prefs = Prefs(this)
        if (!prefs.isLogin && prefs.tutorialSeen) {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}