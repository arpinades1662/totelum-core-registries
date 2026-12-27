#version 330

// BLOCKS and DEVICE: as in the other half.
#ifdef DEVICE
#extension GL_ARB_separate_shader_objects : require
#define AT(n) layout(location = n)
#else
#define AT(n)
#endif

uniform sampler2D Skin;
uniform sampler2D Flash;
uniform sampler2D Lights;
uniform sampler2D Stain;
uniform sampler2D Relief;

#ifdef DEVICE
layout(std140) uniform Body {
    mat4 View;
    mat4 Pose;
    mat3 Turn;
    vec4 Color;
    ivec2 FlashAt;
    ivec2 LightAt;
    vec4 Bones[216];
};
layout(std140) uniform Hide {
    vec4 Look;
    vec4 Earth;
    vec3 Fur;
    float Layers;
    vec3 Sway;
    float ReliefShown;
    vec3 Coat;
    vec3 EarthFrom;
    vec3 EarthHow;
};
#else
uniform float ReliefShown;
uniform vec4 Color;
// Of the coat of this one: not of its eyes nor its mouth.
uniform vec3 Coat;
uniform ivec2 FlashAt;
uniform ivec2 LightAt;
// Wet, shine of the eyes, stain, and what this is: 0, skin; 1, the solid middle of the locks; 2, their edges.
uniform vec4 Look;
// Layers of fur.
uniform float Layers;
// Earth on the coat: its color and how much there is. And from 0, dust, to 1, mud; and how dry it is.
uniform vec4 Earth;
uniform vec3 EarthHow;
#endif
#ifdef BLOCKS
layout(std140) uniform Lighting {
    vec3 Light0;
    vec3 Light1;
};
layout(std140) uniform Fog {
    vec4 FogColor;
    float NearStart;
    float NearEnd;
    float FarStart;
    float FarEnd;
    float SkyEnd;
    float CloudsEnd;
};
#else
uniform vec3 Light0;
uniform vec3 Light1;
uniform vec4 FogColor;
// Start, end and shape: 0, a sphere; 1, a cylinder; 2, a sphere that grows evenly; 3, how thick it is and no end.
uniform vec3 Mist;
// Turns what the camera sees back to the world, for that cylinder.
uniform mat3 Back;
#endif

AT(0) in vec3 at;
AT(1) in vec3 side;
AT(2) in vec3 comb;
AT(3) in vec2 uv;
AT(4) in vec4 tint;
AT(5) in float high;
AT(6) in float hair;
AT(7) in vec4 rest;

AT(0) out vec4 result;

float grey(vec3 c) {
    return dot(c, vec3(0.35, 0.5, 0.15));
}

// The paint already has every strand, lighter than its surroundings: that is also its height.
float strand(vec2 p, float around) {
    return (grey(texture(Skin, p).rgb) - around) / (around + 0.05);
}

// What shows under the skin: from -1, sunken, to 1, standing out.
float under(vec2 p) {
    vec2 r = texture(Relief, p).ra;
    return (r.x * 2.0 - 1.0) * r.y;
}

float dice(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yxz + 33.33);
    return fract((p.x + p.y) * p.z);
}

// Soft patches from 0 to 1, about one per unit.
float patches(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    vec4 low = vec4(dice(i), dice(i + vec3(1, 0, 0)), dice(i + vec3(0, 1, 0)), dice(i + vec3(1, 1, 0)));
    vec4 top = vec4(dice(i + vec3(0, 0, 1)), dice(i + vec3(1, 0, 1)), dice(i + vec3(0, 1, 1)), dice(i + vec3(1, 1, 1)));
    vec4 k = mix(low, top, f.z);
    vec2 r = mix(k.xy, k.zw, f.y);
    return mix(r.x, r.y, f.x);
}

