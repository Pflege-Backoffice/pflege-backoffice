<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude Code, Anthropic)
-->
<!-- KI-GENERIERT START (Claude Code, Anthropic) -->
<!-- @Jackson085: Erkennung über Queue und Camel (E-T1-020) in Beteiligte und Abschnitt 1 nachgezogen -->
# Team 1: Ablauf des Dokumenteingangs (Sequenzdiagramme)

Stand: Texterkennung über ein lokales VLM in Ollama (`KiErkennung`; in Tests `KiErkennungMock`). Modelle und REST-Zuordnung: [`team1-verwaltung/src/main/resources/bpmn/README.md`](../team1-verwaltung/src/main/resources/bpmn/README.md), Entscheidung: E-008.

Beteiligte:

| Name im Diagramm | Was es ist |
|---|---|
| Kundenportal | Oberfläche des Kunden (Upload, Meldung „Unterlagen nicht vorhanden“) bzw. Posteingang im Backoffice |
| Backend-System | anderes System, schickt direkt in die Queue |
| Team-Eingang REST | `eingang/controller/DokumentUebergabeController` für Team 2/3: `POST /api/v1/team1/dokumentuebergaben` mit einer `DokumentUebergabe`, legt daraus das Ereignis an und gibt es synchron über Camel (`direct:`) an die Korrelation (E-010) |
| Eingang REST | `eingang/controller/DokumentController` für Oberflächen: `POST /api/v1/team1/dokumente` und `/unterlagen-nicht-vorhanden`; legt das Ereignis in die Queue |
| Camel | `eingang/camel/EingangRouten` / `eingang/service/EingangKorrelation`, Queue `team1.eingang` |
| Engine | CIB seven mit `T1_Dokumenteingang` und seinen Teilprozessen |
| Team-1-API | `akte/controller/AkteController` (`AkteService`), `anforderung/controller/AnforderungController` (`AnforderungService`) und `prozess/controller/AufgabenController`, `/api/v1/team1/...`, von Serviceaufgaben per `http-connector` aufgerufen (Fall 1) |
| Broker | ActiveMQ: Team-1-interne Sendeaufgaben legen ihre Nachricht per REST (`/api/message`) in `team1_<Nachricht>` (Fall 2) |
| Routing | `camel/AusgangRouten`: Routing-Tabelle `T1_Nachrichtenrouting` → Queues `team1_<Nachricht>_<Empfänger>` |
| Akte | MySQL: Dokument, Vorgang, Anforderung, Ereignisprotokoll |
| Erkennung | KI-Dienst hinter Queue und Camel (`ErkennungRouten`, `KiErkennung` mit Ollama; E-T1-020) |
| Sachbearbeitung | Benutzeraufgaben in der Tasklist |
| Teams | REST-Schnittstellen von Team 2/3, synchron per `http-connector` aus den Modellen (heute Mocks; Team 2 benachrichtigt auch den Kunden; E-010) |
| Klärungsstelle | XML-Dateien in `pflege.team1.klaerungsstelle.verzeichnis` |

## 1. Regelfall: Dokument geht ein, wird erkannt, zugeordnet und abgelegt

