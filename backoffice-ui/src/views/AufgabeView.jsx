// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { de } from '../i18n/de.js';
import { aufgabeAbschliessen, aufgabeFreigeben, aufgabeLaden, aufgabeUebernehmen, dokumentDateiUrl } from '../api/backoffice.js';
import FormularFeld from '../components/FormularFeld.jsx';
import Meldung from '../components/Meldung.jsx';

/** Eine Aufgabe: Formular aus den Feldern des Prozesses, Uebernehmen und Abschliessen. */
export default function AufgabeView({ bearbeiter }) {
  const { aufgabeId } = useParams();
  const [daten, setDaten] = useState(null);
  const [werte, setWerte] = useState({});
  const [fehler, setFehler] = useState(null);
  const [laeuft, setLaeuft] = useState(false);
  const [fertig, setFertig] = useState(false);

  const laden = useCallback(async () => {
    try {
      const d = await aufgabeLaden(aufgabeId);
      setDaten(d);
      // Startwerte nur aus den Feldern, die der Sachbearbeiter ausfuellt.
      const start = {};
      d.felder.filter((f) => !f.nurLesen).forEach((f) => {
        start[f.id] = f.wert ?? (f.typ === 'boolean' ? false : '');
      });
      setWerte(start);
      setFehler(null);
    } catch (e) {
      setFehler(e.message);
    }
  }, [aufgabeId]);

  useEffect(() => { laden(); }, [laden]);

  async function aktion(fn) {
    setLaeuft(true);
    setFehler(null);
    try {
      await fn();
      return true;
    } catch (e) {
      setFehler(e.message);
      return false;
    } finally {
      setLaeuft(false);
    }
  }

  if (fertig) {
    return (
      <>
        <Meldung art="erfolg" titel={de.aufgabe.fertigTitel} text={de.aufgabe.fertigText} />
        <p><Link className="knopf knopf--haupt knopf--link" to="/aufgaben">{de.aufgabe.zurListe}</Link></p>
      </>
    );
  }
  if (!daten) {
    return (
      <>
        <Link to="/aufgaben">{de.aufgabe.zurueck}</Link>
        {fehler ? <Meldung art="fehler" titel={de.aufgabe.fehlerTitel} text={fehler} /> : <p>{de.aufgabe.laedt}</p>}
      </>
    );
  }

  const a = daten.aufgabe;
  const meine = !!bearbeiter && a.bearbeiter === bearbeiter;
  // Bei der Dublettenpruefung kein PDF: das Dokument ist eine Kopie, die Entscheidung fuehrt das Formular.
  const pdfZeigen = !!a.dokumentId && a.schluessel !== 'Dublette';

  async function uebernehmen() {
    if (!bearbeiter.trim()) { setFehler(de.aufgabe.nameFehlt); return; }
    if (await aktion(() => aufgabeUebernehmen(a.aufgabeId, bearbeiter.trim()))) laden();
  }
  async function freigeben() {
    if (await aktion(() => aufgabeFreigeben(a.aufgabeId))) laden();
  }
  async function abschliessen(e) {
    e.preventDefault();
    const fehlend = daten.felder.find((f) => f.pflicht && !f.nurLesen && (werte[f.id] === '' || werte[f.id] == null));
    if (fehlend) { setFehler(de.aufgabe.pflichtFehlt(fehlend.bezeichnung)); return; }
    if (await aktion(() => aufgabeAbschliessen(a.aufgabeId, werte))) setFertig(true);
  }

  return (
    <>
      <Link to="/aufgaben">{de.aufgabe.zurueck}</Link>
      <h1>{a.name}</h1>
      <div className={pdfZeigen ? 'zweispaltig' : undefined}>
      {pdfZeigen && (
        <section className="pdf">
          <object data={dokumentDateiUrl(a.dokumentId)} type="application/pdf" title={a.dokumentId}>
            <p className="leise">{de.aufgabe.pdfFehlt(a.dokumentId)}</p>
          </object>
        </section>
      )}
      <div className="zweispaltig__daten">
      <dl className="angaben">
        <dt>{de.aufgabe.vorgang}</dt>
        <dd>{a.vorgangId ? <Link to={'/vorgaenge/' + a.vorgangId}>{a.vorgangId}</Link> : '–'}</dd>
        <dt>{de.aufgabe.dokument}</dt>
        <dd>{a.dokumentId ?? '–'}</dd>
        <dt>{de.aufgabe.bearbeiter}</dt>
        <dd>{a.bearbeiter ?? de.aufgabe.keinBearbeiter}</dd>
      </dl>

      {fehler && <Meldung art="fehler" titel={de.aufgabe.fehlerTitel} text={fehler} />}

      {!meine && (
        <div className="aufgabe-hinweis">
          <p>{a.bearbeiter ? `${de.aufgabe.bearbeiter}: ${a.bearbeiter}` : de.aufgabe.erstUebernehmen}</p>
          {!a.bearbeiter && (
            <button className="knopf knopf--haupt" onClick={uebernehmen} disabled={laeuft}>{de.aufgabe.uebernehmen}</button>
          )}
        </div>
      )}

      <form onSubmit={abschliessen} className="formular">
        {daten.felder.map((f) => (
          <FormularFeld key={f.id} feld={f} wert={werte[f.id]} gesperrt={!meine || laeuft}
                        onAendern={(w) => setWerte((alt) => ({ ...alt, [f.id]: w }))} />
        ))}
        <div className="formular__knoepfe">
          <button type="submit" className="knopf knopf--haupt" disabled={!meine || laeuft}>
            {laeuft ? de.aufgabe.speichert : de.aufgabe.abschliessen}
          </button>
          {meine && (
            <button type="button" className="knopf" onClick={freigeben} disabled={laeuft}>{de.aufgabe.freigeben}</button>
          )}
        </div>
      </form>
      </div>
      </div>
    </>
  );
}
