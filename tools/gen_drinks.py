"""Modèles 3D et textures 64x64 des bouteilles (formes réalistes, étiquette avec le nom), verres et flûtes (carrés, creux)."""
import json, os
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'cinematv')
TEX = os.path.join(ROOT, 'textures', 'item', 'drink')
MOD = os.path.join(ROOT, 'models', 'item')

# id: forme, liquide, verre (RGBA), bouchon, étiquette, encre, texte (1 ou 2 lignes)
DRINKS = {
    'whisky':      ('square', (170, 90, 25), (120, 70, 30, 235), (25, 22, 20), (20, 20, 20), (240, 240, 235), ['WHISKY', 'N.7']),
    'vodka':       ('tall', (235, 242, 255), (225, 236, 250, 150), (25, 45, 120), (245, 245, 250), (200, 25, 35), ['VODKA']),
    'rhum':        ('round', (130, 70, 25), (95, 55, 25, 235), (60, 35, 15), (235, 205, 130), (90, 40, 15), ['RHUM']),
    'pastis':      ('tall', (230, 211, 90), (225, 215, 130, 200), (230, 190, 30), (25, 70, 150), (250, 215, 40), ['PASTIS']),
    'biere':       ('beer', (224, 165, 38), (95, 55, 20, 240), (200, 170, 40), (240, 230, 200), (160, 30, 30), ['BIERE']),
    'champagne':   ('champ', (243, 227, 160), (35, 65, 35, 245), (215, 180, 60), (245, 240, 225), (40, 40, 40), ['CHAMP']),
    'jus_orange':  ('pet', (255, 150, 30), (255, 160, 50, 220), (30, 140, 40), (255, 250, 235), (240, 120, 0), ['JUS', 'ORANGE']),
    'jus_pomme':   ('pet', (232, 196, 90), (235, 200, 100, 220), (40, 150, 40), (250, 245, 225), (40, 140, 40), ['JUS', 'POMME']),
    'cola':        ('pet', (55, 25, 12), (60, 28, 14, 235), (210, 20, 25), (215, 20, 28), (255, 255, 255), ['COLA']),
    'soda_orange': ('pet', (255, 122, 0), (255, 130, 20, 225), (20, 60, 160), (20, 70, 170), (255, 140, 0), ['ORANGE']),
    'limonade':    ('pet', (244, 241, 200), (215, 240, 225, 170), (40, 140, 220), (240, 250, 255), (30, 130, 60), ['LIMONADE']),
    'grenadine':   ('round', (200, 16, 46), (190, 20, 45, 235), (240, 240, 240), (250, 235, 235), (190, 15, 40), ['SIROP', 'GRENAD.']),
}

FONT = {  # 3x5
    'A': '010101111101101', 'B': '110101110101110', 'C': '011100100100011', 'D': '110101101101110', 'E': '111100110100111',
    'F': '111100110100100', 'G': '011100101101011', 'H': '101101111101101', 'I': '111010010010111', 'J': '001001001101010',
    'K': '101101110101101', 'L': '100100100100111', 'M': '101111111101101', 'N': '110101101101101', 'O': '010101101101010',
    'P': '110101110100100', 'R': '110101110101101', 'S': '011100010001110', 'T': '111010010010010', 'U': '101101101101111',
    'V': '101101101101010', 'W': '101101111111101', 'Y': '101101010010010', '.': '000000000000010', '7': '111001010010010',
    ' ': '000000000000000',
}


