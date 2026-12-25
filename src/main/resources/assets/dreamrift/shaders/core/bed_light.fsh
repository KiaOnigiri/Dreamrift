#version 150

// Light, and shadow, laid on what has already been drawn: the picture of how far everything is tells where every spot of it is, and so how much
// of a light falls there.
uniform sampler2D Sampler0; // how far everything is
uniform sampler2D Sampler1; // the window: red where light comes through it, green the branches that stand before it
uniform mat4 Back;          // from the screen to the world, as seen from the eye
uniform int Kind;           // 0 a torch, 1 a light that comes in by the window, 2 the strip from the door, as it stands in the air, 3 shadows, 4 a lamp that shines to all sides
uniform vec4 Place;         // where the light is, seen from the eye; w how far it reaches. For the strip: where the eye is in the room; w how open the door is
uniform vec4 Way;           // where a torch points; w the cosine of half its width. For shadows: x how soon they fade
uniform vec4 Frame;         // the window: x from, x to, y from, y to, seen from the eye. For a torch: how much lower it is held than it seems to be, for shadows
uniform vec4 Tint;          // its colour; a how strong it is
uniform vec4 Sway;          // x how far the wall with the window is; y, z how the branches have moved; w how dark they are

// who stands there, two in each: where their feet are, w how tall; where the lamp hangs in whose light they stand, w what sort of a figure
// (0 round, 1 somebody, 2 something with ears) * 64 + half the width * 16 + how plain the shadow is
uniform mat4 CastA;
uniform mat4 CastB;
uniform mat4 CastC;
uniform mat4 CastD;
uniform int Casts;          // how many
uniform int Skip;           // whoever holds the torch

in vec2 texCoord0;
out vec4 fragColor;

float grain(vec2 p) {
    return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
}

float hash(vec3 p) {
    p = fract(p * 0.3183099 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float smoke(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x), mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x), mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

vec4 who(int i, int part) {
    int c = (i - i / 2 * 2) * 2 + part;
    return i < 2 ? CastA[c] : i < 4 ? CastB[c] : i < 6 ? CastC[c] : CastD[c];
}

float box(vec2 p, vec2 c, vec2 b) {
    vec2 q = abs(p - c) - b;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0);
}

float limb(vec2 p, vec2 a, vec2 b, float r0, float r1) {
    vec2 d = b - a;
    float t = clamp(dot(p - a, d) / dot(d, d), 0.0, 1.0);
    return length(p - a - d * t) - mix(r0, r1, t);
}

// two shapes become one, with no seam between them
float melt(float a, float b, float soft) {
    float t = clamp(0.5 + 0.5 * (b - a) / soft, 0.0, 1.0);
    return mix(b, a, t) - soft * t * (1.0 - t);
}

// how far a spot is outside of a figure that stands at nought; less than nothing within
float figure(vec2 p, float kind, float w, float h, float soft) {
    p.x = abs(p.x);
    if (kind == 1.0) {
        p *= 1.8 / h;
        float legs = box(p, vec2(0.125, 0.36), vec2(0.095, 0.40)), body = box(p, vec2(0.0, 1.09), vec2(0.23, 0.36));
        float arms = limb(p, vec2(0.29, 1.36), vec2(0.37, 0.76), 0.11, 0.08), head = length(p - vec2(0.0, 1.62)) - 0.26;
        return melt(melt(legs, body, soft), melt(arms, head, soft), soft) * h / 1.8;
    }
    vec2 r = vec2(w, h * 0.52), q = p - vec2(0.0, h * 0.45);
    float d = (length(q / r) - 1.0) * min(r.x, r.y);
    if (kind == 2.0) {
        // whatever it is, its shadow has ears
        d = melt(d, limb(p, vec2(w * 0.42, h * 0.72), vec2(w * 0.74, h * 1.36), w * 0.24, w * 0.04), soft);
    }
    return d;
}

// how much of a light is kept from a place by one who stands in its way
float kept(vec3 from, vec3 at, vec4 feet, float kind, float w) {
    vec3 ray = at - from;
    float q = dot(ray.xz, ray.xz), t = dot(feet.xz - from.xz, ray.xz) / max(q, 0.00001);
    if (t <= 0.0 || t >= 1.0) {
        return 0.0;
    }
    q = sqrt(q);
    vec3 p = from + ray * t;
    vec2 on = vec2(dot(p.xz - feet.xz, vec2(-ray.z, ray.x) / q), p.y - feet.y);
    // its edge is the softer the farther off it falls; and nobody darkens themselves
    float soft = 0.03 + 0.34 * (1.0 - t);
    return (1.0 - smoothstep(-soft, soft, figure(on, kind, w, feet.w, 0.03 + soft * 0.5))) * smoothstep(-0.30, 0.02, on.y) * smoothstep(w * 0.7, w * 1.15, (1.0 - t) * q);
}

float hidden(vec3 from, vec3 at) {
    float most = 0.0;
    for (int i = 0; i < Casts; i++) {
        if (i != Skip) {
            vec4 what = who(i, 1);
            float kind = floor(what.w / 64.0);
            most = max(most, kept(from, at, who(i, 0), kind, floor(what.w - kind * 64.0) / 16.0));
        }
    }
    return most;
}

