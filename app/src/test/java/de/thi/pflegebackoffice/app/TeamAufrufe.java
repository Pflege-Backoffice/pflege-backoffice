/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app;

import de.thi.pflegebackoffice.team2.mock.Team2Mock;
import de.thi.pflegebackoffice.team3.mock.Team3Mock;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import static org.awaitility.Awaitility.await;

/** Tests: wartet auf die REST-Aufrufe, die die Modelle von Team 1 an die Mocks von Team 2 und 3 schicken. */
@ApplicationScoped
public class TeamAufrufe {

    private static final Duration MAX_WARTEZEIT = Duration.ofSeconds(30);

    @Inject
    Team2Mock team2;

    @Inject
    Team3Mock team3;

    /** Erster Aufruf an Team 2 unter {@code pfad}, dessen Felder die Werte haben (Paare Feld, Wert). */
    public Map<String, Object> team2(String pfad, String... feldWert) {
        return warte("Team 2 " + pfad, () -> team2.aufrufe().stream()
                .filter(a -> a.pfad().equals(pfad)).map(Team2Mock.Aufruf::rumpf).toList(), feldWert);
    }

    /** Erster Aufruf an Team 3 unter {@code pfad}, dessen Felder die Werte haben (Paare Feld, Wert). */
    public Map<String, Object> team3(String pfad, String... feldWert) {
        return warte("Team 3 " + pfad, () -> team3.aufrufe().stream()
                .filter(a -> a.pfad().equals(pfad)).map(Team3Mock.Aufruf::rumpf).toList(), feldWert);
    }

    /** Aufrufe an Team 3 fuer einen Vorgang, ohne zu warten (zum Pruefen, dass nichts gesendet wurde). */
    public List<Map<String, Object>> team3Aufrufe(String pfad, String vorgangId) {
        return team3.aufrufe().stream().filter(a -> a.pfad().equals(pfad)).map(Team3Mock.Aufruf::rumpf)
                .filter(r -> vorgangId.equals(String.valueOf(r.get("vorgangId")))).toList();
    }

    private static Map<String, Object> warte(String was, Supplier<List<Map<String, Object>>> aufrufe, String... feldWert) {
        return await(was + " " + String.join(",", feldWert)).atMost(MAX_WARTEZEIT).pollInterval(Duration.ofMillis(200))
                .until(() -> aufrufe.get().stream().filter(r -> passt(r, feldWert)).findFirst().orElse(null), Objects::nonNull);
    }

    private static boolean passt(Map<String, Object> rumpf, String... feldWert) {
        for (int i = 0; i + 1 < feldWert.length; i += 2) {
            if (!Objects.equals(feldWert[i + 1], String.valueOf(rumpf.get(feldWert[i])))) {
                return false;
            }
        }
        return true;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
