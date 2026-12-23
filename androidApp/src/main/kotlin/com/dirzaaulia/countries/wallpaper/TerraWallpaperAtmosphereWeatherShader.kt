package com.dirzaaulia.countries.wallpaper

internal object TerraWallpaperAtmosphereWeatherShader {
    const val WEATHER_SECTION = """
        vec2 dropLayer(vec2 uv, float t, float scale) {
            vec2 grid = vec2(6.0, 1.0) * scale * 2.0;
            vec2 st = uv * grid;
            st.y += t * 0.28 * scale;
            vec2 id = floor(st);
            vec2 gv = fract(st) - 0.5;
            float n = hash21(id * 17.3);
            float localT = t * 0.92 + n * 6.2831;
            float wiggle = sin(localT + sin(localT * 0.65)) * 0.30;
            float slide = smoothstep(0.0, 0.80, fract(localT * 0.19));
            float y = mix(0.42, -0.42, slide);
            vec2 d = (gv - vec2(wiggle, y)) * vec2(1.0, 2.25);
            float mainDrop = smoothstep(0.30, 0.04, length(d));
            vec2 trailPos = vec2(gv.x - wiggle, (gv.y - y) * 0.38);
            float trailMask = smoothstep(-0.02, 0.14, gv.y - y) * smoothstep(0.46, 0.04, gv.y - y);
            float trail = smoothstep(0.11 * (1.0 - (gv.y - y) * 1.35), 0.015, abs(trailPos.x)) * trailMask;
            float micro = smoothstep(0.13, 0.02, length(vec2(gv.x - wiggle, fract(uv.y * grid.y * 5.0) - 0.5) * vec2(1.0, 1.3))) * trailMask * 0.62;
            float mask = max(mainDrop, max(trail * 0.38, micro));
            vec2 grad = d * mainDrop * 3.0 + vec2(trailPos.x, -0.1) * trail * 0.48;
            return grad * mask;
        }

        vec3 staticDrops(vec2 uv, float t) {
            uv *= 28.0;
            vec2 id = floor(uv);
            vec2 gv = fract(uv) - 0.5;
            vec3 n = hash31(id.x * 127.1 + id.y * 311.7);
            vec2 d = gv - (n.xy - 0.5) * 0.72;
            float cycle = fract(t * 0.09 + n.z);
            float fade = smoothstep(0.0, 0.12, cycle) * (1.0 - smoothstep(0.65, 1.0, cycle));
            float mask = smoothstep(0.25, 0.03, length(d)) * fade;
            return vec3(d * mask * 4.2, mask);
        }

        float rainStreaks(vec2 uv, float aspect, float t, float speed, float density) {
            vec2 st = vec2(uv.x * aspect + uv.y * 0.18, uv.y) * vec2(density, 1.8);
            st.y += t * speed;
            vec2 id = floor(st);
            vec2 gv = fract(st) - 0.5;
            float n = hash21(id * 41.3);
            float line = smoothstep(0.09, 0.0, abs(gv.x - (n - 0.5) * 0.6));
            float tail = smoothstep(-0.48, 0.46, gv.y) * smoothstep(0.50, 0.32, gv.y);
            return line * tail * step(0.45, n);
        }

        float lightningBolt(vec2 uv, float aspect, float pulse) {
            if (pulse <= 0.02) return 0.0;
            float seed = floor(u_Time / 5.4);
            float originX = (0.28 + 0.44 * hash21(vec2(seed, 7.1))) * aspect;
            float apX = uv.x * aspect;
            float jig = (fbm(vec2(uv.y * 8.5, seed * 3.1)) - 0.5) * 0.22;
            float trunkX = originX + jig + (1.0 - uv.y) * 0.08 * (hash21(vec2(seed, 2.3)) - 0.5);
            float d = abs(apX - trunkX);
            float branch = abs(apX - (trunkX + (0.62 - uv.y) * 0.26));
            float bMask = smoothstep(0.64, 0.60, uv.y) * smoothstep(0.26, 0.48, uv.y);
            float core = exp(-d * 190.0) + exp(-d * 28.0) * 0.42;
            float fork = (exp(-branch * 180.0) + exp(-branch * 32.0) * 0.3) * bMask;
            float topMask = smoothstep(0.18, 0.88, uv.y);
            return (core + fork * 0.72) * topMask * pulse;
        }

        float snowBokeh(vec2 uv, float aspect, float t, float scale, float speed) {
            vec2 st = vec2(uv.x * aspect, uv.y) * scale;
            st.y += t * speed;
            st.x += sin(t * 0.65 + st.y * 0.48) * 0.38;
            vec2 id = floor(st);
            vec2 gv = fract(st) - 0.5;
            float n = hash21(id * 91.7);
            vec2 p = vec2(sin(n * 31.4) * 0.28, cos(n * 19.3) * 0.28);
            float r = 0.09 + 0.14 * fract(n * 13.7);
            return smoothstep(r, r * 0.22, length(gv - p)) * (0.40 + 0.60 * fract(n * 7.3));
        }

        void main() {
            float aspect = u_Resolution.x / max(u_Resolution.y, 1.0);
            vec2 uv = v_Uv;
            vec3 col = sampleSky(uv, aspect);

            if (u_WeatherType >= 3.5 && u_WeatherType < 5.5) {
                float sFar = rainStreaks(uv, aspect, u_Time, 1.8, 38.0);
                float sNear = rainStreaks(uv + vec2(0.17, 0.0), aspect, u_Time, 2.7, 22.0);
                float streakBoost = u_WeatherType >= 4.5 ? 0.52 : 0.32;
                col += vec3(0.68, 0.84, 0.98) * (sFar * 0.45 + sNear * 0.65) * streakBoost;

                if (u_WeatherType >= 4.5) {
                    col += vec3(0.84, 0.92, 1.0) * lightningBolt(uv, aspect, u_Lightning) * 1.45;
                }

                vec2 gUv = vec2(uv.x * aspect, uv.y);
                vec2 n1 = dropLayer(gUv, u_Time, 1.0);
                vec2 n2 = dropLayer(gUv + vec2(0.37, 0.19), u_Time * 0.84, 1.75);
                vec3 micro = staticDrops(gUv, u_Time);
                vec2 offset = n1 * 0.062 + n2 * 0.042 + micro.xy * 0.032;
                vec3 refracted = sampleSky(uv + offset, aspect);
                float dropMask = clamp(length(n1) * 2.8 + length(n2) * 2.1 + micro.z * 0.95, 0.0, 1.0);
                float spec = pow(clamp(dot(normalize(vec3(offset * 20.0, 1.0)), normalize(vec3(-0.35, 0.65, 0.7))), 0.0, 1.0), 16.0);
                col = mix(col * 0.92, refracted * 1.18, dropMask);
                col += vec3(0.90, 0.95, 1.0) * spec * dropMask * (0.68 + u_Lightning * 0.85);
            } else if (u_WeatherType >= 5.5) {
                float s1 = snowBokeh(uv, aspect, u_Time, 7.0, 0.60);
                float s2 = snowBokeh(uv + vec2(0.23, 0.41), aspect, u_Time, 12.0, 0.40);
                float s3 = snowBokeh(uv + vec2(0.61, 0.17), aspect, u_Time, 19.0, 0.24);
                float snow = clamp(s1 * 0.62 + s2 * 0.48 + s3 * 0.36, 0.0, 1.0);
                col = mix(col, vec3(0.95, 0.98, 1.0), snow * 0.82);
                float frost = smoothstep(0.50, 1.0, length((uv - 0.5) * vec2(1.2, 1.0)));
                col = mix(col, vec3(0.76, 0.86, 0.98), frost * 0.22);
            }

            float vignette = smoothstep(1.30, 0.34, length((uv - 0.5) * vec2(1.1, 1.0)));
            col *= mix(0.78, 1.0, vignette);
            gl_FragColor = vec4(col, 1.0);
        }
    """

    val FRAGMENT_SHADER: String = TerraWallpaperAtmosphereSkyShader.SKY_SECTION + WEATHER_SECTION
}
