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
| `T1_RechnungErstattung` | Vorgang zur Rechnung: eröffnen, Phasen bearbeiten, schließen |
| `T1_NachweisePruefen` | Ziel und Gegenstelle festlegen, Nachweisbedarf (DMN), Nachweis in der Akte prüfen, fehlenden anfordern |
| `T1_EinreichungFreigeben` | Einreichung vorbereiten, Kundenentscheidung (ruft `T1_Kundenentscheidung` auf), Änderungswunsch umsetzen |
| `T1_Kundenentscheidung` | Entscheidung bei Team 2 anfordern (REST), auf `FREIGABE_ERTEILT_ODER_VERWEIGERT` (REST-Rückruf) oder die Freigabefrist warten, Freigabe festhalten. Pool „Team 2“: heute simuliert durch `Team2Mock` |
| `T1_Einreichen` | Einreichung über Team 3 übermitteln (REST), protokollieren, auf `ANTWORT_EINGEGANGEN` (REST-Rückruf) oder die Antwortwartezeit warten, Antwort auswerten: Ergebnis, Rückfrage (Unterlagen beschaffen) oder Klärung durch die Prüfstelle |
| `T1_ErgebnisAbgleichen` | Ergebnis festhalten, abgleichen (DMN), Abweichung erklären |
| `T1_Nachweisbedarf.dmn` | Leistungsart → Nachweis nötig, Bezeichnung, Zweck (Projektannahmen) |
| `T1_ErgebnisAbgleich.dmn` | Erwartetes und tatsächliches Ergebnis → Abgleichstatus |
| `T1_VorgangSchliessen` | Vorgang in der Akte schließen, ggf. Klärungsfall, Kunde und alle Teams informieren |
| `T1_AbschlussgrundKundentext.dmn` | Abschlussgrund → verständlicher Text für den Kunden |
| `T1_Nachrichtenrouting.dmn` | Routing-Tabelle: Nachricht → Team-1-interne Empfänger-Queues (Vorlesung 07) |

Zustand, nächste Aktion und Frist für die Vorgangsübersicht setzt die Akte in den REST-Services
(kein Listener schreibt sie als Prozessvariable).

## Integration aus den Modellen (E-008, Vorlesung 07)

Die Modelle unterscheiden die Integrationsfälle aus Vorlesung 07. Übergänge in die Integration sind
orange eingefärbt.

**Serviceaufgaben (Fall 1)** rufen die eigene Team-1-API per `http-connector`: den Akte-Service
(`team1/akte/controller/AkteController`), das Fortsetzen einer wartenden Anforderung
(`team1/eingang/controller/EingangController`) und die Eskalation (`team1/prozess/controller/AufgabenController`). Den JSON-Rumpf bauen sie
aus der Eingabe-Map `anfrage` (`${JSON(anfrage).toString()}`), die Antwort lesen sie mit
`${S(response).prop('…')}`. Basisadresse: `${team1Api.basisUrl}` (`pflege.team1.api-basis-url`).
Jeder Aufruf setzt `request-config` → `throw-http-error`: Ein Fehlerstatus lässt den Job scheitern,
die Engine wiederholt ihn (`failedJobRetryTimeCycle`) und legt danach einen Vorfall an.

