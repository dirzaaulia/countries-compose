package com.dirzaaulia.countries.domain.globe

internal object GlobeRingShaders {
    const val RING_VERTEX_SHADER = """
        attribute vec4 a_Position;
        attribute vec2 a_TexCoord;
        uniform mat4 u_RingMVP;
        uniform float u_PlanetType;
        varying vec2 v_TexCoord;
        varying float v_PlanetType;
        void main() {
            v_TexCoord = a_TexCoord;
            v_PlanetType = u_PlanetType;

            vec3 pos = a_Position.xyz;
            float currentRadius = length(pos);
            if (currentRadius > 0.0) {
                float inner = 1.236;
                float outer = 2.269;

                if (u_PlanetType > 6.5 && u_PlanetType < 7.5) {
                    inner = 1.50;
                    outer = 2.05;
                } else if (u_PlanetType > 7.5 && u_PlanetType < 8.5) {
                    inner = 1.70;
                    outer = 2.55;
                }

                float targetRadius = mix(inner, outer, a_TexCoord.x);
                pos = normalize(pos) * targetRadius;
            }
            gl_Position = u_RingMVP * vec4(pos, 1.0);
        }
    """

    const val RING_FRAGMENT_SHADER = """
        precision mediump float;
        uniform vec3 u_RingSun;
        varying vec2 v_TexCoord;
        varying float v_PlanetType;

        float gap(float r, float mid, float w) {
            float d = abs(r - mid) / (w * 0.5);
            return clamp(d * d * d, 0.0, 1.0);
        }

        float ring(float r, float mid, float w) {
            float d = abs(r - mid) / (w * 0.5);
            return 1.0 - smoothstep(0.0, 1.0, d);
        }

        void main() {
            float r = v_TexCoord.x;
            float alpha = 0.0;
            vec3 ringColor = vec3(1.0);

            if (v_PlanetType > 6.5 && v_PlanetType < 7.5) {
                // Uranus procedural rings
                float eps = ring(r, 0.94, 0.02);
                float delta = ring(r, 0.76, 0.01);
                float gamma = ring(r, 0.72, 0.01);
                float eta = ring(r, 0.69, 0.01);
                float beta = ring(r, 0.54, 0.015);
                float alphaR = ring(r, 0.49, 0.015);
                float four = ring(r, 0.45, 0.01);
                float five = ring(r, 0.41, 0.01);
                float six = ring(r, 0.36, 0.01);

                alpha = eps * 0.8 + (delta + gamma + eta) * 0.4 + (beta + alphaR) * 0.5 + (four + five + six) * 0.3;
                ringColor = vec3(0.5, 0.7, 0.8);

                if (alpha < 0.01) discard;
            } else if (v_PlanetType > 7.5 && v_PlanetType < 8.5) {
                // Neptune procedural rings
                float adams = ring(r, 0.98, 0.03);
                float arago = ring(r, 0.73, 0.01);
                float lassell = ring(r, 0.63, 0.10);
                float leVerrier = ring(r, 0.54, 0.02);
                float galle = ring(r, 0.02, 0.04);

                alpha = adams * 0.6 + arago * 0.3 + lassell * 0.15 + leVerrier * 0.4 + galle * 0.2;
                ringColor = vec3(0.3, 0.4, 0.6);

                if (alpha < 0.01) discard;
            } else {
                // Saturn
                if (r < 0.281) {
                    float fade = smoothstep(0.0, 0.04, r);
                    float inner = 0.38 + sin(r * 60.0) * 0.06;
                    alpha = fade * inner;
                } else if (r < 0.657) {
                    float pos = (r - 0.281) / (0.657 - 0.281);
                    alpha = 0.70 + sin(pos * 3.14159) * 0.22;
                } else if (r < 0.729) {
                    float pos = (r - 0.657) / (0.729 - 0.657);
                    float edge = min(smoothstep(0.0, 0.18, pos), smoothstep(1.0, 0.82, pos));
                    alpha = edge * 0.12;
                } else if (r < 0.999) {
                    float pos = (r - 0.729) / (0.999 - 0.729);
                    float aBase = 0.62 - pos * 0.18;
                    float encke = gap(r, 0.946, 0.005);
                    float keeler = gap(r, 0.975, 0.002);
                    alpha = aBase * encke * keeler;
                } else {
                    alpha = smoothstep(1.0, 0.999, r) * 0.18;
                }

                if (alpha < 0.005) discard;

                vec3 cColor = vec3(0.72, 0.68, 0.60);
                vec3 bColor = vec3(0.95, 0.92, 0.85);
                vec3 aColor = vec3(0.88, 0.84, 0.76);

                if (r < 0.281) {
                    ringColor = cColor;
                } else if (r < 0.657) {
                    float t = (r - 0.281) / (0.657 - 0.281);
                    ringColor = mix(bColor * 0.85, bColor, smoothstep(0.0, 0.5, t));
                } else if (r < 0.729) {
                    ringColor = vec3(0.50, 0.48, 0.42);
                } else {
                    float t = (r - 0.729) / 0.270;
                    ringColor = mix(aColor, aColor * 0.78, t);
                }
            }

            float sunlit = mix(
                clamp(-u_RingSun.y * 2.0 + 0.55, 0.35, 1.0),
                clamp( u_RingSun.y * 2.0 + 0.55, 0.35, 1.0),
                clamp(u_RingSun.y + 0.5, 0.0, 1.0)
            );
            gl_FragColor = vec4(ringColor * sunlit, alpha);
        }
    """
}
