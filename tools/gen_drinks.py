"""Modèles 3D ronds (octogones) et textures 64x64 des bouteilles, verres et flûtes de CinemaTV."""
import json, os, sys, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'cinematv')
TEX = os.path.join(ROOT, 'textures', 'item', 'drink')
MOD = os.path.join(ROOT, 'models', 'item')

DRINKS = {  # id: (couleur boisson, verre de bouteille RGBA, bouchon, étiquette)
    'vodka': ((232, 242, 255), (225, 238, 255, 110), (200, 30, 40), (245, 245, 250)),
    'whisky': ((184, 101, 27), (190, 120, 50, 150), (40, 30, 25), (235, 220, 180)),
    'rhum': ((138, 74, 28), (120, 70, 35, 170), (90, 50, 20), (230, 200, 120)),
    'pastis': ((230, 211, 90), (235, 220, 120, 140), (230, 190, 30), (30, 70, 150)),
    'biere': ((224, 165, 38), (110, 60, 20, 200), (200, 170, 40), (240, 230, 200)),
    'champagne': ((243, 227, 160), (40, 70, 35, 215), (210, 175, 60), (245, 240, 225)),
    'jus_orange': ((255, 154, 31), (255, 160, 50, 170), (30, 140, 40), (255, 250, 235)),
    'jus_pomme': ((232, 196, 90), (235, 200, 100, 160), (40, 150, 40), (250, 245, 225)),
    'cola': ((59, 30, 16), (70, 35, 20, 210), (200, 20, 20), (210, 20, 25)),
    'soda_orange': ((255, 122, 0), (255, 130, 20, 180), (20, 60, 160), (20, 70, 170)),
    'limonade': ((244, 241, 200), (225, 240, 230, 120), (40, 140, 220), (240, 250, 255)),
    'grenadine': ((200, 16, 46), (200, 20, 50, 200), (240, 240, 240), (250, 235, 235)),
}

S = 4  # 64 px / 16 unités


def octa(x0, y0, z0, x1, y1, z1, uv_side, uv_top, uv_bot, tex='#0', tint=None, name='p'):
    """Presque un cylindre : le même pavé tourné de 0, 22,5, 45 et -22,5° (contour à 16 pointes, écart < 8 %)."""
    out = []
    for rot in (0, 22.5, 45, -22.5):
        faces = {}
        for f in ('north', 'south', 'east', 'west'):
            faces[f] = {'uv': uv_side, 'texture': tex}
        faces['up'] = {'uv': uv_top, 'texture': tex}
        faces['down'] = {'uv': uv_bot, 'texture': tex}
        if tint is not None:
            for v in faces.values():
                v['tintindex'] = tint
        cx, cz = (x0 + x1) / 2, (z0 + z1) / 2
        # le pavé tourné est un peu réduit pour que les deux forment un octogone régulier
        k = 1.0 if rot == 0 else 1.0
        e = {'name': name, 'from': [round(cx - (cx - x0) * k, 3), y0, round(cz - (cz - z0) * k, 3)],
             'to': [round(cx + (x1 - cx) * k, 3), y1, round(cz + (z1 - cz) * k, 3)], 'faces': faces}
        if rot:
            e['rotation'] = {'angle': rot, 'axis': 'y', 'origin': [cx, y0, cz]}
        out.append(e)
    return out


def cyl(r, y0, y1, uv_side, uv_top, uv_bot, tint=None, name='p', c=8.0):
    return octa(c - r, y0, c - r, c + r, y1, c + r, uv_side, uv_top, uv_bot, tint=tint, name=name)


def display(scale_gui=1.0, lift=0):
    return {
        'gui': {'rotation': [15, -30, 0], 'translation': [0, -1 + lift, 0], 'scale': [scale_gui] * 3},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.6] * 3},
        'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]},
        'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 1.5, 1.5], 'scale': [0.6] * 3},
        'thirdperson_lefthand': {'rotation': [0, 0, 0], 'translation': [0, 1.5, 1.5], 'scale': [0.6] * 3},
        'firstperson_righthand': {'rotation': [0, -20, 0], 'translation': [0, 2, 0], 'scale': [0.6] * 3},
        'firstperson_lefthand': {'rotation': [0, 20, 0], 'translation': [0, 2, 0], 'scale': [0.6] * 3},
        'head': {'rotation': [0, 0, 0], 'translation': [0, 13, 0], 'scale': [1, 1, 1]},
    }


