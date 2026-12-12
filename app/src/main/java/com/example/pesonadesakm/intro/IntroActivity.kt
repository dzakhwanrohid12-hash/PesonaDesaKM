package com.example.pesonadesakm.intro

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.pesonadesakm.R
import com.example.pesonadesakm.auth.LoginActivity
import com.example.pesonadesakm.databinding.ActivityIntroBinding

class IntroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIntroBinding
    private var openedFromHome = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        openedFromHome = intent.getBooleanExtra(EXTRA_OPENED_FROM_HOME, false)

        val fragments = listOf(
            IntroPage1Fragment(),
            IntroPage2Fragment(),
            IntroPage3Fragment()
        )

        val adapter = IntroPagerAdapter(this, fragments)
        binding.introViewPager.adapter = adapter

        // Animasi geser ringan: fade + scale, tanpa library tambahan.
        binding.introViewPager.setPageTransformer { page, position ->
            val absPos = kotlin.math.abs(position)
            page.alpha = 1f - (absPos * 0.3f)
            val scale = 0.92f + ((1f - absPos) * 0.08f)
            page.scaleY = scale
        }

        // Attach DotsIndicator AFTER adapter is set (pola P9)
        binding.dotIndicator.attachTo(binding.introViewPager)

        binding.introViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateControls(position)
            }
        })
        updateControls(0)

        binding.btnSkipIntro.setOnClickListener { finishIntro() }
        binding.btnNextIntro.setOnClickListener {
            val current = binding.introViewPager.currentItem
            if (current < fragments.lastIndex) {
                binding.introViewPager.currentItem = current + 1
            } else {
                finishIntro()
            }
        }
    }

    private fun updateControls(position: Int) {
        val isLastPage = position == PAGE_COUNT - 1
        binding.btnNextIntro.text = if (isLastPage) {
            getString(R.string.btn_explore_now)
        } else {
            getString(R.string.btn_next)
        }
        binding.btnSkipIntro.visibility = if (isLastPage) View.INVISIBLE else View.VISIBLE
    }

    private fun finishIntro() {
        if (openedFromHome) {
            // ASUMSI: dibuka dari ikon Info Home -> cukup kembali ke Home.
            finish()
        } else {
            // Dibuka dari Splash -> lanjut ke Login.
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    companion object {
        private const val PAGE_COUNT = 3
        private const val EXTRA_OPENED_FROM_HOME = "extra_opened_from_home"

        fun newIntent(context: Context, openedFromHome: Boolean = false): Intent {
            return Intent(context, IntroActivity::class.java).apply {
                putExtra(EXTRA_OPENED_FROM_HOME, openedFromHome)
            }
        }
    }
}