void main() {
    float depth = texture(Sampler0, texCoord0).r;
    vec4 h = Back * vec4(vec3(texCoord0, depth) * 2.0 - 1.0, 1.0);
    vec3 at = h.xyz / h.w;

    if (Kind == 2) {
        // the air in the strip shines: more by the door, less the higher and the farther
        float far = min(length(at), 230.0);
        vec3 way = at / max(length(at), 0.001);
        float open = Place.w, sum = 0.0, step_ = far / 26.0, t = step_ * grain(gl_FragCoord.xy);
        for (int i = 0; i < 26; i++) {
            vec3 p = Place.xyz + way * t;
            float gone = 200.0 - p.x;
            float north = 177.0 - gone * 0.355, south = 177.0 + 15.0 * open - gone * (0.355 - 0.12 * open);
            float soft = 0.7 + gone * 0.012;
            if (p.x > 0.0 && p.x < 201.0 && p.y > 0.0 && p.y < 100.0) {
                float inside = smoothstep(north - soft, north + soft, p.z) * (1.0 - smoothstep(south - soft, south + soft, p.z));
                float thick = 0.55 + 0.9 * smoke(p * 0.09 + vec3(0.0, -Sway.x * 0.35, Sway.x * 0.2));
                sum += inside * thick * exp(-p.y * 0.022) * (0.45 + 0.55 * p.x / 200.0) * step_;
            }
            t += step_;
        }
        float lit = 1.0 - exp(-sum * 0.020);
        fragColor = vec4(Tint.rgb * Tint.a * lit, 1.0);
        return;
    }

    if (depth >= 0.99999) {
        discard;
    }
    vec3 n = normalize(cross(dFdx(at), dFdy(at)));
    if (dot(n, at) > 0.0) {
        n = -n;
    }
    if (Kind == 3) {
        float dark = 0.0;
        for (int i = 0; i < Casts; i++) {
            vec4 feet = who(i, 0), lamp = who(i, 1);
            float plain = fract(lamp.w), kind = floor(lamp.w / 64.0);
            if (plain > 0.005) {
                float s = kept(lamp.xyz, at, feet, kind, floor(lamp.w - kind * 64.0) / 16.0) * plain;
                if (s > 0.0) {
                    dark = max(dark, s / (1.0 + length(at.xz - feet.xz) * Way.x) * smoothstep(-0.04, 0.10, dot(n, normalize(lamp.xyz - at))));
                }
            }
        }
        if (dark < 0.004) {
            discard;
        }
        fragColor = vec4(vec3(1.0, 0.97, 0.86) * dark, 1.0);
        return;
    }

    vec3 to = Place.xyz - at;
    float far = length(to);
    vec3 l = to / max(far, 0.0001);
    float facing = dot(n, l), lit;
    if (Kind == 0) {
        float c = clamp(dot(-l, Way.xyz), -1.0, 1.0);
        float q = acos(c) / acos(Way.w), near = far / Place.w;
        // a bright middle, a paler round, a ring at its rim as cheap torches have, and a little that is spilt beside it
        float spot = (1.0 - smoothstep(0.80, 1.02, q)) * (0.46 + 0.62 * (1.0 - smoothstep(0.0, 0.70, q))) + 0.11 * exp(-pow((q - 0.84) / 0.07, 2.0)) + 0.07 * exp(-q * 0.9);
        lit = spot * clamp(1.0 - near * near, 0.0, 1.0) / (0.62 + 1.5 * near) * (0.38 + 0.62 * clamp(facing * 1.7, 0.0, 1.0));
        if (lit > 0.003) {
            lit *= 1.0 - 0.94 * hidden(Place.xyz + Frame.xyz, at);
        }
    } else if (Kind == 4) {
        float near = clamp(1.0 - far / Place.w, 0.0, 1.0);
        // (right by the lamp everything is bright and warm as it is: this is for what lies farther off and would be blue)
        lit = near * near * mix(0.10, 1.0, smoothstep(2.0, 20.0, far)) * (0.35 + 0.65 * clamp(facing * 2.2 + 0.1, 0.0, 1.0));
        if (lit < 0.003) {
            discard;
        }
        lit *= 1.0 - 0.8 * hidden(Place.xyz + Frame.xyz, at);
        // (what it falls on turns to its colour: a part of what was there is taken away before the light is laid on)
        fragColor = vec4(Tint.rgb * lit, Tint.a * lit);
        return;
    } else {
        // the ray from the light to this place goes through the wall where the window is, or it does not
        vec3 ray = at - Place.xyz;
        float t = (Sway.x - Place.z) / ray.z;
        if (ray.z <= 0.0 || t <= 0.0 || t >= 1.0) {
            discard;
        }
        vec2 w = Place.xy + ray.xy * t;
        vec2 uv = vec2((w.x - Frame.x) / (Frame.y - Frame.x), 1.0 - (w.y - Frame.z) / (Frame.w - Frame.z));
        if (uv.x <= 0.0 || uv.y <= 0.0 || uv.x >= 1.0 || uv.y >= 1.0) {
            discard;
        }
        float pane = texture(Sampler1, uv).r;
        float twig = texture(Sampler1, clamp(uv + Sway.yz, 0.01, 0.99)).g;
        lit = pane * (1.0 - twig * Sway.w) * clamp(facing * 2.4, 0.0, 1.0);
        if (lit > 0.003) {
            lit *= 1.0 - 0.9 * hidden(Place.xyz, at);
        }
    }
    fragColor = vec4(Tint.rgb * Tint.a * lit, 1.0);
}
