<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude Code, Anthropic)
-->
<!-- KI-GENERIERT START (Claude Code, Anthropic) -->
# BPMN-Modelle: Team 1 – Verwaltung und Erstattung

Deployt von `team1/prozess/Team1ProzessDeployment.java`.

## Dokumenteingang

| Modell | Inhalt |
|---|---|
| `T1_Dokumenteingang` | Dokument erfassen, erkennen, zuordnen; Rechnung → `T1_RechnungErstattung`, sonst Abschluss mit Meldung |
| `T1_DokumentdatenErkennen` | Erkennung (External Task `dokumenterkennung`, derzeit Platzhalter `ErkennungStub`) + Prüfaufgabe |
| `T1_DokumentZuordnen` | Akte-Suche, Klärung, Dublettenprüfung |
| `T1_InformationAnfordern` | Unterlagen beim Kunden anfordern, warten (Nachricht/Frist), erinnern |
| `T1_KundenInformieren` | Platzhalter für Team 2 (simuliert, ohne REST) |
| `T1_AbschlussgrundKundentext.dmn` | Abschlussgrund → verständlicher Text für den Kunden |

Die Vorgangsmodelle (z. B. `T1_RechnungErstattung`) fehlen noch. Bis dahin endet eine zugeordnete Rechnung im Eingang mit einem Incident („Erstattungsprozess nicht verfügbar“).

## Service- und Sendeaufgaben rufen REST (E-008)

Jede Service- und Sendeaufgabe (außer im Team-2-Platzhalter) hat einen `http-connector`. Den JSON-Rumpf baut sie aus der Eingabe-Map `anfrage`
(`${JSON(anfrage).toString()}`), Felder der Antwort liest sie mit `${S(response).prop('…')}`.
Die Basisadresse ist `${team1Api.basisUrl}` (`pflege.team1.api-basis-url`).

| Aufgabe (Modell) | Aufruf |
|---|---|
| Eingang erfassen | `POST /api/v1/team1/eingaenge` |
| Kandidaten und Dubletten suchen (Zuordnen) | `POST …/eingaenge/{dokumentId}/zuordnung-suchen` |
| Dokument dem Vorgang hinzufügen | `PUT …/eingaenge/{dokumentId}/vorgang` |
| Nachweis ablegen | `PUT …/eingaenge/{dokumentId}/nachweis` |
| Wartende Anforderung fortsetzen | `POST …/vorgaenge/{vorgangId}/unterlagen` (API: `correlateWithResult`) |
| Zuordnung an alle Teams melden | `POST …/eingaenge/{dokumentId}/zuordnung-melden` → JMS-Topic `team1.dokumentenzuordnung` |
| Eingang an Klärungsstelle (Eingangsfrist) | `PUT …/eingaenge/{dokumentId}/uebergabe` |
| Endereignis „Rechnung zur Erstattung übergeben“ | `POST …/eingaenge/{dokumentId}/rechnung-uebergeben` (startet `T1_RechnungErstattung`) |
| Erkennungsdienst erreichbar? | `GET …/erkennung/verfuegbarkeit` |
| An Prüfstelle eskalieren | `POST …/aufgaben/eskalation` |
| Anforderung erzeugen / erfüllt / nicht beschaffbar | `POST …/anforderungen`, `PUT …/anforderungen/{id}/erfuellt`, `…/nicht-beschaffbar` |

## Nachrichten von außen (Camel, `team1/camel/Team1Routen`)

Queue `team1.eingang` (Ereignis als JSON), Fehler nach `team1.eingang.fehler`:

- `DOKUMENT_EINGEGANGEN` → startet `T1_Dokumenteingang`; mit `ersetztDokumentId` → `UnterlagenEingegangen`
  an die wartende Anforderung (Nachrichten-Zwischenereignis)
- `RECHNUNG_ODER_NACHWEIS_UEBERGEBEN` (Team 2/3) → startet `T1_Dokumenteingang`
- `UNTERLAGEN_NICHT_VORHANDEN` → `UnterlagenNichtVorhanden` an die wartende Anforderung

Zeitüberschreitungen (Fristen, Erinnerungen, Wartezeiten) sind Timer-Ereignisse der Engine, kein Esper.

Getestet in `app/src/test/java/…/Team1DokumenteingangTest.java`.

Ablauf als Sequenzdiagramm: [`docs/team1-dokumenteingang-ablauf.md`](../../../../../docs/team1-dokumenteingang-ablauf.md).
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
