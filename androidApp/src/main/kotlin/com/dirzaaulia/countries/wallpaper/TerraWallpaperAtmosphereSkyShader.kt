package com.dirzaaulia.countries.wallpaper

internal object TerraWallpaperAtmosphereSkyShader {
    const val VERTEX_SHADER = """
        attribute vec2 a_Pos;
        varying vec2 v_Uv;
        void main() {
            v_Uv = a_Pos * 0.5 + 0.5;
            gl_Position = vec4(a_Pos, 0.0, 1.0);
        }
    """

    const val SKY_SECTION = """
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
                p = rot * p * 2.03;
                amp *= 0.5;
            }
            return v;
        }

        float starField(vec2 p) {
            vec2 st = p * 28.0;
            vec2 id = floor(st);
            vec2 gv = fract(st) - 0.5;
            float n = hash21(id * 31.7);
            vec2 offset = vec2(fract(n * 17.3) - 0.5, fract(n * 43.1) - 0.5) * 0.7;
            float twinkle = 0.55 + 0.45 * sin(u_Time * (1.2 + n * 2.2) + n * 6.283);
            return smoothstep(0.09, 0.015, length(gv - offset)) * step(0.86, n) * twinkle;
        }

        vec3 sculptedCumulus(vec2 ap, float aspect, vec2 sunPos, float densityLow, float densityHigh, float speed, float scale, vec3 litCol, vec3 shadeCol) {
            vec2 cUv = vec2(ap.x * scale + u_Time * speed, ap.y * scale * 1.15);
            float n = fbm(cUv + fbm(cUv * 0.65) * 0.45);
            float shape = smoothstep(densityLow, densityHigh, n);
            float nLit = fbm(cUv + normalize(sunPos - ap + vec2(0.001)) * 0.14);
            float litMask = clamp(0.45 + (n - nLit) * 2.8, 0.0, 1.0);
            float edgeGlow = smoothstep(0.0, 0.35, shape) * (1.0 - smoothstep(0.35, 0.88, shape));
            float sunProx = exp(-length(ap - sunPos) * 2.2);
            vec3 cCol = mix(shadeCol, litCol, litMask);
            cCol += vec3(1.0, 0.94, 0.80) * edgeGlow * (0.25 + sunProx * 0.75) * u_DayFactor;
            return cCol * shape;
        }

        vec3 sampleSky(vec2 uv, float aspect) {
            vec2 p = uv + u_Gyro * 0.045;
            vec2 ap = vec2(p.x * aspect, p.y);
            float isClear = step(u_WeatherType, 0.5);
            float isPartly = step(0.5, u_WeatherType) * step(u_WeatherType, 1.5);
            float isOvercast = step(1.5, u_WeatherType) * step(u_WeatherType, 2.5);
            float isFog = step(2.5, u_WeatherType) * step(u_WeatherType, 3.5);
            float isRain = step(3.5, u_WeatherType) * step(u_WeatherType, 4.5);
            float isStorm = step(4.5, u_WeatherType) * step(u_WeatherType, 5.5);
            float isSnow = step(5.5, u_WeatherType);

            float golden = exp(-pow((u_DayFactor - 0.38) * 5.2, 2.0));
            vec3 topCol = mix(vec3(0.015, 0.026, 0.068), vec3(0.055, 0.245, 0.595), u_DayFactor);
            vec3 botCol = mix(vec3(0.048, 0.095, 0.195), vec3(0.340, 0.620, 0.880), u_DayFactor);
            botCol = mix(botCol, vec3(0.86, 0.48, 0.30), golden * (0.62 - 0.45 * max(isOvercast, isStorm)));
            topCol = mix(topCol, vec3(0.18, 0.22, 0.44), golden * 0.45);

            topCol = mix(topCol, vec3(0.16, 0.21, 0.27), isOvercast * 0.72);
            botCol = mix(botCol, vec3(0.36, 0.42, 0.49), isOvercast * 0.65);
            topCol = mix(topCol, vec3(0.24, 0.29, 0.36), isFog * 0.68);
            botCol = mix(botCol, vec3(0.62, 0.68, 0.74), isFog * 0.72);
            topCol = mix(topCol, vec3(0.042, 0.072, 0.118), isRain * 0.82);
            botCol = mix(botCol, vec3(0.115, 0.175, 0.240), isRain * 0.76);
            topCol = mix(topCol, vec3(0.018, 0.028, 0.052), isStorm * 0.90);
            botCol = mix(botCol, vec3(0.062, 0.088, 0.135), isStorm * 0.85);
            topCol = mix(topCol, vec3(0.075, 0.125, 0.230), isSnow * 0.68);
            botCol = mix(botCol, vec3(0.290, 0.380, 0.520), isSnow * 0.65);

            vec3 col = mix(botCol, topCol, smoothstep(0.0, 0.95, p.y));
            vec2 sunPos = vec2((0.68 + 0.12 * sin(u_Time * 0.06)) * aspect, mix(0.62, 0.79, u_DayFactor)) + u_Gyro * 0.055;

            if ((isClear + isPartly) > 0.5 && u_DayFactor > 0.22) {
                float sd = length(ap - sunPos);
                float angle = atan(ap.y - sunPos.y, ap.x - sunPos.x);
                float rays = pow(0.5 + 0.5 * sin(angle * 10.0 + u_Time * 0.22), 3.0) * 0.55 + 0.45;
                float rayMask = exp(-sd * 1.9) * rays * (0.26 + 0.18 * isPartly);
                float disc = smoothstep(0.085, 0.028, sd) * (1.0 - isPartly * 0.28);
                vec3 sunCol = mix(vec3(1.0, 0.68, 0.38), vec3(1.0, 0.93, 0.76), u_DayFactor);
                col += sunCol * (disc * 1.15 + exp(-sd * 3.8) * 0.55 + rayMask) * smoothstep(0.20, 0.55, u_DayFactor);
            }

            if (isClear > 0.5 && u_DayFactor < 0.42) {
                float nightFade = 1.0 - smoothstep(0.12, 0.42, u_DayFactor);
                col += vec3(0.86, 0.93, 1.0) * starField(ap) * smoothstep(0.22, 0.75, p.y) * nightFade;
                vec2 moonPos = vec2(0.76 * aspect, 0.78) + u_Gyro * 0.04;
                float md = length(ap - moonPos);
                float moonDisc = smoothstep(0.058, 0.044, md);
                float cut = smoothstep(0.044, 0.056, length(ap - (moonPos + vec2(-0.022, 0.012))));
                col += vec3(0.92, 0.96, 1.0) * (moonDisc * cut * 0.95 + exp(-md * 5.0) * 0.28) * nightFade;
                float wave = sin(p.x * 4.5 + u_Time * 0.32 + fbm(vec2(p.x * 2.4, u_Time * 0.12)) * 2.9) * 0.09;
                float aurora = exp(-pow((p.y - 0.60 - wave) * 6.0, 2.0));
                float aurora2 = exp(-pow((p.y - 0.72 + wave * 0.7) * 8.0, 2.0));
                col += mix(vec3(0.08, 0.90, 0.65), vec3(0.45, 0.35, 0.98), p.x) * (aurora * 0.42 + aurora2 * 0.22) * nightFade;
            }

            if (isPartly > 0.5) {
                vec3 lit = mix(vec3(0.32, 0.38, 0.52), vec3(0.99, 0.98, 0.96), u_DayFactor);
                vec3 shade = mix(vec3(0.10, 0.15, 0.26), vec3(0.44, 0.56, 0.72), u_DayFactor);
                float farMask = smoothstep(0.38, 0.74, fbm(vec2(ap.x * 1.9 + u_Time * 0.042, ap.y * 2.4)));
                vec3 farCloud = mix(shade * 0.92, lit, 0.68) * farMask;
                col = mix(col, farCloud, farMask * 0.62 * smoothstep(0.12, 0.72, p.y));
                vec3 nearCloud = sculptedCumulus(ap, aspect, sunPos, 0.39, 0.72, 0.085, 2.35, lit, shade);
                float nearAlpha = smoothstep(0.39, 0.72, fbm(vec2(ap.x * 2.35 + u_Time * 0.085, ap.y * 2.70) + fbm(vec2(ap.x * 2.35 + u_Time * 0.085, ap.y * 2.70) * 0.65) * 0.45));
                col = mix(col, nearCloud / max(nearAlpha, 0.08), clamp(nearAlpha * 0.92, 0.0, 0.92) * smoothstep(0.08, 0.68, p.y));
            } else if ((isOvercast + isRain + isStorm) > 0.5) {
                float speed = mix(0.055, 0.14, isStorm);
                float dark = mix(0.55, 0.16, max(isRain, isStorm));
                float n1 = fbm(vec2(ap.x * 2.0 + u_Time * speed, ap.y * 3.0));
                float n2 = fbm(vec2(ap.x * 3.6 + u_Time * speed * 1.35, ap.y * 4.2) + n1 * 0.55);
                float deck = smoothstep(0.24, 0.76, n1 * 0.58 + n2 * 0.52);
                vec3 cCol = mix(vec3(dark * 0.38, dark * 0.45, dark * 0.56), vec3(dark + 0.24, dark + 0.27, dark + 0.32), n2);
                col = mix(col, cCol, deck * smoothstep(0.02, 0.72, p.y) * 0.88);
            } else if (isFog > 0.5) {
                float f1 = fbm(vec2(ap.x * 1.4 + u_Time * 0.055, ap.y * 3.8));
                float f2 = fbm(vec2(ap.x * 2.5 - u_Time * 0.042, ap.y * 5.2));
                float bank = smoothstep(0.22, 0.78, f1 * 0.6 + f2 * 0.5) * (1.0 - smoothstep(0.18, 0.88, p.y));
                float upperMist = smoothstep(0.32, 0.82, f2) * 0.42;
                col = mix(col, vec3(0.76, 0.82, 0.87), clamp(bank * 0.78 + upperMist, 0.0, 0.82));
            }

            col += vec3(0.62, 0.78, 1.0) * u_Lightning * (0.42 + 0.58 * max(isStorm, isRain));
            return col;
        }
    """
}
