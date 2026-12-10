<!--
  Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
  Verantwortlich: @Jackson085
  Hauptautor: KI-generiert (Claude Code, Anthropic)
-->
<!-- KI-GENERIERT START (Claude Code, Anthropic) -->
# Testdokumente für die Dokumenterkennung

Künstliche Dokumente für den Haushalt Bergmann (`PH-0001`), keine echten Daten. Dateiname = `dokumentId`.
Der KI-Dienst (`KiErkennung`) liest die Datei zur `dokumentId` aus dem Erkennungsauftrag.

Sollwerte (Felder wie im `Erkennungsergebnis`):

| Datei | erkennungStatus | dokumentart | absender | datum | betragCent | zeitraum | leistungsart | nachweisBeigefuegt |
|---|---|---|---|---|---|---|---|---|
| `DK-0001.pdf` | VORSCHLAG | rechnung | Pflegedienst Sonnenschein GmbH | 2026-11-28 | 12450 | 11/2026 | entlastungsleistung | false |
| `DK-0002.pdf` | VORSCHLAG | nachweis | Pflegedienst Sonnenschein GmbH | 2026-11-30 | – | 11/2026 | entlastungsleistung | – |
| `DK-0003.pdf` | VORSCHLAG | rechnung | Mobile Pflege Am Park | 2026-10-20 | 161200 | 01.10.-14.10.2026 | verhinderungspflege | true (Seite 2) |
| `DK-0004.pdf` | VORSCHLAG | rechnung | Sanitätshaus Lindner | 2026-12-03 | 3980 | 12/2026 | pflegehilfsmittel | false |
| `DK-0005.pdf` | NICHT_MASCHINENLESBAR | – | – | – | – | – | – | – |

`bezugsperson` ist überall Erika Bergmann. `DK-0005` ist ein verwaschenes, schiefes Foto von `DK-0001`.
<!-- KI-GENERIERT ENDE (Claude Code, Anthropic) -->
