package com.ngstudio.landrush.paperclash.io3d.gl

/** GLSL ES 3.00 sources for every pass. World units ≈ cells; the object sits at the origin. */
object Shaders {
    private const val HEAD = "#version 300 es\nprecision highp float;\nprecision highp int;\n"

    /** Hash, value noise, anti-aliased steps and lines, and the shared surface patterns. */
    private const val LIB = """
float hash(vec2 p) { p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float vnoise(vec2 p) {
    vec2 i = floor(p); vec2 f = fract(p); vec2 u = f * f * (3.0 - 2.0 * f);
    float a = hash(i); float b = hash(i + vec2(1.0, 0.0)); float c = hash(i + vec2(0.0, 1.0)); float d = hash(i + vec2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}
float aaStep(float e, float x) { float w = fwidth(x) * 0.75 + 1e-4; return smoothstep(e - w, e + w, x); }
float lineAt(float coord, float spacing, float halfW) {
    float f = coord / spacing;
    float d = abs(fract(f + 0.5) - 0.5) * spacing;
    float aa = fwidth(coord) * 0.8 + 1e-4;
    return 1.0 - smoothstep(halfW - aa, halfW + aa, d);
}
float pat(int id, vec2 p) {
    if (id == 1) return aaStep(0.5, fract((p.x + p.y) * 0.32));
    if (id == 2) { vec2 q = fract(p * 0.45) - 0.5; return 1.0 - aaStep(0.22, length(q)); }
    if (id == 3) { vec2 q = floor(p * 0.4); return mod(q.x + q.y, 2.0); }
    if (id == 4) { float z = p.y * 0.5 + abs(fract(p.x * 0.25) - 0.5) * 1.5; return aaStep(0.5, fract(z)); }
    if (id == 5) { vec2 q = fract(p * 0.33) - 0.5; return 1.0 - aaStep(0.17, abs(q.x) + abs(q.y)); }
    if (id == 6) { float z = p.y * 0.45 + sin(p.x * 0.9) * 0.35; return aaStep(0.5, fract(z)); }
    if (id == 7) {
        vec2 c = floor(p * 0.6); float h = hash(c); vec2 q = fract(p * 0.6) - 0.5;
        return h > 0.55 ? 1.0 - aaStep(0.17, max(abs(q.x), abs(q.y) * 1.6)) : 0.0;
    }
    if (id == 8) return 0.5 + 0.5 * sin((p.x - p.y) * 0.45);
    if (id == 9) return fract((p.x + p.y) * 0.06);
    if (id == 10) return max(lineAt(p.x, 2.0, 0.08), lineAt(p.y, 2.0, 0.08));
    if (id == 11) { float n = vnoise(p * 0.35) + 0.5 * vnoise(p * 0.8); return aaStep(0.85, n); }
    return 0.0;
}
vec3 holo(float t) { return 0.62 + 0.38 * cos(6.2831 * (t + vec3(0.0, 0.33, 0.67))); }
vec3 applyPattern(vec3 base, vec3 accent, int id, float m, float strength) {
    if (id == 8) return base * (0.84 + 0.34 * m) + vec3(0.14) * pow(m, 8.0);
    if (id == 9) return mix(base, holo(m), 0.55);
    return mix(base, accent, m * strength);
}
"""

    /** 3D value noise (materials: felt, clay, marble, rock, wood). */
    private const val NOISE3 = """
float hash3(vec3 p) { p = fract(p * 0.3183099 + vec3(0.71, 0.113, 0.419)); p *= 17.0; return fract(p.x * p.y * p.z * (p.x + p.y + p.z)); }
float noise3(vec3 x) {
    vec3 i = floor(x); vec3 f = fract(x); f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash3(i), hash3(i + vec3(1, 0, 0)), f.x), mix(hash3(i + vec3(0, 1, 0)), hash3(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(hash3(i + vec3(0, 0, 1)), hash3(i + vec3(1, 0, 1)), f.x), mix(hash3(i + vec3(0, 1, 1)), hash3(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}
float fbm3(vec3 x) { return noise3(x) * 0.6 + noise3(x * 2.03 + 7.1) * 0.3 + noise3(x * 4.1 + 3.3) * 0.1; }
"""

