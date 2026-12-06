# eFridge – Projekt-Tickets

## Projektplanung

**Umfang:** 20 Tickets in 5 Phasen

**Ziel:** Alle Entwicklungsaufgaben bis zum **15.01.2027** abschließen. Anschließend folgen Tests, Präsentation und Pufferzeit bis zur Abgabe am **26.01.2027**.

### Größen der Tickets

| Größe | Geschätzter Aufwand |
|---|---|
| **S (Small)** | ca. ½ Tag |
| **M (Medium)** | ca. 1–2 Tage |
| **L (Large)** | ca. 2–4 Tage |

### Definition of Done (gilt für jedes Ticket)

Ein Ticket gilt als abgeschlossen, wenn:

- Der Code kommentiert ist und im Pull Request von der anderen Person überprüft wurde.
- Keine Exception den Prozess beendet; Fehler werden verständlich in der Konsole ausgegeben.
- Die Konsole den aktuellen Ablauf sichtbar macht (z. B. `[Werk USA] Auftrag 42 fertig`).
- Die README aktualisiert wurde, falls sich der Start oder die Konfiguration geändert hat.

---

# Phase 1 – Fundament

<text color="secondary" size="sm">Zeitraum: bis 13.12.2026</text>

## #1 Projekt-Setup

<badge color="warning">M</badge>

**Aufgaben:**
- Maven-Multi-Modul-Projekt erstellen:
  - `common`
  - `hq`
  - `factory`
  - `supplier`
  - `support-center`
  - `cli`
- Apache ActiveMQ Artemis lokal installieren.
- Broker konfigurieren und Startbefehl in der README dokumentieren.

**Fertig, wenn:**
- `mvn clean package` auf beiden Entwicklungsumgebungen fehlerfrei läuft.
- Jedes Modul eine startbare `main`-Klasse besitzt.

## #2 Referenzdaten

<badge color="success">S</badge>

**Aufgaben:**
- 5 Produkte definieren (ID, Name, Produktionszeit in Sekunden, 3–5 benötigte Teile).
- Teile mit Typ (Elektro/Mechanik), Lieferant und Preis definieren.
- Einige Kunden mit Kundennummer und Name anlegen.
- Produktivitätsfaktor pro Werk festlegen (z. B. USA: 1,0 / China: 1,3).

**Fertig, wenn:**
- Alle Referenzdaten im Modul `common` liegen und beim Start geladen werden.

## #3 Nachrichtenformate

<badge color="warning">M</badge>

**Aufgaben:**
- Folgende Klassen im Modul `common` erstellen:
  - `Auftrag`
  - `Quittung`
  - `Auslastungsmeldung`
  - `KPI-Meldung`
  - `Ticket`
- Jede Nachricht erhält eine eindeutige ID.

**Fertig, wenn:**
- Alle Nachrichtenformate in `docs/schnittstellen.md` dokumentiert sind (Feld, Typ und Bedeutung).

## #4 Architektur und Auslastungsmaß

<badge color="success">S</badge>

**Aufgaben:**
- Architekturskizze aktualisieren (Queues und REST-Endpunkte).
- Auslastungsmaß festlegen, z. B.:

  `Restzeit = Summe der Produktionszeiten offener Aufträge / Produktivität`

- Die sechs Testfälle anhand der geplanten Architektur theoretisch durchspielen.

**Fertig, wenn:**
- `docs/architektur.md` existiert und die Architektur abgestimmt ist.

---

# Phase 2 – Auftrag und Produktion

<text color="secondary" size="sm">Zeitraum: bis 20.12.2026</text>

## #5 HQ: Aufträge annehmen

<badge color="warning">M</badge>

**Aufgaben:**
- Aufträge von außen über REST entgegennehmen (z. B. `POST /auftraege`).
- Aufträge in H2 speichern.

**Fertig, wenn:**
- Ein Auftrag angenommen wird und eine ID erhält.
- Der Auftrag nach einem Neustart von HQ weiterhin vorhanden ist.

## #6 CLI für Aufträge

<badge color="success">S</badge>

**Aufgaben:**
- Eingabe von Kundennummer, Produkt-ID und Anzahl ermöglichen.
- Verfügbare Produkte und Kunden anzeigen.

**Fertig, wenn:**
- Ein über die CLI erstellter Auftrag im HQ-Log erscheint.

## #7 Werk: Empfang und Produktion