| Aufgabe (Modell) | Aufruf |
|---|---|
| Eingang erfassen | `POST /api/v1/team1/akte/dokumente` |
| Kandidaten und Dubletten suchen (Zuordnen) | `POST …/akte/dokumente/{dokumentId}/zuordnung-suchen` |
| Dokument dem Vorgang hinzufügen | `PUT …/akte/dokumente/{dokumentId}/vorgang` |
| Nachweis ablegen | `PUT …/akte/dokumente/{dokumentId}/nachweis` |
| Geschlossenen Vorgang zum Nachweis suchen | `POST …/akte/dokumente/{dokumentId}/geschlossener-vorgang` |
| Wartende Anforderung fortsetzen (Sendeaufgabe mit Antwort `fortgesetzt`) | `POST …/eingang/vorgaenge/{vorgangId}/fortsetzen` |
| Hinweis im Vorgang setzen | `PUT …/akte/vorgaenge/{vorgangId}/hinweis` |
| Eingang an Klärungsstelle (Eingangsfrist) | `PUT …/akte/dokumente/{dokumentId}/uebergabe` |
| An Prüfstelle eskalieren (Zuordnen) | `POST …/aufgaben/eskalation` |
| Eröffnung an Team 2 / Team 3 senden (Erstattung), synchron; Team 2/3 gelten als interne Dienste (Vorgabe Prof., Folie 07 Fall 1) | `POST ${partnerApi.team2}/vorgaenge/eroeffnet` bzw. `${partnerApi.team3}/…` (bis die Teams liefern: Platzhalter in `team2-material` / `team3-abwesenheit`) |
| Vorgang eröffnen (Erstattung) | `POST …/vorgaenge` |
| Vorgang in der Akte schließen (Schließen) | `PUT …/vorgaenge/{vorgangId}/schliessen` |
| Klärungsfall an Klärungsstelle übergeben (Schließen) | `PUT …/vorgaenge/{vorgangId}/klaerungsfall` |
| Nachweis in der Akte prüfen (Nachweise) | `POST …/vorgaenge/{vorgangId}/nachweis-pruefen` |
| Einreichung vorbereiten (Freigeben) | `POST …/vorgaenge/{vorgangId}/einreichungen` |
| Freigabe festhalten (Kundenentscheidung) | `PUT …/vorgaenge/{vorgangId}/einreichung/freigabe` |
| Übermittlung protokollieren (Einreichung übermitteln) | `PUT …/vorgaenge/{vorgangId}/einreichung/versand` |
| Versandstand für die Rücknahme abfragen (Erstattung, Kunde bricht ab) | `GET …/vorgaenge/{vorgangId}/einreichung/versand` |
| Rückmeldung festhalten (Einreichen) | `POST …/vorgaenge/{vorgangId}/rueckmeldungen` |
| Abgleich festhalten (Ergebnis abgleichen) | `PUT …/vorgaenge/{vorgangId}/ergebnisabgleich` |
| Anforderung erzeugen (liefert auch die endgültige Frist) / erfüllt / nicht beschaffbar | `POST …/akte/anforderungen`, `PUT …/akte/anforderungen/{id}/erfuellt`, `…/nicht-beschaffbar` |

**Sendeaufgaben und das Nachrichten-Endereignis innerhalb von Team 1 (Fall 2, keine Rückantwort)** legen
ihre Nachricht direkt in eine JMS-Queue: `POST ${team1Broker.url}/team1_<Nachricht>?type=queue`, die
REST-Schnittstelle von ActiveMQ (`pflege.team1.broker.*`). Dahinter liegt kein Team-1-Code.

| Element (Modell) | Queue |
|---|---|
| Dokumentenzuordnung in der Akte melden (Eingang, 2×) | `team1_DokumentenzuordnungGemeldet` |
| Endereignis „Rechnung zur Erstattung übergeben“ | `team1_NeueRechnungZugeordnet` |
| Indexierung des Dokuments beauftragen (Erkennen) | `team1.erkennungsauftrag` (Fall 3, Antwort über `team1.erkennungsergebnis`, siehe unten) |

Camel (`team1/camel/AusgangRouten`) liest diese Queues, fragt die Routing-Tabelle
`T1_Nachrichtenrouting` nach den Empfängern und schreibt in je eine Queue
`team1_<Nachricht>_<Empfänger>` (Recipient List). Team-1-Empfänger (`team1/eingang/camel/ZustellungRouten`):

- `…_akte`: hält das Ergebnis des Eingangs am Dokument und im Ereignisprotokoll fest (Datenbank).
  Inhaltsbasiert: Ist das Dokument an die Klärungsstelle übergeben (`eingangErgebnis = UEBERGEBEN`),
  geht es zusätzlich als XML-Datei nach `pflege.team1.klaerungsstelle.verzeichnis`.
- `team1_NeueRechnungZugeordnet_team1`: vermerkt die Rechnung in der Akte und startet `T1_RechnungErstattung`.

## Aufrufe an Team 2 und Team 3 (synchron per REST, E-010; späte Antworten über die Queue, E-011)

