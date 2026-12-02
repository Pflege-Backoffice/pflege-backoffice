/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

/**
 * Uebersetzt Enum-Konstanten in den Wert, den der BPMN-Prozess benutzt, und zurueck.
 * Meist ist das einfach der Name (NEU -> "NEU"). Wo der Prozess anders schreibt
 * (RECHNUNG -> "rechnung"), ueberschreibt das Enum {@link #wert()}.
 * In JSON/XML steht immer der Name der Konstante.
 */
public interface BpmnWert {

    /** Wert, wie er in BPMN-Formularen und Prozessvariablen steht. */
    default String wert() {
        return ((Enum<?>) this).name();
    }

    /**
     * Sucht die Konstante zu einem BPMN-Wert.
     *
     * @throws IllegalArgumentException bei unbekanntem Wert (auch {@code null})
     */
    static <E extends Enum<E> & BpmnWert> E vonWert(Class<E> typ, String wert) {
        for (E konstante : typ.getEnumConstants()) {
            if (konstante.wert().equals(wert)) {
                return konstante;
            }
        }
        throw new IllegalArgumentException("Unbekannter Wert '" + wert + "' fuer " + typ.getSimpleName());
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
