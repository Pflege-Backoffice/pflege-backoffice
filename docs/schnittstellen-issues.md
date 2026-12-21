# Issues: Schnittstellen mit Team 2 und Team 3 abstimmen

---

## Issue 0 (Sammel-Issue): Schnittstellen mit Team 2 und Team 3 abstimmen

**Grundsatz:** Die fachliche Kommunikation läuft über REST und ist synchron (HTTP-Connector).
Die Queues zwischen den Teams werden abgelöst. Korrelation über `dokumentId` und `bezugVorgangId`, nicht mehr
über eine Pflicht-`vorgangId`.

**Untergeordnete Issues:**

- [ ] #1 Dokumentübergabe Team 2/3 → Team 1 (OP-003, OP-006, OP-011, OP-012)
- [ ] #2 Meldung zur Dokumentzuordnung Team 1 → Team 2/3 (OP-011)
- [ ] #3 Kundenentscheidung Team 1 ↔ Team 2 (OP-009, OP-013, OP-014)
- [ ] #4 Einreichung und Antwort der Pflegekasse Team 1 ↔ Team 3 (OP-009, OP-013, OP-014)
- [ ] #5 Benachrichtigung an den Kunden (OP-010)
- [ ] #6 Vorgangsstand an die gemeinsame Übersicht melden (OP-008)
- [ ] #7 Meldung zum Abschluss eines Vorgangs Team 1 → Team 2/3
- [ ] #8 Querschnitt: Ereignisrahmen, Kennungen, Fehler und Wiederholung (OP-003, OP-012, OP-014)

---

## Issue 1: Dokumentübergabe Team 2/3 → Team 1

**Betroffen:** Team 2, Team 3 · **Bezug:** OP-003, OP-006, OP-011, OP-012

**Zweck:** Team 2 oder 3 übergibt ein Dokument (Rechnung oder Nachweis) an Team 1. Team 1 erkennt, ordnet zu und
startet bei einer neuen Rechnung einen Vorgang.

**Vorschlag Team 1 – PDF mitschicken:** `POST /api/v1/team1/dokumentuebergaben` nimmt zusätzlich zur JSON-Übergabe
ein **Multipart-Formular** mit der Datei an (`Content-Type: multipart/form-data`). Ein Aufruf liefert Metadaten und Datei.

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `datei` | ja | PDF, höchstens 10 MB |
| `dokumentId` | ja | Kennung `DK-nnnn`, vom Absender vergeben (OP-006) |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `herkunft` | ja | `TEAM2` oder `TEAM3` |
| `dokumentart` | ja | `RECHNUNG` oder `NACHWEIS` |
| `bezeichnung` | nein | z. B. „Liefernachweis“ |
| `bezugVorgangId` | nein | Vorgang bei Team 1 (z. B. von Team 1 angeforderter Nachweis) |
| `absenderVorgangId` | nein | Vorgang des Senders, z. B. `VG-T3-0042` |
| `dateiname` | nein | Originalname; sonst der Name der hochgeladenen Datei |

Team 1 legt die Datei als `<dokumentId>.pdf` ab. Eine neue Kopie eines Dokuments (z. B. nach „nicht lesbar“) schickt der
Absender mit derselben `dokumentId`: Wartet der Dokumenteingang auf diese Kopie, ersetzt die neue Datei die alte.

Antworten: `200` angenommen (mit der `dokumentId`), `400` ungültig (Pflichtfeld fehlt, kein PDF, leer, zu groß),
`409` für die `dokumentId` läuft schon ein Eingang, der keine neue Kopie erwartet, oder er ist abgeschlossen; eine
vorhandene Datei bleibt dann unverändert.

**Offene Fragen:**

1. Wie vergeben Team 2 und Team 3 die `DK-nnnn`, damit sie nicht mit den Nummern von Team 1 (Akte, Portal-Upload) übereinstimmen? Bei einer bereits vorhandenen Nummer ohne wartenden Eingang antwortet Team 1 mit `409`.

---

