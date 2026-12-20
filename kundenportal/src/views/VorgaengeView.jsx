// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Meldung from '../components/Meldung.jsx';
import StatusEtikett from '../components/StatusEtikett.jsx';
import { vorgaengeLaden } from '../api/vorgaenge.js';
import { PFLEGEHAUSHALT_ID } from '../config.js';
import { datumText } from '../format.js';
import { de } from '../i18n/de.js';

const AUFFRISCHEN_MS = 15000;

/** Uebersicht: alle Vorgaenge des Pflegehaushalts. */
export default function VorgaengeView() {
  const [liste, setListe] = useState(null);
  const [fehler, setFehler] = useState('');

  const laden = useCallback(async () => {
    setFehler('');
    try {
      setListe(await vorgaengeLaden(PFLEGEHAUSHALT_ID));
    } catch (e) {
      setFehler(e.message);
      setListe(null);
    }
  }, []);

  // Die Seite aktualisiert sich selbst, eine Schaltflaeche dafuer gibt es nicht.
  useEffect(() => {
    laden();
    const t = setInterval(laden, AUFFRISCHEN_MS);
    return () => clearInterval(t);
  }, [laden]);

  return (
    <section>
      <div className="titelzeile">
        <h1>{de.vorgaenge.titel}</h1>
      </div>

      {fehler && <Meldung art="fehler" titel={de.vorgaenge.fehlerTitel} text={fehler} />}
      {!fehler && liste === null && <p className="leise">{de.vorgaenge.laedt}</p>}
      {liste && liste.length === 0 && <p className="leise">{de.vorgaenge.leer}</p>}

      {liste && liste.length > 0 && (
        <ul className="liste">
          {liste.map((v) => (
            <li key={v.vorgangId}>
              <Link className="karte" to={`/vorgaenge/${v.vorgangId}`}>
                <div className="karte__kopf">
                  <span className="karte__titel">{v.vorgangsart || v.vorgangId}</span>
                  <StatusEtikett zustand={v.zustand} />
                </div>
                <div className="karte__zeile">
                  {v.vorgangId} · {de.vorgaenge.eroeffnet} {datumText(v.eroeffnetAm)}
                </div>
                {v.naechsteAktion && (
                  <div className="karte__zeile">
                    {de.vorgaenge.naechsterSchritt}: {v.naechsteAktion}
                  </div>
                )}
                {v.offeneKundenaufgabe && (
                  <div className="karte__hinweis">{de.vorgaenge.aktionNoetig}</div>
                )}
              </Link>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
