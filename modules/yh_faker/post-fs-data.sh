#!/system/bin/sh
# 照 COPG 的做法：开机把假 cpuinfo 直接 bind mount 到 /proc/cpuinfo（全局生效）
MODDIR=${0%/*}
SRC=/data/adb/YH/YHGames/cpuinfo.spoof
[ -f "$SRC" ] || SRC="$MODDIR/cpuinfo.spoof"
# 复制一份到模块目录：引擎（zygote 权限）读这里来判断要不要给目标应用补挂
if [ -f "$SRC" ]; then
  cp -f "$SRC" "$MODDIR/cpuinfo.spoof" 2>/dev/null
fi
# 不做全局挂载：只在目标应用的命名空间里挂（引擎 watcher 负责），避免影响系统
echo "cpuinfo spool ready: $SRC" > /data/adb/YH/YHGames/log/cpuinfo.log 2>/dev/null
