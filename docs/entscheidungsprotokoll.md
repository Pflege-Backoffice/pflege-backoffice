<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: <NAME>
  Hauptautor: KI-generiert (Claude Code, Anthropic)
  KI-GENERIERT START (Claude Code, Anthropic)
-->
# Entscheidungsprotokoll

Jede teamübergreifende Entscheidung bekommt einen Eintrag. Neue Einträge **oben** anfügen,
fortlaufend nummerieren, bestehende Einträge nicht löschen (bei Änderung: neuer Eintrag, der den
alten ersetzt).

## Vorlage

```markdown
### E-XXX: <Kurztitel>

- **Datum:** JJJJ-MM-TT
- **Entscheidung:** <Was wurde entschieden?>
- **Begründung:** <Warum? Welche Alternativen wurden verworfen?>
- **Betroffene Teams:** Team 1 / Team 2 / Team 3 / alle
- **Offene Folgen:** <Was ist noch zu tun oder zu beobachten? Verweis auf offene-punkte.md>
```

---

### E-009: Hello-Prozess und `Umschlag` entfernt

- **Datum:** 2026-12-14
- **Entscheidung:** Das Beispielmodul `hello-process` wird gelöscht, samt `HelloProzessTest`,
  Postman-Collection, Beispiel-XML und Konfiguration. `Umschlag` (nur vom Hello-Prozess genutzt)
  entfällt ebenfalls; gemeinsames Nachrichtenformat ist `Ereignis` (OP-007). Das Modul `cep-esper`
  bleibt bestehen.
- **Begründung:** Team 1 zeigt die Pflichtpunkte inzwischen mit echter Fachlogik (Zuordnung in
  `architektur.md`); der Hello-Prozess folgte E-008 nicht mehr (Java-Delegates) und sollte laut
  OP-007 ohnehin gelöscht statt umgebaut werden.
- **Betroffene Teams:** alle (Vorlage für Team 2/3 ist jetzt `team1-verwaltung`)
- **Offene Folgen:** Pflichtpunkt 7 (Esper) nutzt derzeit kein Prozess; `cep-esper` ist vorhanden.

---

### E-008: Service-Tasks rufen REST, Sendeaufgaben legen in Queues, Ausdrücke mit Methodenaufrufen erlaubt (ersetzt E-006)

- **Datum:** 2026-12-09
- **Status:** vorgeschlagen von Team 1 (@Johannes-01), Bestätigung im Integrationskreis offen
- **Entscheidung:**
  1. Keine Java-Delegates hinter Aufgaben. Wir trennen nach den Integrationsfällen aus Vorlesung 07:
     - **Serviceaufgaben** (eigener Dienst, Antwort nötig, Fall 1) rufen per `http-connector` die
       eigene REST-API. JSON-Nutzdaten werden mit Spin gebaut und gelesen (`JSON(map)`,
       `S(response).prop('x')`). Jeder Aufruf setzt `throw-http-error`: Ein Fehlerstatus lässt den Job
       scheitern, die Engine wiederholt ihn und legt danach einen Vorfall an.
     - **Sendeaufgaben und Nachrichten-Endereignisse** (keine Antwort, Fall 2/3) legen ihre Nachricht
       per `http-connector` direkt in eine JMS-Queue, über die REST-Schnittstelle von ActiveMQ
       (`/api/message/<queue>?type=queue`, Folie 09 S. 19–21). Dahinter liegt kein eigener Code.
       Camel verteilt weiter; die Empfänger stehen in einer Routing-Tabelle (DMN), die Queues heißen
       `<Sender>_<Nachricht>_<Empfänger>` (Vorlesung 07). Übergänge in die Integration sind im Modell
       eingefärbt.
  2. Die Engine bekommt eine eigene Konfiguration `app/.../engine/PflegeEngineKonfiguration`
     (registriert Connect- und Spin-Plugin) mit einem eigenen EL-Resolver: CDI löst nur noch
     Bean-**Namen** auf, Methodenaufrufe in Ausdrücken (`${execution.setVariable(...)}`, `'a'.concat(b)`)
     übernimmt der normale `BeanELResolver`.
  3. Nachrichten korrelieren wir mit `correlateWithResult()`, nicht mit `correlateAllWithResult()`.
