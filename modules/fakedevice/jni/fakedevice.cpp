// 机型伪装 Zygisk 模块（配合 Zygisk Next 使用）
// 配置：/data/adb/xy_zy/<包名>.json（由 App 写入，字段照 device_faker 的模板）
//   model/brand/manufacturer/device/product/name/board/soc_model/soc_manufacturer/
//   fingerprint/build_id/display_id/incremental/android_version/sdk_int/security_patch/marketname
// CPU 只伪装 SoC 型号（Build.SOC_MODEL / ro.soc.model），核心数、cpuinfo 不动
// 只对配置里出现的应用生效；不写系统属性、不改其他应用。
#include <cstring>
#include <cstdio>
#include <cstdlib>
#include <cstdint>
#include <unistd.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <sys/sysmacros.h>
#include <sys/system_properties.h>
#include <android/log.h>
#include "api.hpp"

#define LOG_TAG "xy_fakedevice"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

using zygisk::Api;
using zygisk::AppSpecializeArgs;

// 设备标识引擎（同目录 doppid_engine.cpp，已并入本 so）
void doppid_engine_pre(Api *api, JNIEnv *env, AppSpecializeArgs *args);

#define CONFIG_DIR "/data/adb/xy_zy"

static char g_pkg[256];
static bool g_active = false;

// 配置字段
static char g_model[PROP_VALUE_MAX];
static char g_brand[PROP_VALUE_MAX];
static char g_manufacturer[PROP_VALUE_MAX];
static char g_device[PROP_VALUE_MAX];
static char g_product[PROP_VALUE_MAX];
static char g_name[PROP_VALUE_MAX];
static char g_board[PROP_VALUE_MAX];
static char g_soc_model[PROP_VALUE_MAX];
static char g_soc_mfr[PROP_VALUE_MAX];
static char g_fingerprint[PROP_VALUE_MAX];
static char g_build_id[PROP_VALUE_MAX];
static char g_display_id[PROP_VALUE_MAX];
static char g_incremental[PROP_VALUE_MAX];
static char g_android_version[PROP_VALUE_MAX];
static char g_security_patch[PROP_VALUE_MAX];
static char g_marketname[PROP_VALUE_MAX];
static int g_sdk_int = 0;

// 展开后的属性键值表
static const int MAX_PROPS = 128;
static char g_keys[MAX_PROPS][PROP_NAME_MAX];
static char g_vals[MAX_PROPS][PROP_VALUE_MAX];
static int g_n = 0;

// prop_info 地址 → 表下标（read_callback 用）
struct PiEntry { const void *pi; int idx; };
static PiEntry g_pis[MAX_PROPS];
static int g_pi_n = 0;

static int (*orig_get)(const char *, char *) = nullptr;
static int (*orig_read)(const void *, char *, char *) = nullptr;
static void (*orig_read_cb)(const void *, void (*)(void *, const char *, const char *, uint32_t), void *) = nullptr;

static dev_t libc_dev = 0;
static ino_t libc_ino = 0;

static bool find_libc() {
    FILE *f = fopen("/proc/self/maps", "r");
    if (!f) return false;
    char line[512];
    while (fgets(line, sizeof(line), f)) {
        if (!strstr(line, "libc.so")) continue;
        unsigned int maj = 0, min = 0;
        unsigned long ino = 0;
        if (sscanf(line, "%*s %*s %*s %x:%x %lu", &maj, &min, &ino) == 3) {
            libc_dev = makedev(maj, min);
            libc_ino = ino;
            fclose(f);
            return true;
        }
    }
    fclose(f);
    return false;
}

