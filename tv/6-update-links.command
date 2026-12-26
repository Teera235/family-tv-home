#!/bin/bash
# Sends links.txt, channels.txt and place.txt to the new Home.
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; . "$HERE/common.sh"; . "$HERE/home.sh"
prepare
if send_links; then echo; echo "ส่งลิงก์แล้ว (แสดงได้สูงสุด 5 ลิงก์) ดูที่หน้า ลิงก์ บนทีวี"; feeds; else stop "ส่งไม่สำเร็จ ลง 4-install-home ก่อนหรือยัง"; fi
finish
