#!/system/bin/sh
ui_print "- XY 设备伪装（机型 + 设备标识）"
ui_print "- 需要 Zygisk Next"

if ! find /data/adb/modules /data/adb/modules_update /data/adb/ksu/lib \( -name "libzygisk.so" -o -name "libzygisk64.so" \) 2>/dev/null | grep -q .; then
    ui_print "- 警告：没检测到 Zygisk 实现，安装后请先装 Zygisk Next 再重启"
fi

mkdir -p /data/adb/xy_zy /data/adb/doppid /data/adb/doppid/targets
chmod 755 /data/adb/xy_zy /data/adb/doppid
chmod 700 /data/adb/doppid/targets

set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm_recursive "$MODPATH/zygisk" 0 0 0755 0644
chmod 755 "$MODPATH/cli" "$MODPATH/action.sh" "$MODPATH/uninstall.sh" 2>/dev/null
