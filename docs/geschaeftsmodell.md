<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude, Anthropic)
  Geaendert: @Jackson085 (KI-generiert, Claude Code) – Ruecknahme nur noch Nachricht an Team 3, T1_GegenstelleKontaktieren und T1_AufAntwortWarten entfernt
  KI-GENERIERT START (Claude, Anthropic)
-->
# Geschäftsmodell: gemeinsame Akte und Team-1-Objekte

> **Status: Vorschlag von Team 1 an den Integrationskreis** (Stand 05.12.2026).
> Alles in `shared` und in den Tabellen `akte_*` gilt erst, wenn der Integrationskreis es bestätigt
> und im `entscheidungsprotokoll.md` einträgt. Offene Fragen stehen in [Abschnitt 9](#9-was-der-integrationskreis-entscheiden-muss).

## Auf einen Blick

- **Eine gemeinsame Akte für alle Teams.** Pflegehaushalte, Vorgänge, Dokumente und Ergebnisse
  liegen in Tabellen mit dem Präfix `akte_`. Team 1 pflegt sie; Team 2 und 3 schreiben **nicht**
  direkt hinein, sondern schicken Ereignisse.
- **Team 1 hat zusätzlich eigene Objekte** für den Erstattungsprozess (`t1_`): welcher Nachweis
  fehlt, was wann bei der Kasse eingereicht wurde, was die Kasse geantwortet hat und ob das Ergebnis
  den Erwartungen entspricht.
- **Alle Teams sprechen dieselbe Sprache:** ein gemeinsamer Ereignisrahmen (`Ereignis`), gemeinsame
  Zustände (`Vorgangszustand`) und lesbare Kennungen wie `PH-0001` oder `VG-T1-0001`.

### Abkürzungen in diesem Dokument

| Kürzel | Bedeutung |
|---|---|
| **IP** | Integrationspaket (teamübergreifende Vorgaben), z. B. „IP 6.5“ = Abschnitt 6.5 |
| **HB** | Projekthandbuch |
| **TA1** | Teamauftrag Team 1 |
| **OP-…** | offener Punkt in `docs/offene-punkte.md` |
| **Gegenstelle** | die Stelle, bei der eingereicht wird, meist die Pflegekasse |

## 1. Die Geschichte hinter dem Modell

Das Modell folgt der Leitgeschichte aus IP 8.1. Ein Beispiel mit erfundenen Daten:

1. Für den **Haushalt Bergmann** (`PH-0001`) gibt es zwei Personen: die pflegebedürftige Frau
   Bergmann und Herrn Bergmann als Pflegeperson.
2. Team 3 hat eine Ersatzpflege organisiert (`VG-T3-0042`) und übergibt Team 1 die **Rechnung**
   (`DK-0001`). Der **Dokumenteingang** erkennt sie, prüft sie und ordnet sie zu. Weil es eine neue
   Rechnung ist, eröffnet Team 1 erst jetzt den Vorgang **„Erstattung Verhinderungspflege“**
   (`VG-T1-0001`), der auf `VG-T3-0042` verweist.
3. Team 1 stellt fest: Es fehlt ein **Liefernachweis** → ein *Nachweisbedarf* wird angefordert.
4. Die Kundin gibt die Einreichung frei, Team 1 schickt **Runde 1** an die Pflegekasse.
5. Die Kasse antwortet mit einer **Rückfrage** (sie will den Nachweis).
6. Der Nachweis kommt (`DK-0002`), Team 1 reicht in **Runde 2** Rechnung + Nachweis nach.
7. Die Kasse **bestätigt**. Team 1 hält das **Ergebnis** fest („123,45 € erstattet“),
   gleicht es mit der Erwartung ab (**entspricht**) und schließt den Vorgang.
8. Jeder Schritt landet als **Ereignis** im Verlauf des Vorgangs.

Genau diese Geschichte speichert der Integrationstest `GeschaeftsobjekteTest` und liest sie wieder.

## 2. ER-Diagramm – Überblick

Obere Hälfte: gemeinsame Akte für alle Teams (`akte_*`). Alles mit „t1:“ gehört nur Team 1 (`t1_*`).

```mermaid
erDiagram
    PFLEGEHAUSHALT ||--o{ PERSON : "hat"
    PFLEGEHAUSHALT ||--o{ VORGANG : "hat"
    PFLEGEHAUSHALT |o--o{ DOKUMENT : "Ablage (nach Zuordnung)"
    VORGANG |o--o{ PROZESSINSTANZ : "ausgeführt durch"
    DOKUMENT |o--o{ PROZESSINSTANZ : "Dokumenteingang"
    VORGANG |o--o{ DOKUMENT : "zugeordnet"
    VORGANG ||--o| ERGEBNIS : "endet mit"
    DOKUMENT |o--o{ DOKUMENT : "Dublette von"
    VORGANG ||..o{ EREIGNISPROTOKOLL : "Verlauf (über vorgangId)"

    VORGANG ||--o{ NACHWEISBEDARF : "t1: fehlt noch"
    NACHWEISBEDARF }o--o| DOKUMENT : "erfüllt durch"
    VORGANG ||--o{ EINREICHUNG : "t1: Runde 1..n"
    EINREICHUNG }o--o{ DOKUMENT : "Anlagen"
    EINREICHUNG ||--o{ RUECKMELDUNG : "t1: Antwort"
    RUECKMELDUNG }o--o| DOKUMENT : "Antwortschreiben"
    VORGANG ||--o| ERGEBNISABGLEICH : "t1: erwartet vs. tatsächlich"
```

**Lesehilfe:** `||--o{` = „genau ein … zu beliebig vielen“, `||--o|` = „genau ein … zu höchstens
einem“, `}o--o{` = „viele zu vielen“. Die gestrichelte Linie zum Ereignisprotokoll heißt: Verbindung
nur über den Text `vorgangId`, ohne Fremdschlüssel – ein Ereignis darf ankommen, bevor der Vorgang
existiert. Bei einem Dokument, das noch keinem Vorgang zugeordnet ist, bleibt `vorgangId` leer.

## 3. ER-Diagramm – mit Feldern

### 3.1 Gemeinsame Akte (`akte_*`)

```mermaid
erDiagram
    PFLEGEHAUSHALT {
        string pflegehaushaltId UK "PH-0001"
        string bezeichnung "Haushalt Bergmann"
        string pflegekasse
    }
    PERSON {
        string anzeigename
        enum rolle "Personenrolle"
    }
    VORGANG {
        string vorgangId UK "VG-T1-0001"
        enum prozessbereich "TEAM1_ERSTATTUNG ..."
        string vorgangsart
        enum zustand "Vorgangszustand"
        string naechsteAktion
        string naechsteAktionRolle
        string offeneKundenaufgabe "freigabe | unterlagen"
        instant frist
        string bezugVorgangId "VG-T3-0042"
        instant eroeffnetAm
        instant geschlossenAm
        string abschlussgrund
        long version "optimistisches Sperren"
    }
    PROZESSINSTANZ {
        string prozessinstanzId UK "PI-T1-0001-01 | PI-DK-0001-01"
        string engineInstanzId "ID in CIB seven"
        string prozessdefinitionKey "z. B. T1_RechnungErstattung"
        instant gestartetAm
        instant beendetAm
    }
    DOKUMENT {
        string dokumentId UK "DK-0001"
        enum herkunft "UPLOAD | ERFASSUNG | TEAM2 | TEAM3"
        enum dokumentart "RECHNUNG | NACHWEIS"
        string bezeichnung
        string dateiname
        instant eingangAm
        enum zuordnungsstatus "Ergebnis des Eingangs, siehe 4.1"
        boolean lesbar
        string erkennungStatus
        string abschlussgrund "nur wenn der Eingang ohne neuen Vorgang endet"
        string absender "Dokumentdaten"
        date dokumentdatum "Dokumentdaten"
        long betragCent "Dokumentdaten"
        string zeitraum "Dokumentdaten"
        string bezugsperson "Dokumentdaten"
        string leistungsart "Dokumentdaten"
        boolean nachweisBeigefuegt "Dokumentdaten"
        long version
    }
    ERGEBNIS {
        enum endzustand "nur Endzustände"
        string abschlussgrund
        string ergebnisText "Text für Kundin/Kunde"
        string nutzen
        instant festgestelltAm
        string uebergebenAn "nur bei UEBERGEBEN"
        instant uebergabeZeitpunkt
    }
    EREIGNISPROTOKOLL {
        string ereignisId UK "ER-<UUID>"
        enum ereignistyp
        instant zeitpunkt
        string quelle "team3-abwesenheit"
        string pflegehaushaltId
        string vorgangId "leer ohne Vorgang"
        string korrelationsId
        string schemaVersion "1.0"
        text nutzdatenJson
        instant empfangenAm
    }
    KENNUNGSZAEHLER {
        string praefix UK "PH | DK | VG-T1"
        long letzterWert
    }
    PFLEGEHAUSHALT ||--o{ PERSON : hat
    PFLEGEHAUSHALT ||--o{ VORGANG : hat
    PFLEGEHAUSHALT |o--o{ DOKUMENT : Ablage
    VORGANG |o--o{ PROZESSINSTANZ : "ausgeführt durch"
    DOKUMENT |o--o{ PROZESSINSTANZ : Dokumenteingang
    VORGANG |o--o{ DOKUMENT : zugeordnet
    VORGANG ||--o| ERGEBNIS : "endet mit"
```

### 3.2 Nur Team 1 (`t1_*`)

```mermaid
erDiagram
    NACHWEISBEDARF {
        string bezeichnung "was fehlt"
        string zweck "wofür"
        enum leistungsart "nur ein Nachweis dieser Leistungsart zählt"
        enum status "OFFEN | ANGEFORDERT | VORHANDEN | NICHT_BESCHAFFBAR"
        string grund "bei NICHT_BESCHAFFBAR"
        enum quelle "BEIGEFUEGT | AKTE | NACHGEREICHT"
        instant frist
        instant angefordertAm
        instant erfuelltAm
        int erinnerungen
    }
    EINREICHUNG {
        int runde "1, 2, ... (eindeutig je Vorgang)"
        string gegenstelle "z. B. Pflegekasse"
        enum uebermittlungsweg "SIMULIERT_JMS | MANUELL"
        text kundenZusammenfassung
        long betragCent
        string erwarteteFolge
        enum freigabe "Freigabeergebnis"
        string freigabeKommentar
        instant freigabeAm
        enum versandStatus "NICHT_VERSANDT | VERSANDT | FEHLGESCHLAGEN"
        string nachrichtId
        string korrelationsId
        instant versandtAm "Versandnachweis"
    }
    RUECKMELDUNG {
        enum antwortTyp "BESTAETIGUNG | RUECKFRAGE | ..."
        instant eingangAm
        string korrelationsId
        string text
        enum folge "ERGEBNIS | NACHREICHEN | UEBERGEBEN"
        int nachfassAnzahl
        string klaerungNotiz
    }
    ERGEBNISABGLEICH {
        enum erwartetesErgebnis "Ergebnisart"
        long erwarteterBetragCent
        enum tatsaechlichesErgebnis "Ergebnisart"
        long betragErstattetCent
        enum abgleichStatus "ENTSPRICHT | ABWEICHUNG | NEGATIV | KEIN_ERGEBNIS"
        string abweichungsText
    }
    VORGANG ||--o{ NACHWEISBEDARF : "fehlt noch"
    VORGANG ||--o{ EINREICHUNG : "Runde 1..n"
    EINREICHUNG }o--o{ DOKUMENT : "Anlagen (t1_einreichung_anlage)"
    EINREICHUNG ||--o{ RUECKMELDUNG : Antwort
    NACHWEISBEDARF }o--o| DOKUMENT : "erfüllt durch"
    RUECKMELDUNG }o--o| DOKUMENT : Antwortschreiben
    VORGANG ||--o| ERGEBNISABGLEICH : Abgleich
```

Alle Tabellen haben zusätzlich `id` (technischer Schlüssel), `erstelltAm` und `geaendertAm`;
das ist in den Diagrammen weggelassen.

## 4. Die Objekte in Worten

### Gemeinsame Akte – gehört Team 1, gilt für alle

| Objekt (Tabelle) | Wofür | Wichtige Regeln |
|---|---|---|
| **Pflegehaushalt** (`akte_pflegehaushalt`) | Der Haushalt, um den sich alles dreht. | Keine Gesundheitsdaten, kein Pflegegrad – Team 1 braucht sie nicht. |
| **Person** (`akte_person`) | Wer zum Haushalt gehört und in welcher Rolle. | Nur Anzeigename und Rolle. Berechtigungen (wer darf freigeben) gehören Team 2. |
| **Vorgang** (`akte_vorgang`) | Ein Anliegen eines Teams, z. B. eine Erstattung, eine Bestellung, eine Abwesenheit. | Vorgänge **aller** Teams stehen hier, damit die Übersicht aus einer Tabelle kommt. Aus einem Endzustand gibt es keinen Weg zurück. |
| **Prozessinstanz** (`akte_prozessinstanz`) | Verbindung zwischen Vorgang bzw. Dokument und laufendem BPMN-Prozess. | Nur Hauptprozesse: ein Vorgang (bei Team 1 die Erstattung, `T1_RechnungErstattung`) oder der Dokumenteingang (`T1_Dokumenteingang`, ein Prozess je eingehendem Dokument, siehe 4.1). Genau ein Bezug ist gesetzt, Vorgang **oder** Dokument. Teilprozesse fragt man direkt bei der Engine ab. |
| **Dokument** (`akte_dokument`) | Rechnung, Nachweis oder Antwortschreiben – nur Metadaten, keine Datei. Zugleich der Dokumenteingang (siehe 4.1). | Darf zuerst ohne Haushalt/Vorgang existieren (Zuordnung offen). Dubletten zeigen auf das Original. |
| **Ergebnis** (`akte_ergebnis`) | Der festgestellte Abschluss eines Vorgangs. | Höchstens eins je Vorgang; nur mit Endzustand speicherbar. |
| **Ereignisprotokoll** (`akte_ereignis`) | Jedes empfangene/gesendete Ereignis; zugleich Verlauf des Vorgangs. | Gleiche `ereignisId` zweimal → wird abgewiesen (doppelte Zustellung erkannt). |
| **Kennungszähler** (`akte_kennungszaehler`) | Technisch: vergibt `PH-0001`, `VG-T1-0001`, `DK-0001` fortlaufend. | Sicher auch bei parallelen Prozessen (Zeilensperre). |

### Nur Team 1 – der Erstattungsprozess

| Objekt (Tabelle) | Wofür | Beispiel |
|---|---|---|
| **Nachweisbedarf** (`t1_nachweisbedarf`) | Ein Nachweis, der für die Erstattung noch fehlt. | „Liefernachweis“, angefordert, Frist 14 Tage, später nachgereicht. |
| **Einreichung** (`t1_einreichung`) | Eine Runde bei der Kasse, mit Freigabe der Kundin und Versandnachweis. | Runde 1: nur Rechnung. Runde 2: Rechnung + Nachweis. |
| **Rückmeldung** (`t1_rueckmeldung`) | Was die Kasse auf eine Runde antwortet und was daraus folgt. | Runde 1 → Rückfrage; Runde 2 → Bestätigung, Folge „Ergebnis“. |
| **Ergebnisabgleich** (`t1_ergebnisabgleich`) | Stimmt das Ergebnis mit der Erwartung überein? Hängt am Vorgang: Team 1 gleicht ab, bevor der Vorgang geschlossen wird; das Ergebnis entsteht erst beim Schliessen. | Erwartet 123,45 €, erstattet 123,45 € → „entspricht“. |

### 4.1 Dokumenteingang = Dokument

Jedes Dokument, das bei Team 1 ankommt – Upload, Erfassung im Backoffice oder Übergabe durch
Team 2/3 –, wird zuerst für sich geprüft und eingeordnet: Ist es lesbar? Rechnung oder Nachweis?
Zu welchem Haushalt und Vorgang gehört es? Dafür startet Team 1 je Dokument einen eigenen Prozess
(`T1_Dokumenteingang`). Einen Vorgang gibt es in dieser Phase noch nicht; erst eine neue Rechnung
eröffnet einen.

Eine eigene Tabelle für den Eingang gibt es nicht: Das Dokument trägt selbst, wie sein Eingang
ausgegangen ist.

| Wie der Eingang endet | So steht es im Dokument |
|---|---|
| neue Rechnung → Team 1 eröffnet einen Vorgang | `zuordnungsstatus = ZUGEORDNET`, `vorgang` gesetzt |
| Nachweis ohne passende Rechnung → in der Akte abgelegt | `zuordnungsstatus = ZUGEORDNET`, `dokumentart = NACHWEIS`, kein `vorgang` |
| gehört zu einem laufenden Vorgang → dort angehängt | `zuordnungsstatus = BESTEHENDER_VORGANG`, `vorgang` gesetzt |
| Dublette → verworfen | `zuordnungsstatus = VERWORFEN`, `dubletteVon` gesetzt |
| nicht klärbar → an die Klärungsstelle | `zuordnungsstatus = UEBERGEBEN` bzw. `NICHT_ZUORDENBAR`, Grund in `abschlussgrund` |

Endet der Eingang ohne neuen Vorgang, steht der Grund als Code in `abschlussgrund`, z. B.
`DOKUMENT_NICHT_LESBAR`, `DOKUMENTART_UNKLAR` (weder Rechnung noch Nachweis) oder
`EINGANGSFRIST_UEBERSCHRITTEN`. Team 1 meldet diesen Ausgang allen Teams
(`DOKUMENTENZUORDNUNG_GEMELDET`, OP-011), damit das abgebende Team weiß, was aus seinem Dokument wurde.

Vorschlag (OP-006): Ist ein Dokument unlesbar, fordert Team 1 eine neue Kopie an. Sie behält die
`dokumentId` und ersetzt die Datei.

**Warum Nachweisbedarf, Einreichung und Rückmeldung getrennt sind:** Teamauftrag 6 verlangt, sie
als unterschiedliche fachliche Gegenstände zu führen. So lässt sich später genau sagen, *welche*
Runde *welche* Anlagen hatte und *worauf* die Kasse geantwortet hat.

## 5. Zustände eines Vorgangs

```mermaid
stateDiagram-v2
    [*] --> NEU
    NEU --> IN_BEARBEITUNG
    IN_BEARBEITUNG --> WARTET_AUF_KUNDE
    IN_BEARBEITUNG --> WARTET_AUF_GEGENSTELLE
    WARTET_AUF_KUNDE --> FREIGEGEBEN
    FREIGEGEBEN --> IN_AUSFUEHRUNG
    IN_AUSFUEHRUNG --> WARTET_AUF_GEGENSTELLE
    WARTET_AUF_GEGENSTELLE --> KLAERUNG_ERFORDERLICH
    KLAERUNG_ERFORDERLICH --> IN_BEARBEITUNG
    WARTET_AUF_GEGENSTELLE --> ERFOLGREICH_ABGESCHLOSSEN
    WARTET_AUF_GEGENSTELLE --> ERFOLGLOS_ABGESCHLOSSEN
    IN_BEARBEITUNG --> UEBERGEBEN
    IN_BEARBEITUNG --> ABGEBROCHEN
    ERFOLGREICH_ABGESCHLOSSEN --> [*]
    ERFOLGLOS_ABGESCHLOSSEN --> [*]
    UEBERGEBEN --> [*]
    ABGEBROCHEN --> [*]
```

Die Pfeile zeigen typische Wege, keine erzwungene Reihenfolge: Der Code prüft **nur**, dass aus den
vier Endzuständen (unten) kein Wechsel mehr möglich ist. Welche Übergänge erlaubt sind, steuern die
BPMN-Prozesse.

### 5.1 Bedeutung der Zustände

| Zustand | Bedeutung |
|---|---|
| `NEU` | Vorgang eröffnet, aber noch nicht fachlich eingeordnet |
| `IN_BEARBEITUNG` | Der Prozess führt Aufgaben aus |
| `WARTET_AUF_KUNDE` | Information, Dokument oder Entscheidung des Kunden fehlt |
| `WARTET_AUF_GEGENSTELLE` | Externe Antwort steht aus |
| `FREIGEGEBEN` | Die vorgesehene Handlung darf ausgeführt werden |
| `IN_AUSFUEHRUNG` | Nach außen wirkende Handlung begonnen, noch nicht abgeschlossen |
| `KLAERUNG_ERFORDERLICH` | Standardablauf kann ohne zusätzliche Prüfung nicht weiter |
| `ERFOLGREICH_ABGESCHLOSSEN`, `ERFOLGLOS_ABGESCHLOSSEN`, `UEBERGEBEN`, `ABGEBROCHEN` | Endzustände, kein Wechsel mehr möglich |

## 6. Kennungen

| Kennung | Beispiel | Wer vergibt sie | Wie |
|---|---|---|---|
| Pflegehaushalt | `PH-0001` | Team 1 (Akte) | fortlaufender Zähler |
| Vorgang Team 1 | `VG-T1-0001` | Team 1 | fortlaufender Zähler |
| Vorgang Team 2/3 | `VG-T2-0007`, `VG-T3-0042` | das jeweilige Team | eigener Zähler |
| Dokument | `DK-0001` | Team 1 (Vorschlag, OP-006) | fortlaufender Zähler |
| Prozessinstanz | `PI-T1-0001-01`, beim Dokumenteingang `PI-DK-0001-01` | wer den Prozess startet | Vorgangs- bzw. Dokumentnummer + laufende Nummer |
| Ereignis | `ER-3f2c…` | jeder Sender | UUID, kein zentraler Zähler |
| Korrelation | `KO-9a1b…` | wer eine Anfrage schickt | UUID |

Technisch hat jede Tabelle zusätzlich eine Zahl `id`. Die wird **nie** nach außen gegeben – in
Nachrichten und später in REST stehen nur die lesbaren Kennungen.

## 7. Wie Teams miteinander sprechen: der Ereignisrahmen

Jede Nachricht zwischen Teams hat denselben Rahmen (IP 6.5). Nur `nutzdaten` unterscheidet sich.

> **Stand E-010/E-011:** Die Teams rufen sich synchron per REST auf; diese Aufrufe tragen keinen Rahmen, sondern
> nur die Nutzdaten als flaches JSON (Team 1 → Team 2/3: Fachfelder aus dem Modell; Team 2/3 → Team 1:
> `DokumentUebergabe` an `POST /api/v1/team1/dokumentuebergaben`). Der Rahmen bleibt innerhalb von
> Team 1 (Queue `team1.eingang`, Akte, Klärungsstelle, Ereignisprotokoll): Aus einer Übergabe legt Team 1
> den Rahmen selbst an, `absenderVorgangId` wird dabei zur `vorgangId`. Späte Antworten von Team 2/3 kommen
> dagegen mit Rahmen per REST (`POST /api/v1/team1/antworten`); die `korrelationsId` aus dem Auftrag verbindet sie mit dem
> wartenden Prozess (E-011). Ob das zu IP 6.5 passt: OP-014.

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `ereignisId` | ja | eindeutige ID, vom Sender erzeugt; damit werden Doppelte erkannt |
| `ereignistyp` | ja | eines der 15 gemeinsamen Ereignisse (+ Vorschläge `VORGANGSSTAND_GEAENDERT`, `DOKUMENTENZUORDNUNG_GEMELDET`, `UNTERLAGEN_NICHT_VORHANDEN`) |
| `zeitpunkt` | ja | wann es passiert ist (UTC) |
| `quelle` | ja | wer sendet: `team1-verwaltung`, `team2-material`, `team3-abwesenheit`, `backend-simulator` |
| `pflegehaushaltId` | ja | worum es geht |
| `vorgangId` | ja, mit Ausnahme | Vorgang des **Senders** (siehe Regel unten). Darf nur bei `DOKUMENT_EINGEGANGEN`, `DOKUMENTENZUORDNUNG_GEMELDET` und `UNTERLAGEN_NICHT_VORHANDEN` fehlen – da gibt es noch keinen Vorgang bzw. der Kunde hat keinen; die `dokumentId` (oder `bezugVorgangId`) in den Nutzdaten reicht. |
| `korrelationsId` | nein | nur bei Anfrage/Antwort, verbindet beide |
| `schemaVersion` | ja | Version der Nutzdaten, jetzt `1.0` |
| `nutzdaten` | ja | der eigentliche Inhalt |

**Regel für Vorgangs-IDs (Vorschlag, OP-012):**

- `vorgangId` im Rahmen ist immer der Vorgang **des Senders**. Schickt Team 3, steht dort `VG-T3-…`;
  schickt Team 1, steht dort `VG-T1-…`.
- `bezugVorgangId` in den Nutzdaten ist der Vorgang **der Gegenseite**, falls es ihn gibt.
- Bei der ersten Übergabe eines Dokuments hat Team 1 noch keinen Vorgang. Team 1 legt ihn erst an,
  wenn das Dokument eine neue Rechnung ist, und speichert dann die `vorgangId` des Senders als
  `bezugVorgangId`. Darum bleibt `bezugVorgangId` bei der ersten Übergabe meist leer.
- Einen Vorgang ohne ID gibt es nie: Legt Team 1 einen Vorgang an, vergibt es sofort die `VG-T1-…`;
  alle Ereignisse zu diesem Vorgang tragen sie. Leer bleibt `vorgangId` nur bei Ereignissen zu
  Dokumenten, für die kein Vorgang entsteht (z. B. abgelegter Nachweis, Dublette, nicht lesbar).
- Beim Abschluss geht es umgekehrt: Team 1 schickt `vorgangId = VG-T1-…` und den Vorgang des
  anderen Teams als `bezugVorgangId`.

**Beispiel:** Team 3 übergibt Team 1 einen Liefernachweis zu einem Vorgang, den Team 1 schon kennt
(z. B. weil Team 1 den Nachweis angefordert hat). Bei einer neuen Rechnung wäre `bezugVorgangId` leer.
So legt Team 1 das Ereignis intern ab; per REST schickt Team 3 nur die `DokumentUebergabe`
(`dokumentId`, `pflegehaushaltId`, `herkunft`, `dokumentart`, `bezeichnung`, `bezugVorgangId`,
`absenderVorgangId` = `VG-T3-0042`, `dateiname`).

```json
{
  "ereignisId": "ER-6b0d1f7e-2c4a-4f0e-9a63-1d2e3f4a5b6c",
  "ereignistyp": "RECHNUNG_ODER_NACHWEIS_UEBERGEBEN",
  "zeitpunkt": "2026-12-01T10:15:30Z",
  "quelle": "team3-abwesenheit",
  "pflegehaushaltId": "PH-0001",
  "vorgangId": "VG-T3-0042",
  "korrelationsId": null,
  "schemaVersion": "1.0",
  "nutzdaten": {
    "dokumentId": "DK-0002",
    "herkunft": "TEAM3",
    "dokumentart": "NACHWEIS",
    "bezeichnung": "Liefernachweis",
    "bezugVorgangId": "VG-T1-0001",
    "dateiname": "liefernachweis.pdf"
  }
}
```

**Fertige Nutzdaten-Typen in `shared`:**

| Typ | Für Ereignis | Inhalt |
|---|---|---|
| `DokumentUebergabe` | `RECHNUNG_ODER_NACHWEIS_UEBERGEBEN` | Dokument-ID, Herkunft, Art, Bezeichnung, Bezugsvorgang, Dateiname |
| `VorgangsuebersichtEintrag` | `VORGANG_EROEFFNET`, `VORGANGSSTAND_GEAENDERT` | eine Zeile der gemeinsamen Übersicht: Zustand, nächste Aktion, Frist |
| `Abschlussinformation` | `VORGANG_GESCHLOSSEN` | Endzustand, Grund, Text, Bezugsvorgang, Zeitpunkt |

**Wohin `VORGANG_GESCHLOSSEN` geht (Vorschlag, OP-012):** Die `Abschlussinformation` bekommt
bewusst kein Feld für das Zielteam. `herkunft` passt dafür nicht: Es sagt, woher ein **Dokument**
kam (Upload, Erfassung, Team 2, Team 3), nicht, welches Team am Vorgang beteiligt ist. Ein Vorgang,
der mit einem Upload der Kundin/des Kunden begann, hat gar kein Zielteam. Stattdessen leitet Camel
anhand des Präfixes von `bezugVorgangId` weiter (inhaltsbasiertes Routing):

| `bezugVorgangId` | geht an |
|---|---|
| `VG-T2-…` | Team 2 |
| `VG-T3-…` | Team 3 |
| leer | nur in die gemeinsame Vorgangsübersicht |

Dafür gibt es `Kennungen.teamVon(vorgangId)` (`VG-T3-0042` → `T3`). Die Leistungsart taugt nicht
zum Routen, weil sie nicht eindeutig einem Team gehört.

**Enums:** In JSON, XML, BPMN und DMN steht immer der Konstantenname (`TEAM3`, `NACHWEIS`).
`vonWert()` wandelt ihn zurück und weist unbekannte Werte mit einer klaren Fehlermeldung ab.

Der frühere `Umschlag` ist mit dem Hello-Prozess entfernt (E-009, OP-007).

## 8. Was Team 2 und Team 3 tun müssen

1. **Vorgang melden:** beim Start `VORGANG_EROEFFNET`, bei Änderungen `VORGANGSSTAND_GEAENDERT`,
   jeweils mit einem `VorgangsuebersichtEintrag` als Nutzdaten. Team 1 legt daraus die Zeile in
   `akte_vorgang` an bzw. aktualisiert sie.
2. **Dokumente übergeben:** `RECHNUNG_ODER_NACHWEIS_UEBERGEBEN` mit `DokumentUebergabe`. Im Rahmen
   steht euer eigener Vorgang als `vorgangId`; `bezugVorgangId` nur, wenn ihr den Team-1-Vorgang kennt.
3. **Abschluss melden:** `VORGANG_GESCHLOSSEN` mit `Abschlussinformation`.
4. **Nicht** in `akte_*` schreiben. Eigene Fachdaten (Bestellung, Abwesenheit, Berechtigungen,
   Gegenstellen-Verzeichnis) in eigenen Tabellen `t2_*` / `t3_*`. Diese dürfen auf `akte_ergebnis`
   verweisen, wenn ein Team Ergebnis-Details braucht.
5. Werte von `Freigabeergebnis` (Team 2) und `Antworttyp` (Team 3) prüfen – siehe 9.4.

## 9. Was der Integrationskreis entscheiden muss

| Nr. | Frage | Vorschlag von Team 1 | OP |
|---|---|---|---|
| 9.1 | Wer vergibt `PH` und `DK` für Dokumente anderer Teams? | Team 1 (Akte); Team 2/3 dürfen eine eigene `DK` mitschicken. | OP-006 |
| 9.2 | Ist es in Ordnung, dass `Ereignis` den `Umschlag` ablöst? | Erledigt: `Umschlag` ist mit dem Hello-Prozess entfernt (E-009). | OP-007 |
| 9.3 | Zusätzliches Ereignis `VORGANGSSTAND_GEAENDERT`? | Ja, sonst kann die Übersicht Team 2/3 nicht aktuell zeigen. | OP-008 |
| 9.4 | Werte `Freigabeergebnis` (`FREIGEGEBEN`, `AENDERUNG`, `ABGELEHNT`, `NICHT_BERECHTIGT`, `KEINE_ENTSCHEIDUNG`) und `Antworttyp` (`BESTAETIGUNG`, `TEILRESULTAT`, `ABLEHNUNG`, `RUECKFRAGE`, `NACHFORDERUNG`, `KEINE_ANTWORT`, `UNBEKANNT`) | bitte bestätigen oder korrigieren | OP-009 |
| 9.5 | Wer verschickt Benachrichtigungen an den Kunden (fehlende Unterlagen, Rückfrage, Erinnerung, Abschluss)? Team 1 liefert den Text und erfährt nur, ob der Kunde informiert wurde. Die Unterlagen nennen mal Team 2, mal Team 3. | klären (betrifft dieses Modell nicht direkt) | OP-010 |
| 9.6 | Zwei zusätzliche Ereignistypen, die die Prozesse von Team 1 brauchen: `DOKUMENTENZUORDNUNG_GEMELDET` (Team 1 an alle: was aus einem Dokument ohne neuen Vorgang wurde), `UNTERLAGEN_NICHT_VORHANDEN` (Kundenportal an Team 1). Die Rücknahme einer Einreichung ist kein eigenes Ereignis mehr, sondern ein Kommunikationsauftrag an Team 3 (`auftrag=ruecknahme`, E-010) | Ja, bitte Format und Empfänger bestätigen | OP-011 |
| 9.7 | Bedeutung von `vorgangId` und `bezugVorgangId`: `vorgangId` = Vorgang des Senders, `bezugVorgangId` = Vorgang der Gegenseite; `vorgangId` darf nur bei Ereignissen zu noch nicht zugeordneten Dokumenten fehlen. Routing von `VORGANG_GESCHLOSSEN` am Präfix von `bezugVorgangId` statt über ein neues Feld `herkunft`. | Ja | OP-012 |
| 9.8 | Rahmen zwischen den Teams: REST-Aufrufe ohne Ereignisrahmen (E-010) statt des Rahmens aus IP 6.5; späte Antworten (`ANTWORT_EINGEGANGEN`, `FREIGABE_ERTEILT_ODER_VERWEIGERT`) mit Rahmen und `korrelationsId` per `POST /api/v1/team1/antworten` (E-011) | bitte bestätigen | OP-014 |

## 10. Bewusst (noch) nicht enthalten

- REST-Endpunkte der Akte und der Übersicht
- Anbindung an BPMN (Delegates), Camel-Routen und JMS
- Fachdaten von Team 2 und 3
- Speicherung der Dokumentdateien selbst
- **Aufrufe der Bausteine von Team 2 und Team 3.** An vier Stellen ruft der Erstattungsprozess von
  Team 1 einen Prozessbaustein auf, der fachlich einem anderen Team gehört und heute bei Team 1 nur
  simuliert ist: Freigabe der Einreichung durch die Kundin/den Kunden und Benachrichtigung der
  Kundin/des Kunden (Team 2), Versand an die Pflegekasse und Warten auf deren Antwort mit Nachfassen
  (Team 3). Das sind direkte Aufrufe zwischen Prozessen (BPMN-Call-Activity: Eingabewerte rein,
  Ergebnis raus) in derselben Prozess-Engine, keine Ereignisse zwischen Modulen. Darum stehen sie
  hier weder als Objekt noch als Ereignis. Ihre Ergebnisse speichert Team 1 in der `Einreichung`
  (`freigabe`, `versandStatus`) und in der `Rueckmeldung` (`antwortTyp`,
  `nachfassAnzahl`). Die Prozess-Keys (`T1_Kundenentscheidung`, `T1_KundenInformieren` (im Dokumenteingang bereits
  ersetzt durch die Nachricht `KundeInformieren` an Team 2),
  Einreichung und Rücknahme gehen als Kommunikationsauftrag per Serviceaufgabe an Team 3) und ihre Ein- und Ausgaben stimmt Team 1 direkt
  mit Team 2 bzw. Team 3 ab. Einzige Stelle mit echter Nachricht: Im Versandbaustein geht die
  Einreichung per JMS an die Pflegekasse; wer diese Queue und das Camel-Routing baut, ist noch offen.

## 11. Wo was im Code liegt

| Bereich | Paket / Datei |
|---|---|
| Ereignisrahmen, Ereignistypen | `shared` · `de.thi.pflegebackoffice.shared.nachricht` (`Ereignis`, `Ereignistyp`) |
| Gemeinsame Enums, Nutzdaten, Kennungsformate | `shared` · `de.thi.pflegebackoffice.shared.fachmodell` |
| Gemeinsame Akte | `team1-verwaltung` · `de.thi.pflegebackoffice.team1.akte` |
| Team-1-Erstattung | `team1-verwaltung` · `de.thi.pflegebackoffice.team1.` `vorgang`, `nachweis`, `anforderung`, `einreichung`, `abgleich` |
| Test der Leitgeschichte | `app/src/test/.../GeschaeftsobjekteTest.java` |
<!-- KI-GENERIERT ENDE (Claude, Anthropic) -->
