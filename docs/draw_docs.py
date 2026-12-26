"""README diagrams, xkcd style: ink, white, yellow for a human decision, red for the one risk."""
import pathlib
import matplotlib; matplotlib.use("Agg")
import matplotlib.font_manager as fm, matplotlib.pyplot as plt, matplotlib.image as mi
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch
from PIL import Image

HERE = pathlib.Path(__file__).resolve().parent
fm.fontManager.addfont(str(HERE / "fonts/Humor-Sans.ttf"))
plt.xkcd(scale=1, length=100, randomness=2)
plt.rcParams.update({"font.family": "Humor Sans", "font.size": 13, "path.effects": []})
INK, RED, YELLOW = "#222", "#d9381e", "#fff3cd"


def canvas(w, h):
    f, a = plt.subplots(figsize=(w, h)); a.set_xlim(0, w); a.set_ylim(0, h); a.axis("off"); f.subplots_adjust(0, 0, 1, 1); return f, a


def box(a, x, y, w, h, t, fc="white", ec=INK, lw=1.6, size=12.5, c=INK, ls="-"):
    a.add_patch(FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.02,rounding_size=0.15", fc=fc, ec=ec, lw=lw, ls=ls))
    a.text(x + w / 2, y + h / 2, t, ha="center", va="center", fontsize=size, color=c, linespacing=1.35)


def arrow(a, *pts, c=INK, t="", at=None):
    for p, q in zip(pts[:-2], pts[1:-1]): a.plot([p[0], q[0]], [p[1], q[1]], color=c, lw=1.6)
    a.add_patch(FancyArrowPatch(pts[-2], pts[-1], arrowstyle="-|>", mutation_scale=16, lw=1.6, color=c, shrinkA=0, shrinkB=2))
    if t: a.text(*at, t, ha="center", va="bottom", fontsize=11, color=c)


def shot(a, name, x, y, w):
    h = w * 9 / 16
    a.imshow(mi.imread(str(HERE / f"images/{name}.jpg")), extent=(x, x + w, y, y + h), aspect="auto", zorder=2)
    a.add_patch(FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.02,rounding_size=0.06", fc="none", ec=INK, lw=2.2, zorder=3))


def save(f, name):
    p = HERE / f"images/{name}.png"; f.savefig(p, dpi=150, facecolor="white"); plt.close(f)
    Image.open(p).convert("RGB").quantize(160).save(p)


f, a = canvas(12, 5.1)
a.text(6, 4.75, "change the family folder, not the code. the TV fetches the rest itself", ha="center", va="center", fontsize=15)
box(a, .25, 3.05, 2.2, .85, "family.json\nname, captions"); box(a, .25, 1.75, 2.2, .85, "photos/\n1 to 12 pictures")
a.plot([2.5, 2.8, 2.8, 2.5], [3.47, 3.47, 2.17, 2.17], color=INK, lw=1.6); arrow(a, (2.8, 2.82), (3.25, 2.82))
box(a, 3.3, 2.35, 1.9, .95, "make_assets.py\nbakes pictures"); arrow(a, (5.25, 2.82), (5.75, 2.82))
box(a, 5.8, 2.35, 1.5, .95, "build.sh\nputv.apk"); arrow(a, (7.35, 2.82), (8.05, 2.82), t="ADB", at=(7.68, 2.92))
shot(a, "home", 8.15, 1.8, 3.6)
box(a, 1.0, .25, 9.6, .75, "football       weather + PM2.5       YouTube RSS       Thai lottery", ls="--"); arrow(a, (9.95, 1.05), (9.95, 1.72), t="every 1 to 3 h", at=(11.0, 1.2))
save(f, "flow")

f, a = canvas(12, 4.6)
a.text(6, 4.25, "the old Home stays on until a person has seen the new one work", ha="center", va="center", fontsize=15)
y = 2.35
for x, w, t, k in ((.25, 1.9, "check board\ncheck Wi-Fi", {}), (2.75, 1.7, "install app\nstart it", {}), (5.05, 2.0, "works on TV?\ntype y", {"fc": YELLOW, "lw": 2.4}), (7.65, 1.9, "disable\nold Home", {}), (10.15, 1.6, "Home button\nchecked", {})): box(a, x, y, w, 1, t, **k)
for p, q in ((2.2, 2.7), (4.5, 5.0), (7.1, 7.6), (9.6, 10.1)): arrow(a, (p, y + .5), (q, y + .5))
arrow(a, (6.05, 2.3), (6.05, 1.35), t="n: nothing changed", at=(4.75, 1.62))
box(a, 5.05, .45, 2.0, .85, "old Home")
arrow(a, (10.95, 2.3), (10.95, .87), (7.12, .87), c=RED, t="wrong app answers: put it back", at=(9.1, .98))
save(f, "install")