Mit Team 2 und 3 spricht Team 1 nicht über Queues: Die Modelle rufen deren REST-Schnittstellen per
`http-connector` auf, Basisadressen `${partnerApi.team2}` und `${partnerApi.team3}`
(`pflege.team2.api-basis-url`, `pflege.team3.api-basis-url`). Ein Fehlerstatus lässt den Job scheitern
(`throw-http-error`), die Engine wiederholt ihn und legt danach einen Vorfall an. Rümpfe sind die flachen
Fachnachrichten aus den Modellen (kein Ereignisrahmen). Ohne fachliche Antwort ist der Aufruf eine
Serviceaufgabe (Folie 07, Fall 1); eine Sendeaufgabe nur, wenn das Modell danach an einem ereignisbasierten
Gateway auf die späte Antwort wartet (Fall 3, E-011).

| Element (Modell) | Aufruf | Antwort im Modell |
|---|---|---|
| Kunden informieren / erinnern (Eingang 2×, Anfordern 2×, Schließen; Serviceaufgaben) | `POST ${partnerApi.team2}/benachrichtigungen` | – |
| Kundenentscheidung anfordern (Kundenentscheidung, Sendeaufgabe) | `POST ${partnerApi.team2}/kundenentscheidungen` | nur Bestätigung; später `FREIGABE_ERTEILT_ODER_VERWEIGERT` per `POST /api/v1/team1/antworten` (`freigabe`, `kommentar`), sonst nach `freigabeFrist` `KEINE_ENTSCHEIDUNG` |
| Einreichung an Team 3 übermitteln (Einreichen, Sendeaufgabe); Frist und Nachfassen übernimmt Team 3 | `POST ${partnerApi.team3}/kommunikationsauftraege` (`auftrag` = `einreichung`) | nur Bestätigung; später `ANTWORT_EINGEGANGEN` per `POST /api/v1/team1/antworten` (`antwortTyp` (fehlt → `UNBEKANNT`), `text` → `rueckfrageText`, `nachfassAnzahl`), sonst nach `antwortWartezeit` `KEINE_ANTWORT` |
| Rücknahme an Team 3 (Erstattung, Serviceaufgabe) | `POST ${partnerApi.team3}/kommunikationsauftraege` (`auftrag` = `ruecknahme`) | – |
| Dokumentenzuordnung an Team 2 / Team 3 melden (Eingang, 2× je zwei Serviceaufgaben) | `POST ${partnerApi.team2}/meldungen` bzw. `${partnerApi.team3}/meldungen`, `ereignistyp` = `DOKUMENTENZUORDNUNG_GEMELDET` | – |
| Abschlussinformation an Team 2 / Team 3 senden (Schließen, zwei Serviceaufgaben) | `POST ${partnerApi.team2}/meldungen` bzw. `${partnerApi.team3}/meldungen`, `ereignistyp` = `VORGANG_GESCHLOSSEN` | – |

Jede Meldung an Team 2 und 3 ist eine eigene Serviceaufgabe je Team (erst Team 2, dann Team 3), wie
„Eröffnung an Team 2 / Team 3 senden“: Im Diagramm steht, wer was bekommt.

**Kundenkommunikation im Diagramm:** Team 1 schickt dem Kunden nichts direkt, alles geht über Team 2. Die
Modelle zeichnen das in allen Diagrammen gleich, mit zwei Mustern:

- *Kunden informieren* (Serviceaufgabe, keine Antwort): Aufgabe → Pool „Team 2“ („Mitteilung an Kunden: …“),
  dann Pool „Team 2“ → Pool „Kunde“ („Mitteilung“).
- *Kundenentscheidung einholen* (Sendeaufgabe, wartet auf den Rückruf): Aufgabe → „Team 2“
  („Kundenentscheidung angefordert“), „Team 2“ ↔ „Kunde“ („Freigabe-Anfrage“, „Entscheidung“), „Team 2“ →
  Zwischenereignis („Freigabe erteilt oder verweigert“), siehe `T1_Kundenentscheidung`.

Aufrufaktivitäten zeichnen dieselben Pfeile wie der aufgerufene Teilprozess. Was vom Kunden kommt (Upload,
Unterlagen, „nicht vorhanden“, Abbruch), geht dagegen direkt an Team 1 (Dokumenteingang bzw.
`/api/v1/team1/…`) und wird vom Pool „Kunde“ aus gezeichnet.

