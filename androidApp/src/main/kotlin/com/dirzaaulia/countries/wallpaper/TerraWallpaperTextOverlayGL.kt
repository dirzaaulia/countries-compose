package com.dirzaaulia.countries.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.opengl.GLES20
import android.opengl.GLUtils
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

internal class TerraWallpaperTextOverlayGL {
    private var program = 0
    private var textureId = 0
    private var quadBuffer: FloatBuffer? = null
    private var cachedKey = ""

    fun initGL() {
        program = buildProgram()
        quadBuffer =
            ByteBuffer
                .allocateDirect(16 * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
                .apply {
                    put(
                        floatArrayOf(
                            -1f,
                            -1f,
                            0f,
                            1f,
                            1f,
                            -1f,
                            1f,
                            1f,
                            -1f,
                            1f,
                            0f,
                            0f,
                            1f,
                            1f,
                            1f,
                            0f,
                        ),
                    )
                    position(0)
                }
        cachedKey = ""
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        textureId = ids[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
    }

    fun draw(
        config: TerraWallpaperConfig,
        viewportW: Int,
        viewportH: Int,
    ) {
        if (program == 0 || textureId == 0) return
        val buf = quadBuffer ?: return

        val utcOffset = TerraWallpaperPrefs.resolveUtcOffsetMinutes(config.city)
        val tempLabel = formatTemp(config.tempC, config.showDecimalTemp)
        val hourOverride = config.effectiveHourOverride
        val timeText = formatDisplayTime(utcOffset, hourOverride)
        val updatedText = formatUpdatedTime(config.lastWeatherFetchMillis, utcOffset)
        val wCode = config.effectiveWeatherCode
        val key =
            "${config.city.id}|$tempLabel|$wCode|$timeText|$updatedText|" +
                "${config.humidity}|${config.windSpeedKmh.roundToInt()}|${config.isDemoActive}|$viewportW|$viewportH"
        if (key != cachedKey) {
            cachedKey = key
            uploadOverlayTexture(config, tempLabel, wCode, timeText, updatedText, viewportW, viewportH)
        }

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glUseProgram(program)

        val aPos = GLES20.glGetAttribLocation(program, "a_Pos")
        val aUv = GLES20.glGetAttribLocation(program, "a_Uv")
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "u_Tex"), 0)

        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 16, buf)
        buf.position(2)
        GLES20.glEnableVertexAttribArray(aUv)
        GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, 16, buf)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aUv)
        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun uploadOverlayTexture(
        config: TerraWallpaperConfig,
        tempLabel: String,
        weatherCode: Int,
        timeText: String,
        updatedText: String,
        viewportW: Int,
        viewportH: Int,
    ) {
        val w = viewportW.coerceIn(360, 1440)
        val h = viewportH.coerceIn(640, 2880)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawTypography(canvas, config, tempLabel, weatherCode, timeText, updatedText, w.toFloat(), h.toFloat())
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        bitmap.recycle()
    }

    private fun drawTypography(
        canvas: Canvas,
        config: TerraWallpaperConfig,
        tempLabel: String,
        weatherCode: Int,
        timeText: String,
        updatedText: String,
        w: Float,
        h: Float,
    ) {
        val cx = w * 0.5f
        val topY = h * 0.145f
        val unit = w / 1080f

        val eyebrow = newPaint(27f * unit, Color.argb(225, 226, 232, 240), Typeface.DEFAULT_BOLD, 0.16f)
        val heroTemp = newPaint(184f * unit, Color.WHITE, Typeface.create("sans-serif-thin", Typeface.NORMAL), -0.04f)
        val condition = newPaint(39f * unit, Color.argb(242, 241, 245, 249), Typeface.create("sans-serif-medium", Typeface.NORMAL), 0.02f)
        val telemetry = newPaint(26f * unit, Color.argb(205, 203, 213, 225), Typeface.create("sans-serif", Typeface.NORMAL), 0.04f)
        val coords = newPaint(23f * unit, Color.argb(165, 203, 213, 225), Typeface.MONOSPACE, 0.08f)

        val modeTag = if (TerraWallpaperPrefs.isDevLabEnabled && config.isDemoActive) "DEMO PREVIEW" else "LIVE"
        val telemetryText =
            if (TerraWallpaperPrefs.isDevLabEnabled && config.isDemoActive) {
                "Simulated $timeText  ·  Dev Animation Lab"
            } else {
                "H ${config.humidity}%  ·  ${config.windSpeedKmh.roundToInt()} km/h  ·  Updated $updatedText"
            }

        canvas.drawText("${config.city.label.uppercase(Locale.US)}  ·  $modeTag", cx, topY, eyebrow)
        canvas.drawText(tempLabel, cx + 16f * unit, topY + 170f * unit, heroTemp)
        canvas.drawText("${weatherLabel(weatherCode)}  ·  $timeText", cx, topY + 230f * unit, condition)
        canvas.drawText(telemetryText, cx, topY + 276f * unit, telemetry)
        canvas.drawText(formatCoords(config.city.lat, config.city.lng), cx, topY + 318f * unit, coords)
    }

    private fun formatTemp(
        tempC: Double,
        showDecimal: Boolean,
    ): String =
        if (showDecimal) {
            String.format(Locale.US, "%.1f°", tempC)
        } else {
            "${tempC.roundToInt()}°"
        }

    private fun newPaint(
        textSizePx: Float,
        colorInt: Int,
        font: Typeface,
        spacing: Float,
    ): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = textSizePx
            color = colorInt
            typeface = font
            letterSpacing = spacing
            setShadowLayer(20f, 0f, 4f, Color.argb(150, 2, 6, 23))
        }

    private fun formatDisplayTime(
        utcOffsetMinutes: Int,
        hourOverride: Float?,
    ): String {
        if (hourOverride != null) {
            val h = hourOverride.toInt().coerceIn(0, 23)
            val m = ((hourOverride - h) * 60f).roundToInt().coerceIn(0, 59)
            return String.format(Locale.US, "%02d:%02d", h, m)
        }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.add(Calendar.MINUTE, utcOffsetMinutes)
        return String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    private fun formatUpdatedTime(
        fetchedAtMillis: Long,
        utcOffsetMinutes: Int,
    ): String {
        if (fetchedAtMillis <= 0L) return "--:--"
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = fetchedAtMillis
        cal.add(Calendar.MINUTE, utcOffsetMinutes)
        return String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    private fun formatCoords(
        lat: Double,
        lng: Double,
    ): String {
        val ns = if (lat >= 0) "N" else "S"
        val ew = if (lng >= 0) "E" else "W"
        return String.format(Locale.US, "%.2f° %s   %.2f° %s", abs(lat), ns, abs(lng), ew)
    }

    private fun weatherLabel(code: Int): String =
        when (code) {
            0 -> "Clear Sky"
            1 -> "Mainly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Mist & Fog"
            51, 53, 55, 56, 57 -> "Light Drizzle"
            61, 63, 80, 81 -> "Steady Rain"
            65, 66, 67, 82 -> "Heavy Rain"
            71, 73, 75, 77, 85, 86 -> "Snowfall"
            95, 96, 99 -> "Thunderstorm"
            else -> "Atmospheric"
        }

    private fun buildProgram(): Int {
        val vs =
            compile(
                GLES20.GL_VERTEX_SHADER,
                "attribute vec2 a_Pos; attribute vec2 a_Uv; varying vec2 v_Uv; " +
                    "void main(){ v_Uv = a_Uv; gl_Position = vec4(a_Pos, 0.0, 1.0); }",
            )
        val fs =
            compile(
                GLES20.GL_FRAGMENT_SHADER,
                "precision mediump float; varying vec2 v_Uv; uniform sampler2D u_Tex; " +
                    "void main(){ gl_FragColor = texture2D(u_Tex, v_Uv); }",
            )
        return GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
        }
    }

    private fun compile(
        type: Int,
        src: String,
    ): Int =
        GLES20.glCreateShader(type).also { id ->
            GLES20.glShaderSource(id, src)
            GLES20.glCompileShader(id)
        }
}