    // ------------------------------------------------------------------ sky

    /** Full-screen triangle; the sky gradient and its drifting decor. */
    const val SKY_VS = HEAD + """
out vec2 vUV;
void main() {
    vec2 p = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2));
    vUV = p;
    gl_Position = vec4(p * 2.0 - 1.0, 0.9999, 1.0);
}
"""

    const val SKY_FS = HEAD + LIB + """
in vec2 vUV;
uniform vec3 uTop;
uniform vec3 uBottom;
uniform vec3 uDecor;
uniform int uKind;
uniform float uTime;
uniform vec2 uScroll;
uniform float uAspect;
out vec4 frag;
float blob(vec2 q, float r) { return 1.0 - smoothstep(r * 0.75, r, length(q)); }
void main() {
    vec2 uv = vUV;
    vec3 c = mix(uBottom, uTop, smoothstep(0.0, 1.0, uv.y));
    // soft glow behind the object
    c += (uBottom - c) * 0.35 * (1.0 - smoothstep(0.0, 0.75, length((uv - vec2(0.5, 0.45)) * vec2(uAspect, 1.0))));
    vec2 p = vec2(uv.x * uAspect, uv.y) + uScroll;
    float a = 0.0;
    if (uKind == 0) {          // clouds
        vec2 q = p * vec2(1.6, 3.0) + vec2(uTime * 0.01, 0.0);
        float n = vnoise(q) * 0.6 + vnoise(q * 2.1) * 0.3 + vnoise(q * 4.3) * 0.1;
        a = smoothstep(0.58, 0.72, n) * 0.55;
    } else if (uKind == 1 || uKind == 4 || uKind == 6 || uKind == 10 || uKind == 11) {
        // bubbles rise (1, 4), snow falls (6), sparks and glints drift (10, 11)
        float dir = (uKind == 6) ? -1.0 : 1.0;
        for (int L = 0; L < 2; L++) {
            float s = L == 0 ? 6.0 : 11.0;
            vec2 q = p * s + vec2(0.0, -uTime * dir * (0.25 + 0.15 * float(L)));
            vec2 cell = floor(q);
            vec2 f = fract(q) - 0.5;
            float h = hash(cell + float(L) * 7.0);
            vec2 off = vec2(hash(cell + 3.1) - 0.5, hash(cell + 5.7) - 0.5) * 0.6;
            float r = (uKind == 6 || uKind >= 10) ? 0.06 + 0.05 * h : 0.1 + 0.12 * h;
            float b = h > 0.55 ? blob(f - off, r) : 0.0;
            if (uKind == 1 || uKind == 4) b *= 0.55 + 0.45 * smoothstep(r * 0.5, r * 0.9, length(f - off));
            if (uKind >= 10) b *= 0.5 + 0.5 * sin(uTime * 3.0 + h * 40.0);
            a = max(a, b * (L == 0 ? 0.55 : 0.35));
        }
    } else if (uKind == 2) {   // leaves
        vec2 q = p * 5.0 + vec2(uTime * 0.12, -uTime * 0.2);
        vec2 cell = floor(q);
        vec2 f = fract(q) - 0.5;
        float h = hash(cell);
        float ang = h * 6.28 + uTime;
        vec2 r = mat2(cos(ang), -sin(ang), sin(ang), cos(ang)) * f;
        a = h > 0.6 ? (1.0 - smoothstep(0.08, 0.1, length(r * vec2(1.0, 2.4)))) * 0.6 : 0.0;
    } else if (uKind == 3) {   // warm dust
        float n = vnoise(p * 2.5 + uTime * 0.03);
        a = smoothstep(0.6, 0.9, n) * 0.25;
    } else if (uKind == 5 || uKind == 9) {   // stars / nebula
        vec2 q = p * 18.0;
        vec2 cell = floor(q);
        float h = hash(cell);
        a = h > 0.93 ? blob(fract(q) - 0.5, 0.05 + 0.08 * fract(h * 13.0)) * (0.6 + 0.4 * sin(uTime * 2.0 + h * 50.0)) : 0.0;
        if (uKind == 9) {
            float n = vnoise(p * 1.4 + uTime * 0.01) * 0.7 + vnoise(p * 3.1) * 0.3;
            c = mix(c, uDecor * 0.8, smoothstep(0.45, 0.85, n) * 0.35);
        }
    } else if (uKind == 7) {   // sunbeams
        vec2 q = uv - vec2(0.85, 1.05);
        float ang = atan(q.y, q.x);
        a = smoothstep(0.6, 1.0, sin(ang * 9.0 + uTime * 0.2)) * 0.18 * (1.0 - smoothstep(0.0, 1.2, length(q)));
    }
    c = mix(c, uDecor, a);
    frag = vec4(c, 1.0);
}
"""