## Issue 2: Meldung zur Dokumentzuordnung Team 1 → Team 2/3

**Betroffen:** Team 2, Team 3 · **Bezug:** OP-011

**Zweck:** Team 1 meldet zurück, was aus einem eingegangenen Dokument geworden ist, wenn kein neuer Vorgang entsteht
(Nachweis abgelegt, Dublette, nicht zuordenbar, nicht lesbar). Das gilt für jedes Dokument, egal ob es von Team 2 oder 3
übergeben oder vom Kunden im Portal hochgeladen wurde.

`POST …/meldungen` an Team 2 und Team 3 (Mock), Body JSON, synchron. Team 1 meldet jedes eingegangene Dokument an beide Teams, unabhängig von der `herkunft`.

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `ereignistyp` | ja | immer `DOKUMENTENZUORDNUNG_GEMELDET` |
| `dokumentId` | ja | Kennung `DK-nnnn` des übergebenen Dokuments |
| `abschlussgrund` | ja | Was aus dem Dokument geworden ist, siehe unten |
| `herkunft` | ja | `TEAM2`, `TEAM3` oder `UPLOAD` (Kunde im Portal), Absender des Dokuments |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `bezugVorgangId` | nein | Vorgang bei Team 1, auf den sich das Dokument bezieht |
| `bestehenderVorgangId` | nein | Vorgang, dem das Dokument zugeordnet wurde (bei Dublette oder Zuordnung) |

**Werte von `abschlussgrund`:** `NACHWEIS_ABGELEGT`, `NACHWEIS_ZU_GESCHLOSSENEM_VORGANG`, `DEM_BESTEHENDEN_VORGANG_ZUGEORDNET`,
`DUBLETTE_VERWORFEN`, `NICHT_ZUORDENBAR`, `DOKUMENTART_UNKLAR`, `DOKUMENT_NICHT_LESBAR`, `EINGANGSFRIST_UEBERSCHRITTEN`.

**Offene Fragen:**

1. Die Meldung wird unabhängig von der `herkunft` an Team 2 und an Team 3 gesendet. Soll sie nur an den Absender gehen?

---

## Issue 3: Kundenentscheidung Team 1 ↔ Team 2

**Betroffen:** Team 2 · **Bezug:** OP-009, OP-013, OP-014

**Zweck:** Vor der Einreichung holt Team 1 die Freigabe des Kunden ein. Team 2 hat den Kundenkontakt.

Zwei Aufrufe, beide JSON. Team 1 wartet auf die Antwort bis zur Freigabefrist (Standard 7 Tage).

**1. Anforderung Team 1 → Team 2:** `POST …/kundenentscheidungen` (Mock: `Team2Mock`, bestätigt sofort mit `{"angenommen": true}`).

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `vorgangId` | ja | Vorgang bei Team 1 |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `korrelationsId` | ja | Kennung, die Team 2 im Rückruf zurückgibt |
| `gegenstelle` | ja | Pflegekasse oder Stelle, bei der eingereicht wird |
| `kundenZusammenfassung` | ja | Text für den Kunden: was wird eingereicht |
| `anlagen` | ja | Text, z. B. `Nachweis DK-0005, Rechnung DK-0002` |
| `erwarteteFolge` | ja | Erwartete Folge der Einreichung (z. B. Erstattung) |
| `frist` | ja | Freigabefrist, Dauer (z. B. `P7D`) |

**2. Rückruf Team 2 → Team 1:** `POST /api/v1/team1/antworten`, Ereignisrahmen mit `ereignistyp` `FREIGABE_ERTEILT_ODER_VERWEIGERT`.

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `ereignisId` | ja | eindeutige Kennung des Ereignisses |
| `ereignistyp` | ja | `FREIGABE_ERTEILT_ODER_VERWEIGERT` |
| `zeitpunkt` | ja | Zeitstempel (ISO 8601) |
| `quelle` | ja | Absender, hier Team 2 |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `vorgangId` | ja | Vorgang bei Team 1 |
| `korrelationsId` | ja | aus der Anforderung |
| `schemaVersion` | ja | `1.0` |
| `nutzdaten.freigabe` | ja | `FREIGEGEBEN`, `AENDERUNG`, `ABGELEHNT` oder `NICHT_BERECHTIGT` |
| `nutzdaten.kommentar` | nein | Kommentar des Kunden, z. B. der Änderungswunsch |

