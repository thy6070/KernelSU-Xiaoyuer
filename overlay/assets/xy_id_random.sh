#!/system/bin/sh
# 开机随机设备标识：广告 ID / App Set ID / Widevine ID / 每个应用的 Android ID
# 由 App「关于 → 开机随机广告ID」开关控制（标记文件 /data/adb/.xy_id_random）
[ -f /data/adb/.xy_id_random ] || exit 0
M=/data/adb/modules/yh_faker
[ -f "$M/cli" ] || M=/data/adb/modules_update/yh_faker
[ -f "$M/cli" ] || exit 0
CLI="$M/cli"
# 1) 没设成目标（DoppId target）的第三方应用都设成目标
for p in $(pm list packages -3 2>/dev/null | sed 's/^package://'); do
  [ -f "/data/adb/doppid/targets/$p" ] && continue
  sh "$CLI" enable "$p" >/dev/null 2>&1
done
# 2) 设备级标识随机（广告ID / App Set ID / Widevine ID）：目标应用下次启动读到新值
sh "$CLI" renew >/dev/null 2>&1
# 3) 每个目标应用的 Android ID 随机（下次重启生效）
for p in /data/adb/doppid/targets/*; do
  [ -f "$p" ] || continue
  sh "$CLI" renew "${p##*/}" >/dev/null 2>&1
done
# 4) Settings.Secure 里的 android_id 一起换掉（有些应用直接读这个值）
settings put secure android_id "$(od -An -N8 -tx1 /dev/urandom 2>/dev/null | tr -d ' \n')" 2>/dev/null
exit 0
