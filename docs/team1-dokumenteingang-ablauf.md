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
| Backend-System | anderes System oder Team 2/3, schickt direkt in die Queue |
| Eingang REST | `DokumentRessource` für Oberflächen: `POST /api/v1/team1/dokumente` und `/unterlagen-nicht-vorhanden`; legt das Ereignis in die Queue |
| Camel | `Team1Routen` / `Team1Korrelation`, Queue `team1.eingang` |
| Engine | CIB seven mit `T1_Dokumenteingang` und seinen Teilprozessen |
| Team-1-API | `EingangRessource` / `AnforderungDienst`, `/api/v1/team1/...`, von der Engine per `http-connector` aufgerufen |
| Akte | MySQL: Dokument, Vorgang, Anforderung, Ereignisprotokoll |
| Erkennung | KI-Dienst hinter Queue und Camel (`ErkennungRouten`, `KiErkennung` mit Ollama; E-T1-020) |
| Sachbearbeitung | Benutzeraufgaben in der Tasklist |
| Topic | JMS-Topic `team1.dokumentenzuordnung` an alle Teams |

## 1. Regelfall: Dokument geht ein, wird erkannt, zugeordnet und abgelegt

```mermaid
sequenceDiagram
    autonumber
    participant KP as Kundenportal
    participant BS as Backend-System
    participant RS as Eingang REST
    participant CM as Camel
    participant EN as Engine
    participant API as Team-1-API
    participant AK as Akte
    participant ER as Erkennung
    participant SB as Sachbearbeitung
    participant TP as Topic

    alt Upload oder Erfassung (Oberfläche)
        KP->>RS: POST /dokumente (Ereignis DOKUMENT_EINGEGANGEN)
        RS-)CM: team1.eingang
        RS-->>KP: 202 (ereignisId, dokumentId)
    else anderes System oder Team 2/3
        BS-)CM: team1.eingang (DOKUMENT_EINGEGANGEN oder RECHNUNG_ODER_NACHWEIS_UEBERGEBEN)
    end
    CM->>AK: Dublette? (Ereignisprotokoll)
    CM->>EN: Startnachricht, correlateWithResult
    Note over EN: T1_Dokumenteingang startet (Business Key = dokumentId)<br/>Timer Eingangsfrist läuft (Standard P30D)

    EN->>API: POST /eingaenge (Eingang erfassen)
    API->>AK: Dokument anlegen (EINGEGANGEN)

    rect rgba(128,128,128,0.08)
    Note over EN,SB: Teilprozess T1_DokumentdatenErkennen
    EN-)CM: Erkennung beauftragen: team1.erkennungsauftrag (http-connector an ActiveMQ)
    Note over EN: wartet am Gateway: Erkennungsergebnis erhalten<br/>oder Zeitüberschreitung (erkennungTimeout, PT5M)
    CM->>ER: Auftrag (dokumentId)
    ER-->>CM: Vorschlag bzw. NICHT_VERFUEGBAR / NICHT_MASCHINENLESBAR
    CM-)CM: team1.erkennungsergebnis
    CM->>EN: Nachricht ErkennungAbgeschlossen, correlateWithResult
    EN->>SB: Aufgabe Dokumentdaten prüfen und erfassen
    SB->>EN: complete (dokumentart, lesbar, Betrag …)
    end

    rect rgba(128,128,128,0.08)
    Note over EN,SB: Teilprozess T1_DokumentZuordnen
    EN->>API: POST /eingaenge/{id}/zuordnung-suchen
    API->>AK: Haushalt, offene Vorgänge, Dubletten suchen
    API-->>EN: zuordnung = eindeutig / bestehend / dublette / klären
    opt nicht eindeutig
        EN->>SB: Aufgabe Zuordnung klären oder Dublette prüfen
        SB->>EN: complete (Ergebnis)
    end
    end

    alt Nachweis
        EN->>API: PUT /eingaenge/{id}/nachweis
        API->>AK: Dokument ZUGEORDNET, im Haushalt abgelegt
    else Rechnung
        EN->>API: POST /eingaenge/{id}/rechnung-uebergeben
        API->>EN: Startnachricht NeueRechnungZugeordnet, correlateWithResult
        Note over EN: startet T1_RechnungErstattung (noch nicht deployt)<br/>Eingang endet hier
    else bestehender Vorgang
        EN->>API: PUT /eingaenge/{id}/vorgang
        EN->>API: POST /vorgaenge/{vorgangId}/unterlagen
        Note over API,EN: setzt die wartende Anforderung fort (siehe Diagramm 2)
    end

    Note over EN: DMN T1_AbschlussgrundKundentext liefert den Kundentext<br/>T1_KundenInformieren (Team 2, simuliert)
    EN->>API: POST /eingaenge/{id}/zuordnung-melden
    API->>AK: Ereignis DOKUMENTENZUORDNUNG_GEMELDET
    API-)TP: Ereignis nach dem Commit
    Note over EN: Eingang beendet (Ergebnis z. B. NACHWEIS_ABGELEGT)
```