    // ------------------------------------------------------------------ the object

    /** The object's surface mesh: position, normal and paint-atlas uv; [uLift] pushes it out along the normal. */
    const val SURF_VS = HEAD + """
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aUV;
uniform mat4 uVP;
uniform float uLift;
out vec3 vPos;
out vec3 vN;
out vec2 vUV;
void main() {
    vN = aNormal;
    vUV = aUV;
    vPos = aPos + aNormal * uLift;
    gl_Position = uVP * vec4(vPos, 1.0);
}
"""

    const val OBJECT_FS = HEAD + LIB + NOISE3 + """
in vec3 vPos;
in vec3 vN;
in vec2 vUV;
uniform vec3 uBase;
uniform vec3 uShade;
uniform vec3 uLightCol;
uniform vec3 uTint;
uniform vec3 uLight;
uniform vec3 uEye;
uniform int uMat;
uniform vec2 uCells;
uniform sampler2D uGrain;
out vec4 frag;
void main() {
    vec3 n = normalize(vN);
    vec3 v = normalize(uEye - vPos);
    float ndl = dot(n, uLight);
    float wrap = clamp(ndl * 0.55 + 0.5, 0.0, 1.0);
    vec3 base = uBase * uTint;
    vec3 c = mix(uShade * uTint, base, wrap * wrap * (3.0 - 2.0 * wrap));
    float specK = 0.0;
    float specP = 16.0;
    if (uMat == 0) {           // paper: grain and a faint dot grid so speed reads
        c *= 0.93 + 0.09 * texture(uGrain, vUV * uCells * 0.12).r;
        vec2 f = fract(vUV * uCells * 0.5) - 0.5;
        float px = length(fwidth(vUV * uCells));
        float dotA = (1.0 - smoothstep(0.13, 0.13 + px * 0.6, length(f))) * (1.0 - smoothstep(0.12, 0.3, px));
        c = mix(c, c * vec3(0.78, 0.82, 0.92), dotA * 0.6);
        specK = 0.05;
    } else if (uMat == 1 || uMat == 7) {   // candy, gloss
        specK = 0.5; specP = 40.0;
    } else if (uMat == 2) {    // felt
        c *= 0.86 + 0.2 * fbm3(vPos * 2.2);
    } else if (uMat == 3) {    // clay
        c *= 0.92 + 0.12 * fbm3(vPos * 0.9);
        specK = 0.06;
    } else if (uMat == 4) {    // pearl: soft iridescence
        float fr = 1.0 - max(dot(n, v), 0.0);
        c = mix(c, c * vec3(1.05, 0.95, 1.1), fr);
        specK = 0.35; specP = 24.0;
    } else if (uMat == 5) {    // night glow
        specK = 0.25; specP = 30.0;
    } else if (uMat == 6) {    // ice
        float fr = 1.0 - max(dot(n, v), 0.0);
        c = mix(c, vec3(1.0), fr * fr * 0.5);
        specK = 0.6; specP = 60.0;
    } else if (uMat == 8) {    // marble veins
        float vein = abs(sin(vPos.x * 0.35 + vPos.y * 0.2 + fbm3(vPos * 0.5) * 6.0));
        c *= 1.0 - 0.2 * (1.0 - smoothstep(0.0, 0.12, vein));
        specK = 0.3; specP = 32.0;
    } else if (uMat == 9) {    // moon rock
        float m = fbm3(vPos * 0.6);
        c *= 0.78 + 0.35 * m;
    } else if (uMat == 10) {   // wood rings
        float r = length(vPos.xz) * 0.9 + fbm3(vPos * 0.4) * 2.0;
        c *= 0.86 + 0.14 * smoothstep(0.3, 0.7, fract(r));
        specK = 0.08;
    } else if (uMat == 11) {   // gold
        specK = 0.9; specP = 24.0;
        c *= 0.85 + 0.25 * pow(max(dot(reflect(-v, n), vec3(0.0, 1.0, 0.0)), 0.0), 2.0);
    }
    vec3 h = normalize(uLight + v);
    c += uLightCol * specK * pow(max(dot(n, h), 0.0), specP);
    float rim = pow(1.0 - max(dot(n, v), 0.0), 3.0);
    c += uLightCol * rim * (uMat == 5 ? 0.45 : 0.16);
    frag = vec4(c, 1.0);
}
"""

