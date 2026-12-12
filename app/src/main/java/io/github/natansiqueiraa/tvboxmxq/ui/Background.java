package io.github.natansiqueiraa.tvboxmxq.ui;

import android.os.Handler;
import android.os.Looper;
import android.os.Process;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Trabalho fora da thread da tela. São só duas threads, para não disputar CPU com os vídeos. */
public final class Background {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService POOL = Executors.newFixedThreadPool(2, task -> new Thread(() -> {
        Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
        task.run();
    }));

    private Background() {
    }

    public interface Work<T> {
        T run();
    }

    public interface Result<T> {
        void onResult(T value);
    }

    public static <T> void run(Work<T> work, Result<T> result) {
        POOL.execute(() -> {
            T value = work.run();
            MAIN.post(() -> result.onResult(value));
        });
    }
}
