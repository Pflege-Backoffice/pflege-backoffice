/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.shared.nachricht;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Map;

/**
 * Alte Huelle fuer Nachrichten zwischen den Teams (REST und JMS). Siehe docs/api-konventionen.md.
 *
 * @param vorgangskennung        fachliche Kennung des Vorgangs (dient auch als Business Key im Prozess)
 * @param pflegehaushaltskennung Kennung des Pflegehaushalts
 * @param zeitstempel            Erzeugungszeitpunkt der Nachricht (UTC, ISO-8601)
 * @param absender               sendendes System/Team, z. B. "team1-verwaltung"
 * @param nutzdaten              die eigentlichen fachlichen Daten
 * @param <T>                    Typ der Nutzdaten
 * @deprecated soll durch {@link Ereignis} ersetzt werden. Ist noch nicht entschieden,
 *             bis dahin funktioniert der Umschlag ganz normal.
 */
@Deprecated
@JacksonXmlRootElement(localName = "umschlag")
public record Umschlag<T>(
        @NotBlank String vorgangskennung,
        @NotBlank String pflegehaushaltskennung,
        @NotNull Instant zeitstempel,
        @NotBlank String absender,
        @NotNull @Valid T nutzdaten) {

    /** Erzeugt einen neuen Umschlag mit aktuellem Zeitstempel. */
    public static <T> Umschlag<T> neu(String vorgangskennung, String pflegehaushaltskennung,
                                      String absender, T nutzdaten) {
        return new Umschlag<>(vorgangskennung, pflegehaushaltskennung, Instant.now(), absender, nutzdaten);
    }

    /**
     * Liest ein Feld aus den Nutzdaten, wenn diese als Map vorliegen (das ist der Fall,
     * wenn eine Nachricht ohne konkreten Nutzdaten-Typ eingelesen wurde, z. B. in Camel-Routen).
     */
    public Object nutzdatenFeld(String name) {
        return nutzdaten instanceof Map<?, ?> map ? map.get(name) : null;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
