// Verantwortlich: @irinalozovskaya
// Hauptautor: KI-generiert (Claude, Anthropic)
import { de } from '../i18n/de.js';

// Gemeinsame Hilfen fuer Aufrufe des Backends.

/** Holt die Meldung aus der Fehlerantwort des Backends; sonst ein allgemeiner Text. */
export async function fehlertext(antwort) {
  try {
    const rumpf = await antwort.json();
    const verletzung = Array.isArray(rumpf.violations) ? rumpf.violations[0]?.message : null;
    return rumpf.detail || verletzung || rumpf.title || de.fehler.unbekannt;
  } catch {
    return de.fehler.unbekannt;
  }
}

/** fetch mit lesbaren Fehlern: wirft Error mit einer Meldung fuer den Sachbearbeiter, sonst gibt es die Antwort zurueck. */
export async function aufrufen(url, optionen) {
  let antwort;
  try {
    antwort = await fetch(url, optionen);
  } catch {
    throw new Error(de.fehler.keineVerbindung);
  }
  if (!antwort.ok) {
    throw new Error(await fehlertext(antwort));
  }
  return antwort;
}
