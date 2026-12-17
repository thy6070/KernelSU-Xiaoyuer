#!/system/bin/sh
# 开机随机设备标识（只对「重置」里指定的应用）
[ -f /data/adb/.xy_id_random ] || exit 0
M=/data/adb/modules/yh_faker
[ -f "$M/cli" ] || M=/data/adb/modules_update/yh_faker
[ -f "$M/cli" ] || exit 0
CLI="$M/cli"
# 广告 ID / App Set ID / Widevine ID 换成新的（目标应用下次启动读到）
sh "$CLI" renew >/dev/null 2>&1
# 只给 .xy_rand_targets 里列出的应用换 Android ID（下次重启生效）
for p in $(cat /data/adb/.xy_rand_targets 2>/dev/null); do
  [ -n "$p" ] || continue
  [ -f "/data/adb/doppid/targets/$p" ] || continue
  sh "$CLI" renew "$p" >/dev/null 2>&1
done
exit 0
