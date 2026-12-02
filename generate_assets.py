#!/usr/bin/env python3
"""Vygeneruje vsechny assety a data modu (textury, modely, recepty, tagy, preklady).
Spust z korene projektu:  python3 tools/generate_assets.py   (potrebuje Pillow)
Textury jsou jen zastupne (barevne) - klidne je pozdeji prekresli."""
import json, os, random
from PIL import Image

NS = "anythinggear"
RES = "src/main/resources"
A = f"{RES}/assets/{NS}"
D = f"{RES}/data/{NS}"

# id, barva, ingredience, cesky 2. pad, anglicky pridavek
MATS = [
 ("clay",(160,110,90),"minecraft:clay_ball","hlíny","Clay"),
 ("sand",(219,207,163),"minecraft:sand","písku","Sand"),
 ("gravel",(131,127,126),"minecraft:gravel","štěrku","Gravel"),
 ("feather",(240,240,240),"minecraft:feather","peří","Feather"),
 ("wood",(162,130,78),"#minecraft:planks","dřeva","Wooden"),
 ("hay",(205,175,40),"minecraft:hay_block","sena","Hay"),
 ("sugarcane",(130,200,90),"minecraft:sugar_cane","cukrové třtiny","Sugar Cane"),
 ("redstone",(200,20,20),"minecraft:redstone","redstonu","Redstone"),
 ("obsidian",(35,15,60),"minecraft:obsidian","obsidiánu","Obsidian"),
 ("emerald",(23,200,90),"minecraft:emerald","smaragdu","Emerald"),
 ("tnt",(210,50,40),"minecraft:tnt","TNT","TNT"),
 ("end_crystal",(210,110,240),"minecraft:end_crystal","end krystalu","End Crystal"),
 ("amethyst",(165,115,225),"minecraft:amethyst_shard","ametystu","Amethyst"),
 ("coal",(45,45,45),"minecraft:coal","uhlí","Coal"),
 ("lava",(240,110,10),"minecraft:lava_bucket","lávy","Lava"),
 ("water",(50,100,235),"minecraft:water_bucket","vody","Water"),
]
ARMOR = [("helmet","Helma","Helmet"),("chestplate","Hrudní plát","Chestplate"),
         ("leggings","Kalhoty","Leggings"),("boots","Boty","Boots")]
TOOLS = [("sword","Meč","Sword"),("pickaxe","Krumpáč","Pickaxe"),("axe","Sekera","Axe"),
         ("shovel","Lopata","Shovel"),("hoe","Motyka","Hoe")]

def w(path, data, mode="w"):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    if isinstance(data, (dict, list)):
        data = json.dumps(data, indent=2, ensure_ascii=False)
    with open(path, mode, encoding=None if "b" in mode else "utf-8") as f:
        f.write(data)

# ---------- tvary ikon (16x16) ----------
def rects(*rs, minus=()):
    px = set()
    for x0,y0,x1,y1 in rs:
        for x in range(x0,x1+1):
            for y in range(y0,y1+1): px.add((x,y))
    for x0,y0,x1,y1 in minus:
        for x in range(x0,x1+1):
            for y in range(y0,y1+1): px.discard((x,y))
    return px

def diag(x0,y0,n,dx=1,dy=-1,thick=1):
    px=set()
    for i in range(n):
        for t in range(thick):
            px.add((x0+i*dx+t, y0+i*dy))
    return px

SHAPES = {
 "helmet": (rects((3,3,12,4),(2,5,13,12),minus=[(5,9,10,12)]), set()),
 "chestplate": (rects((1,2,5,7),(10,2,14,7),(3,3,12,14),minus=[(6,2,9,4)]), set()),
 "leggings": (rects((3,2,12,5),(3,6,7,14),(8,6,12,14)), set()),
 "boots": (rects((2,6,6,11),(1,11,6,13),(9,6,13,11),(9,11,14,13)), set()),
 "sword": (diag(7,9,6,1,-1,2)|rects((4,8,9,9)), diag(2,14,4,1,-1,1)|diag(3,14,4,1,-1,1)),
 "pickaxe": (rects((4,2,11,3),(3,4,4,5),(11,4,12,5),(2,5,3,6),(12,5,13,6)), diag(4,13,8,1,-1,1)),
 "axe": (rects((8,2,13,6),(7,4,8,7)), diag(3,13,8,1,-1,1)),
 "shovel": (rects((10,1,13,4),(9,3,14,5)), diag(3,13,8,1,-1,1)),
 "hoe": (rects((6,2,12,3),(6,4,7,5)), diag(4,13,8,1,-1,1)),
}
BROWN=(110,75,35)

def shade(c,f): return tuple(max(0,min(255,int(v*f))) for v in c)