Nicht gezeigt, aber modelliert:

- **Klärungsstelle:** Dokumentart unklar, nicht zuordenbar oder Dublette verworfen beenden den Eingang mit einer Übergabe an die Klärungsstelle. Danach folgen Kundentext, Kunden informieren und Meldung wie oben.
- **Eingangsfrist:** Läuft sie ab, ruft der Ereignis-Teilprozess `PUT /eingaenge/{id}/uebergabe` auf.
- **Fristen in den Benutzeraufgaben:** Laufen sie ab, eskaliert die Engine per `POST /aufgaben/eskalation`.
- **Erkennung nicht verfügbar:** Ist der Dienst nicht erreichbar oder schlägt er fehl, geht es nach Wartezeit und erneuten Versuchen direkt zur manuellen Erfassung.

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

    Note over EN: T1_InformationAnfordern (aus dem Eingang)
    EN->>API: POST /anforderungen
    API->>AK: Anforderung anlegen, Vorgang WARTET_AUF_KUNDE,<br/>Ereignis UNTERLAGEN_FEHLEN
    Note over EN: Kunde informieren (Team 2, simuliert)<br/>wartet: Nachricht oder Timer nachweisFrist

    alt neue Kopie (gleiche Dokumentnummer)
        KP->>RS: POST /dokumente (DOKUMENT_EINGEGANGEN)
        RS-)CM: team1.eingang
        CM->>EN: Eingang dieser Nummer wartet auf Kopie:<br/>Nachricht UnterlagenEingegangen, correlateWithResult
        EN->>API: PUT /anforderungen/{id}/erfuellt
        Note over EN: zurück zum Eingang: Erkennung erneut
    else Dokument zu einem bestehenden Vorgang (eigener Eingang)
        Note over EN: zweiter T1_Dokumenteingang ordnet zu: bestehender Vorgang
        EN->>API: POST /vorgaenge/{vorgangId}/unterlagen
        API->>EN: Nachricht UnterlagenEingegangen, correlateWithResult
        API-->>EN: anforderungFortgesetzt
        EN->>API: PUT /anforderungen/{id}/erfuellt
    else Kunde meldet: nicht vorhanden
        KP->>RS: POST /unterlagen-nicht-vorhanden (UNTERLAGEN_NICHT_VORHANDEN)
        RS-)CM: team1.eingang
        CM->>EN: Nachricht UnterlagenNichtVorhanden, correlateWithResult
        EN->>API: PUT /anforderungen/{id}/nicht-beschaffbar
        Note over EN: Eingang übergibt an die Klärungsstelle
    else Frist abgelaufen
        Note over EN: Timer: Kunden erinnern (Team 2, simuliert), weiter warten<br/>nach maxInfoErinnerungen: nicht beschaffbar
        EN->>API: PUT /anforderungen/{id}/nicht-beschaffbar
    end
```

Findet `correlateWithResult` keine wartende Anforderung, prüft die API, ob für den Vorgang gerade eine anläuft. Läuft keine, gilt das Dokument einfach als dem Vorgang zugeordnet. Läuft eine, wartet der Eingang kurz (Timer) und versucht es erneut, höchstens `maxFortsetzVersuche`-mal, danach übergibt er an die Klärungsstelle.

Fehlerhafte Nachrichten auf `team1.eingang` legt Camel unverändert in `team1.eingang.fehler` ab, zum Beispiel ein Dokument, dessen Eingang schon abgeschlossen ist. Weil die REST-Endpunkte nur annehmen (202), sieht die Oberfläche solche Fehler nicht direkt; sie verfolgt den Stand über die `dokumentId`.
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
