<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude Code, Anthropic)
-->
<!-- KI-GENERIERT START (Claude Code, Anthropic) -->
# Testanleitung: REST zwischen Team 1 und Team 2/3 (E-010, E-011)

Schritt für Schritt von Hand prüfen, ob der synchrone Weg zwischen den Teams funktioniert:

- **Team 2/3 → Team 1:** `POST /api/v1/team1/dokumentuebergaben` (Rechnung oder Nachweis übergeben)
- **Team 1 → Team 2/3:** die BPMN-Modelle rufen die Mocks auf (`/api/v1/team2/…`, `/api/v1/team3/…`);
  was dort ankam, zeigt `GET /api/v1/team2/mock/aufrufe` bzw. `GET /api/v1/team3/mock/aufrufe`.
- **Team 2/3 → Team 1, späte Antwort:** REST-Rückruf `POST /api/v1/team1/antworten`, korreliert über
  `korrelationsId` (E-011). Automatisch geprüft in `EinreichenAntwortTest` und `KundenentscheidungTest`.

Dieselben Fälle prüfen die automatischen Tests in `app/src/test/java/de/thi/pflegebackoffice/app/Team1DokumenteingangTest.java`
(Abschnitt „POST /api/v1/team1/dokumentuebergaben“):

```bash
docker compose up -d
./mvnw test -pl app -am -Dtest=Team1DokumenteingangTest -Dsurefire.failIfNoSpecifiedTests=false
```

## 0. Vorbereitung

### 0.1 Frische Umgebung starten

Die Fälle verwenden die Beispieldokumente `DK-0001` … `DK-0005` aus `beispieldaten/dokumente/` (die
KI-Erkennung liest die Datei zur `dokumentId`). Gibt es diese Dokumentnummern schon in der Datenbank,
antwortet Team 1 mit `409`. Liegt ein Dokument schon in der Akte (z. B. `DK-0001` aus einem früheren
Upload), endet der Eingang zwar, aber Team 1 eröffnet **keinen** zweiten Vorgang („bereits übergeben“).
Deshalb mit leerer Datenbank beginnen oder statt `DK-000x` unbenutzte Nummern nehmen (z. B. `DK-7…`).
Die KI-Erkennung braucht Ollama; läuft es nicht, liefert sie `NICHT_VERFUEGBAR` und die Daten werden
von Hand erfasst (wie unten). Für diese Tests reicht das.

> `docker compose down -v` **löscht alle lokalen Daten** (MySQL und ActiveMQ).

```bash
docker compose --profile ui down -v
docker compose --profile ui up -d     # MySQL, ActiveMQ und CIB-seven-Oberfläche (Port 8090)
./mvnw quarkus:dev                    # in einem eigenen Terminal; legt beim Start die Tabellen an
```

Benutzeraufgaben schließen wir über die REST-API der Oberfläche ab (`http://localhost:8090/engine-rest`,
ohne Anmeldung, siehe README). Ausgeführt wird trotzdem alles in Quarkus: Nach der Aufgabe folgt in den
Modellen immer ein asynchroner Schritt, den der Job-Executor von Quarkus übernimmt. Ohne laufendes
`quarkus:dev` bewegt sich kein Prozess.

Hilfsvariablen für die Befehle unten (Shell mit `curl` und `jq`):

```bash
API=http://localhost:8080/api/v1
ENGINE=http://localhost:8090/engine-rest
```

### 0.2 Testdaten: Pflegehaushalt anlegen

Es gibt (noch) keinen Endpunkt zum Anlegen eines Haushalts. Deshalb per SQL, nachdem Quarkus einmal
gestartet ist (legt die Tabellen an). Das Passwort liest der Befehl aus der Umgebung des MySQL-Containers,
ein Terminal braucht er nicht (geht auch mit `!` in Claude Code):

