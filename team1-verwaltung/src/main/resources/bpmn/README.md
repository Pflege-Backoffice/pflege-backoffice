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
| `T1_EinreichungFreigeben` | Einreichung vorbereiten, Kundenentscheidung, Änderungswunsch umsetzen |
| `T1_Kundenentscheidung` | Entscheidung bei Team 2 anfordern, auf Antwort oder Frist warten, Freigabe festhalten. **Derzeit nicht aufgerufen (Happy Path):** `T1_EinreichungFreigeben` hält direkt `FREIGEGEBEN` fest |
| `T1_Einreichen` | Einreichung an Team 3 übermitteln und protokollieren, auf Team 3s Antwort warten (Empfangsaufgabe), Antwort auswerten: Ergebnis, Rückfrage (Unterlagen beschaffen) oder Klärung durch die Prüfstelle |
| `T1_ErgebnisAbgleichen` | Ergebnis festhalten, abgleichen (DMN), Abweichung erklären |
| `T1_Nachweisbedarf.dmn` | Leistungsart → Nachweis nötig, Bezeichnung, Zweck (Projektannahmen) |
| `T1_ErgebnisAbgleich.dmn` | Erwartetes und tatsächliches Ergebnis → Abgleichstatus |
| `T1_VorgangSchliessen` | Vorgang in der Akte schließen, ggf. Klärungsfall, Kunde und alle Teams informieren |
| `T1_AbschlussgrundKundentext.dmn` | Abschlussgrund → verständlicher Text für den Kunden |
| `T1_Nachrichtenrouting.dmn` | Routing-Tabelle: Nachricht → Empfänger-Queues (Vorlesung 07) |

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

**Sendeaufgaben und das Nachrichten-Endereignis (Fall 2, keine Rückantwort)** legen ihre Nachricht
direkt in eine JMS-Queue: `POST ${team1Broker.url}/team1_<Nachricht>?type=queue`, die REST-Schnittstelle
von ActiveMQ (`pflege.team1.broker.*`). Dahinter liegt kein Team-1-Code.

| Element (Modell) | Queue |
|---|---|
| Dokumentenzuordnung melden (Eingang, 2×) | `team1_DokumentenzuordnungGemeldet` |
| Kunden informieren / erinnern (Eingang 2×, Anfordern 2×, Schließen) | `team1_KundeInformieren` |
| Abschlussinformation an alle Teams (Schließen) | `team1_VorgangGeschlossen` |
| Kundenentscheidung anfordern (Kundenentscheidung) → Team 2 | `team1_KundenentscheidungAnfordern` |
| Kommunikationsauftrag: Einreichung (Einreichen), Rücknahme (Erstattung) → Team 3, Frist und Nachfassen übernimmt Team 3; sobald die Nachricht raus ist, ist sie für Team 1 erledigt | `team1_Kommunikationsauftrag` |
| Endereignis „Rechnung zur Erstattung übergeben“ | `team1_NeueRechnungZugeordnet` |
| Indexierung des Dokuments beauftragen (Erkennen) | `team1.erkennungsauftrag` (Fall 3, Antwort über `team1.erkennungsergebnis`, siehe unten) |

Camel (`team1/camel/AusgangRouten`) liest diese Queues, fragt die Routing-Tabelle
`T1_Nachrichtenrouting` nach den Empfängern und schreibt in je eine Queue
`team1_<Nachricht>_<Empfänger>` (Recipient List). Team-1-Empfänger (`team1/eingang/camel/ZustellungRouten`):

- `…_akte`: hält das Ergebnis des Eingangs am Dokument und im Ereignisprotokoll fest (Datenbank).
  Inhaltsbasiert: Ist das Dokument an die Klärungsstelle übergeben (`eingangErgebnis = UEBERGEBEN`),
  geht es zusätzlich als XML-Datei nach `pflege.team1.klaerungsstelle.verzeichnis`.
- `team1_NeueRechnungZugeordnet_team1`: vermerkt die Rechnung in der Akte und startet `T1_RechnungErstattung`.

Die Queues `…_team2` und `…_team3` lesen Team 2 und 3.

## Fristen und Grenzen

Fristen und Grenzen (Eingangsfrist, Frist für eine neue Kopie, Erkennungsversuche usw.) setzt kein
Listener mehr als Prozessvariable. Die Modelle lesen sie aus der Bean `team1Vorgaben`
(`pflege.team1.vorgaben.*`, Standardwerte in `Team1Vorgaben`). Im Modell bleiben nur die Zähler der
Schleifen (`bereitstellungAnzahl`, `erkennungVersuche`, `infoErinnerungen`) als Listener. Jedes Ende
setzt sein Ergebnis am benannten Ereignis (`abschlussgrund`, `zuordnungsStatus`).

## Nachrichten von außen (Camel, `team1/eingang/camel/EingangRouten`)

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
- Antworten von Team 2 und 3 an den Erstattungsvorgang (Korrelation über `vorgangId`):

  | Ereignis | Nutzdaten | Nachricht im Modell |
  |---|---|---|
  | `FREIGABE_ERTEILT_ODER_VERWEIGERT` (Team 2) | `freigabe` (FREIGEGEBEN, AENDERUNG, ABGELEHNT, NICHT_BERECHTIGT), `kommentar` | `FreigabeEingegangen` |
  | `ANTWORT_EINGEGANGEN` (Team 3) | `antwortTyp` (BESTAETIGUNG, TEILRESULTAT, ABLEHNUNG, RUECKFRAGE, NACHFORDERUNG), `text`, `nachfassAnzahl` | `AntwortEingegangen` |

  **Simulation (Integrationspaket 7.5):** Solange Team 2 und 3 nicht liefern, spielt
  `POST /api/v1/team1/simulation/ereignisse` diese Ereignisse von Hand in `team1.eingang` ein. Die Modelle
  bleiben beim Austausch unverändert. Erst simulieren, wenn der Prozess auf die Nachricht wartet.

  **Happy Path (vorläufig, OP-013):**
  - *Kundenentscheidung:* wird nicht bei Team 2 angefordert. `T1_EinreichungFreigeben` hält direkt
    `FREIGEGEBEN` fest (`T1_Kundenentscheidung` bleibt deployt, wird aber nicht aufgerufen).
  - *Einreichung:* `T1_Einreichen` legt den Kommunikationsauftrag in die Queue an Team 3 und
    protokolliert danach `VERSANDT`. Auf einen Versandstatus von Team 3 wird nicht gewartet.
  - *Antwort der Kasse:* wird nicht automatisch erzeugt. Der Vorgang wartet in „Antwort von Team 3
    abwarten“ (Empfangsaufgabe), bis die Antwort eingespielt wird:

    ```json
    POST /api/v1/team1/simulation/ereignisse
    {
      "ereignisId": "EV-123", "ereignistyp": "ANTWORT_EINGEGANGEN",
      "zeitpunkt": "2026-12-12T12:00:00Z", "quelle": "simulation",
      "pflegehaushaltId": "PH-0001", "vorgangId": "<vorgangId>", "schemaVersion": "1.0",
      "nutzdaten": { "antwortTyp": "BESTAETIGUNG", "text": "Erstattung bewilligt" }
    }
    ```
  - *Keine Antwort:* Frist und Nachfassen bei der Kasse übernimmt Team 3 (`antwortFrist` und
    `maxNachfassen` gehen im Kommunikationsauftrag mit). Team 1 hat an der Empfangsaufgabe bewusst
    keinen eigenen Timer; Auffangnetz ist die Vorgangsfrist im Hauptprozess.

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
