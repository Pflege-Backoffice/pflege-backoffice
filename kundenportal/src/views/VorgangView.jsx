// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import Meldung from '../components/Meldung.jsx';
import StatusEtikett from '../components/StatusEtikett.jsx';
import { unterlagenNichtVorhanden, vorgangLaden } from '../api/vorgaenge.js';
import { PFLEGEHAUSHALT_ID } from '../config.js';
import { datumText, eurText } from '../format.js';
import { de } from '../i18n/de.js';

const AUFFRISCHEN_MS = 15000;

/** Ein Vorgang: Stand, Dokumente und, wenn noetig, die Bitte um einen Nachweis. */
export default function VorgangView() {
  const { vorgangId } = useParams();
  const [daten, setDaten] = useState(null);
  const [fehler, setFehler] = useState('');
  const [meldeFormular, setMeldeFormular] = useState(false);
  const [grund, setGrund] = useState('');
  const [sendet, setSendet] = useState(false);
  const [gemeldet, setGemeldet] = useState(false);
  const [meldeFehler, setMeldeFehler] = useState('');

  const laden = useCallback(async () => {
    setFehler('');
    try {
      setDaten(await vorgangLaden(PFLEGEHAUSHALT_ID, vorgangId));
    } catch (e) {
      setFehler(e.message);
      setDaten(null);
    }
  }, [vorgangId]);

  // Die Seite aktualisiert sich selbst, eine Schaltflaeche dafuer gibt es nicht.
  useEffect(() => {
    laden();
    const t = setInterval(laden, AUFFRISCHEN_MS);
    return () => clearInterval(t);
  }, [laden]);

  async function melden() {
    setSendet(true);
    setMeldeFehler('');
    try {
      await unterlagenNichtVorhanden(PFLEGEHAUSHALT_ID, vorgangId, grund.trim());
      setGemeldet(true);
      setMeldeFormular(false);
    } catch (e) {
      setMeldeFehler(e.message);
    } finally {
      setSendet(false);
    }
  }

  if (fehler) {
    return (
      <section>
        <Link to="/">{de.vorgang.zurueck}</Link>
        <Meldung art="fehler" titel={de.vorgang.fehlerTitel} text={fehler} />
      </section>
    );
  }
  if (!daten) {
    return <p className="leise">{de.vorgang.laedt}</p>;
  }

  const { vorgang, dokumente, offenerNachweis, ergebnis } = daten;

  return (
    <section>
      <Link to="/">{de.vorgang.zurueck}</Link>

      <div className="titelzeile">
        <h1>{vorgang.vorgangsart || vorgang.vorgangId}</h1>
      </div>

      <dl className="angaben">
        <dt>{de.vorgang.status}</dt>
        <dd>
          <StatusEtikett zustand={vorgang.zustand} />
        </dd>
        <dt>Vorgang</dt>
        <dd>{vorgang.vorgangId}</dd>
        <dt>{de.vorgang.eroeffnet}</dt>
        <dd>{datumText(vorgang.eroeffnetAm)}</dd>
        {vorgang.naechsteAktion && (
          <>
            <dt>{de.vorgang.naechsterSchritt}</dt>
            <dd>{vorgang.naechsteAktion}</dd>
          </>
        )}
        {vorgang.frist && (
          <>
            <dt>{de.vorgang.frist}</dt>
            <dd>{datumText(vorgang.frist)}</dd>
          </>
        )}
      </dl>

      {ergebnis && <ErgebnisKasten ergebnis={ergebnis} />}

      {gemeldet && (
        <Meldung art="erfolg" titel={de.vorgang.gemeldetTitel} text={de.vorgang.gemeldetText} />
      )}

      {offenerNachweis && !gemeldet && offenerNachweis.eingereichtDokumentId && (
        <Meldung
          art="erfolg"
          titel={de.vorgang.eingereichtTitel}
          text={de.vorgang.eingereichtText(offenerNachweis.eingereichtDokumentId)}
        />
      )}

      {offenerNachweis && !gemeldet && !offenerNachweis.eingereichtDokumentId && (
        <div className="aufgabe">
          <h2>{de.vorgang.nachweisTitel}</h2>
          <p className="aufgabe__name">{offenerNachweis.bezeichnung}</p>
          {offenerNachweis.zweck && <p className="leise">{offenerNachweis.zweck}</p>}
          {offenerNachweis.frist && (
            <p className="leise">
              {de.vorgang.frist}: {datumText(offenerNachweis.frist)}
            </p>
          )}

          {!meldeFormular ? (
            <div className="aktionen aktionen--links">
              <Link className="knopf knopf--haupt" to={`/upload?vorgang=${vorgang.vorgangId}`}>
                {de.vorgang.nachweisHochladen}
              </Link>
              <button type="button" className="knopf" onClick={() => setMeldeFormular(true)}>
                {de.vorgang.habeIchNicht}
              </button>
            </div>
          ) : (
            <div className="formular">
              <label htmlFor="grund">{de.vorgang.grundLabel}</label>
              <textarea
                id="grund"
                rows="3"
                maxLength="1000"
                value={grund}
                onChange={(e) => setGrund(e.target.value)}
                disabled={sendet}
              />
              {meldeFehler && <Meldung art="fehler" titel={de.upload.fehlerTitel} text={meldeFehler} />}
              <div className="aktionen aktionen--links">
                <button type="button" className="knopf knopf--haupt" disabled={sendet} onClick={melden}>
                  {de.vorgang.grundSenden}
                </button>
                <button type="button" className="knopf" disabled={sendet} onClick={() => setMeldeFormular(false)}>
                  {de.vorgang.abbrechen}
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      <h2>{de.vorgang.dokumente}</h2>
      {dokumente.length === 0 ? (
        <p className="leise">{de.vorgang.keineDokumente}</p>
      ) : (
        <ul className="liste">
          {dokumente.map((d) => (
            <li key={d.dokumentId} className="dokument">
              <span className="dokument__name">
                {d.bezeichnung || de.dokumentart[d.dokumentart] || d.dokumentId}
              </span>
              <span className="leise">
                {d.dokumentId} · {datumText(d.eingangAm)}
                {d.dateiname ? ` · ${d.dateiname}` : ''}
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

/** Ergebnis eines abgeschlossenen Vorgangs: Art, Betrag und Erklaerung in Alltagssprache. */
function ErgebnisKasten({ ergebnis }) {
  const t = de.ergebnis;
  const schluessel = ergebnis.ergebnisart || ergebnis.endzustand;
  const titel = t.titel[schluessel] ?? t.titel.STANDARD;
  const text = ergebnis.text || t.standardText[ergebnis.endzustand];
  const ton = ergebnis.ergebnisart === 'ERSTATTUNG' || ergebnis.ergebnisart === 'TEILERSTATTUNG'
    ? 'erfolg'
    : ergebnis.ergebnisart === 'ABLEHNUNG' ? 'fehler' : 'neutral';

  return (
    <div className={'ergebnis ergebnis--' + ton}>
      <h2>{titel}</h2>
      {ergebnis.betragErstattetCent != null && (
        <p className="ergebnis__betrag">
          {t.erstattet}: <strong>{eurText(ergebnis.betragErstattetCent)}</strong>
          {ergebnis.erwarteterBetragCent != null && ergebnis.erwarteterBetragCent !== ergebnis.betragErstattetCent && (
            <span className="leise"> ({t.erwartet}: {eurText(ergebnis.erwarteterBetragCent)})</span>
          )}
        </p>
      )}
      {text && <p>{text}</p>}
      {ergebnis.abweichungsText && (
        <p>
          <strong>{t.abweichung}</strong>
          <br />
          {ergebnis.abweichungsText}
        </p>
      )}
      <p className="leise">{t.festgestellt} {datumText(ergebnis.festgestelltAm)}</p>
    </div>
  );
}