**Mocks:** Solange Team 2 und 3 ihre Schnittstellen nicht liefern, antworten
`team2-material/…/team2/mock/Team2Mock` und `team3-abwesenheit/…/team3/mock/Team3Mock` unter denselben Pfaden
(`/api/v1/team2/…`, `/api/v1/team3/…`, Swagger UI). Sie merken sich jeden Aufruf (für Tests). Antworten:
Kundenentscheidung `pflege.team2.mock.freigabe` (Standard `FREIGEGEBEN`), Antwort der Gegenstelle
`pflege.team3.mock.antwort-typ` (Standard `BESTAETIGUNG`; z. B. `RUECKFRAGE`, um die Rückfrage zu zeigen).
Beide bestätigen den Auftrag sofort und legen die Antwort nach `pflege.team2.mock.freigabe-verzoegerung-s` bzw.
`pflege.team3.mock.antwort-verzoegerung-s` Sekunden (Standard 5) per REST-Rückruf an `${pflege.team1.api-basis-url}/antworten`; negativ = nie (Timer-Weg).
Was ankam: `GET /api/v1/team2/mock/aufrufe`, `GET /api/v1/team3/mock/aufrufe`.

## Fristen und Grenzen

Fristen und Grenzen (Eingangsfrist, Frist für eine neue Kopie, Erkennungsversuche usw.) setzt kein
Listener mehr als Prozessvariable. Die Modelle lesen sie aus der Bean `team1Vorgaben`
(`pflege.team1.vorgaben.*`, Standardwerte in `Team1Vorgaben`). Im Modell bleiben nur die Zähler der
Schleifen (`bereitstellungAnzahl`, `erkennungVersuche`, `infoErinnerungen`) als Listener. Jedes Ende
setzt sein Ergebnis am benannten Ereignis (`abschlussgrund`, `zuordnungsStatus`).

## Nachrichten von außen (Camel, `team1/eingang/camel/EingangRouten`)

Queue `team1.eingang` (Ereignis als JSON), Fehler nach `team1.eingang.fehler`. Andere Systeme schicken
direkt in die Queue. Oberflächen (Kundenportal, Posteingang) rufen REST auf; die
Endpunkte prüfen das Ereignis, legen es in dieselbe Queue und antworten `202 Accepted`:
`POST /api/v1/team1/dokumente` (`DOKUMENT_EINGEGANGEN`) und `POST /api/v1/team1/unterlagen-nicht-vorhanden`
(`UNTERLAGEN_NICHT_VORHANDEN`).

- `DOKUMENT_EINGEGANGEN` → startet `T1_Dokumenteingang`. Wartet der Eingang derselben Dokumentnummer
  auf eine neue Kopie, ist das Dokument diese Kopie → `UnterlagenEingegangen` an die wartende
  Anforderung (Nachrichten-Zwischenereignis, E-T1-018)
- `UNTERLAGEN_NICHT_VORHANDEN` → `UnterlagenNichtVorhanden` an die wartende Anforderung
  (über `dokumentId` oder `bezugVorgangId`)
- `ANTWORT_EINGEGANGEN` (Team 3) → `AntwortEingegangen` an `T1_Einreichen`,
  `FREIGABE_ERTEILT_ODER_VERWEIGERT` (Team 2) → `FreigabeEingegangen` an `T1_Kundenentscheidung`; beide über die
  `korrelationsId` des Auftrags (E-011). Diese beiden kommen nicht über die Queue, sondern als REST-Rückruf
  (siehe unten).

**Team 2 und 3 rufen Team 1 synchron auf:** `POST /api/v1/team1/dokumentuebergaben` mit einer
`DokumentUebergabe` (ohne Ereignisrahmen; `herkunft` `TEAM2`/`TEAM3` nennt den Absender). Team 1 legt daraus
selbst ein Ereignis `RECHNUNG_ODER_NACHWEIS_UEBERGEBEN` an (Ereignisprotokoll) und gibt es über Camel
(`direct:team1.ereignis`, `eingang/camel/TeamEingangRouten`) an dieselbe Korrelation; das startet
`T1_Dokumenteingang` wie `DOKUMENT_EINGEGANGEN`. Antwort `200`, `400` (ungültig) oder `409` (Eingang für das
Dokument läuft schon oder ist abgeschlossen); keine Fehler-Queue.

