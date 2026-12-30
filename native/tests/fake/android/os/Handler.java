package android.os;

import java.util.ArrayDeque;

/** Runs nothing by itself: the test calls drain(), which counts the rounds. */
public class Handler {
    static final ArrayDeque<Runnable> queue = new ArrayDeque<Runnable>();

    public Handler(Looper l) {
    }

    public final boolean postDelayed(Runnable r, long ms) {
        return queue.add(r);
    }

    public static int drain() {
        int n = 0;
        for (Runnable r; (r = queue.poll()) != null; n++) r.run();
        return n;
    }
}
