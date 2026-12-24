#version 150
// A sky that is alive: clouds with a body, light that crosses them, a curtain of polar light, embers. Written for this mod.
uniform sampler2D Sampler0; // four octaves of seamless noise, one in each channel
uniform float Time;    // seconds
uniform vec3 Sun;      // towards the sun, the moon is opposite
uniform vec4 Hour;     // day, dusk, rain, dread
uniform vec3 Haze;     // the colour of the fog
uniform vec4 Kind;     // 0 clouds, 1 embers | steps | aurora | cover
in vec3 ray;
out vec4 fragColor;

float grain(vec2 p) { return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715)))); }

// How thick the cloud is over a point of the map. Two maps run against each other, so shapes are born and melt.
float body(vec2 p, vec2 q, float level) {
    vec2 wind = vec2(Time * 0.0100, Time * 0.0042);
    vec4 a = texture(Sampler0, (p + wind) * 0.150);
    vec4 b = texture(Sampler0, (p * 1.9 + wind * 2.3 + vec2(-Time * 0.0060, Time * 0.0050)) * 0.190 + 0.37);
    float big = a.r * 0.62 + a.g * 0.24 + b.r * 0.14, small = b.g * 0.5 + b.b * 0.32 + a.a * 0.18;
    vec4 c = texture(Sampler0, (q * 3.7 + p * 0.5 + wind * 3.4) * 0.31 + b.rg * 0.05); // rags on the edges
    return big + (small - 0.5) * (0.20 + 0.20 * level) + (c.g * 0.6 + c.a * 0.4 - 0.5) * (0.10 + 0.10 * level);
}
float cloud(vec2 p, vec2 q, float level, float cover) {
    float shape = 1.0 - pow(abs(level * 1.55 - 0.45), 2.0) * 0.55; // flat below, domed above
    return clamp((body(p, q, level) * shape - cover) * 5.4, 0.0, 1.0);
}

vec3 bow(float x) { return clamp(vec3(abs(x * 6.0 - 3.0) - 1.0, 2.0 - abs(x * 6.0 - 2.0), 2.0 - abs(x * 6.0 - 4.0)), 0.0, 1.0); }

vec4 aurora(vec3 d) {
    vec4 sum = vec4(0.0); float j = grain(gl_FragCoord.xy);
    for (int i = 0; i < 14; i++) {
        float k = (float(i) + j) / 14.0; vec2 p = d.xz * ((1.5 + k * 1.15) / (d.y + 0.22));
        float bend = texture(Sampler0, p * 0.030 + vec2(Time * 0.0011, 0.0)).r * 7.0 + texture(Sampler0, p * 0.085 - vec2(0.0, Time * 0.0019)).g * 1.6;
        float band = abs(sin(p.x * 0.55 + bend + Time * 0.015)); float v = pow(max(0.0, 1.0 - band * 2.3), 2.0) * (0.45 + 1.1 * texture(Sampler0, vec2(p.x * 0.31 + bend * 0.12, Time * 0.012)).b);
        vec3 c = mix(vec3(0.10, 0.95, 0.52), vec3(0.46, 0.22, 0.95), smoothstep(0.12, 0.95, k)); sum += vec4(c * v, v) * (1.0 - k * 0.72) * 0.17;
    }
    return sum * smoothstep(0.05, 0.42, d.y);
}

