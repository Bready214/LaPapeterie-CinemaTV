"""
Générateur des ressources CinemaTV (textures procédurales, modèles, états de blocs, butins, noms).
Lancer depuis n'importe où :  python tools/gen_assets.py
Ne touche qu'aux fichiers listés ici (les anciens modèles faits à la main ne sont pas régénérés).
"""
import json, math, os, random, struct, zlib

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources')
A = os.path.join(ROOT, 'assets', 'cinematv')
D = os.path.join(ROOT, 'data', 'cinematv')


# ============================================================== PNG

def save_png(name, w, h, px):
    path = os.path.join(A, 'textures', name + '.png')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    raw = bytearray()
    for y in range(h):
        raw.append(0)
        for x in range(w):
            c = px[y * w + x]
            raw += bytes((max(0, min(255, int(c[0]))), max(0, min(255, int(c[1]))), max(0, min(255, int(c[2]))),
                          max(0, min(255, int(c[3]) if len(c) > 3 else 255))))

    def chunk(t, d):
        c = struct.pack('>I', len(d)) + t + d
        return c + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)

    data = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) \
        + chunk(b'IDAT', zlib.compress(bytes(raw), 9)) + chunk(b'IEND', b'')
    open(path, 'wb').write(data)


class Img:
    def __init__(self, w, h, col=(0, 0, 0, 255), seed=1):
        self.w, self.h = w, h
        self.p = [list(col) + ([255] if len(col) == 3 else []) for _ in range(w * h)]
        self.r = random.Random(seed)

    def get(self, x, y):
        return self.p[(y % self.h) * self.w + (x % self.w)]

    def set(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.p[y * self.w + x] = list(c) + ([255] if len(c) == 3 else [])

    def rect(self, x0, y0, x1, y1, c):
        for y in range(max(0, y0), min(self.h, y1)):
            for x in range(max(0, x0), min(self.w, x1)):
                self.set(x, y, c)

    def noise(self, amt, mono=True):
        for c in self.p:
            n = self.r.uniform(-amt, amt)
            for i in range(3):
                c[i] += n if mono else self.r.uniform(-amt, amt)

    def brushed(self, amt, horizontal=True):
        rows = [self.r.uniform(-amt, amt) for _ in range(self.h if horizontal else self.w)]
        for y in range(self.h):
            for x in range(self.w):
                n = rows[y if horizontal else x] + self.r.uniform(-amt / 3, amt / 3)
                c = self.get(x, y)
                for i in range(3):
                    c[i] += n

    def circle(self, cx, cy, r, c, soft=0.0):
        for y in range(self.h):
            for x in range(self.w):
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                if d <= r:
                    if soft > 0 and d > r - soft:
                        k = (r - d) / soft
                        o = self.get(x, y)
                        self.set(x, y, [o[i] * (1 - k) + c[i] * k for i in range(3)] + [255])
                    else:
                        self.set(x, y, c)

    def shade(self, x, y, k):
        c = self.get(x, y)
        for i in range(3):
            c[i] *= k

    def bevel(self, light=1.25, dark=0.65):
        for x in range(self.w):
            self.shade(x, 0, light)
            self.shade(x, self.h - 1, dark)
        for y in range(self.h):
            self.shade(0, y, light)
            self.shade(self.w - 1, y, dark)

    def save(self, name):
        save_png(name, self.w, self.h, self.p)


def screw(img, x, y):
    img.set(x, y, (120, 124, 130))
    img.set(x + 1, y, (70, 72, 78))
    img.set(x, y + 1, (60, 62, 66))
    img.set(x + 1, y + 1, (35, 36, 40))


# ============================================================== textures

def textures():
    # --- appareils (sauf lyre) : peinture époxy noire, alu brossé, verre, grilles
    t = Img(32, 32, (30, 31, 35), 2)
    t.noise(4)
    for k in (10, 21):
        for x in range(32):
            t.shade(x, k, 0.6)
            t.shade(x, k + 1, 1.2)
    for (x, y) in ((2, 2), (28, 2), (2, 28), (28, 28)):
        screw(t, x, y)
    t.bevel(1.4, 0.55)
    t.save('block/fixture_body')

    t = Img(32, 32, (150, 154, 160), 3)
    t.brushed(14)
    t.bevel(1.2, 0.7)
    t.save('block/fixture_metal')

    t = Img(32, 32, (18, 18, 22), 4)
    for y in range(3, 29, 4):
        t.rect(3, y, 29, y + 2, (5, 5, 6))
        t.rect(3, y + 2, 29, y + 3, (48, 50, 56))
    t.noise(2)
    t.bevel(1.3, 0.6)
    t.save('block/fixture_vent')

    t = Img(32, 32, (20, 22, 28), 5)
    t.circle(16, 16, 15, (50, 54, 62))
    t.circle(16, 16, 13, (12, 18, 30))
    for r in (11, 8, 5):
        t.circle(16, 16, r + 0.6, (40, 60, 90))
        t.circle(16, 16, r, (14, 22, 36))
    t.circle(11, 11, 3, (200, 220, 255), 2)
    t.circle(21, 20, 1.5, (120, 150, 200), 1)
    t.save('block/fixture_lens')

    # stroboscope : tube xénon devant un réflecteur strié
    t = Img(32, 32, (190, 196, 205), 6)
    for x in range(32):
        k = 0.75 + 0.35 * math.sin(x * 0.9)
        for y in range(32):
            t.shade(x, y, k)
    t.rect(0, 13, 32, 19, (235, 240, 250))
    t.rect(0, 14, 32, 18, (255, 255, 255))
    t.rect(0, 12, 32, 13, (120, 124, 130))
    t.rect(0, 19, 32, 20, (120, 124, 130))
    t.bevel(1.1, 0.6)
    t.save('block/strobe_face')

    # canon UV : matrice de LED violettes
    t = Img(32, 32, (20, 18, 26), 7)
    for gy in range(4):
        for gx in range(6):
            cx, cy = 3 + gx * 5.2, 4 + gy * 8
            t.circle(cx + 0.5, cy + 0.5, 2.4, (70, 40, 120))
            t.circle(cx + 0.5, cy + 0.5, 1.5, (170, 110, 255))
            t.set(int(cx), int(cy), (235, 215, 255))
    t.bevel(1.3, 0.6)
    t.save('block/uv_led')

    # derby : dôme de lentilles colorées
    t = Img(32, 32, (25, 25, 30), 8)
    cols = [(255, 60, 60), (60, 255, 90), (70, 110, 255), (255, 220, 60), (255, 70, 220), (240, 240, 240)]
    i = 0
    for gy in range(4):
        for gx in range(4):
            c = cols[i % len(cols)]
            i += 1
            cx, cy = 4 + gx * 8, 4 + gy * 8
            t.circle(cx, cy, 3.6, [v * 0.45 for v in c])
            t.circle(cx, cy, 2.6, c)
            t.circle(cx - 1, cy - 1, 1, (255, 255, 255))
    t.save('block/derby_dome')

    # machines à effets : noir + bandes de danger
    t = Img(32, 32, (28, 28, 30), 9)
    t.noise(3)
    for y in range(24, 30):
        for x in range(32):
            if ((x + y) // 3) % 2 == 0:
                t.set(x, y, (230, 180, 20))
    t.bevel(1.3, 0.6)
    t.save('block/fx_body')

    t = Img(16, 16, (60, 60, 64), 10)
    t.circle(8, 8, 7, (110, 112, 118))
    t.circle(8, 8, 5, (20, 20, 22))
    for k in range(-4, 5, 2):
        t.rect(8 + k, 4, 9 + k, 12, (55, 55, 58))
    t.circle(8, 8, 1.5, (190, 90, 30))
    t.save('block/fx_nozzle')

    # --- VIP / décor
    def tufted(name, base, seed):
        t = Img(32, 32, base, seed)
        t.noise(5)
        for gy in range(4):
            for gx in range(4):
                cx, cy = 4 + gx * 8 + (4 if gy % 2 else 0), 4 + gy * 8
                for y in range(32):
                    for x in range(32):
                        d = math.hypot(x - cx, y - cy)
                        if d < 4.5:
                            t.shade(x, y, 0.82 + 0.18 * d / 4.5)
                t.circle(cx, cy, 1.2, [v * 0.4 for v in base])
        t.save(name)

    tufted('block/velvet_purple', (92, 30, 120), 11)
    tufted('block/leather_black', (34, 32, 34), 12)

    def slats(name, wood, seed):
        t = Img(32, 32, wood, seed)
        for x in range(32):
            for y in range(32):
                n = math.sin(y * 0.7 + math.sin(x * 0.3) * 2) * 6 + t.r.uniform(-4, 4)
                c = t.get(x, y)
                for i in range(3):
                    c[i] += n
        t.save(name)

    slats('block/wood_slat_light', (170, 120, 72), 13)
    slats('block/wood_slat_dark', (88, 58, 36), 14)
    t = Img(16, 16, (22, 22, 24), 15)
    t.noise(5)
    t.save('block/felt_black')

    t = Img(16, 16, (236, 238, 240), 16)
    t.noise(3)
    for x in range(16):
        t.shade(x, 0, 1.05)
        t.shade(x, 15, 0.85)
    t.save('block/porcelain')

    t = Img(16, 16, (20, 40, 25), 17)  # bout de bouteille de vin (bouchon au centre)
    t.circle(8, 8, 7.5, (25, 55, 32))
    t.circle(8, 8, 5, (15, 30, 18))
    t.circle(8, 8, 3, (150, 110, 70))
    t.circle(8, 8, 1.5, (120, 85, 50))
    t.circle(5, 5, 1.2, (110, 170, 120))
    t.save('block/wine_end')

    t = Img(16, 16, (220, 235, 245, 110), 18)  # verre de coupe (translucide) avec champagne
    for y in range(16):
        for x in range(16):
            if y > 6:
                t.set(x, y, (235, 205, 120, 170))
            if (x + y) % 7 == 0:
                t.set(x, y, (255, 255, 255, 200))
    t.save('block/champagne_glass')

    # --- tickets
    t = Img(32, 32, (150, 20, 30), 19)
    t.noise(4)
    t.bevel(1.3, 0.6)
    t.save('block/ticket_body')
    t = Img(32, 32, (150, 20, 30), 20)
    t.noise(4)
    t.rect(5, 4, 27, 15, (12, 18, 24))
    t.rect(6, 5, 26, 14, (25, 70, 110))
    for x in range(8, 24):
        t.set(x, 7, (240, 220, 120))
    for x in range(8, 18):
        t.set(x, 10, (200, 230, 255))
    t.rect(10, 19, 22, 21, (10, 10, 10))           # fente de sortie du ticket
    t.rect(22, 24, 27, 29, (200, 170, 50))         # monnayeur (pépites)
    t.rect(23, 25, 26, 28, (60, 45, 10))
    t.bevel(1.3, 0.6)
    t.save('block/ticket_front')

    for name, col in (('scanner_off', (200, 40, 40)), ('scanner_on', (60, 230, 90))):
        t = Img(16, 16, (30, 32, 36), 21)
        t.rect(2, 2, 14, 10, (10, 12, 14))
        t.rect(3, 3, 13, 9, [v * 0.5 for v in col])
        t.rect(4, 5, 12, 7, col)
        t.rect(5, 12, 11, 14, col)
        t.bevel(1.3, 0.6)
        t.save('block/' + name)

    # particule : confetti (papier blanc, teinté par le jeu)
    t = Img(8, 8, (255, 255, 255), 23)
    for x in range(8):
        t.shade(x, 0, 0.85)
        t.shade(x, 7, 0.8)
    t.save('particle/confetti')

    # item : ticket
    t = Img(16, 16, (0, 0, 0, 0), 22)
    t.rect(1, 4, 15, 12, (240, 200, 60))
    t.rect(2, 5, 14, 11, (250, 225, 110))
    for y in range(5, 11, 2):
        t.set(10, y, (160, 120, 30))
    t.rect(3, 6, 9, 7, (170, 40, 40))
    t.rect(3, 8, 8, 9, (120, 90, 40))
    t.save('item/entry_ticket')


# ============================================================== modèles

def el(frm, to, tex, faces=None, rot=None):
    """Élément cubique ; tex = texture pour toutes les faces, ou dict face -> texture."""
    names = ['north', 'south', 'east', 'west', 'up', 'down']
    f = {}
    for n in names:
        t = tex.get(n, tex.get('all')) if isinstance(tex, dict) else tex
        if t is None:
            continue
        f[n] = {'texture': t}
    e = {'from': frm, 'to': to, 'faces': f}
    if rot:
        e['rotation'] = rot
    return e


def model(name, textures, elements, render_type=None, parent='minecraft:block/block'):
    m = {'parent': parent, 'textures': textures, 'elements': elements}
    if render_type:
        m['render_type'] = render_type
    if 'particle' not in textures:
        textures['particle'] = list(textures.values())[0]
    json.dump(m, open(os.path.join(A, 'models', 'block', name + '.json'), 'w'), indent=1)


FIX = {'body': 'cinematv:block/fixture_body', 'metal': 'cinematv:block/fixture_metal', 'vent': 'cinematv:block/fixture_vent',
       'lens': 'cinematv:block/fixture_lens', 'fx': 'cinematv:block/fx_body', 'nozzle': 'cinematv:block/fx_nozzle',
       'chrome': 'cinematv:block/chrome'}


def models():
    # --- nouvelles machines / lumières
    model('flame_machine', dict(FIX), [
        el([3, 0, 3], [13, 7, 13], {'all': '#fx', 'up': '#body'}),
        el([2.5, 0, 2.5], [13.5, 1, 13.5], '#metal'),
        el([6, 7, 6], [10, 8.5, 10], {'all': '#metal', 'up': '#nozzle'}),
        el([5.5, 8.5, 5.5], [10.5, 9, 10.5], {'all': '#metal', 'up': '#nozzle'}),
        el([4, 3, 2.9], [7, 5, 3], '#vent'),
    ])
    model('pyro_fountain', dict(FIX), [
        el([4, 0, 4], [12, 3.5, 12], {'all': '#fx', 'up': '#body'}),
        el([6.5, 3.5, 6.5], [9.5, 5, 9.5], {'all': '#metal', 'up': '#nozzle'}),
    ])
    model('co2_jet', dict(FIX), [
        el([4.5, 0, 4.5], [11.5, 2.5, 11.5], {'all': '#fx', 'up': '#body'}),
        el([7, 2.5, 7], [9, 8, 9], '#chrome'),
        el([6, 8, 6], [10, 10, 10], {'all': '#metal', 'up': '#nozzle'}),
        el([9, 4, 7.5], [11, 5, 8.5], '#chrome'),
    ])
    model('uv_cannon', dict(FIX, led='cinematv:block/uv_led'), [
        el([2, 1.5, 4], [14, 9.5, 12], {'all': '#body', 'north': '#led'}),
        el([1.5, 1, 3.5], [14.5, 1.5, 12.5], '#metal'),
        el([3, 0, 5], [5, 1, 11], '#metal'),
        el([11, 0, 5], [13, 1, 11], '#metal'),
        el([4, 3, 12], [12, 8, 12.3], '#vent'),
    ])
    model('derby_light', dict(FIX, dome='cinematv:block/derby_dome'), [
        el([2, 0, 2], [14, 4, 14], {'all': '#body', 'north': '#vent'}),
        el([4, 4, 4], [12, 8, 12], '#dome'),
        el([5, 8, 5], [11, 9, 11], '#dome'),
    ])
    model('ceiling_laser', dict(FIX), [
        el([3, 0, 3], [13, 4, 13], {'all': '#body', 'north': '#vent', 'south': '#vent'}),
        el([6, 4, 6], [10, 5, 10], {'all': '#metal', 'up': '#lens'}),
        el([2, 0, 7], [3, 3, 9], '#metal'),
        el([13, 0, 7], [14, 3, 9], '#metal'),
    ])

    # --- tickets
    model('ticket_machine', {'body': 'cinematv:block/ticket_body', 'front': 'cinematv:block/ticket_front',
                             'metal': 'cinematv:block/fixture_metal'}, [
        el([2, 0, 2], [14, 16, 14], {'all': '#body', 'north': '#front'}),
        el([1.5, 0, 1.5], [14.5, 1, 14.5], '#metal'),
        el([4, 6, 1.5], [12, 6.5, 2], '#metal'),
    ])
    for on in (False, True):
        model('ticket_scanner' + ('_on' if on else ''), {'metal': 'cinematv:block/fixture_metal', 'body': 'cinematv:block/fixture_body',
                                                          'face': 'cinematv:block/scanner_' + ('on' if on else 'off')}, [
            el([5.5, 0, 5.5], [10.5, 1, 10.5], '#metal'),
            el([7, 1, 7], [9, 12, 9], '#metal'),
            el([5, 12, 4.5], [11, 16, 11], {'all': '#body', 'north': '#face', 'up': '#face'}),
        ])

    # --- décor
    V = {'velvet': 'cinematv:block/velvet_purple', 'leather': 'cinematv:block/leather_black', 'chrome': 'cinematv:block/chrome',
         'gold': 'cinematv:block/gold_foil', 'glass': 'cinematv:block/mirror_glass'}
    sofa = [
        el([0, 0, 0], [16, 3, 13], '#leather'),
        el([0.5, 3, 0.5], [15.5, 7, 12.5], '#velvet'),
        el([0, 0, 12], [16, 16, 16], {'all': '#velvet', 'south': '#leather', 'down': '#leather'}),
        el([1, 0, 1], [2, 0.5, 2], '#gold'), el([14, 0, 1], [15, 0.5, 2], '#gold'),
    ]
    model('vip_sofa', dict(V), sofa)
    model('vip_sofa_end', dict(V), sofa + [el([0, 0, 0], [3, 11, 16], {'all': '#velvet', 'west': '#leather'}),
                                           el([0, 11, 0], [3, 11.5, 16], '#gold')])
    model('vip_table', dict(V), [
        el([4, 0, 4], [12, 1, 12], '#chrome'),
        el([7, 1, 7], [9, 6, 9], '#chrome'),
        el([1, 6, 1], [15, 7, 15], {'all': '#gold', 'up': '#glass', 'down': '#glass'}),
    ])
    model('pole', dict(V), [
        el([5.5, 0, 5.5], [10.5, 0.5, 10.5], '#chrome'),
        el([7, 0, 7], [9, 16, 9], '#chrome'),
    ])
    for name, wood in (('wood_slats', 'wood_slat_light'), ('wood_slats_dark', 'wood_slat_dark')):
        els = [el([0, 0, 15], [16, 16, 16], '#felt')]
        for k in range(5):
            x0 = 0.5 + k * 3.1
            els.append(el([x0, 0, 13.5], [x0 + 2.2, 16, 15], '#wood'))
        model(name, {'felt': 'cinematv:block/felt_black', 'wood': 'cinematv:block/' + wood}, els)
    P = {'porc': 'cinematv:block/porcelain', 'chrome': 'cinematv:block/chrome', 'wood': 'cinematv:block/wood_dark'}
    model('urinal', dict(P), [
        el([3.5, 2, 9], [12.5, 14, 16], '#porc'),
        el([4.5, 2, 7.5], [11.5, 6, 9], '#porc'),
        el([7.5, 14, 13], [8.5, 16, 14], '#chrome'),
    ])
    model('toilet', dict(P), [
        el([5, 0, 5], [11, 5, 11], '#porc'),
        el([4, 5, 1.5], [12, 6.5, 12], '#porc'),
        el([3.5, 6.5, 1], [12.5, 7, 12], '#porc'),
        el([3, 6, 12], [13, 15, 16], '#porc'),
        el([7, 15, 13.5], [9, 15.3, 14.5], '#chrome'),
    ])
    model('sink', dict(P), [
        el([1, 0, 7], [15, 12, 16], '#wood'),
        el([2, 12, 7], [14, 14, 15], '#porc'),
        el([7.5, 14, 13.5], [8.5, 16, 14.5], '#chrome'),
        el([7.5, 15, 11], [8.5, 16, 13.5], '#chrome'),
        el([2, 4, 6.9], [14, 5, 7], '#chrome'),
    ])
    rack = [el([0, 0, 15], [16, 16, 16], '#wood'), el([0, 0, 8], [1, 16, 16], '#wood'), el([15, 0, 8], [16, 16, 16], '#wood')]
    for j in range(3):
        rack.append(el([1, j * 5.3, 8], [15, j * 5.3 + 0.6, 16], '#wood'))
        for i in range(3):
            x0, y0 = 1.6 + i * 4.6, 0.8 + j * 5.3
            rack.append(el([x0, y0, 8.5], [x0 + 3.6, y0 + 3.6, 15], {'all': '#green', 'north': '#end'}))
    model('wine_rack', {'wood': 'cinematv:block/wood_dark', 'green': 'cinematv:block/bottle_green',
                        'end': 'cinematv:block/wine_end'}, rack)
    model('champagne_tower', {'glass': 'cinematv:block/champagne_glass', 'chrome': 'cinematv:block/chrome',
                              'green': 'cinematv:block/bottle_green', 'gold': 'cinematv:block/gold_foil'}, [
        el([2, 0, 2], [14, 0.5, 14], '#chrome'),
        el([2.5, 0.5, 2.5], [13.5, 4, 13.5], '#glass'),
        el([4, 4, 4], [12, 7.5, 12], '#glass'),
        el([5.5, 7.5, 5.5], [10.5, 10.5, 10.5], '#glass'),
        el([7, 10.5, 7], [9, 12, 9], '#glass'),
    ], render_type='minecraft:translucent')
    bottles = [el([1, 0, 5], [15, 0.5, 11], '#chrome')]
    spec = [(1.5, 8, '#green', '#whisky'), (4.3, 10, '#clear', '#vodka'), (7.1, 7, '#brown', '#whisky'),
            (9.9, 9, '#blue', '#vodka'), (12.4, 8.5, '#brown', '#gold')]
    for x0, h, body, label in spec:
        bottles.append(el([x0, 0.5, 6.5], [x0 + 2.2, h * 0.7, 9], {'all': body, 'north': label}))
        bottles.append(el([x0 + 0.6, h * 0.7, 7.2], [x0 + 1.6, h + 1, 8.2], body))
        bottles.append(el([x0 + 0.5, h + 1, 7.1], [x0 + 1.7, h + 1.6, 8.3], '#gold'))
    model('spirits', {'chrome': 'cinematv:block/chrome', 'green': 'cinematv:block/bottle_green', 'clear': 'cinematv:block/bottle_clear',
                      'brown': 'cinematv:block/bottle_brown', 'blue': 'cinematv:block/bottle_blue', 'whisky': 'cinematv:block/label_whisky',
                      'vodka': 'cinematv:block/label_vodka', 'gold': 'cinematv:block/gold_foil'}, bottles)


def retexture_fixtures():
    """Textures plus réalistes pour les appareils (la lyre garde les siennes)."""
    swap = {'body': 'cinematv:block/fixture_body', 'metal': 'cinematv:block/fixture_metal', 'vent': 'cinematv:block/fixture_vent',
            'lens': 'cinematv:block/fixture_lens', 'tube': 'cinematv:block/strobe_face'}
    for name in ('strobe', 'laser', 'smoke_machine', 'confetti_cannon'):
        p = os.path.join(A, 'models', 'block', name + '.json')
        m = json.load(open(p))
        for k, v in swap.items():
            if k in m['textures']:
                m['textures'][k] = v
        m['textures']['particle'] = swap['body']
        json.dump(m, open(p, 'w'), indent=1)
    # néon d'éclairage : simple tube coloré (plus de clips)
    p = os.path.join(A, 'models', 'block', 'neon_tube.json')
    m = json.load(open(p))
    m['elements'] = [e for e in m['elements'] if e['faces'] and list(e['faces'].values())[0]['texture'] == '#tube']
    json.dump(m, open(p, 'w'), indent=1)
    # étagère : bouchons du rang du haut sous le dessus du meuble
    p = os.path.join(A, 'models', 'block', 'bar_shelf.json')
    m = json.load(open(p))
    top = max(e['to'][1] for e in m['elements'])
    if top > 16:  # (sans effet si déjà corrigé)
        k = 3.9 / (top - 12)
        for e in m['elements']:
            if e['from'][1] >= 12 and list(e['faces'].values())[0]['texture'] != '#wood':
                e['from'][1] = round(12 + (e['from'][1] - 12) * k, 3)
                e['to'][1] = round(12 + (e['to'][1] - 12) * k, 3)
    json.dump(m, open(p, 'w'), indent=1)


# ============================================================== états de blocs, items, butins, noms

def facing_variants(model_name, extra=''):
    rots = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    v = {}
    for f, r in rots.items():
        d = {'model': 'cinematv:block/' + model_name}
        if r:
            d['y'] = r
        v['facing=' + f + extra] = d
    return v


def club_multipart(name):
    rots = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    parts = []
    for f, r in rots.items():
        d = {'model': 'cinematv:block/' + name}
        if r:
            d['y'] = r
        parts.append({'when': {'hanging': 'false', 'facing': f}, 'apply': d})
    hang = {'north': 180, 'east': 270, 'south': 0, 'west': 90}
    for f, r in hang.items():
        d = {'model': 'cinematv:block/' + name, 'x': 180}
        if r:
            d['y'] = r
        parts.append({'when': {'hanging': 'true', 'facing': f}, 'apply': d})
    return {'multipart': parts}


CLUB = {'flame_machine': ('Machine à flammes', 'Flame Machine'), 'pyro_fountain': ('Fontaine pyrotechnique', 'Pyro Fountain'),
        'co2_jet': ('Jet de CO2', 'CO2 Jet'), 'uv_cannon': ('Canon UV (lumière noire)', 'UV Cannon'),
        'derby_light': ('Derby (jeu de lumière)', 'Derby Light'), 'ceiling_laser': ('Laser plafond', 'Ceiling Laser')}
DECOR = {'vip_sofa': ('Canapé VIP', 'VIP Sofa'), 'vip_sofa_end': ('Canapé VIP (accoudoir)', 'VIP Sofa (armrest)'),
         'vip_table': ('Table VIP', 'VIP Table'), 'pole': ('Barre de pole dance', 'Dance Pole'),
         'wood_slats': ('Panneau à lattes (clair)', 'Wood Slat Panel (light)'),
         'wood_slats_dark': ('Panneau à lattes (foncé)', 'Wood Slat Panel (dark)'), 'urinal': ('Urinoir', 'Urinal'),
         'toilet': ('Toilettes', 'Toilet'), 'sink': ('Lavabo', 'Sink'), 'wine_rack': ('Casier à vin', 'Wine Rack'),
         'champagne_tower': ('Pyramide de champagne', 'Champagne Tower'), 'spirits': ('Bouteilles de spiritueux', 'Spirits')}
OTHER = {'ticket_machine': ('Distributeur de tickets', 'Ticket Machine'), 'ticket_scanner': ("Scanner d'entrée", 'Ticket Scanner'),
         'video_screen': ('Screen (vidéo DJ)', 'Screen (DJ video)')}


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, 'w', encoding='utf-8'), indent=1, ensure_ascii=False)


