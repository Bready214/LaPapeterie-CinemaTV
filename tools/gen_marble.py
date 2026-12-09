"""Textures de marbre du comptoir (blanc et noir), tuilables.
512x512 pour la qualité « realistic », puis réduites : very_high 256, high 128, base 64, low 32.
Lancer depuis la racine du repo : python tools/gen_marble.py"""
import math, random
from PIL import Image, ImageFilter

N = 512
SIZES = {"lapapeterie_quality/realistic/": 512, "lapapeterie_quality/very_high/": 256,
         "lapapeterie_quality/high/": 128, "": 64, "lapapeterie_quality/low/": 32}


def noise(seed, octaves=6):
    """Bruit fractal périodique (se raccorde sur les bords)."""
    rnd = random.Random(seed)
    out = [[0.0] * N for _ in range(N)]
    amp, total = 1.0, 0.0
    for o in range(octaves):
        g = 4 << o
        grid = [[rnd.random() for _ in range(g)] for _ in range(g)]
        cell = N / g
        for y in range(N):
            fy = y / cell; iy = int(fy); ty = fy - iy; ty = ty * ty * (3 - 2 * ty)
            r0, r1 = grid[iy % g], grid[(iy + 1) % g]
            row = out[y]
            for x in range(N):
                fx = x / cell; ix = int(fx); tx = fx - ix; tx = tx * tx * (3 - 2 * tx)
                a = r0[ix % g] + (r0[(ix + 1) % g] - r0[ix % g]) * tx
                b = r1[ix % g] + (r1[(ix + 1) % g] - r1[ix % g]) * tx
                row[x] += (a + (b - a) * ty) * amp
        total += amp
        amp *= 0.5
    return [[v / total for v in r] for r in out]


def marble(seed, base, vein, fine, cloud):
    t, t2, c = noise(seed), noise(seed + 7), noise(seed + 13, 4)
    img = Image.new("RGB", (N, N))
    px = img.load()
    for y in range(N):
        for x in range(N):
            # veines principales (diagonales, 2 périodes -> tuilable) et fines veines secondaires
            u = 2 * math.pi * (x + y) / N
            v1 = abs(math.sin(u * 2 + t[y][x] * 11.0))
            v2 = abs(math.sin(2 * math.pi * (x - 2 * y) / N * 3 + t2[y][x] * 16.0))
            main = max(0.0, 1 - v1 / 0.07) ** 1.6
            thin = max(0.0, 1 - v2 / 0.025) * 0.55
            cl = (c[y][x] - 0.5) * cloud
            halo = max(0.0, 1 - v1 / 0.3) ** 3 * 0.3  # voile diffus autour des grandes veines
            k = min(1.0, main + thin + halo)
            col = [base[i] + cl * 255 for i in range(3)]
            col = [col[i] + (vein[i] - col[i]) * k for i in range(3)]
            if fine and k < 0.05 and (t2[y][x] * 1000) % 1 < 0.004:  # paillettes
                col = [col[i] + (fine[i] - col[i]) * 0.8 for i in range(3)]
            px[x, y] = tuple(max(0, min(255, int(v))) for v in col)
    return img.filter(ImageFilter.GaussianBlur(0.6))


def save(img, name):
    for root, s in SIZES.items():
        for side in ("src/main/resources/", "fabric/src/main/resources/"):
            p = side + root + "assets/cinematv/textures/block/" + name + ".png"
            img.resize((s, s), Image.LANCZOS).save(p)


save(marble(1, (232, 230, 226), (110, 112, 118), None, 0.22), "marble_white")
save(marble(2, (22, 22, 24), (222, 220, 214), (200, 170, 90), 0.08), "marble_black")