Team 1 setzt `KEINE_ENTSCHEIDUNG` selbst, wenn bis zur Frist keine Antwort kommt. Antworten: `200` zugestellt, `400` ungültig,
`409` kein Prozess wartet auf die `korrelationsId`.

**Offene Fragen:**

1. Im Repository von Team 1 gibt es ein Kundenportal. Wird Team 2 dieses Portal nutzen, um dem Kunden die Anfrage anzuzeigen?

---

## Issue 4: Einreichung und Antwort der Pflegekasse Team 1 ↔ Team 3

**Betroffen:** Team 3 · **Bezug:** OP-009, OP-013, OP-014

**Zweck:** Team 3 übermittelt die Einreichung an die Pflegekasse und meldet deren Antwort.

Zwei Aufrufe, beide JSON. Der Auftrag wird nur bestätigt, die Antwort der Pflegekasse kommt später per Rückruf.

**1. Kommunikationsauftrag Team 1 → Team 3:** `POST …/kommunikationsauftraege` (Mock: `Team3Mock`, Antwort `{"angenommen": true, "versandStatus": "VERSANDT"}`).

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `vorgangId` | ja | Vorgang bei Team 1 |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `korrelationsId` | ja | Kennung, die Team 3 im Rückruf zurückgibt |
| `auftrag` | ja | `einreichung` oder `ruecknahme` |
| `gegenstelle` | ja | Pflegekasse oder Stelle, an die übermittelt wird |
| `uebermittlungsweg` | ja | `SIMULIERT_JMS` oder `MANUELL` |
| `nachricht` | ja | Text der Einreichung (Zusammenfassung für den Kunden) |
| `anlagen` | ja | Text, z. B. `Nachweis DK-0005, Rechnung DK-0002` |
| `antwortFrist` | ja | Frist für die Antwort der Pflegekasse, Dauer |
| `maxNachfassen` | ja | Höchstzahl der Nachfragen bei der Pflegekasse |

**2. Rückruf Team 3 → Team 1:** `POST /api/v1/team1/antworten`, Ereignisrahmen mit `ereignistyp` `ANTWORT_EINGEGANGEN`.

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `ereignisId` | ja | eindeutige Kennung des Ereignisses |
| `ereignistyp` | ja | `ANTWORT_EINGEGANGEN` |
| `zeitpunkt` | ja | Zeitstempel (ISO 8601) |
| `quelle` | ja | Absender, hier Team 3 |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `vorgangId` | ja | Vorgang des Senders, z. B. `VG-T3-0042` |
| `korrelationsId` | ja | aus dem Kommunikationsauftrag |
| `schemaVersion` | ja | `1.0` |
| `nutzdaten.antwortTyp` | ja | `BESTAETIGUNG`, `TEILRESULTAT`, `ABLEHNUNG`, `RUECKFRAGE`, `NACHFORDERUNG`, `KEINE_ANTWORT` oder `UNBEKANNT` |
| `nutzdaten.text` | nein | Text der Pflegekasse, z. B. die Rückfrage |
| `nutzdaten.nachfassAnzahl` | nein | Anzahl der bisherigen Nachfragen |
| `nutzdaten.bezugVorgangId` | nein | Vorgang bei Team 1 |

Antworten: `200` zugestellt, `400` ungültig, `409` kein Prozess wartet auf die `korrelationsId`.

**Offene Fragen:**

1. **Betrag:** Soll die Antwort den erstatteten Betrag enthalten (`betragErstattetCent`)? Die Sachbearbeitung
   trägt ihn ein.

---

## Issue 5: Benachrichtigung an den Kunden

**Betroffen:** Team 2, Team 3 · **Bezug:** OP-010

