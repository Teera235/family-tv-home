package com.teerathap.putv;

import android.content.Context;
import android.util.Xml;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;
import org.xmlpull.v1.XmlPullParser;

/** Fetches everything the Home shows from the internet and keeps the last good copy of each. */
final class Feeds {
    static final String VIDEO = "[A-Za-z0-9_-]{11}";
    private static final Map<String, Long> tried = new java.util.concurrent.ConcurrentHashMap<>();
    interface Job { String get() throws Exception; }

    static synchronized boolean refresh(Context c) {
        boolean b = one(c, "football.json", 180, () -> {
            String t = http("https://fixturedownload.com/feed/json/epl-2026", null);
            if (new JSONArray(t).length() < 300) throw new IOException("short"); return t;
        });
        b |= one(c, "weather.json", 60, () -> weather(c));
        b |= one(c, "lottery.json", 60, () -> {
            JSONObject r = new JSONObject(http("https://www.glo.or.th/api/lottery/getLatestLottery", "{}")).getJSONObject("response");
            r.getString("date"); r.getJSONObject("data").getJSONObject("first").getJSONArray("number").getJSONObject(0).getString("value"); return r.toString();
        });
        b |= one(c, "videos.json", 120, () -> videos(c));
        return b;
    }
    /** After the computer sends a new file: fetch what depends on it again. */
    static void forget(Context c, String name) { new File(c.getFilesDir(), name).delete(); tried.remove(name); }

    private static boolean one(Context c, String name, int minutes, Job j) {
        long now = System.currentTimeMillis(), age = now - new File(c.getFilesDir(), name).lastModified(); Long t = tried.get(name);
        if ((age >= 0 && age < minutes * 60000L) || (t != null && Math.abs(now - t) < 9 * 60000L)) return false;
        tried.put(name, now); String at = new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date());
        try { Store.write(c, name, j.get()); note(c, name, "ok " + at); return true; }
        catch (Exception e) { note(c, name, "FAILED " + at + " " + e.getClass().getSimpleName() + " " + e.getMessage()); return false; }
    }
    private static void note(Context c, String name, String text) {
        try { String o = Store.read(c, "status.json"); JSONObject s = o == null ? new JSONObject() : new JSONObject(o); s.put(name, text); Store.write(c, "status.json", s.toString()); } catch (Exception ignored) { }
    }

    private static String weather(Context c) throws Exception {
        String name = "กรุงเทพฯ"; double la = 13.7563, lo = 100.5018;
        for (String[] r : rows(c, "place.txt")) { String[] p = r[1].split(","); if (p.length == 2) { name = r[0]; la = Double.parseDouble(p[0].trim()); lo = Double.parseDouble(p[1].trim()); break; } }
        String q = String.format(Locale.US, "?latitude=%.4f&longitude=%.4f&timezone=Asia%%2FBangkok", la, lo);
        JSONObject o = new JSONObject().put("place", name).put("at", System.currentTimeMillis());
        o.put("w", new JSONObject(http("https://api.open-meteo.com/v1/forecast" + q + "&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max&forecast_days=3", null)));
        try { o.put("pm", new JSONObject(http("https://air-quality-api.open-meteo.com/v1/air-quality" + q + "&current=pm2_5", null)).getJSONObject("current").getDouble("pm2_5")); } catch (Exception ignored) { }
        o.getJSONObject("w").getJSONObject("current").getDouble("temperature_2m"); return o.toString();
    }

    private static String videos(Context c) throws Exception {
        List<String[]> ch = rows(c, "channels.txt"); if (ch.isEmpty()) ch.add(new String[]{"ลิเวอร์พูล", "UC9LQwHZoucFT94I2h6JOcjw"});
        List<JSONObject> all = new ArrayList<>(); Exception last = null; int good = 0;
        for (String[] r : ch.subList(0, Math.min(8, ch.size()))) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("UC[A-Za-z0-9_-]{22}").matcher(r[1]); if (!m.find()) continue;
            try { all.addAll(parse(http("https://www.youtube.com/feeds/videos.xml?channel_id=" + m.group(), null), r[0])); good++; } catch (Exception e) { last = e; }
        }
        if (good == 0) throw last != null ? last : new IOException("no channels");
        all.sort((a, b) -> b.optString("t").compareTo(a.optString("t")));
        return new JSONArray(all.subList(0, Math.min(24, all.size()))).toString();
    }
    private static List<JSONObject> parse(String xml, String channel) throws Exception {
        List<JSONObject> out = new ArrayList<>(); XmlPullParser p = Xml.newPullParser(); p.setInput(new StringReader(xml)); JSONObject v = null; boolean isShort = false;
        for (int e = p.getEventType(); e != XmlPullParser.END_DOCUMENT; e = p.next()) {
            String n = p.getName();
            if (e == XmlPullParser.START_TAG) {
                if ("entry".equals(n)) { v = new JSONObject().put("c", channel); isShort = false; }
                else if (v == null) continue;
                else if ("yt:videoId".equals(n) || "videoId".equals(n)) v.put("id", p.nextText().trim());
                else if ("title".equals(n)) v.put("n", p.nextText().trim());
                else if ("published".equals(n)) v.put("t", p.nextText().trim());
                else if ("link".equals(n)) { String h = p.getAttributeValue(null, "href"); isShort = h != null && h.contains("/shorts/"); }
            } else if (e == XmlPullParser.END_TAG && "entry".equals(n) && v != null) { if (!isShort && v.optString("id").matches(VIDEO)) out.add(v); v = null; }
        }
        return out;
    }
    static byte[] thumb(Context c, String id) throws IOException {
        if (!id.matches(VIDEO)) throw new IOException("id");
        File dir = new File(c.getCacheDir(), "yt"), f = new File(dir, id); dir.mkdirs();
        if (f.length() == 0) {
            byte[] b = bytes("https://i.ytimg.com/vi/" + id + "/mqdefault.jpg", null);
            File[] old = dir.listFiles(); if (old != null && old.length > 80) for (File o : old) o.delete();
            File t = File.createTempFile("t", null, dir); try (OutputStream o = new FileOutputStream(t)) { o.write(b); } t.renameTo(f); return b;
        }
        try (InputStream in = new FileInputStream(f)) { return Store.bytes(in, 2 << 20); }
    }

    /** "name | value" lines, # for comments, same as links.txt */
    private static List<String[]> rows(Context c, String file) {
        List<String[]> l = new ArrayList<>(); String t = Store.read(c, file); if (t == null) return l;
        for (String s : t.replace("\uFEFF", "").split("\\r?\\n")) { int i = s.indexOf('|'); if (i > 0 && !s.trim().startsWith("#")) l.add(new String[]{s.substring(0, i).trim(), s.substring(i + 1).trim()}); }
        return l;
    }
    private static String http(String url, String post) throws IOException { return new String(bytes(url, post), StandardCharsets.UTF_8); }
    private static byte[] bytes(String url, String post) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        try {
            h.setConnectTimeout(15000); h.setReadTimeout(20000);
            if (post != null) { h.setRequestMethod("POST"); h.setDoOutput(true); h.setRequestProperty("Content-Type", "application/json"); try (OutputStream o = h.getOutputStream()) { o.write(post.getBytes(StandardCharsets.UTF_8)); } }
            if (h.getResponseCode() != 200) throw new IOException("http " + h.getResponseCode());
            try (InputStream in = h.getInputStream()) { return Store.bytes(in, 4 << 20); }
        } finally { h.disconnect(); }
    }
    private Feeds() {}
}
