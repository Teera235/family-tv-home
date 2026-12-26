# Shared by 4, 5 and 6.
APP=com.teerathap.putv; STOCK=com.google.android.apps.tv.launcherx; SETUP=com.google.android.tungsten.setupwraith
home_now() { tv 'cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME' | tail -n 1; }
old_home() {
  local p; for p in "$STOCK" "$SETUP"; do tv "pm enable --user 0 $p" >> "$OUT/log.txt"; done
  tv "cmd package set-home-activity --user 0 $STOCK/.home.HomeActivity" >> "$OUT/log.txt"
  case "$(home_now)" in "$STOCK"/*) tv 'input keyevent KEYCODE_HOME' >/dev/null; return 0;; esac; return 1
}
send_links() {
  local k b r x=""
  for k in links channels place; do [ -s "$HERE/$k.txt" ] || continue; b="$(base64 < "$HERE/$k.txt" | tr -d '\n')"; x="$x --es $k '$b'"; done
  r="$(tv "am broadcast --include-stopped-packages -n $APP/.UpdateReceiver$x")"; echo "$r" >> "$OUT/log.txt"
  case "$r" in *result=1*) return 0;; esac; return 1
}
# What the TV really got from the internet. Reading only.
feeds() {
  echo "รอทีวีดึงข้อมูลจากเน็ต 30 วินาที..."; sleep "${FEED_WAIT:-30}"
  local r; r="$(tv "am broadcast --include-stopped-packages -n $APP/.UpdateReceiver")"; echo "$r" > "$OUT/feeds.txt"
  for k in football:บอล weather:อากาศ videos:คลิป lottery:สลาก; do
    case "$r" in *"\"${k%%:*}.json\":\"ok"*) echo "  ${k##*:}: มาแล้ว";; *) echo "  ${k##*:}: ยังไม่มา";; esac; done
}
