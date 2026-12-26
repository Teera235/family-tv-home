# Shared by the two .command files. Compatible with macOS bash 3.2.
export LC_ALL=en_US.UTF-8
unset FORCE_SETUPWRAITH FORCE_HOME TVINPUT_ALLOW HANDLERS_ALLOW
REPO="$HERE/cleanyourtv"; PY="$REPO/tools/venv/bin/python"; OUT="$HERE/result"
mkdir -p "$OUT"
finish() { echo; read -r -p "กด Enter เพื่อปิด " _ || true; }
stop() { echo; echo "หยุด: $*"; echo "STOP: $*" >> "$OUT/log.txt"; finish; exit 1; }
tv() { (cd "$REPO" && "$PY" -I tools/tv.py "$1" </dev/null | tr -d '\r'); }
prepare() {
  # The debloat and ADB tools come from gathin23/cleanyourtv, pinned to the version this was tested with.
  if [ ! -d "$REPO/tools" ]; then
    git clone -q https://github.com/gathin23/cleanyourtv "$REPO" && git -C "$REPO" checkout -q 3fec8ad83ab18090aa54b6e74e224f738ab8a088 \
      || stop "ดาวน์โหลด cleanyourtv ไม่สำเร็จ เช็กอินเทอร์เน็ตแล้วลองใหม่"
  fi
  python3 -c 'import sys; sys.exit(sys.version_info < (3,9))' 2>/dev/null \
    || stop "ไม่พบ Python 3.9 ขึ้นไปบนเครื่องนี้"
  if ! "$PY" -c 'import adb_shell, cryptography' 2>/dev/null; then
    echo "กำลังเตรียมเครื่องมือ (ครั้งแรกครั้งเดียว)..."
    { python3 -m venv "$REPO/tools/venv" && "$PY" -m pip install -q -r "$REPO/tools/requirements.txt"; } \
      || stop "ติดตั้งเครื่องมือไม่สำเร็จ เช็กอินเทอร์เน็ตแล้วลองใหม่"
  fi
  read -r -p "IP ของทีวี (เกี่ยวกับ > สถานะ): " TV_HOST || true
  printf '%s' "$TV_HOST" | grep -qE '^[0-9]{1,3}(\.[0-9]{1,3}){3}$' || stop "รูปแบบ IP ไม่ถูกต้อง"
  export TV_HOST
  echo "กำลังต่อทีวี ถ้ามีหน้าต่างถามบนจอทีวี ให้กดอนุญาต"
  (cd "$REPO" && "$PY" -I tools/tv.py --probe </dev/null) 2>&1 | tee "$OUT/probe.txt"
  [ "${PIPESTATUS[0]}" -eq 0 ] || stop "ต่อทีวีไม่ได้ เช็ก USB debugging, IP และ Wi-Fi แล้วลองใหม่"
}