**Zweck:** Team 1 muss den Kunden informieren (Unterlagen fehlen oder sind unlesbar, Rückfrage der Kasse, Erinnerung,
Abschluss).

Synchron `POST …/benachrichtigungen` an Team 2 (Mock: `Team2Mock`, Antwort `{"benachrichtigt": true}`), Body JSON.
Team 1 liefert Anlass und Angaben, Team 2 formuliert den Wortlaut und verschickt. Die Antwort sagt nur, ob der Kunde informiert wurde.

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `anlass` | ja | `ANFORDERUNG`, `ERINNERUNG`, `EINGANG_ABGESCHLOSSEN` oder `VORGANG_GESCHLOSSEN` |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `vorgangId` | je Anlass | bei `ANFORDERUNG`, `ERINNERUNG`, `VORGANG_GESCHLOSSEN` |
| `dokumentId` | je Anlass | bei `ANFORDERUNG`, `ERINNERUNG`, `EINGANG_ABGESCHLOSSEN` |
| `fehlendeInfo` | je Anlass | bei `ANFORDERUNG`, `ERINNERUNG`: was fehlt (z. B. Nachweis) |
| `zweck` | je Anlass | bei `ANFORDERUNG`, `ERINNERUNG`: wofür es gebraucht wird |
| `frist` | je Anlass | bei `ANFORDERUNG`, `ERINNERUNG`: bis wann |
| `abschlussgrund` | je Anlass | bei `EINGANG_ABGESCHLOSSEN`, `VORGANG_GESCHLOSSEN` |
| `grundKundentext` | je Anlass | bei `EINGANG_ABGESCHLOSSEN`, `VORGANG_GESCHLOSSEN`: Satz in Alltagssprache zum `abschlussgrund` |
| `endzustand` | je Anlass | bei `VORGANG_GESCHLOSSEN` |
| `abweichungsText` | nein | bei `VORGANG_GESCHLOSSEN`: Abweichung vom erwarteten Ergebnis |

**Offene Fragen:**

