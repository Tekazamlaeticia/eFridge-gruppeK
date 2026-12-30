package de.thm.efridge.common.nachrichten;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * HQ -> support center, and handover between Pune and Mexico City.
 * The modification times are the times of the entries and geschlossenAm.
 */
public record Ticket(
        UUID nachrichtId,
        long ticketId,
        int kundennummer,
        TicketStatus status,
        Instant erstelltAm,
        Instant geschlossenAm,
        List<TicketEintrag> eintraege) implements Nachricht {

    public Ticket {
        Objects.requireNonNull(nachrichtId, "nachrichtId fehlt");
        Objects.requireNonNull(status, "status fehlt");
        Objects.requireNonNull(erstelltAm, "erstelltAm fehlt");
        eintraege = List.copyOf(eintraege);
        // Only a closed ticket has a closing time
        if ((status == TicketStatus.CLOSED) != (geschlossenAm != null)) {
            throw new IllegalArgumentException("status und geschlossenAm passen nicht zusammen");
        }
    }

    /** Creates a new, open ticket with the first text. */
    public static Ticket neu(long ticketId, int kundennummer, TicketEintrag ersterEintrag) {
        return new Ticket(UUID.randomUUID(), ticketId, kundennummer, TicketStatus.OPEN,
                Instant.now(), null, List.of(ersterEintrag));
    }
}
