#!/bin/bash
# Read only: nothing on the TV is changed.
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; . "$HERE/common.sh"
prepare
{ tv 'cmd wifi status'; } > "$OUT/wifi-status.txt" 2>&1
{ tv 'cmd wifi list-networks'; } > "$OUT/wifi-networks.txt" 2>&1
# Keep only which app owns each saved network, never passwords.
RAW="$(tv 'dumpsys wifi')" || stop "อ่านข้อมูล Wi-Fi ไม่ได้"
printf '%s\n' "$RAW" | grep -oE 'cname=[^ ]+' | sort | uniq -c > "$OUT/wifi-owners.txt"
tv 'cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME' > "$OUT/home-apps.txt"
echo; if [ ! -s "$OUT/wifi-owners.txt" ]; then echo "อ่านเจ้าของเครือข่ายไม่เจอ ดูรายละเอียดในโฟลเดอร์ result"
elif grep -q setupwraith "$OUT/wifi-owners.txt"; then echo "พบเครือข่ายที่ผูกกับตัวตั้งค่าเริ่มต้น ต้องจัดการก่อนเปลี่ยนหน้า Home"
else echo "ผ่าน Wi-Fi ไม่ได้ผูกกับตัวตั้งค่าเริ่มต้น"; fi
echo "ยังไม่ได้เปลี่ยนอะไรบนทีวี"
finish
