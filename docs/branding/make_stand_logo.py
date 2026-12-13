"""Logo: armor stand wearing one full set (real model + vanilla textures),
the other set floating as item sprites, with two swap arrows.
usage: python stand_logo.py <tex_dir> <out_prefix> <worn: netherite|iron>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw

T, OUT, WORN = sys.argv[1], sys.argv[2], sys.argv[3]
FLOAT = "iron" if WORN == "netherite" else "netherite"

def tex(name): return np.asarray(Image.open(f"{T}/{name}.png").convert("RGBA"))

def rot(xr, yr, zr):
    cx, sx = math.cos(xr), math.sin(xr); cy, sy = math.cos(yr), math.sin(yr); cz, sz = math.cos(zr), math.sin(zr)
    Rx = np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]]); Ry = np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])
    Rz = np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    return Rz @ Ry @ Rx

D = math.radians
# armor stand default pose (degrees x,y,z)
POSE = {"head": (0,0,0), "body": (0,0,0), "right_arm": (-15,0,10), "left_arm": (-10,0,-10),
        "right_leg": (1,0,1), "left_leg": (-1,0,-1)}

# (texture, part, pivot, box origin, size, uv, inflate, mirror)
boxes = []
def box(t, part, pivot, o, s, uv, g=0.0, mirror=False):
    boxes.append((t, part, pivot, o, s, uv, g, mirror))

W_ = "wood"
box(W_, "head", (0,1,0), (-1,-7,-1), (2,7,2), (0,0))
box(W_, "body", (0,0,0), (-6,0,-1.5), (12,3,3), (0,26))
box(W_, "right_arm", (-5,2,0), (-2,-2,-1), (2,12,2), (24,0))
box(W_, "left_arm", (5,2,0), (0,-2,-1), (2,12,2), (32,16), mirror=True)
box(W_, "right_leg", (-1.9,12,0), (-1,0,-1), (2,11,2), (8,0))
box(W_, "left_leg", (1.9,12,0), (-1,0,-1), (2,11,2), (40,16), mirror=True)
box(W_, "body", (0,0,0), (-3,3,-1), (2,7,2), (16,0))
box(W_, "body", (0,0,0), (1,3,-1), (2,7,2), (48,16))
box(W_, "body", (0,0,0), (-4,10,-1), (8,2,2), (0,48))
box(W_, None, (0,12,0), (-6,11,-6), (12,1,12), (0,32))

L1, L2 = f"{WORN}_layer_1", f"{WORN}_layer_2"
def armor_mesh(t, g):
    box(t, "body", (0,0,0), (-4,0,-2), (8,12,4), (16,16), g)
    box(t, "right_arm", (-5,2,0), (-3,-2,-2), (4,12,4), (40,16), g)
    box(t, "left_arm", (5,2,0), (-1,-2,-2), (4,12,4), (40,16), g, True)
# leggings (inner layer 0.5): body + legs
box(L2, "body", (0,0,0), (-4,0,-2), (8,12,4), (16,16), 0.5)
box(L2, "right_leg", (-1.9,11,0), (-2,0,-2), (4,12,4), (0,16), 0.4)
box(L2, "left_leg", (1.9,11,0), (-2,0,-2), (4,12,4), (0,16), 0.4, True)
# boots (outer 1.0, legs -0.1)
box(L1, "right_leg", (-1.9,11,0), (-2,0,-2), (4,12,4), (0,16), 0.9)
box(L1, "left_leg", (1.9,11,0), (-2,0,-2), (4,12,4), (0,16), 0.9, True)
# chestplate
box(L1, "body", (0,0,0), (-4,0,-2), (8,12,4), (16,16), 1.0)
box(L1, "right_arm", (-5,2,0), (-3,-2,-2), (4,12,4), (40,16), 1.0)
box(L1, "left_arm", (5,2,0), (-1,-2,-2), (4,12,4), (40,16), 1.0, True)
# helmet
box(L1, "head", (0,1,0), (-4,-8,-4), (8,8,8), (0,0), 1.0)
box(L1, "head", (0,1,0), (-4,-8,-4), (8,8,8), (32,0), 1.5)

def faces(o, s, uv, g, mirror):
    x0, y0, z0 = o[0]-g, o[1]-g, o[2]-g
    x1, y1, z1 = o[0]+s[0]+g, o[1]+s[1]+g, o[2]+s[2]+g
    w, h, d = s; u, v = uv
    west = (u, v+d, d, h); east = (u+d+w, v+d, d, h)
    if mirror: west, east = east, west
    F = [  # (P0, P1(u dir), P2(v dir), tex rect, shade)
        ((x0,y0,z0),(x1,y0,z0),(x0,y1,z0),(u+d, v+d, w, h), 0.80),          # north/front
        ((x1,y0,z1),(x0,y0,z1),(x1,y1,z1),(u+2*d+w, v+d, w, h), 0.80),      # south/back
        ((x0,y0,z1),(x0,y0,z0),(x0,y1,z1), west, 0.62),                       # west (-x)
        ((x1,y0,z0),(x1,y0,z1),(x1,y1,z0), east, 0.62),                       # east (+x)
        ((x0,y0,z1),(x1,y0,z1),(x0,y0,z0),(u+d, v, w, d), 1.00),             # up
        ((x0,y1,z0),(x1,y1,z0),(x0,y1,z1),(u+d+w, v, w, d), 0.50),           # down
    ]
    return F, mirror

YAW, PITCH, SCALE, SS = D(30), D(14), 15, 3
def view(p):
    x, y, z = p
    cy, sy = math.cos(YAW), math.sin(YAW)
    x2, z2 = x*cy + z*sy, -x*sy + z*cy
    cp, sp = math.cos(PITCH), math.sin(PITCH)
    return np.array([x2, y*cp - z2*sp, y*sp + z2*cp])

# project everything, find bounds
proj = []
for (t, part, pivot, o, s, uv, g, mirror) in boxes:
    R = rot(*map(D, POSE[part])) if part else np.eye(3)
    F, mir = faces(o, s, uv, g, mirror)
    for P0, P1, P2, rect, shade in F:
        q = [view(np.array(pivot) + R @ np.array(P)) for P in (P0, P1, P2)]
        proj.append((t, q, rect, shade, mir))
allp = np.array([p for f in proj for p in f[1]])
minx, miny = allp[:,0].min(), allp[:,1].min()
k = SCALE*SS
Wd = int((allp[:,0].max()-minx)*k)+4; Ht = int((allp[:,1].max()-miny)*k)+4
col = np.zeros((Ht, Wd, 4), np.float32); zb = np.full((Ht, Wd), np.inf)
texs = {}
for t, q, rect, shade, mir in proj:
    if t not in texs: texs[t] = tex(t)
    tx = texs[t]
    P0, P1, P2 = [np.array([(p[0]-minx)*k+2, (p[1]-miny)*k+2, p[2]]) for p in q]
    a, b = P1-P0, P2-P0
    det = a[0]*b[1]-a[1]*b[0]
    if abs(det) < 1e-6: continue
    corners = np.array([P0, P1, P2, P1+b])
    xa, xb = int(max(0, corners[:,0].min())), int(min(Wd, corners[:,0].max()+1))
    ya, yb = int(max(0, corners[:,1].min())), int(min(Ht, corners[:,1].max()+1))
    if xa >= xb or ya >= yb: continue
    X, Y = np.meshgrid(np.arange(xa, xb)+0.5, np.arange(ya, yb)+0.5)
    dx, dy = X-P0[0], Y-P0[1]
    s_ = (dx*b[1]-dy*b[0])/det; t_ = (a[0]*dy-a[1]*dx)/det
    inside = (s_ >= 0) & (s_ < 1) & (t_ >= 0) & (t_ < 1)
    if mir: s_ = 1 - s_ - 1e-6
    ru, rv, rw, rh = rect
    U = np.clip((ru + np.clip(s_,0,0.9999)*rw).astype(int), 0, tx.shape[1]-1)
    V = np.clip((rv + np.clip(t_,0,0.9999)*rh).astype(int), 0, tx.shape[0]-1)
    c = tx[V, U].astype(np.float32)
    Z = P0[2] + s_*a[2] + t_*b[2]
    sub_z = zb[ya:yb, xa:xb]
    m = inside & (c[...,3] > 8) & (Z < sub_z - 1e-4)
    sub_z[m] = Z[m]
    c[...,:3] *= shade; c[...,3] = 255
    col[ya:yb, xa:xb][m] = c[m]
stand = Image.fromarray(col.clip(0,255).astype(np.uint8), "RGBA")
stand = stand.resize((Wd//SS, Ht//SS), Image.LANCZOS)

# ---- composition: pixel grid P px per "pixel" ----
P = SCALE
GW, GH = 82, 70
canvas = Image.new("RGBA", (GW*P, GH*P), (0,0,0,0))

# arrows drawn on low-res grid then upscaled
low = Image.new("RGBA", (GW, GH), (0,0,0,0)); px = low.load()
cx, cy, r = 41, 37, 31
GOLD, EDGE = (255,200,40,255), (60,36,10,255)
def arc(a0, a1):
    for w, c, ext in ((3.0, EDGE, 1.5), (1.6, GOLD, 0)):
        for y in range(GH):
            for x in range(GW):
                dx, dy = x+0.5-cx, y+0.5-cy
                d = math.hypot(dx, dy); ang = math.degrees(math.atan2(dy, dx)) % 360
                if abs(d-r) <= w/2+0.6 and a0-ext <= ang <= a1: px[x,y] = c
def head(ang):
    a = math.radians(ang); ex, ey = cx + r*math.cos(a), cy + r*math.sin(a)
    tx_, ty_ = -math.sin(a), math.cos(a); nx, ny = math.cos(a), math.sin(a)
    dr = ImageDraw.Draw(low)
    for L, Wd2, c in ((8, 5.5, EDGE), (6, 3.6, GOLD)):
        dr.polygon([(ex+tx_*L*0.75, ey+ty_*L*0.75), (ex-tx_*L*0.35+nx*Wd2, ey-ty_*L*0.35+ny*Wd2),
                    (ex-tx_*L*0.35-nx*Wd2, ey-ty_*L*0.35-ny*Wd2)], fill=c)
# stand on left, floating set on right: top arrow left->right, bottom right->left
arc(226, 310); head(310)
arc(50, 134); head(134)
canvas.alpha_composite(low.resize(canvas.size, Image.NEAREST))

# stand
sx = int(21*P - stand.width/2); sy = int(37*P - stand.height/2)
canvas.alpha_composite(stand, (sx, sy))

# floating set: 2x2 item sprites with drop shadow
pieces = ["helmet", "chestplate", "leggings", "boots"]
fl = Image.new("RGBA", (34, 36), (0,0,0,0))
offs = [(0,0),(17,2),(0,17),(17,19)]  # slight stagger = floating feel
for (ox, oy), p in zip(offs, pieces):
    it = Image.open(f"{T}/{FLOAT}_{p}.png").convert("RGBA")
    sh = Image.new("RGBA", it.size, (0,0,0,0)); sh.paste((20,12,30,110), mask=it.split()[3])
    fl.alpha_composite(sh, (ox+1, oy+1)); fl.alpha_composite(it, (ox, oy))
fl = fl.resize((fl.width*P, fl.height*P), Image.NEAREST)
canvas.alpha_composite(fl, (int(61*P - fl.width/2), int(37*P - fl.height/2)))

bb = canvas.getbbox(); canvas = canvas.crop(bb)
side = max(canvas.size) + 2*P
sq = Image.new("RGBA", (side, side), (0,0,0,0))
sq.alpha_composite(canvas, ((side-canvas.width)//2, (side-canvas.height)//2))
for s in (1024, 512, 256, 128):
    sq.resize((s, s), Image.LANCZOS if s < side else Image.NEAREST).save(f"{OUT}-{WORN}-{s}.png")
print("stand px", stand.size, "canvas", sq.size)
