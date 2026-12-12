package com.example.retrocontroller

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private data class PadBtn(
        val label: String,
        val keyCode: Int,
        val xRatio: Float,
        val yRatio: Float,
        val widthPx: Int = 170,
        val heightPx: Int = 135
    )

    private val writerExecutor = Executors.newSingleThreadExecutor()
    private lateinit var padCanvas: FrameLayout
    private lateinit var statusText: TextView
    private var currentConsole = "SNES"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF121212.toInt())
        }

        statusText = TextView(this).apply {
            text = "Console: SNES | Multi-touch ready (add TV IP & Protocol v2 socket)"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            setPadding(24, 16, 24, 8)
        }
        root.addView(statusText)

        val consoles = listOf("NES", "SNES", "GBA", "GENESIS", "PS1", "N64", "PSP")
        val switcherScroll = HorizontalScrollView(this)
        val switcherRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 4, 16, 8)
        }
        for (name in consoles) {
            switcherRow.addView(Button(this).apply {
                text = name
                setOnClickListener {
                    currentConsole = name
                    renderControls()
                }
            })
        }
        switcherScroll.addView(switcherRow)
        root.addView(switcherScroll)

        padCanvas = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(padCanvas)

        setContentView(root)
        padCanvas.post { renderControls() }
    }

    private fun buttonsForConsole(console: String): List<PadBtn> {
        val dpad = listOf(
            PadBtn("▲", KeyEvent.KEYCODE_DPAD_UP, 0.16f, 0.28f, 140, 120),
            PadBtn("▼", KeyEvent.KEYCODE_DPAD_DOWN, 0.16f, 0.68f, 140, 120),
            PadBtn("◀", KeyEvent.KEYCODE_DPAD_LEFT, 0.08f, 0.48f, 140, 120),
            PadBtn("▶", KeyEvent.KEYCODE_DPAD_RIGHT, 0.24f, 0.48f, 140, 120)
        )
        val meta = listOf(
            PadBtn("SEL", KeyEvent.KEYCODE_BUTTON_SELECT, 0.43f, 0.78f, 150, 95),
            PadBtn("STA", KeyEvent.KEYCODE_BUTTON_START, 0.57f, 0.78f, 150, 95)
        )
        val shoulders = listOf(
            PadBtn("L1", KeyEvent.KEYCODE_BUTTON_L1, 0.12f, 0.08f, 160, 100),
            PadBtn("R1", KeyEvent.KEYCODE_BUTTON_R1, 0.88f, 0.08f, 160, 100)
        )
        val face4 = listOf(
            PadBtn("Y", KeyEvent.KEYCODE_BUTTON_Y, 0.74f, 0.48f, 160, 140),
            PadBtn("X", KeyEvent.KEYCODE_BUTTON_X, 0.82f, 0.26f, 160, 140),
            PadBtn("B", KeyEvent.KEYCODE_BUTTON_B, 0.82f, 0.70f, 160, 140),
            PadBtn("A", KeyEvent.KEYCODE_BUTTON_A, 0.90f, 0.48f, 160, 140)
        )

        return when (console) {
            "NES" -> dpad + meta + listOf(
                PadBtn("B", KeyEvent.KEYCODE_BUTTON_B, 0.78f, 0.48f, 175, 155),
                PadBtn("A", KeyEvent.KEYCODE_BUTTON_A, 0.89f, 0.48f, 175, 155)
            )
            "GBA" -> dpad + meta + shoulders + listOf(
                PadBtn("B", KeyEvent.KEYCODE_BUTTON_B, 0.78f, 0.48f, 175, 155),
                PadBtn("A", KeyEvent.KEYCODE_BUTTON_A, 0.89f, 0.48f, 175, 155)
            )
            "GENESIS" -> dpad + meta + listOf(
                PadBtn("A", KeyEvent.KEYCODE_BUTTON_A, 0.74f, 0.65f, 145, 125),
                PadBtn("B", KeyEvent.KEYCODE_BUTTON_B, 0.82f, 0.65f, 145, 125),
                PadBtn("C", KeyEvent.KEYCODE_BUTTON_C, 0.90f, 0.65f, 145, 125),
                PadBtn("X", KeyEvent.KEYCODE_BUTTON_X, 0.74f, 0.38f, 145, 125),
                PadBtn("Y", KeyEvent.KEYCODE_BUTTON_Y, 0.82f, 0.38f, 145, 125),
                PadBtn("Z", KeyEvent.KEYCODE_BUTTON_Z, 0.90f, 0.38f, 145, 125)
            )
            "PS1" -> dpad + meta + shoulders + face4 + listOf(
                PadBtn("L2", KeyEvent.KEYCODE_BUTTON_L2, 0.25f, 0.08f, 150, 100),
                PadBtn("R2", KeyEvent.KEYCODE_BUTTON_R2, 0.75f, 0.08f, 150, 100)
            )
            "N64" -> dpad + meta + shoulders + listOf(
                PadBtn("Z", KeyEvent.KEYCODE_BUTTON_L2, 0.38f, 0.08f, 150, 100),
                PadBtn("B", KeyEvent.KEYCODE_BUTTON_B, 0.77f, 0.62f, 165, 140),
                PadBtn("A", KeyEvent.KEYCODE_BUTTON_A, 0.88f, 0.48f, 165, 140),
                PadBtn("C▲", KeyEvent.KEYCODE_BUTTON_C, 0.67f, 0.28f, 130, 110),
                PadBtn("C▼", KeyEvent.KEYCODE_BUTTON_Z, 0.67f, 0.46f, 130, 110)
            )
            else -> dpad + meta + shoulders + face4
        }
    }

    private fun renderControls() {
        padCanvas.removeAllViews()
        val w = padCanvas.width.coerceAtLeast(1)
        val h = padCanvas.height.coerceAtLeast(1)

        for (btnSpec in buttonsForConsole(currentConsole)) {
            val btn = Button(this).apply {
                text = btnSpec.label
                textSize = 18f
                setOnTouchListener { _, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                            isPressed = true
                            sendKey(btnSpec.keyCode, isDown = true)
                            true
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                            isPressed = false
                            sendKey(btnSpec.keyCode, isDown = false)
                            true
                        }
                        else -> false
                    }
                }
            }
            val params = FrameLayout.LayoutParams(btnSpec.widthPx, btnSpec.heightPx).apply {
                leftMargin = (w * btnSpec.xRatio - btnSpec.widthPx / 2f).toInt().coerceAtLeast(0)
                topMargin = (h * btnSpec.yRatio - btnSpec.heightPx / 2f).toInt().coerceAtLeast(0)
            }
            padCanvas.addView(btn, params)
        }
        statusText.text = "Console: $currentConsole | Multi-touch active"
    }

    private fun sendKey(keyCode: Int, isDown: Boolean) {
        writerExecutor.execute {
            // Hook your persistent port 6466 Android TV Remote v2 TLS frame writer here
            val state = if (isDown) "DOWN" else "UP"
            runOnUiThread {
                statusText.text = "Console: $currentConsole | Key $keyCode -> $state"
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        writerExecutor.shutdown()
    }
}
