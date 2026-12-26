#!/bin/bash
# Installs the new Home, lets a person look at it, and only then switches the Home button to it.
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; . "$HERE/common.sh"; . "$HERE/home.sh"
echo "== install $(date)" >> "$OUT/log.txt"
[ -s "$HERE/../app/putv.apk" ] || stop "ไม่พบ app/putv.apk ต้องรัน app/build.sh ก่อน"
prepare
[ "$(tv 'getprop ro.product.device')" = "lushan" ] || stop "ไม่ใช่ทีวีเครื่องเดิม ยังไม่ได้เปลี่ยนอะไร"
NOW="$(home_now)"
case "$NOW" in "$STOCK"/*|"$APP"/*) ;; *) stop "หน้า Home ตอนนี้คือ '$NOW' ไม่ใช่ตัวที่รู้จัก ยังไม่ได้เปลี่ยนอะไร";; esac
OWN="$(tv 'dumpsys wifi' | grep -oE 'cname=[^ ]+' | sort -u)"
[ -n "$OWN" ] || stop "อ่านข้อมูล Wi-Fi ไม่ได้ ยังไม่ได้เปลี่ยนอะไร"
case "$OWN" in *setupwraith*) stop "Wi-Fi ผูกกับตัวตั้งค่าเริ่มต้น ถ้าไปต่อเน็ตจะหลุด ยังไม่ได้เปลี่ยนอะไร";; esac
echo "กำลังส่งแอปไปที่ทีวี ใช้เวลาสักครู่..."
(cd "$REPO" && "$PY" -I tools/b64push.py "$HERE/../app/putv.apk" /data/local/tmp/putv.apk </dev/null) >> "$OUT/log.txt" 2>&1 || stop "ส่งไฟล์ไม่สำเร็จ หน้า Home เดิมยังอยู่"
R="$(tv 'pm install -r /data/local/tmp/putv.apk; rm -f /data/local/tmp/putv.apk')"; echo "$R" >> "$OUT/log.txt"
case "$R" in *Success*) ;; *) echo "$R"; stop "ติดตั้งไม่สำเร็จ หน้า Home เดิมยังอยู่";; esac
send_links || echo "ส่งลิงก์ไม่สำเร็จ ลอง 6-update-links ทีหลังได้"
R="$(tv "am start -W -n $APP/.MainActivity")"; echo "$R" >> "$OUT/log.txt"
case "$R" in *"Status: ok"*) ;; *) stop "แอปเปิดไม่ขึ้น หน้า Home เดิมยังอยู่";; esac
case "$NOW" in "$APP"/*) echo; echo "อัปเดตแอปแล้ว ปุ่ม Home ใช้หน้าใหม่อยู่แล้ว"; feeds; finish; exit 0;; esac
echo; echo "ดูที่จอทีวี ต้องเห็นหน้าใหม่ ลองกดลูกศรและ OK บนรีโมตดูก่อน"
read -r -p "ถ้าเห็นและกดได้ พิมพ์ y แล้วกด Enter เพื่อใช้เป็นหน้า Home: " A || true
case "${A:-}" in y|Y) ;; *) stop "ยังไม่ได้เปลี่ยนปุ่ม Home แอปลงไว้แล้ว หน้าเดิมยังอยู่";; esac
echo "$STOCK" > "$OUT/home.txt"
for p in "$SETUP" "$STOCK"; do tv "pm disable-user --user 0 $p" >> "$OUT/log.txt"; done
tv "cmd package set-home-activity --user 0 $APP/.MainActivity" >> "$OUT/log.txt"
NEW="$(home_now)"; echo "home=$NEW" >> "$OUT/log.txt"
case "$NEW" in
  "$APP"/*) tv 'input keyevent KEYCODE_HOME' >/dev/null
    echo; echo "เสร็จแล้ว ลองปุ่ม Home, YouTube, Netflix, Input และเสียงบนรีโมต แล้วรีสตาร์ตทีวีหนึ่งครั้ง"
    echo "ถ้ามีอะไรไม่โอเค ดับเบิลคลิก 5-old-home.command จะกลับหน้าเดิม";;
  *) echo "ปุ่ม Home ยังไม่ชี้มาที่หน้าใหม่ กำลังคืนหน้าเดิม..."
    if old_home; then stop "คืนหน้า Home เดิมแล้ว ดูรายละเอียดในโฟลเดอร์ result"
    else stop "ทีวีไม่ตอบ อย่าเพิ่งปิด USB debugging เช็ก Wi-Fi แล้วดับเบิลคลิก 5-old-home.command"; fi;;
esac
finish
