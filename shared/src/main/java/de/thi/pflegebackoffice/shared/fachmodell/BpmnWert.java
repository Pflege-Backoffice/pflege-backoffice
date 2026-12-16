/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

/**
 * Enum, dessen Konstanten auch in BPMN und DMN vorkommen. Dort steht immer der Konstantenname
 * (RECHNUNG -> "RECHNUNG"), genauso wie in JSON/XML. {@link #vonWert} liefert bei unbekanntem
 * Wert eine klare Fehlermeldung.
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
