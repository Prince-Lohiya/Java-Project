package com.studentrank.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Shared thread-pool and main-thread dispatcher so SQLite, Stream analytics,
 * multithreaded pipelines, and TCP calls never block the UI thread.
 */
public final class AppExecutor {
    private static final ExecutorService IO_EXECUTOR = Executors.newFixedThreadPool(3);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private AppExecutor() {
    }

    public static void runBackground(Runnable task) {
        IO_EXECUTOR.execute(task);
    }

    public static void runMain(Runnable uiTask) {
        MAIN_HANDLER.post(uiTask);
    }
}
