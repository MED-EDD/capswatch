package capswatch;

import javafx.application.Platform;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/*
  Monitors Caps Lock state on a background thread and notifies a callback
  on the JavaFX Application Thread when the state changes.
 
  <p>Uses {@link ScheduledExecutorService} instead of {@code Timeline} to avoid
  blocking the FX thread during detection. The daemon thread ensures the JVM
  can exit cleanly even if {@link #stop()} is not called.</p>
 
  <p>Thread safety: All detection runs on the background thread. UI callbacks
  are dispatched via {@link Platform#runLater(Runnable)}, which is the only
  safe way to update JavaFX nodes from a non-FX thread.</p>
 */
public class CapsLockMonitor {

    /** Polling interval in milliseconds. 150ms gives near-instant feedback. */
    private static final long POLL_INTERVAL_MS = 150;

    /** Timeout for graceful shutdown in seconds. */
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 2;

    private final CapsLockDetector detector;
    private final Consumer<Boolean> onStateChanged;

    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> pollingTask;

    /** Tracks the last known state to avoid redundant UI updates. */
    private final AtomicBoolean lastKnownState = new AtomicBoolean(false);

    /** Whether the monitor has been started. */
    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * Creates a new CapsLockMonitor.
     *
     * @param detector       the detection strategy to use
     * @param onStateChanged callback invoked on the FX thread when state changes;
     *                       receives {@code true} for ON, {@code false} for OFF
     */
    public CapsLockMonitor(CapsLockDetector detector, Consumer<Boolean> onStateChanged) {
        this.detector = detector;
        this.onStateChanged = onStateChanged;
    }

    /**
     * Starts polling for Caps Lock state changes.
     * Performs an immediate initial check, then schedules periodic polling.
     *
     * @throws IllegalStateException if already running
     */
    public void start() {
        if (running.getAndSet(true)) {
            throw new IllegalStateException("CapsLockMonitor is already running");
        }

        // Create a single-thread scheduler with a daemon thread so it won't
        // prevent JVM shutdown if stop() is missed.
        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "CapsWatch-Monitor");
            thread.setDaemon(true);
            return thread;
        });

        // Perform initial check immediately, then poll at fixed rate
        pollingTask = scheduler.scheduleAtFixedRate(
                this::pollCapsLock,
                0,                   // no initial delay
                POLL_INTERVAL_MS,
                TimeUnit.MILLISECONDS
        );

        System.out.println("[CapsWatch] Monitor started (polling every " + POLL_INTERVAL_MS + "ms)");
    }

    /**
     * Stops polling and shuts down the background thread gracefully.
     * Safe to call multiple times.
     */
    public void stop() {
        if (!running.getAndSet(false)) return;

        if (pollingTask != null) {
            pollingTask.cancel(false); // don't interrupt if running
        }

        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                    System.err.println("[CapsWatch] Monitor forced shutdown after timeout");
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("[CapsWatch] Monitor stopped");
    }

    /**
     * Called on the background thread at each polling interval.
     * Only dispatches a UI update if the state actually changed.
     */
    private void pollCapsLock() {
        try {
            boolean currentState = detector.isCapsLockOn();
            boolean previousState = lastKnownState.getAndSet(currentState);

            if (currentState != previousState) {
                // State changed — notify UI on FX thread
                Platform.runLater(() -> onStateChanged.accept(currentState));
            }
        } catch (Exception e) {
            // Catch any unexpected exception to prevent the scheduled task
            // from being silently cancelled by the ScheduledExecutorService.
            System.err.println("[CapsWatch] Polling error: " + e.getMessage());
        }
    }

    /**
     * Forces an immediate state check and UI update, regardless of whether
     * the state has changed. Useful for initial UI setup.
     * Must be called after {@link #start()}.
     */
    public void forceUpdate() {
        boolean currentState = detector.isCapsLockOn();
        lastKnownState.set(currentState);
        Platform.runLater(() -> onStateChanged.accept(currentState));
    }
}
