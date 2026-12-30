# Projektaufbau

Das Setup bildet die Komponenten aus der README als Maven-Module ab. Es enthält
noch keine Auftrags-, Produktions- oder Ticketlogik.

| Modul | Aufgabe im Grundgerüst |
|---|---|
| `common` | Gemeinsame Bibliothek; Platz für spätere Nachrichten und Referenzdaten |
| `hq` | Spring-Boot-HTTP-Prozess mit JDBC/H2 und Artemis-JMS |
| `factory` | Derselbe HTTP-/JMS-Prozess für die Profile `usa` und `china` |
| `supplier` | HTTP-Prozess mit JDBC/H2 für zwei Lieferanten |
| `support-center` | HTTP-Prozess mit eigener H2-Datenbank je Standort |
| `cli` | Nicht-webbasierter Spring-Boot-Einstiegspunkt für spätere CLI-Befehle |

Die Module verwenden Java 26 und Spring Boot 4.2.0. Nur die Anwendungen werden
als ausführbare Spring-Boot-JARs gepackt; `common` bleibt als reguläre Bibliothek
in allen Anwendungen nutzbar und besitzt zusätzlich eine Diagnose-main-Methode.

## Konfiguration und Persistenz

Alle Dienste verwenden einen eigenen Hikari/JDBC-Datenzugriff auf eine dateibasierte
H2-Datenbank. Ihr Name setzt sich aus Anwendung und Instanz-ID zusammen. Das
Öffnen der Datenbank über den Health-Endpunkt legt sie bei Bedarf an. Es gibt noch
keine Tabellen oder automatische Schema-Erstellung; diese folgen mit den Fachmodellen.
Die Standardwerte für Ports und Instanzen stehen in der README.

HQ und Werke verwenden einen externen Artemis-Broker auf Port 61616. JMS arbeitet
im Queue-Modus und JmsTemplate sendet Nachrichten standardmäßig persistent.
Das Compose-Volume erhält Broker-Konfiguration und Journal. Konkrete Queues,
Nachrichtenformate, Listener, Quittungen und Wiederholungen folgen in eigenen Tickets.
Persistente Zustellung allein gewährleistet keine Genau-einmal-Produktion; dafür
sind zusätzlich Outbox und Duplikaterkennung erforderlich.

Die Lieferantenkommunikation wird später über REST implementiert. Die HTTP-Server
und der Health-Endpunkt sind bereits vorhanden; fachliche REST-Endpunkte fehlen noch.

## Prüfung

`.\mvnw.cmd clean package` (Windows) bzw. `sh ./mvnw clean package` (Linux/macOS)
baut alle sechs Module. Smoke-Tests starten die vier HTTP-Anwendungen auf zufälligen
Ports, prüfen den JDBC-Zugriff und rufen den Health-Endpunkt über HTTP auf.
Sie verwenden H2 im Speicher und deaktivieren nur den JMS-Healthcheck, damit der
Build ohne lokalen Broker funktioniert. Zusätzlich wird der CLI-Kontext gestartet.
Broker-Persistenz, Geschäftslogik und Ausfallszenarien benötigen spätere Integrationstests.

## Quellen

- [Spring Boot: Systemvoraussetzungen](https://docs.spring.io/spring-boot/system-requirements.html)
- [Apache Artemis: Docker](https://artemis.apache.org/components/artemis/documentation/latest/docker.html)