def text(im, s, cx, y, col):
    w = len(s) * 4 - 1
    x = cx - w // 2
    for ch in s:
        g = FONT.get(ch, FONT[' '])
        for i, b in enumerate(g):
            if b == '1':
                im.putpixel((x + i % 3, y + i // 3), col)
        x += 4


def shade(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + tuple(c[3:])


def box(x0, y0, z0, x1, y1, z1, uv, top=None, tex='#0', tint=None, name='p', rot=0, faces=None):
    fs = {}
    for f in faces or ('north', 'south', 'east', 'west', 'up', 'down'):
        fs[f] = {'uv': (top if f in ('up', 'down') and top else uv), 'texture': tex}
        if tint is not None:
            fs[f]['tintindex'] = tint
    e = {'name': name, 'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': fs}
    if rot:
        e['rotation'] = {'angle': rot, 'axis': 'y', 'origin': [8, y0, 8]}
    return e


def round_(r, y0, y1, uv, top, name, tex='#0'):
    """Octogone : un pavé carré et le même tourné de 45°."""
    return [box(8 - r, y0, 8 - r, 8 + r, y1, 8 + r, uv, top, tex, name=name),
            box(8 - r, y0, 8 - r, 8 + r, y1, 8 + r, uv, top, tex, name=name, rot=45)]


def cyl(r, y0, y1, uv, top, name, tex='#0', sides=16):
    """Cylindre à 16 pans : un panneau fin par pan, chacun avec sa tranche de texture,
    pour que l'étiquette fasse le tour (lue en entier de face, répétée au dos).
    Rotations Minecraft limitées à ±22,5/45° : chaque pan est posé sur la face N/E/S/O la plus proche puis tourné."""
    import math
    s = 2 * r * math.tan(math.pi / sides) + 0.02
    t = 0.05
    u0, v0, u1, v1 = uv
    els = []
    for k in range(sides):
        phi = k * 360 / sides                     # depuis le nord, vers l'est
        b = int(round(phi / 90.0)) % 4 * 90       # face de base
        a = phi - b
        if a > 180: a -= 360
        if a < -180: a += 360
        psi = phi if phi <= 180 else phi - 360
        if psi > 90: psi -= 180                   # dos : même étiquette
        elif psi < -90: psi += 180
        f = (90 - psi) / 180.0                    # gauche -> droite vu de face
        w = (u1 - u0) / (sides / 2)
        uc = u0 + (u1 - u0) * f
        ua, ub = max(u0, uc - w / 2), min(u1, uc + w / 2)
        if b == 0:   fr, to, face = [8 - s / 2, y0, 8 - r], [8 + s / 2, y1, 8 - r + t], 'north'
        elif b == 90:  fr, to, face = [8 + r - t, y0, 8 - s / 2], [8 + r, y1, 8 + s / 2], 'east'
        elif b == 180: fr, to, face = [8 - s / 2, y0, 8 + r - t], [8 + s / 2, y1, 8 + r], 'south'
        else:          fr, to, face = [8 - r, y0, 8 - s / 2], [8 - r + t, y1, 8 + s / 2], 'west'
        e = {'name': name, 'from': [round(c, 4) for c in fr], 'to': [round(c, 4) for c in to],
             'faces': {face: {'uv': [round(ua, 4), v0, round(ub, 4), v1], 'texture': tex}}}
        if a:
            # angle Minecraft : positif = sens antihoraire vu du dessus (de l'est vers le nord)
            e['rotation'] = {'angle': -a, 'axis': 'y', 'origin': [8, y0, 8]}
        els.append(e)
    # dessus / dessous : octogone inscrit
    ri = r * math.cos(math.pi / 8) - 0.01
    for rot in (0, 45):
        e = box(8 - ri, y0, 8 - ri, 8 + ri, y1, 8 + ri, uv, top, tex, name=name, rot=rot, faces=('up', 'down'))
        els.append(e)
    return els


def square(r, y0, y1, uv, top, name):
    return [box(8 - r, y0, 8 - r, 8 + r, y1, 8 + r, uv, top, name=name)]


def display(h, gui=1.0, hold=0.6):
    """Objet centré dans l'inventaire, tenu par le milieu, au-dessus de la main."""
    c = h / 2
    return {
        'gui': {'rotation': [20, -40, 0], 'translation': [0, round((8 - c) * gui - 0.5, 2), 0], 'scale': [gui] * 3},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.5] * 3},
        'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]},
        'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, round((8 - c) * hold + 1, 2), 2.5], 'scale': [hold] * 3},
        'thirdperson_lefthand': {'rotation': [0, 0, 0], 'translation': [0, round((8 - c) * hold + 1, 2), 2.5], 'scale': [hold] * 3},
        'firstperson_righthand': {'rotation': [0, -20, 0], 'translation': [0, round((8 - c) * hold + 1, 2), 0], 'scale': [hold] * 3},
        'firstperson_lefthand': {'rotation': [0, 20, 0], 'translation': [0, round((8 - c) * hold + 1, 2), 0], 'scale': [hold] * 3},
        'head': {'rotation': [0, 0, 0], 'translation': [0, 13, 0], 'scale': [1, 1, 1]},
    }


def save_model(name, m):
    with open(os.path.join(MOD, name + '.json'), 'w', encoding='utf-8') as f:
        json.dump(m, f, indent=1)


# ------------------------------------------------------------------ bouteilles
SHAPES = {  # rayon corps, hauteur corps, rayon col, haut du col, hauteur bouchon, rond ?
    'square': (2.5, 8, 0.8, 12, 1.8, False),
    'tall': (2.1, 9, 0.8, 13, 1.4, True),
    'round': (2.4, 8, 0.8, 12, 1.3, True),
    'beer': (1.8, 6.5, 0.7, 11, 0.8, True),
    'champ': (2.4, 8.5, 0.9, 13, 1.8, True),
    'pet': (2.3, 9, 0.9, 11.5, 1.2, True),
}


def bottle_texture(did, empty):
    shape, liquid, glass, cap, label, ink, words = DRINKS[did]
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if empty:
        body = shade(glass, 1.35)[:3] + (110,)
    elif shape in ('champ', 'beer'):
        body = glass  # verre foncé : la boisson ne se voit pas
    else:
        body = tuple((g + l * 2) // 3 for g, l in zip(glass[:3], liquid)) + (glass[3],)
    # corps : px 0..31 x 0..47 (uv 0,0,8,12)
    for y in range(48):
        for x in range(32):
            k = 0.78 + 0.35 * (1 - abs(x - 11) / 20)
            im.putpixel((x, y), shade(body, k))
    d.rectangle([7, 2, 8, 45], fill=(255, 255, 255, 110))
    if shape == 'pet':
        for y in (6, 7, 40, 41):  # nervures de la bouteille plastique
            d.line([0, y, 31, y], fill=shade(body, 0.7))
    # étiquette
    ly0, ly1 = (14, 37) if len(words) > 1 else (16, 33)
    if shape == 'pet':
        ly0, ly1 = 12, 36
    d.rectangle([0, ly0, 31, ly1], fill=label + (255,))
    d.rectangle([0, ly0, 31, ly0], fill=shade(ink + (255,), 0.9))
    d.rectangle([0, ly1, 31, ly1], fill=shade(ink + (255,), 0.9))
    mid = (ly0 + ly1) // 2
    if len(words) == 1:
        text(im, words[0], 16, mid - 2, ink + (255,))
    else:
        text(im, words[0], 16, mid - 6, ink + (255,))
        text(im, words[1], 16, mid + 1, ink + (255,))
    # épaule / col : px 32..47 x 0..31
    for y in range(32):
        for x in range(32, 48):
            im.putpixel((x, y), shade(body, 0.9 + 0.2 * (x % 5 == 1)))
    if shape in ('square', 'tall', 'champ'):
        d.rectangle([32, 20, 47, 27], fill=(cap if shape != 'champ' else (215, 180, 60)) + (255,))  # collerette
    # bouchon : px 48..63 x 0..15
    d.rectangle([48, 0, 63, 15], fill=cap + (255,))
    for x in range(48, 64, 2):
        d.line([x, 0, x, 15], fill=shade(cap + (255,), 0.8))
    # dessus / fond : px 48..63 x 16..31
    d.rectangle([48, 16, 63, 31], fill=shade(body, 0.85))
    d.ellipse([51, 19, 60, 28], fill=shade(body, 1.1))
    return im


def bottle_model(did, empty=False):
    shape = DRINKS[did][0]
    r, h, nr, nt, ch, rnd = SHAPES[shape]
    mk = round_ if rnd else square
    els = []
    els += mk(r, 0, h, [0, 0, 8, 12], [12, 4, 16, 8], 'corps')
    els += mk((r + nr) / 2 + (0.3 if shape == 'pet' else 0), h, h + 1.2, [8, 0, 12, 2], [12, 4, 16, 8], 'epaule')
    els += mk(nr, h + 1.2, nt, [8, 0, 12, 8], [12, 4, 16, 8], 'col')
    els += mk(nr + 0.25, nt, nt + ch, [12, 0, 16, 4], [12, 0, 16, 4], 'bouchon')
    t = 'cinematv:item/drink/bottle_' + did + ('_empty' if empty else '')
    m = {'render_type': 'minecraft:translucent', 'textures': {'0': t, 'particle': t}, 'elements': els,
         'display': display(nt + ch, 1.0, 0.55)}
    if not empty:
        m['overrides'] = [{'predicate': {'cinematv:empty': 1}, 'model': 'cinematv:item/bottle_%s_empty' % did}]
    return m


# ------------------------------------------------------------------ verres (carrés et creux)
def glass_texture():
    im = Image.new('RGBA', (64, 64), (220, 236, 248, 38))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 63, 2], fill=(245, 252, 255, 150))   # bord
    d.rectangle([5, 4, 6, 63], fill=(255, 255, 255, 90))    # reflet
    d.rectangle([32, 32, 63, 63], fill=(210, 228, 242, 120))  # fond épais
    return im