```bash
docker exec -i pflege-mysql sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u pflege pflege_backoffice' <<'SQL'
-- Haushalt Bergmann (passt zu den Beispieldokumenten). Hohe ids, damit sie nicht mit den
-- von Hibernate vergebenen ids zusammenstossen.
INSERT INTO akte_pflegehaushalt (id, erstelltAm, geaendertAm, pflegehaushaltId, bezeichnung, pflegekasse)
  VALUES (900001, NOW(), NOW(), 'PH-0001', 'Haushalt Bergmann', 'Pflegekasse Muster');
INSERT INTO akte_person (id, erstelltAm, geaendertAm, pflegehaushalt_id, anzeigename, rolle)
  VALUES (900001, NOW(), NOW(), 900001, 'Erika Bergmann', 'PFLEGEBEDUERFTIGE_PERSON');
SQL
```

SQL-Abfragen in den Fällen unten gehen genauso (`SELECT …` zwischen die `SQL`-Zeilen).

### 0.3 Testdaten im Überblick

| Testdatum | Wert | Wofür |
|---|---|---|
| Pflegehaushalt | `PH-0001` „Haushalt Bergmann“, Person Erika Bergmann | alle Fälle |
| Vorgang von Team 3 | `VG-T3-0042` | Absendervorgang in Fall 1 |
| `DK-0002` | Nachweis, Pflegedienst Sonnenschein GmbH, 30.11.2026 | Fall 1: Nachweis von Team 3 |
| `DK-0001` | Rechnung, Pflegedienst Sonnenschein GmbH, 28.11.2026, 124,50 € | Fall 2: Rechnung von Team 2 |
| `DK-0005` | unlesbares Foto (KI: `NICHT_MASCHINENLESBAR`) | Fall 4: Kopie anfordern |
| `DK-0003` | wird nie übergeben | Fall 5: ungültige Anfragen |

### 0.4 Wiederkehrende Befehle

```bash
# Offene Aufgabe "Dokumentdaten erfassen" zu einem Dokument
erfassen_id() { curl -s "$ENGINE/task?taskDefinitionKey=Erfassen&processVariables=dokumentId_eq_$1" | jq -r '.[0].id'; }

# Was Team 1 bei den Mocks aufgerufen hat (nur die Aufrufe zu einem Dokument)
team2() { curl -s "$API/team2/mock/aufrufe" | jq --arg d "$1" '[.[] | select(.rumpf.dokumentId == $d)]'; }
team3() { curl -s "$API/team3/mock/aufrufe" | jq --arg d "$1" '[.[] | select(.rumpf.dokumentId == $d)]'; }

# Laeuft der Dokumenteingang zu einem Dokument noch? (leere Liste = beendet oder nie gestartet)
eingang() { curl -s "$ENGINE/process-instance?processDefinitionKey=T1_Dokumenteingang&businessKey=$1" | jq '[.[] | {id, ended}]'; }
```

## Fall 1: Nachweis von Team 3 mit Absendervorgang

Prüft: Übergabe ohne Ereignisrahmen, `herkunft` als Absender, `absenderVorgangId`, Protokoll, Meldung an
beide Teams.

**Schritt 1: Team 3 übergibt den Nachweis**

```bash
curl -i -X POST "$API/team1/dokumentuebergaben" -H 'Content-Type: application/json' -d '{
  "dokumentId": "DK-0002",
  "pflegehaushaltId": "PH-0001",
  "herkunft": "TEAM3",
  "dokumentart": "NACHWEIS",
  "bezeichnung": "Leistungsnachweis November",
  "absenderVorgangId": "VG-T3-0042",
  "dateiname": "DK-0002.pdf"
}'
```

Erwartet: `HTTP/1.1 200`, Rumpf `{"dokumentId":"DK-0002"}`. Der Eingang läuft schon, wenn die Antwort
kommt: `eingang DK-0002` zeigt eine Instanz.

**Schritt 2: Ereignisprotokoll prüfen** (MySQL)

```sql
SELECT ereignisId, ereignistyp, quelle, vorgangId FROM akte_ereignis WHERE pflegehaushaltId = 'PH-0001';
```

Erwartet: eine Zeile `ER-…`, `RECHNUNG_ODER_NACHWEIS_UEBERGEBEN`, `team3-abwesenheit`, `VG-T3-0042`.
Team 1 hat den Rahmen selbst angelegt.

**Schritt 3: Dokumentdaten erfassen** (die KI hat einen Vorschlag gemacht; wir bestätigen ihn)