<badge color="warning">L</badge>

**Aufgaben:**
- Aufträge aus der eigenen Queue empfangen und in H2 speichern.
- Hintergrund-Thread für die Produktion implementieren:
  - Teile beschaffen (vorerst mit zufälliger Wartezeit).
  - Produktionszeit × Werksfaktor abwarten.
- Auftragsstatus verwalten:

  `EMPFANGEN → IN_PRODUKTION → FERTIG`

- Dieselbe Anwendung zweimal mit unterschiedlicher Konfiguration starten (USA und China).

**Fertig, wenn:**
- Beide Werke gleichzeitig laufen und Aufträge sichtbar produzieren.

## #8 Auslastung und Werkswahl

<badge color="warning">M</badge>

**Aufgaben:**
- Werke melden regelmäßig ihre aktuelle Auslastung an HQ.
- HQ wählt das weniger ausgelastete Werk.
- Bereits gesendete, aber noch nicht bestätigte Aufträge werden bei der Auslastung berücksichtigt.

**Fertig, wenn:**
- Testfall 1 funktioniert: Der zweite Auftrag wird sichtbar an das andere Werk weitergeleitet.

---

# Phase 3 – Genau-einmal-Verarbeitung

<text color="secondary" size="sm">Zeitraum: bis 03.01.2027</text>

## #9 HQ: Outbox und Quittungen

<badge color="warning">L</badge>

**Aufgaben:**
- Vor dem Senden den Auftrag mit Ziel-Werk und Status `GESENDET` speichern.
- Quittungen vom Werk empfangen und den Status auf `BESTÄTIGT` setzen.
- Wenn innerhalb von X Sekunden keine Quittung eingeht, den Auftrag erneut an **dasselbe Werk** senden.

**Fertig, wenn:**
- Ein Auftrag ohne Quittung erneut gesendet wird.
- Der Auftrag niemals an ein anderes Werk umgeleitet wird.

## #10 Werk: Duplikaterkennung

<badge color="warning">M</badge>

**Aufgaben:**
- Auftrags-ID mit einer Unique-Constraint speichern.
- Speicherung und Anlage des Produktionsauftrags in einer gemeinsamen Transaktion durchführen.
- Bei einem Duplikat:
  - Auftrag nicht erneut produzieren.
  - Quittung erneut senden.

**Fertig, wenn:**
- Testfall 6 erfolgreich funktioniert.

## #11 Fehlersimulation im Werk

<badge color="success">S</badge>

**Aufgaben:**
Folgende Konsolenbefehle implementieren:

| Befehl | Funktion |
|---|---|
| `drop-next-order` | Nächsten Auftrag verwerfen |
| `drop-next-ack` | Nächste Quittung verwerfen |
| `delay-ack <Sekunden>` | Quittung verzögert senden |

**Fertig, wenn:**
- Jeder Befehl während der Demo ausgelöst werden kann und im Log sichtbar ist.

## #12 Neustart ohne Datenverlust

<badge color="warning">M</badge>

**Aufgaben:**
- Werk setzt nach einem Neustart alle nicht fertiggestellten Aufträge fort.
- HQ verarbeitet nach einem Neustart alle offenen Outbox-Einträge weiter.

**Fertig, wenn:**
- Testfall 3 funktioniert: Das Werk wird während der Produktion beendet und neu gestartet. Der Auftrag wird genau einmal fertiggestellt.

---

# Phase 4 – London offline, KPIs und Lieferanten

<text color="secondary" size="sm">Zeitraum: bis 08.01.2027</text>

## #13 London offline

<badge color="warning">M</badge>

**Aufgaben:**
- HQ-Konsolenbefehle `offline` und `online` zur Simulation einer Netzwerkstörung implementieren.
- Werke produzieren während des Ausfalls unabhängig weiter.
- Neue Aufträge bleiben in HQ gespeichert und werden nach Wiederherstellung der Verbindung genau einmal versendet.

**Fertig, wenn:**
- Testfälle 2 und 4 erfolgreich funktionieren.

## #14 KPIs und Kosten

<badge color="warning">M</badge>

**Aufgaben:**
- Jedes Werk berechnet:
  - Aufträge seit Mitternacht.
  - Fertiggestellte Waren seit Mitternacht.
  - Gesamtkosten (Teilekosten + Produktionszeit × Stundensatz).
- KPIs automatisch mehrmals täglich an HQ senden (für die Demo beispielsweise jede Minute).

