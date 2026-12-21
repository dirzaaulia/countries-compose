package com.dirzaaulia.countries.wallpaper

internal object TerraWallpaperAtmosphereShaders {
    const val VERTEX_SHADER = """
        attribute vec2 a_Pos;
        varying vec2 v_Uv;
        void main() {
            v_Uv = a_Pos * 0.5 + 0.5;
            gl_Position = vec4(a_Pos, 0.0, 1.0);
        }
    """

    const val FRAGMENT_SHADER = """
        #ifdef GL_FRAGMENT_PRECISION_HIGH
        precision highp float;
        #else
        precision mediump float;
        #endif

        varying vec2 v_Uv;
        uniform float u_Time;
        uniform vec2 u_Resolution;
        uniform vec2 u_Gyro;
        uniform float u_WeatherType;
        uniform float u_DayFactor;
        uniform float u_Lightning;

        float hash21(vec2 p) {
            p = fract(p * vec2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        vec3 hash31(float p) {
            vec3 p3 = fract(vec3(p) * vec3(0.1031, 0.11369, 0.13787));
            p3 += dot(p3, p3.yzx + 19.19);
            return fract((p3.xxy + p3.yzz) * p3.zyx);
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
            for (int i = 0; i < 4; i++) {
                v += amp * noise(p);
                p = rot * p * 2.02;
                amp *= 0.5;
            }
            return v;
        }

        vec2 dropLayer(vec2 uv, float t, float scale) {
            vec2 a = vec2(6.0, 1.0) * scale;
            vec2 grid = a * 2.0;
            vec2 st = uv * grid;
            st.y += t * 0.22 * scale;
            vec2 id = floor(st);
            vec2 gv = fract(st) - 0.5;
            float n = hash21(id * 17.3);
            float localT = t * 0.85 + n * 6.2831;
            float wiggle = sin(localT + sin(localT * 0.6)) * 0.32;
            float slide = smoothstep(0.0, 0.82, fract(localT * 0.17));
            float y = mix(0.42, -0.42, slide);
            vec2 dropPos = vec2(wiggle, y);
            vec2 d = (gv - dropPos) * vec2(1.0, 2.2);
            float mainDrop = smoothstep(0.28, 0.04, length(d));

            vec2 trailPos = vec2(gv.x - wiggle, (gv.y - y) * 0.38);
            float trailMask = smoothstep(-0.02, 0.16, gv.y - y) * smoothstep(0.46, 0.04, gv.y - y);
            float trail = smoothstep(0.11 * (1.0 - (gv.y - y) * 1.4), 0.015, abs(trailPos.x)) * trailMask;
            float micro = smoothstep(0.12, 0.02, length(vec2(gv.x - wiggle, fract(uv.y * grid.y * 5.0) - 0.5) * vec2(1.0, 1.3))) * trailMask * 0.55;
            float mask = max(mainDrop, max(trail * 0.35, micro));
            vec2 grad = d * mainDrop * 2.6 + vec2(trailPos.x, -0.1) * trail * 0.45;
            return vec2(grad * mask);
        }

        vec3 staticDrops(vec2 uv, float t) {
            uv *= 30.0;
            vec2 id = floor(uv);
            vec2 gv = fract(uv) - 0.5;
            vec3 n = hash31(id.x * 127.1 + id.y * 311.7);
            vec2 p = (n.xy - 0.5) * 0.72;
            vec2 d = gv - p;
            float dist = length(d);
            float cycle = fract(t * 0.08 + n.z);
            float fade = smoothstep(0.0, 0.12, cycle) * (1.0 - smoothstep(0.65, 1.0, cycle));
            float mask = smoothstep(0.24, 0.03, dist) * fade;
            return vec3(d * mask * 3.8, mask);
        }

        vec3 sampleSky(vec2 uv, float aspect) {
            vec2 p = uv + u_Gyro * 0.045;
            float isRain = step(1.5, u_WeatherType) * step(u_WeatherType, 3.5);
            float isSnow = step(3.5, u_WeatherType);

            vec3 nightTop = vec3(0.016, 0.028, 0.068);
            vec3 nightBot = vec3(0.055, 0.095, 0.185);
            vec3 dayTop = vec3(0.085, 0.275, 0.580);
            vec3 dayBot = vec3(0.320, 0.560, 0.800);
            vec3 top = mix(nightTop, dayTop, u_DayFactor);
            vec3 bot = mix(nightBot, dayBot, u_DayFactor);

            if (isRain > 0.5) {
                top = mix(top, vec3(0.045, 0.072, 0.115), 0.78);
                bot = mix(bot, vec3(0.110, 0.160, 0.220), 0.72);
            } else if (isSnow > 0.5) {
                top = mix(top, vec3(0.12, 0.18, 0.28), 0.55);
                bot = mix(bot, vec3(0.34, 0.43, 0.56), 0.58);
            }

            vec3 col = mix(bot, top, smoothstep(0.0, 0.95, p.y));

            vec2 cloudUv = vec2(p.x * aspect, p.y) * vec2(1.4, 2.2) + vec2(u_Time * 0.022, 0.0);
            float c1 = fbm(cloudUv);
            float c2 = fbm(cloudUv * 2.1 - vec2(u_Time * 0.014, 0.0) + c1 * 0.45);
            float clouds = smoothstep(0.34, 0.82, c1 * 0.65 + c2 * 0.45);
            vec3 cloudTint = mix(vec3(0.18, 0.24, 0.36), vec3(0.86, 0.91, 0.98), u_DayFactor * (1.0 - isRain * 0.68));
            float cloudAlpha = mix(0.28, 0.58, max(isRain, step(0.5, u_WeatherType)));
            col = mix(col, cloudTint, clouds * cloudAlpha * smoothstep(0.05, 0.85, p.y));

            if (u_WeatherType < 0.5 && u_DayFactor > 0.35) {
                vec2 sunPos = vec2(0.76 * aspect, 0.82) + u_Gyro * 0.06;
                float sd = length((p * vec2(aspect, 1.0)) - sunPos);
                col += vec3(1.0, 0.86, 0.64) * (exp(-sd * 3.8) * 0.45 + exp(-sd * 1.4) * 0.16) * u_DayFactor;
            }
            if (u_WeatherType < 0.5 && u_DayFactor <= 0.35) {
                float wave = sin(p.x * 4.2 + u_Time * 0.28 + fbm(vec2(p.x * 2.5, u_Time * 0.1)) * 2.8) * 0.08;
                float aurora = exp(-pow((p.y - 0.64 - wave) * 6.5, 2.0));
                col += mix(vec3(0.08, 0.82, 0.62), vec3(0.32, 0.45, 0.95), p.x) * aurora * 0.32 * (1.0 - u_DayFactor);
            }
            col += vec3(0.62, 0.78, 1.0) * u_Lightning * (0.45 + 0.55 * clouds);
            return col;
        }

        float snowBokeh(vec2 uv, float aspect, float t, float scale, float speed) {
            vec2 st = vec2(uv.x * aspect, uv.y) * scale;
            st.y += t * speed;
            st.x += sin(t * 0.6 + st.y * 0.45) * 0.35;
            vec2 id = floor(st);
            vec2 gv = fract(st) - 0.5;
            float n = hash21(id * 91.7);
            vec2 p = vec2(sin(n * 31.4) * 0.28, cos(n * 19.3) * 0.28);
            float r = 0.09 + 0.14 * fract(n * 13.7);
            return smoothstep(r, r * 0.25, length(gv - p)) * (0.35 + 0.65 * fract(n * 7.3));
        }

        void main() {
            float aspect = u_Resolution.x / max(u_Resolution.y, 1.0);
            vec2 uv = v_Uv;
            vec3 col = sampleSky(uv, aspect);

            if (u_WeatherType >= 1.5 && u_WeatherType < 3.5) {
                vec2 gUv = vec2(uv.x * aspect, uv.y);
                vec2 n1 = dropLayer(gUv, u_Time, 1.0);
                vec2 n2 = dropLayer(gUv + vec2(0.37, 0.19), u_Time * 0.82, 1.75);
                vec3 micro = staticDrops(gUv, u_Time);
                vec2 offset = (n1 * 0.055 + n2 * 0.036 + micro.xy * 0.028);
                vec3 refracted = sampleSky(uv + offset, aspect);
                float dropMask = clamp(length(n1) * 2.4 + length(n2) * 1.8 + micro.z * 0.9, 0.0, 1.0);
                float spec = pow(clamp(dot(normalize(vec3(offset * 18.0, 1.0)), normalize(vec3(-0.35, 0.65, 0.7))), 0.0, 1.0), 18.0);
                col = mix(col * 0.94, refracted * 1.12, dropMask);
                col += vec3(0.86, 0.93, 1.0) * spec * dropMask * (0.55 + u_Lightning * 0.8);
            } else if (u_WeatherType >= 3.5) {
                float s1 = snowBokeh(uv, aspect, u_Time, 7.0, 0.55);
                float s2 = snowBokeh(uv + vec2(0.23, 0.41), aspect, u_Time, 12.0, 0.36);
                float s3 = snowBokeh(uv + vec2(0.61, 0.17), aspect, u_Time, 19.0, 0.22);
                float snow = clamp(s1 * 0.55 + s2 * 0.45 + s3 * 0.35, 0.0, 1.0);
                col = mix(col, vec3(0.92, 0.96, 1.0), snow * 0.72);
                float frost = smoothstep(0.55, 1.0, length((uv - 0.5) * vec2(1.2, 1.0)));
                col = mix(col, vec3(0.75, 0.84, 0.96), frost * 0.18);
            }

            float vignette = smoothstep(1.25, 0.35, length((uv - 0.5) * vec2(1.1, 1.0)));
            col *= mix(0.76, 1.0, vignette);
            gl_FragColor = vec4(col, 1.0);
        }
    """
}
