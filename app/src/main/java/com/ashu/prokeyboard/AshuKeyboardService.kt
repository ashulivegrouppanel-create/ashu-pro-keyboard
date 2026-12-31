package com.ashu.prokeyboard

import android.content.Intent
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.Toast
import com.ashu.prokeyboard.data.KeyboardAssetsProvider
import com.ashu.prokeyboard.theme.RotatingThemeEngine

class AshuKeyboardService : InputMethodService() {

    private var currentThemeIndex = 0
    private var currentFontIndex = 0
    private var isCaps = false

    // Auto-typing & Panel controls
    private var isAutoTyping = false
    private var isLoopEnabled = true
    private val speedOptions = listOf(0L, 1L, 60L, 120L)
    private var speedIndex = 2 // Default 60ms
    private val handler = Handler(Looper.getMainLooper())
    private var autoTypeText = "ASHU PRO KEYBOARD AUTO TYPING 🔥\n"
    private var charIndex = 0

    private var playStopBtn: Button? = null
    private var speedBtn: Button? = null
    private var loopBtn: Button? = null
    private var fontBtn: Button? = null

    private val autoTypeRunnable = object : Runnable {
        override fun run() {
            if (!isAutoTyping) return
            val ic = currentInputConnection
            if (ic != null && autoTypeText.isNotEmpty()) {
                val ch = autoTypeText[charIndex].toString()
                ic.commitText(ch, 1)
                charIndex++
                if (charIndex >= autoTypeText.length) {
                    if (isLoopEnabled) {
                        charIndex = 0
                    } else {
                        stopAutoTyping()
                        return
                    }
                }
            }
            val delay = speedOptions[speedIndex]
            handler.postDelayed(this, if (delay <= 0L) 1L else delay)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (!isAutoTyping) startAutoTyping()
                return true
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (isAutoTyping) stopAutoTyping()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun startAutoTyping() {
        isAutoTyping = true
        playStopBtn?.text = "⏹ Stop"
        playStopBtn?.setTextColor(Color.RED)
        handler.post(autoTypeRunnable)
        Toast.makeText(this, "Auto-Typing START", Toast.LENGTH_SHORT).show()
    }

    private fun stopAutoTyping() {
        isAutoTyping = false
        playStopBtn?.text = "▶ Start"
        playStopBtn?.setTextColor(Color.parseColor("#00E676"))
        handler.removeCallbacks(autoTypeRunnable)
        Toast.makeText(this, "Auto-Typing STOP", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateInputView(): View {
        return buildKeyboardLayout()
    }

    private fun buildKeyboardLayout(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            setPadding(8, 12, 8, 20)
        }

        // Scrollable Top Control Panel (Toolbar)
        val scrollToolbar = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 0, 0, 10)
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        fun makePanelBtn(label: String, textColor: Int = Color.WHITE, onClick: (Button) -> Unit): Button {
            return Button(this).apply {
                text = label
                textSize = 11f
                setAllCaps(false)
                setBackgroundColor(Color.parseColor("#2E2E2E"))
                setTextColor(textColor)
                setPadding(18, 6, 18, 6)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(4, 0, 4, 0) }
                layoutParams = lp
                setOnClickListener { onClick(this) }
            }
        }

        // 1. Start / Stop Button
        playStopBtn = makePanelBtn(if (isAutoTyping) "⏹ Stop" else "▶ Start", Color.parseColor("#00E676")) {
            if (isAutoTyping) stopAutoTyping() else startAutoTyping()
        }
        topBar.addView(playStopBtn)

        // 2. Speed Button
        speedBtn = makePanelBtn("⚡ ${speedOptions[speedIndex]}ms", Color.YELLOW) { btn ->
            speedIndex = (speedIndex + 1) % speedOptions.size
            btn.text = "⚡ ${speedOptions[speedIndex]}ms"
        }
        topBar.addView(speedBtn)

        // 3. Loop Toggle Button
        loopBtn = makePanelBtn(if (isLoopEnabled) "🔁 Loop: ON" else "🔁 Loop: OFF", Color.CYAN) { btn ->
            isLoopEnabled = !isLoopEnabled
            btn.text = if (isLoopEnabled) "🔁 Loop: ON" else "🔁 Loop: OFF"
        }
        topBar.addView(loopBtn)

        // 4. Font Switch Button
        val fonts = KeyboardAssetsProvider.fontStyles
        fontBtn = makePanelBtn("🔤 ${fonts[currentFontIndex]}", Color.WHITE) { btn ->
            currentFontIndex = (currentFontIndex + 1) % fonts.size
            btn.text = "🔤 ${fonts[currentFontIndex]}"
            Toast.makeText(this, "Font: ${fonts[currentFontIndex]}", Toast.LENGTH_SHORT).show()
        }
        topBar.addView(fontBtn)

        // 5. Theme Switch Button
        topBar.addView(makePanelBtn("🎨 Theme", Color.MAGENTA) {
            currentThemeIndex = (currentThemeIndex + 1) % RotatingThemeEngine.allThemes.size
            val theme = RotatingThemeEngine.allThemes[currentThemeIndex]
            root.setBackgroundColor(theme.colors.first())
            Toast.makeText(this, "Theme: ${theme.name}", Toast.LENGTH_SHORT).show()
        })

        // 6. Quick Emoji Button
        topBar.addView(makePanelBtn("🔥", Color.WHITE) {
            currentInputConnection?.commitText("🔥", 1)
        })

        // 7. Settings Panel Button (Opens MainActivity)
        topBar.addView(makePanelBtn("⚙ Panel", Color.WHITE) {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        })

        scrollToolbar.addView(topBar)
        root.addView(scrollToolbar)

        val rows = listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
            listOf("123", "ASHU SINGH", "↵")
        )

        rows.forEach { rowKeys ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            rowKeys.forEach { key ->
                val btn = Button(this).apply {
                    text = if (isCaps && key.length == 1 && key[0].isLetter()) key.uppercase() else key
                    textSize = if (key == "ASHU SINGH") 12f else 14f
                    setAllCaps(false)
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.parseColor("#2B2B2B"))
                    setPadding(4, 16, 4, 16)

                    setOnClickListener {
                        when (key) {
                            "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                            "ASHU SINGH" -> currentInputConnection?.commitText(" ", 1)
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
                    "ASHU SINGH" -> 4f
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

    override fun onDestroy() {
        stopAutoTyping()
        super.onDestroy()
    }
}