// 极简 JSON 取值：{"key":"value"}（App 写出的格式固定）
static bool json_get(const char *js, const char *key, char *out, size_t cap) {
    char pat[64];
    snprintf(pat, sizeof(pat), "\"%s\"", key);
    const char *p = strstr(js, pat);
    if (!p) return false;
    p += strlen(pat);
    p = strchr(p, ':');
    if (!p) return false;
    p++;
    while (*p == ' ' || *p == '\t') p++;
    if (*p != '"') return false;
    p++;
    const char *e = strchr(p, '"');
    if (!e) return false;
    size_t n = (size_t)(e - p);
    if (n >= cap) n = cap - 1;
    memcpy(out, p, n);
    out[n] = '\0';
    return true;
}

static void add_prop(const char *key, const char *val) {
    if (g_n >= MAX_PROPS || !val || !val[0]) return;
    for (int i = 0; i < g_n; i++) {
        if (strcmp(g_keys[i], key) == 0) return;
    }
    snprintf(g_keys[g_n], PROP_NAME_MAX, "%s", key);
    snprintf(g_vals[g_n], PROP_VALUE_MAX, "%s", val);
    g_n++;
}

// 分区变体：有些 ROM 从 ro.product.<part>.model 读机型，整族写才一致
static void add_family(const char *field, const char *val) {
    static const char *parts[] = {
        "ro.product", "ro.product.odm", "ro.product.vendor", "ro.product.system",
        "ro.product.system_ext", "ro.product.product", "ro.product.bootimage",
        "ro.product.system_dlkm", "ro.product.vendor_dlkm", "ro.product.odm_dlkm",
    };
    if (!val || !val[0]) return;
    for (size_t i = 0; i < sizeof(parts) / sizeof(parts[0]); i++) {
        char key[PROP_NAME_MAX];
        snprintf(key, sizeof(key), "%s.%s", parts[i], field);
        add_prop(key, val);
    }
}

static bool load_config(const char *pkg) {
    g_n = 0;
    char path[512];
    snprintf(path, sizeof(path), CONFIG_DIR "/%s.json", pkg);
    FILE *f = fopen(path, "r");
    if (!f) return false;
    char buf[8192];
    size_t n = fread(buf, 1, sizeof(buf) - 1, f);
    buf[n] = '\0';
    fclose(f);

    if (!json_get(buf, "model", g_model, sizeof(g_model)) || !g_model[0]) return false;
    json_get(buf, "brand", g_brand, sizeof(g_brand));
    json_get(buf, "manufacturer", g_manufacturer, sizeof(g_manufacturer));
    json_get(buf, "device", g_device, sizeof(g_device));
    json_get(buf, "product", g_product, sizeof(g_product));
    json_get(buf, "name", g_name, sizeof(g_name));
    json_get(buf, "board", g_board, sizeof(g_board));
    json_get(buf, "soc_model", g_soc_model, sizeof(g_soc_model));
    json_get(buf, "soc_manufacturer", g_soc_mfr, sizeof(g_soc_mfr));
    json_get(buf, "fingerprint", g_fingerprint, sizeof(g_fingerprint));
    json_get(buf, "build_id", g_build_id, sizeof(g_build_id));
    json_get(buf, "display_id", g_display_id, sizeof(g_display_id));
    json_get(buf, "incremental", g_incremental, sizeof(g_incremental));
    json_get(buf, "android_version", g_android_version, sizeof(g_android_version));
    json_get(buf, "security_patch", g_security_patch, sizeof(g_security_patch));
    json_get(buf, "marketname", g_marketname, sizeof(g_marketname));
    char tmp[16];
    if (json_get(buf, "sdk_int", tmp, sizeof(tmp))) g_sdk_int = atoi(tmp);

    // ── 机型信息 ──
    add_family("model", g_model);
    if (g_brand[0]) add_family("brand", g_brand);
    if (g_manufacturer[0]) add_family("manufacturer", g_manufacturer);
    if (g_device[0]) add_family("device", g_device);
    if (g_product[0]) {
        add_family("name", g_product);
        add_prop("ro.build.product", g_product);
    }
    if (g_board[0]) add_prop("ro.product.board", g_board);
    if (g_marketname[0]) {
        add_prop("ro.product.marketname", g_marketname);
        add_prop("ro.vendor.oplus.market.name", g_marketname);
    }
    // ── CPU / SoC ──
    if (g_soc_model[0]) add_prop("ro.soc.model", g_soc_model);
    if (g_soc_mfr[0]) add_prop("ro.soc.manufacturer", g_soc_mfr);
    // ── 构建信息 ──
    if (g_fingerprint[0]) add_prop("ro.build.fingerprint", g_fingerprint);
    if (g_build_id[0]) {
        add_prop("ro.build.id", g_build_id);
        add_prop("ro.system.build.id", g_build_id);
        add_prop("ro.vendor.build.id", g_build_id);
        add_prop("ro.product.build.id", g_build_id);
    }
    if (g_display_id[0]) add_prop("ro.build.display.id", g_display_id);
    if (g_incremental[0]) {
        add_prop("ro.build.version.incremental", g_incremental);
        add_prop("ro.system.build.version.incremental", g_incremental);
        add_prop("ro.vendor.build.version.incremental", g_incremental);
        add_prop("ro.product.build.version.incremental", g_incremental);
    }
    if (g_security_patch[0]) {
        add_prop("ro.build.version.security_patch", g_security_patch);
        add_prop("ro.system.build.version.security_patch", g_security_patch);
        add_prop("ro.vendor.build.version.security_patch", g_security_patch);
        add_prop("ro.product.build.version.security_patch", g_security_patch);
    }
    if (g_android_version[0]) {
        add_prop("ro.build.version.release", g_android_version);
        add_prop("ro.system.build.version.release", g_android_version);
        add_prop("ro.vendor.build.version.release", g_android_version);
        add_prop("ro.product.build.version.release", g_android_version);
    }
    if (g_sdk_int > 0) {
        char sdk[16];
        snprintf(sdk, sizeof(sdk), "%d", g_sdk_int);
        add_prop("ro.build.version.sdk", sdk);
        add_prop("ro.system.build.version.sdk", sdk);
        add_prop("ro.vendor.build.version.sdk", sdk);
        add_prop("ro.product.build.version.sdk", sdk);
    }
    LOGI("config loaded: %s props=%d model=%s soc=%s", pkg, g_n, g_model, g_soc_model);
    return true;
}