```bash
curl -i -X POST "$ENGINE/task/$(erfassen_id DK-0002)/complete" -H 'Content-Type: application/json' -d '{"variables": {
  "lesbar":             {"value": true,  "type": "Boolean"},
  "dokumentart":        {"value": "NACHWEIS", "type": "String"},
  "absender":           {"value": "Pflegedienst Sonnenschein GmbH", "type": "String"},
  "datum":              {"value": "2026-11-30", "type": "String"},
  "betragCent":         {"value": 0, "type": "Long"},
  "zeitraum":           {"value": "11/2026", "type": "String"},
  "bezugsperson":       {"value": "Erika Bergmann", "type": "String"},
  "leistungsart":       {"value": "ENTLASTUNGSLEISTUNG", "type": "String"},
  "nachweisBeigefuegt": {"value": false, "type": "Boolean"}
}}'
```

Erwartet: `HTTP/1.1 204`. Nach wenigen Sekunden ist der Eingang beendet (`eingang DK-0002` → `[]`).

**Schritt 4: Aufrufe bei Team 2 und Team 3 prüfen**

```bash
team2 DK-0002
team3 DK-0002
```

Erwartet:

| Mock | Pfad | wichtige Felder |
|---|---|---|
| Team 2 | `/benachrichtigungen` | `anlass` = `EINGANG_ABGESCHLOSSEN`, `abschlussgrund` = `NACHWEIS_ABGELEGT` |
| Team 2 | `/meldungen` | `ereignistyp` = `DOKUMENTENZUORDNUNG_GEMELDET`, `abschlussgrund` = `NACHWEIS_ABGELEGT` |
| Team 3 | `/meldungen` | wie bei Team 2 (eigene Serviceaufgabe je Team) |

## Fall 2: Rechnung von Team 2 eröffnet einen Vorgang

Prüft: Übergabe von Team 2, neuer Vorgang, Meldung `VORGANG_EROEFFNET` an beide Teams.

**Schritt 1: Team 2 übergibt die Rechnung**

```bash
curl -i -X POST "$API/team1/dokumentuebergaben" -H 'Content-Type: application/json' -d '{
  "dokumentId": "DK-0001",
  "pflegehaushaltId": "PH-0001",
  "herkunft": "TEAM2",
  "dokumentart": "RECHNUNG",
  "bezeichnung": "Rechnung Entlastungsleistung November",
  "dateiname": "DK-0001.pdf"
}'
```

Erwartet: `200`, `{"dokumentId":"DK-0001"}`.

**Schritt 2: Dokumentdaten erfassen**

```bash
curl -i -X POST "$ENGINE/task/$(erfassen_id DK-0001)/complete" -H 'Content-Type: application/json' -d '{"variables": {
  "lesbar":             {"value": true,  "type": "Boolean"},
  "dokumentart":        {"value": "RECHNUNG", "type": "String"},
  "absender":           {"value": "Pflegedienst Sonnenschein GmbH", "type": "String"},
  "datum":              {"value": "2026-11-28", "type": "String"},
  "betragCent":         {"value": 12450, "type": "Long"},
  "zeitraum":           {"value": "11/2026", "type": "String"},
  "bezugsperson":       {"value": "Erika Bergmann", "type": "String"},
  "leistungsart":       {"value": "ENTLASTUNGSLEISTUNG", "type": "String"},
  "nachweisBeigefuegt": {"value": false, "type": "Boolean"}
}}'
```

**Schritt 3: Vorgang und Meldungen prüfen**

```sql
SELECT d.dokumentId, v.vorgangId, v.zustand FROM akte_dokument d JOIN akte_vorgang v ON v.id = d.vorgang_id
WHERE d.dokumentId = 'DK-0001';
```

Erwartet: ein Vorgang `VG-T1-0001`, Zustand `NEU`.

```bash
curl -s "$ENGINE/history/activity-instance?activityId=EroeffnetTeam3&finished=true" | jq length
```

