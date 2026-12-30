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
- **Maven 3.9+** optional (`mvn -version`); der mitgelieferte Wrapper lädt Maven 3.9.11 automatisch.
- **Apache ActiveMQ Artemis** (lokaler Broker unter `tcp://localhost:61616`), wahlweise als lokale Installation oder über Docker Compose.

## 7. Bauen und Starten

Das Grundgerüst verwendet **Java 26**, **Spring Boot 4.2.0** und Maven als Multi-Modul-Build.
Die Geschäftslogik aus den weiteren Tickets ist noch nicht implementiert.

### Build

Im Repository-Verzeichnis:

```
mvn clean package
```

### Lokaler Message Broker

**Unter Windows ohne Docker:**

```
.\scripts\start-artemis.ps1
```

Das Skript lädt Artemis 2.57.0 beim ersten Aufruf herunter, prüft die SHA-512-Prüfsumme,
legt den Broker unter `.tools/broker` an und startet ihn im aktuellen Terminal.
Java und beim ersten Aufruf Internetzugriff sind erforderlich. Das Terminal offen lassen;
zum Beenden `Strg+C` drücken. Weitere Aufrufe verwenden dieselbe Installation und dieselben Daten.
`.tools/broker` enthält den persistenten Broker-Zustand und darf für einen Neustart nicht gelöscht werden.

**Alternativ mit installiertem und laufendem Docker sowie Docker Compose:**

```
docker compose up -d artemis
docker compose logs -f artemis
```

Artemis ist unter `tcp://localhost:61616` erreichbar, die Webkonsole unter
<http://localhost:8161/console>. Lokale Zugangsdaten: `efridge` / `efridge`.
Das benannte Volume `artemis-data` erhält die Broker-Daten bei Neustarts.
Stoppen mit `docker compose down`; kein `-v` verwenden, wenn Daten erhalten bleiben sollen.

