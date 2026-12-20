// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { de } from '../i18n/de.js';
import { aufgabenLaden } from '../api/backoffice.js';
import { datumZeitText } from '../format.js';
import Meldung from '../components/Meldung.jsx';

const AUFFRISCHEN_MS = 15000;

/** Liste der offenen Benutzeraufgaben mit Filter und automatischer Aktualisierung. */
export default function AufgabenView({ bearbeiter }) {
  const [liste, setListe] = useState(null);
  const [fehler, setFehler] = useState(null);
  const [filter, setFilter] = useState('alle');

  const laden = useCallback(async () => {
    try {
      setListe(await aufgabenLaden());
      setFehler(null);
    } catch (e) {
      setFehler(e.message);
    }
  }, []);

  useEffect(() => {
    laden();
    const t = setInterval(laden, AUFFRISCHEN_MS);
    return () => clearInterval(t);
  }, [laden]);

  const sichtbar = (liste ?? []).filter((a) => {
    if (filter === 'meine') return bearbeiter && a.bearbeiter === bearbeiter;
    if (filter === 'frei') return !a.bearbeiter;
    return true;
  });

  return (
    <>
      <h1>{de.aufgaben.titel}</h1>
      <p className="untertitel">{de.aufgaben.untertitel}</p>

      <div className="werkzeuge">
        <div className="filter">
          {Object.entries(de.aufgaben.filter).map(([k, text]) => (
            <button key={k} className={'knopf' + (filter === k ? ' knopf--haupt' : '')} onClick={() => setFilter(k)}>
              {text}
            </button>
          ))}
        </div>
      </div>

      {fehler && <Meldung art="fehler" titel={de.aufgaben.fehlerTitel} text={fehler} />}
      {!liste && !fehler && <p>{de.aufgaben.laedt}</p>}
      {liste && sichtbar.length === 0 && <p className="leer">{de.aufgaben.leer}</p>}
      {sichtbar.length > 0 && (
        <table className="tabelle">
          <thead>
            <tr>
              <th>{de.aufgaben.spalten.aufgabe}</th>
              <th>{de.aufgaben.spalten.vorgang}</th>
              <th>{de.aufgaben.spalten.dokument}</th>
              <th>{de.aufgaben.spalten.bearbeiter}</th>
              <th>{de.aufgaben.spalten.gruppe}</th>
              <th>{de.aufgaben.spalten.seit}</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {sichtbar.map((a) => (
              <tr key={a.aufgabeId}>
                <td>{a.name}</td>
                <td>{a.vorgangId ? <Link to={'/vorgaenge/' + a.vorgangId}>{a.vorgangId}</Link> : '–'}</td>
                <td>{a.dokumentId ?? '–'}</td>
                <td>{a.bearbeiter ?? <span className="leise">{de.aufgaben.frei}</span>}</td>
                <td>{a.gruppe ?? '–'}</td>
                <td>{datumZeitText(a.erstelltAm)}</td>
                <td><Link className="knopf knopf--link" to={'/aufgaben/' + a.aufgabeId}>{de.aufgaben.oeffnen}</Link></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}
