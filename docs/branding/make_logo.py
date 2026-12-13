import math, sys
from PIL import Image, ImageDraw
T = sys.argv[1]; OUT = sys.argv[2]
W = H = 96
img = Image.new("RGBA", (W, H), (0,0,0,0))
def load(n): return Image.open(f"{T}/{n}.png").convert("RGBA")
pieces = ["helmet","chestplate","leggings","boots"]
def grid(mat, x0, y0):
    for i,p in enumerate(pieces):
        it = load(f"{mat}_{p}")
        # 1px dark shadow
        sh = Image.new("RGBA", it.size, (0,0,0,0)); a = it.split()[3]
        sh.paste((20,12,30,110), mask=a)
        x = x0 + (i%2)*17; y = y0 + (i//2)*17
        img.alpha_composite(sh, (x+1, y+1)); img.alpha_composite(it, (x, y))
gy = 31
grid("netherite", 5, gy); grid("iron", 58, gy)
cx, cy, r = 48, 48, 33
def arc(a0, a1, fill, edge):
    # angles in degrees, pixel-space (y down); draw thick ring segment w/ outline
    lo, hi = min(a0,a1), max(a0,a1)
    px = img.load()
    for pass_, (w, col) in enumerate([(3.0, edge), (1.6, fill)]):
        for y in range(H):
            for x in range(W):
                dx, dy = x+0.5-cx, y+0.5-cy
                d = math.hypot(dx, dy); ang = math.degrees(math.atan2(dy, dx)) % 360
                if abs(d-r) <= w/2+0.6 and lo-(1.5 if pass_==0 else 0) <= ang <= hi:
                    px[x,y] = col
def head(ang, direction, fill, edge):
    a = math.radians(ang); ex, ey = cx + r*math.cos(a), cy + r*math.sin(a)
    tx, ty = -math.sin(a)*direction, math.cos(a)*direction  # tangent of travel
    nx, ny = math.cos(a), math.sin(a)
    d = ImageDraw.Draw(img)
    for L, Wd, col in [(8, 5.5, edge), (6, 3.6, fill)]:
        tip = (ex + tx*L*0.75, ey + ty*L*0.75)
        b1 = (ex - tx*L*0.35 + nx*Wd, ey - ty*L*0.35 + ny*Wd)
        b2 = (ex - tx*L*0.35 - nx*Wd, ey - ty*L*0.35 - ny*Wd)
        d.polygon([tip, b1, b2], fill=col)
GOLD, GOLD_E = (255, 200, 40, 255), (60, 36, 10, 255)
PURP, PURP_E = (190, 120, 255, 255), (40, 18, 60, 255)
# top arc: netherite side (left, 180+) -> iron side (right, 360) going clockwise (increasing angle)
arc(212, 318, GOLD, GOLD_E); head(318, +1, GOLD, GOLD_E)
# bottom arc: iron (right) -> netherite (left), angle increasing from ~25 to ~155
arc(32, 138, GOLD, GOLD_E); head(138, +1, GOLD, GOLD_E)
for s in (960, 480, 192):
    img.resize((s, s), Image.NEAREST).save(OUT.replace(".png", f"-{s}.png"))
