package com.teerathap.putv;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.media.tv.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.lang.ref.WeakReference;
import java.net.*;
import java.util.*;
import org.json.*;

/** Home screen. The page itself lives in assets/www; this class gives it apps, inputs, settings and the remote. */
public class MainActivity extends Activity {
    static final String HOST = "putv.local", ROOT = "https://" + HOST + "/";
    private static WeakReference<MainActivity> live = new WeakReference<>(null);
    private final Handler main = new Handler(Looper.getMainLooper());
    private WebView web;
    private boolean ready, okDown;
    private int crashes;
    private volatile boolean fetching;

    @Override protected void onCreate(Bundle b) { super.onCreate(b); live = new WeakReference<>(this); build(); }

    private void build() {
        ready = false;
        try { web = new WebView(this); } catch (RuntimeException e) { web = null; plain(); return; }
        web.setBackgroundColor(0xFF0D0506);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true); s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true);
        s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setTextZoom(100);
        web.setVerticalScrollBarEnabled(false); web.setHorizontalScrollBarEnabled(false);
        web.addJavascriptInterface(new Bridge(), "TV");
        web.setWebViewClient(new WebViewClient() {
            // Everything this page may load comes from the APK. Nothing on the internet ever sees the bridge.
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return !HOST.equals(r.getUrl().getHost()); }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return serve(r.getUrl()); }
            @Override public void onPageFinished(WebView v, String u) { ready = true; }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                if (v != web) return true;
                web = null; ready = false; ((ViewGroup) v.getParent()).removeView(v); v.destroy();
                if (++crashes > 3) plain(); else main.postDelayed(() -> { if (!isDestroyed()) build(); }, 500);
                return true;
            }
        });
        setContentView(web); web.requestFocus(); web.loadUrl(ROOT + "index.html");
    }

    private WebResourceResponse serve(Uri u) {
        try {
            if (HOST.equals(u.getHost()) && u.getPath() != null && !u.getPath().contains("..")) {
                String p = u.getPath().substring(1);
                if (p.startsWith("icon/")) return new WebResourceResponse("image/png", null, new ByteArrayInputStream(art(p.substring(5))));
                if (p.startsWith("yt/")) return new WebResourceResponse("image/jpeg", null, new ByteArrayInputStream(Feeds.thumb(getApplicationContext(), p.substring(3))));
                String m = p.endsWith(".html") ? "text/html" : p.endsWith(".js") ? "text/javascript" : p.endsWith(".jpg") ? "image/jpeg" : p.endsWith(".woff2") ? "font/woff2" : "application/octet-stream";
                return new WebResourceResponse(m, m.startsWith("text") ? "utf-8" : null, getAssets().open("www/" + p));
            }
        } catch (Exception ignored) { }
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not found", null, new ByteArrayInputStream(new byte[0]));
    }

    private Drawable banner(String pkg) throws PackageManager.NameNotFoundException {
        PackageManager pm = getPackageManager(); Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        Drawable d = i != null && i.getComponent() != null ? pm.getActivityBanner(i.getComponent()) : null;
        return d != null ? d : pm.getApplicationBanner(pkg);
    }
    private byte[] art(String pkg) throws Exception {
        Drawable d = banner(pkg); boolean wide = d != null; if (!wide) d = getPackageManager().getApplicationIcon(pkg);
        Bitmap b = Bitmap.createBitmap(wide ? 480 : 192, wide ? 270 : 192, Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, b.getWidth(), b.getHeight()); d.draw(new Canvas(b));
        ByteArrayOutputStream o = new ByteArrayOutputStream(); b.compress(Bitmap.CompressFormat.PNG, 100, o); b.recycle(); return o.toByteArray();
    }

    /** Used only if the WebView cannot run (for example while the Play Store is updating it): never a black screen. */
    private void plain() {
        List<String[]> rows = new ArrayList<>(); rows.add(new String[]{"", "ลองเปิดหน้านี้อีกครั้ง"});
        for (String[] a : apps()) rows.add(a);
        rows.add(new String[]{"*", "ตั้งค่าทีวี"});
        List<String> names = new ArrayList<>(); for (String[] r : rows) names.add(r[1]);
        ListView l = new ListView(this); l.setPadding(80, 40, 80, 40); l.setBackgroundColor(0xFF3A0612);
        l.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        l.setOnItemClickListener((p, v, i, id) -> { String k = rows.get(i)[0]; if (k.isEmpty()) { crashes = 0; build(); } else if (k.equals("*")) go(new Intent(Settings.ACTION_SETTINGS)); else launch(k); });
        setContentView(l); l.requestFocus();
    }

    private List<String[]> apps() {
        PackageManager pm = getPackageManager(); Map<String, String> m = new HashMap<>();
        for (String c : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER})
            for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(c), 0)) {
                String p = r.activityInfo.packageName;
                if (!p.equals(getPackageName()) && !m.containsKey(p)) m.put(p, String.valueOf(r.activityInfo.applicationInfo.loadLabel(pm)));
            }
        List<String> first = Arrays.asList("com.truedmp.idtv", "com.google.android.youtube.tv", "com.netflix.ninja", "com.disney.disneyplus", "in.startv.hotstar.dplus.tv", "com.beci.thaitv3android", "com.ais.mimo.aisplay.tv");
        List<String[]> out = new ArrayList<>(); for (Map.Entry<String, String> e : m.entrySet()) out.add(new String[]{e.getKey(), e.getValue()});
        out.sort((a, b) -> { int x = first.indexOf(a[0]), y = first.indexOf(b[0]); if (x < 0) x = 99; if (y < 0) y = 99; return x != y ? x - y : a[1].compareToIgnoreCase(b[1]); });
        return out;
    }
    private boolean go(Intent i) {
        try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return true; } catch (RuntimeException e) { return false; }
    }
    private boolean launch(String pkg) {
        PackageManager pm = getPackageManager(); Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        return i != null && go(i);
    }

    class Bridge {
        @JavascriptInterface public String apps() {
            JSONArray a = new JSONArray();
            for (String[] x : MainActivity.this.apps()) {
                String art = "icon"; try { if (banner(x[0]) != null) art = "banner"; } catch (Exception ignored) { }
                try { a.put(new JSONObject().put("pkg", x[0]).put("label", x[1]).put("art", art)); } catch (JSONException ignored) { }
            }
            return a.toString();
        }
        @JavascriptInterface public boolean launch(String p) { return MainActivity.this.launch(p); }
        @JavascriptInterface public String links() { return Store.read(MainActivity.this, "links.txt"); }
        @JavascriptInterface public String football() { return Store.read(MainActivity.this, "football.json"); }
        @JavascriptInterface public String weather() { return Store.read(MainActivity.this, "weather.json"); }
        @JavascriptInterface public String lottery() { return Store.read(MainActivity.this, "lottery.json"); }
        @JavascriptInterface public String videos() { return Store.read(MainActivity.this, "videos.json"); }
        @JavascriptInterface public boolean video(String id) {
            if (!id.matches(Feeds.VIDEO)) return false;
            Uri u = Uri.parse("https://www.youtube.com/watch?v=" + id);
            return go(new Intent(Intent.ACTION_VIEW, u).setPackage("com.google.android.youtube.tv")) || go(new Intent(Intent.ACTION_VIEW, u));
        }
        @JavascriptInterface public boolean store(String q) {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?c=apps&q=" + Uri.encode(q)));
            return go(i.setPackage("com.android.vending")) || MainActivity.this.launch("com.android.vending");
        }
        @JavascriptInterface public boolean web(String u, String name) {
            String s = Uri.parse(u).getScheme();
            return ("https".equalsIgnoreCase(s) || "http".equalsIgnoreCase(s)) && go(new Intent(MainActivity.this, WebActivity.class).putExtra("url", u));
        }
        @JavascriptInterface public boolean settings(String w) {
            String a = "wifi".equals(w) ? Settings.ACTION_WIFI_SETTINGS : "sound".equals(w) ? Settings.ACTION_SOUND_SETTINGS : "display".equals(w) ? Settings.ACTION_DISPLAY_SETTINGS : "bluetooth".equals(w) ? Settings.ACTION_BLUETOOTH_SETTINGS : Settings.ACTION_SETTINGS;
            return go(new Intent(a)) || go(new Intent(Settings.ACTION_SETTINGS));
        }
        @JavascriptInterface public String inputs() {
            JSONArray a = new JSONArray(); TvInputManager m = (TvInputManager) getSystemService(TV_INPUT_SERVICE); if (m == null) return "[]";
            List<TvInputInfo> l = new ArrayList<>(); boolean tuner = false;
            for (TvInputInfo i : m.getTvInputList()) {
                if (i.isPassthroughInput() && !i.isHidden(MainActivity.this) && i.getParentId() == null) l.add(i);
                if (i.getType() == TvInputInfo.TYPE_TUNER) tuner = true;
            }
            l.sort((x, y) -> { int p = x.getType() == TvInputInfo.TYPE_HDMI ? 0 : 1, q = y.getType() == TvInputInfo.TYPE_HDMI ? 0 : 1; return p != q ? p - q : x.getId().compareTo(y.getId()); });
            try {
                for (TvInputInfo i : l) { CharSequence n = i.loadCustomLabel(MainActivity.this); if (n == null || n.length() == 0) n = i.loadLabel(MainActivity.this); a.put(new JSONObject().put("id", i.getId()).put("label", String.valueOf(n)).put("type", i.getType() == TvInputInfo.TYPE_HDMI ? "hdmi" : "other")); }
                if (tuner) a.put(new JSONObject().put("id", "tuner").put("label", "เสาอากาศ").put("type", "tuner"));
            } catch (JSONException ignored) { }
            return a.toString();
        }
        @JavascriptInterface public boolean input(String id) {
            if ("tuner".equals(id)) return go(new Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI).setPackage("com.vt.tv.tvcenter")) || MainActivity.this.launch("com.vt.tv.tvcenter");
            Uri u = TvContract.buildChannelUriForPassthroughInput(id);
            Intent i = new Intent(Intent.ACTION_VIEW).setDataAndType(u, "vnd.android.cursor.item/channel");
            return go(new Intent(i).setPackage("com.vt.tv.tvcenter")) || go(new Intent(i)) || go(new Intent(Intent.ACTION_VIEW, u));
        }
    }

    private void js(String s) { if (web != null && ready) web.evaluateJavascript(s, null); }
    static void reload() { MainActivity a = live.get(); if (a != null) a.main.post(() -> a.js("resume(true)")); }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (web == null) return super.dispatchKeyEvent(e);
        String k;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_LEFT: k = "ArrowLeft"; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: k = "ArrowRight"; break;
            case KeyEvent.KEYCODE_DPAD_UP: k = "ArrowUp"; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: k = "ArrowDown"; break;
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER: case KeyEvent.KEYCODE_NUMPAD_ENTER: k = "Enter"; break;
            case KeyEvent.KEYCODE_BACK: k = "Back"; break;
            default: return super.dispatchKeyEvent(e);
        }
        if (k.equals("Enter")) {   // act on release, so the app that opens never receives half of the press
            if (e.getAction() == KeyEvent.ACTION_DOWN) { if (e.getRepeatCount() == 0) okDown = true; }
            else if (okDown) { okDown = false; js("key('Enter')"); }
        } else if (e.getAction() == KeyEvent.ACTION_DOWN && (!k.equals("Back") || e.getRepeatCount() == 0)) js("key('" + k + "')");
        return true;
    }
    @Override public void onBackPressed() { }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); js("goHome()"); }
    @Override protected void onResume() {
        super.onResume(); if (web != null) { web.onResume(); web.requestFocus(); } js("resume()");
        main.removeCallbacks(poll); main.post(poll);
    }
    @Override protected void onPause() { okDown = false; main.removeCallbacks(poll); if (web != null) web.onPause(); super.onPause(); }
    @Override protected void onDestroy() { main.removeCallbacksAndMessages(null); if (web != null) web.destroy(); web = null; super.onDestroy(); }

    /** Every feed keeps its own refresh time. A failed feed is retried after 10 minutes and the old data stays. */
    private final Runnable poll = new Runnable() {
        @Override public void run() {
            main.postDelayed(this, 10 * 60000L);
            if (fetching) return;
            fetching = true; Context c = getApplicationContext();
            new Thread(() -> { try { if (Feeds.refresh(c)) reload(); } finally { fetching = false; } }).start();
        }
    };
    static void refetch() { MainActivity a = live.get(); if (a != null) a.main.postDelayed(() -> { if (a.isDestroyed()) return; if (a.fetching) refetch(); else { a.main.removeCallbacks(a.poll); a.main.post(a.poll); } }, 1000); }
}