Erwartet: `1` (bei Fall 4 dann `2`). `VORGANG_EROEFFNET` geht mit Ereignisrahmen an
`POST /api/v1/team2|team3/vorgaenge/eroeffnet`; diese Platzhalter merken sich nichts, sie schreiben nur eine Zeile
ins Quarkus-Log („Team 2 (Platzhalter): VORGANG_EROEFFNET fuer Vorgang VG-T1-0001“).
Danach startet `T1_RechnungErstattung` (im Cockpit sichtbar); die weiteren Schritte gehören nicht mehr
zu diesem Test.

## Fall 3: Dieselbe Übergabe noch einmal

Prüft: Wiederholte Aufrufe (z. B. nach einer Zeitüberschreitung beim Aufrufer). Ohne `ereignisId` des
Senders erkennt Team 1 sie an der `dokumentId` (OP-014).

**Schritt 1: Nachweis aus Fall 1 noch einmal übergeben** (Eingang ist beendet)

```bash
curl -i -X POST "$API/team1/dokumentuebergaben" -H 'Content-Type: application/json' \
  -d '{"dokumentId":"DK-0002","pflegehaushaltId":"PH-0001","herkunft":"TEAM3","dokumentart":"NACHWEIS"}'
```

Erwartet: `409`, `application/problem+json` mit `"type"` auf `…/konflikt` und `detail`
„Der Eingang fuer Dokument DK-0002 ist schon abgeschlossen.“

**Schritt 2: Übergabe, während der Eingang noch läuft**

```bash
for i in 1 2; do
  curl -s -o /dev/null -w "%{http_code}\n" -X POST "$API/team1/dokumentuebergaben" -H 'Content-Type: application/json' \
    -d '{"dokumentId":"DK-0004","pflegehaushaltId":"PH-0001","herkunft":"TEAM2","dokumentart":"RECHNUNG"}'
done
```

Erwartet: `200`, dann `409` („… laeuft schon ein Eingang, der keine neue Kopie angefordert hat.“).
`eingang DK-0004` zeigt genau eine Instanz; in `akte_ereignis` steht `DK-0004` nur einmal.
Der Eingang von `DK-0004` wartet danach auf „Dokumentdaten erfassen“; er stört die weiteren Fälle nicht.

## Fall 4: Unlesbares Dokument, Team 2 liefert die Kopie nach

Prüft: Eine zweite Übergabe mit derselben `dokumentId` ist die angeforderte neue Kopie und setzt den
wartenden Eingang fort (kein `409`, kein zweiter Eingang).

**Schritt 1: Team 2 übergibt das unlesbare Foto**

```bash
curl -i -X POST "$API/team1/dokumentuebergaben" -H 'Content-Type: application/json' \
  -d '{"dokumentId":"DK-0005","pflegehaushaltId":"PH-0001","herkunft":"TEAM2","dokumentart":"RECHNUNG","dateiname":"DK-0005.jpg"}'
```

> Seit `Erfassen` `camunda:asyncAfter` hat, rechnet Quarkus das Gateway nach der Aufgabe (vorher scheiterte
> „unlesbar“ über `engine-rest` mit „Cannot resolve identifier 'team1Vorgaben'“).

**Schritt 2: Als unlesbar erfassen**

```bash
curl -i -X POST "$ENGINE/task/$(erfassen_id DK-0005)/complete" -H 'Content-Type: application/json' -d '{"variables": {
  "lesbar":             {"value": false, "type": "Boolean"},
  "dokumentart":        {"value": "RECHNUNG", "type": "String"},
  "absender":           {"value": "", "type": "String"},
  "datum":              {"value": "", "type": "String"},
  "betragCent":         {"value": 0, "type": "Long"},
  "zeitraum":           {"value": "", "type": "String"},
  "bezugsperson":       {"value": "Erika Bergmann", "type": "String"},
  "leistungsart":       {"value": "ENTLASTUNGSLEISTUNG", "type": "String"},
  "nachweisBeigefuegt": {"value": false, "type": "Boolean"}
}}'
```

Erwartet: Der Eingang fordert eine Kopie an. `team2 DK-0005` zeigt `/benachrichtigungen` mit
`anlass` = `ANFORDERUNG`. Im Cockpit wartet `T1_InformationAnfordern` auf „Unterlagen eingegangen“.

**Schritt 3: Team 2 übergibt die Kopie** (gleiche Dokumentnummer)

