package com.teerathap.putv;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Small text files in the app's private folder. */
final class Store {
    static String read(Context c, String name) {
        try (InputStream in = new FileInputStream(new File(c.getFilesDir(), name))) { return all(in, 4 << 20); }
        catch (IOException e) { return null; }
    }
    static void write(Context c, String name, String text) throws IOException {
        File tmp = new File(c.getFilesDir(), name + ".tmp");
        try (OutputStream o = new FileOutputStream(tmp)) { o.write(text.getBytes(StandardCharsets.UTF_8)); }
        if (!tmp.renameTo(new File(c.getFilesDir(), name))) throw new IOException("rename " + name);
    }
    static String all(InputStream in, int max) throws IOException { return new String(bytes(in, max), StandardCharsets.UTF_8); }
    static byte[] bytes(InputStream in, int max) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream(); byte[] buf = new byte[16384]; int n;
        while ((n = in.read(buf)) > 0) { b.write(buf, 0, n); if (b.size() > max) throw new IOException("too large"); }
        return b.toByteArray();
    }
    private Store() {}
}
