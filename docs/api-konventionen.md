<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude Code, Anthropic)
  KI-GENERIERT START (Claude Code, Anthropic)
-->
# API-Konventionen – VORSCHLAG für den Integrationskreis

> **Status: Vorschlag.** Dieses Dokument beschreibt technische Konventionen, die im Starter-Repository
> bereits umgesetzt sind. Es legt **kein** fachliches Datenmodell fest – das gemeinsame Geschäftsmodell
> (Pflegehaushalt, Vorgang, Dokument, …) erarbeitet der Integrationskreis. Änderungen bitte per Pull
> Request und Eintrag in `entscheidungsprotokoll.md`.

## 1. Nur REST, JSON als Standard

- Keine SOAP-Schnittstellen.
- Quarkus REST mit Jackson (`quarkus-rest`, `quarkus-rest-jackson`).
- Anfrage- und Antwortformat: `application/json`; Fehler: `application/problem+json`.
- Zeitangaben: ISO 8601 in UTC, z. B. `2026-11-16T10:15:30Z`.
- Feldnamen: deutsch, `camelCase`, ohne Umlaute (`vorgangskennung`, `pflegehaushaltskennung`).

## 2. Versionierte Pfade

```
/api/v1/<bereich>/<ressource>[/<kennung>]
```

| Bereich | Team | Beispiel |
|---|---|---|
| `team1` (Vorschlag: `verwaltung`) | Team 1 | `/api/v1/verwaltung/...` |
| `team2` (Vorschlag: `material`) | Team 2 | `/api/v1/material/...` |
| `team3` (Vorschlag: `abwesenheit`) | Team 3 | `/api/v1/abwesenheit/...` |

- Ressourcen im Plural (`vorgaenge`), Aktionen als Unterressource (`.../schliessen`).
- `POST` legt an → `201 Created` + `Location`-Header; asynchron angenommen → `202 Accepted`.
- Inkompatible Änderungen → neue Version `/api/v2/...`, alte Version bleibt bis zur Abstimmung.

## 3. Gemeinsames Nachrichtenformat

JMS-Nachrichten innerhalb eines Teams verwenden den Ereignisrahmen `Ereignis<T>` aus `shared` (IP 6.5);
Felder und Regeln stehen in `geschaeftsmodell.md`, Abschnitt 7. REST-Aufrufe zwischen den Teams
(Abschnitt 5a, nach den JMS-Konventionen) sind in beiden Richtungen flache JSON-Objekte ohne Rahmen:
Aufträge und Meldungen aus den BPMN-Modellen mit den Fachfeldern aus dem Modell, Übergaben an Team 1 als
`DokumentUebergabe`.
JSON und XML (z. B. für Dateischnittstellen) erzeugen `NachrichtenFormate.ereignisJson()` und
`NachrichtenFormate.ereignisXml()`.

## 4. Einheitliches Fehlerformat (RFC 9457)

Alle Fehler aller Schnittstellen werden zentral in `shared` (`ProblemDetailsMapper`) erzeugt.
Teams werfen einfach eine Exception, am besten `FachlicherFehler`:

```java
throw FachlicherFehler.nichtGefunden("Vorgang " + vk + " existiert nicht.");
throw FachlicherFehler.konflikt("Vorgang " + vk + " existiert bereits.");
throw new FachlicherFehler(422, "freigabe-fehlt", "Freigabe fehlt", "…");
```

Antwort (`Content-Type: application/problem+json`):

```json
{
  "type": "urn:pflege-backoffice:problem:nicht-gefunden",
  "title": "Ressource nicht gefunden",
  "status": 404,
  "detail": "Vorgang V-1 existiert nicht.",
  "instance": "/api/v1/team1/vorgaenge/V-1",
  "fehlerId": "71fe6b6b-89ea-4656-a1da-7cad4d23196f",
  "zeitstempel": "2026-11-16T11:23:53Z"
}
```

- `type`, `title`, `status`, `detail`, `instance`: wie in RFC 9457 definiert.
- `fehlerId`: steht **auch im Server-Log** → jeder Fehler ist nachvollziehbar (Anforderung Projekthandbuch).
- `verletzungen`: bei Validierungsfehlern (`400`) die Liste `[{ "feld": …, "meldung": … }]`.
- Unerwartete Fehler (`500`) geben keine technischen Details preis, nur die `fehlerId`.

