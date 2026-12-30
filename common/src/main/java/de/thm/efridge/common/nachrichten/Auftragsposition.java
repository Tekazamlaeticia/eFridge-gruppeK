package de.thm.efridge.common.nachrichten;

import java.util.List;
import java.util.Objects;

/**
 * An ordered product with its quantity.
 * Production time and parts are included so the factory does not have to ask London.
 */
public record Auftragsposition(
        int produktId,
        String produktName,
        int anzahl,
        int produktionszeitSekunden,
        List<Teil> teile) {

    public Auftragsposition {
        Objects.requireNonNull(produktName, "produktName fehlt");
        if (anzahl < 1) {
            throw new IllegalArgumentException("anzahl muss mindestens 1 sein");
        }
        if (produktionszeitSekunden < 0) {
            throw new IllegalArgumentException("produktionszeitSekunden darf nicht negativ sein");
        }
        // Own, unmodifiable copy of the list
        teile = List.copyOf(teile);
    }
}