static int my_get(const char *name, char *value) {
    if (g_active && name && value) {
        for (int i = 0; i < g_n; i++) {
            if (strcmp(name, g_keys[i]) == 0) {
                snprintf(value, PROP_VALUE_MAX, "%s", g_vals[i]);
                return (int)strlen(g_vals[i]);
            }
        }
    }
    return orig_get ? orig_get(name, value) : __system_property_get(name, value);
}

static int my_read(const void *pi, char *name, char *value) {
    if (g_active && pi && value) {
        for (int i = 0; i < g_pi_n; i++) {
            if (g_pis[i].pi == pi) {
                int k = g_pis[i].idx;
                if (value) snprintf(value, PROP_VALUE_MAX, "%s", g_vals[k]);
                if (name) snprintf(name, PROP_NAME_MAX, "%s", g_keys[k]);
                return (int)strlen(g_vals[k]);
            }
        }
    }
    return orig_read ? orig_read(pi, name, value) : 0;
}

static void my_read_cb(const void *pi, void (*cb)(void *, const char *, const char *, uint32_t), void *cookie) {
    if (g_active && pi && cb) {
        for (int i = 0; i < g_pi_n; i++) {
            if (g_pis[i].pi == pi) {
                int k = g_pis[i].idx;
                cb(cookie, g_keys[k], g_vals[k], 1);
                return;
            }
        }
    }
    if (orig_read_cb) {
        orig_read_cb(pi, cb, cookie);
    } else if (cb) {
        cb(cookie, "", "", 0);
    }
}

