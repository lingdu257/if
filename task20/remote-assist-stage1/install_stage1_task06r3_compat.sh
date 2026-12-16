#!/usr/bin/env bash
# Task20 Stage 1 compatibility installer for either the untouched Task05 R1
# baseline or the already-deployed Task06 R3 baseline. No control/session routes.
set -Eeuo pipefail
umask 077

B=/opt/hymn-remote
P=$(cd -- "$(dirname -- "$0")/.." && pwd)
DB=/var/lib/hymn-remote/pairing.sqlite3
LOCK=/run/lock/hymn-remote-install.lock

fail(){ echo "TASK20_STAGE1_PREFLIGHT_FAILED: $*" >&2; exit 1; }
sha(){ sha256sum -- "$1" | awk '{print $1}'; }

exec 9>"$LOCK"
flock -n 9 || fail 'another hymn-remote installation/rollback is running'

for u in hymn-studio nginx hymn-remote; do
  systemctl is-active --quiet "$u" || fail "service is not active: $u"
done
nginx -t || fail 'nginx configuration test failed'

# Accept only two complete, known states; reject mixed or unknown files.
TASK05_APP=2ac1c71b07999b870826cf1240598d3311f8fd46a40af083a86351ef2cae44a3
TASK05_LOC=e7d9855aa5f49b19c94d5bf98640b48ce6c9ea95e963041c62aaeed2e12cf174
TASK06_APP=a015cffd6df7b27e8977df6b918c10d69c39e16ff4fe690b7d4619e7a8b8df53
TASK06_LOC=3a431e7dd33c1fb0eece6f48b8825371b688c9ab3b8bc6c0f12189e14bc0cb9d
TASK06_INV=8130415cb929faa60a5d3eb865ef90d6a7d3d3bb5143e40f1cdd2385a68cee2b

APP_NOW=$(sha "$B/app.py")
LOC_NOW=$(sha "$B/remote.locations.conf")
if [[ "$APP_NOW" == "$TASK05_APP" && "$LOC_NOW" == "$TASK05_LOC" ]]; then
  BASELINE=TASK05_R1
  [[ ! -e "$B/invitation.py" && ! -L "$B/invitation.py" ]] || fail 'Task05 R1 hashes found but invitation.py already exists'
elif [[ "$APP_NOW" == "$TASK06_APP" && "$LOC_NOW" == "$TASK06_LOC" ]]; then
  BASELINE=TASK06_R3
  [[ -f "$B/invitation.py" && ! -L "$B/invitation.py" ]] || fail 'Task06 R3 requires a regular invitation.py file'
  [[ "$(sha "$B/invitation.py")" == "$TASK06_INV" ]] || fail 'Task06 R3 invitation.py fingerprint mismatch'
else
  fail "unrecognized or mixed server baseline (app.py=$APP_NOW, remote.locations.conf=$LOC_NOW)"
fi

# These four files are shared unchanged by the two accepted baselines.
while read -r expected file; do
  [[ "$(sha "$B/$file")" == "$expected" ]] || fail "unexpected baseline fingerprint: $file"
done <<'EOF'
93e17015dd8a4d02f97b97cf3778438f7e78d6c02c0664be75a535b021b9b607 pairing.py
a17d586ee26e2c970f00e3e711c8c357336b4e0214a2bc1707e33a0942a7b3b1 task03_baseline.py
c6b9d49e8595ee59a5beca9b76a46b21c6989be2b1dc55dfabec653b539378a7 session_state.py
75ec4f6a8fccf9ad5a940ed88d3760c31e9da25278a52b92b6304da387e1c7e1 presence.py
EOF

[[ ! -e "$B/worker_guard.py" && ! -L "$B/worker_guard.py" ]] || fail 'worker_guard.py already exists; refusing unknown upgrade state'
test -s "$DB" || fail 'pairing database missing'
test -f "$B/task04-initialized" || fail 'Task04 initialization marker missing'
for f in app.py pairing.py task03_baseline.py session_state.py presence.py invitation.py worker_guard.py remote.locations.conf; do
  test -s "$P/server/$f" || fail "package file missing: server/$f"
