package de.thm.efridge.common.nachrichten;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Factory -> HQ: the order has arrived and is stored.
 * The acknowledgement does not mean that the order is finished.
 */
public record Quittung(
        UUID nachrichtId,
        long auftragId,
        Werk werk,
        Instant erstelltAm) implements Nachricht {

    public Quittung {
        Objects.requireNonNull(nachrichtId, "nachrichtId fehlt");
        Objects.requireNonNull(werk, "werk fehlt");
        Objects.requireNonNull(erstelltAm, "erstelltAm fehlt");
    }

    /** Creates a new message with its own ID and the current time. */
    public static Quittung neu(long auftragId, Werk werk) {
        return new Quittung(UUID.randomUUID(), auftragId, werk, Instant.now());
    }
}
