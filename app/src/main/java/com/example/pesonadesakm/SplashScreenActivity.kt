package com.example.pesonadesakm

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pesonadesakm.databinding.ActivitySplashScreenBinding
import com.example.pesonadesakm.intro.IntroActivity
import com.example.pesonadesakm.util.Prefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding
    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("LIFECYCLE", "SplashScreenActivity: onCreate")

        prefs = Prefs(this)

        lifecycleScope.launch {
            delay(2000)

            if (prefs.isLogin) {
                startActivity(Intent(this@SplashScreenActivity, BaseActivity::class.java))
            } else {
                startActivity(Intent(this@SplashScreenActivity, IntroActivity::class.java))
            }
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("LIFECYCLE", "SplashScreenActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("LIFECYCLE", "SplashScreenActivity: onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("LIFECYCLE", "SplashScreenActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("LIFECYCLE", "SplashScreenActivity: onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("LIFECYCLE", "SplashScreenActivity: onDestroy")
    }
}
