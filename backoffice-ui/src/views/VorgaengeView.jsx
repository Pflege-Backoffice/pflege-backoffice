// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { de } from '../i18n/de.js';
import { vorgaengeLaden } from '../api/backoffice.js';
import { datumText } from '../format.js';
import Meldung from '../components/Meldung.jsx';
import StatusEtikett from '../components/StatusEtikett.jsx';

const AUFFRISCHEN_MS = 15000;
const ABGESCHLOSSEN = ['ERFOLGREICH_ABGESCHLOSSEN', 'ERFOLGLOS_ABGESCHLOSSEN', 'ABGEBROCHEN', 'UEBERGEBEN'];

/** Uebersicht aller Team-1-Vorgaenge mit Filter und Suche. */
export default function VorgaengeView() {
  const [liste, setListe] = useState(null);
  const [fehler, setFehler] = useState(null);
  const [filter, setFilter] = useState('offen');
  const [suche, setSuche] = useState('');

  const laden = useCallback(async () => {
    try {
      setListe(await vorgaengeLaden());
      setFehler(null);
    } catch (e) {
      setFehler(e.message);
    }
  }, []);

  // Die Liste aktualisiert sich selbst, eine Schaltflaeche dafuer gibt es nicht.
  useEffect(() => {
    laden();
    const t = setInterval(laden, AUFFRISCHEN_MS);
    return () => clearInterval(t);
  }, [laden]);

  const q = suche.trim().toLowerCase();
  const sichtbar = (liste ?? []).filter((v) => {
    if (filter === 'offen' && ABGESCHLOSSEN.includes(v.zustand)) return false;
    if (!q) return true;
    return [v.vorgangId, v.pflegehaushaltId, v.pflegehaushalt, v.vorgangsart].some((t) => t?.toLowerCase().includes(q));
  });

  return (
    <>
      <h1>{de.vorgaenge.titel}</h1>
      <p className="untertitel">{de.vorgaenge.untertitel}</p>

      <div className="werkzeuge">
        <div className="filter">
          {Object.entries(de.vorgaenge.filter).map(([k, text]) => (
            <button key={k} className={'knopf' + (filter === k ? ' knopf--haupt' : '')} onClick={() => setFilter(k)}>{text}</button>
          ))}
          <input type="search" value={suche} placeholder={de.vorgaenge.suche} onChange={(e) => setSuche(e.target.value)} />
        </div>
      </div>

      {fehler && <Meldung art="fehler" titel={de.vorgaenge.fehlerTitel} text={fehler} />}
      {!liste && !fehler && <p>{de.vorgaenge.laedt}</p>}
      {liste && sichtbar.length === 0 && <p className="leer">{de.vorgaenge.leer}</p>}
      {sichtbar.length > 0 && (
        <table className="tabelle">
          <thead>
            <tr>
              <th>{de.vorgaenge.spalten.vorgang}</th>
              <th>{de.vorgaenge.spalten.haushalt}</th>
              <th>{de.vorgaenge.spalten.art}</th>
              <th>{de.vorgaenge.spalten.zustand}</th>
              <th>{de.vorgaenge.spalten.naechster}</th>
              <th>{de.vorgaenge.spalten.eroeffnet}</th>
            </tr>
          </thead>
          <tbody>
            {sichtbar.map((v) => (
              <tr key={v.vorgangId}>
                <td><Link to={'/vorgaenge/' + v.vorgangId}>{v.vorgangId}</Link></td>
                <td>{v.pflegehaushalt ?? v.pflegehaushaltId}</td>
                <td>{v.vorgangsart ?? '–'}</td>
                <td><StatusEtikett zustand={v.zustand} /></td>
                <td>{v.naechsteAktion ?? '–'}</td>
                <td>{datumText(v.eroeffnetAm)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}