def save_model(name, m):
    with open(os.path.join(MOD, name + '.json'), 'w', encoding='utf-8') as f:
        json.dump(m, f, indent=1)


def shade(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + tuple(c[3:])


# ------------------------------------------------------------------ bouteilles
def bottle_texture(did, drink, glass, cap, label):
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    rnd = random.Random(did)
    # corps (u 0..8, v 0..12 → 32 x 48 px) : verre teinté par la boisson
    body = tuple((g * 2 + b) // 3 for g, b in zip(glass[:3], drink)) + (max(glass[3], 170),)
    for y in range(48):
        for x in range(32):
            k = 0.82 + 0.3 * (1 - abs(x - 12) / 16)  # reflet vertical
            im.putpixel((x, y), shade(body, k))
    d.rectangle([9, 0, 10, 47], fill=(255, 255, 255, 120))  # trait de lumière
    # étiquette (v 5..9 → y 20..36)
    d.rectangle([0, 20, 31, 35], fill=label + (255,))
    d.rectangle([0, 20, 31, 21], fill=shade(cap + (255,), 0.9))
    d.rectangle([0, 34, 31, 35], fill=shade(cap + (255,), 0.9))
    ink = (40, 30, 30, 255) if sum(label) > 380 else (245, 240, 230, 255)
    for i, w in enumerate((22, 14, 18)):
        x0 = 5 + rnd.randint(0, 4)
        d.rectangle([x0, 24 + i * 3, x0 + w - 6, 24 + i * 3 + 1], fill=ink)
    # col (u 8..12, v 0..8 → x 32..47, y 0..31)
    for y in range(32):
        for x in range(32, 48):
            im.putpixel((x, y), shade(body, 0.95 + 0.15 * (x % 4 == 1)))
    # bouchon (u 12..16, v 0..4 → x 48..63, y 0..15)
    d.rectangle([48, 0, 63, 15], fill=cap + (255,))
    d.rectangle([48, 3, 63, 4], fill=shade(cap + (255,), 0.75))
    # dessus / fond (u 12..16, v 4..8 → x 48..63, y 16..31)
    d.rectangle([48, 16, 63, 31], fill=shade(body, 0.8))
    d.ellipse([51, 19, 60, 28], fill=shade(body, 1.1))
    return im


def bottle_model(did):
    tall = did in ('vodka', 'whisky', 'rhum', 'pastis', 'grenadine', 'limonade')
    champ = did == 'champagne'
    beer = did == 'biere'
    body_r = 2.0 if beer else 2.6 if champ else 2.4
    body_h = 7 if beer else 9 if champ else 8.5 if tall else 7.5
    neck_r = 0.8 if not champ else 0.9
    neck_top = body_h + (4.5 if beer else 5 if champ else 4)
    els = []
    els += cyl(body_r, 0, body_h, [0, 0, 8, 12], [12, 4, 16, 8], [12, 4, 16, 8], name='corps')
    els += cyl((body_r + neck_r) / 2, body_h, body_h + 1.2, [8, 0, 12, 2], [12, 4, 16, 8], [12, 4, 16, 8], name='epaule')
    els += cyl(neck_r, body_h + 1.2, neck_top, [8, 0, 12, 8], [12, 4, 16, 8], [12, 4, 16, 8], name='col')
    els += cyl(neck_r + 0.2, neck_top, neck_top + (1.6 if champ else 0.9), [12, 0, 16, 4], [12, 0, 16, 4], [12, 0, 16, 4], name='bouchon')
    return {'render_type': 'minecraft:translucent', 'textures': {'0': 'cinematv:item/drink/bottle_' + did, 'particle': 'cinematv:item/drink/bottle_' + did},
            'elements': els, 'display': display(1.15)}


# ------------------------------------------------------------------ verres
def glass_texture():
    im = Image.new('RGBA', (64, 64), (215, 232, 245, 60))
    d = ImageDraw.Draw(im)
    d.rectangle([6, 0, 8, 63], fill=(255, 255, 255, 140))
    d.rectangle([0, 0, 63, 1], fill=(240, 250, 255, 150))
    d.rectangle([0, 0, 1, 63], fill=(200, 220, 235, 110))
    # fond épais (u 8..16, v 8..16)
    d.rectangle([32, 32, 63, 63], fill=(205, 225, 240, 150))
    return im


def liquid_texture():
    im = Image.new('RGBA', (64, 64), (255, 255, 255, 215))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 63, 2], fill=(255, 255, 255, 240))
    for y in range(64):
        for x in range(64):
            if (x * 7 + y * 13) % 29 == 0:
                im.putpixel((x, y), (255, 255, 255, 250))
    return im


