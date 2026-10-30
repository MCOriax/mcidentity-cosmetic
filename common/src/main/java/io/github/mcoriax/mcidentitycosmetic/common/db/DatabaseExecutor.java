package io.github.mcoriax.mcidentitycosmetic.common.db;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The daemon worker pool every storage backend runs its operations on, with the
 * failure semantics they share.
 *
 * <p>Reads resolve to a fallback and writes complete normally after logging a
 * failure of the backend's own kind, while {@link #runOrThrow} completes
 * exceptionally so a caller can retry. Any other failure fails the returned
 * future, as it did when each backend carried its own copy of this code.</p>
 */
final class DatabaseExecutor {

    /**
     * Logger for failed reads and writes.
     */
    private static final Logger LOGGER = Logger.getLogger(DatabaseExecutor.class.getName());

    /**
     * The worker pool.
     */
    private final ExecutorService executor;

    /**
     * The failure kind that is logged rather than propagated.
     */
    private final Class<? extends Exception> handled;

    /**
     * Creates the pool.
     * @param poolSize The number of worker threads.
     * @param poolName The base name given to the worker threads.
     * @param handled The failure kind the backend logs and recovers from.
     */
    DatabaseExecutor(int poolSize, String poolName, Class<? extends Exception> handled) {
        AtomicInteger counter = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(poolSize, runnable -> {
            Thread thread = new Thread(runnable, poolName + "-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        });
        this.handled = handled;
    }

    /**
     * Runs a write, logging a handled failure without failing the future.
     * @param action The write.
     * @return A future that completes once the write finishes.
     */
    CompletableFuture<Void> run(Operation<Void> action) {
        return supply(null, action, "Cosmetic database write failed");
    }

    /**
     * Runs an operation whose handled failure must reach the caller.
     * @param action The operation.
     * @param failureMessage The message of the wrapping exception.
     * @return A future that completes exceptionally on failure.
     */
    CompletableFuture<Void> runOrThrow(Operation<Void> action, String failureMessage) {
        return CompletableFuture.runAsync(() -> {
            try {
                action.call();
            } catch (Exception e) {
                if (handled.isInstance(e)) {
                    throw new RuntimeException(failureMessage, e);
                }
                throw propagate(e);
            }
        }, executor);
    }

    /**
     * Runs a task with no failure handling, so any failure fails the future as is.
     * @param action The task.
     * @return A future that completes once the task finishes.
     */
    CompletableFuture<Void> runUnhandled(Runnable action) {
        return CompletableFuture.runAsync(action, executor);
    }

    /**
     * Runs a read, returning a fallback after logging a handled failure.
     * @param fallback The value returned when the read fails.
     * @param action The read.
     * @param <T> The result type.
     * @return A future completing with the result, or the fallback on failure.
     */
    <T> CompletableFuture<T> read(T fallback, Operation<T> action) {
        return supply(fallback, action, "Cosmetic database read failed");
    }

    /**
     * Stops accepting work.
     */
    void shutdown() {
        executor.shutdown();
    }

    /**
     * Runs an operation, logging a handled failure and resolving to a fallback.
     * @param fallback The value returned on a handled failure.
     * @param action The operation.
     * @param logMessage The message logged with the failure.
     * @param <T> The result type.
     * @return The pending result.
     */
    private <T> CompletableFuture<T> supply(T fallback, Operation<T> action, String logMessage) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return action.call();
            } catch (Exception e) {
                if (!handled.isInstance(e)) {
                    throw propagate(e);
                }
                LOGGER.log(Level.WARNING, logMessage, e);
                return fallback;
            }
        }, executor);
    }

    /**
     * Rethrows an unhandled failure unchanged when unchecked, wrapped otherwise.
     * @param e The failure.
     * @return Never returns normally; typed so callers can {@code throw} it.
     */
    private static RuntimeException propagate(Exception e) {
        if (e instanceof RuntimeException runtime) {
            return runtime;
        }
        return new CompletionException(e);
    }

    /**
     * A storage operation that may fail.
     * @param <T> The result type.
     */
    @FunctionalInterface
    interface Operation<T> {
        /**
         * Runs the operation.
         * @return The result.
         * @throws Exception If the operation fails.
         */
        T call() throws Exception;
    }
}