// Whether there is earth here, from 0 to 1, and how thick it is. It starts in a few places and ends almost everywhere.
vec2 earth() {
    vec3 r = rest.xyz;
    // The mud also runs down.
    float p = rest.w + 0.13 * patches(r * 8.3 + 5.1) + 0.09 * mix(patches(r * 21.0 + 9.7), patches(vec3(r.xy * 13.0, r.z * 1.7)), EarthHow.x), edge = mix(0.90, 0.14, Earth.a);
    return vec2(smoothstep(edge - 0.12, edge + 0.12, p), smoothstep(edge + 0.02, edge + 0.50, p)) * smoothstep(-0.30, -0.10, hair);
}

// The plates that the mud splits into when it dries: 0 on the edge between two of them.
float plates(vec3 p) {
    p += 0.5 * patches(p * 1.3);
    vec3 i = floor(p - 0.5), f = p - i;
    float a = 9.0, b = 9.0;
    for (int k = 0; k < 8; k++) {
        vec3 o = vec3(k & 1, k >> 1 & 1, k >> 2), c = i + o, d = o + 0.12 + 0.76 * vec3(dice(c), dice(c + 7.7), dice(c + 31.3)) - f;
        float q = dot(d, d);
        b = min(b, max(a, q));
        a = min(a, q);
    }
    return sqrt(b) - sqrt(a);
}

// Tilts the normal as a height in blocks would do, from how it changes to the next pixel.
vec3 tilt(vec3 n, float hx, float hy) {
    vec3 dx = dFdx(at), dy = dFdy(at), rx = cross(dy, n), ry = cross(n, dx);
    float det = dot(dx, rx);
    return normalize(abs(det) * n - sign(det) * (hx * rx + hy * ry));
}

// The two lamps of the game, and besides the open sky from above and the ground from below: round shapes look round.
float lit(vec3 n, vec3 up, float soft) {
    float a = max(0.0, (dot(n, Light0) + soft) / (1.0 + soft)), b = max(0.0, (dot(n, Light1) + soft) / (1.0 + soft));
    return min(1.08, 0.60 + 0.21 * dot(n, up) + 0.21 * (a + b));
}

// How much of the fog there is in between, from 0 to 1.
float misty() {
    float far = length(at);
#ifdef BLOCKS
    float flat0 = max(length(at.xz), abs(at.y));
    return max(clamp((far - NearStart) / (NearEnd - NearStart), 0.0, 1.0), clamp((flat0 - FarStart) / (FarEnd - FarStart), 0.0, 1.0));
#else
    if (Mist.z > 2.5) return 1.0 - exp(-far * far * Mist.x * Mist.x);
    if (Mist.z > 0.5 && Mist.z < 1.5) {
        vec3 w = Back * at;
        far = max(length(w.xz), abs(w.y));
    }
    if (far <= Mist.x) return 0.0;
    if (far >= Mist.y) return 1.0;
    return Mist.z > 1.5 ? (far - Mist.x) / (Mist.y - Mist.x) : smoothstep(Mist.x, Mist.y, far);
#endif
}