    // ------------------------------------------------------------------ paint

    /**
     * Smoothed coverage + signed owner-pair field, baked per cube-face tile of the padded owner
     * atlas (each tile carries [uPad] cells of its neighbour faces, so the result is seamless).
     */
    const val BAKE_VS = HEAD + """
layout(location = 0) in vec2 aPos;
void main() { gl_Position = vec4(aPos, 0.0, 1.0); }
"""

    const val BAKE_FS = HEAD + """
precision highp usampler2D;
uniform usampler2D uOwner;
uniform float uRes;
uniform int uTile;
layout(location = 0) out vec4 outField;
layout(location = 1) out uvec4 outIds;
float bs(float t) {
    t = abs(t);
    if (t < 1.0) return (4.0 - 6.0 * t * t + 3.0 * t * t * t) / 6.0;
    if (t < 2.0) { float u = 2.0 - t; return u * u * u / 6.0; }
    return 0.0;
}
void main() {
    vec2 p = gl_FragCoord.xy / uRes;
    ivec2 tileO = ivec2(floor(p / float(uTile))) * uTile;
    ivec2 lo = tileO;
    ivec2 hi = tileO + ivec2(uTile - 1);
    ivec2 base = ivec2(floor(p - 0.5)) - ivec2(1);
    uint ids[4];
    float cov[4];
    ids[0] = 0u; ids[1] = 0u; ids[2] = 0u; ids[3] = 0u;
    cov[0] = 0.0; cov[1] = 0.0; cov[2] = 0.0; cov[3] = 0.0;
    int n = 0;
    float land = 0.0;
    for (int j = 0; j < 4; j++) {
        float wy = bs(p.y - (float(base.y + j) + 0.5));
        for (int i = 0; i < 4; i++) {
            ivec2 c = clamp(base + ivec2(i, j), lo, hi);
            uint id = texelFetch(uOwner, c, 0).r;
            if (id == 0u) continue;
            float w = wy * bs(p.x - (float(base.x + i) + 0.5));
            land += w;
            int k = 0;
            for (; k < 4; k++) { if (k >= n || ids[k] == id) break; }
            if (k == n) {
                if (n >= 4) continue;
                ids[n] = id;
                n++;
            }
            cov[k] += w;
        }
    }
    int best = -1;
    int second = -1;
    for (int k = 0; k < 4; k++) {
        if (k >= n) break;
        if (best < 0 || cov[k] > cov[best]) { second = best; best = k; }
        else if (second < 0 || cov[k] > cov[second]) { second = k; }
    }
    uint a = 0u;
    uint b = 0u;
    float s = 1.0;
    if (best >= 0) {
        if (second < 0) { a = ids[best]; b = ids[best]; }
        else {
            uint ia = ids[best];
            uint ib = ids[second];
            float d = cov[best] - cov[second];
            if (ia < ib) { a = ia; b = ib; s = d; } else { a = ib; b = ia; s = -d; }
            s = clamp(s / max(land, 0.001) * 2.0, -1.0, 1.0);
        }
    }
    outField = vec4(clamp(land, 0.0, 1.0), 0.5 + 0.5 * s, 0.0, 1.0);
    outIds = uvec4(a, b, 0u, 1u);
}
"""

