package io.github.mcoriax.mcidentitycosmetic.common;

import io.github.mcengine.mclibs.common.log.LogDraft;

import java.util.UUID;

/** Says what a change of the cosmetics writes to the log. */
public final class CosmeticLogEntries {

    private CosmeticLogEntries() {
    }

    /**
     * Describes a call of the storage.
     *
     * @param method    The function of the storage.
     * @param arguments What it was called with.
     * @param answer    What it answered; null when it answered nothing or failed.
     * @return What changed, or null when the call only reads.
     */
    public static LogDraft describe(String method, Object[] arguments, Object answer) {
        return switch (method) {
            // A skin is a long texture value, so the entry says only whether there is one.
            case "saveSkin" -> LogDraft.activity(arguments[1] == null ? "skin.removed" : "skin.changed").player((UUID) arguments[0]);
            case "saveAura" -> LogDraft.activity(arguments[1] == null ? "aura.removed" : "aura.changed").player((UUID) arguments[0])
                    .with("aura", arguments[1]);
            default -> null;
        };
    }
}
