// 拦截 /proc/cpuinfo 的打开：重定向到假文件（纯 C，不引 libc++）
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
    // 按库名打开：RTLD_DEFAULT 不是有效 handle，plthook_open_by_handle 会失败
    if (plthook_open(&ph, "libc.so") != 0) {
        return -2;
    }
    plthook_replace(ph, "open", (void *)hooked_open, (void **)&g_open);
    plthook_replace(ph, "openat", (void *)hooked_openat, (void **)&g_openat);
    plthook_replace(ph, "fopen", (void *)hooked_fopen, (void **)&g_fopen);
    plthook_close(ph);
    return 0;
}
