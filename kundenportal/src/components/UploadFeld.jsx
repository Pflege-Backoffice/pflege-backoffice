// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useRef, useState } from 'react';
import { de } from '../i18n/de.js';

/** Ablagefeld fuer eine Datei: Drag and Drop oder Dateiauswahl. Meldet die Datei an onDatei. */
export default function UploadFeld({ onDatei, gesperrt }) {
  const eingabe = useRef(null);
  const [ueberFeld, setUeberFeld] = useState(false);

  function ablegen(ereignis) {
    ereignis.preventDefault();
    setUeberFeld(false);
    if (gesperrt) return;
    const datei = ereignis.dataTransfer.files[0];
    if (datei) onDatei(datei);
  }

  function gewaehlt(ereignis) {
    const datei = ereignis.target.files[0];
    if (datei) onDatei(datei);
    ereignis.target.value = '';
  }

  return (
    <div
      className={'upload-feld' + (ueberFeld ? ' upload-feld--aktiv' : '')}
      onDragOver={(e) => {
        e.preventDefault();
        if (!gesperrt) setUeberFeld(true);
      }}
      onDragLeave={() => setUeberFeld(false)}
      onDrop={ablegen}
    >
      <p className="upload-feld__titel">{de.upload.ablegen}</p>
      <p className="upload-feld__klein">{de.upload.oder}</p>
      <button type="button" className="knopf" disabled={gesperrt} onClick={() => eingabe.current.click()}>
        {de.upload.auswaehlen}
      </button>
      <input
        ref={eingabe}
        type="file"
        accept="application/pdf,.pdf"
        hidden
        onChange={gewaehlt}
      />
      <p className="upload-feld__hinweis">{de.upload.hinweis}</p>
    </div>
  );
}