void main() {
    vec4 c = texture(Skin, uv);
    c.a *= tint.a;
    vec3 n = normalize(side), v = normalize(-at), up = normalize(Light0 + Light1), t = comb;
    vec3 lamp = texelFetch(Lights, LightAt, 0).rgb;
    float wet = Look.x, furry = 0.0, tall = 0.5, eye = Look.w < 0.5 ? step(hair, -0.8) : 0.0, pupil = 0.0;
    vec3 extra = vec3(0.0);
    float soil = 0.0, thick = 0.0, mud = 0.0, crack = 0.0, lump = 0.5, damp = 0.5;
    vec2 crust = vec2(0.0);
    if (Earth.a > 0.0) {
        vec2 e = earth();
        soil = e.x;
        thick = e.y;
        mud = soil * EarthHow.x;
        if (EarthHow.x > 0.0 && high <= 0.0) {
            // Lumps, and cracks where it is thick and already dry. From afar they would only flicker.
            float small = length(fwidth(rest.xyz));
            lump = mix(0.5, 0.6 * patches(rest.xyz * 19.0 + 3.3) + 0.4 * patches(rest.xyz * 47.0 + 1.9), clamp(1.4 - small * 24.0, 0.0, 1.0));
            // It does not dry everywhere at once.
            damp = patches(rest.xyz * 1.6 + 40.7);
            float open = smoothstep(0.42, 0.80, thick + 0.5 * damp - 0.20) * EarthHow.z * (1.0 - 0.75 * clamp(hair * 8.0, 0.0, 1.0));
            crack = (1.0 - smoothstep(0.01, 0.03 + 0.08 * open, plates(rest.xyz * 7.0 + 2.2))) * open * clamp(1.5 - small * 16.0, 0.0, 1.0);
            float height = EarthHow.x * (0.0030 * soil + 0.0070 * thick + 0.0040 * lump * soil - 0.0040 * crack);
            crust = vec2(dFdx(height), dFdy(height));
        }
    }
    // The locks are painted with their tint.
    vec3 shade = tint.rgb * mix(vec3(1.0), Coat, smoothstep(-0.30, -0.10, hair));
    if (Look.w > 0.5) {
        c.rgb *= shade;
        shade = vec3(1.0);
    }
    if (Look.w > 0.5) {
        if (Look.w < 1.5 ? c.a < 0.5 : c.a >= 0.5 || c.a < 0.04) discard;
        c.a = min(1.0, c.a * 2.0);
        // They are seen from both sides.
        if (dot(n, v) < 0.0) n = -n;
        furry = 1.0;
        t = length(comb) > 0.1 ? comb : vec3(0.0);
    } else {
        if (c.a < 0.1) discard;
        c.a = 1.0;
        float rough = log2(float(textureSize(Skin, 0).x) / 2048.0) + 3.5;
        float around = grey(textureLod(Skin, uv, rough).rgb), s = strand(uv, around);
        tall = clamp(0.5 + 0.85 * s, 0.0, 1.0);
        furry = clamp(hair * 8.0, 0.0, 1.0);
        if (ReliefShown > 0.0) {
            float u = under(uv);
            n = tilt(n, (under(uv + dFdx(uv)) - u) * 0.008 * ReliefShown, (under(uv + dFdy(uv)) - u) * 0.008 * ReliefShown);
            // The hollows get less light.
            c.rgb *= 1.0 + ReliefShown * (u < 0.0 ? 0.34 : 0.10) * u;
        }
        if (high > 0.0) {
            if (hair < 0.015) discard;
            // The mud sticks the hair together, in tufts.
            float tuft = tall;
            if (EarthHow.x > 0.0) tuft = mix(tall, clamp(0.5 + 1.5 * (grey(textureLod(Skin, uv, rough - 1.2).rgb) - around) / (around + 0.05), 0.0, 1.0), mud);
            float keep = tuft * 1.12 - high - 0.42 * mud;
            c.a = clamp(keep / max(fwidth(keep) * 1.3, 0.09) + 0.5, 0.0, 1.0);
            if (c.a < 0.12) discard;
            c.rgb *= 0.84 + 0.36 * high;
            n = normalize(n + comb * (0.30 * s));
        } else {
            // Relief of the strands and the pores.
            float deep = hair < -0.8 ? 0.0 : 0.0007;
            n = tilt(n, (strand(uv + dFdx(uv), around) - s) * deep, (strand(uv + dFdy(uv), around) - s) * deep);
            // Between the hair there is less light.
            c.rgb *= 1.0 - 0.20 * furry * min(1.0, Layers * 0.2);
        }
        t = normalize(comb + n * (0.22 * s) + vec3(1e-4));
        if (eye > 0.5) {
            // The mesh says where it looks, and the pupil opens in the dark over the painted one.
            float open = mix(0.70, 0.30, smoothstep(0.12, 0.80, grey(lamp))), off = acos(clamp(dot(n, normalize(comb)), -1.0, 1.0));
            pupil = smoothstep(open + 0.05, open - 0.03, off);
            c.rgb *= 1.0 - 0.97 * pupil * (1.0 - smoothstep(0.45, 0.75, grey(c.rgb)));
        }
    }
    if (soil > 0.0) {
        // The dust stays on the tips of the hair. The mud covers it all where it is thick; where not, it only fills the wrinkles.
        float film = soil * clamp(0.80 - 0.62 * tall + 0.25 * lump, 0.10, 0.80);
        float covers = mix(soil * (0.36 + 0.52 * tall), mix(film, 0.96, thick), EarthHow.x);
        float how = mix(0.70 + 0.60 * tall, (0.52 + 0.30 * lump + 0.26 * tall + 0.16 * thick + 0.22 * damp) * mix(0.52, 1.0, EarthHow.z) * (1.0 - 0.42 * crack), EarthHow.x);
        c.rgb = mix(c.rgb, Earth.rgb * how, covers);
        wet = max(wet, 0.8 * mud * (1.0 - EarthHow.z));
        furry *= 1.0 - 0.6 * mud * EarthHow.z;
    }
    // Always, or the graphics card would not know how it changes from one pixel to the next.
    if (EarthHow.x > 0.0 && Look.w < 0.5 && high <= 0.0) n = tilt(n, crust.x, crust.y);
    if (Look.z > 0.0) {
        vec4 dirt = texture(Stain, uv);
        float k = dirt.a * Look.z;
        c.rgb = mix(c.rgb, dirt.rgb * (0.75 + 0.5 * tall), k);
        wet = max(wet, k * 0.7);
    }
    float facing = clamp(dot(n, v), 0.0, 1.0);
    c.rgb *= shade * (1.0 - 0.42 * wet * furry);
    vec3 body = c.rgb;
    // In the shade the light has gone through the hair of around: it is warmer, not greyer.
    float day = lit(n, up, 0.18 * furry);
    c.rgb = pow(max(c.rgb, vec3(1e-4)), vec3(1.0 + 0.45 * max(0.0, 1.0 - day) * furry)) * day;
    vec3 half0 = normalize(up + v);
    float sky = smoothstep(-0.25, 0.6, dot(n, up));
    if (furry > 0.0 && dot(t, t) > 0.01) {
        // The light slides along the hair.
        float along = dot(normalize(t), half0), over = sqrt(max(0.0, 1.0 - along * along));
        extra += sqrt(body + 0.002) * (pow(over, 26.0) * 0.075 + pow(over, 90.0) * (0.05 + 0.40 * wet)) * sky * furry;
        // And goes through the tips.
        extra += body * (pow(1.0 - facing, 3.0) * 0.34 * furry * (1.0 - 0.6 * wet));
    }
    if (hair < -0.02 && Look.w < 0.5) {
        float smooth0 = clamp(-hair * 1.6, 0.0, 1.0);
        vec3 r = reflect(-v, n);
        float edge = 0.04 + 0.60 * pow(1.0 - facing, 5.0), world = mix(0.10, 0.85, smoothstep(-0.10, 0.55, r.y));
        extra += vec3(0.86, 0.93, 1.0) * world * edge * mix(0.14, 1.0, eye) * smooth0;
        extra += vec3(1.0, 0.97, 0.90) * pow(max(0.0, dot(n, half0)), mix(40.0, 420.0, eye)) * mix(0.10, 0.9, eye) * smooth0;
    }
    // Fresh mud shines.
    extra += vec3(0.90, 0.95, 1.0) * (pow(max(0.0, dot(n, half0)), 38.0) * 0.20 * mud * (1.0 - EarthHow.z) * sky);
    c.rgb += extra;
    c *= Color;
    vec4 flash = texelFetch(Flash, FlashAt, 0);
    c.rgb = mix(flash.rgb, c.rgb, flash.a);
    c.rgb *= lamp;
    // At the back of the eyes of the animals of the night there is a mirror.
    c.rgb += vec3(0.80, 0.95, 0.40) * (pupil * Look.y * facing * facing);
    result = vec4(mix(c.rgb, FogColor.rgb, misty() * FogColor.a), c.a);
}