## 5. JMS-Konventionen (innerhalb eines Teams)

- Queue-Namen: `<bereich>.<nachricht>`, z. B. `material.bestellung`, `team1.eingang`.
- Ausgehende Nachrichten aus Prozessen: eine Queue je Empfänger, `<Sender>_<Nachricht>_<Empfänger>`
  (Vorlesung 07), z. B. `team1_DokumentenzuordnungGemeldet_akte`. Welche Empfänger eine Nachricht
  bekommt, steht in einer Routing-Tabelle (DMN), nicht im Code (Beispiel: `T1_Nachrichtenrouting`).
- Fehler-Queue je Eingangs-Queue: `<queue>.fehler`.
- Systeme schicken Ereignisse direkt in die Queue (andere Teams nicht, siehe 5a). Oberflächen (z. B. Kundenportal), die kein
  JMS sprechen, rufen einen REST-Endpunkt auf: Er prüft das Ereignis, legt es in dieselbe Queue und
  antwortet `202 Accepted`. Korreliert wird nur in Camel (Beispiel: `team1.eingang`,
  `POST /api/v1/team1/dokumente`).
- Inhalt: Ereignis (siehe `geschaeftsmodell.md`, Abschnitt 7) als JSON-Text (`TextMessage`).
- Korrelation mit Prozessen über den Business Key (`vorgangskennung` bzw. `dokumentId` beim
  Dokumenteingang) oder eine eindeutige Prozessvariable, immer mit `correlateWithResult()` (E-008):
  Passt kein oder mehr als ein Prozess, geht die Nachricht in die Fehler-Queue.

## 5a. Aufrufe zwischen Teams (E-010)

- Aufträge und Meldungen gehen **synchron per REST** an das andere Team. Ein BPMN-Modell ruft die
  Schnittstelle per `http-connector` auf; die HTTP-Antwort bestätigt den Auftrag und steht sofort im Modell
  (`${S(response).prop('…')}`). Fristen, Erinnerungen und Nachfassen erledigt das aufgerufene Team selbst.
- **Späte Antworten** (Antwort der Gegenstelle, Kundenentscheidung) schickt das aufgerufene Team später als
  Ereignis mit Rahmen per REST an den Auftraggeber (bei Team 1: `POST /api/v1/team1/antworten`), mit der
  `korrelationsId` aus dem Auftrag (E-011). Der Auftraggeber korreliert synchron über die `korrelationsId`
  und antwortet `200`, `400` oder `409` (kein wartender Prozess).
- Ein Aufruf ohne fachliche Antwort ist im Modell eine Serviceaufgabe; eine Sendeaufgabe nur, wenn danach
  auf die späte Antwort gewartet wird (Folie 07, Fall 1 und 3).
- Basisadresse je Team in der Konfiguration (`pflege.team2.api-basis-url`, `pflege.team3.api-basis-url`),
  in den Modellen über die Bean `partnerApi`.
- Ein Team, das Team 1 eine Rechnung oder einen Nachweis übergibt, ruft `POST /api/v1/team1/dokumentuebergaben`
  mit einer `DokumentUebergabe` auf: `200` = angenommen, `400` = ungültig, `409` = Eingang für das Dokument
  läuft schon oder ist abgeschlossen.
- Solange ein Team seine Schnittstelle nicht liefert, steht in seinem Modul ein Mock unter denselben
  Pfaden (`team2/mock/Team2Mock`, `team3/mock/Team3Mock`). Was bei einem Mock ankam, zeigt
  `GET /api/v1/team2/mock/aufrufe` bzw. `…/team3/mock/aufrufe` (Testanleitung:
  [testanleitung-team-rest.md](testanleitung-team-rest.md)).

## 6. Dokumentation

- Jede Ressource bekommt `@Tag`, `@Operation` und `@APIResponse` (auch für Fehlerfälle).
- Swagger UI im Entwicklungsmodus: <http://localhost:8080/q/swagger-ui>, OpenAPI: `/q/openapi`.
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
