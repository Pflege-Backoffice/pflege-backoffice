// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)

// Einstellungen der Oberflaeche. Bis es eine Anmeldung gibt, nennt der Sachbearbeiter seinen Namen selbst.
const SCHLUESSEL = 'backoffice.bearbeiter';

export function bearbeiterLesen() {
  try {
    return localStorage.getItem(SCHLUESSEL) || '';
  } catch {
    return '';
  }
}

export function bearbeiterSpeichern(name) {
  try {
    localStorage.setItem(SCHLUESSEL, name);
  } catch {
    // Speicher nicht verfuegbar: der Name gilt dann nur bis zum Neuladen.
  }
}
