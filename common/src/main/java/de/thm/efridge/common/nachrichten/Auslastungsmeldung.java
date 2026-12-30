package de.thm.efridge.common.nachrichten;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Factory -> HQ: how much work is still open.
 * restzeitSekunden = sum of open production times / productivity factor
 */
public record Auslastungsmeldung(
        UUID nachrichtId,
        Werk werk,
        int offeneAuftraege,
        double restzeitSekunden,
        Instant erstelltAm) implements Nachricht {

    public Auslastungsmeldung {
        Objects.requireNonNull(nachrichtId, "nachrichtId fehlt");
        Objects.requireNonNull(werk, "werk fehlt");
        Objects.requireNonNull(erstelltAm, "erstelltAm fehlt");
    }

    /** Creates a new message with its own ID and the current time. */
    public static Auslastungsmeldung neu(Werk werk, int offeneAuftraege, double restzeitSekunden) {
        return new Auslastungsmeldung(UUID.randomUUID(), werk, offeneAuftraege, restzeitSekunden, Instant.now());
    }
}