def liquid_texture():
    im = Image.new('RGBA', (64, 64), (255, 255, 255, 205))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 63, 2], fill=(255, 255, 255, 235))
    return im


LEVELS = 4
SIDE = ('north', 'south', 'east', 'west')


def walls(x0, z0, x1, z1, y0, y1, t, name):
    """Quatre parois fines : on voit au travers et dedans."""
    uv = [0, 0, 8, 16]
    rim = [0, 0, 16, 1]
    return [box(x0, y0, z0, x1, y1, z0 + t, uv, rim, name=name),
            box(x0, y0, z1 - t, x1, y1, z1, uv, rim, name=name),
            box(x0, y0, z0 + t, x0 + t, y1, z1 - t, uv, rim, name=name),
            box(x1 - t, y0, z0 + t, x1, y1, z1 - t, uv, rim, name=name)]


def glass_model(level):
    a, b, t, h, base = 5.6, 10.4, 0.35, 5.5, 0.6
    els = [box(a, 0, a, b, base, b, [8, 8, 16, 16], name='fond')]
    els += walls(a, a, b, b, base, h, t, 'paroi')
    if level:
        top = base + (h - 0.5 - base) * level / LEVELS
        els.append(box(a + t, base, a + t, b - t, top, b - t, [0, 0, 16, 16], tex='#1', tint=0, name='boisson'))
    return {'render_type': 'minecraft:translucent',
            'textures': {'0': 'cinematv:item/drink/glass', '1': 'cinematv:item/drink/glass_liquid', 'particle': 'cinematv:item/drink/glass'},
            'elements': els, 'display': display(h, 1.45, 0.6)}