1. Wer verschickt die Nachricht? Die Unterlagen widersprechen sich – mal Team 2 (Kundenkontakt, Freigaben), mal Team 3
   (Kontakt nach außen), siehe [OP-010](../docs/offene-punkte.md#op-010-wer-verschickt-benachrichtigungen-an-den-kunden).
   Welche Kanäle gibt es?
2. Bekommt der Kunde zusätzlich eine Meldung im Kundenportal (Team 1)?

---

## Issue 6: Vorgangsstand an die gemeinsame Übersicht melden

**Betroffen:** alle · **Bezug:** OP-008

**Zweck:** Jedes Team meldet Zustand, nächste Aktion und Frist seiner Vorgänge an die gemeinsame Vorgangsübersicht.

**Vorschlag Team 1:** Jedes Team meldet bei Änderungen das Ereignis `VORGANGSSTAND_GEAENDERT` (beim Start `VORGANG_EROEFFNET`) mit einem
`VorgangsuebersichtEintrag` als Nutzdaten. Team 1 legt daraus die Zeile an bzw. aktualisiert sie (`akte_vorgang`).

**Nutzdaten (`VorgangsuebersichtEintrag`):**

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `vorgangId` | ja | Vorgang des Senders, z. B. `VG-T3-0042` |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `prozessbereich` | ja | `TEAM1_ERSTATTUNG`, `TEAM2_MATERIAL` oder `TEAM3_ABWESENHEIT` |
| `vorgangsart` | nein | Art des Vorgangs, z. B. Bestellung, Abwesenheit |
| `zustand` | ja | `NEU`, `IN_BEARBEITUNG`, `WARTET_AUF_KUNDE`, `WARTET_AUF_GEGENSTELLE`, `FREIGEGEBEN`, `IN_AUSFUEHRUNG`, `KLAERUNG_ERFORDERLICH`, `ERFOLGREICH_ABGESCHLOSSEN`, `ERFOLGLOS_ABGESCHLOSSEN`, `UEBERGEBEN`, `ABGEBROCHEN` |
| `naechsteAktion` | nein | Was als Nächstes passiert |
| `naechsteAktionRolle` | nein | Wer es tut (Rolle) |
| `frist` | nein | Frist der nächsten Aktion (ISO 8601) |
| `ergebnisText` | nein | Ergebnis in einem Satz, bei Abschluss |
| `aktualisiertAm` | ja | Zeitpunkt der Änderung (ISO 8601) |

Der Ereignisrahmen (`ereignisId`, `ereignistyp`, `zeitpunkt`, `quelle`, `pflegehaushaltId`, `vorgangId`, `schemaVersion`) gilt wie bei den
anderen Ereignissen, siehe Issue 8.

**Offene Fragen:**

1. Ereignistyp `VORGANGSSTAND_GEAENDERT` (Projektannahme von Team 1, nicht in IP 6.4): richtig? Nötig, damit Team 2/3 Zustand,
   nächste Aktion und Frist an die gemeinsame Vorgangsübersicht melden können, siehe
   [OP-008](../docs/offene-punkte.md#op-008-zusätzlicher-ereignistyp-vorgangsstand_geaendert).

---

## Issue 7: Meldung zum Abschluss eines Vorgangs Team 1 → Team 2/3

**Betroffen:** Team 2, Team 3

**Zweck:** Team 1 meldet, dass ein Vorgang geschlossen ist, mit Endzustand, Abschlussgrund und Ergebnis. Das gilt für jeden
Vorgang von Team 1, wenn er endet (erfolgreich, erfolglos, abgebrochen oder übergeben). Die Meldung ist ein anderer Fall als die
Meldung zur Dokumentzuordnung (Issue 2): sie betrifft einen Vorgang, nicht ein einzelnes Dokument.

`POST …/meldungen` an Team 2 und an Team 3, Body JSON, synchron. Team 1 meldet an beide Teams.

| Feld | Pflicht | Beschreibung |
|---|---|---|
| `ereignistyp` | ja | immer `VORGANG_GESCHLOSSEN` |
| `vorgangId` | ja | Vorgang bei Team 1, z. B. `VG-T1-0002` |
| `pflegehaushaltId` | ja | z. B. `PH-0001` |
| `bezugVorgangId` | nein | Vorgang von Team 2/3, auf den sich der Vorgang bezieht; leer, wenn es keinen gibt |
| `endzustand` | ja | `ERFOLGREICH_ABGESCHLOSSEN`, `ERFOLGLOS_ABGESCHLOSSEN`, `UEBERGEBEN` oder `ABGEBROCHEN` |
| `abschlussgrund` | nein | Grund des Abschlusses, z. B. `NACHWEIS_NICHT_BESCHAFFBAR` |
| `ergebnisText` | nein | Ergebnis in einem Satz (tatsächliches Ergebnis); leer, wenn keins vorliegt |

**Offene Fragen:**

1. Das Routing nach Präfix von `bezugVorgangId` (`VG-T2-…` an Team 2, `VG-T3-…` an Team 3, ohne `bezugVorgangId` an kein Team) ist im
   Modell vorgesehen (OP-012), funktioniert aber nicht: Team 1 meldet jeden Abschluss an beide Teams. Soll nach Präfix geroutet werden?

---

## Issue 8: Querschnitt – Ereignisrahmen, Kennungen, Fehler

**Betroffen:** alle · **Bezug:** OP-003, OP-012, OP-014

**Fragen:**

1. **Kennungen:** `vorgangId` = Vorgang des Senders, `bezugVorgangId` = Vorgang der Gegenseite. Routing am Präfix der `vorgangId`
   (`VG-T1-…`, `VG-T2-…`, `VG-T3-…`). `vorgangId` darf nur bei Dokumenteingang, Zuordnungsmeldung und `UNTERLAGEN_NICHT_VORHANDEN` fehlen.
2. **Gemeinsame Typen in `shared`:** Ereignistypen, Personenrollen, `DokumentUebergabe`. Änderungen nur mit Zustimmung aller.
