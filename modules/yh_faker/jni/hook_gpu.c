// GPU 伪装：拦截 glGetString / glGetStringi（OpenGL ES），返回假的显卡厂商/型号
// 只改应用自己模块的 GOT（plthook_open(NULL) = 主可执行模块），不碰系统库
#include <android/log.h>

#define GLOG(...) __android_log_print(ANDROID_LOG_ERROR, "yh_faker", __VA_ARGS__)

#include "plthook.h"
#include <dlfcn.h>
#include <string.h>

// 自己定义 GL 基础类型（不引 GLES 头，避免 NDK 头路径依赖）
typedef unsigned char GLubyte;
typedef unsigned int GLenum;

#define GL_VENDOR   0x1F00
#define GL_RENDERER 0x1F01
#define GL_VERSION  0x1F02

static const GLubyte *(*g_glGetString)(GLenum) = NULL;
static const GLubyte *(*g_glGetStringi)(GLenum, unsigned int) = NULL;

static char g_vendor[256] = "Qualcomm";
static char g_renderer[256] = "Adreno (TM) 830";
static char g_version[256] = "OpenGL ES 3.2 v1.r52p0";

void set_gpu_spoof(const char *vendor, const char *renderer, const char *version) {
    if (vendor && vendor[0]) { strncpy(g_vendor, vendor, sizeof(g_vendor)-1); }
    if (renderer && renderer[0]) { strncpy(g_renderer, renderer, sizeof(g_renderer)-1); }
    if (version && version[0]) { strncpy(g_version, version, sizeof(g_version)-1); }
    GLOG("gpu: set vendor=%s renderer=%s", g_vendor, g_renderer);
}

static const GLubyte *hooked_glGetString(GLenum name) {
    if (name == GL_VENDOR) return (const GLubyte *)g_vendor;
    if (name == GL_RENDERER) return (const GLubyte *)g_renderer;
    if (name == GL_VERSION) return (const GLubyte *)g_version;
    if (g_glGetString == NULL) return NULL;
    return g_glGetString(name);
}

static const GLubyte *hooked_glGetStringi(GLenum name, unsigned int index) {
    if (name == GL_VENDOR) return (const GLubyte *)g_vendor;
    if (name == GL_RENDERER) return (const GLubyte *)g_renderer;
    if (name == GL_VERSION) return (const GLubyte *)g_version;
    if (g_glGetStringi == NULL) return NULL;
    return g_glGetStringi(name, index);
}

int hook_gpu(void) {
    plthook_t *ph = NULL;
    // 主可执行模块（应用自己的 .so/可执行）—— 只在这里改，安全
    int pr = plthook_open(&ph, NULL);
    GLOG("gpu: plthook_open(NULL) = %d", pr);
    if (pr != 0) {
        GLOG("gpu: open failed: %s", plthook_error());
        return -2;
    }
    int r1 = plthook_replace(ph, "glGetString", (void *)hooked_glGetString, (void **)&g_glGetString);
    int r2 = plthook_replace(ph, "glGetStringi", (void *)hooked_glGetStringi, (void **)&g_glGetStringi);
    GLOG("gpu: replace glGetString=%d glGetStringi=%d", r1, r2);
    plthook_close(ph);
    return (r1 == 0 || r2 == 0) ? 0 : -4;
}
