package com.dirzaaulia.countries.wallpaper

internal object TerraWallpaperShaders {
    const val STAR_VERTEX_SHADER = """
        attribute vec2 a_StarPos;
        attribute vec2 a_StarMeta;
        uniform float u_Time;
        uniform vec2 u_Parallax;
        uniform vec2 u_Resolution;
        uniform float u_OccludeRadius;
        varying float v_Alpha;
        void main() {
            vec2 shifted = a_StarPos + u_Parallax;
            vec2 px = shifted * (u_Resolution * 0.5);
            if (length(px) < u_OccludeRadius) {
                gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
                gl_PointSize = 0.0;
                v_Alpha = 0.0;
            } else {
                gl_Position = vec4(shifted, 0.0, 1.0);
                gl_PointSize = a_StarMeta.x;
                v_Alpha = 0.35 + 0.65 * (0.5 + 0.5 * sin(u_Time * 1.4 + a_StarMeta.y));
            }
        }
    """

    const val STAR_FRAGMENT_SHADER = """
        precision mediump float;
        varying float v_Alpha;
        void main() {
            float d = distance(gl_PointCoord, vec2(0.5));
            if (d > 0.5) discard;
            float soft = 1.0 - smoothstep(0.1, 0.5, d);
            gl_FragColor = vec4(0.88, 0.94, 1.0, v_Alpha * soft);
        }
    """

    const val WEATHER_VERTEX_SHADER = """
        attribute vec3 a_Data;
        uniform float u_Time;
        uniform float u_Mode;
        void main() {
            if (u_Mode < 0.5) {
                float y = mod(a_Data.y - u_Time * a_Data.z + 1.0, 2.0) - 1.0;
                gl_Position = vec4(a_Data.x, y, 0.0, 1.0);
                gl_PointSize = 1.0;
            } else if (u_Mode < 1.5) {
                float y = mod(a_Data.y - u_Time * a_Data.z + 1.0, 2.0) - 1.0;
                float sway = sin(u_Time * 1.2 + a_Data.x * 8.0) * 0.04;
                gl_Position = vec4(a_Data.x + sway, y, 0.0, 1.0);
                gl_PointSize = 5.0;
            } else {
                float wave = sin(u_Time * 0.7 + a_Data.z * 6.283) * 0.045;
                gl_Position = vec4(a_Data.x, a_Data.y + wave, 0.0, 1.0);
                gl_PointSize = 1.0;
            }
        }
    """

    const val WEATHER_FRAGMENT_SHADER = """
        precision mediump float;
        uniform vec4 u_Color;
        void main() {
            gl_FragColor = u_Color;
        }
    """
}
