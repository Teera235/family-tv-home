"""Takes the README screenshots from the real app page in a browser. Weather, clips and app names are sample data."""
import json, pathlib, sys
from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "docs/images"
APPS = [("com.truedmp.idtv", "TrueID TV"), ("com.google.android.youtube.tv", "YouTube"), ("com.netflix.ninja", "Netflix"), ("com.disney.disneyplus", "Disney+")] + [(f"sample.app{i}", f"App {i}") for i in range(5, 13)]
N = lambda *a: {"number": [{"value": x} for x in a]}
DATA = {
    "apps": [{"pkg": p, "label": n, "art": ""} for p, n in APPS],
    "weather": {"place": "กรุงเทพฯ", "pm": 22, "w": {"current": {"temperature_2m": 27, "weather_code": 2}, "daily": {"time": ["2026-12-26"], "temperature_2m_max": [31], "temperature_2m_min": [22], "precipitation_probability_max": [5]}}},
    "lottery": {"date": "2026-12-17", "data": {"first": N("605203"), "last2": N("01"), "last3f": N("062", "766"), "last3b": N("703", "747"), "near1": N("605202", "605204")}},
    "videos": [{"id": f"abcdefghij{i}", "n": f"New clip {i + 1} from your channel", "t": "x"} for i in range(6)],
    "football": None,
    "inputs": [{"id": f"h{i}", "label": f"HDMI {i}", "type": "hdmi"} for i in (1, 2, 3)],
}
STUB = "const D=%s;D.weather.at=Date.parse('2026-12-26T18:05:00+07:00');window.TV=new Proxy({links:()=>'ข่าวลิเวอร์พูล | https://www.liverpoolfc.com/'},{get:(t,k)=>(...a)=>k in D?JSON.stringify(D[k]):t[k]?t[k](...a):true});" % json.dumps(DATA)
THUMB = '<svg xmlns="http://www.w3.org/2000/svg" width="320" height="180"><rect width="320" height="180" fill="#8e1228"/><circle cx="160" cy="90" r="30" fill="#fff"/><path d="M151 75v30l25-15z" fill="#8e1228"/></svg>'

with sync_playwright() as p:
    b = p.chromium.launch(); c = b.new_context(viewport={"width": 1280, "height": 720}, timezone_id="Asia/Bangkok"); g = c.new_page()
    errors = []; g.on("pageerror", lambda e: errors.append(str(e)))
    g.clock.install(time="2026-12-26T18:05:00+07:00")
    g.route("**/yt/*", lambda r: r.fulfill(body=THUMB, content_type="image/svg+xml")); g.add_init_script(STUB)
    g.goto((ROOT / "app/src/main/assets/www/index.html").as_uri())
    for page in ("home", "today", "football", "clips", "album", "links", "apps", "inputs", "settings", "saver"):
        g.evaluate("p=>show(p)", page); g.clock.run_for(1500); g.wait_for_timeout(900)
        missed = g.evaluate("""()=>{if(page==='saver')return 0;const s=new Set([document.activeElement]),q=[...s];while(q.length){const e=q.shift();for(const k of ['ArrowLeft','ArrowRight','ArrowUp','ArrowDown']){e.focus({preventScroll:true});key(k);const n=document.activeElement;if(!s.has(n)){s.add(n);q.push(n)}}}return $$('#nav button,#'+page+' button').filter(e=>!s.has(e)).length}""")
        if missed: errors.append(f"{page}: {missed} buttons the remote cannot reach")
        g.evaluate("p=>show(p)", page); g.clock.run_for(1500); g.wait_for_timeout(900)
        g.screenshot(path=str(OUT / f"{page}.jpg"), type="jpeg", quality=85)
    b.close()
print("\n".join(errors) or "ok: every button reachable by remote, no page errors")
sys.exit(bool(errors))
