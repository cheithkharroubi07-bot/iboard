package com.iboard.app

import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout

class IBoardService : InputMethodService() {

    private var isArabic = false
    private var isShifted = false

    private val frRows = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("a","z","e","r","t","y","u","i","o","p"),
        listOf("q","s","d","f","g","h","j","k","l","m"),
        listOf("SHIFT","w","x","c","v","b","n","'","DEL"),
        listOf("LANG","SPACE","ENTER")
    )

    private val arRows = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),
        listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"),
        listOf("ذ","ء","ؤ","ر","ى","ة","و","ز","ظ","د","DEL"),
        listOf("LANG","SPACE","ENTER")
    )

    override fun onCreateInputView(): View {
        val prefs = getSharedPreferences("iboard_prefs", MODE_PRIVATE)
        isArabic = prefs.getString("lang", "fr") == "ar"
        val root = layoutInflater.inflate(R.layout.keyboard_view, null) as LinearLayout
        buildKeys(root)
        return root
    }

    private fun buildKeys(container: LinearLayout) {
        container.removeAllViews()
        val rows = if (isArabic) arRows else frRows

        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 10 }
            }

            for (key in row) {
                val btn = Button(this).apply {
                    isAllCaps = false
                    textSize = 16f
                    val weight = when (key) {
                        "SPACE" -> 4f
                        "SHIFT", "DEL", "LANG", "ENTER" -> 1.6f
                        else -> 1f
                    }
                    layoutParams = LinearLayout.LayoutParams(0, 128, weight).apply {
                        marginEnd = 6
                    }
                    text = when (key) {
                        "SHIFT" -> if (isShifted) "⇧" else "↑"
                        "DEL" -> "⌫"
                        "LANG" -> if (isArabic) "FR" else "AR"
                        "SPACE" -> if (isArabic) "العربية" else "Français (FR)"
                        "ENTER" -> "↵"
                        else -> if (!isArabic && isShifted) key.uppercase() else key
                    }
                    setOnClickListener { handleKey(key, container) }
                }
                rowLayout.addView(btn)
            }
            container.addView(rowLayout)
        }
    }

    private fun handleKey(key: String, container: LinearLayout) {
        feedback()
        val ic = currentInputConnection ?: return
        when (key) {
            "DEL" -> ic.deleteSurroundingText(1, 0)
            "SPACE" -> ic.commitText(" ", 1)
            "ENTER" -> ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            "SHIFT" -> {
                isShifted = !isShifted
                buildKeys(container)
            }
            "LANG" -> {
                isArabic = !isArabic
                buildKeys(container)
            }
            else -> {
                val out = if (!isArabic && isShifted) key.uppercase() else key
                ic.commitText(out, 1)
                if (isShifted) {
                    isShifted = false
                    buildKeys(container)
                }
            }
        }
    }

    private fun feedback() {
        val prefs = getSharedPreferences("iboard_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("sound", true)) {
            val am = getSystemService(AUDIO_SERVICE) as AudioManager
            am.playSoundEffect(AudioManager.FX_KEY_CLICK)
        }
        if (prefs.getBoolean("vibration", true)) {
            val ms = (prefs.getInt("vib_vol", 35) * 0.4).toLong().coerceAtLeast(5L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                (getSystemService(VIBRATOR_SERVICE) as Vibrator).vibrate(ms)
            }
        }
    }
}
