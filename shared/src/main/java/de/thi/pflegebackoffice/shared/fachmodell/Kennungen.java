/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Wie unsere IDs aussehen (PH-0001, VG-T1-0001, DK-0001, ...) und wie neue entstehen.
 * Fortlaufende Nummern vergibt Team 1. Ereignis- und Korrelations-IDs sind zufaellige UUIDs,
 * die jeder Absender selbst erzeugt. Noch ein Vorschlag, mit den anderen Teams nicht abgestimmt.
 */
public final class Kennungen {

    public static final String PFLEGEHAUSHALT = "PH";
    public static final String DOKUMENT = "DK";
    public static final String VORGANG_TEAM1 = "VG-T1";

    public static final Pattern PFLEGEHAUSHALT_MUSTER = Pattern.compile("PH-\\d{4,}");
    public static final Pattern VORGANG_MUSTER = Pattern.compile("VG-T[1-3]-\\d{4,}");
    public static final Pattern DOKUMENT_MUSTER = Pattern.compile("DK-\\d{4,}");
    public static final Pattern PROZESSINSTANZ_MUSTER = Pattern.compile("PI-(T[1-3]|DK)-\\d{4,}-\\d{2,}");
    public static final Pattern EREIGNIS_MUSTER =
            Pattern.compile("ER-[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}");
    public static final Pattern KORRELATION_MUSTER =
            Pattern.compile("KO-[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}");

    private Kennungen() {
    }

    public static String neueEreignisId() {
        return "ER-" + UUID.randomUUID();
    }

    public static String neueKorrelationsId() {
        return "KO-" + UUID.randomUUID();
    }

    /** z. B. VG-T1-0001 und 1 -> PI-T1-0001-01 */
    public static String prozessinstanzId(String vorgangId, int laufendeNummer) {
        if (vorgangId == null || !VORGANG_MUSTER.matcher(vorgangId).matches()) {
            throw new IllegalArgumentException("Keine gueltige Vorgangs-ID: " + vorgangId);
        }
        return "PI-%s-%02d".formatted(vorgangId.substring("VG-".length()), laufendeNummer);
    }

    /** Dokumenteingang, z. B. DK-0001 und 1 -> PI-DK-0001-01 */
    public static String prozessinstanzIdFuerDokument(String dokumentId, int laufendeNummer) {
        if (dokumentId == null || !DOKUMENT_MUSTER.matcher(dokumentId).matches()) {
            throw new IllegalArgumentException("Keine gueltige Dokument-ID: " + dokumentId);
        }
        return "PI-%s-%02d".formatted(dokumentId, laufendeNummer);
    }

    /**
     * Zu welchem Team ein Vorgang gehoert, gelesen am Praefix: VG-T3-0042 -> "T3".
     * Damit kann Camel z. B. VORGANG_GESCHLOSSEN an das Team leiten, dessen Vorgang als
     * bezugVorgangId mitkommt. Leer, wenn die ID fehlt oder kein Vorgang ist.
     * Noch nicht abgestimmt (OP-012).
     */
    public static Optional<String> teamVon(String vorgangId) {
        if (vorgangId == null || !VORGANG_MUSTER.matcher(vorgangId).matches()) {
            return Optional.empty();
        }
        return Optional.of(vorgangId.substring("VG-".length(), "VG-T1".length()));
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
