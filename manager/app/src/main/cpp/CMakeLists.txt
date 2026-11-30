
# For more information about using CMake with Android Studio, read the
# documentation: https://d.android.com/studio/projects/add-native-code.html

# Sets the minimum version of CMake required to build the native library.
cmake_minimum_required(VERSION 3.18.1)

project("kernelsu")

find_package(cxx REQUIRED CONFIG)
link_libraries(cxx::cxx)

add_library(kernelsu
        SHARED
        jni.cc
        ksu.cc
        )

target_include_directories(kernelsu PRIVATE .)

find_library(log-lib log)

target_link_libraries(kernelsu ${log-lib})

add_library(adbroot SHARED adbroot.cc)
target_link_libraries(adbroot ${log-lib})

# 伪终端执行（MT 同款交互环境）
add_library(ptyexec SHARED pty_exec.c)
target_link_libraries(ptyexec ${log-lib} util)
# 不让 LTO/--exclude-libs 把 JNI 符号剥掉
target_link_options(ptyexec PRIVATE -Wl,--export-dynamic-symbol=JNI_OnLoad -Wl,--undefined=JNI_OnLoad)
set_target_properties(ptyexec PROPERTIES C_VISIBILITY_PRESET default)
