"""Turns family.json and photos/ into the pictures and config.js that go inside the app.

    python3 tools/make_assets.py                 the sample family in this repository
    python3 tools/make_assets.py ~/my-family     a private folder with its own family.json and photos/

Backgrounds are drawn once here, blur and masks included, so the TV only has to show a JPEG.
Needs: pip install playwright pillow && playwright install chromium
"""
import json, pathlib, random, shutil, sys
from PIL import Image
from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = pathlib.Path(sys.argv[1]).expanduser().resolve() if len(sys.argv) > 1 else ROOT
WWW = ROOT / "app/src/main/assets/www"
FULL = "position:absolute;left:0;top:0;width:1280px;height:720px;"

cfg = json.loads((SRC / "family.json").read_text(encoding="utf-8"))
photos = {p["file"]: p for p in cfg["photos"]}
if not 1 <= len(photos) <= 12:
    sys.exit("family.json needs 1 to 12 photos (the album shows 12)")
url = lambda f: (SRC / "photos" / f).resolve(strict=True).as_uri()
rnd = random.Random(11)


def svg(body):
    return f'''<svg width="1280" height="720" style="{FULL}" fill="none"><defs>
    <radialGradient id="gl"><stop offset="0" stop-color="#ffe9c9" stop-opacity=".75"/><stop offset="1" stop-color="#ff5a5a" stop-opacity="0"/></radialGradient>
    <linearGradient id="bm" x2="0" y2="1"><stop stop-color="#ffd9c9" stop-opacity=".17"/><stop offset="1" stop-color="#ffd9c9" stop-opacity="0"/></linearGradient></defs>{body}</svg>'''


def crowd(base, h, op, step):
    out, x = "", -20
    while x < 1310:
        y, q = base + rnd.randint(-7, 7), rnd.randint(12, 15)
        out += f'<circle cx="{x}" cy="{y}" r="{q}"/><path d="M{x-q-7} {y+h} q0 -{h-12} {q+7} -{h-12} t{q+7} {h-12} z"/>'
        if rnd.random() < .34:
            out += f'<path d="M{x-q-2} {y+22} l-8 -40 M{x+q+2} {y+22} l8 -40" stroke="rgb(38,2,9)" stroke-width="8" stroke-linecap="round"/>'
        x += step + rnd.randint(-4, 5)
    return f'<g fill="rgb(38,2,9)" opacity="{op}">{out}</g>'


def scarf(x, y, w, rot):
    b = w / 9
    return f'<g transform="translate({x} {y}) rotate({rot})"><rect width="{w}" height="30" rx="5" fill="#d3203c"/>' + "".join(f'<rect x="{b*i:.1f}" width="{b*.5:.1f}" height="30" fill="#fff"/>' for i in range(1, 9)) + "</g>"


def lights(x, y):
    return f'<g transform="translate({x} {y}) scale(.8)"><ellipse cx="60" cy="26" rx="190" ry="120" fill="url(#gl)"/>' + "".join(f'<circle cx="{12+c*32}" cy="{10+q*30}" r="10" fill="#fff6e6"/>' for q in range(2) for c in range(4)) + "</g>"


def shade(css): return f'<div style="{FULL}background:{css}"></div>'
def pic(f, css): return f'<img src="{url(f)}" style="position:absolute;object-fit:cover;object-position:{photos[f].get("focus", "50% 50%")};{css}">'


pitch = svg('<g stroke="#fff" stroke-opacity=".13" stroke-width="3"><circle cx="0" cy="720" r="250"/><circle cx="0" cy="720" r="7"/><path d="M0 330H330V720M470 720L560 0"/></g>')
stadium = svg('<path d="M440 150L180 720H900L520 150ZM1150 150L700 720H1290V150Z" fill="url(#bm)"/>' + lights(420, 118) + lights(1130, 118))
stand = svg(crowd(446, 280, .5, 31) + scarf(1098, 418, 150, 5) + crowd(482, 250, .85, 36) + scarf(1010, 470, 120, -6))
low = shade("linear-gradient(0deg,rgba(13,5,6,.72) 0%,rgba(13,5,6,0) 42%)")
scrim = shade("linear-gradient(90deg,rgba(13,5,6,.86) 0%,rgba(13,5,6,.55) 38%,rgba(13,5,6,0) 68%)") + low


