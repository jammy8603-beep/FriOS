#include <jni.h>
#include <fstream>
#include <string>
#include <sys/utsname.h>
#include <android/log.h>

#define LOG_TAG "FriOS_HW_Bridge"
#define ALOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

namespace {
std::string read_sysfs_trimmed(const char* path, const std::string& fallback) {
    std::ifstream ifs(path);
    if (!ifs.is_open()) {
        return fallback;
    }
    std::string value;
    std::getline(ifs, value);
    while (!value.empty() && (value.back() == '\n' || value.back() == '\r' || value.back() == ' ')) {
        value.pop_back();
    }
    return value.empty() ? fallback : value;
}
}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_org_frios_settings_FriHardwareBridge_readBatteryCapacity(JNIEnv* env, jobject /*thiz*/) {
    std::string cap = read_sysfs_trimmed("/sys/class/power_supply/battery/capacity", "unknown");
    ALOGI("Battery capacity sysfs read: %s%%", cap.c_str());
    return env->NewStringUTF(cap.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_org_frios_settings_FriHardwareBridge_readKernelRelease(JNIEnv* env, jobject /*thiz*/) {
    struct utsname info {};
    if (uname(&info) != 0) {
        return env->NewStringUTF("unknown");
    }
    return env->NewStringUTF(info.release);
}
