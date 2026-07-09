package com.example.translate.util;

import android.os.Handler;
import android.os.Looper;

public class ThreadUtil {
    // 主线程Handler
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    // 运行在子线程
    public static void runOnSubThread(Runnable runnable) {
        new Thread(runnable).start();
    }

    // 运行在主线程
    public static void runOnMainThread(Runnable runnable) {
        MAIN_HANDLER.post(runnable);
    }
}