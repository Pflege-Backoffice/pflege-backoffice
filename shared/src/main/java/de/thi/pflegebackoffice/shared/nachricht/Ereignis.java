/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.nachricht;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Map;

/**
 * Eine Nachricht von einem Team an ein anderes (per JMS oder REST): wer, was, wann, zu welchem
 * Vorgang, plus der eigentliche Inhalt. Soll spaeter {@link Umschlag} ersetzen.
 * Noch ein Vorschlag, mit den anderen Teams nicht abgestimmt.
 *
 * @param ereignisId       vom Sender erzeugt ({@code ER-<UUID>}), Grundlage der Dublettenerkennung
 * @param ereignistyp      eines der gemeinsamen Ereignisse
 * @param zeitpunkt        Erzeugungszeitpunkt (UTC)
 * @param quelle           sendendes Modul, z. B. {@code team1-verwaltung}, {@code backend-simulator}
 * @param pflegehaushaltId Kennung des Pflegehaushalts, z. B. {@code PH-0001}
 * @param vorgangId        Vorgang des <b>Senders</b>: schickt Team 3, steht hier {@code VG-T3-...}, schickt
 *                         Team 1, {@code VG-T1-...}. Der Vorgang der Gegenseite steht, falls es ihn gibt,
 *                         als {@code bezugVorgangId} in den Nutzdaten. Darf nur bei Ereignissen fehlen,
 *                         die es vor jedem Vorgang gibt (siehe {@link Ereignistyp#ohneVorgangMoeglich()}).
 *                         Noch nicht abgestimmt (siehe docs/offene-punkte.md, OP-012).
 * @param korrelationsId   nur bei Anfrage/Antwort, sonst {@code null}
 * @param schemaVersion    Version des Nutzdaten-Schemas, Standard {@code 1.0}
 * @param nutzdaten        fachlicher Inhalt
 * @param <T>              Typ der Nutzdaten
 */
@JacksonXmlRootElement(localName = "ereignis")
// EIGENER CODE START (@Johannes-01)
public record Ereignis<T>(
// EIGENER CODE ENDE (@Johannes-01)
        @NotBlank
        // EIGENER CODE START (@Johannes-01)
        String ereignisId,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Ereignistyp ereignistyp,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Instant zeitpunkt,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotBlank
        // EIGENER CODE START (@Johannes-01)
        String quelle,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotBlank
        // EIGENER CODE START (@Johannes-01)
        String pflegehaushaltId,
        // EIGENER CODE ENDE (@Johannes-01)
        // EIGENER CODE START (@Johannes-01)
        String vorgangId,
        String korrelationsId,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotBlank
        // EIGENER CODE START (@Johannes-01)
        String schemaVersion,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull @Valid
        // EIGENER CODE START (@Johannes-01)
        T nutzdaten
        // EIGENER CODE ENDE (@Johannes-01)
) {

    // EIGENER CODE START (@Johannes-01)
    public static final String SCHEMA_VERSION = "1.0";
    // EIGENER CODE ENDE (@Johannes-01)

    /** Erzeugt ein neues Ereignis mit neuer ereignisId, aktuellem Zeitpunkt und Schema-Version 1.0. */
    public static <T> Ereignis<T> neu(Ereignistyp ereignistyp, String quelle, String pflegehaushaltId,
                                      String vorgangId, String korrelationsId, T nutzdaten) {
        return new Ereignis<>(Kennungen.neueEreignisId(), ereignistyp, Instant.now(), quelle,
                pflegehaushaltId, vorgangId, korrelationsId, SCHEMA_VERSION, nutzdaten);
    }

    /** Wie {@link Umschlag#nutzdatenFeld(String)}: Feld lesen, wenn die Nutzdaten als Map vorliegen. */
    public Object nutzdatenFeld(String name) {
        return nutzdaten instanceof Map<?, ?> map ? map.get(name) : null;
    }

    /**
     * Pruefregel fuer die Validierung: vorgangId ist Pflicht, ausser beim Ereignistyp gibt es noch
     * keinen Vorgang (z. B. ein hochgeladenes Dokument, das noch keinem Vorgang zugeordnet ist).
     */
    @JsonIgnore
    @AssertTrue(message = "vorgangId fehlt; nur Ereignisse ohne Vorgang duerfen ohne vorgangId kommen")
    public boolean isVorgangIdPassend() {
        return (vorgangId != null && !vorgangId.isBlank())
                || (ereignistyp != null && ereignistyp.ohneVorgangMoeglich());
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
