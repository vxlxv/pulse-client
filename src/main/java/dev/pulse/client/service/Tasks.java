package dev.pulse.client.service;

import net.minecraft.client.Minecraft;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** The client's only background threads. Network and disk work goes here, never on the main thread. */
public final class Tasks {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> daemon(r, "Pulse IO"));
    private static final ScheduledExecutorService NETWORK = Executors.newScheduledThreadPool(2, r -> daemon(r, "Pulse Network"));

    private Tasks() { }

    private static Thread daemon(Runnable r, String name) {
        Thread thread = new Thread(r, name);
        thread.setDaemon(true);
        return thread;
    }

    /** Ordered file work. */
    public static ExecutorService io() { return IO; }

    /** HTTP and IPC; schedule polling here and cancel the future when the module is disabled. */
    public static ScheduledExecutorService network() { return NETWORK; }

    public static void onMainThread(Runnable task) { Minecraft.getMinecraft().addScheduledTask(task); }

    /** Lets pending saves finish when the game closes. */
    public static void shutdown() {
        NETWORK.shutdownNow();
        IO.shutdown();
        try {
            IO.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
