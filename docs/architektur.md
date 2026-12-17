<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude Code, Anthropic)
  KI-GENERIERT START (Claude Code, Anthropic)
-->
# Architektur

## Überblick

Das Pflege-Backoffice MVP ist **eine** Quarkus-Anwendung (Modul `app`), die aus mehreren
Maven-Modulen zusammengesetzt wird („modularer Monolith“, Entscheidung E-002):

| Modul | Inhalt | Wer ändert? |
|---|---|---|
| `shared` | Gemeinsames Ereignis, JSON/XML-Formate, RFC-9457-Fehlerformat | Integrationskreis |
| `cep-esper` | Kapselung der Esper-Engine (GPL v2, siehe offene Punkte) | Integrationskreis |
| `team1-verwaltung` | Team 1: Verwaltung und Erstattung, Vorgangsakte | Team 1 |
| `team2-material` | Team 2: Materialversorgung, Freigaben, Benachrichtigungen | Team 2 |
| `team3-abwesenheit` | Team 3: Geplante Abwesenheit, externe Stellen, Fristen | Team 3 |
| `app` | Startbare Anwendung, `application.properties`, End-to-End-Tests | Integrationskreis |

Laufzeit-Bausteine: CIB seven (BPMN-Engine, eingebettet), Apache Camel (Integration),
ActiveMQ Classic (JMS-Broker, Docker), MySQL (Datenbank für Engine **und** Fachdaten, Docker),
Esper (Ereignisstromverarbeitung, eingebettet), Quarkus REST (JSON, OpenAPI).

Die Teams teilen sich eine Laufzeit. Grenzen zwischen den Teams sind trotzdem klar:
eigenes Modul, eigenes Java-Paket, eigene REST-Pfade `/api/v1/teamX/...`, eigene Queues
`teamX.*`, eigene Tabellen mit Präfix. Kommunikation zwischen Teams läuft synchron per REST: Die
BPMN-Modelle rufen die Schnittstellen der anderen Teams per `http-connector` auf (E-010, siehe
`api-konventionen.md`); JMS nutzt jedes Team nur intern. Bis Team 2 und 3 liefern, antworten Mocks
in `team2-material` und `team3-abwesenheit`. So kann ein Team später
bei Bedarf in eine eigene Quarkus-Anwendung herausgelöst werden.

## Zuordnung zu den Pflichtpunkten

| Nr. | Pflichtpunkt | Umsetzung |
|---|---|---|
| 1 | BPMN-Sendeaufgabe → JMS | Team-1-interne Sendeaufgaben → ActiveMQ-REST → Queue `team1_<Nachricht>` (E-008); Aufrufe an Team 2/3 per REST (E-010, E-011) |
| 2 | Camel: Queue lesen, inhaltsbasiert an ≥ 2 Ziele, JSON ↔ XML | `AusgangRouten` (Empfänger aus `T1_Nachrichtenrouting`), `ZustellungRouten` (Ereignis → XML) |
| 3 | Backend simulieren (Datei oder REST) → JMS | Route `team1-posteingang-datei` (XML-Datei → JSON → `team1.eingang`) in `EingangRouten` |
| 4 | Korrelation an Nachrichten-Zwischenereignis per Business Key | `EingangStart` (Business Key = dokumentId), `EingangKorrelation` |
| 5 | REST: Prozess starten, Status abfragen | `DokumentController` (`POST /api/v1/team1/dokumente`), `AkteController`, `VorgangController` |
| 6 | Persistenz in MySQL (Hibernate ORM mit Panache) | Entities in `team1/akte/model` |
| 7 | Esper: keine Antwort im Zeitfenster → zurück in den Prozess | offen: `cep-esper` (`EsperDienst`) ist vorhanden, wird aber derzeit von keinem Prozess genutzt |

## Datenbank

Eine MySQL-Datenbank `pflege_backoffice` (Entscheidung E-004):

- `ACT_*` – Tabellen der BPMN-Engine (legt CIB seven beim Start an)
- `akte_*` – gemeinsame Pflegehaushalts- und Vorgangsakte (gehört Team 1, gilt für alle; Vorschlag,
  siehe `geschaeftsmodell.md`)
- Vorschlag für die Teams: Tabellen-Präfixe `t1_`, `t2_`, `t3_`

## Technische Hinweise

- **BPMN-Ausdrücke unter Quarkus:** Methodenaufrufe in Ausdrücken funktionieren dank
  `app/.../engine/PflegeEngineKonfiguration` (eigener EL-Resolver, E-008). Service-Tasks rufen REST
  per `http-connector` auf; `delegateExpression="${bean}"` funktioniert weiterhin.
- **Dokumenteingang Team 1:** Oberflächen → REST (`202`) → Queue `team1.eingang` → Camel → Prozess;
  andere Systeme schicken direkt in die Queue, Team 2/3 rufen synchron `POST /api/v1/team1/dokumentuebergaben` auf
  (über Camel `direct:` an die Korrelation), späte Antworten auf Aufträge an `POST /api/v1/team1/antworten`
  (E-011). Ablauf: [team1-dokumenteingang-ablauf.md](team1-dokumenteingang-ablauf.md).
- **Ausgehende Nachrichten Team 1:** intern Sendeaufgabe → ActiveMQ-REST → Queue `team1_<Nachricht>` → Camel
  (Routing-Tabelle `T1_Nachrichtenrouting`) → `team1_<Nachricht>_<Empfänger>` (E-008). An Team 2/3
  synchron per `http-connector` an `${partnerApi.team2}`/`${partnerApi.team3}`; je Team eine
  eigene Serviceaufgabe (E-010), eine Sendeaufgabe nur, wenn danach auf die Antwort gewartet wird (E-011).
- **MySQL-Isolationsstufe:** die Engine verlangt `READ_COMMITTED` (in `application.properties` gesetzt).
- **Prozessmodelle deployen:** je Team eine Klasse wie `Team1ProzessDeployment`
  (beobachtet `CamundaEngineStartupEvent`).
- **Weboberfläche (Cockpit, Tasklist, Admin):** optionaler Container `cibseven-ui`
  (`docker compose --profile ui up -d`, <http://localhost:8090/camunda/app/>, Tomcat-Distribution), liest dieselbe Datenbank und führt
  selbst keine Jobs aus (Entscheidung E-007).
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
