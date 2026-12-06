LOCAL_PATH := $(call my-dir)
include $(CLEAR_VARS)
LOCAL_MODULE := zygisk
LOCAL_SRC_FILES := fakedevice.cpp doppid_engine.cpp
LOCAL_CPPFLAGS := -std=c++17 -fno-exceptions -fno-rtti -fvisibility=hidden
LOCAL_LDFLAGS := -Wl,--gc-sections -Wl,--exclude-libs,ALL
LOCAL_LDLIBS := -llog
include $(BUILD_SHARED_LIBRARY)
