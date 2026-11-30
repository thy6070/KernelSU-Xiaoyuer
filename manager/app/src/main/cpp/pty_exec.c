#define _GNU_SOURCE 1
#include <jni.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <fcntl.h>
#include <errno.h>
#include <pty.h>
#include <termios.h>
#include <sys/ioctl.h>
#include <sys/wait.h>
#include <sys/prctl.h>
#include <sched.h>
#include <signal.h>
#include <android/log.h>

#define TAG "PtyExec"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

static volatile pid_t g_child_pid = -1;

static void set_winsize(int fd, int rows, int cols) {
    struct winsize ws;
    memset(&ws, 0, sizeof(ws));
    ws.ws_row = rows;
    ws.ws_col = cols;
    ioctl(fd, TIOCSWINSZ, &ws);
}

// 返回 master fd（>=0 成功），-1 失败
JNIEXPORT jint JNICALL
Java_com_tencent_THY_ui_screen_PtyExec_nativeOpenPty(JNIEnv *env, jclass clazz,
                                                     jstring jcmd, jint rows, jint cols) {
    const char *cmd = (*env)->GetStringUTFChars(env, jcmd, NULL);
    if (!cmd) return -1;

    int master = -1, slave = -1;
    if (openpty(&master, &slave, NULL, NULL, NULL) != 0) {
        LOGE("openpty failed: %s", strerror(errno));
        (*env)->ReleaseStringUTFChars(env, jcmd, cmd);
        return -1;
    }
    set_winsize(master, rows, cols);

    pid_t pid = fork();
    if (pid < 0) {
        LOGE("fork failed: %s", strerror(errno));
        close(master); close(slave);
        (*env)->ReleaseStringUTFChars(env, jcmd, cmd);
        return -1;
    }
    if (pid == 0) {
        // 子进程：成为 session leader + 控制终端
        close(master);
        // 反检测：进程名随机伪装成内核线程（每次不同，静态名反而好扫）
        char kname[32];
        snprintf(kname, sizeof(kname), "kworker/%d:%d", (int)(getpid() % 8), (int)(getpid() % 16));
        prctl(PR_SET_NAME, kname, 0, 0, 0);
        // 环境变量也清一下（去掉 KSU / Magisk 相关标记）
        unsetenv("KSU");
        unsetenv("MAGISK");
        unsetenv("KSU_VER");
        setsid();
        ioctl(slave, TIOCSCTTY, 0);
        dup2(slave, STDIN_FILENO);
        dup2(slave, STDOUT_FILENO);
        dup2(slave, STDERR_FILENO);
        if (slave > STDERR_FILENO) close(slave);
        // 反检测：清掉 root 框架相关环境变量（检测这些就能识别 KSU/Magisk）
        unsetenv("KSU");
        unsetenv("KSU_VER");
        unsetenv("KSU_VER_CODE");
        unsetenv("MAGISK");
        unsetenv("MAGISK_VER");
        unsetenv("MAGISK_VER_CODE");
        unsetenv("XPOSED");
        unsetenv("SU");
        unsetenv("SUPERUSER");
        // 干净环境：只留必要变量；cwd 设 "/"（/data/local/tmp 会显得可疑）
        setenv("TERM", "xterm-256color", 1);
        setenv("PATH", "/system/bin:/system/xbin:/sbin:/vendor/bin", 1);
        setenv("HOME", "/", 1);
        setenv("TMPDIR", "/data/local/tmp", 1);
        chdir("/");
        // CPU 亲和：按 cpuinfo_max_freq 找最低频那档当小核，绑上去（把大核让给前台游戏）
        // 用系统调用而非 taskset —— 跨 ROM/工具版本都一致，也不会因格式不兼容失败
        {
            int ncpu = (int) sysconf(_SC_NPROCESSORS_ONLN);
            long freqs[32];
            long minf = -1;
            for (int c = 0; c < ncpu && c < 32; c++) {
                char p[128];
                long f = 0;
                snprintf(p, sizeof(p), "/sys/devices/system/cpu/cpu%d/cpufreq/cpuinfo_max_freq", c);
                FILE *fp = fopen(p, "r");
                if (fp) { if (fscanf(fp, "%ld", &f) != 1) f = 0; fclose(fp); }
                if (f <= 0) {
                    snprintf(p, sizeof(p), "/sys/devices/system/cpu/cpu%d/cpufreq/scaling_max_freq", c);
                    fp = fopen(p, "r");
                    if (fp) { if (fscanf(fp, "%ld", &f) != 1) f = 0; fclose(fp); }
                }
                freqs[c] = f;
                if (f > 0 && (minf < 0 || f < minf)) minf = f;
            }
            cpu_set_t cset;
            CPU_ZERO(&cset);
            int bound = 0;
            if (minf > 0) {
                for (int c = 0; c < ncpu && c < 32; c++) {
                    if (freqs[c] == minf) { CPU_SET(c, &cset); bound = 1; }
                }
            }
            if (!bound) {   // 读不到频率：兜底前一半核
                int last = (ncpu >= 8) ? 3 : (ncpu >= 4 ? ncpu / 2 - 1 : 0);
                for (int c = 0; c <= last; c++) CPU_SET(c, &cset);
            }
            sched_setaffinity(0, sizeof(cset), &cset);
        }
        // argv[0] 也伪装（exec 后进程名会取 argv[0]，ps 里看不到 sh/bash）
        char *argv[] = { kname, "-c", (char *) cmd, NULL };
        execv("/system/bin/sh", argv);
        _exit(127);
    }
    // 父进程
    close(slave);
    // 关键：master 设非阻塞，否则脚本后台进程不退时 read 永远阻塞
    int fl = fcntl(master, F_GETFL, 0);
    if (fl >= 0) fcntl(master, F_SETFL, fl | O_NONBLOCK);
    (*env)->ReleaseStringUTFChars(env, jcmd, cmd);
    g_child_pid = pid;
    LOGI("pty opened master=%d pid=%d", master, pid);
    return master;
}

