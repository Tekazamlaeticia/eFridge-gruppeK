package de.thm.efridge.common.nachrichten;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Factory -> HQ: key figures since midnight.
 * The values are daily totals. HQ must not add up several messages of the same day.
 */
public record KpiMeldung(
        UUID nachrichtId,
        Werk werk,
        int auftraegeSeitMitternacht,
        int fertigeProdukteSeitMitternacht,
        List<Integer> fertigeProduktIds,
        BigDecimal teilekosten,
        BigDecimal produktionskosten,
        Instant erstelltAm) implements Nachricht {

    public KpiMeldung {
        Objects.requireNonNull(nachrichtId, "nachrichtId fehlt");
        Objects.requireNonNull(werk, "werk fehlt");
        Objects.requireNonNull(teilekosten, "teilekosten fehlen");
        Objects.requireNonNull(produktionskosten, "produktionskosten fehlen");
        Objects.requireNonNull(erstelltAm, "erstelltAm fehlt");
        fertigeProduktIds = List.copyOf(fertigeProduktIds);
    }

    /** Creates a new message with its own ID and the current time. */
    public static KpiMeldung neu(Werk werk, int auftraege, int fertigeProdukte, List<Integer> fertigeProduktIds,
                                 BigDecimal teilekosten, BigDecimal produktionskosten) {
        return new KpiMeldung(UUID.randomUUID(), werk, auftraege, fertigeProdukte, fertigeProduktIds,
                teilekosten, produktionskosten, Instant.now());
    }

    /** Calculated instead of sent, so the total is always correct. */
    public BigDecimal gesamtkosten() {
        return teilekosten.add(produktionskosten);
    }
}
