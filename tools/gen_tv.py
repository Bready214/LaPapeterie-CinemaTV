# Génère les modèles/blockstates/loot/recettes des télés (doit suivre TvBlock.screenY0/frontZ/screenW).
import json, os, sys
R = sys.argv[1] if len(sys.argv) > 1 else "src/main/resources"
A, D = R + "/assets/cinematv/", R + "/data/cinematv/"
def box(f, t, tex, faces=("north","east","south","west","up","down")):
    return {"from": f, "to": t, "faces": {k: {"uv": [0,0,16,16], "texture": "#" + tex} for k in faces}}
def r(v): return round(v, 3)
def model(s, wall, flat):
    b = 0.4 if flat else 1.0
    hw, hh = 15*s + b, 8*s + b                        # demi-largeur, hauteur/2 de la dalle
    x0, x1 = r(8 - hw), r(8 + hw)
    yb = 0 if wall else 5
    y1 = r(yb + 2*hh)
    z0 = (15 if flat else 14) if wall else (7.5 if flat else 7)
    z1 = z0 + (1 if flat else (1.4 if wall else 2))
    el = [box([x0, yb, z0], [x1, y1, z1], "body")]
    if flat:  # liseré argenté
        el.append(box([x0, yb, r(z1 - 0.2)], [x1, y1, z1], "frame", ("east","south","west","up","down")))
    if wall:
        el.append(box([4, r(yb + hh - 5), z1], [12, r(yb + hh + 5), 16], "metal", ("east","south","west","up","down")))
    else:
        el.append(box([2, 0, 4], [14, 1, 12], "metal"))
        el.append(box([7, 1, r(z1)], [9, 6, r(z1 + 1.5)], "metal"))
    el.append(box([7.2, r(yb + b*0.2), r(z0 - 0.1)], [8.8, r(yb + b*0.7), z0], "logo", ("north",)))
    return {"parent": "block/block", "textures": {"particle": "minecraft:block/black_concrete",
            "body": "minecraft:block/black_concrete", "metal": "minecraft:block/gray_concrete",
            "frame": "minecraft:block/iron_block", "logo": "minecraft:block/light_gray_concrete"}, "elements": el}
def w(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, "w", encoding="utf-8"), indent=2)
item_disp = json.load(open(A + "models/item/tv.json", encoding="utf-8"))["display"]
TVS = [("tv_small", .75, False, "copper_ingot"), ("tv_large", 1.5, False, "gold_ingot"), ("tv_flat", 1.25, True, "quartz")]
for name, s, flat, extra in TVS:
    for wall in (False, True):
        id = name + ("_wall" if wall else "")
        w(A + f"models/block/{id}.json", model(s, wall, flat))
        w(A + f"blockstates/{id}.json", {"variants": {f"facing={f}": dict({"model": f"cinematv:block/{id}"}, **({"y": y} if y else {}))
                                          for f, y in (("north",0),("east",90),("south",180),("west",270))}})
        d = json.loads(json.dumps(item_disp))
        for k in d: d[k]["scale"] = [r(v / max(1, s)) for v in d[k]["scale"]]
        w(A + f"models/item/{id}.json", {"parent": f"cinematv:block/{id}", "display": d})
        w(D + f"loot_tables/blocks/{id}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"cinematv:{id}"}],
                                                "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
        w(D + f"recipes/{id}.json", {"type": "minecraft:crafting_shapeless", "category": "redstone",
            "ingredients": [{"item": "cinematv:tv_wall" if wall else "cinematv:tv"}, {"item": f"minecraft:{extra}"}], "result": {"item": f"cinematv:{id}"}})
