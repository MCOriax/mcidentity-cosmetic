package io.github.mcoriax.mcidentitycosmetic.api.db;

import io.github.mcoriax.mcidentitycosmetic.api.CosmeticProvider;
import io.github.mcoriax.mcidentitycosmetic.api.model.Cosmetics;

import java.util.concurrent.CompletableFuture;

/**
 * The persistence contract every storage backend implements.
 *
 * <p>Five backends satisfy it: SQLite, MySQL, PostgreSQL, MongoDB and the
 * MCIdentity central REST server. Callers never see which one is configured.</p>
 *
 * <p>A read that fails gives {@link Cosmetics#NONE} and a write that fails
 * completes normally; both are logged. Only {@link #initializeSchema()} reports
 * its failure.</p>
 */
public interface IMCIdentityCosmeticDB extends CosmeticProvider {

    /**
     * Creates this plugin's table if it does not exist.
     *
     * <p>Idempotent: re-run on every start. Completes exceptionally on failure
     * so the caller can retry rather than run against a missing schema.</p>
     * @return A future that completes when the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Waits a limited time for the operations already started, then releases the
     * backend's connections and worker threads.
     */
    void shutdown();
}
