package com.dirzaaulia.countries.wallpaper

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

internal class TerraWallpaperParticlesGL {
    private var starProgram = 0
    private var weatherProgram = 0
    private var starBuffer: FloatBuffer? = null
    private var rainBuffer: FloatBuffer? = null
    private var snowBuffer: FloatBuffer? = null
    private var auroraBuffer: FloatBuffer? = null

    private val starCount = 180
    private val rainCount = 48
    private val snowCount = 52
    private val auroraSegments = 32

    fun initGL() {
        starProgram = buildProgram(TerraWallpaperShaders.STAR_VERTEX_SHADER, TerraWallpaperShaders.STAR_FRAGMENT_SHADER)
        weatherProgram = buildProgram(TerraWallpaperShaders.WEATHER_VERTEX_SHADER, TerraWallpaperShaders.WEATHER_FRAGMENT_SHADER)

        val rng = Random(2026)
        val starData = FloatArray(starCount * 4)
        for (i in 0 until starCount) {
            starData[i * 4] = rng.nextFloat() * 2.4f - 1.2f
            starData[i * 4 + 1] = rng.nextFloat() * 2.4f - 1.2f
            starData[i * 4 + 2] = 1.6f + rng.nextFloat() * 3.2f
            starData[i * 4 + 3] = rng.nextFloat() * (2f * PI.toFloat())
        }
        starBuffer = toFloatBuffer(starData)

        val rainData = FloatArray(rainCount * 6)
        for (i in 0 until rainCount) {
            val seedX = rng.nextFloat() * 2.2f - 1.1f
            val seedY = rng.nextFloat() * 2.0f - 1.0f
            val speed = 0.85f + rng.nextFloat() * 0.9f
            rainData[i * 6] = seedX
            rainData[i * 6 + 1] = seedY
            rainData[i * 6 + 2] = speed
            rainData[i * 6 + 3] = seedX - 0.018f
            rainData[i * 6 + 4] = seedY - 0.11f
            rainData[i * 6 + 5] = speed
        }
        rainBuffer = toFloatBuffer(rainData)

        val snowData = FloatArray(snowCount * 3)
        for (i in 0 until snowCount) {
            snowData[i * 3] = rng.nextFloat() * 2.0f - 1.0f
            snowData[i * 3 + 1] = rng.nextFloat() * 2.0f - 1.0f
            snowData[i * 3 + 2] = 0.16f + rng.nextFloat() * 0.25f
        }
        snowBuffer = toFloatBuffer(snowData)

        val auroraData = FloatArray((auroraSegments + 1) * 3)
        for (i in 0..auroraSegments) {
            val frac = i.toFloat() / auroraSegments
            auroraData[i * 3] = frac * 2.0f - 1.0f
            auroraData[i * 3 + 1] = 0.72f + sin(frac * PI).toFloat() * 0.10f
            auroraData[i * 3 + 2] = frac
        }
        auroraBuffer = toFloatBuffer(auroraData)
    }

