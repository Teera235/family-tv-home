#!/bin/bash
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; . "$HERE/common.sh"
[ -s "$OUT/home.txt" ] || stop "ยังไม่เคยรัน 1-clean-tv จึงไม่มีอะไรให้ย้อน"
prepare
"$REPO/tools/restore.sh" "$HERE/toshiba.txt" "$(cat "$OUT/home.txt")" 2>&1 | tee "$OUT/undo.txt"
[ "${PIPESTATUS[0]}" -eq 0 ] && echo "เปิดแอปกลับแล้ว รีสตาร์ตทีวีหนึ่งครั้ง" || echo "ย้อนไม่ครบ ดูรายละเอียดในโฟลเดอร์ result"
finish
