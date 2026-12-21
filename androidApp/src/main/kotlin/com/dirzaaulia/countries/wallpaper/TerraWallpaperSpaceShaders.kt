package com.dirzaaulia.countries.wallpaper

internal object TerraWallpaperSpaceShaders {
    const val NEBULA_VERTEX_SHADER = """
        attribute vec2 a_Pos;
        varying vec2 v_Uv;
        void main() {
            v_Uv = a_Pos * 0.5 + 0.5;
            gl_Position = vec4(a_Pos, 0.0, 1.0);
        }
    """

    const val NEBULA_FRAGMENT_SHADER = """
        #ifdef GL_FRAGMENT_PRECISION_HIGH
        precision highp float;
        #else
        precision mediump float;
        #endif

        varying vec2 v_Uv;
        uniform float u_Time;
        uniform vec2 u_Resolution;
        uniform vec2 u_Parallax;
        uniform float u_Zoom;

        float hash21(vec2 p) {
            p = fract(p * vec2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        float noise(vec2 p) {
            vec2 i = floor(p);
            vec2 f = fract(p);
            f = f * f * (3.0 - 2.0 * f);
            float a = hash21(i);
            float b = hash21(i + vec2(1.0, 0.0));
            float c = hash21(i + vec2(0.0, 1.0));
            float d = hash21(i + vec2(1.0, 1.0));
            return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
        }

        float fbm(vec2 p) {
            float v = 0.0;
            float amp = 0.5;
            mat2 rot = mat2(0.80, -0.60, 0.60, 0.80);
            for (int i = 0; i < 3; i++) {
                v += amp * noise(p);
                p = rot * p * 2.05;
                amp *= 0.5;
            }
            return v;
        }

        void main() {
            float aspect = u_Resolution.x / max(u_Resolution.y, 1.0);
            vec2 p = (v_Uv - 0.5) * vec2(aspect, 1.0) / max(u_Zoom, 0.5);
            vec2 q = p + u_Parallax * 0.25;

            float t = u_Time * 0.025;
            float n1 = fbm(q * 2.2 + vec2(t, -t * 0.7));
            float n2 = fbm(q * 3.8 - vec2(t * 0.8, t * 0.4) + n1 * 0.75);

            vec3 base = vec3(0.008, 0.012, 0.028);
            vec3 nebulaBlue = vec3(0.032, 0.085, 0.210) * smoothstep(0.36, 0.85, n1);
            vec3 nebulaViolet = vec3(0.085, 0.035, 0.165) * smoothstep(0.45, 0.90, n2);

            float dist = length(p);
            float corona = exp(-dist * 3.2) * 0.42 + exp(-dist * 1.4) * 0.10;
            vec2 rimDir = normalize(vec2(-0.55, 0.62));
            float rimBias = smoothstep(-0.2, 0.9, dot(normalize(p + vec2(0.0001)), rimDir));
            vec3 coronaColor = mix(vec3(0.10, 0.34, 0.68), vec3(0.38, 0.62, 0.95), rimBias) * corona;

            vec3 col = base + (nebulaBlue + nebulaViolet) * 0.62 + coronaColor;
            gl_FragColor = vec4(col, 1.0);
        }
    """

    const val STAR_VERTEX_SHADER = """
        attribute vec2 a_StarPos;
        attribute vec4 a_StarMeta;
        uniform float u_Time;
        uniform vec2 u_Parallax;
        varying float v_Alpha;
        varying float v_Temp;
        void main() {
            float depth = a_StarMeta.z;
            vec2 shifted = a_StarPos + u_Parallax * depth;
            shifted = mod(shifted + 1.25, 2.5) - 1.25;
            gl_Position = vec4(shifted, 0.0, 1.0);
            float twinkle = 0.62 + 0.38 * sin(u_Time * (0.9 + depth * 0.9) + a_StarMeta.y);
            gl_PointSize = a_StarMeta.x * (0.85 + 0.30 * twinkle);
            v_Alpha = (0.35 + 0.65 * depth) * twinkle;
            v_Temp = a_StarMeta.w;
        }
    """

    const val STAR_FRAGMENT_SHADER = """
        precision mediump float;
        varying float v_Alpha;
        varying float v_Temp;
        void main() {
            float d = distance(gl_PointCoord, vec2(0.5));
            if (d > 0.5) discard;
            float core = 1.0 - smoothstep(0.02, 0.22, d);
            float halo = (1.0 - smoothstep(0.08, 0.50, d)) * 0.45;
            vec3 cool = vec3(0.72, 0.86, 1.0);
            vec3 neutral = vec3(0.98, 0.98, 1.0);
            vec3 warm = vec3(1.0, 0.89, 0.72);
            vec3 tint = v_Temp < 0.5
                ? mix(cool, neutral, v_Temp * 2.0)
                : mix(neutral, warm, (v_Temp - 0.5) * 2.0);
            gl_FragColor = vec4(tint, clamp((core + halo) * v_Alpha, 0.0, 1.0));
        }
    """

    const val METEOR_VERTEX_SHADER = """
        attribute vec2 a_Pos;
        attribute float a_Alpha;
        uniform vec2 u_Start;
        uniform vec2 u_Tail;
        varying float v_Alpha;
        void main() {
            vec2 pos = u_Start + u_Tail * a_Pos.x;
            gl_Position = vec4(pos, 0.0, 1.0);
            v_Alpha = a_Alpha;
        }
    """

    const val METEOR_FRAGMENT_SHADER = """
        precision mediump float;
        uniform float u_Fade;
        varying float v_Alpha;
        void main() {
            gl_FragColor = vec4(0.84, 0.94, 1.0, v_Alpha * u_Fade);
        }
    """
}
