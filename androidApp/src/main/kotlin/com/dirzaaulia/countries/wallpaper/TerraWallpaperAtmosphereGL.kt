package com.dirzaaulia.countries.wallpaper

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos

internal class TerraWallpaperAtmosphereGL {
    private var program = 0
    private var quadBuffer: FloatBuffer? = null

    fun initGL() {
        program =
            buildProgram(
                TerraWallpaperAtmosphereSkyShader.VERTEX_SHADER,
                TerraWallpaperAtmosphereWeatherShader.FRAGMENT_SHADER,
            )
        quadBuffer = toFloatBuffer(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
    }

    fun draw(
        elapsedSec: Float,
        viewportW: Int,
        viewportH: Int,
        gyroX: Float,
        gyroY: Float,
        weatherCode: Int,
        utcOffsetMinutes: Int,
        hourOverride: Float? = null,
    ) {
        if (program == 0) return
        val buf = quadBuffer ?: return

        val weatherType = mapWeatherType(weatherCode)
        val dayFactor = computeDayFactor(utcOffsetMinutes, hourOverride)
        val lightning = if (weatherType == 5f) computeLightningPulse(elapsedSec) else 0f

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glUseProgram(program)

        val aPos = GLES20.glGetAttribLocation(program, "a_Pos")
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "u_Time"), elapsedSec)
        GLES20.glUniform2f(GLES20.glGetUniformLocation(program, "u_Resolution"), viewportW.toFloat(), viewportH.toFloat())
        GLES20.glUniform2f(GLES20.glGetUniformLocation(program, "u_Gyro"), gyroY / 16f, -gyroX / 12f)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "u_WeatherType"), weatherType)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "u_DayFactor"), dayFactor)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "u_Lightning"), lightning)

        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 8, buf)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun mapWeatherType(weatherCode: Int): Float =
        when (weatherCode) {
            95, 96, 99 -> 5f
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> 4f
            71, 73, 75, 77, 85, 86 -> 6f
            45, 48 -> 3f
            3 -> 2f
            1, 2 -> 1f
            else -> 0f
        }

    private fun computeDayFactor(
        utcOffsetMinutes: Int,
        hourOverride: Float?,
    ): Float {
        val hour =
            hourOverride ?: run {
                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                cal.add(Calendar.MINUTE, utcOffsetMinutes)
                cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60f
            }
        val solar = -cos((hour / 24f) * 2f * PI).toFloat() * 0.5f + 0.5f
        return solar.coerceIn(0f, 1f)
    }

    private fun computeLightningPulse(elapsedSec: Float): Float {
        val t = elapsedSec % 5.4f
        val pulseA = if (t in 4.40f..4.56f) 1f - ((t - 4.40f) / 0.16f) else 0f
        val pulseB = if (t in 4.64f..4.82f) 0.72f * (1f - ((t - 4.64f) / 0.18f)) else 0f
        return maxOf(pulseA, pulseB).coerceIn(0f, 1f)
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
        return GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
        }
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
