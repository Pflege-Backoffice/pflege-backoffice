// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { de, wertText } from '../i18n/de.js';
import { vorgangLaden } from '../api/backoffice.js';
import { datumText, datumZeitText } from '../format.js';
import Meldung from '../components/Meldung.jsx';
import StatusEtikett from '../components/StatusEtikett.jsx';

/** Ein Vorgang mit Stammdaten, offenen Aufgaben, Dokumenten und Nachweisen. */
export default function VorgangView() {
  const { vorgangId } = useParams();
  const [daten, setDaten] = useState(null);
  const [fehler, setFehler] = useState(null);

  const laden = useCallback(async () => {
    try {
      setDaten(await vorgangLaden(vorgangId));
      setFehler(null);
    } catch (e) {
      setFehler(e.message);
    }
  }, [vorgangId]);

  useEffect(() => { laden(); }, [laden]);

  if (!daten) {
    return (
      <>
        <Link to="/vorgaenge">{de.vorgang.zurueck}</Link>
        {fehler ? <Meldung art="fehler" titel={de.vorgang.fehlerTitel} text={fehler} /> : <p>{de.vorgang.laedt}</p>}
      </>
    );
  }

  const { vorgang: v, dokumente, nachweise, aufgaben } = daten;
  const t = de.vorgang;
  return (
    <>
      <Link to="/vorgaenge">{t.zurueck}</Link>
      <h1>{v.vorgangId} <StatusEtikett zustand={v.zustand} /></h1>
      {fehler && <Meldung art="fehler" titel={t.fehlerTitel} text={fehler} />}

      <dl className="angaben">
        <dt>{t.haushalt}</dt><dd>{v.pflegehaushalt ?? v.pflegehaushaltId} ({v.pflegehaushaltId})</dd>
        <dt>{t.art}</dt><dd>{v.vorgangsart ?? '–'}</dd>
        <dt>{t.naechster}</dt><dd>{v.naechsteAktion ?? '–'}</dd>
        <dt>{t.rolle}</dt><dd>{v.naechsteAktionRolle ?? '–'}</dd>
        <dt>{t.kundenaufgabe}</dt><dd>{v.offeneKundenaufgabe ?? '–'}</dd>
        <dt>{t.frist}</dt><dd>{datumZeitText(v.frist)}</dd>
        <dt>{t.eroeffnet}</dt><dd>{datumZeitText(v.eroeffnetAm)}</dd>
        {v.geschlossenAm && (<><dt>{t.geschlossen}</dt><dd>{datumZeitText(v.geschlossenAm)}</dd></>)}
        {v.abschlussgrund && (<><dt>{t.grund}</dt><dd>{v.abschlussgrund}</dd></>)}
        {v.hinweis && (<><dt>{t.hinweis}</dt><dd>{v.hinweis}</dd></>)}
      </dl>

      <h2>{t.aufgaben}</h2>
      {aufgaben.length === 0 ? <p className="leer">{t.keineAufgaben}</p> : (
        <ul className="liste">
          {aufgaben.map((a) => (
            <li key={a.aufgabeId}>
              <Link to={'/aufgaben/' + a.aufgabeId}>{a.name}</Link>
              <span className="leise"> – {a.bearbeiter ?? de.aufgaben.frei}</span>
            </li>
          ))}
        </ul>
      )}

      <h2>{t.dokumente}</h2>
      {dokumente.length === 0 ? <p className="leer">{t.keineDokumente}</p> : (
        <table className="tabelle">
          <thead><tr>
            <th>{t.dokSpalten.nummer}</th><th>{t.dokSpalten.art}</th><th>{t.dokSpalten.absender}</th>
            <th>{t.dokSpalten.status}</th><th>{t.dokSpalten.eingang}</th>
          </tr></thead>
          <tbody>
            {dokumente.map((d) => (
              <tr key={d.dokumentId}>
                <td>{d.dokumentId}</td><td>{wertText(d.dokumentart)}</td><td>{d.absender ?? '–'}</td>
                <td>{wertText(d.zuordnungsstatus)}</td><td>{datumText(d.eingangAm)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <h2>{t.nachweise}</h2>
      {nachweise.length === 0 ? <p className="leer">{t.keineNachweise}</p> : (
        <table className="tabelle">
          <thead><tr>
            <th>{t.nwSpalten.bezeichnung}</th><th>{t.nwSpalten.status}</th><th>{t.nwSpalten.quelle}</th>
            <th>{t.nwSpalten.dokument}</th><th>{t.nwSpalten.frist}</th>
          </tr></thead>
          <tbody>
            {nachweise.map((n, i) => (
              <tr key={i}>
                <td>{n.bezeichnung}</td><td>{wertText(n.status)}</td><td>{wertText(n.quelle)}</td>
                <td>{n.nachweisDokumentId ?? '–'}</td><td>{datumText(n.frist)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}
