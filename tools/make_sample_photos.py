"""Draws the cartoon family used as sample photos, so no real person is in this repository."""
import pathlib
from playwright.sync_api import sync_playwright

OUT = pathlib.Path(__file__).parent.parent / "photos"
SKIN = "#d9a066"


def person(x, y, s, shirt, hair, kid=False, glasses=False, bun=False, wave=False, scarf=False):
    p = f'<g transform="translate({x} {y}) scale({s})">'
    if bun:
        p += f'<circle cx="0" cy="-118" r="22" fill="{hair}"/>'
    if wave:
        p += f'<path d="M62 60 L118 -40" stroke="{SKIN}" stroke-width="30" stroke-linecap="round"/><path d="M60 64 L84 22" stroke="{shirt}" stroke-width="42" stroke-linecap="round"/>'
    p += f'<path d="M-84 330 V92 Q-84 24 0 24 Q84 24 84 92 V330 Z" fill="{shirt}"/><rect x="-20" y="-10" width="40" height="52" rx="18" fill="{SKIN}"/>'
    p += f'<path d="M-68 -44 Q-72 -122 0 -122 Q72 -122 68 -44 Z" fill="{hair}"/><ellipse cx="0" cy="-42" rx="58" ry="62" fill="{SKIN}"/><path d="M-60 -58 Q-40 -108 0 -106 Q40 -108 60 -58 Q20 -84 -60 -58Z" fill="{hair}"/>'
    p += '<path d="M-28 -42 q8 -10 16 0 M12 -42 q8 -10 16 0" stroke="#3a2010" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M-22 -16 Q0 10 22 -16" stroke="#7a2c1c" stroke-width="6" fill="none" stroke-linecap="round"/>'
    if glasses:
        p += '<g fill="none" stroke="#2a2a2a" stroke-width="5"><circle cx="-21" cy="-42" r="18"/><circle cx="21" cy="-42" r="18"/></g>'
    if scarf:
        p += '<path d="M-56 30 Q0 66 56 30" stroke="#c81e3a" stroke-width="32" fill="none"/><path d="M-56 30 Q0 66 56 30" stroke="#fff" stroke-width="32" fill="none" stroke-dasharray="14 18"/><path d="M34 50 V170" stroke="#c81e3a" stroke-width="32"/><path d="M34 50 V170" stroke="#fff" stroke-width="32" stroke-dasharray="14 18"/>'
    return p + "</g>"


grandpa = lambda x, y, s, **k: person(x, y, s, "#f0b429", "#d8d8d8", glasses=True, **k)
grandma = lambda x, y, s, **k: person(x, y, s, "#7b5ea7", "#bfbfbf", bun=True, **k)
mum = lambda x, y, s, **k: person(x, y, s, "#e0637c", "#3b2417", **k)
kid = lambda x, y, s, **k: person(x, y, s, "#35a7b8", "#2b1a10", **k)
family = lambda: grandma(330, 470, .95) + grandpa(560, 440, 1.05) + mum(790, 460, .98) + kid(960, 600, .68, wave=True)