def states_items_loot():
    for n in CLUB:
        write(os.path.join(A, 'blockstates', n + '.json'), club_multipart(n))
    for n in DECOR:
        if n in ('vip_sofa', 'vip_sofa_end'):
            continue  # canapés modulaires : états multipart écrits à part (raccords, coins, accoudoirs)
        write(os.path.join(A, 'blockstates', n + '.json'), {'variants': facing_variants(n)})
    write(os.path.join(A, 'blockstates', 'ticket_machine.json'), {'variants': facing_variants('ticket_machine')})
    v = {}
    v.update(facing_variants('ticket_scanner', ',powered=false'))
    v.update(facing_variants('ticket_scanner_on', ',powered=true'))
    write(os.path.join(A, 'blockstates', 'ticket_scanner.json'), {'variants': v})
    for n in list(CLUB) + list(DECOR) + ['ticket_machine', 'ticket_scanner', 'video_screen']:
        write(os.path.join(A, 'models', 'item', n + '.json'), {'parent': 'cinematv:block/' + n})
        write(os.path.join(D, 'loot_tables', 'blocks', n + '.json'), {
            'type': 'minecraft:block',
            'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'cinematv:' + n}],
                       'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    write(os.path.join(A, 'models', 'item', 'entry_ticket.json'),
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'cinematv:item/entry_ticket'}})
    for lang, idx in (('fr_fr', 0), ('en_us', 1)):
        p = os.path.join(A, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        for table in (CLUB, DECOR, OTHER):
            for n, names in table.items():
                d['block.cinematv.' + n] = names[idx]
        d['item.cinematv.entry_ticket'] = "Ticket d'entrée" if idx == 0 else 'Entry Ticket'
        d['block.cinematv.screen'] = 'SmartScreen'
        write(p, d)


def recipe(name, pattern, key, count=1):
    write(os.path.join(D, 'recipes', name + '.json'), {
        'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern,
        'key': {k: {'item': v} for k, v in key.items()}, 'result': {'item': 'cinematv:' + name, 'count': count}})


def recipes():
    I, R, G, B = 'minecraft:iron_ingot', 'minecraft:redstone', 'minecraft:glass_pane', 'minecraft:black_concrete'
    recipe('flame_machine', [' F ', 'IBI', 'IRI'], {'F': 'minecraft:fire_charge', 'I': I, 'B': 'minecraft:blaze_powder', 'R': R})
    recipe('pyro_fountain', [' F ', 'IGI'], {'F': 'minecraft:firework_rocket', 'I': I, 'G': 'minecraft:gunpowder'})
    recipe('co2_jet', [' S ', ' I ', 'IRI'], {'S': 'minecraft:snowball', 'I': I, 'R': R})
    recipe('uv_cannon', ['III', 'APA', 'IRI'], {'I': I, 'A': 'minecraft:amethyst_shard', 'P': 'minecraft:purple_stained_glass', 'R': R})
    recipe('derby_light', [' G ', 'GLG', 'IRI'], {'G': 'minecraft:glass', 'L': 'minecraft:glowstone_dust', 'I': I, 'R': R})
    recipe('ceiling_laser', ['IRI', 'IEI', ' G '], {'I': I, 'R': R, 'E': 'minecraft:emerald', 'G': G})
    recipe('vip_sofa', ['  W', 'WWW', 'LLL'], {'W': 'minecraft:purple_wool', 'L': 'minecraft:leather'}, 2)
    recipe('vip_sofa_end', ['W W', 'WWW', 'LLL'], {'W': 'minecraft:purple_wool', 'L': 'minecraft:leather'}, 2)
    recipe('vip_table', ['GGG', ' I ', ' I '], {'G': G, 'I': I})
    recipe('pole', ['I', 'I', 'I'], {'I': I}, 2)
    recipe('wood_slats', ['P P', 'PWP', 'P P'], {'P': 'minecraft:oak_planks', 'W': 'minecraft:black_wool'}, 4)
    recipe('wood_slats_dark', ['P P', 'PWP', 'P P'], {'P': 'minecraft:dark_oak_planks', 'W': 'minecraft:black_wool'}, 4)
    recipe('urinal', ['Q Q', 'QQQ', ' I '], {'Q': 'minecraft:quartz_block', 'I': I})
    recipe('toilet', ['  Q', 'QQQ', ' Q '], {'Q': 'minecraft:quartz_block'})
    recipe('sink', ['IQI', 'PPP'], {'I': I, 'Q': 'minecraft:quartz_block', 'P': 'minecraft:dark_oak_planks'})
    recipe('wine_rack', ['PBP', 'PBP', 'PBP'], {'P': 'minecraft:dark_oak_planks', 'B': 'minecraft:glass_bottle'})
    recipe('champagne_tower', [' B ', 'BBB'], {'B': 'minecraft:glass_bottle'})
    recipe('spirits', ['BBB'], {'B': 'minecraft:glass_bottle'})
    recipe('ticket_machine', ['IGI', 'IRI', 'IPI'], {'I': I, 'G': G, 'R': R, 'P': 'minecraft:paper'})
    recipe('ticket_scanner', [' G ', ' I ', ' I '], {'G': 'minecraft:observer', 'I': I})
    recipe('video_screen', ['BBB', 'BGB', 'BRB'], {'B': B, 'G': G, 'R': R})


TABLETOP = ['bottles', 'champagne_bucket', 'cocktails', 'spirits', 'champagne_tower']


def tabletop_variants():
    """Objets de table : variante "posée sur une table VIP" descendue de 9 px (plateau à 7 px)."""
    for n in TABLETOP:
        m = json.load(open(os.path.join(A, 'models', 'block', n + '.json')))
        for e in m['elements']:
            e['from'][1] -= 9
            e['to'][1] -= 9
            if 'rotation' in e and 'origin' in e['rotation']:
                e['rotation']['origin'][1] -= 9
        json.dump(m, open(os.path.join(A, 'models', 'block', n + '_low.json'), 'w'), indent=1)
        v = {}
        v.update(facing_variants(n, ',on_table=false'))
        v.update(facing_variants(n + '_low', ',on_table=true'))
        write(os.path.join(A, 'blockstates', n + '.json'), {'variants': v})


def neon_logo():
    model('neon_logo', {'metal': 'cinematv:block/fixture_metal', 'body': 'cinematv:block/fixture_body'}, [
        el([5, 7, 15.5], [11, 9, 16], '#metal'),
        el([7, 5, 15.5], [9, 11, 16], '#metal'),
    ])
    write(os.path.join(A, 'blockstates', 'neon_logo.json'), club_multipart('neon_logo'))
    write(os.path.join(A, 'models', 'item', 'neon_logo.json'), {'parent': 'cinematv:block/neon_sign'})
    write(os.path.join(D, 'loot_tables', 'blocks', 'neon_logo.json'), {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'cinematv:neon_logo'}],
                   'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    for lang, name in (('fr_fr', 'Néon logo'), ('en_us', 'Neon Logo')):
        p = os.path.join(A, 'lang', lang + '.json')
        d = json.load(open(p, encoding='utf-8'))
        d['block.cinematv.neon_logo'] = name
        write(p, d)
    recipe('neon_logo', [' G ', 'GRG', ' G '], {'G': 'minecraft:glass_pane', 'R': 'minecraft:glowstone_dust'})


if __name__ == '__main__':
    textures()
    models()
    retexture_fixtures()
    states_items_loot()
    recipes()
    tabletop_variants()
    neon_logo()
    print('ressources générées')