def red(f):
    return pic(f, "left:-90px;top:-90px;width:1460px;height:900px;filter:blur(60px) saturate(.35) brightness(.55)") + shade("radial-gradient(900px 620px at 82% 18%,rgba(196,24,50,.62),rgba(196,24,50,0) 70%),linear-gradient(120deg,rgba(58,3,14,.95),rgba(112,8,28,.86))") + pitch


def side(f, short=False):
    mask = "linear-gradient(90deg,transparent,#000 24%)" + (",linear-gradient(0deg,transparent 6%,#000 34%)" if short else "")
    return red(f) + pic(f, f"right:0;top:0;width:600px;height:{630 if short else 720}px;-webkit-mask-image:{mask};mask-image:{mask};-webkit-mask-composite:source-in;mask-composite:intersect")


def hero(h):
    if "photo" in h:
        return pic(h["photo"], "left:0;top:0;width:1280px;height:720px") + scrim
    return red(names[0]) + stadium + stand + f'<img src="{url(h["cutout"])}" style="position:absolute;left:{h["left"]}px;top:{h["top"]}px;width:{h["width"]}px;filter:drop-shadow(0 24px 40px rgba(0,0,0,.45))">' + low


names = list(photos)
at = lambda i: names[i % len(names)]
pages = {
    "home": [hero(h) for h in cfg["home"]],
    "football": [side(at(1), True), side(at(4), True)],
    "links": [side(at(7)), side(at(2))],
    "apps": [side(at(3)), side(at(0))],
    "inputs": [side(at(5)), side(at(6))],
    "settings": [side(at(2)), side(at(3))],
    "saver": [pic(f, "left:0;top:0;width:1280px;height:720px") + low for f in names[:6]],
    "plain": [red(names[0])],
}

for d in ("bg", "photo"):
    shutil.rmtree(WWW / d, ignore_errors=True)
    (WWW / d).mkdir(parents=True)
tmp = ROOT / "tools/.page.html"
with sync_playwright() as p:
    b = p.chromium.launch(); g = b.new_page(viewport={"width": 1280, "height": 720}, device_scale_factor=1.5)
    for name, items in pages.items():
        for i, html in enumerate(items):
            tmp.write_text(f'<meta charset="utf-8"><body style="margin:0;background:#0d0506;overflow:hidden"><div style="position:relative;width:1280px;height:720px;overflow:hidden">{html}</div>', encoding="utf-8")
            g.goto(tmp.as_uri()); g.wait_for_load_state("load")
            g.screenshot(path=str(WWW / f"bg/{name}{i}.jpg"), type="jpeg", quality=86)
    b.close()
tmp.unlink()
for i, f in enumerate(names):
    shutil.copy(SRC / "photos" / f, WWW / f"photo/{i}.jpg")

art = Image.open(WWW / "bg/home0.jpg"); w, h = art.size; res = ROOT / "app/src/main/res/drawable-nodpi"; res.mkdir(parents=True, exist_ok=True)
art.crop((w - h, 0, w, h)).resize((192, 192)).save(res / "icon.png")
art.crop((w - 1280, 60, w, 780)).resize((320, 180)).save(res / "banner.png")

bg = {k: [f"{k}{i}" for i in range(len(v))] for k, v in pages.items() if k != "plain"}
bg.update({k: ["plain0"] for k in ("today", "clips", "album")})
out = {k: cfg[k] for k in ("name", "title", "cheer")}
out.update(backgrounds=bg, photos=[[str(i), photos[f]["caption"], photos[f].get("focus", "50% 50%")] for i, f in enumerate(names)])
(WWW / "config.js").write_text("window.CFG = " + json.dumps(out, ensure_ascii=False, indent=1) + ";\n", encoding="utf-8")
print(f"{sum(map(len, pages.values()))} backgrounds, {len(names)} photos, config.js written")
