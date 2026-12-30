# Schnittstellen: Nachrichtenformate

Alle Nachrichten liegen als Java-Records im Modul `common`, Paket
`de.thm.efridge.common.nachrichten`. Sie sind für die Übertragung als JSON vorgesehen.
Die Namen der Queues werden mit der Architektur festgelegt.

## Übersicht

| Nachricht | Sender → Empfänger | Zweck |
|---|---|---|
| `Auftrag` | HQ → Werk | Auftrag zur Produktion |
| `Quittung` | Werk → HQ | Auftrag ist angekommen und gespeichert |
| `Auslastungsmeldung` | Werk → HQ | Offene Arbeit im Werk |
| `KpiMeldung` | Werk → HQ | Kennzahlen seit Mitternacht |
| `Ticket` | HQ → Support-Center, Support-Center ↔ Support-Center | Neues Ticket oder Übergabe |

## Gemeinsame Regeln

- Jede Nachricht hat eine eindeutige `nachrichtId` (UUID).
- Alle Zeiten sind in UTC (`Instant`), z. B. `2026-12-30T18:30:00Z`.
- Geldbeträge sind `BigDecimal`, damit keine Rundungsfehler entstehen.
- `Werk` hat die Werte `USA` und `CHINA`.
- Beim erneuten Senden bleibt die `auftragId` gleich. Daran erkennt das Werk Duplikate.

## Auftrag

| Feld | Typ | Bedeutung |
|---|---|---|
| `nachrichtId` | UUID | Eindeutige ID der Nachricht |
| `auftragId` | long | ID des Auftrags, von HQ vergeben |
| `kundennummer` | int | Kunde, der bestellt hat |
| `werk` | Werk | Ziel-Werk; ändert sich nach der Auswahl nicht mehr |
| `positionen` | Liste von Auftragsposition | Bestellte Produkte, mindestens eines |
| `erstelltAm` | Instant | Zeitpunkt der Erstellung |

**Auftragsposition**

| Feld | Typ | Bedeutung |
|---|---|---|
| `produktId` | int | ID des Produkts |
| `produktName` | String | Name des Produkts |
| `anzahl` | int | Bestellte Menge, mindestens 1 |
| `produktionszeitSekunden` | int | Produktionszeit für ein Stück, ohne Produktivitätsfaktor |
| `teile` | Liste von Teil | Benötigte Teile für ein Stück |

**Teil**

| Feld | Typ | Bedeutung |
|---|---|---|
| `teilId` | int | ID des Teils |
| `name` | String | Name des Teils |
| `lieferant` | String | Lieferant des Teils |
| `preis` | BigDecimal | Preis in HQ zum Zeitpunkt des Auftrags |

Produktionszeit, Teile und Preise sind im Auftrag enthalten. So kann das Werk auch
produzieren, wenn London offline ist.

## Quittung

| Feld | Typ | Bedeutung |
|---|---|---|
| `nachrichtId` | UUID | Eindeutige ID der Nachricht |
| `auftragId` | long | Bestätigter Auftrag |
| `werk` | Werk | Werk, das den Auftrag gespeichert hat |
| `erstelltAm` | Instant | Zeitpunkt der Quittung |

Die Quittung bedeutet nicht, dass der Auftrag fertig ist.

## Auslastungsmeldung

| Feld | Typ | Bedeutung |
|---|---|---|
| `nachrichtId` | UUID | Eindeutige ID der Nachricht |
| `werk` | Werk | Werk, das die Meldung sendet |
| `offeneAuftraege` | int | Anzahl der noch nicht fertigen Aufträge |
| `restzeitSekunden` | double | Geschätzte Restzeit der offenen Aufträge |
| `erstelltAm` | Instant | Zeitpunkt der Messung |

`restzeitSekunden = Summe der offenen Produktionszeiten / Produktivitätsfaktor`

Beispiel: 60 Sekunden offene Arbeit sind in den USA 60 / 1,0 = 60 s und in China 60 / 1,3 ≈ 46 s.

## KpiMeldung

| Feld | Typ | Bedeutung |
|---|---|---|
| `nachrichtId` | UUID | Eindeutige ID der Nachricht |
| `werk` | Werk | Werk, das die Meldung sendet |
| `auftraegeSeitMitternacht` | int | Eingegangene Aufträge seit Mitternacht |
| `fertigeProdukteSeitMitternacht` | int | Fertige Produkte (Stück) seit Mitternacht |
| `fertigeProduktIds` | Liste von Integer | Welche Produkte fertig wurden, jede ID einmal |
| `teilekosten` | BigDecimal | Kosten der Teile für die fertigen Produkte |
| `produktionskosten` | BigDecimal | Produktionszeit × Kosten pro Sekunde |
| `erstelltAm` | Instant | Zeitpunkt der Meldung |

Die Gesamtkosten (`teilekosten + produktionskosten`) werden mit `gesamtkosten()` berechnet
und nicht gesendet. Die Werte sind Tagessummen und dürfen nicht addiert werden.

## Ticket

| Feld | Typ | Bedeutung |
|---|---|---|
| `nachrichtId` | UUID | Eindeutige ID der Nachricht |
| `ticketId` | long | ID des Tickets, von HQ vergeben |
| `kundennummer` | int | Kunde, zu dem das Ticket gehört |
| `status` | TicketStatus | `OPEN` oder `CLOSED`; `CLOSED` ist endgültig |
| `erstelltAm` | Instant | Zeitpunkt der Erstellung |
| `geschlossenAm` | Instant oder null | Zeitpunkt der Schließung; `null`, solange das Ticket offen ist |
| `eintraege` | Liste von TicketEintrag | Alle Texte des Tickets |

**TicketEintrag**

| Feld | Typ | Bedeutung |
|---|---|---|
| `eintragId` | UUID | Eindeutige ID des Eintrags |
| `autor` | String | Person, die den Text geschrieben hat |
| `text` | String | Inhalt; wird nie geändert |
| `erstelltAm` | Instant | Zeitpunkt des Eintrags |

Die Änderungszeiten eines Tickets sind die Zeiten aller Einträge und `geschlossenAm`.
