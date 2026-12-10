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
| `T1_DokumentdatenErkennen` | Erkennung asynchron über Queue und Camel (E-T1-020, KI-Dienst `KiErkennung` mit Ollama) + Prüfaufgabe |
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
| Erkennung beauftragen (Sendeaufgabe) | direkt in die JMS-Queue `team1.erkennungsauftrag`: `POST ${team1Broker.url}/team1.erkennungsauftrag?type=queue` (REST-Schnittstelle von ActiveMQ, Folie 09 S. 19–21) |
| An Prüfstelle eskalieren | `POST …/aufgaben/eskalation` |
| Anforderung erzeugen / erfüllt / nicht beschaffbar | `POST …/anforderungen`, `PUT …/anforderungen/{id}/erfuellt`, `…/nicht-beschaffbar` |

## Nachrichten von außen (Camel, `team1/camel/Team1Routen`)

Queue `team1.eingang` (Ereignis als JSON), Fehler nach `team1.eingang.fehler`. Andere Systeme und
Teams schicken direkt in die Queue. Oberflächen (Kundenportal, Posteingang) rufen REST auf; die
Endpunkte prüfen das Ereignis, legen es in dieselbe Queue und antworten `202 Accepted`:
`POST /api/v1/team1/dokumente` (`DOKUMENT_EINGEGANGEN`) und `POST /api/v1/team1/unterlagen-nicht-vorhanden`
(`UNTERLAGEN_NICHT_VORHANDEN`).

- `DOKUMENT_EINGEGANGEN` → startet `T1_Dokumenteingang`. Wartet der Eingang derselben Dokumentnummer
  auf eine neue Kopie, ist das Dokument diese Kopie → `UnterlagenEingegangen` an die wartende
  Anforderung (Nachrichten-Zwischenereignis, E-T1-018)
- `RECHNUNG_ODER_NACHWEIS_UEBERGEBEN` (Team 2/3) → ebenso
- `UNTERLAGEN_NICHT_VORHANDEN` → `UnterlagenNichtVorhanden` an die wartende Anforderung
  (über `dokumentId` oder `bezugVorgangId`)

<!-- KI-GENERIERT START (Claude Code, Anthropic) – @Jackson085: Erkennung über Queue und Camel (E-T1-020) -->
## Dokumenterkennung (Camel, `team1/erkennung/ErkennungRouten`)

Fachprozess und Integration sind getrennt (Folie 07, Fall 3; KI Option 1):

1. Sendeaufgabe „Erkennung beauftragen“ legt `{"dokumentId": …}` selbst in die Queue `team1.erkennungsauftrag`
   (Folie 09, S. 19–21): `http-connector` an die REST-Schnittstelle von ActiveMQ, Zugang `pflege.team1.broker.*`
2. Route `team1-erkennung-auftrag`: Auftrag → KI-Dienst `KiErkennung` → Queue `team1.erkennungsergebnis`.
   Der KI-Dienst liest `<dokumentId>.pdf` aus `pflege.team1.erkennung.dokumente` (Testdaten: `beispieldaten/dokumente/`),
   wandelt bis zu 3 Seiten in Bilder um und fragt das Modell `pflege.team1.erkennung.modell` in Ollama
   (Standard `qwen2.5vl:7b`). In Tests ersetzt `KiErkennungMock` (`app/src/test`) den Dienst mit festen Testdaten.
   Ollama nicht erreichbar oder 5xx → bis zu 2 Wiederholungen im Abstand von 5 s (`@Retry`), Timeout → keine.
   Danach liefert ein **Circuit Breaker** sofort `NICHT_VERFUEGBAR` (leeres Ergebnis, Erfassung von Hand);
   nach 2 Fehlern in 4 Aufrufen wird Ollama 60 s gar nicht gefragt. Auftrag ohne `dokumentId` / kein JSON →
   nur geloggt und verworfen (keine Fehler-Queue), der Prozess läuft in die Zeitüberschreitung. Unlesbares Dokument → `NICHT_MASCHINENLESBAR`.
   `pflege.team1.erkennung.aktiv=false` → immer sofort `NICHT_VERFUEGBAR`.
3. Route `team1-erkennung-ergebnis`: Ergebnis → Nachricht `ErkennungAbgeschlossen` über `dokumentId` an das
   Zwischenereignis „Erkennungsergebnis erhalten“ (`correlateWithResult`). Wartet der Prozess noch nicht, wiederholt
   Camel bis zu 10-mal im Abstand von 1 s, danach wird es geloggt und verworfen.
   Ungültige Ergebnisse werden ohne Wiederholung verworfen. Bewusst keine Fehler-Queue (abweichend von
   `docs/api-konventionen.md` §5).

Ergebnis von Hand schicken (z. B. ActiveMQ-Konsole http://localhost:8161/admin, Queue `team1.erkennungsergebnis`):

```json
{"dokumentId": "DK-0001", "erkennungStatus": "NICHT_VERFUEGBAR"}
```

Antwortet niemand, greift im Modell der Timer `erkennungTimeout` (PT5M).

Ollama unter Windows, Anwendung in WSL: Ollama lauscht nur auf `127.0.0.1`. Unter Windows `OLLAMA_HOST=0.0.0.0`
setzen (Ollama neu starten) und in `.env` `OLLAMA_URL=http://<Windows-IP>:11434`; läuft die Anwendung unter
Windows, reicht `http://localhost:11434`.
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->

Zeitüberschreitungen (Fristen, Erinnerungen, Wartezeiten) sind Timer-Ereignisse der Engine, kein Esper.

Getestet in `app/src/test/java/…/Team1DokumenteingangTest.java`.

Ablauf als Sequenzdiagramm: [`docs/team1-dokumenteingang-ablauf.md`](../../../../../docs/team1-dokumenteingang-ablauf.md).
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
