#!/system/bin/sh
ui_print "- Emperor 附属模块（YH 引擎）"
# 旧模块（Emperor 附属模块 C++ 版 id=fakedevice）与新模块并存会冲突，安装时清掉
[ -d /data/adb/modules/fakedevice ] && rm -rf /data/adb/modules/fakedevice
[ -d /data/adb/modules_update/fakedevice ] && rm -rf /data/adb/modules_update/fakedevice
mkdir -p /data/adb/YH/YHGames/config /data/adb/YH/YHGames/log /data/adb/YH/YHGames/runtime
chmod 755 /data/adb/YH/YHGames /data/adb/YH/YHGames/config /data/adb/YH/YHGames/log /data/adb/YH/YHGames/runtime
[ -f /data/adb/YH/YHGames/config/spoof.json ] || echo '{"templates":{},"apps":[]}' > /data/adb/YH/YHGames/config/spoof.json
chmod 644 /data/adb/YH/YHGames/config/spoof.json
ui_print "- 重启后生效"