done
test -s "$P/server/SHA256SUMS.txt" || fail 'server SHA256SUMS.txt missing'
test -s "$P/deploy/verify_task03.py" || fail 'verify_task03.py missing'
printf '%s  %s\n' '802a2e65a613ac5b63e994482d041db74b46827f40126c277f0e1556b4cf77fd' "$P/deploy/verify_task03.py" | sha256sum -c - || fail 'verify_task03.py fingerprint mismatch'
(
  cd "$P/server"
  sha256sum -c SHA256SUMS.txt
) || fail 'server package fingerprint check failed'
nginx -T 2>/dev/null | grep -F '# configuration file /opt/hymn-remote/remote.locations.conf:' >/dev/null || fail 'Nginx does not include the expected locations file'

req(){ curl --noproxy '*' --resolve jianpushibie.top:443:127.0.0.1 --max-time 12 "$@"; }
oldroutes(){
  req -fsS https://jianpushibie.top/health | "$B/python" -c 'import json,sys; d=json.load(sys.stdin); assert d["status"]=="ok" and d["database"]=="connected"'
  for p in /api/requests /admin /api/notifications/summary; do
    printf '%s %s\n' "$p" "$(req -sS -o /dev/null -w '%{http_code}' "https://jianpushibie.top$p")"
  done
}
pair_state(){
  "$B/python" - "$DB" <<'PY'
import json,sqlite3,sys
from pathlib import Path
p=Path(sys.argv[1]).resolve(strict=True)
c=sqlite3.connect(p.as_uri()+'?mode=ro',uri=True,timeout=2)
try:
 c.execute('PRAGMA query_only=ON');c.execute('BEGIN')
 meta=c.execute('SELECT version FROM pairing_meta WHERE id=1').fetchone()
 if meta!=(1,):raise SystemExit('pairing metadata mismatch')
 result={
  'principals':c.execute('SELECT COUNT(*) FROM principals').fetchone()[0],
  'codes':c.execute('SELECT COUNT(*) FROM codes').fetchone()[0],
  'quota_rows':c.execute('SELECT COUNT(*) FROM quota').fetchone()[0],
  'code_history_max_issued':c.execute('SELECT COALESCE(MAX(issued),0) FROM codes').fetchone()[0]
 }
 print(json.dumps(result,sort_keys=True))
finally:c.close()
PY
}

oldroutes >/dev/null || fail 'existing business routes are not healthy'
"$B/python" "$P/deploy/verify_task03.py" --https || fail 'Task03 pre-deployment verification failed'

W=$(mktemp -d /root/hymn-task20-stage1-backup-XXXXXX)
CORE_FILES=(app.py pairing.py task03_baseline.py session_state.py presence.py remote.locations.conf)
for f in "${CORE_FILES[@]}"; do cp -a -- "$B/$f" "$W/$f.before"; done
if [[ -f "$B/invitation.py" ]]; then cp -a -- "$B/invitation.py" "$W/invitation.py.before"; fi
(
  cd "$B"
  sha256sum "${CORE_FILES[@]}" > "$W/baseline.sha"
  if [[ -f "$B/invitation.py" ]]; then sha256sum invitation.py >> "$W/baseline.sha"; fi
)
cp -a -- "$P/deploy/verify_task03.py" "$W/verify_task03.py"
sha256sum /etc/systemd/system/hymn-remote.service /etc/nginx/nginx.conf > "$W/protected.sha"
oldroutes > "$W/oldroutes.before"
pair_state > "$W/pairing_state.before"
printf '%s\n' "$BASELINE" > "$W/baseline.txt"

atomic(){
  local dest="$1" src="$2" t
  t=$(mktemp "$B/.task20-stage1-XXXXXX")
  if install -o root -g root -m 644 "$src" "$t" && mv -fT "$t" "$B/$dest"; then return 0; fi
  rm -f -- "$t"
  return 1
}

