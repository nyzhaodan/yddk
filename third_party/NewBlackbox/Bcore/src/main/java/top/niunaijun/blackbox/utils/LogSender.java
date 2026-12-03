package top.niunaijun.blackbox.utils;

import java.io.File;

/** 离线构建：保留二进制接口，但禁止收集或上传宿主/分身日志。 */
public final class LogSender {
    private LogSender() {
    }

    public static String send(String chatId, File logFile, String caption) {
        return "日志上传已禁用";
    }
}
