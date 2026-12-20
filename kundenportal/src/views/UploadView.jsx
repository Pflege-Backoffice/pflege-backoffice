// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import UploadFeld from '../components/UploadFeld.jsx';
import { dokumentHochladen } from '../api/dokumente.js';
import Meldung from '../components/Meldung.jsx';
import { MAX_DATEI_BYTES, PFLEGEHAUSHALT_ID } from '../config.js';
import { de } from '../i18n/de.js';

/** Schaetzt die Dateigroesse fuer die Anzeige, z. B. "248 KB". */
function groesseText(bytes) {
  return bytes >= 1024 * 1024
    ? (bytes / (1024 * 1024)).toFixed(1) + ' MB'
    : Math.max(1, Math.round(bytes / 1024)) + ' KB';
}

/** Erste Pruefung im Browser; das Backend prueft noch einmal. Gibt eine Fehlermeldung oder null zurueck. */
function pruefe(datei) {
  const istPdf = datei.type === 'application/pdf' || datei.name.toLowerCase().endsWith('.pdf');
  if (!istPdf) return de.fehler.keinPdf;
  if (datei.size === 0) return de.fehler.leer;
  if (datei.size > MAX_DATEI_BYTES) return de.fehler.zuGross;
  return null;
}

export default function UploadView() {
  // /upload?vorgang=VG-T1-0001: das Dokument gehoert zu diesem Vorgang (z. B. ein nachgereichter Nachweis)
  const [parameter] = useSearchParams();
  const bezugVorgangId = parameter.get('vorgang') || undefined;
  const [datei, setDatei] = useState(null);
  const [zustand, setZustand] = useState('leer'); // leer | bereit | sendet | erfolg | fehler
  const [fehler, setFehler] = useState('');
  const [dokumentId, setDokumentId] = useState('');

  function dateiGewaehlt(neu) {
    const problem = pruefe(neu);
    if (problem) {
      setDatei(null);
      setFehler(problem);
      setZustand('fehler');
      return;
    }
    setDatei(neu);
    setFehler('');
    setZustand('bereit');
  }

  function entfernen() {
    setDatei(null);
    setFehler('');
    setZustand('leer');
  }

  async function absenden() {
    setZustand('sendet');
    setFehler('');
    try {
      const antwort = await dokumentHochladen(datei, PFLEGEHAUSHALT_ID, bezugVorgangId);
      setDokumentId(antwort.dokumentId);
      setDatei(null);
      setZustand('erfolg');
    } catch (e) {
      setFehler(e.message);
      setZustand('fehler');
    }
  }

  const sendet = zustand === 'sendet';

  return (
    <section>
      <h1>{de.upload.titel}</h1>
      <p className="untertitel">{de.upload.untertitel}</p>
      {bezugVorgangId && <p className="hinweis">{de.upload.zuVorgang(bezugVorgangId)}</p>}

      {zustand === 'erfolg' ? (
        <>
          <Meldung art="erfolg" titel={de.upload.erfolgTitel} text={de.upload.erfolgText(dokumentId)} />
          <div className="aktionen">
            {bezugVorgangId && (
              <Link className="knopf knopf--haupt" to={`/vorgaenge/${bezugVorgangId}`}>
                {de.upload.zumVorgang}
              </Link>
            )}
            <button type="button" className="knopf" onClick={entfernen}>
              {de.upload.nochEinDokument}
            </button>
          </div>
        </>
      ) : (
        <>
          <UploadFeld onDatei={dateiGewaehlt} gesperrt={sendet} />

          {datei && (
            <div className="datei-zeile">
              <span className="datei-zeile__name">{datei.name}</span>
              <span className="datei-zeile__groesse">{groesseText(datei.size)}</span>
              <button
                type="button"
                className="knopf knopf--leise"
                aria-label={de.upload.entfernen}
                disabled={sendet}
                onClick={entfernen}
              >
                ✕
              </button>
            </div>
          )}

          {zustand === 'fehler' && (
            <Meldung art="fehler" titel={de.upload.fehlerTitel} text={fehler} />
          )}

          <div className="aktionen">
            <button
              type="button"
              className="knopf knopf--haupt"
              disabled={!datei || sendet}
              onClick={absenden}
            >
              {sendet ? de.upload.sendet : de.upload.absenden}
            </button>
          </div>
        </>
      )}
    </section>
  );
}
