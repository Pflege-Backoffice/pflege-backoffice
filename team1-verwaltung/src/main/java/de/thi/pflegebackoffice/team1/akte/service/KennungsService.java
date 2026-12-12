/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.service;

import de.thi.pflegebackoffice.team1.akte.model.Kennungszaehler;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

/**
 * Vergibt lesbare, fortlaufende Kennungen wie PH-0001, VG-T1-0001, DK-0001.
 * Eindeutig auch bei parallelen Prozessen: der Zaehler wird mit PESSIMISTIC_WRITE gesperrt.
 */
@ApplicationScoped
public class KennungsService {

    private static final Logger LOG = Logger.getLogger(KennungsService.class);

    /** Naechste Kennung, z. B. {@code naechste("VG-T1")} -> "VG-T1-0007". */
    @Transactional
    public String naechste(String praefix) {
        zaehlerAnlegenFallsFehlend(praefix);
        Kennungszaehler zaehler = Kennungszaehler.<Kennungszaehler>find("praefix", praefix)
                .withLock(LockModeType.PESSIMISTIC_WRITE)
                .singleResult();
        zaehler.letzterWert++;
        return "%s-%04d".formatted(praefix, zaehler.letzterWert);
    }

    /**
     * Legt den Zaehler in einer eigenen Transaktion an. Legt ihn ein paralleler Aufruf gleichzeitig an,
     * scheitert nur diese innere Transaktion (Unique-Verletzung); die aufrufende bleibt intakt.
     */
    private void zaehlerAnlegenFallsFehlend(String praefix) {
        try {
            QuarkusTransaction.requiringNew().run(() -> {
                if (Kennungszaehler.count("praefix", praefix) == 0) {
                    Kennungszaehler neu = new Kennungszaehler();
                    neu.praefix = praefix;
                    neu.letzterWert = 0;
                    neu.persist();
                }
            });
        } catch (RuntimeException parallelAngelegt) {
            // Ein anderer Aufruf hat den Zaehler gerade angelegt – weiter mit der Sperre.
            LOG.debugf(parallelAngelegt, "Zaehler %s wurde parallel angelegt", praefix);
        }
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
