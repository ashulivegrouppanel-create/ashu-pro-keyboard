package com.ashu.prokeyboard

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ashu.prokeyboard.data.KeyboardAssetsProvider
import com.ashu.prokeyboard.theme.RotatingThemeEngine

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#121212"))
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val title = TextView(this).apply {
            text = "ASHU Pro Keyboard"
            textSize = 26f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }
        container.addView(title)

        val info = TextView(this).apply {
            val themeCount = RotatingThemeEngine.allThemes.size
            val fontCount = KeyboardAssetsProvider.fontStyles.size
            val soundCount = KeyboardAssetsProvider.soundModes.size
            val gifCats = KeyboardAssetsProvider.gifDialogueCategories.size
            text = "Loaded:\n• $themeCount Rotating Themes\n• $fontCount Font Styles\n• $soundCount Sound Modes\n• $gifCats GIF & Dialogue Categories\n• Full Emojis, Stickers & Emoticons"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 48)
        }
        container.addView(info)

        val enableBtn = Button(this).apply {
            text = "1. Enable Keyboard in Settings"
            setBackgroundColor(Color.parseColor("#00E676"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }
        container.addView(enableBtn)

        val selectBtn = Button(this).apply {
            text = "2. Select ASHU Pro Keyboard"
            setBackgroundColor(Color.parseColor("#2979FF"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 24 }
        selectBtn.layoutParams = params
        container.addView(selectBtn)

        val testBtn = Button(this).apply {
            text = "Preview Rotating Themes"
            setBackgroundColor(Color.parseColor("#FF4081"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val randomTheme = RotatingThemeEngine.allThemes.random()
                Toast.makeText(this@MainActivity, "Active: ${randomTheme.name}", Toast.LENGTH_SHORT).show()
            }
        }
        testBtn.layoutParams = params
        container.addView(testBtn)

        scrollView.addView(container)
        setContentView(scrollView)
    }
}
