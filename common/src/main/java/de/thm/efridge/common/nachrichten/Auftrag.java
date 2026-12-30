package de.thm.efridge.common.nachrichten;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * HQ -> factory: this order should be produced.
 * The factory detects duplicates by auftragId. It stays the same when the order is resent.
 */
public record Auftrag(
        UUID nachrichtId,
        long auftragId,
        int kundennummer,
        Werk werk,
        List<Auftragsposition> positionen,
        Instant erstelltAm) implements Nachricht {

    public Auftrag {
        Objects.requireNonNull(nachrichtId, "nachrichtId fehlt");
        Objects.requireNonNull(werk, "werk fehlt");
        Objects.requireNonNull(erstelltAm, "erstelltAm fehlt");
        positionen = List.copyOf(positionen);
        if (positionen.isEmpty()) {
            throw new IllegalArgumentException("Ein Auftrag braucht mindestens eine Position");
        }
    }

    /** Creates a new message with its own ID and the current time. */
    public static Auftrag neu(long auftragId, int kundennummer, Werk werk, List<Auftragsposition> positionen) {
        return new Auftrag(UUID.randomUUID(), auftragId, kundennummer, werk, positionen, Instant.now());
    }
}
