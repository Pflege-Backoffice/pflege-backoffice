// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { useState } from 'react';
import { NavLink, Navigate, Route, Routes } from 'react-router-dom';
import { de } from './i18n/de.js';
import { bearbeiterLesen, bearbeiterSpeichern } from './config.js';
import AufgabenView from './views/AufgabenView.jsx';
import AufgabeView from './views/AufgabeView.jsx';
import VorgaengeView from './views/VorgaengeView.jsx';
import VorgangView from './views/VorgangView.jsx';

/** Rahmen mit Kopfzeile (Menue, Name des Sachbearbeiters) und den Seiten. */
export default function App() {
  const [bearbeiter, setBearbeiter] = useState(bearbeiterLesen());

  function aendern(name) {
    setBearbeiter(name);
    bearbeiterSpeichern(name);
  }

  return (
    <>
      <header className="kopf">
        <span className="kopf__name">{de.name}</span>
        <nav className="kopf__menue">
          <NavLink to="/aufgaben">{de.menue.aufgaben}</NavLink>
          <NavLink to="/vorgaenge">{de.menue.vorgaenge}</NavLink>
        </nav>
        <label className="kopf__bearbeiter">
          {de.bearbeiter.label}
          <input type="text" value={bearbeiter} placeholder={de.bearbeiter.platzhalter}
                 onChange={(e) => aendern(e.target.value)} />
        </label>
      </header>
      <main className="inhalt">
        <Routes>
          <Route path="/" element={<Navigate to="/aufgaben" replace />} />
          <Route path="/aufgaben" element={<AufgabenView bearbeiter={bearbeiter} />} />
          <Route path="/aufgaben/:aufgabeId" element={<AufgabeView bearbeiter={bearbeiter} />} />
          <Route path="/vorgaenge" element={<VorgaengeView />} />
          <Route path="/vorgaenge/:vorgangId" element={<VorgangView />} />
        </Routes>
      </main>
    </>
  );
}
