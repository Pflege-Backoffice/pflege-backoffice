// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { NavLink, Route, Routes } from 'react-router-dom';
import UploadView from './views/UploadView.jsx';
import VorgaengeView from './views/VorgaengeView.jsx';
import VorgangView from './views/VorgangView.jsx';
import { PFLEGEHAUSHALT_ID, PFLEGEHAUSHALT_NAME } from './config.js';
import { de } from './i18n/de.js';

export default function App() {
  return (
    <>
      <header className="kopf">
        <span className="kopf__name">{de.portalName}</span>
        <nav className="kopf__menue">
          <NavLink to="/" end>
            {de.menue.vorgaenge}
          </NavLink>
          <NavLink to="/upload">{de.menue.upload}</NavLink>
        </nav>
        <span className="kopf__haushalt">
          {PFLEGEHAUSHALT_NAME} · {PFLEGEHAUSHALT_ID}
        </span>
      </header>
      <main className="inhalt">
        <Routes>
          <Route path="/" element={<VorgaengeView />} />
          <Route path="/vorgaenge/:vorgangId" element={<VorgangView />} />
          <Route path="/upload" element={<UploadView />} />
        </Routes>
      </main>
    </>
  );
}
