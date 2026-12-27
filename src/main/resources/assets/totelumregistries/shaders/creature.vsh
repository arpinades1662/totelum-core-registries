#version 330

// BLOCKS: from 1.21.6 on, the game keeps the projection, the lamps and the fog in the graphics card, for all its programs.
// DEVICE: from 26.2 on it may be drawing without OpenGL, and then everything comes in blocks and each thing says its place.
#ifdef DEVICE
#extension GL_ARB_separate_shader_objects : require
#define AT(n) layout(location = n)
#else
#define AT(n)
#endif
#ifdef VULKAN
#define LAYER gl_InstanceIndex
#else
#define LAYER gl_InstanceID
#endif

AT(0) in vec3 Position;
AT(1) in vec4 Normal;
AT(2) in vec2 Uv;
AT(3) in vec4 Tint;
AT(4) in uvec4 Bone;
AT(5) in vec4 Weight;
// Direction of the hair along the skin, and its length; negative, bare and wet.
AT(6) in vec4 Hair;

#ifdef BLOCKS
layout(std140) uniform Projection {
    mat4 Proj;
};
#else
uniform mat4 Proj;
#endif
#ifdef DEVICE
// These two are the same in the other half.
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
uniform mat4 View;
uniform mat4 Pose;
uniform mat3 Turn;
// Three rows per bone.
uniform vec4 Bones[216];
// Blocks of the longest hair, how much it lies down, and how many layers of fur.
uniform vec3 Fur;
uniform vec3 Sway;
// Where the earth on the coat came from; and how wet it is, and how many of its patches fit in a block.
uniform vec4 Earth;
uniform vec3 EarthFrom;
uniform vec3 EarthHow;
#endif

AT(0) out vec3 at;
AT(1) out vec3 side;
AT(2) out vec3 comb;
AT(3) out vec2 uv;
AT(4) out vec4 tint;
// From 0, the skin, to 1, the tips.
AT(5) out float high;
AT(6) out float hair;
// The place on the mesh at rest, where the earth stays while the body moves, and how easily it gets dirty there.
AT(7) out vec4 rest;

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

void main() {
    ivec4 b = ivec4(Bone) * 3;
    vec4 r0 = Bones[b.x] * Weight.x + Bones[b.y] * Weight.y + Bones[b.z] * Weight.z + Bones[b.w] * Weight.w;
    vec4 r1 = Bones[b.x + 1] * Weight.x + Bones[b.y + 1] * Weight.y + Bones[b.z + 1] * Weight.z + Bones[b.w + 1] * Weight.w;
    vec4 r2 = Bones[b.x + 2] * Weight.x + Bones[b.y + 2] * Weight.y + Bones[b.z + 2] * Weight.z + Bones[b.w + 2] * Weight.w;
    vec4 p = vec4(Position, 1.0);
    vec3 q = vec3(dot(r0, p), dot(r1, p), dot(r2, p));
    vec3 n = normalize(vec3(dot(r0.xyz, Normal.xyz), dot(r1.xyz, Normal.xyz), dot(r2.xyz, Normal.xyz)));
    vec3 h = vec3(dot(r0.xyz, Hair.xyz), dot(r1.xyz, Hair.xyz), dot(r2.xyz, Hair.xyz));
    high = 0.0;
    if (LAYER > 0) {
        high = float(LAYER) / Fur.z;
        float l = max(Hair.w, 0.0);
        q += (n * (high * (1.0 - 0.62 * Fur.y)) + h * (pow(high, 1.4) * Fur.y)) * (l * Fur.x) + Sway * (l * high * high);
    }
    vec4 c = Pose * vec4(q, 1.0);
    gl_Position = Proj * View * c;
    at = c.xyz;
    side = Turn * n;
    comb = Turn * h;
    uv = Uv;
    tint = Tint;
    hair = Hair.w;
    vec3 r = Position * EarthHow.y;
    // Turned, so that both do not line up.
    rest = vec4(r, 0.0);
    if (Earth.a > 0.0) rest.w = dot(Normal.xyz, EarthFrom) + 0.50 * patches(r) + 0.28 * patches(vec3(0.8 * r.x - 0.6 * r.y, 0.48 * r.x + 0.64 * r.y - 0.6 * r.z, 0.36 * r.x + 0.48 * r.y + 0.8 * r.z) * 2.7 + 17.3);
}
