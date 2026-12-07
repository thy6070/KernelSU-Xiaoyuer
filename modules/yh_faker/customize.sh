#!/system/bin/sh
ui_print "- XY 机型伪装（YH 引擎）"
mkdir -p /data/adb/YH/YHGames/config /data/adb/YH/YHGames/log /data/adb/YH/YHGames/runtime
chmod 755 /data/adb/YH/YHGames /data/adb/YH/YHGames/config /data/adb/YH/YHGames/log /data/adb/YH/YHGames/runtime
[ -f /data/adb/YH/YHGames/config/spoof.json ] || echo '{"templates":{},"apps":[]}' > /data/adb/YH/YHGames/config/spoof.json
chmod 644 /data/adb/YH/YHGames/config/spoof.json
ui_print "- 重启后生效"
