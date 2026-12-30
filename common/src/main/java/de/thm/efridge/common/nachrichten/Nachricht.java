package de.thm.efridge.common.nachrichten;

import java.util.UUID;

/** Common rule: every message has a unique ID. */
public interface Nachricht {
    UUID nachrichtId();
}