- **Begründung:** Vorgabe des Dozenten: keine Java-Delegates hinter Service-Tasks, Fachprozess und
  Integration strikt trennen, externe Systeme nicht direkt aus dem Modell aufrufen (Vorlesung 07,
  Folien 26 und 30). Methodenaufrufe in Ausdrücken brauchen die Modelle trotzdem (Zähler der
  Schleifen, `${team1Vorgaben.…}`, `${S(response).prop(…)}`). Das scheiterte bisher (Grund für E-006):
  Der `CdiResolver` gibt jeden Methodenaufruf an `BeanManager.getELResolver()` weiter, den Quarkus
  (ArC) nicht anbietet.
- **Regeln für die Modelle (Team 1, nach dem Abgleich mit den Projektvorgaben):** Fachlogik steht nicht
  in Listenern. Fristen und Grenzen kommen aus der Konfiguration (`team1Vorgaben`), Ergebnisse setzt
  das benannte Ereignis (Ausgabe-Parameter) oder der Dienst, der sie ermittelt. In Listenern bleiben
  nur die Zähler der Schleifen. Aufrufaktivitäten übergeben ihre Variablen einzeln (kein
  `variables="all"`).
- **Betroffene Teams:** alle (bestehende `delegateExpression="${bean}"` funktionieren weiter)
- **Geprüft (lokal, 2026-12-09):** `mvn verify` grün; `Team1DokumenteingangTest` (6 Fälle: Nachweis,
  Rechnung, unlesbar + Meldung „nicht vorhanden“, neue Kopie mit gleicher Dokumentnummer per JMS,
  Fortsetzen mit `correlateWithResult`, Validierung dieser Meldung) und `HelloProzessTest` laufen mit
  der neuen Engine-Konfiguration. Alle Starts laufen dabei über REST → Queue → Camel.
  Nach der Überarbeitung (2026-12-11): 7 Fälle, darunter Nachrichten in den Empfänger-Queues von
  Team 2/3, die XML-Datei an die Klärungsstelle und ein Posteingang als XML-Datei.
- **Offene Folgen:** Hello-Prozess bei Gelegenheit auf REST umstellen. Objektvariablen werden als
  JSON gespeichert (`defaultSerializationFormat`); bei Historie „full“ bleibt so je REST-Aufruf die
  Eingabe-Map `anfrage` (wenige hundert Byte) in `ACT_HI_VARINST`.

### E-007: CIB-seven-Oberfläche als optionaler Container (Tomcat-Distribution)

- **Datum:** 2026-11-17
- **Entscheidung:** Cockpit, Tasklist und Admin laufen im Container `cibseven/cibseven:tomcat-2.2.0`
  (Compose-Profil `ui`, Port 8090, nur `127.0.0.1`) auf derselben MySQL-Datenbank wie die
  Quarkus-Anwendung. Das Startskript `docker/cibseven-ui/start.sh` schaltet den Job-Executor ab
  (`jobExecutorActivate=false` in `bpm-platform.xml`) und entfernt das Rechnungs-Beispiel.
- **Begründung:** Die Quarkus-Erweiterung von CIB seven enthält keine Webanwendungen. Die Engine
  speichert ihren gesamten Zustand in der Datenbank, deshalb kann eine zweite Engine-Instanz ihn
  anzeigen. Ohne abgeschalteten Job-Executor würde der Container Timer und asynchrone Schritte
  übernehmen, deren Java-Delegates nur in Quarkus existieren → Vorfälle. Feste Version statt
  `tomcat-latest`, weil die Engine-Version zu den Tabellen der Quarkus-Engine passen muss (am
  2026-11-17 waren beide Tags dasselbe Image). Das Rechnungs-Beispiel würde Prozesse, Instanzen und
  Demo-Benutzer in unsere Datenbank schreiben.
- **Geprüft (lokal):** Ein Timer-Prozess (1 s) läuft im unveränderten Image weiter, mit dem
  Startskript bleibt er stehen. Cockpit zeigt Modell und Instanzen des Hello-Prozesses; Quarkus
  arbeitet parallel weiter. Auf leerer Datenbank legt das Setup-Formular den ersten Admin an.
- **Betroffene Teams:** alle (nur lokale Entwicklung; CI startet den Container nicht)
- **Offene Folgen:** Image-Tag bei jedem CIB-seven-Upgrade mitziehen (siehe E-001).