void main() {
    vec3 d = normalize(ray); float day = Hour.x, dusk = Hour.y, wet = Hour.z, dread = Hour.w;
    if (Kind.x > 0.5) { // over the Smouldering Wilds: smoke lit from inside, coals breathing in it
        float up = max(d.y, 0.0); vec2 p = d.xz / (up + 0.22); vec2 flow = vec2(Time * 0.010, -Time * 0.006);
        vec4 a = texture(Sampler0, p * 0.10 + flow * 0.5), b = texture(Sampler0, p * 0.23 - flow * 0.9 + a.rg * 0.10), e = texture(Sampler0, p * 0.62 + flow * 1.7 + b.gb * 0.12);
        float smoke = a.r * 0.5 + b.g * 0.32 + e.b * 0.18; float vein = pow(clamp(1.0 - abs(b.r * 0.62 + e.r * 0.38 - 0.5) * 8.5, 0.0, 1.0), 2.4) * smoothstep(0.42, 0.66, smoke + 0.08 * sin(Time * 0.23 + a.g * 9.0));
        float deep = smoothstep(0.34, 0.70, smoke); vec3 c = mix(vec3(0.045, 0.020, 0.022), vec3(0.34, 0.105, 0.040), deep); c += vec3(1.00, 0.36, 0.08) * vein * (0.62 + 0.38 * sin(Time * 0.6 + a.b * 20.0)); c += vec3(0.42, 0.12, 0.03) * pow(1.0 - up, 5.0) * 0.8;
        vec2 g = p * 26.0 + vec2(Time * 0.35, -Time * 0.8); vec2 id = floor(g); float h = fract(sin(dot(id, vec2(127.1, 311.7))) * 43758.5453); vec2 q = fract(g) - 0.5 - 0.3 * vec2(sin(Time * 0.9 + h * 40.0), cos(Time * 0.7 + h * 70.0)); // sparks on their way up
        c += vec3(1.0, 0.55, 0.18) * step(0.955, h) * smoothstep(0.10, 0.0, length(q)) * (0.5 + 0.5 * sin(Time * 3.0 + h * 99.0)) * smoothstep(0.03, 0.3, up);
        fragColor = vec4(mix(Haze, c, smoothstep(-0.02, 0.34, d.y)), 1.0); return;
    }
    vec3 light = Sun.y > -0.10 ? Sun : -Sun; vec4 sum = vec4(0.0);
    if (Kind.z > 0.01 && d.y > 0.04) { vec4 c = aurora(d) * Kind.z; sum = vec4(c.rgb * 1.25, clamp(c.a * 0.35, 0.0, 0.6)); }
    if (d.y > 0.012) {
        int n = int(Kind.y); float bend = d.y + 0.085, cover = Kind.w, far = smoothstep(0.012, 0.15, d.y), go = 1.0, jit = grain(gl_FragCoord.xy); vec4 c = vec4(0.0);
        float toward = max(dot(d, light), 0.0), ring = pow(toward, 9.0), rim = pow(toward, 60.0);
        vec3 lit = mix(vec3(0.27, 0.33, 0.50), vec3(1.06, 1.03, 0.98), day), shade = mix(vec3(0.045, 0.060, 0.110), vec3(0.50, 0.59, 0.72), day);
        lit = mix(lit, mix(vec3(0.78, 0.50, 0.52), vec3(1.25, 0.66, 0.34), ring * 0.7 + 0.3 * toward), dusk * 0.88); shade = mix(shade, vec3(0.30, 0.22, 0.34), dusk * 0.80);
        lit = mix(lit, vec3(0.40, 0.43, 0.47) * (0.30 + 0.90 * day), wet * 0.80); shade = mix(shade, vec3(0.20, 0.22, 0.25) * (0.28 + 0.85 * day), wet * 0.80);
        lit = mix(lit, vec3(0.33, 0.43, 0.33), dread * 0.90); shade = mix(shade, vec3(0.055, 0.080, 0.065), dread * 0.92);
        vec2 base = d.xz * (1.12 / bend); vec2 off = light.xz / max(abs(light.y), 0.34) * 0.30; off *= min(1.0, 0.62 / max(length(off), 0.001));
        for (int i = 0; i < n; i++) { // from below upwards through a layer a third as thick as it is high
            float k = (float(i) + jit) / float(n); vec2 p = d.xz * ((1.0 + k * 0.42) / bend); float m = cloud(p, base, k, cover); if (m < 0.004) continue;
            float over = cloud(p + off, base + off, min(1.0, k + 0.35), cover) * 0.75 + cloud(p + off * 0.4, base + off * 0.4, min(1.0, k + 0.16), cover) * 0.55; // what stands between it and the light
            float see = exp(-over * 1.9) * (0.62 + 0.38 * k) ; float edge = 1.0 - m; vec3 col = mix(shade * (0.72 + 0.36 * k), lit, clamp(see * 1.12, 0.0, 1.0)); col += lit * (ring * 0.55 + rim * 1.2) * edge * (0.35 + 0.65 * day + 0.3 * dusk) * (1.0 - wet * 0.8);
            float a = 1.0 - exp(-m * 9.5 / float(n) * (1.0 + 0.5 * wet)); c.rgb += col * a * go; go *= 1.0 - a; if (go < 0.02) break;
        }
        c.a = 1.0 - go; vec2 hp = d.xz / (d.y + 0.05) * vec2(0.060, 0.034) + vec2(Time * 0.00055, Time * 0.0002); // thin ice far above
        float ice = smoothstep(0.50, 0.82, texture(Sampler0, hp).r * 0.6 + texture(Sampler0, hp * 3.1 + 0.2).g * 0.4 + (texture(Sampler0, hp * vec2(7.0, 3.0)).b - 0.5) * 0.18) * 0.42 * (1.0 - wet) * (1.0 - dread * 0.7); vec4 up = vec4(lit * ice, ice);
        c += up * (1.0 - c.a); c.rgb = mix(c.rgb, Haze * c.a, (1.0 - smoothstep(0.02, 0.30, d.y)) * 0.72); c *= far; sum = c + sum * (1.0 - c.a);
    }
    fragColor = sum; // already multiplied by its own alpha
}
