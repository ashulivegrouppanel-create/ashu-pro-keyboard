package com.ashu.prokeyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import com.ashu.prokeyboard.theme.RotatingThemeEngine

class AshuKeyboardService : InputMethodService() {

    private var currentThemeIndex = 0
    private var isCaps = false

    override fun onCreateInputView(): View {
        return buildKeyboardLayout()
    }

    private fun buildKeyboardLayout(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            setPadding(8, 16, 8, 24)
        }

        // Top toolbar (Theme switch & quick emoji)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 12)
        }

        val themeBtn = Button(this).apply {
            text = "🎨 Theme"
            textSize = 12f
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.CYAN)
            setOnClickListener {
                currentThemeIndex = (currentThemeIndex + 1) % RotatingThemeEngine.allThemes.size
                val theme = RotatingThemeEngine.allThemes[currentThemeIndex]
                root.setBackgroundColor(theme.colors.first())
            }
        }
        topBar.addView(themeBtn)

        val emojiBtn = Button(this).apply {
            text = "😀🔥💯"
            textSize = 12f
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                currentInputConnection?.commitText("🔥", 1)
            }
        }
        topBar.addView(emojiBtn)
        root.addView(topBar)

        val rows = listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
            listOf("123", "SPACE", "↵")
        )

        rows.forEach { rowKeys ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            rowKeys.forEach { key ->
                val btn = Button(this).apply {
                    text = if (isCaps && key.length == 1 && key[0].isLetter()) key.uppercase() else key
                    textSize = 14f
                    setAllCaps(false)
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.parseColor("#2B2B2B"))
                    setPadding(4, 16, 4, 16)

                    setOnClickListener {
                        when (key) {
                            "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                            "SPACE" -> currentInputConnection?.commitText(" ", 1)
                            "↵" -> currentInputConnection?.commitText("\n", 1)
                            "⇧" -> isCaps = !isCaps
                            "123" -> currentInputConnection?.commitText("123", 1)
                            else -> {
                                val out = if (isCaps) key.uppercase() else key
                                currentInputConnection?.commitText(out, 1)
                            }
                        }
                    }
                }

                val weight = when (key) {
                    "SPACE" -> 4f
                    "⇧", "⌫", "123", "↵" -> 1.5f
                    else -> 1f
                }

                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight).apply {
                    setMargins(3, 4, 3, 4)
                }
                btn.layoutParams = lp
                rowLayout.addView(btn)
            }
            root.addView(rowLayout)
        }

        return root
    }
}