```mermaid
sequenceDiagram
    autonumber
    participant KP as Kundenportal
    participant BS as Backend-System
    participant RS as Eingang REST
    participant TR as Team-Eingang REST
    participant CM as Camel
    participant EN as Engine
    participant API as Team-1-API
    participant AK as Akte
    participant ER as Erkennung
    participant SB as Sachbearbeitung
    participant BR as Broker
    participant RT as Routing
    participant TM as Teams

    alt Upload oder Erfassung (Oberfläche)
        KP->>RS: POST /dokumente (Ereignis DOKUMENT_EINGEGANGEN)
        RS-)CM: team1.eingang
        RS-->>KP: 202 (ereignisId, dokumentId)
    else anderes System
        BS-)CM: team1.eingang (DOKUMENT_EINGEGANGEN)
    else Team 2/3 (synchron)
        TM->>TR: POST /dokumentuebergaben (DokumentUebergabe)
        TR->>CM: direct:team1.ereignis
        Note over TR: Antwort 200 erst nach der Korrelation (400/409 bei Fehler)
    end
    CM->>AK: Dublette? (Ereignisprotokoll)
    CM->>EN: Startnachricht, correlateWithResult
    Note over EN: T1_Dokumenteingang startet (Business Key = dokumentId)<br/>Timer Eingangsfrist läuft (team1Vorgaben, Standard P30D)

    EN->>API: POST /akte/dokumente (Eingang erfassen)
    API->>AK: Dokument anlegen (EINGEGANGEN)

    rect rgba(128,128,128,0.08)
    Note over EN,SB: Teilprozess T1_DokumentdatenErkennen
    EN-)CM: Indexierung des Dokuments beauftragen: team1.erkennungsauftrag (http-connector an ActiveMQ)
    Note over EN: wartet am Gateway: Indexdaten erhalten<br/>oder Zeitüberschreitung (team1Vorgaben.erkennungTimeout, PT15M)
    CM->>ER: Auftrag (dokumentId)
    ER-->>CM: Vorschlag bzw. NICHT_VERFUEGBAR / NICHT_MASCHINENLESBAR
    CM-)CM: team1.erkennungsergebnis
    CM->>EN: Nachricht ErkennungAbgeschlossen, correlateWithResult
    EN->>SB: Aufgabe Dokumentdaten prüfen und erfassen
    SB->>EN: complete (dokumentart, lesbar, Betrag …)
    end

    rect rgba(128,128,128,0.08)
    Note over EN,SB: Teilprozess T1_DokumentZuordnen
    EN->>API: POST /akte/dokumente/{id}/zuordnung-suchen
    API->>AK: Haushalt, offene Vorgänge, Dubletten suchen
    API-->>EN: zuordnung = EINDEUTIG / BESTEHEND / DUBLETTE / UNKLAR
    opt nicht eindeutig
        EN->>SB: Aufgabe Zuordnung klären oder Dublette prüfen
        SB->>EN: complete (Ergebnis)
    end
    end

    alt Nachweis
        EN->>API: PUT /akte/dokumente/{id}/nachweis
        API->>AK: Dokument ZUGEORDNET, im Haushalt abgelegt
    else Rechnung
        EN-)BR: Endereignis: team1_NeueRechnungZugeordnet
        Note over EN: Eingang endet hier
        BR-)RT: DMN: team1_NeueRechnungZugeordnet_team1
        RT->>AK: Rechnung ZUGEORDNET
        RT->>EN: Startnachricht NeueRechnungZugeordnet, correlateWithResult
        Note over EN: startet T1_RechnungErstattung (noch nicht deployt)
    else bestehender Vorgang
        EN->>API: PUT /akte/dokumente/{id}/vorgang
        EN->>API: POST /eingang/vorgaenge/{vorgangId}/fortsetzen
        Note over API,EN: setzt die wartende Anforderung fort (siehe Diagramm 2)
        opt keine Anforderung wartet (fortgesetzt = false)
            EN->>API: PUT /akte/vorgaenge/{vorgangId}/hinweis
        end
    end

    Note over EN: abschlussgrund am benannten Zwischenereignis<br/>DMN T1_AbschlussgrundKundentext liefert den Kundentext
    EN->>TM: POST team2/benachrichtigungen (Kunden informieren)
    EN-)BR: Sendeaufgabe: team1_DokumentenzuordnungGemeldet
    EN->>TM: POST team2/meldungen (DOKUMENTENZUORDNUNG_GEMELDET)
    EN->>TM: POST team3/meldungen (DOKUMENTENZUORDNUNG_GEMELDET)
    Note over EN: Eingang beendet (z. B. Nachweis abgelegt)
    BR-)RT: team1_DokumentenzuordnungGemeldet
    RT->>RT: DMN T1_Nachrichtenrouting, Ereignis DOKUMENTENZUORDNUNG_GEMELDET bauen
    RT->>AK: …_akte: Ergebnis und Ereignisprotokoll
    opt eingangErgebnis = UEBERGEBEN (inhaltsbasiertes Routing)
        RT->>RT: Ereignis als XML-Datei an die Klärungsstelle
    end
```

Nicht gezeigt, aber modelliert:

- **Klärungsstelle:** Dokumentart unklar, nicht zuordenbar oder nicht lesbar beenden den Eingang mit einer Übergabe an die Klärungsstelle. Danach folgen Kundentext, Kunden informieren und Meldung wie oben; die Klärungsstelle bekommt das Ereignis als XML-Datei.
- **Posteingang als Datei:** Ein Scan als XML-Datei im Posteingangsordner wird von Camel in JSON gewandelt und in `team1.eingang` gelegt (wie ein Upload).
- **Eingangsfrist:** Läuft sie ab, ruft der Ereignis-Teilprozess `PUT /akte/dokumente/{id}/uebergabe` auf und informiert danach wie oben Team 2, die Akte und Team 2/3.
- **Fristen in den Benutzeraufgaben:** Laufen sie ab, eskaliert die Engine per `POST /aufgaben/eskalation`.
- **Erkennung nicht verfügbar:** Ist der Dienst aus, gestört oder der Circuit Breaker offen, antwortet Camel sofort mit `NICHT_VERFUEGBAR`; antwortet niemand, greift die Zeitüberschreitung. Beides führt direkt zur manuellen Erfassung.