**Fertig, wenn:**
- HQ die KPIs beider Werke anzeigen kann.

## #15 Teilepreise zentral in HQ

<badge color="success">S</badge>

**Aufgaben:**
- Teilepreise zentral in HQ verwalten.
- Konsolenbefehl zum Ändern der Preise implementieren.
- Werke übernehmen Preisänderungen und bestellen zum jeweils aktuellen Preis.

**Fertig, wenn:**
- Eine Preisänderung in HQ die Kostenberechnung im Werk beeinflusst.

## #16 Lieferanten-Service (Bonus)

<badge color="warning">L</badge>

**Aufgaben:**
- REST-Service für zwei Lieferanten implementieren:
  - `electroStuff`
  - `CoolMechanics`
- Beide Lieferanten als separate Prozesse starten.
- REST-Endpunkte implementieren:

| Methode | Endpunkt | Funktion |
|---|---|---|
| POST | `/bestellungen` | Asynchrone Bestellung erstellen |
| GET | `/bestellungen/{id}` | Bestellstatus abfragen |

- Nach einer zufälligen Wartezeit wird der Status auf `delivered` gesetzt.
- Werk bestellt Teile über den Lieferanten-Service, anstatt nur zufällig zu warten.

**Fertig, wenn:**
- Das Werk sichtbar auf den Status `delivered` wartet und anschließend mit der Produktion beginnt.

---

# Phase 5 – Lager, Support und Abschluss

<text color="secondary" size="sm">Zeitraum: bis 15.01.2027</text>

## #17 Lager im Werk (Bonus)

<badge color="warning">M</badge>

**Aufgaben:**
- Begrenzten Lagerbestand pro Teil verwalten.
- Mindestbestand definieren.
- Automatische Nachbestellung implementieren.
- Produktion entnimmt benötigte Teile aus dem Lager und bestellt nur bei Bedarf nach.

**Fertig, wenn:**
- Lagerbestand und automatische Nachbestellungen im Log sichtbar sind.

## #18 Support: Tickets erstellen und weiterleiten

<badge color="warning">M</badge>

**Aufgaben:**
- Ticket über die CLI erstellen.
- Ticket über HQ an das aktive Support-Center weiterleiten.
- Zwei Support-Center implementieren:
  - Pune
  - Mexiko-Stadt
- Jedes Support-Center besitzt eine eigene H2-Datenbank.
- Ticket-Daten verwalten:
  - Kundennummer
  - Status
  - Erstellzeit und Änderungszeiten in UTC
  - Text

**Fertig, wenn:**
- Ein neues Ticket im aktiven Support-Center erscheint.

## #19 Support: Gleichzeitige Bearbeitung und Übergabe

<badge color="warning">L</badge>

**Aufgaben:**
- Texte ausschließlich anhängen (jeder Eintrag in einer eigenen Zeile).
- Vorhandene Texte dürfen niemals überschrieben werden.
- Tickets dürfen nur von `open` auf `closed` gesetzt werden.
- Geschlossene Tickets bleiben endgültig geschlossen.
- Übergabe offener Tickets zwischen Pune und Mexiko-Stadt implementieren (Simulation eines Schichtwechsels).

**Fertig, wenn:**
- Testfall 5 erfolgreich funktioniert.

## #20 Gesamttest und Demo-Ablauf

<badge color="warning">M</badge>

**Aufgaben:**
- Alle sechs Testfälle vollständig durchspielen.
- Testergebnisse dokumentieren.
- Demo-Skript erstellen:
  - Reihenfolge der Prozessstarts.
  - Benötigte Konsolenbefehle.
  - Zu demonstrierende Funktionen.
- README um den Abschnitt **„Bauen und Starten“** vervollständigen.

**Fertig, wenn:**
- Die komplette Demo zweimal hintereinander ohne Probleme durchläuft.

---

# 6. Nach dem 15.01.2027

Nach Abschluss der Entwicklungsphase stehen folgende Aufgaben an:

- 2–3 Präsentationsfolien zu Architektur und Technologien erstellen.
- Generalprobe der Demo durchführen (ca. 15 Minuten).
- Dokumentation und letzte Fehlerkorrekturen abschließen.
- Ausreichend Pufferzeit für die finale Abgabe einplanen.

## 7. Abgabe

**Abgabetermin: 26.01.2027, 23:59 Uhr**

Abgabe über Git.