JNIEXPORT jint JNICALL
Java_com_tencent_THY_ui_screen_PtyExec_nativeRead(JNIEnv *env, jclass clazz,
                                                  jint fd, jbyteArray buf) {
    jsize len = (*env)->GetArrayLength(env, buf);
    jbyte *b = (*env)->GetByteArrayElements(env, buf, NULL);
    ssize_t n = read(fd, b, (size_t) len);
    (*env)->ReleaseByteArrayElements(env, buf, b, 0);
    if (n < 0) return -1;
    return (jint) n;
}

JNIEXPORT jint JNICALL
Java_com_tencent_THY_ui_screen_PtyExec_nativeWrite(JNIEnv *env, jclass clazz,
                                                   jint fd, jbyteArray buf) {
    jsize len = (*env)->GetArrayLength(env, buf);
    jbyte *b = (*env)->GetByteArrayElements(env, buf, NULL);
    ssize_t n = write(fd, b, (size_t) len);
    (*env)->ReleaseByteArrayElements(env, buf, b, 0);
    if (n < 0) return -1;
    return (jint) n;
}

JNIEXPORT void JNICALL
Java_com_tencent_THY_ui_screen_PtyExec_nativeClose(JNIEnv *env, jclass clazz, jint fd) {
    if (fd >= 0) close(fd);
}





// 子进程是否还活着（WNOHANG 探测，不阻塞）
JNIEXPORT jboolean JNICALL
Java_com_tencent_THY_ui_screen_PtyExec_nativeIsAlive(JNIEnv *env, jclass clazz) {
    if (g_child_pid <= 0) return JNI_FALSE;
    int st = 0;
    pid_t r = waitpid(g_child_pid, &st, WNOHANG);
    if (r == 0) return JNI_TRUE;         // 还在跑
    g_child_pid = -1;                    // 已退出/被回收
    return JNI_FALSE;
}

// ── 显式注册：不依赖符号名（LTO/--exclude-libs 可能把 JNI 符号剥掉）──
static const JNINativeMethod g_methods[] = {
    { "nativeOpenPty", "(Ljava/lang/String;II)I", (void *) Java_com_tencent_THY_ui_screen_PtyExec_nativeOpenPty },
    { "nativeRead",    "(I[B)I",                  (void *) Java_com_tencent_THY_ui_screen_PtyExec_nativeRead },
    { "nativeWrite",   "(I[B)I",                  (void *) Java_com_tencent_THY_ui_screen_PtyExec_nativeWrite },
    { "nativeClose",   "(I)V",                    (void *) Java_com_tencent_THY_ui_screen_PtyExec_nativeClose },
    { "nativeIsAlive", "()Z",                     (void *) Java_com_tencent_THY_ui_screen_PtyExec_nativeIsAlive },
};

JNIEXPORT jint JNI_OnLoad(JavaVM *vm, void *reserved) {
    JNIEnv *env = NULL;
    if ((*vm)->GetEnv(vm, (void **) &env, JNI_VERSION_1_6) != JNI_OK) return JNI_ERR;
    jclass cls = (*env)->FindClass(env, "com/tencent/THY/ui/screen/PtyExec");
    if (!cls) return JNI_ERR;
    if ((*env)->RegisterNatives(env, cls, g_methods, sizeof(g_methods) / sizeof(g_methods[0])) != 0) {
        LOGE("RegisterNatives failed");
        return JNI_ERR;
    }
    LOGI("JNI_OnLoad ok, registered %d methods", (int)(sizeof(g_methods) / sizeof(g_methods[0])));
    return JNI_VERSION_1_6;
}
