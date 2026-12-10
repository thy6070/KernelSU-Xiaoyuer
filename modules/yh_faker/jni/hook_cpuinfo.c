// 拦截 /proc/cpuinfo 的打开：重定向到假文件（纯 C，不引 libc++）
#include <android/log.h>

#define HLOG(...) __android_log_print(ANDROID_LOG_ERROR, "yh_faker", __VA_ARGS__)

#include "plthook.h"

#include <dlfcn.h>
#include <fcntl.h>
#include <stdarg.h>
#include <stddef.h>
#include <string.h>
#include <sys/types.h>

static int (*g_open)(const char *, int, ...) = NULL;
static int (*g_openat)(int, const char *, int, ...) = NULL;
static void *(*g_fopen)(const char *, const char *) = NULL;

static const char kReal[] = "/proc/cpuinfo";
static char kFake[512] = "/data/adb/YH/YHGames/cpuinfo.spoof";

static int is_target(const char *p) {
    return p != NULL && strcmp(p, kReal) == 0;
}

static int hooked_open(const char *path, int flags, ...) {
    mode_t mode = 0;
    va_list ap;
    va_start(ap, flags);
    mode = va_arg(ap, mode_t);
    va_end(ap);
    if (is_target(path)) path = kFake;
    if (g_open == NULL) return -1;
    return g_open(path, flags, mode);
}

static int hooked_openat(int dirfd, const char *path, int flags, ...) {
    mode_t mode = 0;
    va_list ap;
    va_start(ap, flags);
    mode = va_arg(ap, mode_t);
    va_end(ap);
    if (is_target(path)) path = kFake;
    if (g_openat == NULL) return -1;
    return g_openat(dirfd, path, flags, mode);
}

static void *hooked_fopen(const char *path, const char *mode) {
    if (is_target(path)) path = kFake;
    if (g_fopen == NULL) return NULL;
    return g_fopen(path, mode);
}

int hook_cpuinfo(const char *fake_path) {
    if (fake_path != NULL && fake_path[0] != '\0') {
        strncpy(kFake, fake_path, sizeof(kFake) - 1);
        kFake[sizeof(kFake) - 1] = '\0';
    }
    HLOG("hook: fake path = %s", kFake);
    // 自引用（NODELETE）：防止 zygisk 在 post 之后 dlclose 本模块，
    // 导致 GOT 指向已卸载代码 → 目标应用崩溃
    void *self = dlopen("/data/adb/modules/yh_faker/zygisk/arm64-v8a.so", RTLD_NOW | RTLD_NODELETE);
    HLOG("hook: self dlopen = %p err=%s", self, dlerror());
    plthook_t *ph = NULL;
    // Android bionic 的 dlopen handle 不是 link_map → plthook_open_by_handle 不支持。
    // 改用符号地址打开（plthook 会遍历 maps 找到该地址所属的模块）
    void *addr = dlsym(RTLD_DEFAULT, "open");
    HLOG("hook: dlsym(open) = %p", addr);
    if (addr == NULL) return -2;
    int pr = plthook_open_by_address(&ph, addr);
    HLOG("hook: plthook_open_by_address = %d", pr);
    if (pr != 0) {
        HLOG("hook: plthook_error=%s", plthook_error());
        return -3;
    }
    int r1 = plthook_replace(ph, "open", (void *)hooked_open, (void **)&g_open);
    int r2 = plthook_replace(ph, "openat", (void *)hooked_openat, (void **)&g_openat);
    int r3 = plthook_replace(ph, "fopen", (void *)hooked_fopen, (void **)&g_fopen);
    HLOG("hook: replace open=%d openat=%d fopen=%d", r1, r2, r3);
    plthook_close(ph);
    return (r1 == 0 || r2 == 0) ? 0 : -4;
}
