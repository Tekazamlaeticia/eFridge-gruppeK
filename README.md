# eFridge – Verteiltes System

Semesterprojekt im Modul **PI5001 Verteilte Systeme**  
Technische Hochschule Mittelhessen (THM) – WiSe 2026/27

## 1. Projektbeschreibung

Wir simulieren die IT der Firma **eFridge.com** als verteiltes System.

Aufträge kommen in der Zentrale in London an und werden an das weniger ausgelastete Werk (USA oder China) weitergeleitet. Dort werden die Produkte hergestellt.

Die Werke bestellen benötigte Teile bei zwei Lieferanten und senden mehrmals täglich Kennzahlen (KPIs) an die Zentrale in London.

Zusätzlich werden Support-Tickets in Pune (Indien) und Mexiko-Stadt bearbeitet.

Jede Komponente läuft als **eigenständiger Prozess** und gibt über ihre Konsole aus, welche Aktionen gerade ausgeführt werden.

## 2. Systemkomponenten

| Komponente | Anzahl Prozesse | Aufgabe |
|---|---:|---|
| **HQ London** | 1 | Nimmt Aufträge an, wählt das Werk anhand der Auslastung aus, empfängt KPIs, pflegt Teilepreise und erstellt Tickets. |
| **Werk** | 2 (USA, China) | Nimmt Aufträge an, beschafft Teile, simuliert die Produktion und sendet KPIs. |
| **Lieferant** (optional) | 2 (electroStuff, CoolMechanics) | Nimmt Teilebestellungen asynchron entgegen; der Bestellstatus kann abgefragt werden. |
| **Support-Center** | 2 (Pune, Mexiko-Stadt) | Bearbeitet Tickets mit jeweils eigener lokaler Datenbank. |
| **CLI** | 1 oder mehr | Ermöglicht die Eingabe von Aufträgen und Support-Tickets. |
| **Message Broker** | 1 | Apache ActiveMQ Artemis für die asynchrone Nachrichtenübermittlung. |

## 3. Geplante Technologien

| Bereich | Technologie | Begründung |
|---|---|---|
| Programmiersprache | Java 26 | Im Team bekannt; Beispiele aus der Vorlesung basieren auf Java. |
| Framework | Spring Boot | REST, Datenbankzugriff und JMS mit wenig Konfiguration. |
| Kommunikation HQ ↔ Werke | JMS (ActiveMQ Artemis, persistente Queues) | Asynchrone Kommunikation; Nachrichten gehen bei einem Ausfall von London nicht verloren. |
| Kommunikation Werk ↔ Lieferant | REST | Asynchrone Bestellung mit anschließender Statusabfrage. |
| Datenhaltung | H2 (Dateimodus), eine Datenbank pro Prozess | Daten bleiben über Neustarts hinweg erhalten; keine zusätzliche Installation erforderlich. |
| Build-System | Maven (Multi-Modul) | Ein Repository mit einem eigenen Modul pro Komponente. |

Die Architektur wird im Verzeichnis `docs/` dokumentiert und während des Projekts kontinuierlich aktualisiert.

## 4. Nicht-funktionale Anforderungen

| Anforderung | Geplanter Ansatz |
|---|---|
| Jeder Auftrag wird genau einmal produziert | Outbox in HQ: Aufträge werden gespeichert und bei fehlender Quittung erneut an **dasselbe Werk** gesendet. Duplikaterkennung im Werk anhand der Auftrags-ID. |
| Exceptions führen nie zum Abbruch | Fehlerbehandlung an allen Ein- und Ausgängen sowie verständliche Log-Ausgaben. |
| Neustart ohne Datenverlust | Persistenter Zustand jedes Prozesses (H2) und persistente Message Queues. |
| Netzausfall in London | Werke arbeiten unabhängig weiter. Neue Aufträge warten in HQ und werden nach Wiederherstellung der Verbindung genau einmal versendet. |
| Gleichzeitige Bearbeitung eines Tickets | Texte werden ausschließlich angehängt und niemals überschrieben. Das Schließen eines Tickets ist eine bedingte und endgültige Änderung. |

## 5. Testfälle für die Demo

| Nr. | Testfall | Status |
|---:|---|---|
| 1 | Zwei Aufträge nacheinander: Der zweite Auftrag wird sichtbar an das weniger ausgelastete Werk weitergeleitet. | Offen |
| 2 | Unterbrechung der Kommunikation zwischen HQ und Werk. | Offen |
| 3 | Werkprozess während der Produktion beenden und neu starten: Der Auftrag wird genau einmal fertiggestellt. | Offen |
| 4 | London vom Netzwerk trennen: Das Werk produziert weiter. Ein neuer Auftrag wartet und wird nach Wiederherstellung der Verbindung genau einmal versendet. | Offen |
| 5 | Zwei Bearbeiter hängen gleichzeitig Text an dasselbe Ticket an. Beide Texte bleiben erhalten; das Schließen ist endgültig. | Offen |
| 6 | Quittung geht verloren: Derselbe Auftrag wird erneut an dasselbe Werk gesendet und dort genau einmal fertiggestellt. | Offen |

## 6. Voraussetzungen

Für die lokale Ausführung werden folgende Komponenten benötigt:

- **Java 26** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **Apache ActiveMQ Artemis** (lokaler Broker unter `tcp://localhost:61616`)

## 7. Bauen und Starten

*Wird ergänzt, sobald die ersten Komponenten lauffähig sind.*

## 8. Arbeitsweise und Git-Workflow

- Der Branch `main` enthält ausschließlich lauffähigen Code.
- Neue Funktionen werden in separaten Branches entwickelt, z. B. `feature/auftragssteuerung`.
- Änderungen werden über **Pull Requests** in `main` integriert.
- Vor dem Merge werden Änderungen von einer anderen Person überprüft, damit alle Beteiligten den gesamten Code verstehen und erklären können.
- Aufgaben und Fehler werden über **GitHub Issues** verwaltet.

## 9. Zeitplan

| Zeitraum | Ziel |
|---|---|
| Bis 13.12.2026 | Repository, Architektur, Schnittstellen und Referenzdaten |
| Bis 20.12.2026 | Auftrag → HQ → Werk → Produktion → Quittung; Auslastungssteuerung (Test 1) |
| Bis 03.01.2027 | Genau-einmal-Verarbeitung, Neustart und Ausfall von London (Tests 2, 3, 4 und 6) |
| Bis 10.01.2027 | KPIs und Kosten, Lieferanten und Lager (Bonus) |
| Bis 17.01.2027 | Support-System (Test 5) |
| Bis 24.01.2027 | Gesamttest, Demo-Ablauf und Dokumentation |
| **26.01.2027, 23:59 Uhr** | **Abgabe** |

## 10. Hinweis zur Nutzung von KI

Wir nutzen KI-Werkzeuge als Unterstützung, beispielsweise für Erklärungen, Entwürfe und Code-Reviews.

Jede Änderung wird von uns verstanden und getestet. Alle Beteiligten können die implementierten Funktionen und technischen Entscheidungen erklären.