def flute_model(level):
    a, b, t, y0, h = 6.9, 9.1, 0.25, 3.2, 9
    els = [box(6.5, 0, 6.5, 9.5, 0.3, 9.5, [8, 8, 16, 16], name='pied'),
           box(7.75, 0.3, 7.75, 8.25, y0, 8.25, [8, 8, 16, 16], name='tige'),
           box(a, y0, a, b, y0 + 0.3, b, [8, 8, 16, 16], name='fond')]
    els += walls(a, a, b, b, y0 + 0.3, h, t, 'calice')
    if level:
        top = y0 + 0.3 + (h - 0.6 - y0) * level / LEVELS
        els.append(box(a + t, y0 + 0.3, a + t, b - t, top, b - t, [0, 0, 16, 16], tex='#1', tint=0, name='champagne'))
    return {'render_type': 'minecraft:translucent',
            'textures': {'0': 'cinematv:item/drink/flute', '1': 'cinematv:item/drink/flute_liquid', 'particle': 'cinematv:item/drink/flute'},
            'elements': els, 'display': display(h, 1.3, 0.6)}


def overrides(base):
    return [{'predicate': {'cinematv:filled': (i - 0.5) / LEVELS}, 'model': 'cinematv:item/%s_filled_%d' % (base, i)} for i in range(1, LEVELS + 1)]


if __name__ == '__main__':
    for did in DRINKS:
        bottle_texture(did, False).save(os.path.join(TEX, 'bottle_%s.png' % did))
        bottle_texture(did, True).save(os.path.join(TEX, 'bottle_%s_empty.png' % did))
        save_model('bottle_' + did, bottle_model(did))
        save_model('bottle_%s_empty' % did, bottle_model(did, True))
    glass_texture().save(os.path.join(TEX, 'glass.png'))
    glass_texture().save(os.path.join(TEX, 'flute.png'))
    liquid_texture().save(os.path.join(TEX, 'glass_liquid.png'))
    liquid_texture().save(os.path.join(TEX, 'flute_liquid.png'))
    g = glass_model(0); g['overrides'] = overrides('drink_glass'); save_model('drink_glass', g)
    f = flute_model(0); f['overrides'] = overrides('champagne_flute'); save_model('champagne_flute', f)
    for i in range(1, LEVELS + 1):
        save_model('drink_glass_filled_%d' % i, glass_model(i))
        save_model('champagne_flute_filled_%d' % i, flute_model(i))
    print('ok')