Für eine manuelle Installation: Eine [Apache-Artemis-Binärdistribution](https://artemis.apache.org/components/artemis/download/)
entpacken und mit deren `bin/artemis` einen Broker anlegen (unter Windows `artemis.cmd`):

```
& C:\tools\apache-artemis\bin\artemis.cmd create .tools\broker --user efridge --password efridge --require-login
& .\.tools\broker\bin\artemis.cmd run
```

Den Beispielpfad an die lokale Installation anpassen. Unter Linux/macOS dieselben
`create`- und `run`-Befehle mit `bin/artemis` ausführen. Die Standardkonfiguration
verwendet Port 61616, persistente Journale und automatisch angelegte Queues.
Docker und die manuelle Variante sind Alternativen; nur einen Broker starten.

### Prozesse starten

Nach `mvn clean package` die folgenden Prozesse starten. **Für jeden Prozess ein
eigenes Terminal öffnen und dort ins Repository-Verzeichnis wechseln.** Die
Server laufen dauerhaft; im selben Terminal würden weitere Startbefehle erst
nach dem Beenden des laufenden Prozesses ausgeführt. Laufende Prozesse mit `Strg+C` beenden.

**Alle Komponenten unter Windows in eigenen Fenstern starten:**

Nach dem Build genügt im Repository-Verzeichnis:

```
.\scripts\start-all.ps1
```

Das Skript öffnet für Artemis, HQ London, beide Werke, beide Lieferanten, beide
Support-Center und die CLI jeweils ein eigenes sichtbares PowerShell-Fenster.
Die Fenstertitel zeigen die jeweilige Komponente. Alle Prozesse laufen unabhängig;
zum Beenden im jeweiligen Fenster `Strg+C` drücken. Das ursprüngliche Terminal kann
weiterverwendet werden. Auch nach dem Beenden eines Prozesses bleibt sein Fenster
offen, damit die Ausgabe sichtbar bleibt (die CLI beendet sich aktuell nach ihrer Startmeldung).
`common` wird als Bibliothek eingebunden und benötigt kein eigenes Fenster.

Ist der Standardport einer Komponente schon belegt, überspringt das Skript deren Start
mit einem Hinweis. Fehlende JAR-Dateien werden vor dem Öffnen der Fenster gemeldet;
in diesem Fall zuerst `mvn clean package` ausführen. Die Standardports stehen unten.
Die Dienste benötigen nach dem Öffnen ihrer Fenster noch einige Sekunden zum Starten.

**Alternativ jeden Prozess einzeln starten:**

**Terminal 1 – Artemis-Broker (Windows ohne Docker):**

```
.\scripts\start-artemis.ps1
```

Falls der Broker bereits läuft, diesen Schritt überspringen.

**Terminal 2 – HQ London:**

```
java -jar hq/target/hq-0.1.0-SNAPSHOT.jar
```

**Terminal 3 – Werk USA:**

```
java -jar factory/target/factory-0.1.0-SNAPSHOT.jar --spring.profiles.active=usa
```

**Terminal 4 – Werk China:**

```
java -jar factory/target/factory-0.1.0-SNAPSHOT.jar --spring.profiles.active=china
```

**Terminal 5 – Lieferant electroStuff:**

```
java -jar supplier/target/supplier-0.1.0-SNAPSHOT.jar --spring.profiles.active=electrostuff
```

**Terminal 6 – Lieferant CoolMechanics:**

```
java -jar supplier/target/supplier-0.1.0-SNAPSHOT.jar --spring.profiles.active=coolmechanics
```

**Terminal 7 – Support-Center Pune:**

```
java -jar support-center/target/support-center-0.1.0-SNAPSHOT.jar --spring.profiles.active=pune
```

**Terminal 8 – Support-Center Mexiko-Stadt:**

```
java -jar support-center/target/support-center-0.1.0-SNAPSHOT.jar --spring.profiles.active=mexico
```

**Terminal 9 – CLI:**

```
java -jar cli/target/cli-0.1.0-SNAPSHOT.jar
```

| Prozess | Profil | HTTP-Port | Datenbankdatei unter `data/` |
|---|---|---:|---|
| HQ London | Standard | 8080 | `efridge-hq-london.mv.db` |
| Werk USA | `usa` (Standard) | 8081 | `efridge-factory-usa.mv.db` |
| Werk China | `china` | 8082 | `efridge-factory-china.mv.db` |
| electroStuff | `electrostuff` (Standard) | 8091 | `efridge-supplier-electrostuff.mv.db` |
| CoolMechanics | `coolmechanics` | 8092 | `efridge-supplier-coolmechanics.mv.db` |
| Support Pune | `pune` (Standard) | 8101 | `efridge-support-center-pune.mv.db` |
| Support Mexiko-Stadt | `mexico` | 8102 | `efridge-support-center-mexico.mv.db` |

Alle HTTP-Prozesse bieten `GET /actuator/health` an, z. B. <http://localhost:8080/actuator/health>.
Bei HQ und Werk prüft dieser Endpunkt auch die Broker-Verbindung.
Die CLI gibt derzeit eine Startmeldung aus und beendet sich. `common` ist eine normale
Bibliothek mit zusätzlichem Diagnose-Einstiegspunkt:
`java -jar common/target/common-0.1.0-SNAPSHOT.jar`.

Konfigurierbar über Umgebungsvariablen: `PORT`, `INSTANCE_ID`, `DATA_DIR`, `DB_PASSWORD`,
`ARTEMIS_URL`, `ARTEMIS_USER`, `ARTEMIS_PASSWORD` sowie `HQ_URL` für die CLI.
Jede zusätzliche Instanz benötigt eine eigene Instanz-ID und einen freien Port.
`DATA_DIR` ist standardmäßig `./data`; ein absoluter Pfad hält die Daten unabhängig vom Arbeitsverzeichnis.
Dateibasierte H2-Datenbanken dürfen jeweils nur von einem Prozess geöffnet werden.

Weitere Hinweise zum Aufbau: [docs/architektur.md](docs/architektur.md).

### Datenbank öffnen

Im terminal:
````
java -cp "$HOME\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar" org.h2.tools.Console
````

Die H2-Konsole wird im Browser automatisch geöffnet

Field| Value
-- | --
Driver Class | org.h2.Driver
JDBC URL | jdbc:h2:file:./data/efridge-hq-london;IFEXISTS=TRUE
User Name | sa
Password | leave it empty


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
<img width="1058" height="677" alt="WhatsApp Image 2026-12-06 at 23 44 49" src="https://github.com/user-attachments/assets/cff207f4-e0fc-452a-a8b8-707acca90048" />