### E-006: BPMN-Service-Tasks nur über Delegate-Beans

- **Datum:** 2026-11-16
- **Entscheidung:** Service- und Sendeaufgaben verwenden `camunda:delegateExpression="${beanName}"`
  mit einer `JavaDelegate`-Klasse (`@Named`, `@Dependent`). Keine Methodenaufrufe in Ausdrücken.
- **Begründung:** Unter Quarkus (ArC) unterstützt der CDI-EL-Resolver von CIB seven keine
  Methodenaufrufe (`UnsupportedOperationException`); Bean-Namen funktionieren.
- **Betroffene Teams:** alle
- **Offene Folgen:** keine

### E-005: MySQL-Port 3307 auf dem Rechner

- **Datum:** 2026-11-16
- **Entscheidung:** Der MySQL-Container ist auf dem Host unter Port 3307 erreichbar.
- **Begründung:** Viele Rechner haben bereits ein lokales MySQL auf 3306; das führte zu
  „Access denied“, weil die Anwendung das falsche MySQL erreichte.
- **Betroffene Teams:** alle
- **Offene Folgen:** in `.env` änderbar (`MYSQL_PORT`), dann auch als Umgebungsvariable beim Start setzen.

### E-004: Eine MySQL-Datenbank für Engine- und Fachtabellen

- **Datum:** 2026-11-16
- **Entscheidung:** Eine Datenbank `pflege_backoffice`; Engine-Tabellen `ACT_*`, Fachtabellen mit
  Präfix (`hello_`, Vorschlag `t1_`, `t2_`, `t3_`). Hibernate legt Fachtabellen an
  (`update`, in Tests `drop-and-create`).
- **Begründung:** Einfachster Aufbau; Prozess- und Fachdaten in einer Transaktion.
- **Betroffene Teams:** alle
- **Offene Folgen:** Für spätere Phasen Schema-Migration (z. B. Flyway) erwägen.

### E-003: Paket- und Gruppenname

- **Datum:** 2026-11-16
- **Entscheidung:** Maven-`groupId` und Java-Basispaket `de.thi.pflegebackoffice`;
  Team-Pakete `…team1`, `…team2`, `…team3`.
- **Begründung:** Eindeutig, kurz, keine Konflikte zwischen den Teams.
- **Betroffene Teams:** alle
- **Offene Folgen:** keine

### E-002: Eine Quarkus-Anwendung mit Team-Modulen (modularer Monolith)

- **Datum:** 2026-11-16
- **Entscheidung:** Eine startbare Quarkus-Anwendung (`app`); jedes Team arbeitet in einem eigenen
  Maven-Modul. Gemeinsames in `shared`.
- **Begründung:** Ein `./mvnw quarkus:dev`, eine Engine, ein Port – geringer Einrichtungsaufwand für
  12 Personen; teamübergreifende Prozesse lassen sich einfach korrelieren. Alternative „eine
  Anwendung je Team“ verworfen wegen dreifacher Infrastruktur und höherem Abstimmungsaufwand.
- **Betroffene Teams:** alle
- **Offene Folgen:** Ein fehlerhafter Build eines Teams blockiert alle → CI auf jedem Pull Request.
  Team-Grenzen (Pakete, Queues, Tabellen, REST-Pfade) einhalten, damit ein Herauslösen möglich bleibt.

### E-001: Versionen

- **Datum:** 2026-11-16
- **Entscheidung:** JDK 17, Quarkus-Plattform 3.27.6 (inkl. Camel Quarkus über `quarkus-camel-bom`),
  CIB seven 2.2.0, Esper 9.0.0, MySQL 8.4, ActiveMQ Classic 6.2.0 (Docker).
- **Begründung:** Laut Kompatibilitätstabelle von CIB seven
  (<https://docs.cibseven.org/manual/latest/user-guide/quarkus-integration/version-compatibility/>)
  gehört CIB seven 2.2.x zu Quarkus 3.27.x; 3.27.6 ist der neueste Patchstand dieser Linie.
  Neuere Quarkus-Versionen (3.40, 4.0) werden von CIB seven nicht unterstützt.
- **Betroffene Teams:** alle
- **Offene Folgen:** Upgrades nur gemeinsam und nur auf ein unterstütztes Versionspaar.
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
