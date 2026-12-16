<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Johannes-01
  Hauptautor: KI-generiert (Claude Code, Anthropic)
  Geaendert: @Jackson085 (KI-generiert, Claude Code) – OP-013 Happy Path Einreichung
  KI-GENERIERT START (Claude Code, Anthropic)
-->
# Offene Punkte

Offene Entscheidungen für den teamübergreifenden Integrationskreis. Erledigte Punkte mit Verweis
auf den Eintrag im `entscheidungsprotokoll.md` abhaken, nicht löschen.

## OP-001: Lizenz von Esper (GPL v2) vs. Veröffentlichung unter MIT – **mit Prof. klären**

- **Stand (geprüft 2026-11-16):**
  - EsperTech: „Esper and NEsper are open-source software available under the GNU General Public
    License (GPLv2).“ (<https://www.espertech.com/esper/esper-license/>)
  - POM `com.espertech:esper-common:9.0.0`: Lizenz „GNU General Public License Version 2“,
    **keine** Classpath-Exception. Gleiches gilt für `esper-compiler` und `esper-runtime`.
  - Kommerzielle Lizenzen bietet EsperTech auf Anfrage an.
- **Problem:** Unser eigener Code steht unter MIT. Wird die Anwendung **zusammen mit Esper
  weitergegeben** (z. B. als lauffähiges Paket), gilt für das Gesamtwerk die GPL v2. Eine
  Veröffentlichung „alles unter MIT, auch für kommerzielle Nutzung“ ist damit **nicht eindeutig
  gegeben**. Der Quellcode im Repository enthält Esper nicht (nur die Maven-Koordinaten); unsere
  Dateien selbst bleiben MIT-lizenziert.
- **Esper ist durch den Kurs vorgegeben** und wurde deshalb nicht ersetzt.
- **Bisherige Maßnahme:** Esper ist im Modul `cep-esper` gekapselt; nur `EsperDienst` verwendet
  Esper-Klassen. Ein späterer Austausch betrifft damit nur dieses Modul.
- **Zu entscheiden (Integrationskreis + Prof.):**
  1. Akzeptieren und im README dokumentieren: Code MIT, ausgelieferte Gesamtanwendung GPL v2.
  2. Kommerzielle Esper-Lizenz (unrealistisch im Kursrahmen).
  3. Esper nur als Lehr-Demo nutzen und vor einer Weitergabe ersetzen (falls der Kurs das erlaubt).
- **Betroffene Teams:** alle

## OP-002: MySQL Connector/J (GPL v2 mit Universal FOSS Exception)

- **Stand (geprüft 2026-11-16):** Lizenz „The GNU General Public License, v2 with Universal FOSS
  Exception, v1.0“ (Version 26.10.0 auf Maven Central; Quarkus 3.27 verwendet 8.3.0, gleiche Lizenz).
- **Bewertung:** Die Universal FOSS Exception erlaubt ausdrücklich, den Treiber mit Software unter
  einer OSI-anerkannten Lizenz (MIT gehört dazu) zu verbinden und die Kombination mit getrennten
  Lizenzen je Bestandteil weiterzugeben. Für das **Open-Source-Projekt unter MIT: unproblematisch.**
  Die Ausnahme gilt **nicht** für proprietäre (geschlossene) Weiterentwicklungen; ein Dritter, der
  das Projekt kommerziell und closed-source nutzt, bräuchte dann einen anderen Treiber oder eine
  Lizenz von Oracle.
- **Mögliche Alternative:** MariaDB Connector/J (LGPL 2.1) funktioniert ebenfalls mit MySQL.
- **Zu entscheiden:** Hinweis im README genügt (Vorschlag) oder Treiberwechsel.

## OP-003: Gemeinsames fachliches Datenmodell

- Aufbau der `nutzdaten` je Schnittstelle, Format der Kennungen (`V-…`, `H-…`), erlaubte Absender.
- Vorschlag in `api-konventionen.md`; Team 1 verantwortet die Pflegehaushalts- und Vorgangsakte.
- **Vorschlag von Team 1 (2026-12-01):** `docs/geschaeftsmodell.md` – gemeinsame Akte (`akte_*`),
  Ereignisrahmen nach IP 6.5, Kennungsformate. Einzelentscheidungen: OP-006 bis OP-012.

## OP-004: CODEOWNERS und Branch-Schutz aktivieren

- GitHub-Konten bzw. Teams in `.github/CODEOWNERS` eintragen (Team 1: @Johannes-01 eingetragen; Team 2, Team 3 und Integrationskreis noch auskommentiert).
- In GitHub: Branch-Schutz für `main` (Pull Request + grüner Build + 1 Review).

## OP-005: Technische Einschränkungen des Hello-Beispiels – **erledigt** (Hello-Prozess entfernt, E-009)

Die Hinweise gelten sinngemäß weiter für eigene Prozesse:


- **Wettlauf beim Senden:** Die Sendeaufgabe legt die JMS-Nachricht noch innerhalb der
  Start-Transaktion auf die Queue. Antwortet ein Backend extrem schnell (bevor der Prozess am
  Ereignis-Gateway gespeichert ist), schlägt die Korrelation fehl und die Antwort landet in
  der Fehler-Queue. Für echte Prozesse: Sendeaufgabe mit `camunda:asyncAfter` o. Ä. absichern
  oder Nachricht erst nach dem Commit senden.
- **Esper-Zustand nur im Speicher:** Nach einem Neustart vergisst Esper laufende Zeitfenster; diese
  Prozesse warten dann ohne Zeitüberwachung. Für echte Fristen eher BPMN-Timer verwenden und Esper
  für Muster über mehrere Ereignisse.
- **ActiveMQ-Client:** Camel Quarkus 3.27 bringt den Client `activemq-client-jakarta` 5.19.x mit;
  der Broker im Container ist 6.2.0. Beide sprechen OpenWire und funktionieren zusammen (getestet).
## OP-006: Kennungsvergabe für Pflegehaushalte und Dokumente

- Vorschlag Team 1: `PH-nnnn` und `DK-nnnn` vergibt Team 1 (Akte); Team 2/3 dürfen eigene `DK` mitgeben.
- Team 1 vergibt die `DK` gleich beim Eingang eines Dokuments. Über sie findet Team 1 das Dokument
  wieder, auch solange es noch keinen Vorgang gibt. Fordert Team 1 eine neue Kopie an (z. B. weil
  das erste Exemplar unlesbar war), behält sie die `dokumentId` und ersetzt die Datei.
- Siehe `geschaeftsmodell.md`, Abschnitt 6. **Betroffene Teams:** alle

## OP-007: `Umschlag` durch `Ereignis` (IP 6.5) ablösen – **erledigt** (E-009)

- `Ereignis<T>` liegt in `shared`; `Umschlag` ist bereits als veraltet (`@Deprecated`) markiert,
  funktioniert aber weiter.
- Zu entscheiden: Ist die Ablösung für alle Teams in Ordnung?
- Erledigt: `Umschlag` wurde zusammen mit dem Hello-Prozess, seinem einzigen Nutzer, entfernt.
- **Betroffene Teams:** alle

## OP-008: Zusätzlicher Ereignistyp `VORGANGSSTAND_GEAENDERT`

- Projektannahme von Team 1, nicht in IP 6.4. Nötig, damit Team 2/3 Zustand, nächste Aktion und
  Frist an die gemeinsame Vorgangsübersicht melden können. **Betroffene Teams:** alle

## OP-009: Werte von `Freigabeergebnis` und `Antworttyp` bestätigen

- `Freigabeergebnis` (liefert Team 2): `FREIGEGEBEN, AENDERUNG, ABGELEHNT, NICHT_BERECHTIGT, KEINE_ENTSCHEIDUNG`.
- `Antworttyp` (liefert Team 3): `BESTAETIGUNG, TEILRESULTAT, ABLEHNUNG, RUECKFRAGE, NACHFORDERUNG,
  KEINE_ANTWORT, UNBEKANNT`. Liegen vorerst bei Team 1, weil nur Team 1 sie speichert.
- **Betroffene Teams:** Team 2, Team 3

## OP-010: Wer verschickt Benachrichtigungen an den Kunden?

- Der Erstattungsprozess von Team 1 muss den Kunden an mehreren Stellen informieren: Unterlagen
  fehlen oder sind nicht lesbar, Rückfrage der Kasse, Erinnerungen, Abschluss des Vorgangs.
- Team 1 liefert dafür einen verständlichen Mitteilungstext und erhält nur zurück, ob der Kunde
  informiert wurde.
- Zu entscheiden: Wer verschickt die Nachricht? Die Unterlagen widersprechen sich – mal Team 2
  (Kundenkontakt, Freigaben), mal Team 3 (Kontakt nach außen).
- Stand Team 1: Die Serviceaufgaben „Kunden informieren/erinnern“ rufen synchron
  `POST ${partnerApi.team2}/benachrichtigungen` auf (E-010, heute Mock); die Antwort sagt, ob der
  Kunde informiert wurde. Ändert sich der Empfänger, ändert sich nur die URL in diesen Serviceaufgaben.
- **Betroffene Teams:** Team 2, Team 3

## OP-011: Zusätzliche Ereignistypen für die Prozesse von Team 1

- Projektannahme von Team 1, nicht in IP 6.4. Die Team-1-Prozesse brauchen zwei weitere Ereignisse:
  - `DOKUMENTENZUORDNUNG_GEMELDET` – Team 1 an alle: was aus einem Dokument geworden ist, wenn der
    Dokumenteingang ohne neuen Vorgang endet (Nachweis abgelegt, Dublette, nicht zuordenbar, nicht lesbar).
  - `UNTERLAGEN_NICHT_VORHANDEN` – Kundenportal an Team 1: Der Kunde hat die angeforderten Unterlagen nicht.
- Zu entscheiden: Format der Nutzdaten und Empfänger. **Betroffene Teams:** alle
- Stand Team 1: `DOKUMENTENZUORDNUNG_GEMELDET` geht per REST an Team 2 und Team 3
  (`POST …/meldungen`, Nutzdaten `ereignistyp`, `dokumentId`, `abschlussgrund`, `herkunft`, `pflegehaushaltId`,
  `bezugVorgangId`, `bestehenderVorgangId`; E-010); die Rücknahme einer Einreichung, früher als
  `EINREICHUNG_ZURUECKGENOMMEN` vorgeschlagen, ist ein Kommunikationsauftrag an Team 3
  (`POST …/kommunikationsauftraege`, `auftrag=ruecknahme`) und braucht keinen eigenen Ereignistyp; `UNTERLAGEN_NICHT_VORHANDEN` nimmt Team 1 auf der Queue
  `team1.eingang` an (Nutzdaten `dokumentId` oder `bezugVorgangId`, dazu `grund`); das Kundenportal
  schickt es über `POST /api/v1/team1/unterlagen-nicht-vorhanden`, der Endpunkt legt es in dieselbe Queue.

## OP-012: Vorgangs-IDs im Ereignisrahmen und Routing von `VORGANG_GESCHLOSSEN`

- Problem: `vorgangId` ist Pflicht, aber bei der ersten Übergabe eines Dokuments hat Team 1 noch
  keinen Vorgang (er entsteht erst, wenn das Dokument eine neue Rechnung ist). Außerdem fehlt eine
  Regel, woran Camel erkennt, an welches Team `VORGANG_GESCHLOSSEN` geht.
- Vorschlag Team 1:
  - `vorgangId` im Rahmen = Vorgang des **Senders**; `bezugVorgangId` in den Nutzdaten = Vorgang der
    **Gegenseite**, falls bekannt.
  - `vorgangId` darf nur bei `DOKUMENT_EINGEGANGEN` und `DOKUMENTENZUORDNUNG_GEMELDET` fehlen
    (Dokument noch keinem Vorgang zugeordnet); dann identifiziert die `dokumentId` in den Nutzdaten.
  - Ebenso bei `UNTERLAGEN_NICHT_VORHANDEN`: Der Kunde hat keinen eigenen Vorgang, und beim
    Dokumenteingang gilt die Anforderung einem Dokument (`dokumentId`), im Vorgang steht dieser als
    `bezugVorgangId` in den Nutzdaten. Nötig, seit das Kundenportal diese Meldung über
    `POST /api/v1/team1/unterlagen-nicht-vorhanden` schickt (dort wird die Regel geprüft).
  - Kein Feld `herkunft` in der `Abschlussinformation`. Camel routet am Präfix von `bezugVorgangId`
    (`VG-T2-…` → Team 2, `VG-T3-…` → Team 3, leer → nur Übersicht), Hilfsmethode `Kennungen.teamVon`.
- Umgesetzt im Vorschlag: `Ereignis` (Prüfregel statt Pflichtfeld), `Ereignistyp.ohneVorgangMoeglich`,
  `Ereignisprotokoll.vorgangId` darf leer sein, Beispiel korrigiert.
- Beschreibung im Modell: [Geschäftsmodell, Abschnitt 7](geschaeftsmodell.md#7-wie-teams-miteinander-sprechen-der-ereignisrahmen) (Regel, Beispiel, Routing-Tabelle).
- Verwandt: Die Prozessbausteine von Team 2/3 bleiben direkte Aufrufe statt Ereignisse, siehe
  [Geschäftsmodell, Abschnitt 10](geschaeftsmodell.md#10-bewusst-noch-nicht-enthalten).
- **Betroffene Teams:** alle

## OP-013: Happy Path der Einreichung und Kommunikation mit Team 2/3

- Stand Team 1 (2026-12-12, vorläufig für den Happy Path, noch nicht mit Johannes, Hendran und
  Team 2/3 abgestimmt):
  - **Kundenfreigabe: erledigt (2026-12-16, E-011).** `T1_EinreichungFreigeben` ruft `T1_Kundenentscheidung`
    auf: Anforderung per REST an Team 2 (Ereignis 4), Warten auf `FREIGABE_ERTEILT_ODER_VERWEIGERT` (Ereignis 5)
    als REST-Rückruf oder auf die Freigabefrist. Freigabe, Ablehnung, Änderungswunsch, fehlende Berechtigung
    und `KEINE_ENTSCHEIDUNG` sind erreichbar. Bis Team 2 liefert, entscheidet `Team2Mock`
    (`pflege.team2.mock.freigabe`, Standard `FREIGEGEBEN`).
  - **Grundsatz Kommunikation (geändert durch E-010):** Team 1 ruft Team 2 und 3 synchron per REST auf.
    Team 3 bestätigt die Einreichung (Kommunikationsauftrag, `auftrag` = `einreichung`) nur; die Antwort der
    Gegenstelle kommt später als REST-Rückruf (E-011). Die Rücknahme (`auftrag` = `ruecknahme`) ist mit
    dem Aufruf erledigt.
  - **`NACHRICHT_VERSANDT` (IP 6.4, Nr. 6) und `FRIST_ABGELAUFEN` (Nr. 8)** nimmt Team 1 nicht mehr an.
    Team 1 protokolliert den Versand selbst.
  - **Antwort:** `ANTWORT_EINGEGANGEN` (`antwortTyp`, `text`, `nachfassAnzahl`) per
    `POST /api/v1/team1/antworten`, korreliert über `korrelationsId` (E-011). Frist und Nachfassen bei der Gegenstelle
    sind Sache von Team 3 (Kommunikationsauftrag mit `antwortFrist` und `maxNachfassen`). Ein erneutes
    Nachfassen nach der Klärung durch die Prüfstelle gibt es nicht mehr.
  - Entfernte Teilprozesse: `T1_GegenstelleKontaktieren`, `T1_AufAntwortWarten`;
    `T1_RueckmeldungAuswerten` heißt jetzt `T1_Einreichen` (Übermitteln bis Rückmeldung auswerten).
  - `T1_ErgebnisAbgleichen`: Frist und Prüfstellen-Kopie an „Ergebnis festhalten“ entfernt
    (Teamauftrag 1 verlangt sie nicht, Auffangnetz ist die Vorgangsfrist).
    „Ergebnis festhalten“ zeigt jetzt die Antwort der Gegenstelle (Typ, Text) und das Erwartete
    (Teamauftrag 1, Abschnitt 5.1: benötigte Informationen).
  - **Betrag in der Antwort:** `ANTWORT_EINGEGANGEN` enthält keinen Betrag (Rückmeldung laut
    Teamauftrag 1, Abschnitt 6: Datum, Bezug, Folgeaktion). Die Sachbearbeitung trägt den erstatteten
    Betrag selbst ein. Ein Feld `betragErstattetCent` nur nach Abstimmung mit Team 3 (Abschnitt 7.2).
  - **Offen:** Im Hauptprozess führt `ABWEICHUNG` zu `ERFOLGLOS_ABGESCHLOSSEN`, also auch eine erklärte
    Teilerstattung. Gegen die Endzustände im Handbuch prüfen.
  - **Offen:** Abschlussansicht mit erwartetem und tatsächlichem Ergebnis (Teamauftrag 1, Abschnitt 8)
    fehlt; `Ergebnisabgleich` wird nur geschrieben, es gibt keinen GET-Endpunkt.
- Zu entscheiden: Bleibt es bei diesem Grundsatz, und braucht Team 3 die Ereignisse 6 und 8 noch an
  Team 1? (Kundenfreigabe über Team 2: erledigt.)
- Danach Eintrag im `entscheidungsprotokoll.md`.
- **Betroffene Teams:** Team 2, Team 3

## OP-014: Späte Antworten und Ereignisrahmen zwischen den Teams

- **Späte Antworten: entschieden (E-011).** Der REST-Aufruf bestätigt nur den Auftrag; Team 2/3 schicken die
  Antwort später mit der `korrelationsId` an `POST /api/v1/team1/antworten`, Camel korreliert sie mit dem Modell, das an einem
  ereignisbasierten Gateway (Nachricht oder Timer) wartet. Noch mit Team 2/3 abzustimmen: der Pfad
  `/api/v1/team1/antworten` mit Ereignisrahmen, und die Nutzdaten (`antwortTyp`, `text`, `nachfassAnzahl` bzw. `freigabe`,
  `kommentar`).
- **Ereignisrahmen:** Laut `geschaeftsmodell.md`, Abschnitt 7, hat jede Nachricht zwischen den Teams den
  Rahmen aus IP 6.5. Seit E-010 tragen die REST-Aufrufe zwischen den Teams keinen Rahmen mehr
  (`POST /api/v1/team1/dokumentuebergaben` nimmt eine `DokumentUebergabe`). Team 1 legt den Rahmen für
  das Ereignisprotokoll selbst an. Dabei entfällt die Dublettenerkennung über die `ereignisId` des Senders:
  Ruft Team 2/3 dieselbe Übergabe zweimal auf, antwortet Team 1 beim zweiten Mal `409`, weil der Eingang
  für die `dokumentId` schon läuft.
- Zu entscheiden: Ist der Verzicht auf den Rahmen bei den REST-Aufrufen mit IP 6.5 vereinbar? (Die
  Antworten über die Queue tragen den Rahmen.) Danach Eintrag im
  `entscheidungsprotokoll.md`.
- **Betroffene Teams:** alle
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