```bash
curl -i -X POST "$API/team1/dokumentuebergaben" -H 'Content-Type: application/json' \
  -d '{"dokumentId":"DK-0005","pflegehaushaltId":"PH-0001","herkunft":"TEAM2","dokumentart":"RECHNUNG","dateiname":"DK-0005-neu.pdf"}'
```

Erwartet: `200`. Es gibt wieder eine Aufgabe „Dokumentdaten erfassen“ (`erfassen_id DK-0005` liefert
eine neue id), `eingang DK-0005` zeigt weiterhin genau eine Instanz.

**Schritt 4: Kopie erfassen.** Andere Rechnungsdaten als in Fall 2 eintragen (sonst erkennt die Akte
zu Recht eine Dublette von `DK-0001`, denn `DK-0005` ist ein Foto davon):

```bash
curl -i -X POST "$ENGINE/task/$(erfassen_id DK-0005)/complete" -H 'Content-Type: application/json' -d '{"variables": {
  "lesbar":             {"value": true,  "type": "Boolean"},
  "dokumentart":        {"value": "RECHNUNG", "type": "String"},
  "absender":           {"value": "Sanitaetshaus Lindner", "type": "String"},
  "datum":              {"value": "2026-12-03", "type": "String"},
  "betragCent":         {"value": 3980, "type": "Long"},
  "zeitraum":           {"value": "12/2026", "type": "String"},
  "bezugsperson":       {"value": "Erika Bergmann", "type": "String"},
  "leistungsart":       {"value": "PFLEGEHILFSMITTEL", "type": "String"},
  "nachweisBeigefuegt": {"value": false, "type": "Boolean"}
}}'
```

Erwartet: neuer Vorgang `VG-T1-0002`, „Eroeffnung an Team 3 senden“ abgeschlossen (wie in Fall 2).

Variante: Die Kopie kommt, **bevor** das Dokument als unlesbar erfasst wurde (Schritt 3 vor Schritt 2):
`409`, weil der Eingang noch keine Kopie angefordert hat.

## Fall 6: Kundenentscheidung und Einreichung, Antworten kommen später per REST-Rückruf (E-011)

Prüft: Die REST-Aufträge an Team 2 (Kundenentscheidung) und Team 3 (Einreichung) werden nur bestätigt.
`T1_Kundenentscheidung` und danach `T1_Einreichen` warten je an einem ereignisbasierten Gateway, bis der Mock
nach 5 s `POST /api/v1/team1/antworten` mit der `korrelationsId` aufruft.

**Schritt 1: Vorgang aus Fall 2** (`VG-T1-…`). Aufgabe „Ziel und Gegenstelle festlegen“ abschließen:

```bash
VG=VG-T1-0001   # Vorgang aus Fall 2
TASK=$(curl -s "$ENGINE/task?taskDefinitionKey=Ziel&processVariables=vorgangId_eq_$VG" | jq -r '.[0].id')
curl -i -X POST "$ENGINE/task/$TASK/complete" -H 'Content-Type: application/json' -d '{"variables": {
  "leistungsart":       {"value": "PFLEGEHILFSMITTEL", "type": "String"},
  "betragCent":         {"value": 12450, "type": "Long"},
  "erwartetesErgebnis": {"value": "ERSTATTUNG", "type": "String"},
  "gegenstelle":        {"value": "Pflegekasse Muster", "type": "String"},
  "uebermittlungsweg":  {"value": "SIMULIERT_JMS", "type": "String"}
}}'
```

`PFLEGEHILFSMITTEL` braucht keinen Nachweis. Danach läuft `T1_Kundenentscheidung` ohne weitere Aufgabe an.

**Schritt 2: Kundenentscheidung bei Team 2**

```bash
curl -s "$API/team2/mock/aufrufe" | jq --arg v "$VG" '[.[] | select(.pfad == "/kundenentscheidungen" and .rumpf.vorgangId == $v) | .rumpf.korrelationsId]'
```

Erwartet: eine `KO-…`; das Cockpit zeigt `T1_Kundenentscheidung` am Gateway „Warten auf Kundenentscheidung“.
Nach ca. 5 s steht `FREIGABE_ERTEILT_ODER_VERWEIGERT` (`quelle` = `team2-material`) im Ereignisprotokoll,
die Einreichung hat `freigabe` = `FREIGEGEBEN`, und `T1_Einreichen` läuft an.

