package com.example.pesonadesakm.culture

import android.R
import android.content.Intent
import android.os.Bundle
import android.widget.SimpleAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.pesonadesakm.data.local.DummyData
import com.example.pesonadesakm.databinding.ActivityCultureBinding
import com.example.pesonadesakm.util.applyStatusBarPadding

class CultureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCultureBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCultureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.applyStatusBarPadding()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Siapkan data untuk SimpleAdapter
        val dataList = ArrayList<Map<String, String>>()
        for (item in DummyData.cultureDictionary) {
            val map = HashMap<String, String>()
            map["TITLE"] = item.first
            map["DESC"] = item.second
            dataList.add(map)
        }

        val adapter = SimpleAdapter(
            this,
            dataList,
            R.layout.simple_list_item_2,
            arrayOf("TITLE", "DESC"),
            intArrayOf(R.id.text1, R.id.text2)
        )
        binding.lvCulture.adapter = adapter

        binding.lvCulture.setOnItemClickListener { _, _, position, _ ->
            val dictItem = DummyData.cultureDictionary[position]
            val intent = Intent(this, WebViewActivity::class.java).apply {
                putExtra(WebViewActivity.EXTRA_TITLE, dictItem.first)
                // Menggunakan dummy Wikipedia karena artikel asli belum ada di server (Fase 1)
                putExtra(WebViewActivity.EXTRA_URL, "https://id.wikipedia.org/wiki/Kabupaten_Kampar")
            }
            startActivity(intent)
        }
    }
}