// Java 层 Build 静态字段（Build.MODEL 在 zygote 里就初始化了，只 hook 属性读不够）
static void set_build_str(JNIEnv *env, jclass c, const char *name, const char *val) {
    if (!val || !val[0]) return;
    jfieldID fid = env->GetStaticFieldID(c, name, "Ljava/lang/String;");
    if (!fid) { env->ExceptionClear(); return; }
    jstring s = env->NewStringUTF(val);
    if (!s) { env->ExceptionClear(); return; }
    env->SetStaticObjectField(c, fid, s);
    env->DeleteLocalRef(s);
}

static void spoof_build(JNIEnv *env) {
    jclass c = env->FindClass("android/os/Build");
    if (c) {
        set_build_str(env, c, "MODEL", g_model);
        set_build_str(env, c, "BRAND", g_brand);
        set_build_str(env, c, "MANUFACTURER", g_manufacturer);
        set_build_str(env, c, "DEVICE", g_device[0] ? g_device : g_model);
        set_build_str(env, c, "PRODUCT", g_product[0] ? g_product : g_model);
        set_build_str(env, c, "BOARD", g_board);
        set_build_str(env, c, "SOC_MODEL", g_soc_model);
        set_build_str(env, c, "FINGERPRINT", g_fingerprint);
        set_build_str(env, c, "ID", g_build_id);
        set_build_str(env, c, "DISPLAY", g_display_id);
        env->DeleteLocalRef(c);
    }
    jclass v = env->FindClass("android/os/Build$VERSION");
    if (v) {
        set_build_str(env, v, "RELEASE", g_android_version);
        set_build_str(env, v, "INCREMENTAL", g_incremental);
        set_build_str(env, v, "SECURITY_PATCH", g_security_patch);
        if (g_sdk_int > 0) {
            jfieldID fid = env->GetStaticFieldID(v, "SDK_INT", "I");
            if (fid) env->SetStaticIntField(v, fid, g_sdk_int);
            else env->ExceptionClear();
        }
        env->DeleteLocalRef(v);
    }
}

static void hook_libc(Api *api) {
    if (!find_libc()) { LOGE("libc not found"); return; }
    // 先拿 prop_info（必须在 hook 前）
    g_pi_n = 0;
    for (int i = 0; i < g_n && g_pi_n < MAX_PROPS; i++) {
        const void *pi = __system_property_find(g_keys[i]);
        if (pi) {
            g_pis[g_pi_n].pi = pi;
            g_pis[g_pi_n].idx = i;
            g_pi_n++;
        }
    }
    api->pltHookRegister(libc_dev, libc_ino, "__system_property_get", (void *)my_get, (void **)&orig_get);
    api->pltHookRegister(libc_dev, libc_ino, "__system_property_read", (void *)my_read, (void **)&orig_read);
    api->pltHookRegister(libc_dev, libc_ino, "__system_property_read_callback", (void *)my_read_cb, (void **)&orig_read_cb);
    if (!api->pltHookCommit()) {
        LOGE("pltHookCommit failed");
    }
    LOGI("hooked libc prop APIs, prop_info=%d", g_pi_n);
}

class FakeDevice : public zygisk::ModuleBase {
public:
    void onLoad(Api *api, JNIEnv *env) override {
        this->api = api;
        this->env = env;
    }

    void preAppSpecialize(AppSpecializeArgs *args) override {
        const char *n = args->nice_name ? env->GetStringUTFChars(args->nice_name, nullptr) : nullptr;
        if (!n) return;
        snprintf(g_pkg, sizeof(g_pkg), "%s", n);
        env->ReleaseStringUTFChars(args->nice_name, n);
        // 设备标识（android_id / 广告 ID / OAID / Widevine）交给同 so 的引擎
        doppid_engine_pre(api, env, args);
        // 只有配置过的应用才动手做机型
        if (!load_config(g_pkg)) return;
        g_active = true;
        spoof_build(env);
        hook_libc(api);
    }

private:
    Api *api = nullptr;
    JNIEnv *env = nullptr;
};

REGISTER_ZYGISK_MODULE(FakeDevice)
