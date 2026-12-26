package com.teerathap.putv;

import android.content.*;
import android.util.Base64;
import java.nio.charset.StandardCharsets;

/** Receives links.txt, channels.txt and place.txt from the computer: am broadcast -n .../.UpdateReceiver --es links BASE64. With no extra it answers when each feed last worked. */
public class UpdateReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        try {
            boolean any = false;
            for (String k : new String[]{"links", "channels", "place"}) {
                String b = i.getStringExtra(k); if (b == null) continue; any = true;
                Store.write(c, k + ".txt", new String(Base64.decode(b, Base64.DEFAULT), StandardCharsets.UTF_8));
                if (k.equals("channels")) Feeds.forget(c, "videos.json"); if (k.equals("place")) Feeds.forget(c, "weather.json");
            }
            if (any) { MainActivity.reload(); MainActivity.refetch(); }
            setResult(1, any ? "saved" : String.valueOf(Store.read(c, "status.json")), null);
        } catch (Exception e) { setResult(3, "failed", null); }
    }
}
