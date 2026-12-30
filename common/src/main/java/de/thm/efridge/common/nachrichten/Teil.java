package de.thm.efridge.common.nachrichten;

import java.math.BigDecimal;
import java.util.Objects;

/** A part of a product. The price is the one valid when the order was created. */
public record Teil(int teilId, String name, String lieferant, BigDecimal preis) {
    public Teil {
        Objects.requireNonNull(name, "name fehlt");
        Objects.requireNonNull(lieferant, "lieferant fehlt");
        Objects.requireNonNull(preis, "preis fehlt");
    }
}