LEVELS = 4


def glass_model(level):
    els = []
    if level:
        top = 0.7 + (5.0 - 0.7) * level / LEVELS
        els += octa(6.15, 0.7, 6.15, 9.85, top, 9.85, [0, 0, 16, 16], [0, 0, 16, 16], [0, 0, 16, 16], tex='#1', tint=0, name='boisson')
    els += cyl(2.1, 0, 0.7, [8, 8, 16, 16], [8, 8, 16, 16], [8, 8, 16, 16], name='fond')
    els += cyl(2.1, 0.7, 6, [0, 0, 8, 16], [0, 0, 0.1, 0.1], [0, 0, 0.1, 0.1], name='paroi')
    m = {'render_type': 'minecraft:translucent',
         'textures': {'0': 'cinematv:item/drink/glass', '1': 'cinematv:item/drink/glass_liquid', 'particle': 'cinematv:item/drink/glass'},
         'elements': els, 'display': display(1.5, 1)}
    return m


def flute_model(level):
    els = []
    els += cyl(1.4, 0, 0.3, [8, 8, 16, 16], [8, 8, 16, 16], [8, 8, 16, 16], name='pied')
    els += cyl(0.3, 0.3, 4, [8, 8, 16, 16], [8, 8, 16, 16], [8, 8, 16, 16], name='tige')
    if level:
        top = 4.3 + (10.5 - 4.3) * level / LEVELS
        els += octa(7.2, 4.3, 7.2, 8.8, top, 8.8, [0, 0, 16, 16], [0, 0, 16, 16], [0, 0, 16, 16], tex='#1', tint=0, name='champagne')
    els += cyl(1.0, 4, 11, [0, 0, 8, 16], [0, 0, 0.1, 0.1], [8, 8, 16, 16], name='calice')
    return {'render_type': 'minecraft:translucent',
            'textures': {'0': 'cinematv:item/drink/flute', '1': 'cinematv:item/drink/flute_liquid', 'particle': 'cinematv:item/drink/flute'},
            'elements': els, 'display': display(1.3, 0)}


def overrides(base):
    return [{'predicate': {'cinematv:filled': (i - 0.5) / LEVELS}, 'model': 'cinematv:item/%s_filled_%d' % (base, i)} for i in range(1, LEVELS + 1)]


if __name__ == '__main__':
    for did, (drink, glass, cap, label) in DRINKS.items():
        bottle_texture(did, drink, glass, cap, label).save(os.path.join(TEX, 'bottle_%s.png' % did))
        save_model('bottle_' + did, bottle_model(did))
    glass_texture().save(os.path.join(TEX, 'glass.png'))
    glass_texture().save(os.path.join(TEX, 'flute.png'))
    liquid_texture().save(os.path.join(TEX, 'glass_liquid.png'))
    liquid_texture().save(os.path.join(TEX, 'flute_liquid.png'))
    g = glass_model(0); g['overrides'] = overrides('drink_glass'); save_model('drink_glass', g)
    f = flute_model(0); f['overrides'] = overrides('champagne_flute'); save_model('champagne_flute', f)
    for i in range(1, LEVELS + 1):
        save_model('drink_glass_filled_%d' % i, glass_model(i))
        save_model('champagne_flute_filled_%d' % i, flute_model(i))
    for old in ('drink_glass_filled', 'champagne_flute_filled'):
        p = os.path.join(MOD, old + '.json')
        if os.path.exists(p): os.remove(p)
    print('ok')
