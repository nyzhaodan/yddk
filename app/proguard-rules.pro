# 最终应用统一执行 R8；引擎公开 API、AIDL 和反射入口由引擎 consumer 规则保留。
-keepclassmembers class cn.yingda.duokai.** {
    native <methods>;
}