changed=0
cleanup(){
  local rc=$?
  trap - EXIT
  if ((rc)) && ((changed)); then
    set +e
    systemctl stop hymn-remote
    for f in "${CORE_FILES[@]}"; do atomic "$f" "$W/$f.before"; done
    if [[ -f "$W/invitation.py.before" ]]; then
      atomic invitation.py "$W/invitation.py.before"
    else
      rm -f -- "$B/invitation.py"
    fi
    rm -f -- "$B/worker_guard.py"
    (cd "$B" && sha256sum -c "$W/baseline.sha")
    nginx -t && systemctl reload nginx
    systemctl start hymn-remote
    echo "TASK20_STAGE1_AUTO_ROLLBACK_ATTEMPTED; pairing database preserved; backup=$W"
  fi
  if ((rc)); then echo "TASK20_STAGE1_INSTALL_FAILED rc=$rc; backup=$W"; fi
  exit "$rc"
}
trap cleanup EXIT
changed=1
systemctl stop hymn-remote

for f in app.py pairing.py task03_baseline.py session_state.py presence.py invitation.py worker_guard.py; do
  atomic "$f" "$P/server/$f"
done
atomic remote.locations.conf "$P/server/remote.locations.conf"
"$B/python" -m py_compile "$B/app.py" "$B/pairing.py" "$B/task03_baseline.py" "$B/session_state.py" "$B/presence.py" "$B/invitation.py" "$B/worker_guard.py"
nginx -t
systemctl start hymn-remote
for i in $(seq 1 25); do
  if curl --noproxy '*' -fsS --max-time 2 http://127.0.0.1:18872/remote/v1/health >/dev/null 2>&1; then break; fi
  sleep 1
done
systemctl reload nginx
"$B/python" "$P/deploy/verify_task03.py" --https

