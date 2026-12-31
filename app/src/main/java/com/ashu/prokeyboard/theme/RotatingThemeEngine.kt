package com.ashu.prokeyboard.theme

import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Shader

enum class LightDirection {
    LEFT_TO_RIGHT,
    RIGHT_TO_LEFT,
    TOP_TO_BOTTOM,
    RADIAL_SPIN
}

data class RotatingTheme(
    val id: Int,
    val name: String,
    val colors: IntArray,
    val speedMultiplier: Float = 1.0f,
    val direction: LightDirection = LightDirection.RADIAL_SPIN
)

object RotatingThemeEngine {

    val allThemes: List<RotatingTheme> by lazy {
        val list = mutableListOf<RotatingTheme>()
        var id = 1

        val curated = listOf(
            "Neon Cyber" to intArrayOf(Color.CYAN, Color.MAGENTA, Color.YELLOW),
            "RGB Gamer" to intArrayOf(Color.RED, Color.GREEN, Color.BLUE, Color.RED),
            "Sunset Glow" to intArrayOf(Color.parseColor("#FF512F"), Color.parseColor("#DD2476")),
            "Ocean Pulse" to intArrayOf(Color.parseColor("#2193b0"), Color.parseColor("#6dd5ed")),
            "Royal Gold" to intArrayOf(Color.parseColor("#F7971E"), Color.parseColor("#FFD200"))
        )

        curated.forEach { (name, colors) ->
            list.add(RotatingTheme(id++, name, colors, 1.0f, LightDirection.RADIAL_SPIN))
        }

        val directions = LightDirection.values()
        for (i in 0 until 520) {
            val baseHue = (i * 7f) % 360f
            val c1 = Color.HSVToColor(floatArrayOf(baseHue, 0.95f, 1.0f))
            val c2 = Color.HSVToColor(floatArrayOf((baseHue + 60f) % 360f, 0.95f, 1.0f))
            val c3 = Color.HSVToColor(floatArrayOf((baseHue + 180f) % 360f, 0.95f, 1.0f))
            val speed = 0.5f + (i % 5) * 0.4f
            val dir = directions[i % directions.size]
            list.add(
                RotatingTheme(
                    id = id++,
                    name = "Ashu Spin #$i",
                    colors = intArrayOf(c1, c2, c3, c1),
                    speedMultiplier = speed,
                    direction = dir
                )
            )
        }
        list
    }

    fun createRotatingShader(
        width: Float,
        height: Float,
        theme: RotatingTheme,
        angleDegrees: Float
    ): Shader {
        val shader = LinearGradient(
            0f, 0f, width, height,
            theme.colors,
            null,
            Shader.TileMode.CLAMP
        )
        val matrix = Matrix()
        matrix.setRotate(angleDegrees * theme.speedMultiplier, width / 2f, height / 2f)
        shader.setLocalMatrix(matrix)
        return shader
    }
}
