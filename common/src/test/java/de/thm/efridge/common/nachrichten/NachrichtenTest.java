package de.thm.efridge.common.nachrichten;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Checks that all messages can be converted to JSON and back without data loss. */
class NachrichtenTest {
    private final JsonMapper json = JsonMapper.builder().build();

    static List<Nachricht> alleNachrichten() {
        var teil = new Teil(1, "Kompressor", "CoolMechanics", new BigDecimal("80.00"));
        var position = new Auftragsposition(1, "eFridge Basic", 2, 10, List.of(teil));
        var eintrag = TicketEintrag.neu("Anna", "Kühlschrank ist zu warm");
        return List.of(
                Auftrag.neu(42, 1001, Werk.USA, List.of(position)),
                Quittung.neu(42, Werk.USA),
                Auslastungsmeldung.neu(Werk.CHINA, 3, 34.6),
                KpiMeldung.neu(Werk.CHINA, 5, 4, List.of(1, 2), new BigDecimal("157.50"), new BigDecimal("15.00")),
                Ticket.neu(7, 1001, eintrag),
                new Ticket(UUID.randomUUID(), 8, 1002, TicketStatus.CLOSED, Instant.now(), Instant.now(),
                        List.of(eintrag)));
    }

    @ParameterizedTest
    @MethodSource("alleNachrichten")
    void bleibtAlsJsonGleich(Nachricht nachricht) {
        String text = json.writeValueAsString(nachricht);
        assertThat(json.readValue(text, nachricht.getClass())).isEqualTo(nachricht);
    }

    @Test
    void jedeNachrichtHatEineEigeneId() {
        assertThat(alleNachrichten()).extracting(Nachricht::nachrichtId).doesNotContainNull().doesNotHaveDuplicates();
    }

    @Test
    void gesamtkostenSindTeilePlusProduktion() {
        var kpi = KpiMeldung.neu(Werk.USA, 1, 1, List.of(1), new BigDecimal("157.50"), new BigDecimal("25.00"));
        assertThat(kpi.gesamtkosten()).isEqualByComparingTo("182.50");
    }

    @Test
    void ungueltigeDatenWerdenAbgelehnt() {
        assertThatThrownBy(() -> Auftrag.neu(1, 1001, Werk.USA, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Auftragsposition(1, "eFridge Basic", 0, 10, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Ticket(UUID.randomUUID(), 1, 1001, TicketStatus.CLOSED,
                Instant.now(), null, List.of())).isInstanceOf(IllegalArgumentException.class);
    }
}