    /** Paint layers on the object: 1 = darker side over a soft contact shadow, 2 = lit glossy top. */
    const val TERRITORY_FS = HEAD + LIB + """
precision highp usampler2D;
in vec3 vPos;
in vec3 vN;
in vec2 vUV;
uniform sampler2D uField;
uniform usampler2D uIds;
uniform usampler2D uStamp;
uniform sampler2D uGrain;
uniform vec2 uCells;
uniform vec2 uFieldSize;
uniform int uMode;
uniform float uSoft;
uniform vec3 uTop[16];
uniform vec3 uSide[16];
uniform vec3 uAcc[16];
uniform vec2 uPat[16];
uniform vec3 uLight;
uniform vec3 uEye;
uniform vec3 uLightCol;
uniform float uGloss;
uniform int uWaveCount;
uniform uint uWaveId[8];
uniform vec4 uWave[8];
uniform float uWaveStr[8];
out vec4 frag;

vec3 colorFor(int id, vec2 wp) {
    vec3 base = uMode == 1 ? uSide[id] : uTop[id];
    vec2 pp = uPat[id];
    int pid = int(pp.x + 0.5);
    if (pid == 0) return base;
    float m = pat(pid, wp);
    return applyPattern(base, uMode == 1 ? uAcc[id] * 0.75 : uAcc[id], pid, m, pp.y);
}

void main() {
    vec4 f = texture(uField, vUV);
    float cov = f.r;
    float wc = fwidth(cov) * 0.8;
    float a = smoothstep(0.48 - wc, 0.48 + wc, cov);
    // the side layer also carries the soft contact shadow just outside the paint
    float sh = uMode == 1 ? smoothstep(0.48 - wc - uSoft, 0.48 + wc + uSoft, cov) : 0.0;
    if (max(a, sh) < 0.004) discard;
    vec2 wp = vUV * uCells;

    float flash = 0.0;
    float lift = 0.0;
    if (uWaveCount > 0) {
        uint sid = texelFetch(uStamp, ivec2(clamp(floor(wp), vec2(0.0), uCells - 1.0)), 0).r;
        for (int k = 0; k < 8; k++) {
            if (k >= uWaveCount) break;
            if (sid == uWaveId[k]) {
                vec4 wv = uWave[k];
                float d = distance(vPos, wv.xyz);
                float front = wv.w * 44.0;
                float grow = smoothstep(front + 1.2, front - 0.6, d);
                a *= grow;
                sh *= grow;
                flash = smoothstep(front - 3.0, front, d) * (1.0 - smoothstep(front, front + 0.6, d)) * uWaveStr[k];
                lift = (1.0 - smoothstep(0.0, 0.6, wv.w)) * uWaveStr[k];
            }
        }
        if (max(a, sh) < 0.004) discard;
    }
    if (a < 0.004) { frag = vec4(0.10, 0.08, 0.22, sh * 0.32); return; }

    ivec2 tc = clamp(ivec2(vUV * uFieldSize), ivec2(0), ivec2(uFieldSize) - 1);
    uvec4 ids = texelFetch(uIds, tc, 0);
    int ia = int(ids.r);
    int ib = int(ids.g);
    if (ia == 0 && ib == 0) discard;
    if (ia == 0) ia = ib;
    if (ib == 0) ib = ia;
    float s = f.g * 2.0 - 1.0;
    float ws = fwidth(s) * 0.9 + 0.002;
    float t = smoothstep(-ws, ws, s);
    vec3 c = mix(colorFor(ib, wp), colorFor(ia, wp), t);
    vec3 n = normalize(vN);
    float ndl = dot(n, uLight);
    if (uMode == 1) {
        float sa = (1.0 - a) * sh * 0.32;
        float oa = a + sa;
        vec3 side = c * (0.62 + 0.3 * max(ndl, 0.0));
        frag = vec4((side * a + vec3(0.10, 0.08, 0.22) * sa) / max(oa, 1e-4), oa);
        return;
    }

    float rim = 1.0 - smoothstep(0.48, 0.62, cov);
    c = mix(c, vec3(1.0), rim * 0.22);
    float seam = ia != ib ? (1.0 - smoothstep(0.0, 0.14, abs(s))) : 0.0;
    c *= 1.0 - seam * 0.28;
    c *= 0.92 + 0.1 * texture(uGrain, wp * 0.11).r;
    // thick glossy paint following the object's light
    vec3 v = normalize(uEye - vPos);
    float s1 = max(dot(n, normalize(uLight + v)), 0.0);
    float s2 = s1 * s1; float s4 = s2 * s2; float s8 = s4 * s4; float s16 = s8 * s8;
    c = c * (0.66 + 0.42 * clamp(ndl * 0.6 + 0.4, 0.0, 1.0)) + uLightCol * (s16 * s16 * 0.55 + s8 * 0.08) * uGloss;
    c = mix(c, vec3(1.0), flash * 0.6);
    c += lift * 0.1;
    frag = vec4(c, a);
}
"""