SKY = lambda a, b: f'<defs><linearGradient id="s" x2="0" y2="1"><stop stop-color="{a}"/><stop offset="1" stop-color="{b}"/></linearGradient></defs><rect width="1280" height="800" fill="url(#s)"/>'
tree = lambda x, y, s, c="#2f7d4f": f'<g transform="translate({x} {y}) scale({s})"><rect x="-12" y="0" width="24" height="150" fill="#7a5230"/><circle cy="-30" r="90" fill="{c}"/><circle cx="-60" cy="20" r="60" fill="{c}"/><circle cx="60" cy="20" r="60" fill="{c}"/></g>'
S = {
    "01-garden": SKY("#bfe6d2", "#e9f7dc") + "".join(tree(x, 330, 1.2 + i % 2 * .3, c) for i, (x, c) in enumerate([(80, "#2f7d4f"), (300, "#3c9460"), (640, "#2f7d4f"), (960, "#3c9460"), (1210, "#2f7d4f")])) + '<rect y="560" width="1280" height="240" fill="#6fb36a"/>' + family(),
    "02-sea": SKY("#7cc8ee", "#d7f1fb") + '<circle cx="1080" cy="150" r="70" fill="#fff3b0"/><rect y="400" width="1280" height="170" fill="#2d8fb5"/><rect y="560" width="1280" height="240" fill="#f1dca7"/>' + family(),
    "03-mountain": SKY("#f7c59f", "#fbe9d0") + '<path d="M0 560 L260 200 L470 470 L720 160 L1010 500 L1180 320 L1280 460 V800 H0Z" fill="#6c8aa5"/><path d="M0 660 Q400 520 760 640 T1280 600 V800 H0Z" fill="#4f7a5c"/>' + family(),
    "04-home": SKY("#a8dcf2", "#eef8fb") + '<path d="M180 330 L640 90 L1100 330Z" fill="#a34a34"/><rect x="250" y="330" width="780" height="330" fill="#f4e3c4"/><rect x="330" y="400" width="130" height="130" fill="#7fb7cc"/><rect x="820" y="400" width="130" height="130" fill="#7fb7cc"/><rect y="640" width="1280" height="160" fill="#7cba6d"/>' + family(),
    "05-market": SKY("#ffe0a8", "#fff4dc") + "".join(f'<rect x="{x}" y="250" width="10" height="400" fill="#7a5230"/><path d="M{x} 250 h240 l-20 80 h-200z" fill="{c}"/>' for x, c in ((20, "#d9502f"), (300, "#2f8f83"), (580, "#e0a21b"), (860, "#c23b5a"), (1100, "#3f6fb5"))) + '<rect y="620" width="1280" height="180" fill="#c9a77a"/>' + family(),
    "06-field": SKY("#8fd0f0", "#f4fbe0") + '<circle cx="200" cy="160" r="60" fill="#ffe27a"/><path d="M0 470 Q500 420 1280 480 V800 H0Z" fill="#a7cf5a"/><path d="M0 580 Q640 520 1280 600 V800 H0Z" fill="#7fb546"/>' + grandma(700, 470, 1) + grandpa(930, 450, 1.08, wave=True),
    "07-night": SKY("#1c2350", "#5a3a76") + "".join(f'<circle cx="{40 + i * 100}" cy="{170 + (i % 3) * 26}" r="17" fill="#ffd36b"/>' for i in range(13)) + '<path d="M900 640 V330 L1000 210 L1100 330 V640Z" fill="#d79a2b"/><path d="M940 330 L1000 150 L1060 330Z" fill="#a6312f"/><rect y="630" width="1280" height="170" fill="#2b2140"/>' + family(),
    "08-dinner": SKY("#f3d6b3", "#f8e8d2") + '<circle cx="640" cy="120" r="56" fill="#fff1bd"/>' + family() + '<rect y="640" width="1280" height="160" fill="#8a5a36"/>' + "".join(f'<ellipse cx="{x}" cy="690" rx="88" ry="26" fill="#fff"/><ellipse cx="{x}" cy="684" rx="56" ry="16" fill="{c}"/>' for x, c in ((260, "#d9502f"), (520, "#6fae4e"), (780, "#e8b13a"), (1040, "#b5533b"))),
}
CUT = {"cutout-grandpa": (470, 700, grandpa(210, 250, 1.4, wave=True, scarf=True)), "cutout-family": (900, 700, grandma(170, 280, 1.2) + grandpa(430, 250, 1.35, scarf=True) + kid(700, 420, .95, wave=True))}

if __name__ == "__main__":
    OUT.mkdir(exist_ok=True)
    with sync_playwright() as p:
        b = p.chromium.launch(); g = b.new_page()
        for n, (w, h, art) in {**{k: (1280, 800, v) for k, v in S.items()}, **CUT}.items():
            g.set_viewport_size({"width": w, "height": h})
            g.set_content(f'<style>body{{margin:0}}</style><svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" style="display:block">{art}</svg>')
            cut = n.startswith("cutout")
            g.screenshot(path=str(OUT / (n + (".png" if cut else ".jpg"))), **({"omit_background": True} if cut else {"type": "jpeg", "quality": 88}))
        b.close()
