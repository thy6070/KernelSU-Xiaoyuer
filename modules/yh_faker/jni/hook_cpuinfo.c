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
static const char kFake[] = "/data/adb/YH/YHGames/cpuinfo.spoof";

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

int hook_cpuinfo(void) {
    plthook_t *ph = NULL;
    void *libc = dlopen("/system/lib64/libc.so", RTLD_NOW | RTLD_NOLOAD);
    HLOG("hook: dlopen NOLOAD = %p", libc);
    if (libc == NULL) {
        HLOG("hook: dlerror=%s", dlerror());
        libc = dlopen("/system/lib64/libc.so", RTLD_NOW);
        HLOG("hook: dlopen NOW = %p err=%s", libc, dlerror());
    }
    if (libc == NULL) {
        libc = dlopen("libc.so", RTLD_NOW);
        HLOG("hook: dlopen byname = %p err=%s", libc, dlerror());
    }
    if (libc == NULL) return -2;

    int pr = plthook_open_by_handle(&ph, libc);
    HLOG("hook: plthook_open_by_handle = %d", pr);
    if (pr != 0) {
        HLOG("hook: plthook_error=%s", plthook_error());
        return -3;
    }
    int r1 = plthook_replace(ph, "open", (void *)hooked_open, (void **)&g_open);
    int r2 = plthook_replace(ph, "openat", (void *)hooked_openat, (void **)&g_openat);
    int r3 = plthook_replace(ph, "fopen", (void *)hooked_fopen, (void **)&g_fopen);
    HLOG("hook: replace open=%d openat=%d fopen=%d g_open=%p g_openat=%p g_fopen=%p", r1, r2, r3, g_open, g_openat, g_fopen);
    plthook_close(ph);
    return (r1 == 0 || r2 == 0) ? 0 : -4;
}