## 2. Unterlagen anfordern und auf den Kunden warten

Ist ein Dokument nicht lesbar oder fehlt etwas, ruft der Eingang `T1_InformationAnfordern` auf. Der Teilprozess wartet am Nachrichten-Zwischenereignis. Ein nachgereichtes Dokument startet einen eigenen Eingang, der die Anforderung fortsetzt.

```mermaid
sequenceDiagram
    autonumber
    participant KP as Kundenportal
    participant RS as Eingang REST
    participant CM as Camel
    participant EN as Engine
    participant API as Team-1-API
    participant AK as Akte
    participant TM as Teams

    Note over EN: T1_InformationAnfordern (aus dem Eingang)
    EN->>API: POST /akte/anforderungen
    API->>AK: Anforderung anlegen, Vorgang WARTET_AUF_KUNDE,<br/>Ereignis UNTERLAGEN_FEHLEN
    EN->>TM: POST team2/benachrichtigungen (anlass ANFORDERUNG)
    Note over EN: Empfangsaufgabe wartet; Erinnerung parallel (nicht unterbrechend, alle nachweisFrist)

    alt neue Kopie (gleiche Dokumentnummer)
        KP->>RS: POST /dokumente (DOKUMENT_EINGEGANGEN)
        RS-)CM: team1.eingang
        CM->>EN: Eingang dieser Nummer wartet auf Kopie:<br/>Nachricht UnterlagenEingegangen, correlateWithResult
        EN->>API: PUT /akte/anforderungen/{id}/erfuellt
        Note over EN: zurück zum Eingang: Erkennung erneut
    else Dokument zu einem bestehenden Vorgang (eigener Eingang)
        Note over EN: zweiter T1_Dokumenteingang ordnet zu: bestehender Vorgang
        EN->>API: POST /eingang/vorgaenge/{vorgangId}/fortsetzen
        API->>EN: Nachricht UnterlagenEingegangen (correlateAll)
        EN->>API: PUT /akte/anforderungen/{id}/erfuellt
    else Kunde meldet: nicht vorhanden
        KP->>RS: POST /unterlagen-nicht-vorhanden (UNTERLAGEN_NICHT_VORHANDEN)
        RS-)CM: team1.eingang
        CM->>EN: Nachricht UnterlagenNichtVorhanden, correlateWithResult
        EN->>API: PUT /akte/anforderungen/{id}/nicht-beschaffbar
        Note over EN: Eingang übergibt an die Klärungsstelle
    else endgültige Frist abgelaufen (nachweisFrist × (maxInfoErinnerungen + 1))
        Note over EN: vorher je Frist: POST team2/benachrichtigungen (anlass ERINNERUNG), Warten läuft weiter
        EN->>API: PUT /akte/anforderungen/{id}/nicht-beschaffbar
    end
```

Die Anforderung wartet während ihrer ganzen Laufzeit (Empfangsaufgabe, Erinnerung als nicht unterbrechendes Randereignis; Review A4, E-T1-019), deshalb geht eine nachgereichte Unterlage nicht verloren. Wartet für den Vorgang keine Anforderung, antwortet „fortsetzen“ mit `fortgesetzt = false`; der Eingang setzt dann einen Hinweis im Vorgang, damit die Sachbearbeitung davon erfährt. Ein Nachweis, dessen Vorgang schon wegen des fehlenden Nachweises geschlossen wurde, geht nach dem Ablegen an die Aufgabe „Nachweis zu geschlossenem Vorgang prüfen“ (Sachbearbeitung).

Nachrichten aus den Sendeaufgaben, die Camel nicht weiterleiten kann, landen in `team1.ausgang.fehler`. Fehlerhafte Nachrichten auf `team1.eingang` legt Camel unverändert in `team1.eingang.fehler` ab, zum Beispiel ein Dokument, dessen Eingang schon abgeschlossen ist. Weil die REST-Endpunkte der Oberflächen nur annehmen (202), sieht die Oberfläche solche Fehler nicht direkt; sie verfolgt den Stand über die `dokumentId`. Team 2/3 rufen `POST /dokumentuebergaben` synchron auf und bekommen Fehler direkt als Antwort (400/409).
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