health=$(req -fsS https://jianpushibie.top/remote/v1/health)
printf '%s' "$health" | "$B/python" -c 'import json,sys; d=json.load(sys.stdin); assert d["status"]=="ok" and d["database"]=="connected" and d["remote_control_enabled"] is False'
status(){
  local expected="$1" path="$2" got
  got=$(req -sS -o /dev/null -w '%{http_code}' -H 'Content-Type: application/json' -d '{}' "https://jianpushibie.top$path")
  test "$got" = "$expected"
  printf '%s %s OK\n' "$path" "$got"
}
status 401 /remote/v1/pairing/enroll
status 401 /remote/v1/pairing/rotate
status 401 /remote/v1/pairing/verify
status 401 /remote/v1/presence/renew
status 401 /remote/v1/presence/stop
status 401 /remote/v1/invitation/request
status 401 /remote/v1/invitation/poll
status 401 /remote/v1/invitation/decide
status 404 /remote/v1/session/create
status 404 /remote/v1/session/authorize
status 404 /remote/v1/session/control
oldroutes > "$W/oldroutes.after"
cmp "$W/oldroutes.before" "$W/oldroutes.after"
pair_state > "$W/pairing_state.after"
cmp "$W/pairing_state.before" "$W/pairing_state.after"
sha256sum -c "$W/protected.sha"
for u in hymn-studio nginx hymn-remote; do systemctl is-active --quiet "$u"; done
nginx -t
(
  cd "$B"
  sha256sum app.py pairing.py task03_baseline.py session_state.py presence.py invitation.py worker_guard.py remote.locations.conf > "$W/installed.sha"
)

# Independent manual rollback restores exact pre-deployment files, including
# Task06 R3's pre-existing invitation.py, without touching the pairing DB.
cat > "$W/rollback_stage1.sh" <<'ROLLBACK'
#!/usr/bin/env bash
set -Eeuo pipefail
umask 077
B=/opt/hymn-remote
W=$(cd -- "$(dirname -- "$0")" && pwd)
DB=/var/lib/hymn-remote/pairing.sqlite3
exec 9>/run/lock/hymn-remote-install.lock
flock -n 9
(cd "$B" && sha256sum -c "$W/installed.sha")
sha256sum -c "$W/protected.sha"
CORE_FILES=(app.py pairing.py task03_baseline.py session_state.py presence.py remote.locations.conf)
for f in "${CORE_FILES[@]}"; do test -s "$W/$f.before"; done
atomic(){ local dest="$1" src="$2" t; t=$(mktemp "$B/.rollback-stage1-XXXXXX"); if install -o root -g root -m 644 "$src" "$t" && mv -fT "$t" "$B/$dest"; then return 0; fi; rm -f -- "$t"; return 1; }
systemctl stop hymn-remote
for f in "${CORE_FILES[@]}"; do atomic "$f" "$W/$f.before"; done
if [[ -f "$W/invitation.py.before" ]]; then atomic invitation.py "$W/invitation.py.before"; else rm -f -- "$B/invitation.py"; fi
rm -f -- "$B/worker_guard.py"
nginx -t
systemctl start hymn-remote
for i in $(seq 1 20); do if curl --noproxy '*' -fsS --max-time 2 http://127.0.0.1:18872/remote/v1/health >/dev/null 2>&1; then break; fi; sleep 1; done
systemctl reload nginx
"$B/python" "$W/verify_task03.py" --https
(cd "$B" && sha256sum -c "$W/baseline.sha")
if [[ -f "$W/invitation.py.before" ]]; then test -f "$B/invitation.py"; else test ! -e "$B/invitation.py"; fi
test ! -e "$B/worker_guard.py"
req(){ curl --noproxy '*' --resolve jianpushibie.top:443:127.0.0.1 --max-time 12 "$@"; }
oldroutes(){
  req -fsS https://jianpushibie.top/health | "$B/python" -c 'import json,sys; d=json.load(sys.stdin); assert d["status"]=="ok" and d["database"]=="connected"'
  for p in /api/requests /admin /api/notifications/summary; do
    printf '%s %s\n' "$p" "$(req -sS -o /dev/null -w '%{http_code}' "https://jianpushibie.top$p")"
  done
}
pair_state(){
  "$B/python" - "$DB" <<'PY'
import json,sqlite3,sys
from pathlib import Path
p=Path(sys.argv[1]).resolve(strict=True)
c=sqlite3.connect(p.as_uri()+'?mode=ro',uri=True,timeout=2)
try:
 c.execute('PRAGMA query_only=ON');c.execute('BEGIN')
 meta=c.execute('SELECT version FROM pairing_meta WHERE id=1').fetchone()
 if meta!=(1,):raise SystemExit('pairing metadata mismatch')
 result={'principals':c.execute('SELECT COUNT(*) FROM principals').fetchone()[0],'codes':c.execute('SELECT COUNT(*) FROM codes').fetchone()[0],'quota_rows':c.execute('SELECT COUNT(*) FROM quota').fetchone()[0],'code_history_max_issued':c.execute('SELECT COALESCE(MAX(issued),0) FROM codes').fetchone()[0]}
 print(json.dumps(result,sort_keys=True))
finally:c.close()
PY
}
oldroutes > "$W/oldroutes.rollback"
cmp "$W/oldroutes.before" "$W/oldroutes.rollback"
pair_state > "$W/pairing_state.rollback"
cmp "$W/pairing_state.before" "$W/pairing_state.rollback"
for u in hymn-studio nginx hymn-remote; do systemctl is-active --quiet "$u"; done
nginx -t
printf '%s\n' 'TASK20_STAGE1_ROLLBACK_OK; original Task05/Task06 server files restored; pairing database preserved'
ROLLBACK
chmod 700 "$W/rollback_stage1.sh"

changed=0
trap - EXIT
printf '%s\n' 'TASK20_STAGE1_SERVER_OK; pairing + presence + invitations only; remote_control_enabled=false'
echo "BASELINE=$BASELINE"
echo "BACKUP=$W"
echo "ROLLBACK=$W/rollback_stage1.sh"
