/* Fills quads with their pictures: perspective, a depth for every pixel, the light given at the corners. Called by scene.py.
   cc -O3 -march=native -ffast-math -shared -fPIC raster.c -o raster.so -lm */
#include <math.h>
#include <stdint.h>
#include <string.h>

typedef struct { float x, y, z, u, v, r, g, b; } V;
#define NEAR 0.05f

static void tri(int W, int H, float *zb, float *col, V a, V b, V c, const uint8_t *t, int tw, int th, float f, int pass)
{
    /* view space, z forward; first what is behind the eye is cut off */
    V in[4], p[3] = {a, b, c}; int n = 0;
    for (int i = 0; i < 3; i++) {
        V s = p[i], e = p[(i + 1) % 3];
        int si = s.z > NEAR, ei = e.z > NEAR;
        if (si) in[n++] = s;
        if (si != ei) {
            float k = (NEAR - s.z) / (e.z - s.z); V m;
            float *q = (float *)&m, *qs = (float *)&s, *qe = (float *)&e;
            for (int j = 0; j < 8; j++) q[j] = qs[j] + (qe[j] - qs[j]) * k;
            in[n++] = m;
        }
    }
    for (int k = 1; k + 1 < n; k++) {
        V q[3] = {in[0], in[k], in[k + 1]}; float X[3], Y[3], w[3];
        for (int i = 0; i < 3; i++) { w[i] = 1.0f / q[i].z; X[i] = W * 0.5f + q[i].x * w[i] * f; Y[i] = H * 0.5f - q[i].y * w[i] * f; }
        float det = (X[1] - X[0]) * (Y[2] - Y[0]) - (X[2] - X[0]) * (Y[1] - Y[0]);
        if (fabsf(det) < 1e-9f) continue;
        float mx = fminf(X[0], fminf(X[1], X[2])), Mx = fmaxf(X[0], fmaxf(X[1], X[2])), my = fminf(Y[0], fminf(Y[1], Y[2])), My = fmaxf(Y[0], fmaxf(Y[1], Y[2]));
        if (Mx < 0 || My < 0 || mx > W || my > H) continue;
        int x0 = (int)fmaxf(0, floorf(mx)), x1 = (int)fminf(W - 1, ceilf(Mx)), y0 = (int)fmaxf(0, floorf(my)), y1 = (int)fminf(H - 1, ceilf(My));
        float inv = 1.0f / det;
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            float px = x + 0.5f, py = y + 0.5f;
            float l1 = ((px - X[0]) * (Y[2] - Y[0]) - (X[2] - X[0]) * (py - Y[0])) * inv, l2 = ((X[1] - X[0]) * (py - Y[0]) - (px - X[0]) * (Y[1] - Y[0])) * inv, l0 = 1.0f - l1 - l2;
            if (l0 < -1e-5f || l1 < -1e-5f || l2 < -1e-5f) continue;
            float iw = l0 * w[0] + l1 * w[1] + l2 * w[2], z = 1.0f / iw;
            int i = y * W + x;
            if (z >= zb[i]) continue;
            float k0 = l0 * w[0] * z, k1 = l1 * w[1] * z, k2 = l2 * w[2] * z;
            float u = k0 * q[0].u + k1 * q[1].u + k2 * q[2].u, v = k0 * q[0].v + k1 * q[1].v + k2 * q[2].v;
            int tx = (int)floorf(u * tw), ty = (int)floorf(v * th);
            tx = tx < 0 ? 0 : tx >= tw ? tw - 1 : tx; ty = ty < 0 ? 0 : ty >= th ? th - 1 : ty;
            const uint8_t *c4 = t + (ty * tw + tx) * 4;
            if (c4[3] < 26) continue;
            int clear = c4[3] < 230;
            if (clear != pass) continue;
            float A = clear ? c4[3] / 255.0f : 1.0f;
            float R = (k0 * q[0].r + k1 * q[1].r + k2 * q[2].r) * c4[0], G = (k0 * q[0].g + k1 * q[1].g + k2 * q[2].g) * c4[1], B = (k0 * q[0].b + k1 * q[1].b + k2 * q[2].b) * c4[2];
            col[i * 3] += (R - col[i * 3]) * A; col[i * 3 + 1] += (G - col[i * 3 + 1]) * A; col[i * 3 + 2] += (B - col[i * 3 + 2]) * A;
            if (!clear) zb[i] = z;
        }
    }
}

/* P: n quads of 4 corners (round), in view space; UV; L: light, rgb at each corner; T: which picture; at: where each picture begins, its width and height */
void fill(int W, int H, float *zb, float *col, int n, const float *P, const float *UV, const float *L, const int32_t *T, const uint8_t *px, const int64_t *at, float f, int pass)
{
    for (int i = 0; i < n; i++) {
        const float *p = P + i * 12, *q = UV + i * 8, *l = L + i * 12; const int64_t *t = at + T[i] * 3;
        if (p[2] <= NEAR && p[5] <= NEAR && p[8] <= NEAR && p[11] <= NEAR) continue;
        V v[4];
        for (int k = 0; k < 4; k++) v[k] = (V){p[k * 3], p[k * 3 + 1], p[k * 3 + 2], q[k * 2], q[k * 2 + 1], l[k * 3], l[k * 3 + 1], l[k * 3 + 2]};
        tri(W, H, zb, col, v[0], v[1], v[2], px + t[0], (int)t[1], (int)t[2], f, pass);
        tri(W, H, zb, col, v[0], v[2], v[3], px + t[0], (int)t[1], (int)t[2], f, pass);
    }
}