def icon(kind,color,seed):
    rnd = random.Random(seed)
    main,handle = SHAPES[kind]
    img = Image.new("RGBA",(16,16),(0,0,0,0))
    allp = main|handle
    for (x,y) in allp:
        if not (0<=x<16 and 0<=y<16): continue
        if (x,y) in handle and (x,y) not in main: c = shade(BROWN, rnd.uniform(.9,1.1))
        else:
            f = 1.15 if (x+y)<12 else .9
            c = shade(color, f*rnd.uniform(.92,1.08))
        img.putpixel((x,y),c+(255,))
    for (x,y) in allp:
        for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
            nx,ny=x+dx,y+dy
            if 0<=nx<16 and 0<=ny<16 and (nx,ny) not in allp and img.getpixel((nx,ny))[3]==0:
                img.putpixel((nx,ny),shade(color,.35)+(255,))
    return img

def armor_layer(color,seed):
    rnd = random.Random(seed)
    img = Image.new("RGBA",(64,32),(0,0,0,0))
    for x in range(64):
        for y in range(32):
            f = rnd.uniform(.88,1.12)
            if x%8==0 or y%8==0: f*=.8
            img.putpixel((x,y),shade(color,f)+(255,))
    return img

lang_en, lang_cs = {}, {}
for mid,color,ing,cs,en in MATS:
    seed = hash(mid) & 0xffff
    # textury vrstev zbroje
    for layer in ("humanoid","humanoid_leggings"):
        p = f"{A}/textures/entity/equipment/{layer}/{mid}.png"
        os.makedirs(os.path.dirname(p),exist_ok=True)
        armor_layer(color,seed+len(layer)).save(p)
    w(f"{A}/equipment/{mid}.json",{"layers":{
        "humanoid":[{"texture":f"{NS}:{mid}"}],
        "humanoid_leggings":[{"texture":f"{NS}:{mid}"}]}})
    # tag pro opravu
    w(f"{D}/tags/item/repairs_{mid}.json",{"values":[ing]})

    for kind,czn,enn in ARMOR+TOOLS:
        name = f"{mid}_{kind}"
        p = f"{A}/textures/item/{name}.png"
        os.makedirs(os.path.dirname(p),exist_ok=True)
        icon(kind,color,seed).save(p)
        parent = "minecraft:item/generated" if (kind,czn,enn) in ARMOR else "minecraft:item/handheld"
        w(f"{A}/models/item/{name}.json",{"parent":parent,"textures":{"layer0":f"{NS}:item/{name}"}})
        w(f"{A}/items/{name}.json",{"model":{"type":"minecraft:model","model":f"{NS}:item/{name}"}})
        lang_en[f"item.{NS}.{name}"] = f"{en} {enn}"
        lang_cs[f"item.{NS}.{name}"] = f"{czn} z {cs}"

# ---------- recepty ----------
PAT = {
 "helmet":["XXX","X X"], "chestplate":["X X","XXX","XXX"],
 "leggings":["XXX","X X","X X"], "boots":["X X","X X"],
 "sword":["X","X","S"], "pickaxe":["XXX"," S "," S "], "axe":["XX","XS"," S"],
 "shovel":["X","S","S"], "hoe":["XX"," S"," S"],
}
for mid,color,ing,cs,en in MATS:
    for kind,_,_ in ARMOR+TOOLS:
        key = {"X":ing}
        if "S" in "".join(PAT[kind]): key["S"]="minecraft:stick"
        w(f"{D}/recipe/{mid}_{kind}.json",{
            "type":"minecraft:crafting_shaped","category":"equipment",
            "pattern":PAT[kind],"key":key,
            "result":{"id":f"{NS}:{mid}_{kind}","count":1}})

# ---------- tagy itemu (kvuli enchantum a mechanikam) ----------
def tag(name, kinds):
    vals=[f"{NS}:{m[0]}_{k}" for m in MATS for k in kinds]
    w(f"{RES}/data/minecraft/tags/item/{name}.json",{"values":vals})
tag("head_armor",["helmet"]); tag("chest_armor",["chestplate"])
tag("leg_armor",["leggings"]); tag("foot_armor",["boots"])
tag("swords",["sword"]); tag("pickaxes",["pickaxe"]); tag("axes",["axe"])
tag("shovels",["shovel"]); tag("hoes",["hoe"])

# ---------- preklady ----------
for d in (lang_en,lang_cs):
    pass
lang_en["key.anythinggear.power"]="Armor power (explode / smelt)"
lang_cs["key.anythinggear.power"]="Síla zbroje (výbuch / vypálení)"
lang_en["key.category.anythinggear.main"]="Anything Gear"
lang_cs["key.category.anythinggear.main"]="Anything Gear"
w(f"{A}/lang/en_us.json",lang_en)
w(f"{A}/lang/cs_cz.json",lang_cs)
print("Hotovo:",len(MATS),"materialu,",len(MATS)*9,"predmetu")
