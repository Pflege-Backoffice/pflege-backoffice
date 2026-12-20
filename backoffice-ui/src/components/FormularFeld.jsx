// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { de, wertText } from '../i18n/de.js';
import { eurText } from '../format.js';

/**
 * Ein Feld des Aufgabenformulars. Schreibgeschuetzte Felder zeigen nur den Wert,
 * die anderen je nach Typ ein Textfeld, Zahlenfeld, Haekchen oder eine Auswahl.
 */
export default function FormularFeld({ feld, wert, onAendern, gesperrt }) {
  const id = 'feld-' + feld.id;

  if (feld.nurLesen) {
    return (
      <div className="feld feld--lesen">
        <span className="feld__label">{feld.bezeichnung}</span>
        <span className="feld__wert">{lesetext(feld)}</span>
      </div>
    );
  }

  const label = (
    <label htmlFor={id} className="feld__label">
      {feld.bezeichnung}
      {feld.pflicht && <span className="feld__pflicht" title={de.aufgabe.pflicht}> *</span>}
    </label>
  );

  if (feld.typ === 'boolean') {
    return (
      <div className="feld feld--haken">
        <input id={id} type="checkbox" checked={!!wert} disabled={gesperrt} onChange={(e) => onAendern(e.target.checked)} />
        {label}
      </div>
    );
  }
  if (feld.typ === 'enum') {
    return (
      <div className="feld">
        {label}
        <select id={id} value={wert ?? ''} disabled={gesperrt} onChange={(e) => onAendern(e.target.value)}>
          <option value="">{de.aufgabe.bitteWaehlen}</option>
          {(feld.auswahl ?? []).map((a) => (
            <option key={a.wert} value={a.wert}>{anzeige(a)}</option>
          ))}
        </select>
      </div>
    );
  }
  if (feld.typ === 'long') {
    return (
      <div className="feld">
        {label}
        <input id={id} type="number" step="1" value={wert ?? ''} disabled={gesperrt}
               onChange={(e) => onAendern(e.target.value === '' ? '' : Number(e.target.value))} />
        {istBetrag(feld) && wert !== '' && wert != null && <span className="feld__hinweis">= {eurText(wert)}</span>}
      </div>
    );
  }
  return (
    <div className="feld">
      {label}
      <input id={id} type="text" value={wert ?? ''} disabled={gesperrt} onChange={(e) => onAendern(e.target.value)} />
    </div>
  );
}

// Name aus dem BPMN-Formular; ohne eigenen Namen (Name = Wert) der Text aus de.js.
const anzeige = (a) => (a.name && a.name !== a.wert ? a.name : wertText(a.wert));

const istBetrag = (feld) => /cent/i.test(feld.id);

function lesetext(feld) {
  if (feld.wert == null || feld.wert === '') return '–';
  if (feld.typ === 'boolean') return feld.wert ? 'Ja' : 'Nein';
  if (istBetrag(feld) && feld.typ === 'long') return eurText(feld.wert);
  if (feld.typ === 'enum') {
    const treffer = (feld.auswahl ?? []).find((a) => a.wert === feld.wert);
    return treffer ? anzeige(treffer) : wertText(feld.wert);
  }
  return wertText(feld.wert);
}
