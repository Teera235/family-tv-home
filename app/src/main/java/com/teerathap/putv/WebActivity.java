package com.teerathap.putv;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.Toast;

/** Opens one of the saved links. Arrows move a pointer, OK clicks, the screen edge scrolls, Back leaves. No bridge here. */
public class WebActivity extends Activity {
    private WebView web; private FrameLayout root; private Pointer dot; private View full; private WebChromeClient.CustomViewCallback fullCb;
    private float x, y;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        root = new FrameLayout(this); setContentView(root);
        try { web = new WebView(this); } catch (RuntimeException e) { finish(); return; }
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true);
        s.setAllowFileAccess(false); s.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { String p = r.getUrl().getScheme(); return !"https".equalsIgnoreCase(p) && !"http".equalsIgnoreCase(p); }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) { if (r.isForMainFrame()) Toast.makeText(WebActivity.this, "เปิดหน้านี้ไม่ได้ กดย้อนกลับแล้วลองใหม่", Toast.LENGTH_LONG).show(); }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) { root.removeView(v); v.destroy(); web = null; finish(); return true; }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View v, CustomViewCallback c) { if (full != null) { c.onCustomViewHidden(); return; } full = v; fullCb = c; root.addView(v, 1); getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); }
            @Override public void onHideCustomView() { if (full != null) root.removeView(full); full = null; fullCb = null; getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); }
        });
        root.addView(web); dot = new Pointer(); root.addView(dot); web.requestFocus();
        open(getIntent());
    }
    private void open(Intent i) { String u = i.getStringExtra("url"); if (u == null) finish(); else web.loadUrl(u); }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); if (web != null) open(i); }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode(), dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0, dy = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER;
        if (web == null || (dx == 0 && dy == 0 && !ok)) return super.dispatchKeyEvent(e);
        int w = root.getWidth(), h = root.getHeight(); if (w == 0) return true;
        if (x == 0 && y == 0) { x = w / 2f; y = h / 2f; }
        if (ok) { if (e.getAction() == KeyEvent.ACTION_UP) tap(); return true; }
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            float step = h / 45f * Math.min(1 + e.getRepeatCount() / 4f, 4); x += dx * step; y += dy * step;
            float edge = h * 0.06f;
            if (y < edge) { y = edge; web.scrollBy(0, Math.max(-(int) (step * 2), -web.getScrollY())); }
            if (y > h - edge) { y = h - edge; if (web.canScrollVertically(1)) web.scrollBy(0, (int) (step * 2)); }
            x = Math.max(8, Math.min(w - 8, x)); dot.show();
        }
        return true;
    }
    private void tap() {
        long t = SystemClock.uptimeMillis(); View target = full != null ? full : web; dot.show();
        for (int a : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) { MotionEvent m = MotionEvent.obtain(t, t + (a == MotionEvent.ACTION_UP ? 60 : 0), a, x, y, 0); m.setSource(InputDevice.SOURCE_TOUCHSCREEN); target.dispatchTouchEvent(m); m.recycle(); }
    }
    @Override public void onBackPressed() { if (full != null && fullCb != null) fullCb.onCustomViewHidden(); else if (web != null && web.canGoBack()) web.goBack(); else finish(); }
    @Override protected void onPause() { if (web != null) web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); }
    @Override protected void onStop() { super.onStop(); finish(); }   // leaving the page also stops its sound
    @Override protected void onDestroy() { if (web != null) { root.removeAllViews(); web.destroy(); web = null; } super.onDestroy(); }

    private class Pointer extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final Runnable hide = () -> setVisibility(INVISIBLE);
        Pointer() { super(WebActivity.this); setFocusable(false); }
        void show() { setVisibility(VISIBLE); invalidate(); removeCallbacks(hide); postDelayed(hide, 5000); }
        @Override public boolean onTouchEvent(MotionEvent e) { return false; }
        @Override protected void onDraw(Canvas c) {
            float r = getHeight() / 50f, px = x == 0 ? getWidth() / 2f : x, py = y == 0 ? getHeight() / 2f : y;
            p.setStyle(Paint.Style.FILL); p.setColor(0x66C81E3A); c.drawCircle(px, py, r, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(r / 4); p.setColor(Color.WHITE); c.drawCircle(px, py, r, p);
            p.setStyle(Paint.Style.FILL); c.drawCircle(px, py, r / 5, p);
        }
    }
}
