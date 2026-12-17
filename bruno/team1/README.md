<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude Code, Anthropic)
-->
<!-- KI-GENERIERT START (Claude Code, Anthropic) -->
# Bruno-Collection Team 1: Verwaltung und Erstattung

Ordner in [Bruno](https://www.usebruno.com/) öffnen (*Open Collection* → `bruno/team1`) und die Umgebung
**lokal** wählen.

## Was die Collection enthält

Nur die Endpunkte, die von außen aufgerufen werden:

| Endpunkt | Aufrufer | Ereignis |
|---|---|---|
| `POST /api/v1/team1/dokumente` | Kundenportal (Upload), Posteingang (Erfassung) | `DOKUMENT_EINGEGANGEN` |
| `POST /api/v1/team1/unterlagen-nicht-vorhanden` | Kundenportal | `UNTERLAGEN_NICHT_VORHANDEN` |
| `POST /api/v1/team1/dokumentuebergaben` | Team 2 / Team 3 (synchron, E-010) | `RECHNUNG_ODER_NACHWEIS_UEBERGEBEN` |
| `GET /api/v1/team2/mock/aufrufe`, `GET /api/v1/team3/mock/aufrufe` | nur zum Nachsehen: was Team 1 an die Mocks geschickt hat | – |

Die Endpunkte, die die BPMN-Modelle per `http-connector` aufrufen (`/akte/...`, `/vorgaenge/...`,
`/eingang/...`, `/aufgaben/...`), fehlen bewusst: Externe Systeme rufen sie nicht direkt auf. Sie stehen in
der Swagger UI (<http://localhost:8080/q/swagger-ui>).

`/dokumente` und `/unterlagen-nicht-vorhanden` prüfen das Ereignis, legen es in die Queue `team1.eingang`
und antworten `202 Accepted`. `/dokumentuebergaben` korreliert synchron und antwortet `200` oder `409`.
Antworten von Team 2/3 (Kundenentscheidung, Kasse) braucht niemand zu simulieren: Die Mocks rufen nach
5 s selbst `POST /api/v1/team1/antworten` auf (E-011; `200`, `400` oder `409`, wenn kein Prozess wartet).
Ob Camel ein Ereignis aus der Queue verarbeiten konnte, sieht die `202`-Antwort nicht: Nicht verarbeitbare
Ereignisse (z. B. kein wartender Prozess) liegen in `team1.eingang.fehler`.

`ereignisId` (`ER-<UUID>`) und `zeitpunkt` erzeugt das Skript der Collection bei jeder Anfrage neu. Die
Anfragen, die ein neues Dokument hochladen, erzeugen eine neue `dokumentId` (`DK-xxxxxx`) als
Laufzeitvariable; die Folgeanfragen verwenden sie weiter. `vorgangId` trägt man von Hand in die Umgebung ein.

## Voraussetzungen

1. Infrastruktur mit Tasklist und phpMyAdmin: `docker compose --profile ui --profile db up -d`
2. Anwendung: `./mvnw quarkus:dev`. Ollama ist nicht nötig: Zu den erzeugten `DK-xxxxxx` gibt es keine
   PDF-Datei, die Erkennung meldet sofort `NICHT_VERFUEGBAR` und man erfasst die Daten in der Tasklist.
3. Tasklist <http://localhost:8090/camunda/app/>: beim ersten Aufruf einen Admin anlegen, in *Admin* die
   Gruppe `backoffice` anlegen und den Benutzer aufnehmen. In der Tasklist einen Filter anlegen, falls
   keiner da ist (z. B. Kandidatengruppe `backoffice`).
4. Haushalt `PH-0001` in der Akte (einmalig, phpMyAdmin <http://localhost:8091>, Datenbank
   `pflege_backoffice`). Die Anwendung legt keine Stammdaten an; ohne Haushalt findet die Zuordnung nichts
   und es kommt zusätzlich die Aufgabe *Zuordnung klären*.

   ```sql
   -- Haushalt anlegen (wird übersprungen, wenn PH-0001 schon existiert)
   INSERT IGNORE INTO akte_pflegehaushalt (id, erstellt_am, geaendert_am, pflegehaushalt_id, bezeichnung, pflegekasse)
   VALUES (900001, NOW(6), NOW(6), 'PH-0001', 'Haushalt Bergmann (synthetisch)', 'Pflegekasse Musterstadt');
   -- Pflegekasse nachtragen, falls der Haushalt ohne angelegt wurde (Vorschlag für die Gegenstelle)
   UPDATE akte_pflegehaushalt SET pflegekasse = 'Pflegekasse Musterstadt', geaendert_am = NOW(6)
   WHERE pflegehaushalt_id = 'PH-0001' AND pflegekasse IS NULL;
   -- Bezugsperson, falls sie fehlt
   INSERT INTO akte_person (id, erstellt_am, geaendert_am, pflegehaushalt_id, anzeigename, rolle)
   SELECT 900001, NOW(6), NOW(6), h.id, 'Erika Bergmann', 'PFLEGEBEDUERFTIGE_PERSON'
   FROM akte_pflegehaushalt h
   WHERE h.pflegehaushalt_id = 'PH-0001'
     AND NOT EXISTS (SELECT 1 FROM akte_person p WHERE p.pflegehaushalt_id = h.id AND p.anzeigename = 'Erika Bergmann');
   ```

   Prüfen: `SELECT * FROM akte_pflegehaushalt WHERE pflegehaushalt_id = 'PH-0001';`

   Die Tabellen legt Hibernate beim ersten Start der Anwendung an. Die hohe `id` kollidiert nicht mit den
   Kennungen, die Hibernate selbst vergibt. Die Person ist nur für die Suche über den Namen nötig; der
   Upload nennt `pflegehaushaltId` direkt.

## Happy Path: Rechnung bis zur Erstattung

Eine Rechnung über Pflegehilfsmittel (braucht laut `T1_Nachweisbedarf` keinen Nachweis) geht ein, wird
eingereicht, die Kasse bestätigt, der Vorgang endet `ERFOLGREICH_ABGESCHLOSSEN`.

| # | Wo | Was | Ergebnis |
|---|---|---|---|
| 1 | Bruno | **1 Happy Path → Rechnung hochladen** | 202; `T1_Dokumenteingang` startet (Business Key = `dokumentId`) |
| 2 | Tasklist | *Dokumentdaten erfassen* (Werte unten) | Zuordnung `EINDEUTIG`, `T1_RechnungErstattung` startet, Vorgang `VG-T1-…` eröffnet |
| 3 | Tasklist | *Bearbeitungsziel und Gegenstelle festlegen* (Werte unten) | kein Nachweis nötig; Kundenentscheidung bei Team 2 (Mock gibt nach 5 s frei), dann Kommunikationsauftrag an Team 3, Vorgang `WARTET_AUF_GEGENSTELLE` |
| 4 | phpMyAdmin | `vorgangId` nachschlagen (SQL unten), in Umgebung **lokal** eintragen | |
| 5 | Bruno | **1 Happy Path → Antwort der Kasse abwarten** | Team 3 hat den Auftrag (ca. 5 s nach Schritt 3, nach der Freigabe); 5 s später geht *Antwort der Kasse abwarten* von selbst weiter |
| 6 | Tasklist | *Ergebnis festhalten* (Werte unten) | DMN `T1_ErgebnisAbgleich` = `ENTSPRICHT`, Vorgang wird geschlossen |
| 7 | phpMyAdmin / ActiveMQ | Ergebnis prüfen | Vorgang `ERFOLGREICH_ABGESCHLOSSEN` |

**Schritt 2: Dokumentdaten erfassen**

| Feld | Wert |
|---|---|
| Dokument lesbar und vollständig? | ja |
| Absender | Sanitätshaus Lindner |
| Datum | 2026-12-03 |
| Betrag in Cent | 3980 |
| Zeitraum | 12/2026 |
| Dokumentart | Rechnung |
| Erkannte Bezugsperson | Erika Bergmann |
| Leistungsart | Pflegehilfsmittel |
| Liegt dem Dokument ein Nachweis bei? | nein |

Bei jedem weiteren Lauf den Betrag ändern (z. B. 3981): Gleicher Absender, gleiches Datum und gleicher
Betrag im selben Haushalt gelten als Dublette und führen zur Aufgabe *Dublette prüfen*.

**Schritt 3: Bearbeitungsziel und Gegenstelle festlegen**

| Feld | Wert |
|---|---|
| Leistungsart | Pflegehilfsmittel |
| Rechnungsbetrag in Cent | 3980 |
| Erwartetes Ergebnis | Erstattung |
| Erwarteter Erstattungsbetrag in Cent | leer lassen |
| Gegenstelle | vorbelegt mit der Pflegekasse des Haushalts; ist das Feld leer, `Pflegekasse Musterstadt` eintragen |
| Übermittlungsweg | Simuliert (JMS) |

**Schritt 4: vorgangId nachschlagen**

```sql
SELECT v.vorgang_id, v.zustand
FROM akte_vorgang v JOIN akte_dokument d ON d.vorgang_id = v.id
WHERE d.dokument_id = '<dokumentId aus Bruno>';
```

Alternativ: Cockpit (<http://localhost:8090/camunda/app/cockpit/>), Instanz von `T1_RechnungErstattung`,
Variable `vorgangId`.

**Schritt 6: Ergebnis festhalten**

| Feld | Wert |
|---|---|
| Tatsächlich festgestelltes Ergebnis | Erstattung (vorbelegt) |
| Erstatteter Betrag in Cent | 3980 |

**Schritt 7: Ergebnis prüfen**

- Akte: SQL aus Schritt 4 liefert `ERFOLGREICH_ABGESCHLOSSEN`
- Mocks: `GET /api/v1/team2/mock/aufrufe` zeigt `/benachrichtigungen` und `/meldungen` (`VORGANG_GESCHLOSSEN`),
  `GET /api/v1/team3/mock/aufrufe` die Meldung `VORGANG_GESCHLOSSEN`
- Cockpit: keine laufende Instanz mehr zu dieser `dokumentId` und `vorgangId`; keine Vorfälle (Incidents)

## Weitere Fälle (Ordner 2)

| Anfrage(n) | Ablauf |
|---|---|
| Nachweis im Posteingang erfassen | Nachweis ohne wartenden Vorgang wird im Haushalt abgelegt |
| Unlesbares Dokument hochladen → Neue Kopie nachreichen | In *Dokumentdaten erfassen* lesbar = nein; der Eingang fordert eine neue Kopie an und wartet; die Kopie (gleiche `dokumentId`) setzt ihn fort |
| Unlesbares Dokument hochladen → Unterlagen nicht vorhanden (Dokument) | Kunde hat keine Kopie: Eingang geht an die Klärungsstelle (XML in `app/target/team1/klaerungsstelle`) |
| Rechnung mit Nachweisbedarf hochladen → Nachweis im Posteingang erfassen | Entlastungsleistung ohne Nachweis: Vorgang fordert den Nachweis an (`WARTET_AUF_KUNDE`); der nachgereichte Nachweis wird dem Vorgang zugeordnet (`BESTEHEND`) und setzt ihn fort |
| Rechnung mit Nachweisbedarf hochladen → Unterlagen nicht vorhanden (Vorgang) | Nachweis nicht beschaffbar (Korrelation über `bezugVorgangId`) |
| Dokument von Team 2 uebergeben | Übergabe per REST; startet den Eingang wie ein Upload, Herkunft `TEAM2` |
| Ablehnung der Kasse | Backend mit `-Dpflege.team3.mock.antwort-typ=ABLEHNUNG` starten, dann Happy Path; *Ergebnis festhalten* → *Abweichung erklären*, Vorgang `ERFOLGLOS_ABGESCHLOSSEN` |

Die Formularwerte stehen in den Docs der jeweiligen Anfrage.

## Fehlerfälle (Ordner 3)

Ungültige Ereignisse lehnt schon der Endpunkt ab: `400` als `application/problem+json` mit `fehlerId`
(steht auch im Server-Log). Die Tests der Anfragen prüfen Status und `fehlerId`. Ordner 3 lässt sich als
Ganzes ausführen (*Run Folder*); Ordner 1 und 2 brauchen die Schritte in der Tasklist dazwischen.
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