**Späte Antworten von Team 2 und 3 (E-011):** `POST /api/v1/team1/antworten` mit dem Ereignis (Rahmen aus
IP 6.5) und der `korrelationsId` aus dem Auftrag: Team 2 `FREIGABE_ERTEILT_ODER_VERWEIGERT`
(`quelle` = `team2-material`), Team 3 `ANTWORT_EINGEGANGEN` (`team3-abwesenheit`). Synchron über
`direct:team1.ereignis` an die Korrelation. Antwort `200` (auch für eine schon zugestellte `ereignisId`),
`400` (falscher Typ oder Absender, fehlende `korrelationsId`) oder `409` (kein Prozess wartet).

**Einreichung mit Team 2 und 3 (OP-013):**
- *Kundenentscheidung:* `T1_EinreichungFreigeben` ruft `T1_Kundenentscheidung` auf; es fordert die
  Entscheidung bei Team 2 an und wartet auf den Rückruf (Mock: `FREIGEGEBEN` nach 5 s) oder die Freigabefrist.
- *Einreichung:* `T1_Einreichen` beauftragt Team 3, protokolliert `VERSANDT` und wartet auf die Antwort der
  Gegenstelle als REST-Rückruf (Mock: `BESTAETIGUNG` nach 5 s), dann wertet es sie aus.
- *Keine Antwort:* Frist und Nachfassen bei der Gegenstelle übernimmt Team 3 (`antwortFrist` und
  `maxNachfassen` gehen im Kommunikationsauftrag mit) und antwortet dann `KEINE_ANTWORT`.

Posteingang: Das Backoffice legt einen Scan als XML-Datei (Ereignis `DOKUMENT_EINGEGANGEN`) in
`pflege.team1.posteingang.verzeichnis`; Camel wandelt sie in JSON und legt sie in `team1.eingang`.

<!-- KI-GENERIERT START (Claude Code, Anthropic) – @Jackson085: Erkennung über Queue und Camel (E-T1-020) -->
## Dokumenterkennung (Camel, `team1/erkennung/camel/ErkennungRouten`)

Fachprozess und Integration sind getrennt (Folie 07, Fall 3; KI Option 1):

1. Sendeaufgabe „Indexierung des Dokuments beauftragen“ legt `{"dokumentId": …}` selbst in die Queue `team1.erkennungsauftrag`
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
   Zwischenereignis „Indexdaten erhalten“ (`correlateWithResult`; Alternative am ereignisbasierten Gateway: Timer 15 Minuten). Wartet der Prozess noch nicht, wiederholt
   Camel bis zu 10-mal im Abstand von 1 s, danach wird es geloggt und verworfen.
   Ungültige Ergebnisse werden ohne Wiederholung verworfen. Bewusst keine Fehler-Queue (abweichend von
   `docs/api-konventionen.md` §5).

Ergebnis von Hand schicken (z. B. ActiveMQ-Konsole http://localhost:8161/admin, Queue `team1.erkennungsergebnis`):

```json
{"dokumentId": "DK-0001", "erkennungStatus": "NICHT_VERFUEGBAR"}
```

Antwortet niemand, greift im Modell der Timer `erkennungTimeout` (PT15M).

Ollama unter Windows, Anwendung in WSL: Ollama lauscht nur auf `127.0.0.1`. Unter Windows `OLLAMA_HOST=0.0.0.0`
setzen (Ollama neu starten) und in `.env` `OLLAMA_URL=http://<Windows-IP>:11434`; läuft die Anwendung unter
Windows, reicht `http://localhost:11434`.
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->

Zeitüberschreitungen (Fristen, Erinnerungen, Wartezeiten) sind Timer-Ereignisse der Engine, kein Esper.

Getestet in `app/src/test/java/…/Team1DokumenteingangTest.java`.

Ablauf als Sequenzdiagramm: [`docs/team1-dokumenteingang-ablauf.md`](../../../../../docs/team1-dokumenteingang-ablauf.md).
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
