package de.thm.efridge.common.nachrichten;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A text in a ticket. Entries are only appended, never changed.
 * A support center uses eintragId to recognise entries it has already stored.
 */
public record TicketEintrag(UUID eintragId, String autor, String text, Instant erstelltAm) {
    public TicketEintrag {
        Objects.requireNonNull(eintragId, "eintragId fehlt");
        Objects.requireNonNull(autor, "autor fehlt");
        Objects.requireNonNull(text, "text fehlt");
        Objects.requireNonNull(erstelltAm, "erstelltAm fehlt");
    }

    /** Creates a new entry with its own ID and the current time. */
    public static TicketEintrag neu(String autor, String text) {
        return new TicketEintrag(UUID.randomUUID(), autor, text, Instant.now());
    }
}