**Schritt 3: Auftrag an Team 3 und Warten**

```bash
curl -s "$API/team3/mock/aufrufe" | jq --arg v "$VG" '[.[] | select(.rumpf.vorgangId == $v and .rumpf.auftrag == "einreichung") | .rumpf.korrelationsId]'
```

Erwartet: eine `KO-…`. Direkt danach zeigt das Cockpit `T1_Einreichen` am Gateway „Auf Antwort warten“
(Nachricht `AntwortEingegangen` und Timer „Antwortwartezeit abgelaufen“).

**Schritt 4: Antwort nach ca. 5 s**

```sql
SELECT ereignistyp, quelle, korrelationsId FROM akte_ereignis WHERE ereignistyp = 'ANTWORT_EINGEGANGEN';
```

Erwartet: eine Zeile mit der `KO-…` aus Schritt 2, `quelle` = `team3-abwesenheit`. `T1_Einreichen` ist
weitergelaufen; offen ist „Ergebnis festhalten“ (`Festhalten`, Gruppe `backoffice`).

**Variante „Gegenstelle antwortet nie“:** mit `-Dpflege.team3.mock.antwort-verzoegerung-s=-1` starten. Das
Modell bleibt am Gateway; den Timer im Cockpit (Job) ausführen oder `pflege.team1.vorgaben.antwort-wartezeit`
kurz setzen (z. B. `PT1M`). Erwartet: `antwortTyp` = `KEINE_ANTWORT`, Aufgabe „Klärung durch Prüfstelle“.

**Variante „Kunde lehnt ab“:** mit `-Dpflege.team2.mock.freigabe=ABGELEHNT` starten. Erwartet: keine
Einreichung an Team 3, Vorgang `ABGEBROCHEN` mit `abschlussgrund` = `FREIGABE_VERWEIGERT`. Ohne Entscheidung
(`-Dpflege.team2.mock.freigabe-verzoegerung-s=-1`, Timer ausführen): `FREIGABE_FRIST_ABGELAUFEN`.

**Fehlerfälle des Rückrufs:**

```bash
ANTWORT='{"ereignisId":"ER-test-1","ereignistyp":"ANTWORT_EINGEGANGEN","zeitpunkt":"2026-12-16T12:00:00Z",
 "quelle":"team3-abwesenheit","pflegehaushaltId":"PH-0001","vorgangId":"VG-T3-9001","korrelationsId":"KO-unbekannt",
 "schemaVersion":"1.0","nutzdaten":{"antwortTyp":"BESTAETIGUNG","text":"Test","nachfassAnzahl":0}}'
curl -i -X POST "$API/team1/antworten" -H 'Content-Type: application/json' -d "$ANTWORT"
```

| Änderung am Rumpf | Erwartet |
|---|---|
| wie oben (`KO-unbekannt`) | `409`, kein Prozess wartet |
| ohne `korrelationsId` | `400` `ungueltige-antwort` |
| `quelle` = `team2-material` | `400` `falsche-quelle` |
| `ereignistyp` = `DOKUMENT_EINGEGANGEN` | `400` `falscher-ereignistyp` |
| gleiche `ereignisId` wie eine zugestellte Antwort | `200`, wird übersprungen |

## Fall 5: Ungültige Übergaben

Prüft: Validierung. Jede Anfrage muss mit `400` (`application/problem+json`) abgewiesen werden, und es
darf kein Eingang für `DK-0003` entstehen. Die Spalte „`type` endet auf“ nennt den erwarteten Fehlercode;
Stand des Testlaufs vom 2026-12-16; bei unlesbarem JSON fängt Quarkus den Fehler vor unserem Mapper ab.

