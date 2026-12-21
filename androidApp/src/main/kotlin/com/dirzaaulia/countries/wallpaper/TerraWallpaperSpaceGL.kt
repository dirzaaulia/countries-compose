package com.dirzaaulia.countries.wallpaper

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

internal class TerraWallpaperSpaceGL {
    private var nebulaProgram = 0
    private var starProgram = 0
    private var meteorProgram = 0

    private var quadBuffer: FloatBuffer? = null
    private var starBuffer: FloatBuffer? = null
    private var meteorBuffer: FloatBuffer? = null

    private val starCount = 240

    fun initGL() {
        nebulaProgram =
            buildProgram(
                TerraWallpaperSpaceShaders.NEBULA_VERTEX_SHADER,
                TerraWallpaperSpaceShaders.NEBULA_FRAGMENT_SHADER,
            )
        starProgram =
            buildProgram(
                TerraWallpaperSpaceShaders.STAR_VERTEX_SHADER,
                TerraWallpaperSpaceShaders.STAR_FRAGMENT_SHADER,
            )
        meteorProgram =
            buildProgram(
                TerraWallpaperSpaceShaders.METEOR_VERTEX_SHADER,
                TerraWallpaperSpaceShaders.METEOR_FRAGMENT_SHADER,
            )

        quadBuffer = toFloatBuffer(floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f))
        starBuffer = toFloatBuffer(generateStarData())
        meteorBuffer = toFloatBuffer(floatArrayOf(0f, 0f, 1f, 1f, 0f, 0f))
    }

    fun drawBackground(
        elapsedSec: Float,
        parallaxX: Float,
        parallaxY: Float,
        zoom: Float,
        viewportW: Int,
        viewportH: Int,
    ) {
        if (nebulaProgram == 0 || starProgram == 0) return

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)

        drawNebula(elapsedSec, parallaxX, parallaxY, zoom, viewportW, viewportH)

        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        drawStars(elapsedSec, parallaxX, parallaxY)
        drawShootingStar(elapsedSec)
        GLES20.glDisable(GLES20.GL_BLEND)

        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun generateStarData(): FloatArray {
        val rng = Random(202607)
        val data = FloatArray(starCount * 6)
        for (i in 0 until starCount) {
            val depth =
                when {
                    i < 130 -> 0.25f + rng.nextFloat() * 0.25f
                    i < 205 -> 0.50f + rng.nextFloat() * 0.25f
                    else -> 0.78f + rng.nextFloat() * 0.22f
                }
            val size = (1.6f + depth * 3.8f) * (0.75f + rng.nextFloat() * 0.65f)
            val base = i * 6
            data[base] = rng.nextFloat() * 2.5f - 1.25f
            data[base + 1] = rng.nextFloat() * 2.5f - 1.25f
            data[base + 2] = size
            data[base + 3] = rng.nextFloat() * (2f * PI.toFloat())
            data[base + 4] = depth
            data[base + 5] = rng.nextFloat()
        }
        return data
    }

    private fun drawNebula(
        elapsedSec: Float,
        parallaxX: Float,
        parallaxY: Float,
        zoom: Float,
        viewportW: Int,
        viewportH: Int,
    ) {
        val buf = quadBuffer ?: return
        GLES20.glUseProgram(nebulaProgram)
        val aPos = GLES20.glGetAttribLocation(nebulaProgram, "a_Pos")
        GLES20.glUniform1f(GLES20.glGetUniformLocation(nebulaProgram, "u_Time"), elapsedSec)
        GLES20.glUniform2f(GLES20.glGetUniformLocation(nebulaProgram, "u_Resolution"), viewportW.toFloat(), viewportH.toFloat())
        GLES20.glUniform2f(GLES20.glGetUniformLocation(nebulaProgram, "u_Parallax"), parallaxX, parallaxY)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(nebulaProgram, "u_Zoom"), zoom)
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 8, buf)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(aPos)
    }

    private fun drawStars(
        elapsedSec: Float,
        parallaxX: Float,
        parallaxY: Float,
    ) {
        val buf = starBuffer ?: return
        GLES20.glUseProgram(starProgram)
        val aPos = GLES20.glGetAttribLocation(starProgram, "a_StarPos")
        val aMeta = GLES20.glGetAttribLocation(starProgram, "a_StarMeta")
        GLES20.glUniform1f(GLES20.glGetUniformLocation(starProgram, "u_Time"), elapsedSec)
        GLES20.glUniform2f(GLES20.glGetUniformLocation(starProgram, "u_Parallax"), parallaxX, parallaxY)
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 24, buf)
        buf.position(2)
        GLES20.glEnableVertexAttribArray(aMeta)
        GLES20.glVertexAttribPointer(aMeta, 4, GLES20.GL_FLOAT, false, 24, buf)
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, starCount)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aMeta)
    }

    private fun drawShootingStar(elapsedSec: Float) {
        val buf = meteorBuffer ?: return
        val cycle = 11.5f
        val local = elapsedSec % cycle
        if (local > 0.85f) return

        val progress = local / 0.85f
        val seed = (elapsedSec / cycle).toInt()
        val startX = -0.85f + ((seed * 37) % 100) / 100f * 0.9f
        val startY = 0.88f - ((seed * 53) % 100) / 100f * 0.35f
        val headX = startX + progress * 1.15f
        val headY = startY - progress * 0.56f
        val fade = sin(progress * PI).toFloat() * 0.72f

        GLES20.glUseProgram(meteorProgram)
        val aPos = GLES20.glGetAttribLocation(meteorProgram, "a_Pos")
        val aAlpha = GLES20.glGetAttribLocation(meteorProgram, "a_Alpha")
        GLES20.glUniform2f(GLES20.glGetUniformLocation(meteorProgram, "u_Start"), headX - 0.32f, headY + 0.16f)
        GLES20.glUniform2f(GLES20.glGetUniformLocation(meteorProgram, "u_Tail"), 0.32f, -0.16f)
        GLES20.glUniform1f(GLES20.glGetUniformLocation(meteorProgram, "u_Fade"), fade)
        GLES20.glLineWidth(2.4f)
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 12, buf)
        buf.position(2)
        GLES20.glEnableVertexAttribArray(aAlpha)
        GLES20.glVertexAttribPointer(aAlpha, 1, GLES20.GL_FLOAT, false, 12, buf)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, 2)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aAlpha)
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
        return GLES20.glCreateProgram().also { program ->
            GLES20.glAttachShader(program, vs)
            GLES20.glAttachShader(program, fs)
            GLES20.glLinkProgram(program)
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
