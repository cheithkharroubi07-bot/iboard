package com.iboard.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("iboard_prefs", MODE_PRIVATE)

        findViewById<Button>(R.id.btnActivate).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        findViewById<Button>(R.id.btnSelect).setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        val swSound = findViewById<SwitchCompat>(R.id.swSound)
        val swVib = findViewById<SwitchCompat>(R.id.swVibration)
        val seekSound = findViewById<SeekBar>(R.id.seekSound)
        val seekVib = findViewById<SeekBar>(R.id.seekVibration)

        swSound.isChecked = prefs.getBoolean("sound", true)
        swVib.isChecked = prefs.getBoolean("vibration", true)
        seekSound.progress = prefs.getInt("sound_vol", 65)
        seekVib.progress = prefs.getInt("vib_vol", 35)

        swSound.setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("sound", v).apply() }
        swVib.setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("vibration", v).apply() }
        seekSound.setOnSeekBarChangeListener(simpleSeek { prefs.edit().putInt("sound_vol", it).apply() })
        seekVib.setOnSeekBarChangeListener(simpleSeek { prefs.edit().putInt("vib_vol", it).apply() })

        findViewById<Button>(R.id.btnLangFr).setOnClickListener {
            prefs.edit().putString("lang", "fr").apply()
            Toast.makeText(this, "Keyboard language: French (AZERTY)", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnLangAr).setOnClickListener {
            prefs.edit().putString("lang", "ar").apply()
            Toast.makeText(this, "Keyboard language: Arabic", Toast.LENGTH_SHORT).show()
        }
    }

    private fun simpleSeek(onChange: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) = onChange(progress)
        override fun onStartTrackingTouch(sb: SeekBar?) {}
        override fun onStopTrackingTouch(sb: SeekBar?) {}
    }
}
