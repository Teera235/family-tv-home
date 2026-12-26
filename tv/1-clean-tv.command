#!/bin/bash
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; . "$HERE/common.sh"
date > "$OUT/log.txt"
prepare
DEVICE="$(tv 'getprop ro.product.device')" || stop "อ่านรหัสบอร์ดไม่ได้"
BUILD="$(tv 'getprop ro.build.id')" || stop "อ่าน build ไม่ได้"
FULL="$(tv 'getprop ro.build.fingerprint')" || stop "อ่าน fingerprint ไม่ได้"
MODEL="$(tv 'getprop ro.product.model')" || stop "อ่านรุ่นไม่ได้"
tv 'pm list packages' > "$OUT/packages.txt" || stop "อ่านรายชื่อแอปไม่ได้"
tv 'pm list packages -d' > "$OUT/disabled-before.txt" || stop "อ่านรายชื่อแอปที่ปิดอยู่ไม่ได้"
HOMEAPP="$(tv 'cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME' | tail -n 1 | cut -d/ -f1)"
printf 'model=%s\ndevice=%s\nbuild=%s\nfingerprint=%s\nhome=%s\n' "$MODEL" "$DEVICE" "$BUILD" "$FULL" "$HOMEAPP" | tee "$OUT/tv.txt"
[ "$DEVICE" = "lushan" ] || stop "บอร์ดคือ '$DEVICE' ไม่ใช่ lushan ยังไม่ได้เปลี่ยนอะไรบนทีวี"
case "$BUILD" in STT2.230929.001*) ;; *) stop "build คือ '$BUILD' ไม่ตรงกับ list ยังไม่ได้เปลี่ยนอะไรบนทีวี";; esac
case "$HOMEAPP" in com.google.android.apps.tv.launcherx|com.google.android.tvlauncher) ;;
  *) stop "หน้า Home คือ '$HOMEAPP' ไม่ใช่ตัวที่รู้จัก ยังไม่ได้เปลี่ยนอะไรบนทีวี";; esac
[ -f "$OUT/home.txt" ] || echo "$HOMEAPP" > "$OUT/home.txt"
echo; echo "ตรงรุ่น จะปิดแอปที่มีอยู่บนทีวีดังนี้ (ไม่ได้ลบ เปิดกลับได้):"
grep -v '^#' "$HERE/toshiba.txt" | while read -r p; do
  grep -qxF "package:$p" "$OUT/packages.txt" && echo "  $p"; done
echo; read -r -p "พิมพ์ y แล้วกด Enter เพื่อปิด: " A || true
case "${A:-}" in y|Y) ;; *) stop "ยกเลิก ยังไม่ได้เปลี่ยนอะไรบนทีวี";; esac
"$REPO/tools/disable.sh" "$HERE/toshiba.txt" 2>&1 | tee -a "$OUT/log.txt"
RC=${PIPESTATUS[0]}; echo "disable rc=$RC" >> "$OUT/log.txt"
tv 'pm list packages -d' > "$OUT/disabled-after.txt"
echo; if [ "$RC" -eq 0 ]; then echo "เสร็จแล้ว รีสตาร์ตทีวีหนึ่งครั้ง แล้วลอง Home, Wi-Fi, HDMI และรีโมต"
else echo "มีบางตัวไม่สำเร็จ ดูรายละเอียดในโฟลเดอร์ result"; fi
finish
