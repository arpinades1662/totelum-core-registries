package totelumarpinades.registries.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Work that must not stop the game, such as reading images: a few threads of low priority, that end when there is
 * nothing left, and a way back to the thread that draws.
 */
public final class Backstage {
    public interface Job extends Runnable {
        /** When it was last needed, as in {@link System#nanoTime()}. The latest goes first: it is what is being looked at. */
        long wanted();
    }

    private static final int MOST = Math.max(1, Math.min(3, Runtime.getRuntime().availableProcessors() / 4));
    private static final List<Job> WAITING = new ArrayList<>();
    private static int working;
    private static volatile Executor stage = Runnable::run;

    private Backstage() {
    }

    /** @param drawing runs things in the thread that draws, between two frames */
    public static void stage(Executor drawing) {
        stage = drawing;
    }

    public static void start(Job job) {
        synchronized (WAITING) {
            WAITING.add(job);
            if (working == MOST) return;
            working++;
        }
        Thread t = new Thread(Backstage::work, "Totelum reader");
        t.setDaemon(true);
        // Below the game, but not so much that a busy computer never gets to it.
        t.setPriority(Thread.NORM_PRIORITY - 1);
        t.start();
    }

    private static void work() {
        while (true) {
            Job next = null;
            synchronized (WAITING) {
                long now = System.nanoTime(), least = Long.MAX_VALUE;
                for (Job j : WAITING) {
                    long ago = now - j.wanted();
                    if (ago >= least) continue;
                    least = ago;
                    next = j;
                }
                if (next == null) {
                    working--;
                    return;
                }
                WAITING.remove(next);
            }
            try {
                next.run();
            } catch (Throwable e) {
                org.apache.logging.log4j.LogManager.getLogger("totelumregistries").error("Something could not be prepared", e);
            }
        }
    }

    /** From one of its threads: does this in the thread that draws and waits for it. Each frame does one or two of each thread. */
    public static void onStage(Runnable piece) throws InterruptedException {
        CountDownLatch done = new CountDownLatch(1);
        AtomicBoolean begun = new AtomicBoolean();
        Runnable once = () -> {
            if (begun.getAndSet(true)) return;
            try {
                piece.run();
            } finally {
                done.countDown();
            }
        };
        // The game throws away what is waiting when the player leaves a world: then it is asked again.
        do stage.execute(once); while (!done.await(1, TimeUnit.SECONDS));
        // So that the frame that has just done it does not do the next one too.
        Thread.sleep(2);
    }
}