    // ------------------------------------------------------------------ ornaments

    const val DECOR_VS = HEAD + """
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec3 aColor;
uniform mat4 uVP;
out vec3 vPos;
out vec3 vN;
out vec3 vColor;
void main() {
    vPos = aPos;
    vN = aNormal;
    vColor = aColor;
    gl_Position = uVP * vec4(aPos, 1.0);
}
"""

    const val DECOR_FS = HEAD + """
in vec3 vPos;
in vec3 vN;
in vec3 vColor;
uniform vec3 uLight;
uniform vec3 uEye;
uniform vec3 uLightCol;
out vec4 frag;
void main() {
    vec3 n = normalize(vN);
    vec3 v = normalize(uEye - vPos);
    float ndl = clamp(dot(n, uLight) * 0.55 + 0.5, 0.0, 1.0);
    vec3 c = vColor * (0.55 + 0.55 * ndl);
    c += uLightCol * 0.45 * pow(max(dot(n, normalize(uLight + v)), 0.0), 36.0);
    c += 0.12 * pow(1.0 - max(dot(n, v), 0.0), 3.0);
    frag = vec4(c, 1.0);
}
"""

    // ------------------------------------------------------------------ ribbons

    /** Ribbon strip vertices sit on the surface; [uLift] raises the layer along the radial normal. */
    const val RIBBON_VS = HEAD + """
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec2 aUV;
uniform mat4 uVP;
uniform float uLift;
out vec2 vUV;
void main() {
    vUV = aUV;
    gl_Position = uVP * vec4(aPos + normalize(aPos) * uLift, 1.0);
}
"""

