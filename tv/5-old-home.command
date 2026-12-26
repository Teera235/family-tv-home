#!/bin/bash
# Puts the original Google TV Home back. The app stays installed but unused.
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; . "$HERE/common.sh"; . "$HERE/home.sh"
echo "== old home $(date)" >> "$OUT/log.txt"
prepare
if old_home; then echo; echo "กลับเป็นหน้า Home เดิมแล้ว"; else stop "คืนไม่สำเร็จ ดูรายละเอียดในโฟลเดอร์ result อย่าเพิ่งปิด USB debugging"; fi
finish