    fun draw(
        elapsedSec: Float,
        parallaxX: Float,
        parallaxY: Float,
        planetRadiusPx: Float,
        viewportW: Int,
        viewportH: Int,
        weatherCode: Int,
        showWeatherFx: Boolean,
        isEarth: Boolean,
        isReykjavik: Boolean,
    ) {
        if (starProgram == 0 || weatherProgram == 0) return

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        drawStars(elapsedSec, parallaxX, parallaxY, planetRadiusPx, viewportW, viewportH)

        if (showWeatherFx) {
            val isThunder = weatherCode in listOf(95, 96, 99)
            val isRain = weatherCode in listOf(51, 53, 55, 61, 63, 65, 66, 67, 80, 81, 82) || isThunder
            val isSnow = weatherCode in listOf(71, 73, 75, 77, 85, 86)

            if (isEarth && (isReykjavik || weatherCode == 0)) {
                drawAurora(elapsedSec)
            }
            if (isRain) drawRain(elapsedSec, isThunder)
            if (isSnow) drawSnow(elapsedSec)
        }

        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun drawStars(
        elapsedSec: Float,
        parallaxX: Float,
        parallaxY: Float,
        planetRadiusPx: Float,
        viewportW: Int,
        viewportH: Int,
    ) {
        val buf = starBuffer ?: return
        GLES20.glUseProgram(starProgram)
        val aPos = GLES20.glGetAttribLocation(starProgram, "a_StarPos")
        val aMeta = GLES20.glGetAttribLocation(starProgram, "a_StarMeta")
        GLES20.glUniform1f(GLES20.glGetUniformLocation(starProgram, "u_Time"), elapsedSec)
        GLES20.glUniform2f(GLES20.glGetUniformLocation(starProgram, "u_Parallax"), parallaxX, parallaxY)
        GLES20.glUniform2f(GLES20.glGetUniformLocation(starProgram, "u_Resolution"), viewportW.toFloat(), viewportH.toFloat())
        GLES20.glUniform1f(GLES20.glGetUniformLocation(starProgram, "u_OccludeRadius"), planetRadiusPx * 1.03f)

        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 16, buf)
        buf.position(2)
        GLES20.glEnableVertexAttribArray(aMeta)
        GLES20.glVertexAttribPointer(aMeta, 2, GLES20.GL_FLOAT, false, 16, buf)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, starCount)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aMeta)
    }

    private fun drawRain(
        elapsedSec: Float,
        isThunder: Boolean,
    ) {
        val buf = rainBuffer ?: return
        GLES20.glUseProgram(weatherProgram)
        val aData = GLES20.glGetAttribLocation(weatherProgram, "a_Data")
        val flash = if (isThunder && (elapsedSec * 1.7f) % 4.0f > 3.85f) 0.55f else 0.0f
        GLES20.glUniform1f(GLES20.glGetUniformLocation(weatherProgram, "u_Time"), elapsedSec)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(weatherProgram, "u_Mode"), 0f)
        GLES20.glUniform4f(
            GLES20.glGetUniformLocation(weatherProgram, "u_Color"),
            0.49f + flash,
            0.83f + flash * 0.2f,
            0.99f,
            0.34f + flash * 0.5f,
        )
        GLES20.glLineWidth(2.0f)
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aData)
        GLES20.glVertexAttribPointer(aData, 3, GLES20.GL_FLOAT, false, 12, buf)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, rainCount * 2)
        GLES20.glDisableVertexAttribArray(aData)
    }

    private fun drawSnow(elapsedSec: Float) {
        val buf = snowBuffer ?: return
        GLES20.glUseProgram(weatherProgram)
        val aData = GLES20.glGetAttribLocation(weatherProgram, "a_Data")
        GLES20.glUniform1f(GLES20.glGetUniformLocation(weatherProgram, "u_Time"), elapsedSec)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(weatherProgram, "u_Mode"), 1f)
        GLES20.glUniform4f(GLES20.glGetUniformLocation(weatherProgram, "u_Color"), 0.94f, 0.97f, 1.0f, 0.62f)
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aData)
        GLES20.glVertexAttribPointer(aData, 3, GLES20.GL_FLOAT, false, 12, buf)
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, snowCount)
        GLES20.glDisableVertexAttribArray(aData)
    }

    private fun drawAurora(elapsedSec: Float) {
        val buf = auroraBuffer ?: return
        GLES20.glUseProgram(weatherProgram)
        val aData = GLES20.glGetAttribLocation(weatherProgram, "a_Data")
        GLES20.glUniform1f(GLES20.glGetUniformLocation(weatherProgram, "u_Time"), elapsedSec)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(weatherProgram, "u_Mode"), 2f)
        GLES20.glUniform4f(GLES20.glGetUniformLocation(weatherProgram, "u_Color"), 0.16f, 0.89f, 0.65f, 0.30f)
        GLES20.glLineWidth(8.0f)
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aData)
        GLES20.glVertexAttribPointer(aData, 3, GLES20.GL_FLOAT, false, 12, buf)
        GLES20.glDrawArrays(GLES20.GL_LINE_STRIP, 0, auroraSegments + 1)
        GLES20.glDisableVertexAttribArray(aData)
    }

    private fun toFloatBuffer(values: FloatArray): FloatBuffer =
        ByteBuffer
            .allocateDirect(values.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(values)
                position(0)
            }

    private fun buildProgram(
        vsSrc: String,
        fsSrc: String,
    ): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSrc)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        return program
    }

    private fun compileShader(
        type: Int,
        src: String,
    ): Int =
        GLES20.glCreateShader(type).also { id ->
            GLES20.glShaderSource(id, src)
            GLES20.glCompileShader(id)
        }
}