    const val RIBBON_FS = HEAD + LIB + """
in vec2 vUV;
uniform int uStyle;
uniform vec3 uCol;
uniform vec3 uCol2;
uniform float uTime;
uniform float uAlpha;
uniform int uShadow;
out vec4 frag;
void main() {
    float ac = abs(vUV.y);
    float aa = fwidth(vUV.y) * 1.2 + 0.001;
    float a = 1.0 - smoothstep(1.0 - aa, 1.0, ac);
    if (uShadow == 1) { frag = vec4(0.1, 0.08, 0.22, a * 0.26 * uAlpha); return; }
    if (uShadow == 2) { frag = vec4(uCol * 0.66, a * uAlpha); return; }
    float along = vUV.x;
    vec3 c = uCol;
    c = mix(c, c * 0.78, smoothstep(0.55, 1.0, ac));
    c = mix(c, min(c * 1.18 + 0.06, vec3(1.0)), (1.0 - smoothstep(0.0, 0.35, ac)) * 0.35);
    if (uStyle == 1) { float s = aaStep(0.5, fract((along + vUV.y * 0.4) * 0.9)); c = mix(c, uCol2, s * 0.85); }
    else if (uStyle == 2) { vec2 q = vec2(fract(along * 0.8) - 0.5, vUV.y * 0.45); c = mix(c, uCol2, 1.0 - aaStep(0.18, length(q))); }
    else if (uStyle == 3) { float dash = aaStep(0.45, fract(along * 1.2)); float mid = 1.0 - aaStep(0.12, ac); c = mix(c, uCol2, dash * mid); }
    else if (uStyle == 4) {
        float n = hash(floor(vec2(along * 6.0, vUV.y * 4.0)));
        c *= 0.85 + 0.25 * n;
        a *= 1.0 - smoothstep(0.72, 1.0, ac) * step(0.55, hash(floor(vec2(along * 9.0, 3.0))));
    }
    else if (uStyle == 5) { c = mix(c, 0.55 + 0.45 * cos(6.2831 * (along * 0.08 + vec3(0.0, 0.33, 0.67))), 0.75); }
    else if (uStyle == 6) { float sp = step(0.92, hash(floor(vec2(along * 5.0, vUV.y * 3.0)) + floor(uTime * 8.0))); c = mix(c, vec3(1.0), sp); }
    else if (uStyle == 7) { float core = 1.0 - smoothstep(0.0, 0.45, ac); c = mix(uCol * 0.6, vec3(1.0), core * 0.85) + uCol * 0.3; }
    else if (uStyle == 8) { float z = fract(along * 0.6 + ac * 0.5); c = mix(c, uCol2, aaStep(0.5, z) * 0.8); }
    else if (uStyle == 9) { a *= aaStep(0.35, fract(along * 0.7)); }
    else if (uStyle == 10) { float z = fract(along * 0.7 - ac * 0.45); c = mix(c, uCol2, aaStep(0.5, z) * 0.85); }
    else if (uStyle == 11) { float s = aaStep(0.5, fract((along - vUV.y * 0.6) * 0.75)); c = mix(vec3(1.0), uCol, s); }
    frag = vec4(clamp(c, 0.0, 1.0), a * uAlpha);
}
"""

    // ------------------------------------------------------------------ planes

    const val PLANE_VS = HEAD + """
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aUV;
uniform mat4 uVP;
uniform mat4 uModel;
out vec3 vN;
out vec2 vUV;
out vec3 vPos;
void main() {
    vec4 w = uModel * vec4(aPos, 1.0);
    vPos = w.xyz;
    vN = mat3(uModel) * aNormal;
    vUV = aUV;
    gl_Position = uVP * w;
}
"""

    const val PLANE_FS = HEAD + LIB + """
in vec3 vN;
in vec2 vUV;
in vec3 vPos;
uniform vec3 uBase;
uniform vec3 uAccent;
uniform int uPattern;
uniform vec3 uLight;
uniform vec3 uEye;
uniform float uFlash;
uniform vec3 uFlashColor;
uniform sampler2D uGrain;
out vec4 frag;
void main() {
    vec3 n = normalize(vN);
    if (!gl_FrontFacing) n = -n;
    float ndl = max(dot(n, uLight), 0.0);
    vec3 v = normalize(uEye - vPos);
    float rim = pow(1.0 - max(dot(n, v), 0.0), 2.5);
    float m = pat(uPattern, vUV * 7.0);
    vec3 c = applyPattern(uBase, uAccent, uPattern, m, 0.85);
    c *= 0.93 + 0.09 * texture(uGrain, vUV * 0.9).r;
    vec3 col = c * (0.52 + 0.6 * ndl) + rim * 0.16;
    col = mix(col, uFlashColor, uFlash);
    frag = vec4(col, 1.0);
}
"""

    // ------------------------------------------------------------------ sprites

    const val SPRITE_VS = HEAD + """
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec2 aUV;
layout(location = 2) in vec4 aColor;
uniform mat4 uVP;
out vec2 vUV;
out vec4 vColor;
void main() {
    vUV = aUV;
    vColor = aColor;
    gl_Position = uVP * vec4(aPos, 1.0);
}
"""

    const val SPRITE_FS = HEAD + """
in vec2 vUV;
in vec4 vColor;
uniform sampler2D uTex;
out vec4 frag;
void main() {
    frag = texture(uTex, vUV) * vColor;
}
"""
}