| # | Rumpf | `type` endet auf |
|---|---|---|
| 5.1 | `{"pflegehaushaltId":"PH-0001","herkunft":"TEAM2","dokumentart":"RECHNUNG"}` (ohne `dokumentId`) | `validierung`, Verletzung bei `dokumentId` |
| 5.2 | `{"dokumentId":"DK-0003","herkunft":"TEAM2","dokumentart":"RECHNUNG"}` (ohne `pflegehaushaltId`) | `validierung` |
| 5.3 | `{"dokumentId":"DK-0003","pflegehaushaltId":" ","herkunft":"TEAM2","dokumentart":"RECHNUNG"}` | `validierung` (leer zählt als fehlend) |
| 5.4 | `{"dokumentId":"DK-0003","pflegehaushaltId":"PH-0001","dokumentart":"RECHNUNG"}` (ohne `herkunft`) | `validierung` |
| 5.5 | `{"dokumentId":"DK-0003","pflegehaushaltId":"PH-0001","herkunft":"TEAM2"}` (ohne `dokumentart`) | `validierung` |
| 5.6 | `{"dokumentId":"DK-0003","pflegehaushaltId":"PH-0001","herkunft":"UPLOAD","dokumentart":"RECHNUNG"}` | `falsche-herkunft` (nur `TEAM2`, `TEAM3`) |
| 5.7 | `{"dokumentId":"DK-0003","pflegehaushaltId":"PH-0001","herkunft":"TEAM9","dokumentart":"RECHNUNG"}` | `400` ohne Problem-Rumpf (Quarkus lehnt den Enum-Wert vor dem Mapper ab) |
| 5.8 | `{"dokumentId":"DK-0003","pflegehaushaltId":"PH-0001","herkunft":"TEAM2","dokumentart":"BRIEF"}` | `400` ohne Problem-Rumpf |
| 5.9 | `{"dokumentId":"DK-0003",` (abgeschnitten) | `http-400` |
| 5.10 | leerer Rumpf | `validierung` |

```bash
curl -i -X POST "$API/team1/dokumentuebergaben" -H 'Content-Type: application/json' -d '<Rumpf aus der Tabelle>'
eingang DK-0003      # danach: []
```

Bekannte Grenze: Einen `pflegehaushaltId`, den es nicht gibt (z. B. `PH-9999`), weist der Endpunkt
**nicht** ab. Der Eingang startet, und die Akte findet keinen Haushalt; „Zuordnung klären“ landet bei der
Sachbearbeitung.

## Optional: Antworten der Mocks ändern

Die Mocks antworten sofort und standardmäßig positiv. Für andere Wege beim Start setzen, z. B.:

```bash
./mvnw quarkus:dev -Dpflege.team2.mock.freigabe=ABGELEHNT -Dpflege.team3.mock.antwort-typ=RUECKFRAGE
```

`pflege.team3.mock.antwort-typ` wirkt auf die Einreichung (`T1_Einreichen`), `pflege.team2.mock.freigabe`
auf die Kundenentscheidung (`T1_Kundenentscheidung`; `FREIGEGEBEN`, `AENDERUNG`, `ABGELEHNT`, `NICHT_BERECHTIGT`).

## Ergebnis des Testlaufs (2026-12-16, frische Datenbank)

| Fall | Ergebnis |
|---|---|
| 1 Nachweis von Team 3 | ✅ Eingang beendet, Benachrichtigung und Meldung an Team 2/3 |
| 2 Rechnung von Team 2 | ✅ `VG-T1-0001`, `VORGANG_EROEFFNET` an Team 2/3 (damals noch über `/meldungen`) |
| 3 Wiederholte Übergabe | ✅ `409` nach dem Ende, `200`/`409` während des Eingangs |
| 4 Unlesbar, dann Kopie | ✅ über `engine-rest` (seit `asyncAfter`), `VG-T1-0002` |
| 5 Ungültige Übergaben | ✅ alle zehn `400`, kein Eingang |
| 6 Einreichung, Antwort (damals noch über die Queue) | ✅ Gateway 5 s gewartet, `BESTAETIGUNG` über `korrelationsId`, weiter zu „Ergebnis festhalten“; mit REST-Rückruf und Kundenentscheidung noch nicht von Hand wiederholt |

Nicht von Hand geprüft (nur automatisch, `EinreichenAntwortTest`, `KundenentscheidungTest`): Timer-Varianten,
Ablehnung und die Fehlerfälle des Rückrufs.

## Aufräumen

```bash
docker compose --profile ui down -v      # löscht alle Testdaten
```
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
